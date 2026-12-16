package dev.hackkeys.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

fun Context.dp(v: Float): Int = Math.round(v * resources.displayMetrics.density)
fun Context.dpf(v: Float): Float = v * resources.displayMetrics.density

val MONO: Typeface = Typeface.MONOSPACE
val SANS: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
val SANS_MED: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
val SERIF: Typeface = Typeface.create("serif", Typeface.NORMAL)
val SERIF_BOLD: Typeface = Typeface.create("serif", Typeface.BOLD)
val SANS_BLACK: Typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)

/** Editorial display type used for page and card titles in the setup app. */
fun Context.display(
    text: CharSequence,
    size: Float,
    color: Int,
    bold: Boolean = false,
    gravity: Int = Gravity.START or Gravity.TOP,
): TextView = TextView(this).apply {
    this.text = text
    setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    setTextColor(color)
    typeface = if (bold) SERIF_BOLD else SERIF
    this.gravity = gravity
    includeFontPadding = false
    setLineSpacing(dpf(1f), 1f)
}

/** Wide-tracked mono caption used as a small structural label. */
fun Context.micro(text: CharSequence, color: Int, size: Float = 9f): TextView =
    tv(text, size, color, mono = true, bold = true, gravity = Gravity.CENTER_VERTICAL).apply {
        letterSpacing = 0.14f
    }

fun Context.tv(
    text: CharSequence,
    size: Float,
    color: Int,
    mono: Boolean = false,
    bold: Boolean = false,
    gravity: Int = Gravity.CENTER_VERTICAL,
): TextView = TextView(this).apply {
    this.text = text
    setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
    setTextColor(color)
    typeface = when {
        mono && bold -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        mono -> MONO
        bold -> SANS_MED
        else -> SANS
    }
    this.gravity = gravity
    includeFontPadding = false
}

fun Context.vl(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
}

fun Context.hl(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
}

fun Context.card(p: Palette, radius: Float = 14f): LinearLayout = vl().apply {
    background = rounded(p.surface, radius, p.line, 1f)
    setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
}

fun Context.rounded(fill: Int, radius: Float, stroke: Int = 0, strokeW: Float = 1f): GradientDrawable =
    GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dpf(radius)
        if (stroke != 0) setStroke(dp(strokeW).coerceAtLeast(1), stroke)
    }

fun Context.pressable(fill: Int, radius: Float, pressed: Int, stroke: Int = 0): StateListDrawable {
    val normal = rounded(fill, radius, stroke, 1f)
    val down = rounded(pressed, radius, stroke, 1f)
    val focused = rounded(fill, radius, if (stroke != 0) stroke else pressed, 2f)
    return StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_pressed), down)
        addState(intArrayOf(android.R.attr.state_focused), focused)
        addState(intArrayOf(), normal)
    }
}

/** Marks a clickable container as a button and gives it a spoken label. */
fun View.buttonRole(label: String) {
    contentDescription = label
    isFocusable = true
    setOnKeyListener { view, code, event ->
        if (code != android.view.KeyEvent.KEYCODE_SPACE) false
        else {
            if (event.action == android.view.KeyEvent.ACTION_UP && !event.isCanceled && view.isEnabled) view.performClick()
            true
        }
    }
    accessibilityDelegate = object : View.AccessibilityDelegate() {
        override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
            super.onInitializeAccessibilityNodeInfo(host, info)
            info.className = "android.widget.Button"
            info.isClickable = true
        }
    }
}

fun Context.label(text: String, color: Int, size: Float = 10.5f): TextView = tv(
    text.uppercase(), size, color, mono = true, bold = true,
).apply {
    letterSpacing = 0.14f
    setPadding(0, dp(2f), 0, dp(6f))
}

fun Context.rule(color: Int): View = View(this).apply {
    setBackgroundColor(color)
    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f))
}

fun Context.spacer(h: Float): View = View(this).apply {
    layoutParams = LinearLayout.LayoutParams(1, dp(h))
}

fun Context.chip(
    text: String,
    p: Palette,
    selected: Boolean = false,
    onTap: (() -> Unit)? = null,
): TextView = tv(
    text,
    if (text.length > 3) 12f else 13f,
    if (selected) p.onAccent else p.text,
    mono = true,
).apply {
    gravity = Gravity.CENTER
    background = pressable(if (selected) p.accent else p.raised, 8f, Themes.blend(if (selected) p.accent else p.raised, p.text, 0.10f), if (selected) 0 else p.line)
    setPadding(dp(8f), dp(7f), dp(8f), dp(7f))
    minHeight = dp(34f)
    isClickable = onTap != null
    isFocusable = onTap != null
    isSelected = selected
    setOnClickListener { onTap?.invoke() }
}

fun Context.statPill(text: String, p: Palette, good: Boolean): TextView = tv(
    text, 10f, if (good) p.accent else p.muted, mono = true, bold = true,
).apply {
    background = rounded(if (good) Themes.alpha(p.accent, 22) else p.raised, 20f, if (good) Themes.alpha(p.accent, 70) else p.line, 1f)
    setPadding(dp(8f), dp(4f), dp(8f), dp(4f))
}

fun Context.setMargins(view: View, l: Float, t: Float, r: Float, b: Float) {
    val lp = view.layoutParams as? ViewGroup.MarginLayoutParams ?: return
    lp.setMargins(dp(l), dp(t), dp(r), dp(b))
    view.layoutParams = lp
}
