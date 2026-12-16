package dev.hackkeys.core

/**
 * Reconciles the IME's local composing buffer with the editor.
 *
 * A remote InputConnection can answer `true` even when the editor drops the
 * write, so return values alone are not proof. The only trustworthy source is
 * the text the editor reports before the cursor.
 */
object ComposingSync {
    /** Letters/apostrophes directly before the cursor, bounded to a word. */
    fun recover(actual: String): String =
        actual.takeLast(38)
            .trimEnd { !it.isLetter() && it != '\'' }
            .takeLastWhile { it.isLetter() || it == '\'' }
            .trimStart('\'')
            .removeSuffix("'")

    /** True when the editor really contains the text the IME believes it wrote. */
    fun commitApplied(actualBeforeCursor: String?, expected: String): Boolean =
        actualBeforeCursor == expected
}
