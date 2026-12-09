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

    var topMode: String
        get() = p.getString("top_mode", "auto") ?: "auto"
        set(v) = edit { putString("top_mode", v) }

    var cursorRow: String
        get() = p.getString("cursor_row", "off") ?: "off"
        set(v) = edit { putString("cursor_row", v) }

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

    /**
     * Light/dark mode for the setup app only: "auto" follows the system night
     * mode, "light"/"dark" pin it. The keyboard keeps using [palette].
     */
    var appMode: String
        get() = p.getString("app_mode", "auto") ?: "auto"
        set(v) = edit { putString("app_mode", v) }

    fun palette(): Palette = Themes.withAccent(Themes.byId(theme), accent)

    /** Raw preference map with original types, for the JSON backup. */
    fun snapshot(): Map<String, Any> {
        val out = HashMap<String, Any>()
        for ((k, v) in p.all) if (v != null) out[k] = v
        return out
    }

    /** Replaces every stored preference with [values]; types come from the JSON tags. */
    fun restore(values: Map<String, Any>) {
        val e = p.edit().clear()
        for ((k, v) in values) when (v) {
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
