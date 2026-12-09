package dev.hackkeys.core

import android.content.Context

/** Trigger → expansion shortcuts, e.g. `gm=Günaydın`. */
class SnippetStore(ctx: Context) {

    private val sp = ctx.applicationContext.getSharedPreferences("hackkeys_snippets", Context.MODE_PRIVATE)
    val items = LinkedHashMap<String, String>()

    init {
        val raw = sp.getString("items", null)
        if (raw == null) {
            for (s in Data.defaultSnippets) parseInto(s)
            save()
        } else {
            for (s in raw.split('\u0001')) parseInto(s)
        }
    }

    private fun parseInto(row: String) {
        val ix = row.indexOf('=')
        if (ix <= 0) return
        val trigger = row.substring(0, ix).trim()
        val expansion = row.substring(ix + 1)
        if (trigger.isNotEmpty()) items[trigger] = expansion
    }

    fun expand(token: String): String? {
        items[token]?.let { return it }
        // Triggers are matched case-insensitively so `GM` expands like `gm`.
        val lower = token.lowercase()
        for ((k, v) in items) if (k.lowercase() == lower) return v
        return null
    }

    fun add(trigger: String, expansion: String): Boolean {
        val t = trigger.trim()
        if (t.isEmpty() || t.contains(' ') || expansion.isEmpty()) return false
        items[t] = expansion
        save()
        return true
    }

    fun remove(trigger: String) {
        items.remove(trigger)
        save()
    }

    /** Re-reads the store so a running IME sees edits made in the setup app. */
    fun reload() {
        items.clear()
        for (s in (sp.getString("items", "") ?: "").split('\u0001')) parseInto(s)
    }

    /** Used by the JSON backup restore; drops the defaults for exactly what was saved. */
    fun replaceAll(rows: Map<String, String>) {
        items.clear()
        items.putAll(rows.filter { it.key.isNotBlank() && it.value.isNotEmpty() })
        save()
    }

    /** Restores the shipped defaults for the reset action. */
    fun reset() {
        sp.edit().clear().apply()
        items.clear()
        for (s in Data.defaultSnippets) parseInto(s)
        save()
    }

    private fun save() {
        sp.edit().putString(
            "items",
            items.entries.joinToString("\u0001") { "${it.key}=${it.value}" },
        ).apply()
    }
}
