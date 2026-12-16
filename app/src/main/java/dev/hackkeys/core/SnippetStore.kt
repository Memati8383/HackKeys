package dev.hackkeys.core

import android.content.Context

/** Android adapter for user-defined trigger expansions. */
class SnippetStore(ctx: Context) {
    private val storage = ctx.applicationContext.getSharedPreferences("hackkeys_snippets", Context.MODE_PRIVATE)
    private val model = NamedTextModel(tokenNames = true)
    val items: Map<String, String> get() = model.items

    init { if (storage.contains("items")) reload() else reset() }

    fun expand(token: String): String? = model.expand(token)

    fun add(trigger: String, expansion: String): Boolean {
        if (!model.put(trigger, expansion)) return false
        save()
        return true
    }

    fun remove(trigger: String) { if (model.remove(trigger)) save() }
    fun update(original: String, trigger: String, expansion: String): Boolean {
        if (!model.update(original, trigger, expansion)) return false
        save()
        return true
    }
    fun reload() { model.decode(storage.getString("items", "").orEmpty()) }
    fun replaceAll(rows: Map<String, String>) { model.replace(rows); save() }
    fun reset() { model.decode(Data.defaultSnippets.joinToString("\u0001")); save() }
    private fun save() { storage.edit().putString("items", model.encode()).apply() }
}
