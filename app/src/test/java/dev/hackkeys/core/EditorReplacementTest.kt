package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class EditorReplacementTest {
    private class Editor(var text: String = "abc", var accept: Boolean = true) : EditorReplacement.Port {
        var start = 1
        var end = 1
        override fun select(start: Int, end: Int): Boolean {
            this.start = start; this.end = end; return true
        }
        override fun selectedText(): String = text.substring(start, end)
        override fun commit(text: String): Boolean {
            if (!accept) return false
            this.text = this.text.replaceRange(start, end, text)
            return true
        }
    }
    @Test fun rejectionPreservesTextAndRestoresCursor() {
        val editor = Editor(accept = false)
        assertFalse(EditorReplacement.replace(editor, 1, "a", "bc", "abc\nabc"))
        assertEquals("abc", editor.text)
        assertEquals(1, editor.start); assertEquals(1, editor.end)
    }
    @Test fun successfulReplacementUsesTheVerifiedRange() {
        val editor = Editor()
        assertTrue(EditorReplacement.replace(editor, 1, "a", "bc", "// abc"))
        assertEquals("// abc", editor.text)
    }
    @Test fun staleCursorNeverChangesText() {
        val editor = Editor()
        assertFalse(EditorReplacement.replace(editor, 1, "x", "bc", "wrong"))
        assertEquals("abc", editor.text)
    }
    @Test fun invalidCursorFailsBeforeSelecting() {
        assertFalse(EditorReplacement.replace(Editor(), -1, "abc", "", "wrong"))
    }
}
