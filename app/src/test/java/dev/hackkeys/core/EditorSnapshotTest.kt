package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class EditorSnapshotTest {
    private val initial = EditorSnapshot(null, "before", "after")
    @Test fun unchangedContextCanBeApplied() { assertTrue(initial.matches(initial.copy())) }
    @Test fun externalChangesAtSameCursorAreRejected() {
        assertFalse(initial.matches(initial.copy(before = "changed")))
        assertFalse(initial.matches(initial.copy(after = "changed")))
        assertFalse(initial.matches(initial.copy(selected = "new selection")))
    }
    @Test fun editorsThatCannotProvideContextFailClosed() {
        assertFalse(EditorSnapshot(null, null, "").matches(EditorSnapshot(null, null, "")))
        assertFalse(EditorSnapshot(null, "", null).matches(EditorSnapshot(null, "", null)))
    }
    @Test fun emptyDocumentIsValidContext() {
        val empty = EditorSnapshot(null, "", "")
        assertTrue(empty.matches(empty))
    }
}
