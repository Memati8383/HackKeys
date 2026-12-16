package dev.hackkeys.core

/** Pure clipboard state with an injected clock. Keeps legacy storage compatibility. */
class ClipboardHistory(private val clock: () -> Long = System::currentTimeMillis) {
    data class Snapshot(val items: String, val pins: String)
    private data class Entry(val timestamp: Long, val text: String)
    private val history = ArrayList<Entry>()
    private val pinned = ArrayList<String>()

    fun pins(): List<String> = pinned.toList()
    fun items(): List<String> = history.map { it.text }
    fun all(): List<String> = pinned + items()
    fun isPinned(text: String): Boolean = text in pinned

    fun add(text: String, capacity: Int): Boolean {
        if (!valid(text)) return false
        history.removeAll { it.text == text }
        if (text !in pinned) history.add(0, Entry(clock(), text))
        trim(capacity)
        return true
    }

    fun togglePin(text: String, capacity: Int): Boolean {
        if (!valid(text)) return false
        if (text !in pinned && pinned.size >= capacity.coerceIn(1, 100)) return false
        if (pinned.remove(text)) {
            history.removeAll { it.text == text }
            history.add(0, Entry(clock(), text))
        } else {
            history.removeAll { it.text == text }
            pinned.add(0, text)
        }
        trim(capacity)
        return true
    }

    fun remove(text: String) { history.removeAll { it.text == text }; pinned.remove(text) }
    fun clear(keepPins: Boolean) { history.clear(); if (!keepPins) pinned.clear() }

    fun prune(ttlMinutes: Int): Boolean {
        if (ttlMinutes <= 0) return false
        val cutoff = clock() - ttlMinutes.toLong() * 60_000L
        return history.removeAll { it.timestamp <= cutoff }
    }

    /** Strict import check; legacy in-memory restore remains forgiving. */
    fun validateRestore(items: List<String>, pins: List<String>, capacity: Int) {
        val cap = capacity.coerceIn(1, 100)
        require(items.all { valid(it) } && pins.all { valid(it) }) { "Invalid clipboard entry" }
        val newPins = pins.distinct()
        val newItems = items.distinct().filter { it !in newPins }
        require(newPins.size <= cap && newItems.size <= cap) { "Clipboard exceeds capacity" }
    }

    fun restore(items: List<String>, pins: List<String>, capacity: Int) {
        val cap = capacity.coerceIn(1, 100)
        clear(false)
        pinned.addAll(pins.asSequence().filter { valid(it) }.distinct().take(cap))
        val now = clock()
        history.addAll(items.asSequence().filter { valid(it) && it !in pinned }.distinct()
            .take(cap).map { Entry(now, it) })
    }

    fun decode(snapshot: Snapshot, capacity: Int) {
        clear(false)
        val cap = capacity.coerceIn(1, 100)
        pinned.addAll(snapshot.pins.take(MAX_BLOB).splitToSequence('\u0001')
            .filter { valid(it) }.distinct().take(cap))
        val seen = HashSet<String>()
        for (row in snapshot.items.take(MAX_BLOB).splitToSequence('\u0001')) {
            if (history.size >= cap) break
            val separator = row.indexOf('\u0002')
            val timestamp = if (separator > 0) row.substring(0, separator).toLongOrNull() else null
            // A delimiter in plain legacy text is not necessarily a timestamp.
            val text = if (timestamp != null) row.substring(separator + 1) else row
            if (valid(text) && text !in pinned && seen.add(text)) {
                history.add(Entry(timestamp?.coerceAtLeast(0L) ?: 0L, text))
            }
        }
    }

    fun snapshot(): Snapshot = Snapshot(
        history.joinToString("\u0001") { "${it.timestamp}\u0002${it.text}" },
        pinned.joinToString("\u0001"),
    )

    private fun trim(capacity: Int) {
        val cap = capacity.coerceIn(1, 100)
        while (history.size > cap) history.removeAt(history.lastIndex)
    }

    private companion object {
        const val MAX_BLOB = 1_000_000
        fun valid(text: String) = text.isNotBlank() && text.length <= 8000 && '\u0001' !in text
    }
}
