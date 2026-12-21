package dev.hackkeys.ime

import android.view.KeyEvent

enum class KeyKind {
    CHAR, ACTION, SHIFT, CTRL, ALT, SPACE, BACKSPACE, ENTER, LAYER, EMOJI, GAP, CUSTOM
}

data class Key(
    val label: String,
    val kind: KeyKind = KeyKind.CHAR,
    val weight: Float = 1f,
    val code: Int = 0,
    val alt: String? = null,
    val hint: String? = null,
    val repeat: Boolean = false,
    val metaCtrl: Boolean = false,
    /** Right-side Ctrl/Alt, so shortcuts can tell left from right meta. */
    val right: Boolean = false,
    /** Internal action id for [KeyKind.CUSTOM] keys, e.g. `tool:next` or `indent`. */
    val cmd: String = "",
) {
    val isLetter: Boolean get() = kind == KeyKind.CHAR && label.length == 1 && label[0].isLetter()
}

object Keys {
    fun ch(c: Char, alt: String? = null): Key = Key(c.toString(), KeyKind.CHAR, alt = alt)
    fun str(s: String): Key = Key(s, KeyKind.CHAR)
    fun action(label: String, code: Int, repeat: Boolean = false, weight: Float = 1f): Key =
        Key(label, KeyKind.ACTION, weight = weight, code = code, repeat = repeat)
    fun ctrl(label: String, code: Int, shift: Boolean = false): Key =
        Key(label, KeyKind.ACTION, code = code, metaCtrl = true, cmd = if (shift) "shift" else "")
    fun mod(label: String, kind: KeyKind, weight: Float = 1.3f, right: Boolean = false): Key =
        Key(label, kind, weight = weight, right = right)
    fun custom(label: String, cmd: String, weight: Float = 1f): Key =
        Key(label, KeyKind.CUSTOM, weight = weight, cmd = cmd)
    fun gap(weight: Float = 0.5f): Key = Key("", KeyKind.GAP, weight = weight)
    fun backspace(): Key = Key("⌫", KeyKind.BACKSPACE, weight = 1.35f, code = KeyEvent.KEYCODE_DEL, repeat = true)
    fun enter(): Key = Key("↵", KeyKind.ENTER, weight = 1.4f, code = KeyEvent.KEYCODE_ENTER)
    fun space(weight: Float = 4.2f): Key = Key("␣", KeyKind.SPACE, weight = weight)
    fun layer(label: String, weight: Float = 1.45f): Key = Key(label, KeyKind.LAYER, weight = weight)
    fun emoji(): Key = Key("\u263A\uFE0E", KeyKind.EMOJI)
    fun shift(): Key = Key("⇧", KeyKind.SHIFT, weight = 1.4f, code = KeyEvent.KEYCODE_SHIFT_LEFT)
}
