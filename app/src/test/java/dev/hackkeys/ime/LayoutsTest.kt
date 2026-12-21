package dev.hackkeys.ime

import dev.hackkeys.core.Data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutsTest {
    private fun numeric(type: Int) = Layouts.rows(0, false, true, false, false, false, false, 0, false, true, type).flatten()
    @Test fun phoneExposesDialingCharacters() {
        val keys = numeric(android.text.InputType.TYPE_CLASS_PHONE)
        for (c in "*#+") assertTrue(keys.any { it.label == c.toString() })
        assertTrue(keys.any { it.kind == KeyKind.BACKSPACE })
    }
    @Test fun timeExposesColonWithoutChangingLayers() {
        assertTrue(numeric(android.text.InputType.TYPE_CLASS_DATETIME).any { it.label == ":" })
    }
    @Test fun modifyPageExposesBoundedLineAndWrappingActions() {
        val keys = toolKeys(Layouts.TOOL_MODIFY)
        assertEquals("MOD", keys.first().label)
        assertEquals(6, keys.count { it.cmd.startsWith("wrap:") })
        assertTrue(keys.any { it.cmd == "line:delete" })
        assertTrue(keys.any { it.cmd == "line:select" })
    }
    private fun toolKeys(page: Int) = Layouts.rows(
        layer = Layouts.LAYER_LETTERS, turkish = false, compact = true,
        numberRow = false, hintDigits = false, terminal = false, showTopRow = true,
        toolPage = page, showCursorRow = false, numeric = false,
    ).first()

    @Test fun navigationPageHasSelectionAndExplicitEditingActions() {
        val keys = toolKeys(Layouts.TOOL_NAV)
        val commands = keys.map { it.cmd }.toSet()
        assertTrue(commands.containsAll(listOf("select:toggle", "edit:all", "edit:copy", "edit:cut",
            "edit:paste", "edit:undo", "edit:redo")))
        assertEquals(4, keys.count { it.kind == KeyKind.ACTION && it.repeat })
        assertEquals("NAV", keys.first().label)
    }

    @Test fun toolPagesKeepEqualKeyCountsAndHaveOneCycleButton() {
        val sizes = (0 until Layouts.TOOL_PAGES).map { page ->
            val keys = toolKeys(page)
            assertEquals(1, keys.count { it.cmd == "tool:next" })
            keys.size
        }
        assertEquals(1, sizes.distinct().size)
    }

    private fun rows(
        turkish: Boolean = true,
        compact: Boolean = true,
        numberRow: Boolean = false,
        layer: Int = Layouts.LAYER_LETTERS,
        full: Boolean = false,
        pinned: List<String> = emptyList(),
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
        full = full,
        pinned = pinned,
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
    fun numericModeReturnsTheNumpad() {        val rows = Layouts.rows(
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

    @Test
    fun fullLayoutAddsNumberRowAndDedicatedArrowCluster() {
        val full = rows(full = true)
        assertEquals(6, full.size)
        assertTrue(labels(full).contains("1"))
        for (arrow in listOf("←", "↑", "↓", "→")) {
            assertTrue("missing $arrow", labels(full).contains(arrow))
        }
        val bottom = full.last()
        assertTrue(bottom.any { it.kind == KeyKind.SPACE })
        assertTrue(bottom.any { it.kind == KeyKind.ENTER })
    }

    @Test
    fun fullLayoutKeepsDigitsOnTheSymbolsLayer() {
        // Turning the number row on and then switching to ?123 must not swap the
        // digits away on the layer where they are most used.
        val symbols = rows(layer = Layouts.LAYER_SYMBOLS, full = true)
        val top = symbols[0]
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), top.map { it.label })
        assertTrue(labels(symbols).contains("("))
    }

    @Test
    fun fullLayoutDoesNotStackArrowsOnTheFunctionLayer() {
        val fn = rows(layer = Layouts.LAYER_FN, full = true)
        assertEquals(5, fn.size)
        assertTrue(fn.first().any { it.label == "F1" })
    }

    @Test
    fun functionLayerExposesRightControlAndAlt() {
        val fn = rows(layer = Layouts.LAYER_FN).flatten()
        assertTrue(fn.any { it.kind == KeyKind.CTRL && it.right })
        assertTrue(fn.any { it.kind == KeyKind.ALT && it.right })
    }

    @Test
    fun pinnedMacrosGetTheirOwnToolPage() {
        val keys = Layouts.rows(
            layer = Layouts.LAYER_LETTERS, turkish = false, compact = true,
            numberRow = false, hintDigits = false, terminal = true, showTopRow = true,
            toolPage = Layouts.TOOL_USER, showCursorRow = false, numeric = false,
            pinned = listOf("git durum", "temizle"),
        ).first()
        assertEquals("KEYS", keys.first().label)
        assertEquals(13, keys.size)
        assertTrue(keys.any { it.cmd == "macro:git durum" })
        assertTrue(keys.any { it.cmd == "macro:temizle" })
        assertEquals(10, keys.count { it.kind == KeyKind.GAP })
    }

    @Test
    fun functionLayerExposesEscapeAndTabWithoutTheToolRow() {
        val fn = rows(layer = Layouts.LAYER_FN).flatten()
        assertTrue(fn.any { it.kind == KeyKind.ACTION && it.code == android.view.KeyEvent.KEYCODE_ESCAPE })
        assertTrue(fn.any { it.label == "Tab" })
        assertTrue(fn.any { it.label == "Esc" })
    }

    @Test
    fun ctrlPageExposesShellAndReadlineControlCharacters() {
        val keys = toolKeys(Layouts.TOOL_CTRL)
        assertEquals("CTRL", keys.first().label)
        assertEquals(13, keys.size)
        assertTrue(keys.any { it.cmd == "shift" && it.metaCtrl })
        assertTrue(keys.any { it.label == "^SP" && it.metaCtrl })
        assertTrue(keys.any { it.label == "^\\" })
    }

    @Test
    fun alternativeLayoutsProvideTenKeysPerLetterRow() {
        for (layout in listOf("dvorak", "workman")) {
            val rows = Layouts.rows(
                layer = Layouts.LAYER_LETTERS, turkish = false, compact = true,
                numberRow = false, hintDigits = false, terminal = false, showTopRow = false,
                toolPage = Layouts.TOOL_SHELL, showCursorRow = false, numeric = false,
                layoutId = layout,
            )
            assertEquals("$layout rows", 4, rows.size)
            assertEquals("$layout top", 10, rows[0].size)
            assertEquals("$layout home", 10, rows[1].size)
        }
    }

    @Test
    fun keyOverridesReplaceOnlyCharacterKeys() {
        val rows = Layouts.rows(
            layer = Layouts.LAYER_LETTERS, turkish = false, compact = true,
            numberRow = false, hintDigits = false, terminal = false, showTopRow = false,
            toolPage = Layouts.TOOL_SHELL, showCursorRow = false, numeric = false,
            overrides = mapOf("q" to "echo hi"),
        )
        val q = rows.flatten().first { it.kind == KeyKind.CUSTOM && it.cmd.startsWith("text:") }
        assertEquals("text:echo hi", q.cmd)
        assertTrue(rows.last().any { it.kind == KeyKind.SPACE })
    }

    @Test
    fun everyToolPageKeepsThirteenCellsWithPins() {
        for (page in 0 until Layouts.TOOL_PAGES) {
            val keys = Layouts.rows(
                layer = Layouts.LAYER_LETTERS, turkish = false, compact = true,
                numberRow = false, hintDigits = false, terminal = false, showTopRow = true,
                toolPage = page, showCursorRow = false, numeric = false,
                pinned = listOf("a", "b", "c", "d", "e", "f"),
            ).first()
            assertEquals("page $page", 13, keys.size)
            assertEquals(1, keys.count { it.cmd == "tool:next" })
        }
    }
}
