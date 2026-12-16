package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CommandListTest {
    @Test fun legacyListsKeepOrderAndRemoveDuplicates() {
        assertEquals(listOf("git", "pwd"), CommandList.decode("git\u0001pwd\u0001git\u0001"))
    }
    @Test fun recentWritesMoveToFrontAndKeepCapacity() {
        assertEquals(listOf("pwd", "git"), CommandList.add(listOf("git", "pwd", "ls"), "pwd", 2, true))
    }
    @Test fun invalidWritesPreserveExistingData() {
        assertFalse(CommandList.valid("one\u0001two"))
        assertFalse(CommandList.valid("x".repeat(8001)))
        assertEquals(listOf("git"), CommandList.add(listOf("git"), " ", 12, true))
    }
}
