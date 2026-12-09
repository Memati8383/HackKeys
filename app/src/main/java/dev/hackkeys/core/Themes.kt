package dev.hackkeys.core

import android.graphics.Color

/**
 * HackKeys v5 design tokens.
 *
 * The default identity is "graphite": a calm, low-chroma developer surface with a
 * single acid-lime signal colour. Every palette is deliberately low-noise so the
 * keyboard never fights the terminal behind it.
 */
data class Palette(
    val id: String,
    val name: String,
    val bg: Int,
    val surface: Int,
    val raised: Int,
    val line: Int,
    val text: Int,
    val muted: Int,
    val accent: Int,
    val onAccent: Int,
    val key: Int,
    val keyPressed: Int,
    val keyFn: Int,
    val light: Boolean = false,
)

object Themes {

    val all: List<Palette> = listOf(
        Palette(
            "graphite", "Graphite",
            bg = 0xFF0B0D10.toInt(), surface = 0xFF111419.toInt(), raised = 0xFF171B21.toInt(),
            line = 0xFF242A33.toInt(), text = 0xFFE8EDF5.toInt(), muted = 0xFF8B95A7.toInt(),
            accent = 0xFFC8FF5E.toInt(), onAccent = 0xFF0B0D10.toInt(),
            key = 0xFF151A20.toInt(), keyPressed = 0xFF232B35.toInt(), keyFn = 0xFF101419.toInt(),
        ),
        Palette(
            "paper", "Paper",
            bg = 0xFFF6F7F4.toInt(), surface = 0xFFFFFFFF.toInt(), raised = 0xFFEEF0EA.toInt(),
            line = 0xFFCDD3C6.toInt(), text = 0xFF12160F.toInt(), muted = 0xFF5E6659.toInt(),
            accent = 0xFF4E7A2A.toInt(), onAccent = 0xFFFFFFFF.toInt(),
            key = 0xFFFBFBF8.toInt(), keyPressed = 0xFFE6E9E0.toInt(), keyFn = 0xFFF0F2EC.toInt(),
            light = true,
        ),
        Palette(
            "midnight", "Midnight",
            bg = 0xFF0A1020.toInt(), surface = 0xFF111A2E.toInt(), raised = 0xFF17233C.toInt(),
            line = 0xFF24344F.toInt(), text = 0xFFE6EEFF.toInt(), muted = 0xFF8FA1BF.toInt(),
            accent = 0xFF6EE7F9.toInt(), onAccent = 0xFF05141A.toInt(),
            key = 0xFF142038.toInt(), keyPressed = 0xFF1E3052.toInt(), keyFn = 0xFF0F1A2E.toInt(),
        ),
        Palette(
            "nord", "Nord",
            bg = 0xFF242933.toInt(), surface = 0xFF2E3440.toInt(), raised = 0xFF3B4252.toInt(),
            line = 0xFF434C5E.toInt(), text = 0xFFECEFF4.toInt(), muted = 0xFFA3AEC2.toInt(),
            accent = 0xFF88C0D0.toInt(), onAccent = 0xFF16202B.toInt(),
            key = 0xFF3B4252.toInt(), keyPressed = 0xFF4C566A.toInt(), keyFn = 0xFF2B313B.toInt(),
        ),
        Palette(
            "solar", "Solar",
            bg = 0xFFFDF6E3.toInt(), surface = 0xFFFFFBF0.toInt(), raised = 0xFFEEE8D5.toInt(),
            line = 0xFFCCC2A4.toInt(), text = 0xFF3B3A32.toInt(), muted = 0xFF7A7660.toInt(),
            accent = 0xFF9A7300.toInt(), onAccent = 0xFFFFFFFF.toInt(),
            key = 0xFFFBF5E4.toInt(), keyPressed = 0xFFE8E0C8.toInt(), keyFn = 0xFFF5EFDC.toInt(),
            light = true,
        ),
        Palette(
            "amber", "Amber CRT",
            bg = 0xFF0C0905.toInt(), surface = 0xFF151009.toInt(), raised = 0xFF1F1810.toInt(),
            line = 0xFF322616.toInt(), text = 0xFFFFE7B8.toInt(), muted = 0xFFB99E6E.toInt(),
            accent = 0xFFFFB000.toInt(), onAccent = 0xFF180F00.toInt(),
            key = 0xFF1D160D.toInt(), keyPressed = 0xFF332714.toInt(), keyFn = 0xFF120D07.toInt(),
        ),
        Palette(
            "matrix", "Matrix",
            bg = 0xFF000000.toInt(), surface = 0xFF071008.toInt(), raised = 0xFF0C1A0F.toInt(),
            line = 0xFF16301D.toInt(), text = 0xFFC9FFD6.toInt(), muted = 0xFF6F9B78.toInt(),
            accent = 0xFF00FF66.toInt(), onAccent = 0xFF001A08.toInt(),
            key = 0xFF0A140C.toInt(), keyPressed = 0xFF12301A.toInt(), keyFn = 0xFF050B06.toInt(),
        ),
        Palette(
            "rose", "Rosé",
            bg = 0xFF191724.toInt(), surface = 0xFF1F1D2E.toInt(), raised = 0xFF26233A.toInt(),
            line = 0xFF403D52.toInt(), text = 0xFFE0DEF4.toInt(), muted = 0xFF908CAA.toInt(),
            accent = 0xFFEBBCBA.toInt(), onAccent = 0xFF241416.toInt(),
            key = 0xFF26233A.toInt(), keyPressed = 0xFF403D52.toInt(), keyFn = 0xFF1B1928.toInt(),
        ),
    )

    /**
     * Setup-app skins. These are intentionally separate from [all]: the keyboard
     * keeps its own themes, while the companion app has one editorial identity
     * that works in paper (light) and ink (dark).
     */
    val appPaper = Palette(
        "app_paper", "Paper",
        bg = 0xFFF2F0E9.toInt(), surface = 0xFFFBF9F3.toInt(), raised = 0xFFEAE7DC.toInt(),
        line = 0xFFD9D4C6.toInt(), text = 0xFF13151A.toInt(), muted = 0xFF6B6E67.toInt(),
        accent = 0xFF2547F0.toInt(), onAccent = 0xFFFFFFFF.toInt(),
        key = 0xFFFBF9F3.toInt(), keyPressed = 0xFFEAE7DC.toInt(), keyFn = 0xFFF2F0E9.toInt(),
        light = true,
    )

    val appInk = Palette(
        "app_ink", "Ink",
        bg = 0xFF090A0C.toInt(), surface = 0xFF111318.toInt(), raised = 0xFF191C22.toInt(),
        line = 0xFF2A2E37.toInt(), text = 0xFFF2EFE7.toInt(), muted = 0xFF8D929C.toInt(),
        accent = 0xFF7D96FF.toInt(), onAccent = 0xFF07102E.toInt(),
        key = 0xFF111318.toInt(), keyPressed = 0xFF191C22.toInt(), keyFn = 0xFF0C0E12.toInt(),
    )

    fun byId(id: String?): Palette = all.firstOrNull { it.id == id } ?: all[0]

    fun withAccent(base: Palette, hex: String?): Palette {
        if (hex.isNullOrBlank()) return base
        val c = runCatching { Color.parseColor(hex) }.getOrNull() ?: return base
        return base.copy(
            accent = c,
            onAccent = if (luminance(c) > 0.55f) 0xFF0B0D10.toInt() else 0xFFFFFFFF.toInt(),
        )
    }

    fun blend(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) * (1f - t) + Color.red(b) * t).toInt(),
        (Color.green(a) * (1f - t) + Color.green(b) * t).toInt(),
        (Color.blue(a) * (1f - t) + Color.blue(b) * t).toInt(),
    )

    fun alpha(c: Int, a: Int): Int = Color.argb(a.coerceIn(0, 255), Color.red(c), Color.green(c), Color.blue(c))

    fun luminance(c: Int): Float {
        fun ch(v: Int): Float {
            val s = v / 255f
            return if (s <= 0.03928f) s / 12.92f else Math.pow(((s + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
        }
        return 0.2126f * ch(Color.red(c)) + 0.7152f * ch(Color.green(c)) + 0.0722f * ch(Color.blue(c))
    }
}
