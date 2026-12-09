package dev.hackkeys.core

import android.content.Context

class ClipboardStore(ctx: Context, private val prefs: Prefs) {

    private val sp = ctx.applicationContext.getSharedPreferences("hackkeys_clip", Context.MODE_PRIVATE)
    val items = ArrayList<String>()
    val pins = ArrayList<String>()

    init {
        for (s in (sp.getString("items", "") ?: "").split('\u0001')) if (s.isNotEmpty()) items.add(s)
        for (s in (sp.getString("pins", "") ?: "").split('\u0001')) if (s.isNotEmpty()) pins.add(s)
    }

    fun all(): List<String> = pins + items.filter { it !in pins }

    fun add(text: String) {
        if (!prefs.clipHistory) return
        val t = text.trim()
        if (t.isEmpty() || t.length > 8000) return
        items.remove(t)
        items.add(0, t)
        while (items.size > prefs.clipCap) items.removeAt(items.lastIndex)
        save()
    }

    fun isPinned(text: String) = pins.contains(text)

    fun togglePin(text: String) {
        if (pins.remove(text)) items.remove(text) else {
            items.remove(text)
            pins.add(0, text)
        }
        save()
    }

    fun remove(text: String) {
        items.remove(text)
        pins.remove(text)
        save()
    }

    fun clear(keepPins: Boolean = true) {
        items.clear()
        if (!keepPins) pins.clear()
        save()
    }

    /** Re-reads the store so a running IME sees edits made in the setup app. */
    fun reload() {
        items.clear()
        pins.clear()
        for (s in (sp.getString("items", "") ?: "").split('\u0001')) if (s.isNotEmpty()) items.add(s)
        for (s in (sp.getString("pins", "") ?: "").split('\u0001')) if (s.isNotEmpty()) pins.add(s)
    }

    /** Used by the JSON backup restore. */
    fun restore(newItems: List<String>, newPins: List<String>) {
        items.clear()
        pins.clear()
        pins.addAll(newPins.filter { it.isNotBlank() })
        items.addAll(newItems.filter { it.isNotBlank() && it !in pins })
        save()
    }

    private fun save() {
        sp.edit()
            .putString("items", items.joinToString("\u0001"))
            .putString("pins", pins.joinToString("\u0001"))
            .apply()
    }
}
