package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class ComposingSyncTest {
    @Test fun commitIsOnlyAcceptedWhenEditorTextMatches() {
        assertTrue(ComposingSync.commitApplied("ab ", "ab "))
        assertFalse(ComposingSync.commitApplied("ab", "ab "))
        assertFalse(ComposingSync.commitApplied(null, "ab "))
        assertFalse(ComposingSync.commitApplied("", "ab "))
    }

    @Test fun droppedLetterIsRecoveredFromEditorText() {
        // Local word "ab" was dropped by the editor, which still holds "a".
        assertEquals("a", ComposingSync.recover("a"))
        // A whole word survived but the trailing space did not.
        assertEquals("ab", ComposingSync.recover("ab"))
        assertEquals("keep", ComposingSync.recover("keep "))
        assertEquals("don't", ComposingSync.recover("say don't"))
    }

    @Test fun recoveryIsBoundedAndNeverInventsText() {
        assertEquals("", ComposingSync.recover(""))
        assertEquals("", ComposingSync.recover("123 "))
        assertEquals(38, ComposingSync.recover("a".repeat(80)).length)
        assertEquals("word", ComposingSync.recover("line\nword"))
        assertEquals("word", ComposingSync.recover("word'"))
    }
}
