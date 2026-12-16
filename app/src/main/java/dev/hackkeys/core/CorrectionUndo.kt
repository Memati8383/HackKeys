package dev.hackkeys.core

/** One-shot correction undo, never persisted or shared between input sessions. */
class CorrectionUndo {
    data class Replacement(val deleteBefore: Int, val original: String)
    private var replacement: Pair<String, String>? = null
    fun remember(typed: String, committed: String) {
        replacement = if (typed != committed) typed to committed else null
    }
    fun clear() { replacement = null }
    fun take(beforeCursor: String): Replacement? {
        val result = peek(beforeCursor)
        clear()
        return result
    }
    fun peek(beforeCursor: String): Replacement? {
        val saved = replacement ?: return null
        val suffix = saved.second + " "
        if (beforeCursor != suffix) return null
        return Replacement(suffix.length, saved.first)
    }
    fun expectedLength(): Int = replacement?.second?.length?.plus(1) ?: 0
}
