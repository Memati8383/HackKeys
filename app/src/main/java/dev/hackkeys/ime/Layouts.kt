package dev.hackkeys.ime

import android.view.KeyEvent
import dev.hackkeys.core.Data
import dev.hackkeys.core.PinnedKeys

/** Pure layout generation. No Android views, no I/O — easy to unit-test. */
object Layouts {

    const val LAYER_LETTERS = 0
    const val LAYER_SYMBOLS = 1
    const val LAYER_FN = 2

    /** Pages of the always-visible tool row. */
    const val TOOL_SHELL = 0
    const val TOOL_CODE = 1
    const val TOOL_EDIT = 2
    const val TOOL_NAV = 3
    const val TOOL_MODIFY = 4
    const val TOOL_CTRL = 5
    const val TOOL_USER = 6
    const val TOOL_PAGES = 7

    fun rows(
        layer: Int,
        turkish: Boolean,
        compact: Boolean,
        numberRow: Boolean,
        hintDigits: Boolean,
        terminal: Boolean,
        showTopRow: Boolean,
        toolPage: Int,
        showCursorRow: Boolean,
        numeric: Boolean,
        numericType: Int = android.text.InputType.TYPE_CLASS_NUMBER,
        full: Boolean = false,
        pinned: List<String> = emptyList(),
        layoutId: String = "",
        overrides: Map<String, String> = emptyMap(),
    ): List<List<Key>> {
        if (numeric) return numericRows(numericType)

        val out = ArrayList<List<Key>>(9)

        if (showCursorRow) out.add(cursorRow())
        if (showTopRow) out.add(toolRow(toolPage, pinned))

        val digits = numberRow || (full && layer != LAYER_FN)
        if (digits && layer != LAYER_FN) {
            // The optional number row doubles as extra punctuation on ?123. The full
            // layout keeps real digits there instead: otherwise the number row the
            // user turned on disappears exactly on the layer where digits are common.
            out.add(numberKeyRow(layer == LAYER_SYMBOLS && !full))
        }

        when (layer) {
            LAYER_LETTERS -> out.addAll(letterRows(turkish, compact, hintDigits && !digits, layoutId))
            LAYER_SYMBOLS -> out.addAll(symbolRows(digits))
            else -> out.addAll(fnRows())
        }

        // Full layout keeps a dedicated arrow cluster below the letters, where the
        // thumbs reach it without paging the tool row.
        if (full && !showCursorRow && layer != LAYER_FN) out.add(cursorRow())
        out.add(bottomRow(layer, compact))
        if (overrides.isEmpty()) return out
        return out.map { row -> row.map { applyOverride(it, overrides) } }
    }

    /** Replaces a plain character key with a user-defined text key. */
    private fun applyOverride(key: Key, overrides: Map<String, String>): Key {
        if (key.kind != KeyKind.CHAR) return key
        val value = overrides[key.label] ?: return key
        val label = if (value.length <= 3) value else value.take(2) + "…"
        return key.copy(label = label, kind = KeyKind.CUSTOM, cmd = "text:$value", alt = null)
    }

    private fun toolName(page: Int): String = when (page % TOOL_PAGES) {
        TOOL_SHELL -> "SHELL"
        TOOL_CODE -> "CODE"
        TOOL_EDIT -> "EDIT"
        TOOL_NAV -> "NAV"
        TOOL_MODIFY -> "MOD"
        TOOL_CTRL -> "CTRL"
        else -> "KEYS"
    }

    /**
     * One row that covers what a physical keyboard gives you: shell control keys,
     * coding punctuation or text-editing primitives. Tap the first key to page.
     * The last page holds the macros the user pinned to the keyboard.
     */
    private fun toolRow(page: Int, pinned: List<String>): List<Key> {
        val row = ArrayList<Key>(13)
        row.add(Keys.custom(toolName(page), "tool:next", 1.25f))
        when (page % TOOL_PAGES) {
            TOOL_SHELL -> {
                row.add(Keys.action("Esc", KeyEvent.KEYCODE_ESCAPE))
                row.add(Keys.action("Tab", KeyEvent.KEYCODE_TAB))
                row.add(Keys.mod("Ctrl", KeyKind.CTRL, 1.1f))
                row.add(Keys.mod("Alt", KeyKind.ALT, 1.1f))
                row.add(Keys.ch('/'))
                row.add(Keys.ch('|'))
                row.add(Keys.ch('-'))
                row.add(Keys.ch('_'))
                row.add(Keys.action("←", KeyEvent.KEYCODE_DPAD_LEFT, true))
                row.add(Keys.action("↑", KeyEvent.KEYCODE_DPAD_UP, true))
                row.add(Keys.action("↓", KeyEvent.KEYCODE_DPAD_DOWN, true))
                row.add(Keys.action("→", KeyEvent.KEYCODE_DPAD_RIGHT, true))
            }
            TOOL_CODE -> {
                val src = "()[]{}<>`~\\|"
                for (c in src) {
                    row.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
                }
            }
            TOOL_EDIT -> {
                row.add(Keys.action("Home", KeyEvent.KEYCODE_MOVE_HOME))
                row.add(Keys.action("End", KeyEvent.KEYCODE_MOVE_END))
                row.add(Keys.action("PgUp", KeyEvent.KEYCODE_PAGE_UP))
                row.add(Keys.action("PgDn", KeyEvent.KEYCODE_PAGE_DOWN))
                row.add(Keys.action("Del", KeyEvent.KEYCODE_FORWARD_DEL, true))
                row.add(Keys.action("Ins", KeyEvent.KEYCODE_INSERT))
                row.add(Keys.custom("⇥", "indent"))
                row.add(Keys.custom("⇤", "dedent"))
                row.add(Keys.ctrl("^C", KeyEvent.KEYCODE_C))
                row.add(Keys.ctrl("^D", KeyEvent.KEYCODE_D))
                row.add(Keys.ctrl("^Z", KeyEvent.KEYCODE_Z))
                row.add(Keys.ctrl("^R", KeyEvent.KEYCODE_R))
            }
            TOOL_NAV -> {
                row.add(Keys.custom("SEL", "select:toggle"))
                row.add(Keys.custom("All", "edit:all"))
                row.add(Keys.custom("Copy", "edit:copy"))
                row.add(Keys.custom("Cut", "edit:cut"))
                row.add(Keys.custom("Paste", "edit:paste"))
                row.add(Keys.custom("Undo", "edit:undo"))
                row.add(Keys.custom("Redo", "edit:redo"))
                row.add(Keys.action("Tab", KeyEvent.KEYCODE_TAB))
                row.add(Keys.action("←", KeyEvent.KEYCODE_DPAD_LEFT, true))
                row.add(Keys.action("↑", KeyEvent.KEYCODE_DPAD_UP, true))
                row.add(Keys.action("↓", KeyEvent.KEYCODE_DPAD_DOWN, true))
                row.add(Keys.action("→", KeyEvent.KEYCODE_DPAD_RIGHT, true))
            }
            TOOL_MODIFY -> {
                for (opener in "([{\"'`") row.add(Keys.custom("$opener…", "wrap:$opener"))
                row.add(Keys.custom("Dup", "dup"))
                row.add(Keys.custom("//", "comment"))
                row.add(Keys.custom("⇥", "indent"))
                row.add(Keys.custom("⇤", "dedent"))
                row.add(Keys.custom("DelLn", "line:delete"))
                row.add(Keys.custom("SelLn", "line:select"))
            }
            TOOL_CTRL -> {
                // Control characters that readline, emacs, tmux and shells expect:
                // NUL, SIGQUIT, telnet/mosh escape, record/unit separators and the
                // classic line-editing keys.
                row.add(Keys.ctrl("^SP", KeyEvent.KEYCODE_SPACE))
                row.add(Keys.ctrl("^\\", KeyEvent.KEYCODE_BACKSLASH))
                row.add(Keys.ctrl("^]", KeyEvent.KEYCODE_RIGHT_BRACKET))
                row.add(Keys.ctrl("^^", KeyEvent.KEYCODE_6, shift = true))
                row.add(Keys.ctrl("^_", KeyEvent.KEYCODE_MINUS, shift = true))
                row.add(Keys.ctrl("^A", KeyEvent.KEYCODE_A))
                row.add(Keys.ctrl("^E", KeyEvent.KEYCODE_E))
                row.add(Keys.ctrl("^K", KeyEvent.KEYCODE_K))
                row.add(Keys.ctrl("^N", KeyEvent.KEYCODE_N))
                row.add(Keys.ctrl("^P", KeyEvent.KEYCODE_P))
                row.add(Keys.ctrl("^T", KeyEvent.KEYCODE_T))
                row.add(Keys.ctrl("^Y", KeyEvent.KEYCODE_Y))
            }
            else -> {
                // Pinned macros fill a fixed thirteen-cell row so every tool page
                // keeps the same key count and the row never reflows.
                for (name in pinned.take(PinnedKeys.MAX)) {
                    val label = if (name.length <= 5) name else name.take(4) + "…"
                    row.add(Keys.custom(label, "macro:$name"))
                }
                while (row.size < 13) row.add(Keys.gap(1f))
            }
        }
        return row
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

    private fun numberKeyRow(symbols: Boolean): List<Key> {
        val src = if (symbols) "~`€£¥°§•©®" else "1234567890"
        val list = ArrayList<Key>()
        for ((i, c) in src.withIndex()) {
            list.add(Keys.ch(c, if (!symbols && i < 10) "!@#$%^&*()"[i].toString() else null))
        }
        return list
    }

    private fun letters(turkish: Boolean, layoutId: String = ""): Array<String> = when {
        layoutId == "dvorak" -> arrayOf(
            Data.DVORAK_LETTERS_1, Data.DVORAK_LETTERS_2, Data.DVORAK_LETTERS_3)
        layoutId == "workman" -> arrayOf(
            Data.WORKMAN_LETTERS_1, Data.WORKMAN_LETTERS_2, Data.WORKMAN_LETTERS_3)
        turkish -> arrayOf(Data.TR_LETTERS_1, Data.TR_LETTERS_2, Data.TR_LETTERS_3)
        else -> arrayOf(Data.EN_LETTERS_1, Data.EN_LETTERS_2, Data.EN_LETTERS_3)
    }

    private fun letterRows(turkish: Boolean, compact: Boolean, hints: Boolean, layoutId: String): List<List<Key>> {
        val src = letters(turkish, layoutId)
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

    /**
     * Four rows so every printable ASCII character is one tap away: digits,
     * brackets, operators and punctuation. Long-press still offers the variants
     * from [Data.symbolAlts].
     */
    private fun symbolRows(numberRow: Boolean): List<List<Key>> {
        val out = ArrayList<List<Key>>(4)
        if (!numberRow) {
            val digits = ArrayList<Key>(10)
            for ((i, c) in "1234567890".withIndex()) {
                digits.add(Keys.ch(c, "!@#$%^&*()"[i].toString()))
            }
            out.add(digits)
        }

        val brackets = ArrayList<Key>(10)
        for (c in "()[]{}<>\\|") {
            brackets.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        }
        out.add(brackets)

        val ops = ArrayList<Key>(10)
        for (c in "@#$%&*=+-/") {
            ops.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        }
        out.add(ops)

        val punct = ArrayList<Key>(11)
        punct.add(Keys.shift())
        for (c in "\"':;!?_~^") {
            punct.add(Keys.ch(c, Data.symbolAlts[c.toString()]?.joinToString("")))
        }
        punct.add(Keys.backspace())
        out.add(punct)
        return out
    }

    private fun fnRows(): List<List<Key>> {
        val r1 = ArrayList<Key>()
        for (i in 0 until 12) r1.add(Keys.action("F${i + 1}", KeyEvent.KEYCODE_F1 + i))

        val r2 = listOf(
            Keys.action("Esc", KeyEvent.KEYCODE_ESCAPE),
            Keys.action("Tab", KeyEvent.KEYCODE_TAB),
            Keys.action("Home", KeyEvent.KEYCODE_MOVE_HOME),
            Keys.action("End", KeyEvent.KEYCODE_MOVE_END),
            Keys.action("PgUp", KeyEvent.KEYCODE_PAGE_UP),
            Keys.action("PgDn", KeyEvent.KEYCODE_PAGE_DOWN),
            Keys.action("Ins", KeyEvent.KEYCODE_INSERT),
            Keys.action("Del", KeyEvent.KEYCODE_FORWARD_DEL, true),
            Keys.custom("⇥", "indent"),
            Keys.custom("⇤", "dedent"),
            Keys.mod("⌃R", KeyKind.CTRL, 1f, right = true),
            Keys.mod("⌥R", KeyKind.ALT, 1f, right = true),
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

        val r4 = listOf(
            Keys.custom("⧉", "dup"),
            Keys.custom("//", "comment"),
            Keys.ch('`'),
            Keys.ch('~'),
            Keys.ch('\\'),
            Keys.ch('|'),
            Keys.ch('&'),
            Keys.ch('$'),
            Keys.ch('['),
            Keys.ch('{'),
        )
        return listOf(r1, r2, r3, r4)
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

    private fun numericRows(type: Int): List<List<Key>> {
        fun d(c: Char) = Keys.ch(c)
        val phone = type and android.text.InputType.TYPE_MASK_CLASS == android.text.InputType.TYPE_CLASS_PHONE
        val date = type and android.text.InputType.TYPE_MASK_CLASS == android.text.InputType.TYPE_CLASS_DATETIME
        return listOf(
            listOf(d('1'), d('2'), d('3'), Keys.backspace()),
            listOf(d('4'), d('5'), d('6'), Keys.enter()),
            listOf(d('7'), d('8'), d('9'), Keys.ch('+', "-")),
            listOf(d(if (phone) '*' else if (date) ':' else '.'), d('0'), Keys.ch('-', "+"), Keys.ch(if (phone) '#' else '/')),
        )
    }
}
