package dev.hackkeys.core

import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class LanguageModelTest {
    @Test fun glideToleratesIntermediateKeysAndRepeatedWordLetters() {
        assertEquals(listOf("hello"), LanguageModel("", "hello").glide("hgelo", false))
        assertTrue(LanguageModel("", "hello").glide("xgelo", false).isEmpty())
    }
    private fun model(capacity: Int = 2500) = LanguageModel("istanbul ışık merhaba dünya", "hello help helium world", capacity)

    @Test fun turkishCasingFollowsLayout() {
        val model = model()
        assertTrue(model.isKnown("İSTANBUL", true))
        assertTrue(model.isKnown("IŞIK", true))
        assertEquals(listOf("istanbul"), model.suggestions("İS", null, true))
    }

    @Test fun englishDoesNotDependOnDeviceLanguage() {
        val old = Locale.getDefault()
        try {
            Locale.setDefault(Locale("tr", "TR"))
            assertTrue(LanguageModel("", "INPUT").isKnown("INPUT", false))
        } finally { Locale.setDefault(old) }
    }

    @Test fun rankingIsDeterministicAndBounded() {
        val model = model()
        assertEquals(listOf("help", "hello", "helium"), model.suggestions("he", null, false))
        assertEquals(listOf("help"), model.suggestions("he", null, false, 1))
        assertTrue(model.suggestions("he", null, false, -1).isEmpty())
        assertTrue(model.glide("he", false, 0).isEmpty())
    }

    @Test fun learnedWordsAndBigramsSurviveLegacyRoundTrip() {
        val model = model()
        model.learn("developer", "hello", false)
        val restored = model().apply { restore(model.snapshot()) }
        assertTrue(restored.isKnown("developer", false))
        assertEquals(listOf("developer"), restored.nextWords("HELLO", false))
        assertEquals(model.snapshot(), restored.snapshot())
    }

    @Test fun invalidPersistedRowsDoNotPoisonModel() {
        val model = model()
        model.restore(LanguageModel.Snapshot("secret42=9\u0001bad=-2\u0001overflow=2147483647\u0001oops=x", "bad=9"))
        assertFalse(model.isKnown("secret42", false))
        assertFalse(model.isKnown("bad", false))
        assertTrue(model.isKnown("overflow", false))
        assertTrue(model.snapshot().words.contains("overflow=1000000"))
        assertEquals("", model.snapshot().bigrams)
    }

    @Test fun inMemoryLearningHasAHardCapacity() {
        val model = model(2)
        model.learn("alpha", null, false)
        model.learn("beta", null, false)
        model.learn("gamma", null, false)
        assertFalse(model.isKnown("alpha", false))
        assertTrue(model.isKnown("beta", false))
        assertTrue(model.isKnown("gamma", false))
    }

    @Test fun learningRejectsSecretsAndOversizedContext() {
        val model = model()
        assertFalse(model.learn("token123", null, false))
        assertFalse(model.learn("a".repeat(39), null, false))
        assertTrue(model.learn("safe", "a".repeat(39), false))
        assertEquals("", model.snapshot().bigrams)
    }

    @Test fun clearingKeepsSeedDictionary() {
        val model = model()
        model.learn("developer", "hello", false)
        model.clear()
        assertFalse(model.isKnown("developer", false))
        assertTrue(model.isKnown("hello", false))
        assertTrue(model.nextWords("hello", false).isEmpty())
    }

    @Test fun autocorrectIsConservative() {
        val model = model()
        assertEquals("hello", model.autocorrect("hellp", false))
        assertNull(model.autocorrect("hel", false))
        assertNull(model.autocorrect("hello", false))
        assertNull(model.autocorrect("hell0", false))
        assertNull(model.autocorrect("a".repeat(10000), false))
    }

    @Test fun glideReturnsOnlyOrderedPaths() {
        assertEquals(listOf("hello"), model().glide("hlo", false))
    }

    @Test fun commonSingleLetterWordsCanBeKnownAndPredicted() {
        val model = LanguageModel("o", "I a")
        assertTrue(model.isKnown("I", false))
        assertTrue(model.isKnown("a", false))
        assertTrue(model.isKnown("o", true))
        assertTrue(model.learn("a", "i", false))
        val restored = LanguageModel("", "").apply { restore(model.snapshot()) }
        assertEquals(listOf("a"), restored.nextWords("I", false))
        assertFalse(model.learn("x", null, false))
    }
}
