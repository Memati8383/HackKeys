package dev.hackkeys.core

import android.text.InputType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputRulesTest {
    @org.junit.Test fun literalFieldsDoNotUseProseFeatures() {
        org.junit.Assert.assertTrue(InputRules.allowsProse(android.text.InputType.TYPE_CLASS_TEXT))
        for (variation in listOf(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            android.text.InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            android.text.InputType.TYPE_TEXT_VARIATION_URI,
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
            org.junit.Assert.assertFalse(InputRules.allowsProse(android.text.InputType.TYPE_CLASS_TEXT or variation))
        }
        org.junit.Assert.assertFalse(InputRules.allowsProse(android.text.InputType.TYPE_CLASS_TEXT or
            android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS))
    }

    @Test fun recordingIsBlockedForPrivateEditors() {
        assertFalse(InputRules.canRecord(true, false, 0))
        assertFalse(InputRules.canRecord(false, true, 0))
        assertFalse(InputRules.canRecord(false, false,
            android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING))
        assertTrue(InputRules.canRecord(false, false, 0))
    }

    @Test fun doubleSpaceOnlyAddsPeriodAfterProse() {
        for (text in listOf("hello ", "merhaba  ", "42 ", "(word) ")) {
            assertTrue(text, InputRules.canInsertPeriod(text))
        }
        for (text in listOf("", "  ", "hi. ", "hi! ", "why? ", "\n ")) {
            assertFalse(text, InputRules.canInsertPeriod(text))
        }
    }

    private fun text(variation: Int) = InputType.TYPE_CLASS_TEXT or variation
    private fun number(variation: Int) = InputType.TYPE_CLASS_NUMBER or variation

    @Test
    fun textPasswordVariantsAreDetected() {
        assertTrue(InputRules.isPasswordType(text(InputType.TYPE_TEXT_VARIATION_PASSWORD)))
        assertTrue(InputRules.isPasswordType(text(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)))
        assertTrue(InputRules.isPasswordType(text(InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)))
    }

    @Test
    fun numericPinIsDetected() {
        assertTrue(InputRules.isPasswordType(number(InputType.TYPE_NUMBER_VARIATION_PASSWORD)))
    }

    @Test
    fun ordinaryEditorsAreNotPasswordFields() {
        assertFalse(InputRules.isPasswordType(text(InputType.TYPE_TEXT_VARIATION_NORMAL)))
        assertFalse(InputRules.isPasswordType(text(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)))
        assertFalse(InputRules.isPasswordType(number(InputType.TYPE_NUMBER_VARIATION_NORMAL)))
        assertFalse(InputRules.isPasswordType(InputType.TYPE_CLASS_PHONE))
        assertFalse(InputRules.isPasswordType(InputType.TYPE_NULL))
    }

    @Test
    fun numericLayoutsAreDetected() {
        assertTrue(InputRules.isNumericType(InputType.TYPE_CLASS_NUMBER))
        assertTrue(InputRules.isNumericType(InputType.TYPE_CLASS_PHONE))
        assertTrue(InputRules.isNumericType(InputType.TYPE_CLASS_DATETIME))
        assertFalse(InputRules.isNumericType(InputType.TYPE_CLASS_TEXT))
        assertFalse(InputRules.isNumericType(InputType.TYPE_NULL))
    }
}
