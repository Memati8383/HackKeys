package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class SuggestionRankingTest {
    @Test fun ambiguousCorrectionsAreOfferedButNotAppliedAutomatically() {
        val model = LanguageModel("", "cat bat")
        assertEquals(setOf("bat", "cat"), model.suggestions("dat", null, false).toSet())
        assertNull(model.autocorrect("dat", false))
        repeat(2) { model.learn("cat", null, false) }
        assertEquals("cat", model.autocorrect("dat", false))
    }
    @Test fun turkishAsciiInputFindsAccentedCompletions() {
        val model = LanguageModel("güzel görüşmek çalışmak ışık", "")
        assertTrue(model.suggestions("guz", null, true).contains("güzel"))
        assertTrue(model.suggestions("gor", null, true).contains("görüşmek"))
        assertTrue(model.suggestions("cal", null, true).contains("çalışmak"))
        assertTrue(model.suggestions("isi", null, true).contains("ışık"))
    }

    @Test fun adjacentTranspositionAndFirstLetterTyposAreSuggested() {
        val model = LanguageModel("", "hello world")
        assertEquals(listOf("hello"), model.suggestions("hlelo", null, false))
        assertEquals(listOf("hello"), model.suggestions("jello", null, false))
        assertEquals("hello", model.autocorrect("hlelo", false))
    }

    @Test fun contextRanksMatchingCompletions() {
        val model = LanguageModel("", "hello help helium")
        model.learn("helium", "liquid", false)
        repeat(4) { model.learn("hello", "say", false) }
        assertEquals("helium", model.suggestions("he", "liquid", false).first())
        assertEquals("hello", model.suggestions("he", "say", false).first())
    }

    @Test fun exactPrefixAlwaysBeatsPopularFuzzyMatch() {
        val model = LanguageModel("", "hello helper")
        repeat(100) { model.learn("hello", null, false) }
        assertEquals("helper", model.suggestions("help", null, false).first())
    }

    @Test fun exactKnownWordRemainsAvailable() {
        val model = LanguageModel("", "hello hellos")
        assertEquals("hello", model.suggestions("hello", null, false).first())
    }

    @Test fun invalidAndOversizedPrefixesAreRejected() {
        val model = LanguageModel("", "hello")
        for (prefix in listOf("a".repeat(10000), "abc123", "a/b", "ab cd"))
            assertTrue(model.suggestions(prefix, null, false).isEmpty())
        assertTrue(model.nextWords("a".repeat(10000), false).isEmpty())
    }

    @Test fun unicodeEquivalentWordsShareOneDictionaryEntry() {
        val model = LanguageModel("görüş", "")
        assertTrue(model.isKnown("go\u0308rüş", true))
        assertEquals(listOf("görüş"), model.suggestions("go\u0308r", null, true))
    }

    @Test fun twoEditUnknownWordsAreNotAutomaticallyReplaced() {
        val model = LanguageModel("", "developer")
        assertNull(model.autocorrect("develxpxr", false))
    }
}
