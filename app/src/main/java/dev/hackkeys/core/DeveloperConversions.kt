package dev.hackkeys.core

import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.time.Instant
import java.time.format.DateTimeFormatter

/** Strict conversions: malformed data fails instead of silently losing bytes. */
object DeveloperConversions {
    val ids = setOf("hexencode", "hexdecode", "dec2hex", "hex2dec", "dec2bin", "bin2dec",
        "epoch2iso", "iso2epoch", "calculate")

    fun run(id: String, text: String): String = when (id) {
        "calculate" -> OfflineCalculator.evaluate(text)
        "hexencode" -> text.toByteArray(Charsets.UTF_8).joinToString("") {
            (it.toInt() and 255).toString(16).padStart(2, '0')
        }
        "hexdecode" -> {
            val hex = text.filterNot { it.isWhitespace() }
            require(hex.length % 2 == 0 && hex.all { it in "0123456789abcdefABCDEF" }) { "Invalid hex bytes" }
            val bytes = ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
            Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
        }
        "dec2hex" -> integer(text, 10).toString(16)
        "hex2dec" -> integer(text.trim().replace(Regex("^([+-]?)0[xX]"), "$1"), 16).toString()
        "dec2bin" -> integer(text, 10).toString(2)
        "bin2dec" -> integer(text.trim().replace(Regex("^([+-]?)0[bB]"), "$1"), 2).toString()
        "epoch2iso" -> DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochSecond(text.trim().toLong()))
        "iso2epoch" -> Instant.parse(text.trim()).epochSecond.toString()
        else -> throw IllegalArgumentException("Unknown conversion")
    }

    private fun integer(text: String, radix: Int): BigInteger {
        val number = text.trim()
        require(number.length in 1..4096) { "Integer too long or empty" }
        return BigInteger(number, radix)
    }
}
