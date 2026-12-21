package dev.hackkeys.core

/** Conservative noun inflection recognizer, not a complete Turkish parser.
 * Generates plural + first/second-person plural possessive + ablative forms
 * with four-way vowel harmony and kitap -> kitab consonant softening.
 * Recognition only protects text; generated forms are never automatic edits.
 */
object TurkishMorphology {
    // The seed root set is stable for the whole process, so the generated forms
    // are indexed once per set instead of rebuilding a Set per root on every
    // keystroke. A different root set (tests, future dictionaries) replaces it.
    @Volatile private var cachedRoots: Set<String>? = null
    @Volatile private var cachedForms: Set<String> = emptySet()

    fun recognizes(word: String, roots: Set<String>): Boolean = indexFor(roots).contains(word)

    private fun indexFor(roots: Set<String>): Set<String> {
        if (cachedRoots === roots) return cachedForms
        return synchronized(this) {
            if (cachedRoots === roots) cachedForms
            else {
                val built = buildSet {
                    for (root in roots) if (root.length >= 2) addAll(forms(root))
                }
                cachedForms = built
                cachedRoots = roots
                built
            }
        }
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
