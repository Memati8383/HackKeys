package dev.hackkeys.core

/** Replace with one text mutation; never delete the original before committing. */
object EditorReplacement {
    interface Port {
        fun select(start: Int, end: Int): Boolean
        fun selectedText(): String?
        fun commit(text: String): Boolean
    }

    fun replace(port: Port, cursor: Int, left: String, right: String, replacement: String): Boolean {
        if (cursor < left.length) return false
        val start = cursor - left.length
        return try {
            if (!port.select(start, cursor + right.length)) return false
            if (port.selectedText().orEmpty() != left + right) {
                port.select(cursor, cursor)
                false
            } else if (!port.commit(replacement)) {
                port.select(cursor, cursor)
                false
            } else true
        } catch (_: Exception) {
            runCatching { port.select(cursor, cursor) }
            false
        }
    }
}
