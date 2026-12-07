package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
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

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pad = dp(4f)
        val w = width.toFloat()
        val h = height.toFloat()
        paint.color = palette.bg
        canvas.drawRoundRect(RectF(0f, 0f, w, h), dp(6f), dp(6f), paint)

        val rows = 3
        val gap = dp(2.5f)
        val rowH = (h - pad * 2 - gap * (rows - 1)) / rows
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
                canvas.drawRoundRect(
                    RectF(left, top, left + kw, top + rowH),
                    dp(2.2f), dp(2.2f), paint,
                )
            }
        }
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}
