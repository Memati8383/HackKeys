package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Sun / moon / auto for the app-only light-dark switch. */
class ModeIconView(
    context: Context,
    private val sun: Boolean,
    private val tint: Int,
    private val auto: Boolean = false,
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outer = Path()
    private val bite = Path()
    private val crescent = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) * 0.26f
        paint.color = tint
        if (auto) {
            // Half-filled ring: "follow the system".
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = r * 0.22f
            canvas.drawCircle(cx, cy, r * 0.95f, paint)
            paint.style = Paint.Style.FILL
            canvas.drawArc(
                cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f,
                -90f, 180f, true, paint,
            )
            return
        }
        if (sun) {
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, r * 0.58f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = r * 0.28f
            paint.strokeCap = Paint.Cap.ROUND
            for (i in 0 until 8) {
                val angle = Math.toRadians(i * 45.0)
                val dx = cos(angle).toFloat()
                val dy = sin(angle).toFloat()
                canvas.drawLine(
                    cx + dx * r * 1.00f, cy + dy * r * 1.00f,
                    cx + dx * r * 1.45f, cy + dy * r * 1.45f,
                    paint,
                )
            }
        } else {
            paint.style = Paint.Style.FILL
            outer.rewind()
            bite.rewind()
            crescent.rewind()
            outer.addCircle(cx, cy, r * 1.05f, Path.Direction.CW)
            bite.addCircle(cx + r * 0.62f, cy - r * 0.42f, r * 0.95f, Path.Direction.CW)
            crescent.op(outer, bite, Path.Op.DIFFERENCE)
            canvas.drawPath(crescent, paint)
        }
    }
}
