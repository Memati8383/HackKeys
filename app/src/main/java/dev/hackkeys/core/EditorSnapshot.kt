package dev.hackkeys.core

/** A bounded optimistic guard, not an atomic transaction with the remote editor. */
data class EditorSnapshot(val selected: String?, val before: String?, val after: String?) {
    val hasContext: Boolean get() = before != null && after != null
    fun matches(other: EditorSnapshot): Boolean = hasContext && this == other
}
