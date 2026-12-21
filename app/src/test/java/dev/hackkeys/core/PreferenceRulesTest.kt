package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferenceRulesTest {
    @Test fun validValuesKeepTheirTypes() {
        val values = mapOf("layout" to "trq", "suggest" to true, "key_height" to 50)
        assertEquals(values, PreferenceRules.validate(values))
    }

    @Test fun favoritesAreIncludedInBackupValidation() {
        val favorites = mapOf("cmd_favorites" to "git status\u0001pwd")
        assertEquals(favorites, PreferenceRules.validate(favorites))
    }

    @Test fun validLargeCommandListsCanBeRestored() {
        val commands = (1..100).joinToString("\u0001") { "$it " + "x".repeat(7990) }
        assertEquals(commands, PreferenceRules.validate(mapOf("cmd_favorites" to commands))["cmd_favorites"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun tooManyRecentCommandsAreRejected() {
        PreferenceRules.validate(mapOf("cmd_recents" to (1..13).joinToString("\u0001")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizedIndividualCommandIsRejected() {
        PreferenceRules.validate(mapOf("cmd_custom" to "x".repeat(8001)))
    }

    @Test fun numericSettingsAreClamped() {
        val out = PreferenceRules.validate(mapOf("key_height" to -1, "clip_cap" to Int.MAX_VALUE))
        assertEquals(38, out["key_height"])
        assertEquals(100, out["clip_cap"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun wrongTypedKnownPreferenceIsRejected() {
        PreferenceRules.validate(mapOf("key_height" to "50"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun wrongBooleanIsRejected() {
        PreferenceRules.validate(mapOf("incognito" to 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownLayoutIsRejected() {
        PreferenceRules.validate(mapOf("layout" to "broken"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedAccentIsRejected() {
        PreferenceRules.validate(mapOf("accent" to "#oops"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizedPinnedMacroListIsRejected() {
        PreferenceRules.validate(mapOf("pinned_macros" to (1..7).joinToString("\u0001") { "m$it" }))
    }

    @Test fun validPinnedMacrosSurviveBackupValidation() {
        val pins = mapOf("pinned_macros" to "git durum\u0001temizle")
        assertEquals(pins, PreferenceRules.validate(pins))
    }

    @Test fun unknownKeysAreIgnored() {
        assertTrue(PreferenceRules.validate(mapOf("future_setting" to "value")).isEmpty())
    }

    @Test fun newKeyboardSettingsAreValidated() {
        val ok = mapOf(
            "layout" to "dvorak", "terminal_mode" to "on", "macro_delay" to 4000,
            "hold_repeat" to true, "alt_escape" to true, "clip_persist" to false,
            "secure_screen" to true, "terminal_packages" to "com.a.b,com.c.d",
            "key_overrides" to "|=> /dev/nullq=quit",
        )
        val out = PreferenceRules.validate(ok)
        assertEquals("dvorak", out["layout"])
        assertEquals(500, out["macro_delay"])
        assertEquals("com.a.b,com.c.d", out["terminal_packages"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedKeyOverridesAreRejected() {
        PreferenceRules.validate(mapOf("key_overrides" to "novalue"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTerminalPackageIsRejected() {
        PreferenceRules.validate(mapOf("terminal_packages" to "com.ok.app,bad package"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownTerminalModeIsRejected() {
        PreferenceRules.validate(mapOf("terminal_mode" to "maybe"))
    }

    @Test fun allSupportedAccentsAndLayoutsAreAccepted() {
        for (accent in listOf("", "#aBc123", "#FFaBc123")) {
            assertEquals(accent, PreferenceRules.validate(mapOf("accent" to accent))["accent"])
        }
        assertEquals("qwerty", PreferenceRules.validate(mapOf("layout" to "qwerty"))["layout"])
    }
}
