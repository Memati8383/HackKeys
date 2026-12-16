package dev.hackkeys.core

/** Legacy-compatible command lists, with bounded writes and stable ordering. */
object CommandList {
    const val MAX_LENGTH = 8000
    fun decode(blob: String): List<String> = blob.split('\u0001').filter { it.isNotBlank() }.distinct()
    fun valid(command: String): Boolean = command.isNotBlank() && command.length <= MAX_LENGTH && '\u0001' !in command
    fun add(existing: List<String>, command: String, capacity: Int, newestFirst: Boolean): List<String> {
        if (!valid(command)) return existing.toList()
        val result = existing.filter { it != command }.toMutableList()
        if (newestFirst) result.add(0, command) else result.add(command)
        return result.take(capacity.coerceIn(1, 500))
    }
}
