package dev.hackkeys.core

import org.junit.Assert.*
import org.junit.Test

class AuditRegressionTest {
    @Test fun learnedBigramsMustNotLeakAcrossLanguagesEvenForSharedWords() {
        val model = LanguageModel("test hello", "test hello")
        model.learn("hello", "test", true)
        assertEquals(listOf("hello"), model.nextWords("test", true))
        assertTrue(model.nextWords("test", false).isEmpty())
        val restored = LanguageModel("test hello", "test hello").apply { restore(model.snapshot()) }
        assertEquals(listOf("hello"), restored.nextWords("test", true))
        assertTrue(restored.nextWords("test", false).isEmpty())
    }
    @Test fun contextualCorrectionCannotDisagreeWithDisplayedFirstCandidate() {
        val model = LanguageModel("", "some cat cut", priors = mapOf("cat" to 100),
            seedPairs = mapOf("some\u0002cut" to 100))
        val visible = model.suggestions("cot", "some", false)
        val correction = model.decide("cot", "some", false).correction
        assertEquals("cut", visible.first())
        assertTrue("visible=$visible correction=$correction", correction == null || correction == visible.first())
    }
    @Test fun learnedWordsDoNotLeakAcrossLanguages() {
        val model = LanguageModel("merhaba", "hello")
        model.learn("merhaba", null, true)
        assertEquals(listOf("merhaba"), model.suggestions("mer", null, true))
        assertTrue(model.suggestions("mer", null, false).isEmpty())
        assertFalse(model.isKnown("merhaba", false))
        val restored = LanguageModel("merhaba", "hello").apply { restore(model.snapshot()) }
        assertEquals(listOf("merhaba"), restored.suggestions("mer", null, true))
        assertTrue(restored.suggestions("mer", null, false).isEmpty())
    }
    @Test fun validInflectedWordIsOfferedAsItself() {
        val model = LanguageModel("ev kitap", "")
        assertEquals("evlerinizden", model.suggestions("evlerinizden", null, true).first())
        assertEquals("kitabınızdan", model.suggestions("kitabınızdan", null, true).first())
        assertNull(model.autocorrect("evlerinizden", true, null))
    }
    @Test fun contractionsProvideContext() {
        assertEquals("don't", WordContext.previous("don't "))
        assertEquals("Ankara'da", WordContext.previous("gelen Ankara'da "))
        // A trailing apostrophe is punctuation, not part of the word.
        assertEquals("hello", WordContext.previous("hello' "))
        assertNull(WordContext.previous("'hello "))
    }
    @Test fun learningASeedBigramMustNotWeakenIt() {
        val model = LanguageModel("", "good morning evening", seedPairs = mapOf(
            "good\u0002morning" to 3, "good\u0002evening" to 2))
        assertEquals("morning", model.nextWords("good", false).first())
        model.learn("morning", "good", false)
        assertEquals("morning", model.nextWords("good", false).first())
    }
    @Test fun validTurkishPossessiveFormsMustNotChangePerson() {
        val model = LanguageModel("ev kitap evlerimizden", "")
        for (word in listOf("evlerinizden", "evlerimizden", "kitabımızdan", "kitabınızdan")) {
            assertTrue(word, model.isKnown(word, true))
            assertNull(word, model.autocorrect(word, true))
        }
    }

    @Test fun generatedPossessivesRespectFourWayVowelHarmony() {
        assertTrue("evlerinizden" in TurkishMorphology.forms("ev"))
        assertTrue("kitabımızdan" in TurkishMorphology.forms("kitap"))
        assertTrue("kitabınızdan" in TurkishMorphology.forms("kitap"))
        assertTrue("gözümüzden" in TurkishMorphology.forms("göz"))
        assertTrue("okulumuzdan" in TurkishMorphology.forms("okul"))
        assertFalse("evlarımızdan" in TurkishMorphology.forms("ev"))
    }
}
