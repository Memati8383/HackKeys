package dev.hackkeys.core

import android.text.InputType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputRulesTest {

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
