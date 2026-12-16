package dev.hackkeys.core

/** Validated legacy name=value records shared by snippets and macros. */
class NamedTextModel(private val tokenNames: Boolean = false) {
    private val records = LinkedHashMap<String, String>()
    val items: Map<String, String> get() = records.toMap()

    fun put(name: String, body: String): Boolean {
        val key = name.trim()
        if (!valid(key, body) || (key !in records && records.size >= MAX_RECORDS)) return false
        records[key] = body
        return true
    }

    fun remove(name: String): Boolean = records.remove(name) != null
    fun update(original: String, name: String, body: String): Boolean {
        val key = name.trim()
        if (original !in records || !valid(key, body) || (key != original && key in records)) return false
        val updated = LinkedHashMap<String, String>()
        for ((oldKey, oldBody) in records) {
            if (oldKey == original) updated[key] = body else updated[oldKey] = oldBody
        }
        records.clear()
        records.putAll(updated)
        return true
    }
    fun clear() = records.clear()

    fun replace(rows: Map<String, String>) {
        records.clear()
        for ((name, body) in rows) put(name, body)
    }

    fun decode(blob: String) {
        records.clear()
        for (row in blob.take(MAX_BLOB).splitToSequence('\u0001').take(MAX_RECORDS)) {
            val separator = row.indexOf('=')
            if (separator > 0) put(row.substring(0, separator), row.substring(separator + 1))
        }
    }

    fun encode(): String = records.entries.joinToString("\u0001") { "${it.key}=${it.value}" }

    fun expand(token: String): String? {
        records[token]?.let { return it }
        return records.entries.firstOrNull { it.key.equals(token, ignoreCase = true) }?.value
    }

    private fun valid(name: String, body: String): Boolean =
        name.isNotEmpty() && name.length <= 128 && '=' !in name && '\u0001' !in name &&
            (!tokenNames || name.none { it.isWhitespace() }) &&
            body.isNotEmpty() && body.length <= 8000 && '\u0001' !in body

    private companion object {
        const val MAX_RECORDS = 500
        const val MAX_BLOB = 4_100_000
    }
}
