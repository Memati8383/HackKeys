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

    fun expand(token: String): String? = items[token]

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

    private fun save() {
        sp.edit().putString(
            "items",
            items.entries.joinToString("\u0001") { "${it.key}=${it.value}" },
        ).apply()
    }
}
