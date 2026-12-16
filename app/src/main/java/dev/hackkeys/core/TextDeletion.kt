package dev.hackkeys.core

import java.text.BreakIterator
import java.util.Locale

/** UTF-16 deletion lengths for common emoji clusters and terminal-style words. */
object TextDeletion {
    fun previousCluster(text: String): Int {
        if (text.isEmpty()) return 0
        var start = text.length
        fun consume(): Int {
            val cp = text.codePointBefore(start)
            start -= Character.charCount(cp)
            return cp
        }
        fun extending(cp: Int): Boolean {
            val type = Character.getType(cp)
            return type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt() ||
                cp in 0xFE00..0xFE0F || cp in 0x1F3FB..0x1F3FF || cp in 0xE0020..0xE007F
        }
        var cp = consume()
        while (extending(cp) && start > 0) cp = consume()
        if (cp in 0x1F1E6..0x1F1FF) {
            var count = 1
            var index = start
            while (index > 0 && text.codePointBefore(index) in 0x1F1E6..0x1F1FF) {
                index -= 2
                count++
            }
            if (count % 2 == 0 && start > 0) consume()
        }
        while (start > 0 && text.codePointBefore(start) == 0x200D) {
            consume()
            if (start == 0) break
            cp = consume()
            while (extending(cp) && start > 0) cp = consume()
        }
        // CRLF is one logical newline.
        if (cp == 10 && start > 0 && text[start - 1] == '\r') start--
        // JDK/Android character boundaries additionally handle scripts such as
        // Hangul and Indic. Keep the explicit emoji rules above on older runtimes.
        val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
        iterator.setText(text)
        val boundary = iterator.preceding(text.length)
        if (boundary >= 0) start = minOf(start, boundary)
        // Older character iterators split decomposed Hangul syllables.
        fun hangul(cp: Int): Int = when (cp) {
            in 0x1100..0x115F, in 0xA960..0xA97C -> 1
            in 0x1160..0x11A7, in 0xD7B0..0xD7C6 -> 2
            in 0x11A8..0x11FF, in 0xD7CB..0xD7FB -> 3
            in 0xAC00..0xD7A3 -> if ((cp - 0xAC00) % 28 == 0) 4 else 5
            else -> 0
        }
        while (start > 0) {
            val left = text.codePointBefore(start)
            // Virama-linked consonants are one conjunct on older iterators too.
            if (Character.isLetter(text.codePointAt(start)) &&
                Character.getName(left)?.let { "VIRAMA" in it || "HALANT" in it } == true) {
                start -= Character.charCount(left)
                while (start > 0 && extending(text.codePointBefore(start))) consume()
                if (start > 0 && Character.isLetter(text.codePointBefore(start))) consume()
                continue
            }
            val a = hangul(left)
            val b = hangul(text.codePointAt(start))
            if (!((a == 1 && b in setOf(1, 2, 4, 5)) ||
                (a in setOf(2, 4) && b in setOf(2, 3)) || (a in setOf(3, 5) && b == 3))) break
            start -= Character.charCount(left)
        }
        // A bounded editor window can start inside a surrogate or a grapheme.
        // Returning zero asks the adapter to delegate deletion to the editor.
        if (start == 0 && (Character.isLowSurrogate(text[0]) || extending(text.codePointAt(0)) || text[0] == '\u200D')) return 0
        return text.length - start
    }

    fun previousWord(text: String): Int {
        var start = text.length
        while (start > 0 && Character.isWhitespace(text.codePointBefore(start)))
            start -= Character.charCount(text.codePointBefore(start))
        while (start > 0 && !Character.isWhitespace(text.codePointBefore(start)))
            start -= Character.charCount(text.codePointBefore(start))
        // Do not split a surrogate at the left edge of a bounded editor window.
        if (start == 0 && text.isNotEmpty() && Character.isLowSurrogate(text[0])) start = 1
        return text.length - start
    }
}
