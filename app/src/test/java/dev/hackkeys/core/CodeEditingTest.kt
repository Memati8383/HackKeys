package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CodeEditingTest {
    @Test fun bracesOpenAnIndentedBlock() {
        assertEquals(CodeEditing.Insertion("\n    \n  ", 3), CodeEditing.newline("  if (ok) {", "}"))
    }
    @Test fun pythonAndTabsContinueAtTheRightDepth() {
        assertEquals(CodeEditing.Insertion("\n\t\t"), CodeEditing.newline("\tif ok:", ""))
        assertEquals(CodeEditing.Insertion("\n  "), CodeEditing.newline("  value", ""))
    }
    @Test fun selectionIndentPreservesFinalLineBoundary() {
        assertEquals("  a\n  b\n", CodeEditing.indentSelection("a\nb\n", false))
        assertEquals("a\nb\nc", CodeEditing.indentSelection("  a\n\tb\n c", true))
    }
    @Test fun commentsToggleWithoutLosingIndentation() {
        val source = "  one\n\n\ttwo\n"
        val commented = "  // one\n\n\t// two\n"
        assertEquals(commented, CodeEditing.toggleComment(source))
        assertEquals(source, CodeEditing.toggleComment(commented))
    }
    @Test fun mixedCommentsAreAddedRatherThanStripped() {
        assertEquals("// // one\n// two", CodeEditing.toggleComment("// one\ntwo"))
    }
}
