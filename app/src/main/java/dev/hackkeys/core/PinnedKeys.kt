package dev.hackkeys.core

/**
 * Macro names pinned to the keyboard's own tool-row page, stored as a single
 * `\u0001`-separated preference. Names stay plain text: the macro itself lives in
 * the macro store, so renaming or deleting it never duplicates its body.
 */
object PinnedKeys {

    const val MAX = 6

    fun validName(name: String): Boolean =
        name.isNotEmpty() && name.length <= 128 && '\u0001' !in name

    fun decode(blob: String): List<String> =
        if (blob.isEmpty()) emptyList()
        else blob.split('\u0001').filter { validName(it) }.distinct().take(MAX)

    fun encode(names: List<String>): String =
        names.filter { validName(it) }.distinct().take(MAX).joinToString("\u0001")

    /** Adds or removes [name]; returns the list unchanged when it cannot be stored. */
    fun toggle(names: List<String>, name: String): List<String> {
        val clean = decode(encode(names))
        if (!validName(name)) return clean
        if (name in clean) return clean - name
        if (clean.size >= MAX) return clean
        return clean + name
    }
}
