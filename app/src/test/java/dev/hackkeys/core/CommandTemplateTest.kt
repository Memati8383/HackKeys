package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CommandTemplateTest {
    @Test fun cursorMovesAcrossCodePointsNotSurrogateHalves() {
        assertEquals(CommandTemplate.Insertion("echo 😀 tail", 6), CommandTemplate.parse("echo ¦😀 tail"))
    }
    @Test fun firstMarkerWinsAndAllMarkersAreRemoved() {
        assertEquals(CommandTemplate.Insertion("abc", 2), CommandTemplate.parse("a¦b¦c"))
        assertEquals(CommandTemplate.Insertion("abc", 0), CommandTemplate.parse("abc"))
    }
    @Test fun longTailsAreNotSilentlyTruncated() {
        assertEquals(200, CommandTemplate.parse("¦" + "x".repeat(200)).moveLeft)
    }
}
