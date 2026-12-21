package dev.hackkeys.core

import android.content.Context
import android.content.res.Configuration

/**
 * Single source of truth for every persisted setting. The keyboard service and the
 * setup activity share the same preference file, so changes apply without a restart.
 */
class Prefs(ctx: Context) {

    private val appContext = ctx.applicationContext
    private val p = appContext.getSharedPreferences("hackkeys_v5", Context.MODE_PRIVATE)

    var theme: String
        get() = p.getString("theme", "graphite") ?: "graphite"
        set(v) = edit { putString("theme", v) }

    var accent: String
        get() = p.getString("accent", "") ?: ""
        set(v) = edit { putString("accent", v) }

    var layout: String
        get() = p.getString("layout", "trq") ?: "trq"
        set(v) = edit { putString("layout", v) }

    var uiLang: String
        get() = p.getString("ui_lang", "tr") ?: "tr"
        set(v) = edit { putString("ui_lang", v) }

    var keyHeight: Int
        get() = p.getInt("key_height", 50)
        set(v) = edit { putInt("key_height", v.coerceIn(38, 76)) }

    var keyGap: Int
        get() = p.getInt("key_gap", 3)
        set(v) = edit { putInt("key_gap", v.coerceIn(1, 10)) }

    var radius: Int
        get() = p.getInt("radius", 7)
        set(v) = edit { putInt("radius", v.coerceIn(0, 24)) }

    var fontScale: Int
        get() = p.getInt("font_scale", 100)
        set(v) = edit { putInt("font_scale", v.coerceIn(80, 140)) }

    var crisp: Boolean
        get() = p.getBoolean("crisp", true)
        set(v) = edit { putBoolean("crisp", v) }

    var sound: Boolean
        get() = p.getBoolean("sound", true)
        set(v) = edit { putBoolean("sound", v) }

    var vibrate: Boolean
        get() = p.getBoolean("vibrate", true)
        set(v) = edit { putBoolean("vibrate", v) }

    var vibrateMs: Int
        get() = p.getInt("vibrate_ms", 12)
        set(v) = edit { putInt("vibrate_ms", v.coerceIn(4, 40)) }

    var compact: Boolean
        get() = p.getBoolean("compact", true)
        set(v) = edit { putBoolean("compact", v) }

    var numberRow: Boolean
        get() = p.getBoolean("number_row", false)
        set(v) = edit { putBoolean("number_row", v) }

    /** Tool row visibility: "on" always, "auto" in terminals, "off" never. */
    var topMode: String
        get() = p.getString("top_mode", "on") ?: "on"
        set(v) = edit { putString("top_mode", v) }

    /** Send printable characters as raw key events in terminals (no composition). */
    var rawTerminal: Boolean
        get() = p.getBoolean("raw_terminal", true)
        set(v) = edit { putBoolean("raw_terminal", v) }

    /** Close brackets and quotes automatically, skip over the closing character. */
    var autoPair: Boolean
        get() = p.getBoolean("auto_pair", true)
        set(v) = edit { putBoolean("auto_pair", v) }

    /** Keep the current indentation after a newline and support indent / dedent keys. */
    var smartIndent: Boolean
        get() = p.getBoolean("smart_indent", true)
        set(v) = edit { putBoolean("smart_indent", v) }

    /** Private mode: no learning, no clipboard capture, no suggestions. */
    var incognito: Boolean
        get() = p.getBoolean("incognito", false)
        set(v) = edit { putBoolean("incognito", v) }

    /** Clipboard history lifetime in minutes. 0 keeps entries until cleared. */
    var clipTtl: Int
        get() = p.getInt("clip_ttl", 0)
        set(v) = edit { putInt("clip_ttl", v.coerceIn(0, 10080)) }

    /** Mirror hardware-keyboard modifier state in the on-screen indicators. */
    var hwMods: Boolean
        get() = p.getBoolean("hw_mods", true)
        set(v) = edit { putBoolean("hw_mods", v) }

    var cursorRow: String
        get() = p.getString("cursor_row", "off") ?: "off"
        set(v) = edit { putString("cursor_row", v) }

    /**
     * Full keyboard: the number row and a dedicated arrow cluster are always on.
     * "auto" enables it in terminals, where both are needed constantly.
     */
    var fullLayout: String
        get() = p.getString("full_layout", "auto") ?: "auto"
        set(v) = edit { putString("full_layout", v) }

    var suggestions: Boolean
        get() = p.getBoolean("suggest", true)
        set(v) = edit { putBoolean("suggest", v) }

    var autocorrect: Boolean
        get() = p.getBoolean("autocorrect", true)
        set(v) = edit { putBoolean("autocorrect", v) }

    var doubleSpace: Boolean
        get() = p.getBoolean("dblspace", true)
        set(v) = edit { putBoolean("dblspace", v) }

    var glide: Boolean
        get() = p.getBoolean("glide", true)
        set(v) = edit { putBoolean("glide", v) }

    var trail: Boolean
        get() = p.getBoolean("trail", true)
        set(v) = edit { putBoolean("trail", v) }

    var preview: Boolean
        get() = p.getBoolean("preview", true)
        set(v) = edit { putBoolean("preview", v) }

    var learn: Boolean
        get() = p.getBoolean("learn", true)
        set(v) = edit { putBoolean("learn", v) }

    var oneHand: String
        get() = p.getString("onehand", "off") ?: "off"
        set(v) = edit { putString("onehand", v) }

    var floating: Boolean
        get() = p.getBoolean("floating", false)
        set(v) = edit { putBoolean("floating", v) }

    var showToolbar: Boolean
        get() = p.getBoolean("toolbar", true)
        set(v) = edit { putBoolean("toolbar", v) }

    var setupDone: Boolean
        get() = p.getBoolean("setup_done", false)
        set(v) = edit { putBoolean("setup_done", v) }

    var clipCap: Int
        get() = p.getInt("clip_cap", 40)
        set(v) = edit { putInt("clip_cap", v.coerceIn(10, 100)) }

    /** Record copied text in the clipboard panel. Password fields are always skipped. */
    var clipHistory: Boolean
        get() = p.getBoolean("clip_history", true)
        set(v) = edit { putBoolean("clip_history", v) }

    var voiceLang: String
        get() = p.getString("voice_lang", "tr-TR") ?: "tr-TR"
        set(v) = edit { putString("voice_lang", v) }

    /** Terminal detection: "auto" (package list + TYPE_NULL), "on" or "off". */
    var terminalMode: String
        get() = p.getString("terminal_mode", "auto") ?: "auto"
        set(v) = edit { putString("terminal_mode", v) }

    fun extraTerminalPackages(): List<String> =
        TerminalPackages.decode(p.getString("terminal_packages", "").orEmpty())

    fun toggleTerminalPackage(pkg: String): Boolean {
        val next = TerminalPackages.toggle(extraTerminalPackages(), pkg)
        edit { putString("terminal_packages", TerminalPackages.encode(next)) }
        return pkg in next
    }

    /** Held character/tab keys repeat instead of opening the accent popup. */
    var holdRepeat: Boolean
        get() = p.getBoolean("hold_repeat", false)
        set(v) = edit { putBoolean("hold_repeat", v) }

    /** Delay between macro steps in milliseconds. */
    var macroDelay: Int
        get() = p.getInt("macro_delay", 16)
        set(v) = edit { putInt("macro_delay", v.coerceIn(0, 500)) }

    /** Send ESC before Alt+key in terminals (classic Meta-as-Escape). */
    var altEscape: Boolean
        get() = p.getBoolean("alt_escape", false)
        set(v) = edit { putBoolean("alt_escape", v) }

    /** Keep clipboard history in memory only; nothing is written to disk. */
    var clipPersist: Boolean
        get() = p.getBoolean("clip_persist", true)
        set(v) = edit { putBoolean("clip_persist", v) }

    /** Block screenshots and the recents thumbnail for the setup app screens. */
    var secureScreen: Boolean
        get() = p.getBoolean("secure_screen", false)
        set(v) = edit { putBoolean("secure_screen", v) }

    fun keyOverrides(): Map<String, String> =
        KeyOverrides.decode(p.getString("key_overrides", "").orEmpty())

    fun setKeyOverrides(rows: Map<String, String>) {
        edit { putString("key_overrides", KeyOverrides.encode(rows)) }
    }

    /**
     * Light/dark mode for the setup app only: "auto" follows the system night
     * mode, "light"/"dark" pin it. The keyboard keeps using [palette].
     */
    var appMode: String
        get() = p.getString("app_mode", "auto") ?: "auto"
        set(v) = edit { putString("app_mode", v) }

    fun palette(): Palette = Themes.withAccent(Themes.byId(theme), accent)

    // ------------------------------------------------------------------ command palette

    /** Most recently inserted commands, newest first. */
    fun recents(): List<String> =
        CommandList.decode(p.getString("cmd_recents", "").orEmpty())

    fun addRecent(cmd: String) {
        if (incognito || !CommandList.valid(cmd)) return
        val list = CommandList.add(recents(), cmd, 12, true)
        edit { putString("cmd_recents", list.joinToString("\u0001")) }
    }

    fun customCommands(): List<String> =
        CommandList.decode(p.getString("cmd_custom", "").orEmpty())

    fun addCustomCommand(cmd: String): Boolean {
        val t = cmd.trim()
        if (!CommandList.valid(t)) return false
        val list = ArrayList(customCommands())
        if (t in list) return true
        if (list.size >= 500) return false
        list.add(t)
        edit { putString("cmd_custom", list.joinToString("\u0001")) }
        return true
    }

    fun removeCustomCommand(cmd: String) {
        val list = ArrayList(customCommands())
        if (list.remove(cmd)) edit { putString("cmd_custom", list.joinToString("\u0001")) }
    }

    fun favoriteCommands(): List<String> = CommandList.decode(p.getString("cmd_favorites", "").orEmpty())

    /** Macros pinned to the keyboard's own tool-row page, in tap order. */
    fun pinnedMacros(): List<String> = PinnedKeys.decode(p.getString("pinned_macros", "").orEmpty())

    fun isPinnedMacro(name: String): Boolean = name in pinnedMacros()

    /** Keeps keyboard pins pointing at the macro after a rename. */
    fun renamePinnedMacro(from: String, to: String) {
        val current = pinnedMacros()
        if (from !in current) return
        val next = PinnedKeys.decode(PinnedKeys.encode(current.map { if (it == from) to else it }))
        edit { putString("pinned_macros", PinnedKeys.encode(next)) }
    }

    /** Adds or removes a pin. Returns false when the list is full or unchanged. */
    fun togglePinnedMacro(name: String): Boolean {
        val current = pinnedMacros()
        val next = PinnedKeys.toggle(current, name)
        if (next == current) return false
        edit { putString("pinned_macros", PinnedKeys.encode(next)) }
        return true
    }

    fun toggleFavorite(cmd: String): Boolean {
        if (!CommandList.valid(cmd)) return false
        val list = favoriteCommands().toMutableList()
        if (!list.remove(cmd)) {
            if (list.size >= 100) return false
            list.add(0, cmd)
        }
        edit { putString("cmd_favorites", list.joinToString("\u0001")) }
        return true
    }

    /** Raw preference map with original types, for the JSON backup. */
    fun snapshot(): Map<String, Any> {
        val out = HashMap<String, Any>()
        for ((k, v) in p.all) if (v != null) out[k] = v
        return out
    }

    /** Replaces every stored preference with [values]; types come from the JSON tags. */
    fun restore(values: Map<String, Any>) {
        val validated = PreferenceRules.validate(values)
        val e = p.edit().clear()
        for ((k, v) in validated) when (v) {
            is Boolean -> e.putBoolean(k, v)
            is Int -> e.putInt(k, v)
            is Long -> e.putLong(k, v)
            is Float -> e.putFloat(k, v)
            is String -> e.putString(k, v)
        }
        e.apply()
    }

    /**
     * Palette for the setup app; never leaks into the keyboard surface.
     *
     * The companion app has its own paper/ink identity, independent of the
     * keyboard theme. "auto" follows the system night mode, which is what people
     * expect from an app-level appearance setting.
     */
    fun appPalette(): Palette {
        val systemDark = (appContext.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = when (appMode) {
            "light" -> false
            "dark" -> true
            else -> systemDark
        }
        return if (dark) Themes.appInk else Themes.appPaper
    }

    fun isTurkishLayout() = layout == "trq"

    /** Factory reset: drops every stored preference (theme, language, toggles…). */
    fun reset() {
        p.edit().clear().apply()
    }

    private fun edit(block: android.content.SharedPreferences.Editor.() -> Unit) {
        p.edit().apply(block).apply()
    }
}
