package dev.hackkeys.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DeveloperConversionsTest {
    @Test fun utf8HexRoundTrips() {
        val text = "Türkçe 😀"
        assertEquals(text, DeveloperConversions.run("hexdecode", DeveloperConversions.run("hexencode", text)))
        assertEquals("Hi", DeveloperConversions.run("hexdecode", "48 69"))
    }
    @Test fun integerBasesSupportSignsAndLargeValues() {
        assertEquals("ff", DeveloperConversions.run("dec2hex", "255"))
        assertEquals("-255", DeveloperConversions.run("hex2dec", "-0xFF"))
        assertEquals("1010", DeveloperConversions.run("dec2bin", "10"))
        assertEquals("10", DeveloperConversions.run("bin2dec", "0b1010"))
        assertEquals("18446744073709551616", DeveloperConversions.run("hex2dec", "10000000000000000"))
    }
    @Test fun timestampsUseUtcAndSeconds() {
        assertEquals("1970-01-01T00:00:00Z", DeveloperConversions.run("epoch2iso", "0"))
        assertEquals("0", DeveloperConversions.run("iso2epoch", "1970-01-01T01:00:00+01:00"))
    }
    @Test(expected = IllegalArgumentException::class)
    fun oddHexFails() { DeveloperConversions.run("hexdecode", "123") }
    @Test(expected = java.nio.charset.CharacterCodingException::class)
    fun invalidUtf8FailsWithoutReplacement() { DeveloperConversions.run("hexdecode", "ff") }
}
