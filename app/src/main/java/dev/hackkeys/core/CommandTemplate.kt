package dev.hackkeys.core

/** Cursor-marker parsing without executing or expanding the command itself. */
object CommandTemplate {
    data class Insertion(val text: String, val moveLeft: Int)
    fun parse(command: String): Insertion {
        val marker = command.indexOf('¦')
        if (marker < 0) return Insertion(command, 0)
        val text = command.replace("¦", "")
        return Insertion(text, text.codePointCount(marker, text.length))
    }
}
