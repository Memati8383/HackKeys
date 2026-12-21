package dev.hackkeys.core

/**
 * Extra package names treated as terminals in addition to the built-in list.
 * Stored comma-separated so a backup stays readable.
 */
object TerminalPackages {
    const val MAX = 100
    const val MAX_BLOB = 4000
    private val pattern = Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")

    fun valid(name: String): Boolean = name.length in 3..200 && pattern.matches(name)

    fun decode(blob: String): List<String> = blob.take(MAX_BLOB).split(',')
        .map { it.trim() }
        .filter { valid(it) }
        .distinct()
        .take(MAX)

    fun encode(names: List<String>): String =
        names.filter { valid(it) }.distinct().take(MAX).joinToString(",")

    fun toggle(names: List<String>, name: String): List<String> {
        val clean = decode(encode(names))
        if (!valid(name)) return clean
        if (name in clean) return clean - name
        if (clean.size >= MAX) return clean
        return clean + name
    }
}
