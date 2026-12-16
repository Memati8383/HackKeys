package dev.hackkeys.core

import java.util.Locale

/** Offline text tools with deterministic casing and stable line order. */
object TextTransforms {
    val ids = setOf("upper", "lower", "snake", "camel", "kebab", "trimlines", "unique",
        "sortlines", "sortlinesdesc", "shellquote", "jsonquote", "unescape", "stats")

    fun run(id: String, text: String, locale: Locale = Locale.ROOT): String = when (id) {
        "upper" -> text.uppercase(locale)
        "lower" -> text.lowercase(locale)
        "snake" -> words(text).joinToString("_") { it.lowercase(locale) }
        "kebab" -> words(text).joinToString("-") { it.lowercase(locale) }
        "camel" -> words(text).mapIndexed { index, word ->
            val lower = word.lowercase(locale)
            if (index == 0) lower else lower.replaceFirstChar { it.titlecase(locale) }
        }.joinToString("")
        "trimlines" -> lines(text).joinToString("\n") { it.trim() }
        "unique" -> lines(text).distinct().joinToString("\n")
        "sortlines" -> lines(text).sorted().joinToString("\n")
        "sortlinesdesc" -> lines(text).sortedDescending().joinToString("\n")
        "shellquote" -> "'" + text.replace("'", "'\"'\"'") + "'"
        "jsonquote" -> quote(text)
        "unescape" -> unescape(text)
        "stats" -> "characters: ${text.codePointCount(0, text.length)}\n" +
            "words: ${Regex("\\S+").findAll(text).count()}\n" +
            "lines: ${if (text.isEmpty()) 0 else lines(text).size}\n" +
            "UTF-8 bytes: ${text.toByteArray(Charsets.UTF_8).size}"
        else -> throw IllegalArgumentException("Unknown text tool: $id")
    }

    private fun words(text: String): List<String> = text
        .replace(Regex("(\\p{Lu})(\\p{Lu}\\p{Ll})"), "$1 $2")
        .replace(Regex("([\\p{Ll}\\p{N}])(\\p{Lu})"), "$1 $2")
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter { it.isNotEmpty() }

    private fun lines(text: String): List<String> = text.replace("\r\n", "\n").replace('\r', '\n').split('\n')

    private fun quote(text: String): String = buildString {
        append('"')
        for (c in text) when (c) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            else -> if (c < ' ') append("\\u" + c.code.toString(16).padStart(4, '0')) else append(c)
        }
        append('"')
    }

    private fun unescape(text: String): String {
        val source = if (text.length >= 2 && text.first() == '"' && text.last() == '"')
            text.substring(1, text.length - 1) else text
        return buildString {
            var i = 0
            while (i < source.length) {
                val c = source[i++]
                if (c != '\\' || i == source.length) { append(c); continue }
                val escaped = source[i++]
                when (escaped) {
                    'n' -> append('\n'); 'r' -> append('\r'); 't' -> append('\t')
                    'b' -> append('\b'); 'f' -> append('\u000C')
                    '\\', '"', '/' -> append(escaped)
                    'u' -> {
                        val hex = source.substring(i, (i + 4).coerceAtMost(source.length))
                        val code = if (hex.length == 4) hex.toIntOrNull(16) else null
                        if (code == null) append("\\u") else { append(code.toChar()); i += 4 }
                    }
                    else -> append('\\').append(escaped)
                }
            }
        }
    }
}
