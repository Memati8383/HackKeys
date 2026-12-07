package dev.hackkeys.ime

import android.view.KeyEvent
import dev.hackkeys.core.Data

/** Pure layout generation. No Android views, no I/O — easy to unit-test. */
object Layouts {

    const val LAYER_LETTERS = 0
    const val LAYER_SYMBOLS = 1
    const val LAYER_FN = 2

    fun rows(
        layer: Int,
        turkish: Boolean,
        compact: Boolean,
        numberRow: Boolean,
        hintDigits: Boolean,
        terminal: Boolean,
        showTopRow: Boolean,
        showCursorRow: Boolean,
        numeric: Boolean,
    ): List<List<Key>> {
        if (numeric) return numericRows()

        val out = ArrayList<List<Key>>(8)

        if (showCursorRow) out.add(cursorRow())
        if (showTopRow) out.add(terminalRow())

        if (numberRow && layer != LAYER_FN) {
            out.add(numberKeyRow(layer == LAYER_SYMBOLS))
        }

        when (layer) {
            LAYER_LETTERS -> out.addAll(letterRows(turkish, compact, hintDigits && !numberRow))
            LAYER_SYMBOLS -> out.addAll(symbolRows(compact, numberRow))
            else -> out.addAll(fnRows())
        }

        out.add(bottomRow(layer, compact))
        return out
    }

    private fun cursorRow(): List<Key> = listOf(
        Keys.action("←", KeyEvent.KEYCODE_DPAD_LEFT, true),
        Keys.action("↑", KeyEvent.KEYCODE_DPAD_UP, true),
        Keys.action("↓", KeyEvent.KEYCODE_DPAD_DOWN, true),
        Keys.action("→", KeyEvent.KEYCODE_DPAD_RIGHT, true),
        Keys.action("⇱", KeyEvent.KEYCODE_MOVE_HOME),
        Keys.action("⇲", KeyEvent.KEYCODE_MOVE_END),
        Keys.action("⇞", KeyEvent.KEYCODE_PAGE_UP),
        Keys.action("⇟", KeyEvent.KEYCODE_PAGE_DOWN),
    )

    private fun terminalRow(): List<Key> = listOf(
        Keys.action("Esc", KeyEvent.KEYCODE_ESCAPE),
        Keys.action("Tab", KeyEvent.KEYCODE_TAB),
        Keys.mod("Ctrl", KeyKind.CTRL, 1.2f),
        Keys.mod("Alt", KeyKind.ALT, 1.2f),
        Keys.str("/"),
        Keys.str("|"),
        Keys.str("-"),
        Keys.str("_"),
        Keys.action("←", KeyEvent.KEYCODE_DPAD_LEFT, true),
        Keys.action("↑", KeyEvent.KEYCODE_DPAD_UP, true),
        Keys.action("↓", KeyEvent.KEYCODE_DPAD_DOWN, true),
        Keys.action("→", KeyEvent.KEYCODE_DPAD_RIGHT, true),
    )

    private fun numberKeyRow(symbols: Boolean): List<Key> {
        val src = if (symbols) "~`€£¥°§•©®" else "1234567890"
        val list = ArrayList<Key>()
        for ((i, c) in src.withIndex()) {
            list.add(Keys.ch(c, if (!symbols && i < 10) "!@#$%^&*()"[i].toString() else null))
        }
        return list
    }

    private fun letters(turkish: Boolean): Array<String> = if (turkish)
        arrayOf(Data.TR_LETTERS_1, Data.TR_LETTERS_2, Data.TR_LETTERS_3)
    else
        arrayOf(Data.EN_LETTERS_1, Data.EN_LETTERS_2, Data.EN_LETTERS_3)

    private fun letterRows(turkish: Boolean, compact: Boolean, hints: Boolean): List<List<Key>> {
        val src = letters(turkish)
        val out = ArrayList<List<Key>>(3)
        val digits = "1234567890"

        val r1 = ArrayList<Key>()
        for ((i, c) in src[0].withIndex()) {
            val hint = if (hints && i < digits.length) digits[i].toString() else null
            r1.add(Keys.ch(c, Data.accents[c]).copy(hint = hint))
        }
        out.add(r1)

        val r2 = ArrayList<Key>()
        if (compact && src[1].length <= 9) {
            r2.add(Keys.gap())
            for (c in src[1]) r2.add(Keys.ch(c, Data.accents[c]))
            r2.add(Keys.gap())
        } else {
            for (c in src[1]) r2.add(Keys.ch(c, Data.accents[c]))
        }
        out.add(r2)

        val r3 = ArrayList<Key>()
        r3.add(Keys.shift())
        for (c in src[2]) r3.add(Keys.ch(c, Data.accents[c]))
        r3.add(Keys.backspace())
        out.add(r3)
        return out
    }

    private fun symbolRows(compact: Boolean, numberRow: Boolean): List<List<Key>> {
        val out = ArrayList<List<Key>>(3)
        val r1 = ArrayList<Key>()
        val src1 = if (numberRow) "[]{}<>\\|;:\"" else "1234567890"
        for (c in src1) r1.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        out.add(r1)

        val r2 = ArrayList<Key>()
        if (compact) r2.add(Keys.gap())
        for (c in "@#$%&-+()/") r2.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        if (compact) r2.add(Keys.gap())
        out.add(r2)

        val r3 = ArrayList<Key>()
        r3.add(Keys.shift())
        for (c in "*\"':;!?") r3.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        r3.add(Keys.backspace())
        out.add(r3)
        return out
    }

    private fun fnRows(): List<List<Key>> {
        val r1 = ArrayList<Key>()
        for (i in 0 until 12) r1.add(Keys.action("F${i + 1}", KeyEvent.KEYCODE_F1 + i))
        val r2 = listOf(
            Keys.action("Home", KeyEvent.KEYCODE_MOVE_HOME),
            Keys.action("End", KeyEvent.KEYCODE_MOVE_END),
            Keys.action("PgUp", KeyEvent.KEYCODE_PAGE_UP),
            Keys.action("PgDn", KeyEvent.KEYCODE_PAGE_DOWN),
            Keys.action("Ins", KeyEvent.KEYCODE_INSERT),
            Keys.action("Del", KeyEvent.KEYCODE_FORWARD_DEL, true),
        )
        val r3 = ArrayList<Key>()
        r3.add(Keys.ctrl("^C", KeyEvent.KEYCODE_C))
        r3.add(Keys.ctrl("^D", KeyEvent.KEYCODE_D))
        r3.add(Keys.ctrl("^Z", KeyEvent.KEYCODE_Z))
        r3.add(Keys.ctrl("^L", KeyEvent.KEYCODE_L))
        r3.add(Keys.ctrl("^R", KeyEvent.KEYCODE_R))
        r3.add(Keys.ctrl("^A", KeyEvent.KEYCODE_A))
        r3.add(Keys.ctrl("^E", KeyEvent.KEYCODE_E))
        r3.add(Keys.ctrl("^U", KeyEvent.KEYCODE_U))
        r3.add(Keys.ctrl("^W", KeyEvent.KEYCODE_W))
        r3.add(Keys.ctrl("^X", KeyEvent.KEYCODE_X))
        r3.add(Keys.backspace())
        return listOf(r1, r2, r3)
    }

    private fun bottomRow(layer: Int, compact: Boolean): List<Key> {
        val r = ArrayList<Key>()
        val label = when (layer) {
            LAYER_LETTERS -> "?123"
            LAYER_SYMBOLS -> "FN"
            else -> "ABC"
        }
        r.add(Keys.layer(label, 1.55f))
        r.add(Keys.mod("Ctrl", KeyKind.CTRL, 1.15f))
        r.add(Keys.mod("Alt", KeyKind.ALT, 1.15f))
        r.add(Keys.ch(','))
        r.add(Keys.emoji())
        r.add(Keys.space(if (compact) 3.6f else 3.2f))
        r.add(Keys.ch('.'))
        r.add(Keys.enter())
        return r
    }

    private fun numericRows(): List<List<Key>> {
        fun d(c: Char) = Keys.ch(c)
        return listOf(
            listOf(d('1'), d('2'), d('3'), Keys.action("⌫", KeyEvent.KEYCODE_DEL, true, 1.3f)),
            listOf(d('4'), d('5'), d('6'), Keys.enter()),
            listOf(d('7'), d('8'), d('9'), Keys.ch('+', "-")),
            listOf(d('.'), d('0'), Keys.ch('-', "+"), Keys.ch('/')),
        )
    }
}
