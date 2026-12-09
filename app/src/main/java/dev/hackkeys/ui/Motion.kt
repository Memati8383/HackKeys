package dev.hackkeys.ui

import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import android.view.animation.Interpolator
import android.view.animation.PathInterpolator

/**
 * Motion tokens for the setup app.
 *
 * Frequency governs everything: tab changes are seen tens of times a day and stay
 * short and quiet, sheets are occasional and get the full spatial slide, and the
 * one-off first paint may stagger. All durations collapse to zero when the system
 * asks for reduced motion.
 */
object Motion {

    /** Strong ease-out for entrances and anything the user is waiting on. */
    val OUT: Interpolator = PathInterpolator(0.23f, 1f, 0.32f, 1f)

    /** Symmetric curve for elements travelling across the screen. */
    val IN_OUT: Interpolator = PathInterpolator(0.77f, 0f, 0.175f, 1f)

    /** iOS-like drawer/sheet curve. */
    val DRAWER: Interpolator = PathInterpolator(0.32f, 0.72f, 0f, 1f)

    fun enabled(): Boolean = ValueAnimator.areAnimatorsEnabled()

    fun ms(ms: Long): Long = if (enabled()) ms else 0L

    fun delay(ms: Long): Long = if (enabled()) ms else 0L
}

/**
 * Press feedback on pointer-down, never on release. Returning false keeps the
 * normal click path intact so the view's own listener still fires.
 */
fun View.pressFeedback(scale: Float = 0.97f) {
    setOnTouchListener { v, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                v.animate().cancel()
                v.animate().scaleX(scale).scaleY(scale)
                    .setDuration(Motion.ms(100)).setInterpolator(Motion.OUT).start()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                v.animate().cancel()
                v.animate().scaleX(1f).scaleY(1f)
                    .setDuration(Motion.ms(150)).setInterpolator(Motion.OUT).start()
            }
        }
        false
    }
}

/** Small selection beat: a card acknowledges the tap without moving far. */
fun View.selectionPop() {
    if (!Motion.enabled()) return
    animate().cancel()
    scaleX = 0.965f
    scaleY = 0.965f
    animate().scaleX(1f).scaleY(1f)
        .setDuration(220).setInterpolator(Motion.OUT).start()
}

/** Fade + rise used by page bodies and sheet content. */
fun View.fadeRise(fromDp: Float = 10f, duration: Long = 240) {
    if (!Motion.enabled()) {
        alpha = 1f
        translationY = 0f
        return
    }
    alpha = 0f
    translationY = resources.displayMetrics.density * fromDp
    animate().alpha(1f).translationY(0f)
        .setDuration(duration).setInterpolator(Motion.OUT).start()
}
