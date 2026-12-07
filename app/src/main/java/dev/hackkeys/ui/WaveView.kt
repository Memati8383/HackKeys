package dev.hackkeys.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes
import kotlin.math.abs
import kotlin.math.sin

/** Lightweight dictation waveform, drawn without bitmaps or allocations per frame. */
class WaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var palette: Palette = Themes.byId("graphite")
        set(v) { field = v; invalidate() }

    var active: Boolean = false
        set(v) {
            field = v
            if (v) start() else stop()
            invalidate()
        }

    private var phase = 0f
    private var animator: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun start() {
        if (animator?.isRunning == true) return
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                phase += 0.16f
                invalidate()
            }
            start()
        }
    }

    private fun stop() {
        animator?.cancel()
        animator = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bars = 25
        val gap = width / (bars + 1f)
        val mid = height / 2f
        val color = if (active) palette.accent else Themes.alpha(palette.muted, 110)
        paint.color = color
        for (i in 0 until bars) {
            val wave = if (active) {
                abs(sin(phase + i * 0.55f)) * 0.7f + abs(sin(phase * 0.6f + i * 0.23f)) * 0.3f
            } else {
                0.10f + abs(sin(i * 0.8f)) * 0.08f
            }
            val bh = Math.max(dp(2f), height * wave * 0.82f)
            val x = gap * (i + 1)
            canvas.drawRoundRect(
                x - dp(1.6f), mid - bh / 2f, x + dp(1.6f), mid + bh / 2f,
                dp(2f), dp(2f), paint,
            )
        }
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}
