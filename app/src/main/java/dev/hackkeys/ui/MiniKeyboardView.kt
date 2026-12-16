package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

/** Tiny keyboard illustration used in theme pickers and the setup screen. */
class MiniKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var palette: Palette = Themes.byId("graphite")
        set(v) { field = v; invalidate() }

    /** Draws QWERTY letters on the keys; used by the large preview only. */
    var labels: Boolean = false
        set(v) { field = v; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.9f * resources.displayMetrics.density
    }
    private val glyph = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pad = dp(4f)
        val w = width.toFloat()
        val h = height.toFloat()
        paint.color = palette.bg
        bounds.set(0f, 0f, w, h)
        canvas.drawRoundRect(bounds, dp(6f), dp(6f), paint)

        val rows = 3
        val gap = dp(2.5f)
        val rowH = (h - pad * 2 - gap * (rows - 1)) / rows
        stroke.color = palette.line
        glyph.textSize = rowH * 0.42f
        for (r in 0 until rows) {
            val top = pad + r * (rowH + gap)
            val cols = if (r == 1) 7 else 8
            val inset = if (r == 1) dp(5f) else 0f
            val usable = w - pad * 2 - inset * 2 - gap * (cols - 1)
            val kw = usable / cols
            for (c in 0 until cols) {
                val left = pad + inset + c * (kw + gap)
                paint.color = when {
                    r == 2 && c == cols - 1 -> palette.accent
                    r == 2 && c == 0 -> palette.keyFn
                    else -> palette.key
                }
                bounds.set(left, top, left + kw, top + rowH)
                canvas.drawRoundRect(bounds, dp(2.2f), dp(2.2f), paint)
                canvas.drawRoundRect(bounds, dp(2.2f), dp(2.2f), stroke)
                if (labels) {
                    val letter = when (r) {
                        0 -> LETTERS_TOP.getOrNull(c)
                        1 -> LETTERS_MID.getOrNull(c)
                        else -> if (c in 1..6) LETTERS_BOTTOM[c - 1] else null
                    }
                    if (letter != null) {
                        glyph.color = when {
                            r == 2 && c == cols - 1 -> palette.onAccent
                            else -> palette.text
                        }
                        val baseline = top + rowH / 2f - (glyph.ascent() + glyph.descent()) / 2f
                        canvas.drawText(letter, left + kw / 2f, baseline, glyph)
                    }
                }
            }
        }
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    private companion object {
        val LETTERS_TOP = listOf("q", "w", "e", "r", "t", "y", "u", "i")
        val LETTERS_MID = listOf("a", "s", "d", "f", "g", "h", "j")
        val LETTERS_BOTTOM = listOf("z", "x", "c", "v", "b", "n")
    }
}
