package dev.hackkeys.core

import java.util.Locale
import java.util.PriorityQueue
import kotlin.math.ln

/** Pure, bounded local language model. Android only owns persistence and preferences. */
class LanguageModel(turkishSeed: String, englishSeed: String, private val capacity: Int = 2500,
    private val priors: Map<String, Int> = emptyMap(), private val seedPairs: Map<String, Int> = emptyMap()) {
    init { require(capacity > 0) }

    data class Snapshot(val words: String, val bigrams: String)
    private data class Candidate(val word: String, val score: Long)
    data class Decision(val suggestions: List<String>, val correction: String?)

    /** Shared context-bearing decision for display and space acceptance. */
    fun decide(raw: String, previous: String?, turkish: Boolean, limit: Int = 3): Decision {
        val visible = rankSuggestions(raw, previous, turkish, limit)
        val correction = correctionCandidate(raw, previous, turkish)
        return Decision(visible, correction?.takeIf { it == visible.firstOrNull() })
    }

    private val seedTr = dictionary(turkishSeed, true)
    private val seedEn = dictionary(englishSeed, false)
    private val learned = LinkedHashMap<String, Int>(16, 0.75f, true)
    private val pairs = LinkedHashMap<String, Int>(16, 0.75f, true)
    private val base = (seedTr + seedEn).associateWith { priors[it]?.coerceIn(1, 1000) ?: 11 }
    private val byLength = base.keys.groupBy { it.length }
    private val prefixIndex = base.keys.flatMap { word -> (1..word.length).map { word.take(it) to word } }
        .groupBy({ it.first }, { it.second })
    private val foldedIndex = base.keys.flatMap { word -> (1..word.length).map { fold(word.take(it)) to word } }
        .groupBy({ it.first }, { it.second })
    private val rejected = LinkedHashSet<String>()
    private val folded = base.keys.associateWith { fold(it) }
    private val ranked = compareByDescending<Candidate> { it.score }.thenBy { it.word }

    /** New personal words carry their language; legacy rows stay readable. */
    private fun tag(turkish: Boolean) = if (turkish) "tr:" else "en:"
    private fun isTagged(key: String) = key.startsWith("tr:") || key.startsWith("en:")
    private fun untag(key: String) = if (isTagged(key)) key.substring(3) else key
    private fun learnedKey(word: String, turkish: Boolean) = tag(turkish) + word

    /**
     * Tagged evidence counts only for its own language. Untagged legacy rows
     * predate tagging, so they remain usable in both to avoid losing user data.
     */
    private fun learnedCount(word: String, turkish: Boolean): Int =
        (learned[learnedKey(word, turkish)] ?: 0) + (learned[word] ?: 0)

    private fun learnedWords(turkish: Boolean): Sequence<String> = learned.keys.asSequence()
        .filter { !isTagged(it) || it.startsWith(tag(turkish)) }.map { untag(it) }

    private fun dictionary(blob: String, turkish: Boolean): Set<String> =
        blob.splitToSequence(Regex("\\s+")).map { normalize(it, turkish) }
            .filter { validWord(it) }.toSet()

    fun isKnown(word: String, turkish: Boolean): Boolean {
        val key = normalize(word, turkish)
        return key in (if (turkish) seedTr else seedEn) || learnedCount(key, turkish) > 0 ||
            (turkish && TurkishMorphology.recognizes(key, seedTr))
    }

    fun suggestions(prefix: String, previous: String?, turkish: Boolean, limit: Int = 3): List<String> {
        return decide(prefix, previous, turkish, limit).suggestions
    }

    private fun rankSuggestions(prefix: String, previous: String?, turkish: Boolean, limit: Int): List<String> {
        if (limit <= 0) return emptyList()
        if (prefix.length > 76) return emptyList()
        val key = normalize(prefix, turkish)
        if (key.isBlank()) return nextWords(previous, turkish, limit)
        if (!validPrefix(key)) return emptyList()
        val language = if (turkish) seedTr else seedEn
        val plain = fold(key)
        val context = context(previous, turkish)
        val morphValid = turkish && TurkishMorphology.recognizes(key, seedTr)
        val candidates = LinkedHashSet<String>()
        candidates.addAll(prefixIndex[key].orEmpty())
        if (turkish && key.length >= 3) candidates.addAll(foldedIndex[plain].orEmpty())
        if (key.length >= 3) for (length in (key.length - 1)..(key.length + 1)) candidates.addAll(byLength[length].orEmpty())
        candidates.addAll(learnedWords(turkish))
        // A typo is not an error when the word is a valid inflected form of a
        // known Turkish root: offer the typed form itself instead of a near miss.
        if (morphValid) candidates.add(key)
        return best(limit) { offer ->
            for (word in candidates) {
                if (word !in language && learnedCount(word, turkish) <= 0 && !(morphValid && word == key)) continue
                val frequency = (base[word] ?: 10) + learnedCount(word, turkish) * 8
                val wordPlain = folded[word] ?: fold(word)
                val tier = when {
                    word == key -> 4
                    word.startsWith(key) -> 3
                    turkish && key.length >= 3 && wordPlain.startsWith(plain) -> 2
                    key.length >= 3 && kotlin.math.abs(word.length - key.length) <= 1 &&
                        distance(key, word, 1) <= 1 -> 1
                    else -> 0
                }
                if (tier > 0) offer(Candidate(word, tier * 1_000_000L +
                    frequencyScore(frequency) +
                    frequencyScore(context[word] ?: 0) * 3L -
                    kotlin.math.abs(word.length - key.length) * 3L +
                     (if (word in language) 200L else 0L) +
                     (if (tier == 1 && key.length >= 5 && word.length == key.length) 500L else 0L)))
            }
        }
    }

    fun nextWords(previous: String?, turkish: Boolean, limit: Int = 3): List<String> {
        if (previous == null || previous.length > 76 || limit <= 0) return emptyList()
        val prefix = normalize(previous, turkish) + '\u0002'
        return best(limit) { offer ->
            val language = if (turkish) seedTr else seedEn
            for ((pair, count) in combinedPairs(turkish)) {
                val word = pair.substringAfter('\u0002', "")
                if (pair.startsWith(prefix) && (word in language || learnedCount(word, turkish) > 0))
                    offer(Candidate(word, count.toLong()))
            }
        }
    }

    fun autocorrect(raw: String, turkish: Boolean, previous: String? = null): String? =
        decide(raw, previous, turkish).correction

    private fun correctionCandidate(raw: String, previous: String?, turkish: Boolean): String? {
        if (raw.length > 76) return null
        val key = normalize(raw, turkish)
        if (key.length !in 3..38 || !validWord(key) || isKnown(key, turkish)) return null
        if (rejectionKey(key, turkish) in rejected) return null
        val language = if (turkish) seedTr else seedEn
        if (language.any { it.length > key.length && (it.startsWith(key) ||
                (turkish && fold(it).startsWith(fold(key)) && fold(it) != fold(key))) }) return null
        // Suggestions may be adventurous; automatic replacement stays one edit away.
        val cap = 1
        val evidence = context(previous, turkish)
        fun correctionScore(word: String): Long = frequencyScore((base[word] ?: 10) + learnedCount(word, turkish) * 8) +
            frequencyScore(evidence[word] ?: 0) * 3L +
            (if (key.length >= 5 && word.length == key.length) 500L else 0L)
        val choices = best(2) { offer ->
            val possible = LinkedHashSet<String>()
            for (length in (key.length - 1)..(key.length + 1)) possible.addAll(byLength[length].orEmpty())
            possible.addAll(learnedWords(turkish))
            for (word in possible) {
                if ((word in language || learnedCount(word, turkish) > 0) &&
                    kotlin.math.abs(word.length - key.length) <= cap
                ) {
                    val distance = distance(key, word, cap)
                    if (distance <= cap) offer(Candidate(word, correctionScore(word) - distance * 120L -
                        kotlin.math.abs(word.length - key.length) * 4L))
                }
            }
        }
        val winner = choices.firstOrNull() ?: return null
        val runner = choices.getOrNull(1)
        // Equal-quality alternatives are a user choice, not an automatic edit.
        if (runner != null && correctionScore(winner) - correctionScore(runner) < 400L) return null
        // Never silently apply a correction different from the first visible candidate.
        return winner
    }

    fun glide(path: String, turkish: Boolean, limit: Int = 3): List<String> {
        if (limit <= 0) return emptyList()
        val key = normalize(path, turkish).filter { it.isLetter() }
        if (key.length !in 2..64) return emptyList()
        return best(limit) { offer ->
            forEachWord(turkish) { word, frequency ->
                if (word !in (if (turkish) seedTr else seedEn) && learnedCount(word, turkish) <= 0) return@forEachWord
                if (word.length !in 2..(key.length + 5) || word.first() != key.first()) return@forEachWord
                val compactWord = buildString(word.length) { for (c in word) if (lastOrNull() != c) append(c) }
                val direct = subsequence(key, word)
                val noisy = key.length >= compactWord.length && word.last() == key.last() && subsequence(compactWord, key)
                if (word.length in 2..(key.length + 5) && word.first() == key.first() &&
                    (key.length <= 3 || word.last() == key.last()) && (direct || noisy)
                ) offer(Candidate(word, frequency * 10L - kotlin.math.abs(word.length - key.length) * 6L + if (direct) 20 else 0))
            }
        }
    }

    fun learn(raw: String, previous: String?, turkish: Boolean): Boolean {
        val word = normalize(raw.trim(), turkish)
        if (!validWord(word)) return false
        increment(learned, learnedKey(word, turkish))
        val prev = previous?.let { normalize(it, turkish) }
        if (prev != null && validWord(prev)) increment(pairs, pairKey(prev, word, turkish))
        return true
    }

    fun restore(snapshot: Snapshot) {
        clear()
        // Keys may be tagged ("tr:word") or legacy untagged rows.
        restoreRows(snapshot.words, learned) { validWord(untag(it)) }
        restoreRows(snapshot.bigrams, pairs) {
            val parts = it.removePrefix("tr:").removePrefix("en:").split('\u0002')
            parts.size == 2 && parts.all { word -> validWord(word) }
        }
    }

    fun snapshot(): Snapshot = Snapshot(encode(learned), encode(pairs))
    fun clear() { learned.clear(); pairs.clear(); rejected.clear() }

    /** Rejected automatic edits are session-local and never serialize the typed text. */
    fun rejectCorrection(typed: String, committed: String, previous: String?, turkish: Boolean) {
        rejected.add(rejectionKey(normalize(typed, turkish), turkish))
        while (rejected.size > 128) rejected.remove(rejected.first())
        fun decrement(map: MutableMap<String, Int>, key: String) {
            val count = map[key] ?: return
            if (count <= 1) map.remove(key) else map[key] = count - 1
        }
        val word = normalize(committed, turkish)
        decrement(learned, learnedKey(word, turkish))
        if (previous != null) decrement(pairs, pairKey(normalize(previous, turkish), word, turkish))
    }

    fun endSession() { rejected.clear() }

    private fun rejectionKey(word: String, turkish: Boolean) = (if (turkish) "tr:" else "en:") + word

    private fun frequencyScore(count: Int): Long = (ln(1.0 + count) * 1000).toLong()

    private fun restoreRows(blob: String, target: LinkedHashMap<String, Int>, valid: (String) -> Boolean) {
        // Legacy files are untrusted input too: bound parsing as well as stored entries.
        for (row in blob.take(400_000).splitToSequence('\u0001').take(capacity)) {
            val at = row.lastIndexOf('=')
            if (at <= 0) continue
            val key = row.substring(0, at)
            val count = row.substring(at + 1).toIntOrNull() ?: continue
            if (valid(key) && count > 0) target[key] = count.coerceAtMost(MAX_FREQUENCY)
        }
    }

    private fun encode(source: Map<String, Int>): String = source.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .joinToString("\u0001") { "${it.key}=${it.value}" }

    private fun increment(target: LinkedHashMap<String, Int>, key: String) {
        target[key] = ((target[key] ?: 0) + 1).coerceAtMost(MAX_FREQUENCY)
        while (target.size > capacity) target.remove(target.keys.first())
    }

    private inline fun forEachWord(turkish: Boolean, block: (String, Int) -> Unit) {
        for ((word, frequency) in base) block(word, frequency + learnedCount(word, turkish) * 8)
        for (word in learnedWords(turkish)) if (word !in base) block(word, 10 + learnedCount(word, turkish) * 8)
    }

    /** Only keeps the requested winners, not a sorted copy of the whole dictionary. */
    private fun best(limit: Int, produce: ((Candidate) -> Unit) -> Unit): List<String> {
        val bounded = limit.coerceAtMost(100)
        val heap = PriorityQueue(bounded, ranked.reversed())
        produce { candidate ->
            if (heap.size < bounded) heap.add(candidate)
            else if (ranked.compare(candidate, heap.peek()) < 0) {
                heap.poll()
                heap.add(candidate)
            }
        }
        return heap.sortedWith(ranked).map { it.word }
    }

    private fun subsequence(needle: String, haystack: String): Boolean {
        var index = 0
        for (char in haystack) if (index < needle.length && needle[index] == char) index++
        return index == needle.length
    }

    private fun distance(a: String, b: String, cap: Int): Int {
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        var older = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            var minimum = i
            for (j in 1..b.length) {
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1,
                    previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1])
                    current[j] = minOf(current[j], older[j - 2] + 1)
                minimum = minOf(minimum, current[j])
            }
            if (minimum > cap) return cap + 1
            val swap = older; older = previous; previous = current; current = swap
        }
        return previous[b.length]
    }

    private fun context(previous: String?, turkish: Boolean): Map<String, Int> {
        if (previous == null || previous.length > 38) return emptyMap()
        val prefix = normalize(previous, turkish) + '\u0002'
        return combinedPairs(turkish).entries.asSequence().filter { it.key.startsWith(prefix) }
            .associate { it.key.substring(prefix.length) to it.value }
    }

    // Personal observations add to seed priors; learning cannot reduce evidence.
    private fun combinedPairs(turkish: Boolean): Map<String, Int> {
        val language = if (turkish) seedTr else seedEn
        val result = LinkedHashMap<String, Int>()
        // Untagged shipped priors are accepted only if both words belong to the language.
        for ((key, count) in seedPairs) {
            if (key.split('\u0002').all { it in language }) result[key] = count
        }
        val tag = if (turkish) "tr:" else "en:"
        for ((stored, count) in pairs) {
            val tagged = stored.startsWith("tr:") || stored.startsWith("en:")
            if (tagged && !stored.startsWith(tag)) continue
            val key = if (tagged) stored.substring(3) else stored
            // Legacy untagged data is retained; ambiguous language is not guessed.
            if (!tagged && !key.split('\u0002').all { it in language && it !in (if (turkish) seedEn else seedTr) }) continue
            result[key] = (result[key] ?: 0) + count
        }
        return result
    }

    private fun pairKey(previous: String, word: String, turkish: Boolean) =
        (if (turkish) "tr:" else "en:") + previous + '\u0002' + word

    private companion object {
        const val MAX_FREQUENCY = 1_000_000
        val TR = Locale("tr", "TR")
        fun normalize(word: String, turkish: Boolean) = java.text.Normalizer.normalize(
            word.lowercase(if (turkish) TR else Locale.ROOT), java.text.Normalizer.Form.NFC)
        fun validPrefix(word: String) = word.length in 1..38 && word.first().isLetter() &&
            word.all { it.isLetter() || it == '\'' } && "''" !in word
        fun fold(word: String): String = buildString(word.length) {
            for (c in word) append(when (c) {
                'ç' -> 'c'; 'ğ' -> 'g'; 'ı' -> 'i'; 'ö' -> 'o'; 'ş' -> 's'; 'ü' -> 'u'; else -> c
            })
        }
        fun validWord(word: String) = (word.length in 2..38 || word in setOf("a", "i", "o")) &&
            validPrefix(word) && word.last().isLetter()
    }
}
