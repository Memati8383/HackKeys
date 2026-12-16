package dev.hackkeys.core

import android.content.Context

/** Android adapter. The language algorithms and legacy codec live in [LanguageModel]. */
class TextEngine(ctx: Context, private val prefs: Prefs) {
    companion object {
        private var shared: TextEngine? = null

        @Synchronized
        fun get(ctx: Context, prefs: Prefs): TextEngine =
            shared ?: TextEngine(ctx.applicationContext, prefs).also { shared = it }
    }

    private val storage = ctx.applicationContext.getSharedPreferences("hackkeys_words", Context.MODE_PRIVATE)
    private val model = LanguageModel(Data.trWords + " " + PredictionLexicon.turkish,
        Data.enWords + " " + PredictionLexicon.english, priors = PredictionLexicon.weights,
        seedPairs = PredictionLexicon.bigrams).apply {
        restore(LanguageModel.Snapshot(storage.getString("user_words", "").orEmpty(),
            storage.getString("bigrams", "").orEmpty()))
    }
    private var dirty = false
    private val saveHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val saveTask = Runnable { save() }

    fun isKnown(word: String): Boolean = model.isKnown(word, prefs.isTurkishLayout())
    fun decide(raw: String, previous: String?, turkish: Boolean): LanguageModel.Decision =
        model.decide(raw, previous, turkish).let { if (prefs.autocorrect) it else it.copy(correction = null) }
    fun suggestions(prefix: String, previous: String?, limit: Int = 3, turkish: Boolean = prefs.isTurkishLayout()): List<String> =
        model.suggestions(prefix, previous, turkish, limit)
    fun nextWords(previous: String?, limit: Int = 3, turkish: Boolean = prefs.isTurkishLayout()): List<String> =
        model.nextWords(previous, turkish, limit)
    fun autocorrect(raw: String, turkish: Boolean = prefs.isTurkishLayout()): String? =
        if (prefs.autocorrect) model.autocorrect(raw, turkish) else null
    fun glide(path: String, limit: Int = 3, turkish: Boolean = prefs.isTurkishLayout()): List<String> =
        model.glide(path, turkish, limit)

    fun learn(word: String, previous: String?, turkish: Boolean = prefs.isTurkishLayout()) {
        if (prefs.learn && !prefs.incognito && model.learn(word, previous, turkish)) {
            dirty = true
            saveHandler.removeCallbacks(saveTask)
            saveHandler.postDelayed(saveTask, 1500L)
        }
    }

    fun rejectCorrection(typed: String, committed: String, previous: String?, turkish: Boolean) {
        model.rejectCorrection(typed, committed, previous, turkish)
        dirty = true
        save()
    }

    fun endSession() = model.endSession()

    fun save() {
        saveHandler.removeCallbacks(saveTask)
        if (!dirty) return
        val snapshot = model.snapshot()
        storage.edit().putString("user_words", snapshot.words).putString("bigrams", snapshot.bigrams).apply()
        dirty = false
    }

    fun clearLearned() {
        saveHandler.removeCallbacks(saveTask)
        model.clear()
        storage.edit().clear().apply()
        dirty = false
    }
}
