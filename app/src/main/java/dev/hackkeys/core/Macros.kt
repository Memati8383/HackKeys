package dev.hackkeys.core

import android.content.Context

/** Named sequences; playback syntax is interpreted by the input adapter. */
class Macros(ctx: Context) {
    private val storage = ctx.applicationContext.getSharedPreferences("hackkeys_macros", Context.MODE_PRIVATE)
    private val model = NamedTextModel()
    val items: Map<String, String> get() = model.items

    init { if (storage.contains("items")) reload() else reset() }

    fun reload() { model.decode(storage.getString("items", "").orEmpty()) }

    fun save(name: String, body: String): Boolean {
        if (!model.put(name, body)) return false
        persist()
        return true
    }

    fun remove(name: String) { if (model.remove(name)) persist() }
    fun update(original: String, name: String, body: String): Boolean {
        if (!model.update(original, name, body)) return false
        persist()
        return true
    }
    fun replaceAll(rows: Map<String, String>) { model.replace(rows); persist() }
    fun reset() {
        model.decode("git durum=git status{ENTER}\u0001temizle=clear{ENTER}\u0001tarih=date{ENTER}")
        persist()
    }

    fun suggestName(body: String): String {
        val base = body.replace(Regex("\\{[A-Z0-9+]+\\}"), " ")
            .splitToSequence(Regex("\\s+")).filter { it.isNotEmpty() }.take(3)
            .joinToString(" ").ifEmpty { "Makro" }
            .replace('=', '-').replace('\u0001', ' ')
        var name = base.take(24)
        var index = 2
        val names = model.items.keys
        while (name in names) name = "${base.take(20)} ${index++}"
        return name
    }

    private fun persist() { storage.edit().putString("items", model.encode()).apply() }
}
