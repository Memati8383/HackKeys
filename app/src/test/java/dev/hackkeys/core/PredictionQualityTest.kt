package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

/** Fixed regression fixtures, not a representative accuracy benchmark. */
class PredictionQualityTest {
    private fun production() = LanguageModel(Data.trWords + " " + PredictionLexicon.turkish,
        Data.enWords + " " + PredictionLexicon.english, priors = PredictionLexicon.weights,
        seedPairs = PredictionLexicon.bigrams)

    @Test fun everydayVocabularyExistsInTheCorrectLanguage() {
        val model = production()
        for (word in listOf("kitap", "Ankara", "Türkiye", "evlerimizden", "geliyorum"))
            assertTrue(word, model.isKnown(word, true))
        for (word in listOf("hello", "thanks", "please", "receive", "don't", "can't"))
            assertTrue(word, model.isKnown(word, false))
    }
    @Test fun exactWordCannotBeDisplacedByLearnedCompletions() {
        val model = LanguageModel("", "cat cater cattle category")
        repeat(100) { for (word in listOf("cater", "cattle", "category")) model.learn(word, null, false) }
        assertEquals("cat", model.suggestions("cat", null, false).first())
    }
    @Test fun languagesDoNotLeakSeedCompletions() {
        val model = LanguageModel("merhaba", "hello")
        assertTrue(model.suggestions("mer", null, false).isEmpty())
        assertTrue(model.suggestions("hel", null, true).isEmpty())
        assertFalse(model.isKnown("merhaba", false))
    }
    @Test fun ambiguousDifferentLengthCorrectionsAreNotAutomatic() {
        assertNull(LanguageModel("", "cat coat").autocorrect("cot", false))
    }
    @Test fun turkishCompletionIsNotReplacedByAnUnrelatedCorrection() {
        val model = production()
        assertEquals("güzel", model.suggestions("guz", null, true).first())
        assertNull(model.autocorrect("guz", true))
    }
    @Test fun correctionsAlwaysMatchTheFirstCandidate() {
        val model = production()
        for ((word, tr) in listOf("merhba" to true, "klvye" to true, "wrold" to false,
            "keybaord" to false, "becuase" to false, "guz" to true)) {
            model.autocorrect(word, tr)?.let { assertEquals(word, it, model.suggestions(word, null, tr).first()) }
        }
    }
    @Test fun commonTyposHaveTheExpectedCandidate() {
        val model = production()
        for ((typed, expected) in mapOf("merhba" to "merhaba", "klvye" to "klavye", "bilgisayra" to "bilgisayar"))
            assertTrue(typed, expected in model.suggestions(typed, null, true))
        for ((typed, expected) in mapOf("helo" to "hello", "wrold" to "world", "keybaord" to "keyboard"))
            assertTrue(typed, expected in model.suggestions(typed, null, false))
    }
    @Test fun rejectionReversesLearningAndSuppressesTheEditForTheSession() {
        val model = LanguageModel("", "hello")
        model.learn("hello", "say", false)
        model.rejectCorrection("helo", "hello", "say", false)
        assertEquals("", model.snapshot().words)
        assertEquals("", model.snapshot().bigrams)
        assertNull(model.autocorrect("helo", false))
        model.endSession()
        assertEquals("hello", model.autocorrect("helo", false))
    }
    @Test fun starterBigramsWorkWithoutLearningAndDoNotSerialize() {
        val model = production()
        assertEquals("ederim", model.nextWords("teşekkür", true).first())
        assertEquals("you", model.nextWords("thank", false).first())
        assertEquals("", model.snapshot().bigrams)
    }
    @Test fun apostropheWordsCanBeLearnedAndRestored() {
        val model = LanguageModel("", "")
        assertTrue(model.learn("don't", null, false))
        val restored = LanguageModel("", "").apply { restore(model.snapshot()) }
        assertTrue(restored.isKnown("don't", false))
        assertFalse(model.learn("bad''word", null, false))
    }
    @Test fun longTermFrequencyStillDistinguishesFrequentWords() {
        val model = LanguageModel("", "aaaa aaab")
        repeat(130) { model.learn("aaaa", null, false); model.learn("aaab", null, false) }
        repeat(1000) { model.learn("aaab", null, false) }
        assertEquals("aaab", model.suggestions("aaa", null, false).first())
    }
    @Test fun contextUsesActualEditorTextAndRespectsSentenceBoundaries() {
        assertEquals("ben", WordContext.previous("ben "))
        assertEquals("hello", WordContext.previous("say hello  "))
        assertNull(WordContext.previous("hello. "))
        assertNull(WordContext.previous("hello\n"))
        assertNull(WordContext.previous("unfinished"))
        assertNull(WordContext.previous("token123secret "))
        assertNull(WordContext.previous("user@example "))
    }
}
