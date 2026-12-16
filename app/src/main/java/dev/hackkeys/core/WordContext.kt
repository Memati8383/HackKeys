package dev.hackkeys.core

/** Recover context from the editor, not from the timing of selection callbacks. */
object WordContext {
    fun previous(before: String): String? {
        if (before.isEmpty() || !before.last().isWhitespace()) return null
        val end = before.indexOfLast { !it.isWhitespace() } + 1
        if (end == 0 || before.substring(end).any { it == '\n' || it == '\r' }) return null
        var start = end
        while (start > 0) {
            val c = before[start - 1]
            if (c.isLetter()) { start--; continue }
            // Internal apostrophes belong to the word (don't, can't, Ankara'da);
            // a leading one is a quote, not part of the previous word.
            if (c == '\'' && start - 1 > 0 && before[start - 2].isLetter()) { start--; continue }
            break
        }
        if (start > 0 && (before[start - 1].isDigit() || before[start - 1] in "'_@")) return null
        if (start == end || (start == 0 && before.length >= 256)) return null
        return before.substring(start, end).trimEnd('\'').takeIf { it.length <= 38 && it.isNotEmpty() }
    }
}
