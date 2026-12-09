package dev.hackkeys.ime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeysTest {

    @Test
    fun letterDetectionOnlyMatchesSingleLetters() {
        assertTrue(Keys.ch('a').isLetter)
        assertTrue(Keys.ch('ğ').isLetter)
        assertFalse(Keys.ch('1').isLetter)
        assertFalse(Keys.space().isLetter)
        assertFalse(Keys.str("ab").isLetter)
    }

    @Test
    fun characterKeyCarriesAlternatives() {
        val key = Keys.ch('a', "áà")
        assertEquals(KeyKind.CHAR, key.kind)
        assertEquals("áà", key.alt)
    }

    @Test
    fun backspaceIsARepeatingKey() {
        val key = Keys.backspace()
        assertEquals(KeyKind.BACKSPACE, key.kind)
        assertTrue(key.repeat)
    }

    @Test
    fun modifiersUseTheirOwnKinds() {
        assertEquals(KeyKind.SHIFT, Keys.shift().kind)
        assertEquals(KeyKind.CTRL, Keys.mod("Ctrl", KeyKind.CTRL).kind)
        assertEquals(KeyKind.GAP, Keys.gap().kind)
    }

    @Test
    fun ctrlActionsAreMarkedAsMetaCtrl() {
        assertTrue(Keys.ctrl("^C", 31).metaCtrl)
        assertFalse(Keys.action("Esc", 111).metaCtrl)
    }
}
