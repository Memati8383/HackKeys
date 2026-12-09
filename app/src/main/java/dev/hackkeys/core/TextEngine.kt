package dev.hackkeys.core

import android.content.Context

/**
 * Local language engine: dictionary + bigram learning + autocorrect + glide decoding.
 * Everything runs on the input thread, on-device, with no network calls.
 */
class TextEngine(ctx: Context, private val prefs: Prefs) {

    companion object {
        private var shared: TextEngine? = null

        /** One engine per process: the IME and the setup app share learned words. */
        @Synchronized
        fun get(ctx: Context, prefs: Prefs): TextEngine =
            shared ?: TextEngine(ctx.applicationContext, prefs).also { shared = it }
    }

    private val words = HashMap<String, Int>(4096)
    private val bigrams = HashMap<String, Int>(2048)
    private val userWords = HashMap<String, Int>()
    private val userBigrams = HashMap<String, Int>()
    private val sp = ctx.applicationContext.getSharedPreferences("hackkeys_words", Context.MODE_PRIVATE)
    private var dirty = false

    private val trWords = HashSet<String>(2048)
    private val enWords = HashSet<String>(2048)

    init {
        seed(Data.trWords, 10, true)
        seed(Data.enWords, 10, false)
        loadUser()
    }

    private fun seed(blob: String, base: Int, turkish: Boolean) {
        for (w in blob.split(Regex("\\s+"))) {
            val k = w.trim().lowercase()
            if (k.length < 2) continue
            words[k] = (words[k] ?: base) + 1
            if (turkish) trWords.add(k) else enWords.add(k)
        }
    }

    private fun loadUser() {
        for (row in (sp.getString("user_words", "") ?: "").split('\u0001')) {
            if (row.isEmpty()) continue
            val parts = row.split('=')
            if (parts.size == 2) {
                parts[1].toIntOrNull()?.let { f ->
                    userWords[parts[0]] = f
                    words[parts[0]] = (words[parts[0]] ?: 10) + f * 8
                }
            }
        }
        for (row in (sp.getString("bigrams", "") ?: "").split('\u0001')) {
            if (row.isEmpty()) continue
            val parts = row.split('=')
            if (parts.size == 2) {
                parts[1].toIntOrNull()?.let { f ->
                    userBigrams[parts[0]] = f
                    bigrams[parts[0]] = (bigrams[parts[0]] ?: 0) + f
                }
            }
        }
    }

    fun isKnown(word: String): Boolean = words.containsKey(word.lowercase())

    /** Prefix suggestions, best first. Empty prefix returns next-word predictions. */
    fun suggestions(prefix: String, previous: String?, limit: Int = 3): List<String> {
        val p = prefix.lowercase()
        if (p.isBlank()) return nextWords(previous, limit)
        val turkish = prefs.isTurkishLayout()
        val out = ArrayList<Pair<String, Long>>(16)
        for ((w, f) in words) {
            if (w.length <= p.length) continue
            if (!w.startsWith(p)) continue
            val languageBonus = if (turkish == trWords.contains(w)) 200L else 0L
            val score = f.toLong() * 100 - (w.length - p.length) * 3 + languageBonus
            out.add(w to score)
        }
        out.sortByDescending { it.second }
        return out.take(limit).map { it.first }
    }

    fun nextWords(previous: String?, limit: Int = 3): List<String> {
        val prev = previous?.lowercase() ?: return emptyList()
        val scored = ArrayList<Pair<String, Int>>()
        for ((k, f) in bigrams) {
            val ix = k.indexOf('\u0002')
            if (ix <= 0) continue
            if (k.substring(0, ix) == prev) scored.add(k.substring(ix + 1) to f)
        }
        scored.sortByDescending { it.second }
        return scored.take(limit).map { it.first }
    }

    /**
     * Conservative autocorrect: same initial, edit distance 1 (or 2 for long words),
     * never for code-ish tokens. Returns null when the word should stay as typed.
     */
    fun autocorrect(raw: String): String? {
        if (!prefs.autocorrect) return null
        val w = raw.lowercase()
        if (w.length < 3 || w.any { !it.isLetter() }) return null
        if (words.containsKey(w)) return null
        val turkish = prefs.isTurkishLayout()
        val pool = if (turkish) trWords else enWords
        // Never rewrite a word the user is still typing: if it is a prefix of a
        // longer known word, space should commit the typed letters untouched.
        for (cand in pool) {
            if (cand.length > w.length && cand.startsWith(w)) return null
        }
        val max = if (w.length >= 6) 2 else 1
        var best: String? = null
        var bestScore = Long.MIN_VALUE
        for ((cand, f) in words) {
            if (cand.isEmpty() || cand[0] != w[0]) continue
            if (!pool.contains(cand) && !userWords.containsKey(cand)) continue
            if (Math.abs(cand.length - w.length) > max) continue
            val d = distance(w, cand, max)
            if (d > max) continue
            val score = f.toLong() * 100 - d * 120L - Math.abs(cand.length - w.length) * 4L
            if (score > bestScore) {
                bestScore = score
                best = cand
            }
        }
        return best
    }

    private fun distance(a: String, b: String, cap: Int): Int {
        if (Math.abs(a.length - b.length) > cap) return cap + 1
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            var rowMin = cur[0]
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
                if (cur[j] < rowMin) rowMin = cur[j]
            }
            if (rowMin > cap) return cap + 1
            val t = prev; prev = cur; cur = t
        }
        return prev[b.length]
    }

    /** A forgiving glide decoder: path letters must be an in-order subsequence of a word. */
    fun glide(path: String, limit: Int = 3): List<String> {
        val p = path.lowercase().filter { it.isLetter() }
        if (p.length < 2) return emptyList()
        val first = p.first()
        val last = p.last()
        val scored = ArrayList<Pair<String, Int>>()
        for ((w, f) in words) {
            if (w.length < 2 || w.length > p.length + 5) continue
            if (w.first() != first) continue
            if (w.last() != last && p.length > 3) continue
            if (!subsequence(p, w)) continue
            val score = f * 10 - Math.abs(w.length - p.length) * 6
            scored.add(w to score)
        }
        scored.sortByDescending { it.second }
        return scored.take(limit).map { it.first }
    }

    private fun subsequence(needle: String, hay: String): Boolean {
        var i = 0
        for (c in hay) if (i < needle.length && needle[i] == c) i++
        return i == needle.length
    }

    fun learn(word: String, previous: String?) {
        if (!prefs.learn) return
        val w = word.trim().lowercase()
        if (w.length < 2 || w.length > 38) return
        if (w.any { !it.isLetter() }) return
        userWords[w] = (userWords[w] ?: 0) + 1
        words[w] = (words[w] ?: 10) + 8
        if (previous != null) {
            val prev = previous.lowercase()
            if (prev.length >= 2 && prev.all { it.isLetter() }) {
                val k = "$prev\u0002$w"
                userBigrams[k] = (userBigrams[k] ?: 0) + 1
                bigrams[k] = (bigrams[k] ?: 0) + 1
            }
        }
        dirty = true
    }

    fun save() {
        if (!dirty) return
        dirty = false
        val uw = userWords.entries.sortedByDescending { it.value }.take(2500)
            .joinToString("\u0001") { "${it.key}=${it.value}" }
        val bg = userBigrams.entries.sortedByDescending { it.value }.take(2500)
            .joinToString("\u0001") { "${it.key}=${it.value}" }
        sp.edit().putString("user_words", uw).putString("bigrams", bg).apply()
    }

    fun clearLearned() {
        userWords.clear()
        userBigrams.clear()
        words.clear()
        bigrams.clear()
        trWords.clear()
        enWords.clear()
        seed(Data.trWords, 10, true)
        seed(Data.enWords, 10, false)
        dirty = false
        sp.edit().clear().apply()
    }
}
