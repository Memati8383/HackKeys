package dev.hackkeys.core

import java.net.URI
import java.net.URLDecoder
import java.nio.charset.CodingErrorAction
import java.nio.ByteBuffer

/**
 * Offline developer/network helpers. Pure Kotlin, no I/O: every result is
 * computed from the text argument and malformed input fails instead of
 * producing partial output.
 */
object CyberTools {
    val ids = setOf("hexdump", "urlparse", "xor", "unxor", "b32e", "b32d", "httpparse")

    private const val HEXDUMP_LIMIT = 4096
    private const val B32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun run(id: String, text: String): String = when (id) {
        "hexdump" -> hexdump(text)
        "urlparse" -> urlParse(text)
        "xor" -> xorHex(text)
        "unxor" -> unxorHex(text)
        "b32e" -> base32Encode(text.toByteArray(Charsets.UTF_8))
        "b32d" -> utf8(base32Decode(text))
        "httpparse" -> httpParse(text)
        else -> throw IllegalArgumentException("Unknown tool: $id")
    }

    private fun hexdump(text: String): String {
        val bytes = text.toByteArray(Charsets.UTF_8)
        val view = if (bytes.size > HEXDUMP_LIMIT) bytes.copyOf(HEXDUMP_LIMIT) else bytes
        val out = StringBuilder()
        var offset = 0
        while (offset < view.size) {
            val end = minOf(offset + 16, view.size)
            out.append(offset.toString(16).padStart(8, '0')).append("  ")
            for (i in 0 until 16) {
                if (offset + i < end) {
                    out.append((view[offset + i].toInt() and 255).toString(16).padStart(2, '0'))
                    out.append(' ')
                } else out.append("   ")
                if (i == 7) out.append(' ')
            }
            out.append(" |")
            for (i in offset until end) {
                val b = view[i].toInt() and 255
                out.append(if (b in 0x20..0x7E) b.toChar() else '.')
            }
            out.append("|\n")
            offset = end
        }
        if (bytes.size > HEXDUMP_LIMIT) out.append("… ${bytes.size - HEXDUMP_LIMIT} bytes truncated\n")
        return out.toString().trimEnd('\n')
    }

    private fun urlParse(text: String): String {
        val raw = text.trim()
        require(raw.isNotEmpty()) { "Empty URL" }
        val uri = runCatching { URI(raw) }.getOrElse { throw IllegalArgumentException("Invalid URL") }
        val scheme = uri.scheme
        val host = uri.host ?: uri.authority?.substringAfterLast('@')?.substringBefore(':')
        require(!scheme.isNullOrBlank() && !host.isNullOrBlank()) { "URL needs a scheme and host" }
        val out = StringBuilder()
        out.append("scheme: ").append(scheme).append('\n')
        out.append("host: ").append(host).append('\n')
        out.append("port: ").append(if (uri.port > 0) uri.port.toString() else "-").append('\n')
        if (!uri.rawUserInfo.isNullOrBlank()) out.append("user: ").append(uri.rawUserInfo).append('\n')
        out.append("path: ").append(uri.rawPath.orEmpty().ifEmpty { "/" }).append('\n')
        if (!uri.rawFragment.isNullOrBlank()) out.append("fragment: ").append(uri.rawFragment).append('\n')
        val query = uri.rawQuery
        if (!query.isNullOrBlank()) {
            out.append("query:").append('\n')
            for (part in query.split('&')) {
                if (part.isEmpty()) continue
                val eq = part.indexOf('=')
                val key = if (eq >= 0) part.substring(0, eq) else part
                val value = if (eq >= 0) part.substring(eq + 1) else ""
                out.append("  ").append(decodeQuery(key)).append(" = ").append(decodeQuery(value)).append('\n')
            }
        }
        return out.toString().trimEnd('\n')
    }

    private fun decodeQuery(part: String): String = runCatching { URLDecoder.decode(part, "UTF-8") }
        .getOrDefault(part)

    /** Input: first line key, rest data. Output: lowercase hex of key-repeated XOR. */
    private fun xorHex(text: String): String {
        val newline = text.indexOf('\n')
        require(newline > 0) { "Expected key on the first line" }
        val key = text.substring(0, newline).toByteArray(Charsets.UTF_8)
        require(key.isNotEmpty()) { "Empty key" }
        val data = text.substring(newline + 1).toByteArray(Charsets.UTF_8)
        require(data.isNotEmpty()) { "Empty data" }
        return ByteArray(data.size) { (data[it].toInt() xor key[it % key.size].toInt()).toByte() }
            .joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }
    }

    /** Input: first line key, rest hex bytes. Output: UTF-8 text, strict. */
    private fun unxorHex(text: String): String {
        val newline = text.indexOf('\n')
        require(newline > 0) { "Expected key on the first line" }
        val key = text.substring(0, newline).toByteArray(Charsets.UTF_8)
        require(key.isNotEmpty()) { "Empty key" }
        val hex = text.substring(newline + 1).filterNot { it.isWhitespace() }
        require(hex.length % 2 == 0 && hex.isNotEmpty() && hex.all { it in "0123456789abcdefABCDEF" }) {
            "Expected hex bytes on the second line"
        }
        val bytes = ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
        val out = ByteArray(bytes.size) { (bytes[it].toInt() xor key[it % key.size].toInt()).toByte() }
        return utf8(out)
    }

    private fun base32Encode(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val out = StringBuilder((bytes.size + 4) / 5 * 8)
        var buffer = 0
        var bits = 0
        for (b in bytes) {
            buffer = (buffer shl 8) or (b.toInt() and 255)
            bits += 8
            while (bits >= 5) {
                bits -= 5
                out.append(B32_ALPHABET[(buffer shr bits) and 31])
            }
        }
        if (bits > 0) out.append(B32_ALPHABET[(buffer shl (5 - bits)) and 31])
        while (out.length % 8 != 0) out.append('=')
        return out.toString()
    }

    private fun base32Decode(text: String): ByteArray {
        val cleaned = text.filterNot { it.isWhitespace() }.trimEnd('=').uppercase()
        require(cleaned.isNotEmpty() && cleaned.all { it in B32_ALPHABET }) { "Invalid base32 data" }
        val out = java.io.ByteArrayOutputStream()
        var buffer = 0
        var bits = 0
        for (c in cleaned) {
            buffer = (buffer shl 5) or B32_ALPHABET.indexOf(c)
            bits += 5
            if (bits >= 8) {
                bits -= 8
                out.write((buffer shr bits) and 255)
            }
        }
        return out.toByteArray()
    }

    private fun httpParse(text: String): String {
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        val split = normalized.split("\n\n", limit = 2)
        val head = split[0].split('\n').filter { it.isNotEmpty() }
        require(head.isNotEmpty()) { "Empty HTTP message" }
        val start = head[0]
        require(start.contains("HTTP/") || Regex("^[A-Z]+ \\S+ HTTP/\\d").containsMatchIn(start)) {
            "Expected an HTTP request or status line"
        }
        val out = StringBuilder()
        out.append("start: ").append(start).append('\n')
        for (line in head.drop(1)) {
            val colon = line.indexOf(':')
            require(colon > 0) { "Malformed header: $line" }
            out.append(line.substring(0, colon).trim()).append(": ")
                .append(line.substring(colon + 1).trim()).append('\n')
        }
        if (split.size > 1 && split[1].isNotEmpty()) {
            out.append("body: ").append(split[1].replace("\n", "\\n").take(2000))
        }
        return out.toString().trimEnd('\n')
    }

    private fun utf8(bytes: ByteArray): String = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
        .decode(ByteBuffer.wrap(bytes)).toString()
}
