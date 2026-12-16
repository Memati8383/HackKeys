package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

/**
 * Monochrome emoji affordance. Emoji glyphs fall back to the colour emoji font on
 * many devices, which breaks the flat identity, so the face is drawn by hand.
 */
class EmojiFaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var palette: Palette = Themes.byId("graphite")
        set(v) { field = v; invalidate() }

    var active: Boolean = false
        set(v) { field = v; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val mouth = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = Math.min(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val r = size * 0.36f
        paint.color = if (active) palette.accent else palette.muted
        paint.strokeWidth = size * 0.075f
        canvas.drawCircle(cx, cy, r, paint)

        paint.style = Paint.Style.FILL
        val eye = size * 0.055f
        canvas.drawCircle(cx - r * 0.36f, cy - r * 0.18f, eye, paint)
        canvas.drawCircle(cx + r * 0.36f, cy - r * 0.18f, eye, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = size * 0.065f
        mouth.set(cx - r * 0.5f, cy - r * 0.1f, cx + r * 0.5f, cy + r * 0.62f)
        canvas.drawArc(
            mouth,
            18f, 144f, false, paint,
        )
    }
}
