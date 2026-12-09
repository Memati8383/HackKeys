package dev.hackkeys.core

import android.content.Context

/**
 * Clipboard history. Entries carry a timestamp so a lifetime can be enforced
 * (0 = keep until cleared). Pinned entries never expire.
 *
 * Stored format per entry: `at\u0002text`; entries written by older versions have no
 * timestamp and are treated as permanent.
 */
class ClipboardStore(ctx: Context, private val prefs: Prefs) {

    private data class Entry(val at: Long, val text: String)

    private val sp = ctx.applicationContext.getSharedPreferences("hackkeys_clip", Context.MODE_PRIVATE)
    private val entries = ArrayList<Entry>()
    val pins = ArrayList<String>()

    init {
        reload()
    }

    fun all(): List<String> {
        prune()
        return pins + entries.map { it.text }.filter { it !in pins }
    }

    fun add(text: String) {
        if (!prefs.clipHistory || prefs.incognito) return
        val t = text.trim()
        if (t.isEmpty() || t.length > 8000) return
        prune()
        entries.removeAll { it.text == t }
        entries.add(0, Entry(System.currentTimeMillis(), t))
        val cap = prefs.clipCap
        while (entries.size > cap) entries.removeAt(entries.lastIndex)
        save()
    }

    fun isPinned(text: String) = pins.contains(text)

    /** Unpinned history texts, newest first (used by the backup export). */
    fun items(): List<String> = entries.map { it.text }.filter { it !in pins }

    fun togglePin(text: String) {
        if (pins.remove(text)) {
            entries.removeAll { it.text == text }
        } else {
            entries.removeAll { it.text == text }
            pins.add(0, text)
        }
        save()
    }

    fun remove(text: String) {
        entries.removeAll { it.text == text }
        pins.remove(text)
        save()
    }

    fun clear(keepPins: Boolean = true) {
        entries.clear()
        if (!keepPins) pins.clear()
        save()
    }

    /** Re-reads the store so a running IME sees edits made in the setup app. */
    fun reload() {
        entries.clear()
        pins.clear()
        for (s in (sp.getString("pins", "") ?: "").split('\u0001')) if (s.isNotEmpty()) pins.add(s)
        for (s in (sp.getString("items", "") ?: "").split('\u0001')) {
            if (s.isEmpty()) continue
            val ix = s.indexOf('\u0002')
            if (ix > 0) {
                val at = s.substring(0, ix).toLongOrNull() ?: 0L
                entries.add(Entry(at, s.substring(ix + 1)))
            } else {
                entries.add(Entry(0L, s))
            }
        }
        prune()
    }

    /** Used by the JSON backup restore. */
    fun restore(newItems: List<String>, newPins: List<String>) {
        entries.clear()
        pins.clear()
        pins.addAll(newPins.filter { it.isNotBlank() })
        val now = System.currentTimeMillis()
        for (t in newItems) if (t.isNotBlank() && t !in pins) entries.add(Entry(now, t))
        save()
    }

    private fun prune() {
        val ttl = prefs.clipTtl
        if (ttl <= 0) return
        val cut = System.currentTimeMillis() - ttl * 60_000L
        val before = entries.size
        entries.removeAll { it.at in 1..cut }
        if (entries.size != before) save()
    }

    private fun save() {
        sp.edit()
            .putString("items", entries.joinToString("\u0001") { "${it.at}\u0002${it.text}" })
            .putString("pins", pins.joinToString("\u0001"))
            .apply()
    }
}
