package dev.hackkeys.core

/** Conservative noun inflection recognizer, not a complete Turkish parser.
 * Generates plural + first/second-person plural possessive + ablative forms
 * with four-way vowel harmony and kitap -> kitab consonant softening.
 * Recognition only protects text; generated forms are never automatic edits.
 */
object TurkishMorphology {
    fun recognizes(word: String, roots: Set<String>): Boolean = roots.any { root ->
        if (root.length < 2) false else forms(root).contains(word)
    }

    fun forms(root: String): Set<String> {
        val lastVowel = root.lastOrNull { it in "aeıioöuü" } ?: return emptySet()
        val plural = if (lastVowel in "aıou") "lar" else "ler"
        return buildSet {
            for (stem in listOf(root, root + plural)) {
                val vowel = stem.last { it in "aeıioöuü" }
                val high = when (vowel) { 'a', 'ı' -> "ı"; 'e', 'i' -> "i"; 'o', 'u' -> "u"; else -> "ü" }
                // Softening is lexically restricted: do not assume every final p changes.
                val softened = if (stem == "kitap") "kitab" else stem
                for (person in listOf("m", "n")) {
                    val possessive = softened + (if (stem.last() in "aeıioöuü") "" else high) + person + high + "z"
                    add(possessive)
                    add(possessive + if (vowel in "aıou") "dan" else "den")
                }
            }
        }
    }
}
