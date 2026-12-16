package dev.hackkeys.core

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModifierStateTest {

    @Test fun noModifiersMeansNoMetaBits() {
        assertEquals(0, ModifierState.meta(false, false, false, false, false))
    }

    @Test fun leftAndRightControlAreDifferentBits() {
        val left = ModifierState.meta(ctrl = true, ctrlRight = false, alt = false, altRight = false, shift = false)
        val right = ModifierState.meta(ctrl = true, ctrlRight = true, alt = false, altRight = false, shift = false)
        assertTrue(left and KeyEvent.META_CTRL_ON != 0)
        assertTrue(left and KeyEvent.META_CTRL_LEFT_ON != 0)
        assertEquals(0, left and KeyEvent.META_CTRL_RIGHT_ON)
        assertTrue(right and KeyEvent.META_CTRL_RIGHT_ON != 0)
        assertEquals(0, right and KeyEvent.META_CTRL_LEFT_ON)
    }

    @Test fun rightAltKeepsItsSide() {
        val meta = ModifierState.meta(ctrl = false, ctrlRight = false, alt = true, altRight = true, shift = false)
        assertTrue(meta and KeyEvent.META_ALT_ON != 0)
        assertTrue(meta and KeyEvent.META_ALT_RIGHT_ON != 0)
        assertEquals(0, meta and KeyEvent.META_ALT_LEFT_ON)
    }

    @Test fun ctrlShiftLetterCarriesBothModifiers() {
        val meta = ModifierState.meta(ctrl = true, ctrlRight = false, alt = false, altRight = false, shift = true)
        assertTrue(meta and KeyEvent.META_CTRL_ON != 0)
        assertTrue(meta and KeyEvent.META_SHIFT_ON != 0)
        assertTrue(meta and KeyEvent.META_CTRL_LEFT_ON != 0)
    }

    @Test fun statusLabelShowsThePressedSide() {
        assertEquals("", ModifierState.label(false, false, false, false, false, false))
        assertEquals("⌃R ⇧", ModifierState.label(true, true, false, false, true, false))
        assertEquals("⌥R ⇪", ModifierState.label(false, false, true, true, false, true))
    }
}
