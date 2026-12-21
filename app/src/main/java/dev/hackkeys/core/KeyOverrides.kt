package dev.hackkeys.core

/**
 * User-defined key remaps: `originalKey=insertedText`, stored as one
 * `\u0001`-separated preference. The replacement is inserted verbatim by the
 * IME; nothing is parsed or executed in this layer.
 */
object KeyOverrides {
    const val MAX = 16
    const val MAX_VALUE = 128

    fun validKey(key: String): Boolean =
        key.length in 1..8 && key.none { it == '=' || it == '\u0001' || it.isWhitespace() }

    fun validValue(value: String): Boolean =
        value.isNotEmpty() && value.length <= MAX_VALUE && '\u0001' !in value &&
            '\n' !in value && '\r' !in value

    fun decode(blob: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        if (blob.isEmpty()) return out
        for (row in blob.split('\u0001').take(MAX * 2)) {
            if (out.size >= MAX) break
            val at = row.indexOf('=')
            if (at <= 0) continue
            val key = row.substring(0, at)
            val value = row.substring(at + 1)
            if (validKey(key) && validValue(value)) out[key] = value
        }
        return out
    }

    fun encode(rows: Map<String, String>): String = rows.entries.asSequence()
        .filter { validKey(it.key) && validValue(it.value) }
        .take(MAX)
        .joinToString("\u0001") { "${it.key}=${it.value}" }

    /** Strict backup check: an invalid row fails the whole restore. */
    fun validBlob(blob: String): Boolean {
        if (blob.isEmpty()) return true
        val rows = blob.split('\u0001')
        if (rows.size > MAX) return false
        return rows.all { row ->
            val at = row.indexOf('=')
            at > 0 && validKey(row.substring(0, at)) && validValue(row.substring(at + 1))
        }
    }
}
