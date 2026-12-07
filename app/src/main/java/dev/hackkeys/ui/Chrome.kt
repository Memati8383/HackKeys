package dev.hackkeys.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Hand-drawn TR / UK flags: no emoji font, no assets, same look on every device. */
class FlagView(context: Context, private val country: String) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return
        // Keep a 3:2 flag inside whatever slot the header gives us.
        val fw = minOf(width.toFloat(), height * 1.5f)
        val fh = fw / 1.5f
        val left = (width - fw) / 2f
        val top = (height - fh) / 2f
        val clip = Path().apply {
            addRoundRect(left, top, left + fw, top + fh, fh * 0.2f, fh * 0.2f, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clip)
        canvas.translate(left, top)
        if (country == "tr") drawTr(canvas, fw, fh) else drawUk(canvas, fw, fh)
        canvas.restore()
    }

    private fun drawTr(canvas: Canvas, w: Float, h: Float) {
        paint.style = Paint.Style.FILL
        paint.color = 0xFFE30A17.toInt()
        canvas.drawRect(0f, 0f, w, h, paint)

        paint.color = Color.WHITE
        canvas.drawCircle(w * 0.36f, h / 2f, h * 0.30f, paint)
        paint.color = 0xFFE30A17.toInt()
        canvas.drawCircle(w * 0.43f, h / 2f, h * 0.24f, paint)

        paint.color = Color.WHITE
        val cx = w * 0.58f
        val cy = h / 2f
        val r = h * 0.17f
        val star = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians(-90.0 + i * 36.0)
            val radius = if (i % 2 == 0) r else r * 0.40f
            val x = cx + (radius * cos(angle)).toFloat()
            val y = cy + (radius * sin(angle)).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        canvas.drawPath(star, paint)
    }

    private fun drawUk(canvas: Canvas, w: Float, h: Float) {
        paint.style = Paint.Style.FILL
        paint.color = 0xFF012169.toInt()
        canvas.drawRect(0f, 0f, w, h, paint)

        paint.style = Paint.Style.STROKE
        paint.color = Color.WHITE
        paint.strokeWidth = h * 0.22f
        canvas.drawLine(0f, 0f, w, h, paint)
        canvas.drawLine(w, 0f, 0f, h, paint)
        paint.color = 0xFFC8102E.toInt()
        paint.strokeWidth = h * 0.09f
        canvas.drawLine(0f, 0f, w, h, paint)
        canvas.drawLine(w, 0f, 0f, h, paint)

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRect(w * 0.39f, 0f, w * 0.61f, h, paint)
        canvas.drawRect(0f, h * 0.36f, w, h * 0.64f, paint)
        paint.color = 0xFFC8102E.toInt()
        canvas.drawRect(w * 0.45f, 0f, w * 0.55f, h, paint)
        canvas.drawRect(0f, h * 0.43f, w, h * 0.57f, paint)
    }
}

/** Sun / moon / auto for the app-only light-dark switch. */
class ModeIconView(
    context: Context,
    private val sun: Boolean,
    private val tint: Int,
    private val auto: Boolean = false,
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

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
            val outer = Path().apply { addCircle(cx, cy, r * 1.05f, Path.Direction.CW) }
            val bite = Path().apply {
                addCircle(cx + r * 0.62f, cy - r * 0.42f, r * 0.95f, Path.Direction.CW)
            }
            val crescent = Path().apply { op(outer, bite, Path.Op.DIFFERENCE) }
            canvas.drawPath(crescent, paint)
        }
    }
}
