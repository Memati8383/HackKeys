package dev.hackkeys.core

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.Base64
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/**
 * Offline text utilities: nothing is sent anywhere, every result is computed on the
 * device. The command panel runs these against the selection or the clipboard.
 */
object Tools {

    data class Tool(val id: String, val tr: String, val en: String) {
        val requiresInput: Boolean get() = id !in setOf("uuid", "epoch", "iso")
    }

    val all: List<Tool> = listOf(
        Tool("b64e", "Base64 kodla", "Base64 encode"),
        Tool("b64d", "Base64 çöz", "Base64 decode"),
        Tool("urle", "URL kodla", "URL encode"),
        Tool("urld", "URL çöz", "URL decode"),
        Tool("sha256", "SHA-256", "SHA-256"),
        Tool("md5", "MD5", "MD5"),
        Tool("uuid", "UUID üret", "Generate UUID"),
        Tool("epoch", "Unix zaman", "Unix time"),
        Tool("iso", "ISO tarih", "ISO date"),
        Tool("json", "JSON biçimle", "Format JSON"),
        Tool("jwt", "JWT çöz", "Decode JWT"),
        Tool("upper", "BÜYÜK HARF", "UPPERCASE"),
        Tool("lower", "küçük harf", "lowercase"),
        Tool("snake", "snake_case dönüştür", "Convert to snake_case"),
        Tool("camel", "camelCase dönüştür", "Convert to camelCase"),
        Tool("kebab", "kebab-case dönüştür", "Convert to kebab-case"),
        Tool("trimlines", "Satır boşluklarını temizle", "Trim lines"),
        Tool("unique", "Yinelenen satırları kaldır", "Remove duplicate lines"),
        Tool("sortlines", "Satırları sırala (A–Z)", "Sort lines (A–Z)"),
        Tool("sortlinesdesc", "Satırları sırala (Z–A)", "Sort lines (Z–A)"),
        Tool("shellquote", "Shell için güvenli tırnakla", "Quote for shell"),
        Tool("jsonquote", "JSON metni kaçışla", "Escape JSON string"),
        Tool("unescape", "Metin kaçışlarını çöz", "Unescape text"),
        Tool("stats", "Metin istatistikleri", "Text statistics"),
        Tool("calculate", "Hesap makinesi (+ − * / %)", "Calculator (+ − * / %)"),
        Tool("hexencode", "UTF-8 → Hex", "UTF-8 → Hex"),
        Tool("hexdecode", "Hex → UTF-8", "Hex → UTF-8"),
        Tool("dec2hex", "Onluk → Onaltılık", "Decimal → Hexadecimal"),
        Tool("hex2dec", "Onaltılık → Onluk", "Hexadecimal → Decimal"),
        Tool("dec2bin", "Onluk → İkilik", "Decimal → Binary"),
        Tool("bin2dec", "İkilik → Onluk", "Binary → Decimal"),
        Tool("epoch2iso", "Unix saniye → ISO tarih", "Unix seconds → ISO date"),
        Tool("iso2epoch", "ISO tarih → Unix saniye", "ISO date → Unix seconds"),
        Tool("hexdump", "Hex dump (offset + ASCII)", "Hex dump (offset + ASCII)"),
        Tool("urlparse", "URL ayrıştır", "Parse URL"),
        Tool("xor", "XOR (ilk satır anahtar) → hex", "XOR (key on first line) → hex"),
        Tool("unxor", "XOR hex çöz → metin", "XOR hex decode → text"),
        Tool("b32e", "Base32 kodla", "Base32 encode"),
        Tool("b32d", "Base32 çöz", "Base32 decode"),
        Tool("httpparse", "HTTP istek/yanıt ayrıştır", "Parse HTTP request/response"),
    )

    /**
     * @param src text to operate on (the selection, or the clipboard when nothing
     *            is selected). Generators ignore it.
     */
    fun run(id: String, src: String, locale: Locale = Locale.ROOT): String {
        return execute(id, src, locale).getOrElse { e ->
            "! ${e.javaClass.simpleName}: ${e.message ?: ""}"
        }
    }

    fun execute(id: String, src: String, locale: Locale = Locale.ROOT): Result<String> = runCatching {
        val text = src
        require(text.length <= 100_000) { "Input exceeds 100000 characters" }
        when {
            id in TextTransforms.ids -> TextTransforms.run(id, text, locale)
            id in DeveloperConversions.ids -> DeveloperConversions.run(id, text)
            id in CyberTools.ids -> CyberTools.run(id, text)
            else -> when (id) {
                "b64e" -> Base64.getEncoder().encodeToString(text.toByteArray(Charsets.UTF_8))
                "b64d" -> utf8(Base64.getDecoder().decode(text.filterNot { it.isWhitespace() }))
                "urle" -> URLEncoder.encode(text, "UTF-8")
                "urld" -> URLDecoder.decode(text, "UTF-8")
                "sha256" -> digest("SHA-256", text)
                "md5" -> digest("MD5", text)
                "uuid" -> UUID.randomUUID().toString()
                "epoch" -> (System.currentTimeMillis() / 1000).toString()
                "iso" -> SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date())
                "json" -> prettify(text)
                "jwt" -> decodeJwt(text)
                else -> throw IllegalArgumentException("Unknown tool: $id")
            }
        }
    }

    private fun digest(alg: String, text: String): String =
        MessageDigest.getInstance(alg).digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun utf8(bytes: ByteArray): String = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
        .decode(ByteBuffer.wrap(bytes)).toString()

    private fun prettify(text: String): String {
        val t = text.trim()
        return when {
            t.startsWith("{") -> JSONObject(t).toString(2)
            t.startsWith("[") -> JSONArray(t).toString(2)
            else -> throw IllegalArgumentException("Expected a JSON object or array")
        }
    }

    private fun decodeJwt(token: String): String {
        val parts = token.trim().split('.')
        require(parts.size == 3 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) { "Invalid JWT format" }
        val payload = utf8(Base64.getUrlDecoder().decode(parts[1]))
        return try {
            JSONObject(payload).toString(2)
        } catch (e: Exception) {
            payload
        }
    }
}
