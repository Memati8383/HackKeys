package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class LineEditingTest {
    @Test fun deletionPrefersFollowingNewlineAndKeepsAdjacentLines() {
        val span = CodeEditing.LineSpan("ab", "cd")
        assertEquals(CodeEditing.Deletion(2, 3), CodeEditing.deleteLine(span, "\n", "\n"))
        assertEquals(CodeEditing.Deletion(3, 2), CodeEditing.deleteLine(span, "\n", ""))
        assertEquals(CodeEditing.Deletion(4, 2), CodeEditing.deleteLine(span, "\r\n", ""))
        assertEquals(CodeEditing.Deletion(2, 2), CodeEditing.deleteLine(span, "", ""))
    }
    @Test fun deletingBlankLinesHasNoOffByOne() {
        val empty = CodeEditing.LineSpan("", "")
        assertEquals(CodeEditing.Deletion(0, 1), CodeEditing.deleteLine(empty, "\n", "\n"))
        assertEquals(CodeEditing.Deletion(1, 0), CodeEditing.deleteLine(empty, "\n", ""))
        assertEquals(CodeEditing.Deletion(0, 0), CodeEditing.deleteLine(empty, "", ""))
    }
    @Test fun lineBoundsIgnoreAdjacentLines() {
        assertEquals(CodeEditing.LineSpan("ab", "cd"), CodeEditing.lineSpan("prev\nab", "cd\nnext", 32))
        assertEquals(CodeEditing.LineSpan("", ""), CodeEditing.lineSpan("\n", "\n", 32))
    }
    @Test fun truncatedLinesAreNeverRewritten() {
        assertNull(CodeEditing.lineSpan("abcd", "", 4))
        assertNull(CodeEditing.lineSpan("", "abcd", 4))
        assertEquals(CodeEditing.LineSpan("bcd", ""), CodeEditing.lineSpan("\nbcd", "", 4))
    }
    @Test fun wrappersPreserveMultilineAndUnicodeContent() {
        val input = "a\n😀"
        for ((open, close) in listOf('(' to ')', '[' to ']', '{' to '}', '<' to '>', '"' to '"', '\'' to '\'', '`' to '`')) {
            assertEquals("$open$input$close", CodeEditing.surround(input, open))
        }
        assertEquals("()", CodeEditing.surround("", '('))
    }
    @Test(expected = IllegalArgumentException::class) fun invalidWrapperIsRejected() {
        CodeEditing.surround("text", 'x')
    }
}
