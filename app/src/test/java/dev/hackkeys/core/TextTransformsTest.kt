package dev.hackkeys.core

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextTransformsTest {
    @Test fun identifiersHandleAcronymsAndUnicode() {
        assertEquals("http_server_ölçüm_2", TextTransforms.run("snake", "HTTPServer Ölçüm 2"))
        assertEquals("helloWorld", TextTransforms.run("camel", "hello_world"))
        assertEquals("hello-world", TextTransforms.run("kebab", "helloWorld"))
    }
    @Test fun casingRespectsExplicitTurkishLocale() {
        assertEquals("İI", TextTransforms.run("upper", "iı", Locale("tr")))
        assertEquals("iı", TextTransforms.run("lower", "İI", Locale("tr")))
    }
    @Test fun linesNormalizeAndDeduplicateStably() {
        assertEquals("b\na\n", TextTransforms.run("unique", "b\r\na\r\nb\r\n"))
        assertEquals("a\nb", TextTransforms.run("sortlines", "b\na"))
        assertEquals("b\na", TextTransforms.run("sortlinesdesc", "a\nb"))
        assertEquals("a\nb", TextTransforms.run("trimlines", " a \n\tb "))
    }
    @Test fun shellQuotingCannotTerminateTheQuotedArgument() {
        assertEquals("'a'\"'\"'b $(id)'", TextTransforms.run("shellquote", "a'b $(id)"))
    }
    @Test fun jsonEscapesRoundTripIncludingControlCharacters() {
        val text = "\"\\\n\r\t\b\u000C\u0001😀"
        assertEquals(text, TextTransforms.run("unescape", TextTransforms.run("jsonquote", text)))
    }
    @Test fun malformedEscapesRemainLiteral() {
        assertEquals("\\u12xx\\q\\", TextTransforms.run("unescape", "\\u12xx\\q\\"))
        assertEquals("ğ", TextTransforms.run("unescape", "\\u011f"))
    }
    @Test fun statisticsCountCodePointsNotSurrogateHalves() {
        val result = TextTransforms.run("stats", "a 😀")
        assertTrue(result.contains("characters: 3\nwords: 2\nlines: 1\nUTF-8 bytes: 6"))
    }
}
