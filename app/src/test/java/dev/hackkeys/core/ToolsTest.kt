package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolsTest {
    @Test fun base64RoundTripsUtf8AndWhitespace() {
        val source = "Türkçe 😀"
        val encoded = Tools.execute("b64e", source).getOrThrow()
        assertEquals(source, Tools.execute("b64d", "\n$encoded\n").getOrThrow())
    }
    @Test fun malformedBase64AndInvalidUtf8Fail() {
        assertTrue(Tools.execute("b64d", "a!b?").isFailure)
        assertTrue(Tools.execute("b64d", "/w==").isFailure)
    }
    @Test fun digestAndUrlToolsAreDeterministic() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Tools.run("sha256", ""))
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", Tools.run("md5", ""))
        val source = "a+b ç/?"
        assertEquals(source, Tools.execute("urld", Tools.execute("url e", source).getOrThrow()).getOrThrow())
    }
    @Test fun failureIsNotConfusedWithLegitimateOutput() {
        assertEquals("! HELLO", Tools.execute("upper", "! hello").getOrThrow())
        assertTrue(Tools.execute("unknown", "text").isFailure)
        assertTrue(Tools.execute("calculate", "1/0").isFailure)
    }
    @Test fun overLimitInputFailsBeforeConversion() {
        assertTrue(Tools.execute("upper", "x".repeat(100001)).isFailure)
    }
    @Test fun toolIdsAreUnique() {
        assertEquals(Tools.all.size, Tools.all.map { it.id }.distinct().size)
    }
    @Test fun generatorsDoNotNeedClipboardAccess() {
        assertTrue(Tools.all.filter { !it.requiresInput }.map { it.id }.toSet() == setOf("uuid", "epoch", "iso"))
    }
}
