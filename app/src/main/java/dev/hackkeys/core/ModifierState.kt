package dev.hackkeys.core

import android.view.KeyEvent

/**
 * On-screen modifier state encoded as Android meta bits. Left and right keys are
 * distinct, like a physical keyboard: Ctrl+Shift+A and right-Alt combinations keep
 * the side the user pressed instead of always reporting the left key.
 */
object ModifierState {

    fun meta(ctrl: Boolean, ctrlRight: Boolean, alt: Boolean, altRight: Boolean, shift: Boolean): Int {
        var meta = 0
        if (ctrl) {
            meta = meta or KeyEvent.META_CTRL_ON or
                (if (ctrlRight) KeyEvent.META_CTRL_RIGHT_ON else KeyEvent.META_CTRL_LEFT_ON)
        }
        if (alt) {
            meta = meta or KeyEvent.META_ALT_ON or
                (if (altRight) KeyEvent.META_ALT_RIGHT_ON else KeyEvent.META_ALT_LEFT_ON)
        }
        if (shift) meta = meta or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
        return meta
    }

    /** Compact status-chip label, e.g. `⌃R`, `⌥`, `⇧`. */
    fun label(ctrl: Boolean, ctrlRight: Boolean, alt: Boolean, altRight: Boolean, shift: Boolean, caps: Boolean): String {
        val parts = ArrayList<String>(4)
        if (ctrl) parts.add(if (ctrlRight) "⌃R" else "⌃")
        if (alt) parts.add(if (altRight) "⌥R" else "⌥")
        if (caps) parts.add("⇪") else if (shift) parts.add("⇧")
        return parts.joinToString(" ")
    }
}
