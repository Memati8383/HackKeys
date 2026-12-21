package dev.hackkeys.core

import android.content.Context

/** Android persistence adapter for [ClipboardHistory]. */
class ClipboardStore(ctx: Context, private val prefs: Prefs) {
    private val storage = ctx.applicationContext.getSharedPreferences("hackkeys_clip", Context.MODE_PRIVATE)
    private val history = ClipboardHistory()
    val pins: List<String> get() = history.pins()

    init { reload() }

    fun all(): List<String> { prune(); return history.all() }
    fun items(): List<String> { prune(); return history.items() }
    fun isPinned(text: String): Boolean = history.isPinned(text)

    fun add(text: String) {
        if (!prefs.clipHistory || prefs.incognito) return
        prune()
        if (history.add(text, prefs.clipCap)) save()
    }

    fun togglePin(text: String) {
        if (history.togglePin(text, prefs.clipCap)) save()
    }

    fun remove(text: String) { history.remove(text); save() }
    fun clear(keepPins: Boolean = true) { history.clear(keepPins); save() }

    fun reload() {
        if (!prefs.clipPersist) {
            // Memory-only mode: never read old rows back, and drop any once.
            if (storage.all.isNotEmpty()) storage.edit().clear().apply()
            history.decode(ClipboardHistory.Snapshot("", ""), prefs.clipCap)
            return
        }
        history.decode(ClipboardHistory.Snapshot(storage.getString("items", "").orEmpty(),
            storage.getString("pins", "").orEmpty()), prefs.clipCap)
        prune()
    }

    fun restore(newItems: List<String>, newPins: List<String>) {
        history.validateRestore(newItems, newPins, prefs.clipCap)
        history.restore(newItems, newPins, prefs.clipCap)
        save()
    }

    private fun prune() { if (history.prune(prefs.clipTtl)) save() }

    private fun save() {
        if (!prefs.clipPersist) {
            if (storage.all.isNotEmpty()) storage.edit().clear().apply()
            return
        }
        val snapshot = history.snapshot()
        storage.edit().putString("items", snapshot.items).putString("pins", snapshot.pins).apply()
    }
}
