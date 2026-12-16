package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CorrectionUndoTest {
    @Test fun immediateBackspaceRestoresOriginalOnce() {
        val undo = CorrectionUndo()
        undo.remember("helo", "hello")
        assertEquals(6, undo.expectedLength())
        assertEquals(CorrectionUndo.Replacement(6, "helo"), undo.take("hello "))
        assertNull(undo.take("hello "))
    }
    @Test fun changedEditorTextCannotBeReplaced() {
        val undo = CorrectionUndo()
        undo.remember("helo", "hello")
        assertNull(undo.take("world "))
        assertNull(undo.take("hello "))
    }
    @Test fun unchangedWordsAndInvalidatedSessionsHaveNoUndo() {
        val undo = CorrectionUndo()
        undo.remember("hello", "hello")
        assertNull(undo.take("hello "))
        undo.remember("a", "expanded text")
        undo.clear()
        assertNull(undo.take("expanded text "))
    }
}
