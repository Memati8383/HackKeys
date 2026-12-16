package dev.hackkeys.core

/** Bounded, editor-independent transformations. Offsets use Android's UTF-16 units. */
object CodeEditing {
    data class Insertion(val text: String, val moveLeft: Int = 0)
    data class LineSpan(val left: String, val right: String) {
        val text: String get() = left + right
    }
    data class Deletion(val before: Int, val after: Int)

    fun deleteLine(span: LineSpan, preceding: String, following: String): Deletion {
        val nextBreak = if (following.startsWith('\n')) 1 else 0
        val previousBreak = if (nextBreak != 0) 0 else when {
            preceding.endsWith("\r\n") -> 2
            preceding.endsWith('\n') -> 1
            else -> 0
        }
        return Deletion(span.left.length + previousBreak, span.right.length + nextBreak)
    }

    /** Null means a full logical line could not be fetched: never rewrite a fragment. */
    fun lineSpan(before: String, after: String, window: Int): LineSpan? {
        require(window > 0 && before.length <= window && after.length <= window)
        if ((before.length == window && '\n' !in before) ||
            (after.length == window && '\n' !in after)) return null
        return LineSpan(before.substringAfterLast('\n'), after.substringBefore('\n'))
    }

    fun surround(text: String, opener: Char): String {
        val closer = when (opener) {
            '(' -> ')'; '[' -> ']'; '{' -> '}'; '<' -> '>'
            '\'' -> '\''; '"' -> '"'; '`' -> '`'
            else -> throw IllegalArgumentException("Unsupported wrapper")
        }
        return "$opener$text$closer"
    }

    fun newline(before: String, after: String): Insertion {
        val line = before.substringAfterLast('\n')
        val indent = line.takeWhile { it == ' ' || it == '\t' }
        val unit = if ('\t' in indent) "\t" else "  "
        val opener = line.trimEnd().lastOrNull()
        val closer = when (opener) { '{' -> '}'; '[' -> ']'; '(' -> ')'; else -> null }
        val extra = closer != null || line.trimEnd().endsWith(":")
        if (closer != null && after.startsWith(closer)) {
            val tail = "\n$indent"
            return Insertion("\n$indent$unit$tail", tail.length)
        }
        return Insertion("\n$indent${if (extra) unit else ""}")
    }

    fun indentSelection(text: String, remove: Boolean): String = mapLines(text) { line ->
        if (!remove) "  $line" else when {
            line.startsWith('\t') -> line.drop(1)
            else -> line.drop(line.takeWhile { it == ' ' }.length.coerceAtMost(2))
        }
    }

    fun toggleComment(text: String): String {
        val nonBlank = text.split('\n').filter { it.isNotBlank() }
        val remove = nonBlank.isNotEmpty() && nonBlank.all { it.trimStart().startsWith("//") }
        return mapLines(text) { line ->
            if (line.isBlank()) line else {
                val prefix = line.takeWhile { it == ' ' || it == '\t' }
                val body = line.substring(prefix.length)
                if (remove) prefix + body.removePrefix("//").removePrefix(" ")
                else "$prefix// $body"
            }
        }
    }

    private fun mapLines(text: String, transform: (String) -> String): String {
        // A selection ending at the next line's start must not change that line.
        val trailing = text.endsWith('\n')
        val body = if (trailing) text.dropLast(1) else text
        return body.split('\n').joinToString("\n", transform = transform) + if (trailing) "\n" else ""
    }
}
