package dev.hackkeys.core

import java.util.Locale

/** Display casing is independent from the lowercase storage keys. */
object WordCase {
    fun apply(candidate: String, typed: String, turkish: Boolean): String {
        if (!turkish && candidate == "i") return "I"
        if (typed.isEmpty() || !typed.first().isUpperCase()) return candidate
        val locale = if (turkish) Locale("tr", "TR") else Locale.ROOT
        return if (typed.length > 1 && typed.all { !it.isLetter() || it.isUpperCase() })
            candidate.uppercase(locale)
        else candidate.take(1).uppercase(locale) + candidate.drop(1)
    }
}
