package dev.hackkeys.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

/**
 * Floating three-stop navigation. One accent capsule slides between stops with a
 * 240 ms ease-out, which makes a tab change legible without delaying the page.
 */
class DockView(context: Context) : FrameLayout(context) {

    var palette: Palette = Themes.appPaper
        set(value) {
            field = value
            applyPalette()
        }

    var selected: Int = 0
        private set

    var onSelect: ((Int) -> Unit)? = null
    var labels: List<String> = listOf("KUR", "GÖRÜNÜM", "AYARLAR")
        set(value) {
            field = value
            items.forEachIndexed { i, _ -> this.labels.getOrNull(i)?.let { texts[i].text = it } }
        }

    private val indicator = View(context)
    private val items = ArrayList<LinearLayout>()
    private val icons = ArrayList<GlyphView>()
    private val texts = ArrayList<TextView>()
    private val glyphs = intArrayOf(GlyphView.KEYBOARD, GlyphView.LOOK, GlyphView.SLIDERS)
    private val inset = dp(5f)
    private var segment = 0f
    private var moving = false

    init {
        clipToOutline = false
        elevation = context.dpf(10f)
        outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(view: View, outline: android.graphics.Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, context.dpf(22f))
            }
        }
        indicator.background = context.rounded(palette.accent, 17f)
        addView(indicator, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        for (i in glyphs.indices) {
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = context.pressable(0x00000000, 17f, Themes.alpha(palette.text, 12))
                setPadding(0, dp(6f), 0, dp(5f))
            }
            val icon = GlyphView(context, glyphs[i], palette.muted)
            item.addView(icon, LinearLayout.LayoutParams(dp(19f), dp(19f)))
            val label = context.tv(labels.getOrElse(i) { "" }, 8.5f, palette.muted, mono = true, bold = true, gravity = Gravity.CENTER)
            label.letterSpacing = 0.09f
            label.setPadding(0, dp(4f), 0, 0)
            item.addView(label)
            item.contentDescription = labels.getOrElse(i) { "" }
            item.setOnClickListener {
                if (i != selected) onSelect?.invoke(i)
            }
            items.add(item)
            icons.add(icon)
            texts.add(label)
            addView(item, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        }
        applyPalette()
    }

    fun setSelected(index: Int, animate: Boolean) {
        val clamped = index.coerceIn(0, items.size - 1)
        if (clamped == selected && !moving) {
            applyPalette()
            return
        }
        selected = clamped
        applyPalette()
        if (width == 0) return
        val target = segment * selected
        indicator.animate().cancel()
        if (animate && Motion.enabled()) {
            moving = true
            indicator.animate().translationX(target)
                .setDuration(240).setInterpolator(Motion.OUT)
                .withEndAction { moving = false }.start()
        } else {
            moving = false
            indicator.translationX = target
        }
    }

    private fun applyPalette() {
        background = GradientDrawable().apply {
            setColor(Themes.blend(palette.surface, palette.bg, 0.35f))
            cornerRadius = context.dpf(22f)
            setStroke(dp(1f).coerceAtLeast(1), Themes.alpha(palette.line, 235))
        }
        indicator.background = context.rounded(palette.accent, 17f)
        items.forEachIndexed { i, item ->
            item.background = context.pressable(
                0x00000000, 17f, Themes.alpha(palette.text, 12),
            )
            val on = i == selected
            icons[i].tint(if (on) palette.onAccent else palette.muted)
            texts[i].setTextColor(if (on) palette.onAccent else palette.muted)
            texts[i].text = labels.getOrElse(i) { texts[i].text.toString() }
            item.contentDescription = labels.getOrElse(i) { "" }
            item.isSelected = on
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val usable = width - paddingLeft - paddingRight
        val seg = usable / 3f
        segment = seg
        val top = paddingTop
        val bottom = height - paddingBottom
        items.forEachIndexed { i, view ->
            val left = paddingLeft + (seg * i).toInt()
            view.layout(left, top, left + seg.toInt(), bottom)
        }
        indicator.layout(paddingLeft, top, paddingLeft + seg.toInt(), bottom)
        if (!moving) indicator.translationX = seg * selected
    }

    private fun dp(v: Float): Int = (v * resources.displayMetrics.density).toInt()
}
