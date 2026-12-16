package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TextDeletionTest {
    @Test fun boundedClusterNeverLeavesAnOrphanSurrogate() {
        val text = "😀" + "\u0301".repeat(255)
        assertEquals(0, TextDeletion.previousCluster(text.takeLast(256)))
    }
    @Test fun scriptClustersUseCharacterBoundaries() {
        assertEquals(3, TextDeletion.previousCluster("\u1100\u1161\u11A8"))
        assertEquals(3, TextDeletion.previousCluster("\u0915\u094D\u0937"))
    }
    @Test fun removesCommonEmojiClustersWithoutEatingPreviousText() {
        for (cluster in listOf("😀", "👍🏽", "👩‍💻", "👨‍👩‍👧‍👦", "🇹🇷", "1️⃣", "e\u0301", "\r\n")) {
            assertEquals(cluster, "prefix$cluster".takeLast(TextDeletion.previousCluster("prefix$cluster")))
        }
    }
    @Test fun regionalIndicatorsArePairedFromTheLeft() {
        assertEquals(4, TextDeletion.previousCluster("🇹🇷🇺🇸"))
        assertEquals(2, TextDeletion.previousCluster("🇹🇷🇺"))
    }
    @Test fun emptyAndPlainText() {
        assertEquals(0, TextDeletion.previousCluster(""))
        assertEquals(1, TextDeletion.previousCluster("abc"))
    }
    @Test fun wordDeletionIncludesTrailingWhitespace() {
        assertEquals(6, TextDeletion.previousWord("hello world "))
        assertEquals(8, TextDeletion.previousWord("a world \n\t"))
        assertEquals(3, TextDeletion.previousWord("   "))
        assertEquals(0, TextDeletion.previousWord(""))
        assertEquals(2, TextDeletion.previousWord("a 😀"))
    }
    @Test fun boundedWindowNeverDeletesAnOrphanLowSurrogate() {
        assertEquals(3, TextDeletion.previousWord("\uDC00abc"))
    }
}
