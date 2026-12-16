package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinnedKeysTest {

    @Test fun toggleAddsAndRemovesInTapOrder() {
        var pins = PinnedKeys.toggle(emptyList(), "git durum")
        pins = PinnedKeys.toggle(pins, "temizle")
        assertEquals(listOf("git durum", "temizle"), pins)
        pins = PinnedKeys.toggle(pins, "git durum")
        assertEquals(listOf("temizle"), pins)
    }

    @Test fun capIsSixPins() {
        var pins = emptyList<String>()
        for (i in 1..8) pins = PinnedKeys.toggle(pins, "m$i")
        assertEquals(6, pins.size)
        assertEquals("m6", pins.last())
        assertEquals(PinnedKeys.encode(pins), PinnedKeys.encode(PinnedKeys.toggle(pins, "m9")))
    }

    @Test fun invalidNamesAreIgnored() {
        assertFalse(PinnedKeys.validName(""))
        assertFalse(PinnedKeys.validName("a\u0001b"))
        assertTrue(PinnedKeys.validName("pwd"))
        assertEquals(emptyList<String>(), PinnedKeys.toggle(emptyList(), ""))
        assertEquals(listOf("pwd"), PinnedKeys.decode("pwd\u0001\u0001pwd"))
    }

    @Test fun roundTripKeepsUniqueValidNames() {
        val encoded = PinnedKeys.encode(listOf("a", "b", "a"))
        assertEquals("a\u0001b", encoded)
        assertEquals(listOf("a", "b"), PinnedKeys.decode(encoded))
    }
}
