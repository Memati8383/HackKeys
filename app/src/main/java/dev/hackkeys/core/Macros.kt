package dev.hackkeys.core

import android.content.Context

/**
 * Named key sequences. A macro is a plain string where `{TOKEN}` placeholders stand
 * for special keys, so it can be typed, edited and backed up as text:
 *
 * ```
 * git add -A && git commit -m "{ENTER}
 * ```
 *
 * Supported tokens: `{ENTER}` `{TAB}` `{ESC}` `{BACKSPACE}` `{DEL}` `{LEFT}`
 * `{RIGHT}` `{UP}` `{DOWN}` `{HOME}` `{END}` and `{CTRL+C}` style combinations.
 */
class Macros(ctx: Context) {

    private val sp = ctx.applicationContext.getSharedPreferences("hackkeys_macros", Context.MODE_PRIVATE)
    val items = LinkedHashMap<String, String>()

    init {
        reload()
        if (items.isEmpty()) {
            for (row in DEFAULTS) parseInto(row)
            save()
        }
    }

    private fun parseInto(row: String) {
        val ix = row.indexOf('=')
        if (ix <= 0) return
        val name = row.substring(0, ix).trim()
        val body = row.substring(ix + 1)
        if (name.isNotEmpty() && body.isNotEmpty()) items[name] = body
    }

    fun reload() {
        items.clear()
        for (s in (sp.getString("items", "") ?: "").split('\u0001')) parseInto(s)
    }

    fun save(name: String, body: String): Boolean {
        val n = name.trim()
        if (n.isEmpty() || body.isEmpty()) return false
        items[n] = body
        save()
        return true
    }

    fun remove(name: String) {
        if (items.remove(name) != null) save()
    }

    /** A short, human-name derived from what was recorded. */
    fun suggestName(body: String): String {
        val flat = body.replace(Regex("\\{[A-Z0-9+]+\\}"), " ")
            .replace('\n', ' ')
            .trim()
        val words = flat.split(Regex("\\s+")).filter { it.isNotEmpty() }.take(3)
        val base = if (words.isEmpty()) "Makro" else words.joinToString(" ")
        var name = base.take(24)
        var n = 2
        while (items.containsKey(name)) {
            name = "${base.take(20)} $n"
            n++
        }
        return name
    }

    private fun save() {
        sp.edit()
            .putString("items", items.entries.joinToString("\u0001") { "${it.key}=${it.value}" })
            .apply()
    }

    private companion object {
        val DEFAULTS = listOf(
            "git durum=git status{ENTER}",
            "temizle=clear{ENTER}",
            "tarih=date{ENTER}",
        )
    }
}
