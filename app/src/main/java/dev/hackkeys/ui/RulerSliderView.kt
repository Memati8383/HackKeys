package dev.hackkeys.ui

import android.animation.ValueAnimator
import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes
import kotlin.math.roundToInt

/**
 * Direct-manipulation key-height ruler. The thumb tracks the finger 1:1, the
 * filled ticks follow continuously, and +/- changes animate the same value so the
 * two inputs always agree.
 */
class RulerSliderView(context: Context, palette: Palette) : View(context) {

    var palette: Palette = palette
        set(value) {
            field = value
            invalidate()
        }

    var minValue: Int = 38
    var maxValue: Int = 76

    var value: Int = 50
        private set

    var onValueChange: ((Int) -> Unit)? = null

    private var fraction = (50 - 38) / 38f
    private var animator: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    init {
        isClickable = true
        isFocusable = true
        contentDescription = "Tuş yüksekliği"
    }

    fun setValue(next: Int, animate: Boolean) {
        val v = next.coerceIn(minValue, maxValue)
        val target = (v - minValue).toFloat() / (maxValue - minValue)
        value = v
        animator?.cancel()
        if (animate && Motion.enabled()) {
            animator = ValueAnimator.ofFloat(fraction, target).apply {
                duration = 180
                interpolator = Motion.OUT
                addUpdateListener {
                    fraction = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            fraction = target
            invalidate()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = (56f * resources.displayMetrics.density).roundToInt()
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), h)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val d = resources.displayMetrics.density
        val left = 7f * d
        val right = width - 7f * d
        val mid = height / 2f
        val usable = right - left
        if (usable <= 0f) return

        paint.strokeWidth = 2f * d
        paint.color = Themes.alpha(palette.muted, 55)
        canvas.drawLine(left, mid, right, mid, paint)

        val thumbX = left + usable * fraction
        paint.strokeWidth = 3f * d
        paint.color = palette.accent
        canvas.drawLine(left, mid, thumbX, mid, paint)

        val ticks = 20
        for (i in 0..ticks) {
            val x = left + usable * i / ticks
            val on = i.toFloat() / ticks <= fraction
            paint.strokeWidth = 1.4f * d
            paint.color = if (on) palette.accent else Themes.alpha(palette.muted, 95)
            val half = if (i % 5 == 0) 7f * d else 3.5f * d
            canvas.drawLine(x, mid - half, x, mid + half, paint)
        }

        paint.style = Paint.Style.FILL
        paint.color = palette.accent
        canvas.drawCircle(thumbX, mid, 9f * d, paint)
        paint.color = palette.onAccent
        canvas.drawCircle(thumbX, mid, 3.2f * d, paint)
        paint.style = Paint.Style.STROKE
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                animator?.cancel()
                track(event.x)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                track(event.x)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun track(x: Float) {
        val d = resources.displayMetrics.density
        val left = 7f * d
        val right = width - 7f * d
        if (right <= left) return
        val f = ((x - left) / (right - left)).coerceIn(0f, 1f)
        fraction = f
        val next = (minValue + f * (maxValue - minValue)).roundToInt()
        if (next != value) {
            value = next
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onValueChange?.invoke(next)
        }
        invalidate()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = "android.widget.SeekBar"
        info.rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            minValue.toFloat(),
            maxValue.toFloat(),
            value.toFloat(),
        )
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS)
        if (value < maxValue) info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
        if (value > minValue) info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun changeValue(next: Int): Boolean {
        val bounded = next.coerceIn(minValue, maxValue)
        if (bounded == value) return false
        setValue(bounded, animate = true)
        onValueChange?.invoke(value)
        sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED)
        return true
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean = when (action) {
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> changeValue(value + 1)
        AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> changeValue(value - 1)
        AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.id -> {
            val key = AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE
            if (arguments?.containsKey(key) == true) {
                val requested = arguments.getFloat(key)
                requested.isFinite() && changeValue(requested.roundToInt())
            } else false
        }
        else -> super.performAccessibilityAction(action, arguments)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP -> changeValue(value + 1)
        KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_DOWN -> changeValue(value - 1)
        KeyEvent.KEYCODE_MOVE_HOME -> changeValue(minValue)
        KeyEvent.KEYCODE_MOVE_END -> changeValue(maxValue)
        else -> super.onKeyDown(keyCode, event)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }
}
