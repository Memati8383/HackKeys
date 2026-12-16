package dev.hackkeys.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteSearchTest {
    @Test fun turkishSearchIgnoresAccentsAndCase() {
        assertTrue(PaletteSearch.matches("SIFIR olcum", "Sıfır", "Ölçüm"))
        assertTrue(PaletteSearch.matches("buyuk", "BÜYÜK HARF"))
        assertTrue(PaletteSearch.matches("istanbul", "İSTANBUL"))
    }
    @Test fun everyTermMustMatchAcrossFields() {
        assertTrue(PaletteSearch.matches("git status", "Git", "status --short"))
        assertFalse(PaletteSearch.matches("git status missing", "Git", "status"))
        assertTrue(PaletteSearch.matches("  ", "anything"))
    }
}
