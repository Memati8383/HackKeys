package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class ClipboardHistoryTest {
    @Test fun originalWhitespaceAndNewestFirstArePreserved() {
        val history = ClipboardHistory { 1000L }
        history.add("  code\n", 2)
        history.add("second", 2)
        history.add("  code\n", 2)
        assertEquals(listOf("  code\n", "second"), history.all())
    }

    @Test fun pinsAreUniqueAndUnpinReturnsToHistory() {
        val history = ClipboardHistory()
        history.add("code", 2)
        history.togglePin("code", 2)
        history.add("code", 2)
        assertEquals(listOf("code"), history.all())
        assertTrue(history.items().isEmpty())
        history.togglePin("code", 2)
        assertFalse(history.isPinned("code"))
        assertEquals(listOf("code"), history.items())
    }

    @Test fun ttlExpiresAtBoundaryButNotPins() {
        var now = 100_000L
        val history = ClipboardHistory { now }
        history.add("ephemeral", 2)
        history.togglePin("keep", 2)
        now += 59_999L
        assertFalse(history.prune(1))
        now++
        assertTrue(history.prune(1))
        assertEquals(listOf("keep"), history.all())
    }

    @Test fun legacyAndMalformedTimestampRemainReadable() {
        val history = ClipboardHistory { 200_000L }
        history.decode(ClipboardHistory.Snapshot("old\u0001not-a-number\u0002text", ""), 40)
        assertEquals(listOf("old", "not-a-number\u0002text"), history.items())
        assertTrue(history.prune(1))
        assertTrue(history.all().isEmpty())
    }

    @Test fun serializedContentRoundTripsIncludingTimestampDelimiter() {
        val history = ClipboardHistory { 100_000L }
        history.add("  a\u0002b\n", 40)
        history.togglePin("pin", 40)
        val restored = ClipboardHistory { 100_000L }
        restored.decode(history.snapshot(), 40)
        assertEquals(history.snapshot(), restored.snapshot())
    }

    @Test fun badValuesCannotSplitStorageRecords() {
        val history = ClipboardHistory()
        assertFalse(history.add("bad\u0001value", 40))
        assertFalse(history.togglePin(" ", 40))
        assertFalse(history.add("x".repeat(8001), 40))
        assertTrue(history.all().isEmpty())
    }

    @Test fun restoreValidatesBeforeApplyingCapacity() {
        val history = ClipboardHistory()
        history.restore(listOf("", "a", "a", "b", "c"), listOf(" ", "pin", "pin"), 2)
        assertEquals(listOf("pin", "a", "b"), history.all())
    }

    @Test fun clearCanRetainOrDeletePins() {
        val history = ClipboardHistory()
        history.add("copy", 40)
        history.togglePin("pin", 40)
        history.clear(true)
        assertEquals(listOf("pin"), history.all())
        history.clear(false)
        assertTrue(history.all().isEmpty())
    }

    @Test fun strictImportRejectsTruncationWithoutChangingExistingData() {
        val history = ClipboardHistory()
        history.add("keep", 2)
        val before = history.snapshot()
        assertThrows(IllegalArgumentException::class.java) {
            history.validateRestore(listOf("a", "b", "c"), emptyList(), 2)
        }
        assertEquals(before, history.snapshot())
    }

    @Test fun strictImportAcceptsDuplicatesWithoutCountingThemTwice() {
        ClipboardHistory().validateRestore(listOf("pin", "a", "a"), listOf("pin", "pin"), 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun strictImportRejectsMalformedRecords() {
        ClipboardHistory().validateRestore(listOf("bad\u0001entry"), emptyList(), 40)
    }
}
