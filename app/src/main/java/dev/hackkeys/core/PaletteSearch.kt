package dev.hackkeys.core

import java.text.Normalizer
import java.util.Locale

/** Accent-insensitive, multi-term search shared by the offline panels. */
object PaletteSearch {
    fun matches(query: String, vararg fields: String): Boolean {
        val terms = normalize(query).split(Regex("\\s+")).filter { it.isNotEmpty() }
        val haystack = fields.joinToString(" ") { normalize(it) }
        return terms.all { it in haystack }
    }

    private fun normalize(text: String): String = Normalizer.normalize(
        text.lowercase(Locale.ROOT).replace('ı', 'i'), Normalizer.Form.NFD,
    ).replace(Regex("\\p{M}+"), "")
}
