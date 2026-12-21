package dev.hackkeys.core

/** Validates untrusted backup data before it reaches typed preference getters. */
object PreferenceRules {
    private val ranges = mapOf(
        "key_height" to 38..76, "key_gap" to 1..10, "radius" to 0..24,
        "font_scale" to 80..140, "vibrate_ms" to 4..40, "clip_ttl" to 0..10080,
        "clip_cap" to 10..100, "macro_delay" to 0..500,
    )
    private val choices = mapOf(
        "theme" to setOf("graphite", "paper", "midnight", "nord", "solar", "amber", "matrix", "rose"),
        "layout" to setOf("trq", "qwerty", "dvorak", "workman"),
        "ui_lang" to setOf("tr", "en"),
        "top_mode" to setOf("on", "auto", "off"),
        "cursor_row" to setOf("on", "auto", "off"),
        "full_layout" to setOf("on", "auto", "off"),
        "terminal_mode" to setOf("on", "auto", "off"),
        "onehand" to setOf("off", "left", "right"),
        "app_mode" to setOf("auto", "light", "dark"),
        "voice_lang" to setOf("tr-TR", "en-US", "en-GB"),
    )
    private val booleans = setOf(
        "crisp", "sound", "vibrate", "compact", "number_row", "raw_terminal",
        "auto_pair", "smart_indent", "incognito", "hw_mods", "suggest", "autocorrect",
        "dblspace", "glide", "trail", "preview", "learn", "floating", "toolbar",
        "setup_done", "clip_history", "hold_repeat", "alt_escape", "clip_persist",
        "secure_screen",
    )

    /** Unknown keys are ignored for forward compatibility; known malformed values fail closed. */
    fun validate(values: Map<String, Any>): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        for ((key, value) in values) {
            when {
                key in ranges -> {
                    require(value is Int) { "Invalid preference type: $key" }
                    out[key] = value.coerceIn(ranges.getValue(key))
                }
                key in choices -> {
                    require(value is String && value in choices.getValue(key)) { "Invalid preference: $key" }
                    out[key] = value
                }
                key in booleans -> {
                    require(value is Boolean) { "Invalid preference type: $key" }
                    out[key] = value
                }
                key == "accent" -> {
                    require(value is String && (value.isEmpty() || value.matches(Regex("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")))) {
                        "Invalid accent"
                    }
                    out[key] = value
                }
                key == "cmd_recents" || key == "cmd_custom" || key == "cmd_favorites" -> {
                    val capacity = when (key) {
                        "cmd_recents" -> 12
                        "cmd_favorites" -> 100
                        else -> 500
                    }
                    require(value is String && value.length <= capacity * (CommandList.MAX_LENGTH + 1)) {
                        "Invalid command list"
                    }
                    val rows = if (value.isEmpty()) emptyList() else value.split('\u0001')
                    require(rows.size <= capacity && rows.all { CommandList.valid(it) }) { "Invalid command records" }
                    out[key] = value
                }
                key == "pinned_macros" -> {
                    require(value is String) { "Invalid preference type: $key" }
                    val rows = if (value.isEmpty()) emptyList() else value.split('\u0001')
                    require(rows.size <= PinnedKeys.MAX && rows.all { PinnedKeys.validName(it) }) {
                        "Invalid pinned macros"
                    }
                    out[key] = value
                }
                key == "terminal_packages" -> {
                    require(value is String && value.length <= TerminalPackages.MAX_BLOB) {
                        "Invalid terminal package list"
                    }
                    val rows = if (value.isEmpty()) emptyList() else value.split(',')
                    require(rows.size <= TerminalPackages.MAX && rows.all { TerminalPackages.valid(it.trim()) }) {
                        "Invalid terminal packages"
                    }
                    out[key] = value
                }
                key == "key_overrides" -> {
                    require(value is String && KeyOverrides.validBlob(value)) { "Invalid key overrides" }
                    out[key] = value
                }
            }
        }
        return out
    }
}
