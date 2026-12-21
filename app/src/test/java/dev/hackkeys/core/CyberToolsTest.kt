package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberToolsTest {
    @Test fun hexdumpShowsOffsetHexAndAscii() {
        val out = Tools.execute("hexdump", "Hi").getOrThrow()
        assertTrue(out.startsWith("00000000  48 69"))
        assertTrue(out.endsWith("|Hi|"))
        assertEquals(1, out.lines().size)
        assertTrue(Tools.execute("hexdump", "x".repeat(5000)).getOrThrow().contains("truncated"))
    }

    @Test fun urlParseSplitsSchemeHostPathAndQuery() {
        val out = Tools.execute("urlparse", "https://user@example.com:8443/a/b?x=1&y=hello+world#top").getOrThrow()
        assertTrue(out.contains("scheme: https"))
        assertTrue(out.contains("host: example.com"))
        assertTrue(out.contains("port: 8443"))
        assertTrue(out.contains("path: /a/b"))
        assertTrue(out.contains("  x = 1"))
        assertTrue(out.contains("  y = hello world"))
        assertTrue(out.contains("fragment: top"))
        assertTrue(Tools.execute("urlparse", "not a url").isFailure)
    }

    @Test fun xorRoundTripsThroughHex() {
        val encoded = Tools.execute("xor", "key\nsecret message").getOrThrow()
        assertEquals("secret message", Tools.execute("unxor", "key\n$encoded").getOrThrow())
        assertTrue(Tools.execute("xor", "no newline").isFailure)
    }

    @Test fun base32MatchesRfc4648Vectors() {
        assertEquals("MZXW6===", Tools.execute("b32e", "foo").getOrThrow())
        assertEquals("foo", Tools.execute("b32d", "MZXW6===").getOrThrow())
        assertEquals("", Tools.execute("b32e", "").getOrThrow())
        assertTrue(Tools.execute("b32d", "MZXW6!").isFailure)
        assertTrue(Tools.execute("b32d", "/w==").isFailure)
    }

    @Test fun httpParseExtractsStartLineHeadersAndBody() {
        val raw = "GET /x HTTP/1.1\r\nHost: example.com\r\nX-Test: 1\r\n\r\nbody"
        val out = Tools.execute("httpparse", raw).getOrThrow()
        assertTrue(out.contains("start: GET /x HTTP/1.1"))
        assertTrue(out.contains("Host: example.com"))
        assertTrue(out.contains("X-Test: 1"))
        assertTrue(out.contains("body: body"))
        assertTrue(Tools.execute("httpparse", "not http").isFailure)
    }

    @Test fun keyOverridesValidateAndRoundTrip() {
        val rows = mapOf("|" to "| grep ", "q" to "quit")
        val encoded = KeyOverrides.encode(rows)
        assertEquals(rows, KeyOverrides.decode(encoded))
        assertTrue(KeyOverrides.validBlob(encoded))
        assertFalse(KeyOverrides.validBlob("=value"))
        assertFalse(KeyOverrides.validBlob("a=b\u0001bad"))
        assertTrue(KeyOverrides.validBlob(""))
        assertFalse(KeyOverrides.validKey("a b"))
        assertFalse(KeyOverrides.validValue("line\nbreak"))
    }

    @Test fun terminalPackagesValidateAndToggle() {
        val list = TerminalPackages.toggle(emptyList(), "com.example.ssh")
        assertEquals(listOf("com.example.ssh"), list)
        assertEquals(listOf("com.example.ssh"), TerminalPackages.decode(TerminalPackages.encode(list)))
        assertTrue(TerminalPackages.toggle(list, "com.example.ssh").isEmpty())
        assertTrue(TerminalPackages.decode("not a package,com.ok.app").containsExactly("com.ok.app"))
        assertFalse(TerminalPackages.valid("singleword"))
    }

    private fun List<String>.containsExactly(value: String) = size == 1 && first() == value
}
