package dev.hackkeys.core

import android.text.InputType

/**
 * Pure editor-type rules shared by the IME and the unit tests. Keeping them out
 * of [dev.hackkeys.ime.HackIme] makes the privacy-critical decisions testable
 * without an Android device.
 */
object InputRules {

    /** True for any editor that must never learn, suggest or autocorrect. */
    fun isPasswordType(type: Int): Boolean {
        val cls = type and InputType.TYPE_MASK_CLASS
        val variation = type and InputType.TYPE_MASK_VARIATION
        if (cls == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        if (cls != InputType.TYPE_CLASS_TEXT) return false
        return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
    }

    /** Numeric/phone/date editors use the dedicated numeric layout. */
    fun isNumericType(type: Int): Boolean {
        val cls = type and InputType.TYPE_MASK_CLASS
        return cls == InputType.TYPE_CLASS_NUMBER ||
            cls == InputType.TYPE_CLASS_PHONE ||
            cls == InputType.TYPE_CLASS_DATETIME
    }
}
