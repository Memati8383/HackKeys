package dev.hackkeys.core

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Offline text utilities: nothing is sent anywhere, every result is computed on the
 * device. The command panel runs these against the selection or the clipboard.
 */
object Tools {

    data class Tool(val id: String, val tr: String, val en: String)

    val all: List<Tool> = listOf(
        Tool("b64e", "Base64 kodla", "Base64 encode"),
        Tool("b64d", "Base64 çöz", "Base64 decode"),
        Tool("url e", "URL kodla", "URL encode"),
        Tool("urld", "URL çöz", "URL decode"),
        Tool("sha256", "SHA-256", "SHA-256"),
        Tool("md5", "MD5", "MD5"),
        Tool("uuid", "UUID üret", "Generate UUID"),
        Tool("epoch", "Unix zaman", "Unix time"),
        Tool("iso", "ISO tarih", "ISO date"),
        Tool("json", "JSON biçimle", "Format JSON"),
        Tool("jwt", "JWT çöz", "Decode JWT"),
    )

    /**
     * @param src text to operate on (the selection, or the clipboard when nothing
     *            is selected). Generators ignore it.
     */
    fun run(id: String, src: String): String {
        val text = src
        return try {
            when (id) {
                "b64e" -> Base64.encodeToString(text.toByteArray(), Base64.NO_WRAP)
                "b64d" -> String(Base64.decode(text.trim(), Base64.DEFAULT))
                "url e" -> URLEncoder.encode(text, "UTF-8")
                "urld" -> URLDecoder.decode(text, "UTF-8")
                "sha256" -> digest("SHA-256", text)
                "md5" -> digest("MD5", text)
                "uuid" -> UUID.randomUUID().toString()
                "epoch" -> (System.currentTimeMillis() / 1000).toString()
                "iso" -> SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date())
                "json" -> prettify(text)
                "jwt" -> decodeJwt(text)
                else -> text
            }
        } catch (e: Exception) {
            "! ${e.javaClass.simpleName}: ${e.message ?: ""}"
        }
    }

    private fun digest(alg: String, text: String): String =
        MessageDigest.getInstance(alg).digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun prettify(text: String): String {
        val t = text.trim()
        return when {
            t.startsWith("{") -> JSONObject(t).toString(2)
            t.startsWith("[") -> JSONArray(t).toString(2)
            else -> t
        }
    }

    private fun decodeJwt(token: String): String {
        val parts = token.trim().split('.')
        if (parts.size < 2) return token
        val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
        return try {
            JSONObject(payload).toString(2)
        } catch (e: Exception) {
            payload
        }
    }
}
