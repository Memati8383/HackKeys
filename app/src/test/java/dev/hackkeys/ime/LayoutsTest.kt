package dev.hackkeys.ime

import dev.hackkeys.core.Data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutsTest {

    private fun rows(
        turkish: Boolean = true,
        compact: Boolean = true,
        numberRow: Boolean = false,
        layer: Int = Layouts.LAYER_LETTERS,
    ) = Layouts.rows(
        layer = layer,
        turkish = turkish,
        compact = compact,
        numberRow = numberRow,
        hintDigits = true,
        terminal = false,
        showTopRow = false,
        toolPage = Layouts.TOOL_SHELL,
        showCursorRow = false,
        numeric = false,
    )

    private fun labels(rows: List<List<Key>>) = rows.flatMap { row -> row.map { it.label } }

    @Test
    fun lettersLayerHasThreeLetterRowsAndBottomRow() {
        assertEquals(4, rows().size)
    }

    @Test
    fun turkishLayoutContainsSpecialLetters() {
        val labels = labels(rows(turkish = true))
        for (c in "ğüşçö") assertTrue("missing $c", labels.contains(c.toString()))
    }

    @Test
    fun englishLayoutDropsTurkishLetters() {
        val labels = labels(rows(turkish = false))
        assertFalse(labels.contains("ğ"))
        assertTrue(labels.contains("q"))
    }

    @Test
    fun everyTurkishLetterHasALongPressPopup() {
        for (c in "ğüşçö") {
            assertFalse("no accent popup for $c", Data.accents[c].isNullOrEmpty())
        }
    }

    @Test
    fun bottomRowAlwaysHasSpaceEnterAndLayerSwitch() {
        for (layer in intArrayOf(Layouts.LAYER_LETTERS, Layouts.LAYER_SYMBOLS, Layouts.LAYER_FN)) {
            val bottom = rows(layer = layer).last()
            assertTrue(bottom.any { it.kind == KeyKind.SPACE })
            assertTrue(bottom.any { it.kind == KeyKind.ENTER })
            assertTrue(bottom.any { it.kind == KeyKind.LAYER })
        }
    }

    @Test
    fun numberRowAddsOneExtraRow() {
        assertEquals(5, rows(numberRow = true).size)
    }

    @Test
    fun numericModeReturnsTheNumpad() {
        val rows = Layouts.rows(
            layer = Layouts.LAYER_LETTERS,
            turkish = false,
            compact = true,
            numberRow = false,
            hintDigits = false,
            terminal = false,
            showTopRow = false,
            toolPage = Layouts.TOOL_SHELL,
            showCursorRow = false,
            numeric = true,
        )
        assertEquals(4, rows.size)
        val labels = labels(rows)
        for (c in "1234567890") assertTrue("missing $c", labels.contains(c.toString()))
    }
}
