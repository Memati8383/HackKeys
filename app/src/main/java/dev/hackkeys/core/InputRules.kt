package dev.hackkeys.core

import android.text.InputType

/**
 * Pure editor-type rules shared by the IME and the unit tests. Keeping them out
 * of [dev.hackkeys.ime.HackIme] makes the privacy-critical decisions testable
 * without an Android device.
 */
object InputRules {

    /** Literal-address fields must keep the user's spelling and punctuation. */
    fun allowsProse(type: Int): Boolean {
        if (isPasswordType(type) || isNumericType(type)) return false
        if (type and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT) return false
        if (type and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) return false
        return when (type and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI,
            InputType.TYPE_TEXT_VARIATION_FILTER -> false
            else -> true
        }
    }

    fun canRecord(password: Boolean, incognito: Boolean, imeOptions: Int): Boolean =
        !password && !incognito &&
            (imeOptions and android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0

    /** A double-space shortcut is valid only after prose, never after existing punctuation. */
    fun canInsertPeriod(before: String): Boolean {
        val text = before.trimEnd(' ')
        return text.isNotEmpty() && (text.last().isLetterOrDigit() || text.last() in ")]\"'”’")
    }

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
