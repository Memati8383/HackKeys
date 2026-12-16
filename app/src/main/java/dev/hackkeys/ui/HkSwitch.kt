package dev.hackkeys.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

/** Small, quiet switch that matches the graphite design language. */
class HkSwitch @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var palette: Palette = Themes.byId("graphite")
        set(v) { field = v; invalidate() }

    var checked: Boolean = false
        private set

    /** Read by TalkBack as the switch name; supplied by the settings row. */
    var label: String? = null
        set(v) { field = v; contentDescription = v }

    var onChanged: ((Boolean) -> Unit)? = null
    private var progress = 0f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val track = RectF()
    private var animator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true
        setOnClickListener {
            setChecked(!checked, true)
        }
    }

    fun setChecked(value: Boolean, notify: Boolean = false) {
        if (checked == value && progress == if (value) 1f else 0f) return
        checked = value
        animator?.cancel()
        if (!Motion.enabled()) {
            progress = if (value) 1f else 0f
            invalidate()
        } else animator = ValueAnimator.ofFloat(progress, if (value) 1f else 0f).apply {
            duration = 160
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
        if (notify) {
            sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_CLICKED)
            onChanged?.invoke(value)
        }
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = "android.widget.Switch"
        info.isCheckable = true
        info.isChecked = checked
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(dp(42f).toInt(), dp(26f).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val h = height.toFloat()
        val w = width.toFloat()
        track.set(0f, 1f, w, h - 1f)
        paint.color = if (checked) palette.accent else Themes.blend(palette.raised, palette.muted, 0.22f)
        canvas.drawRoundRect(track, h / 2f, h / 2f, paint)

        val knobR = (h - dp(8f)) / 2f
        val start = knobR + dp(4f)
        val cx = start + (w - 2f * start) * progress
        paint.color = if (checked) palette.onAccent else palette.text
        canvas.drawCircle(cx, h / 2f, knobR, paint)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        progress = if (checked) 1f else 0f
        super.onDetachedFromWindow()
    }
}
