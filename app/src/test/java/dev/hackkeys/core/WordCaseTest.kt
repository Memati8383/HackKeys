package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class WordCaseTest {
    @Test fun englishPronounIsAlwaysCapitalized() {
        for (typed in listOf("", "i", "I")) assertEquals("I", WordCase.apply("i", typed, false))
    }
    @Test fun turkishDoesNotUseEnglishPronounRule() {
        assertEquals("i", WordCase.apply("i", "", true))
        assertEquals("İstanbul", WordCase.apply("istanbul", "İ", true))
        assertEquals("İSTANBUL", WordCase.apply("istanbul", "İS", true))
    }
    @Test fun englishCaseDoesNotDependOnDeviceLocale() {
        assertEquals("Input", WordCase.apply("input", "I", false))
        assertEquals("INPUT", WordCase.apply("input", "IN", false))
        assertEquals("input", WordCase.apply("input", "in", false))
    }
}
