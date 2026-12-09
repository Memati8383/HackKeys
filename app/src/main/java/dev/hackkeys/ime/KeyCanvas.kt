package dev.hackkeys.ime

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeProvider
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Themes

/**
 * Canvas-based key surface. One View draws the whole keyboard, which keeps the view
 * tree flat and typing at 60/120 fps even on low-end devices.
 */
class KeyCanvas @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    interface Listener {
        fun onKey(key: Key)
        fun onGlide(path: String)
        fun onCursorMove(direction: Int)
        fun onBackspaceWord()
        fun onFeedback()
        fun onLongPress(key: Key)
    }

    private data class Cell(val key: Key, val rect: RectF)

    var listener: Listener? = null
    var palette: Palette = Themes.byId("graphite")
        set(v) { field = v; invalidate() }

    var shiftOn = false
        set(v) { field = v; invalidate() }
    var capsOn = false
        set(v) { field = v; invalidate() }
    var ctrlOn = false
        set(v) { field = v; invalidate() }
    var altOn = false
        set(v) { field = v; invalidate() }
    var turkish = false
        set(v) { field = v; invalidate() }
    var uiLang = "tr"
    var previewEnabled = true
    var trailEnabled = true
    var glideEnabled = true

    var keyHeightPx = 0
        set(v) { field = v; requestLayout(); invalidate() }
    var gapPx = 0
        set(v) { field = v; requestLayout(); invalidate() }
    var radiusPx = 0f
        set(v) { field = v; invalidate() }
    var fontScale = 1f
        set(v) { field = v; invalidate() }

    private var rows: List<List<Key>> = emptyList()
    private val cells = ArrayList<Cell>(80)
    private val accessibility by lazy {
        getContext().getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    }
    private val nodeProvider = KeyNodeProvider()

    init {
        isFocusable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
        textAlign = Paint.Align.CENTER
    }
    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
        textAlign = Paint.Align.RIGHT
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val handler = Handler(Looper.getMainLooper())
    private var pressed: Cell? = null
    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var moved = false
    private var longPressed = false
    private var sentOnDown = false
    private var suppressTap = false

    private var altChars: String? = null
    private var altSel = 0
    private var altCells: List<RectF> = emptyList()

    private var gliding = false
    private var glidePath = StringBuilder()
    private val glidePoints = ArrayList<Pair<Float, Float>>(64)
    private var hoveredVirtualId = -1

    private var spaceAnchorX = 0f
    private var spaceMoved = false
    private var backspaceSwipe = false

    private val longPressRunnable = Runnable {
        val cell = pressed ?: return@Runnable
        if (moved || spaceMoved) return@Runnable
        longPressed = true
        val alts = cell.key.alt
        if (!alts.isNullOrEmpty()) {
            altChars = cell.key.label + alts
            altSel = 0
            buildAltCells()
            listener?.onFeedback()
            invalidate()
        } else {
            listener?.onLongPress(cell.key)
        }
    }

    private val repeatRunnable = object : Runnable {
        override fun run() {
            val cell = pressed ?: return
            if (!cell.key.repeat || suppressTap) return
            listener?.onKey(cell.key)
            handler.postDelayed(this, 55)
        }
    }

    fun setRows(newRows: List<List<Key>>) {
        rows = newRows
        hoveredVirtualId = -1
        buildCells()
        requestLayout()
        invalidate()
        if (accessibility?.isEnabled == true) {
            sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        }
    }

    fun refreshLabels() {
        if (shiftOn || capsOn) invalidate()
    }

    private fun buildCells() {
        cells.clear()
        if (width == 0 || height == 0 || rows.isEmpty()) return
        val gap = gapPx.toFloat()
        val available = width - gap * 2f
        val rowH = if (keyHeightPx > 0) keyHeightPx.toFloat()
        else (height - gap * (rows.size + 1)) / rows.size
        var y = gap
        for (row in rows) {
            val sum = row.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(0.01f)
            val gaps = gap * (row.size - 1).coerceAtLeast(0)
            val usable = available - gaps
            var x = gap
            for (key in row) {
                val w = usable * (key.weight / sum)
                cells.add(Cell(key, RectF(x, y, x + w, y + rowH)))
                x += w + gap
            }
            y += rowH + gap
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        buildCells()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val gap = gapPx.toFloat()
        val rowH = if (keyHeightPx > 0) keyHeightPx.toFloat() else dp(50f)
        val desired = (rows.size * rowH + gap * (rows.size + 1)).toInt()
        setMeasuredDimension(w, resolveSize(desired.coerceAtLeast(dp(120f).toInt()), heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (cells.isEmpty()) buildCells()
        for (cell in cells) drawKey(canvas, cell)

        if (gliding && glidePoints.size > 1 && trailEnabled) drawTrail(canvas)

        if (altChars != null) drawAltPopup(canvas)
        else if (previewEnabled && !gliding) pressed?.let { drawPreview(canvas, it) }
    }

    private fun keyFill(key: Key): Int = when (key.kind) {
        KeyKind.ENTER -> palette.accent
        KeyKind.SHIFT, KeyKind.CTRL, KeyKind.ALT, KeyKind.ACTION, KeyKind.BACKSPACE,
        KeyKind.EMOJI, KeyKind.CUSTOM -> palette.keyFn
        KeyKind.LAYER -> Themes.blend(palette.keyFn, palette.accent, 0.12f)
        else -> palette.key
    }

    private fun isActive(key: Key): Boolean = when (key.kind) {
        KeyKind.SHIFT -> shiftOn || capsOn
        KeyKind.CTRL -> ctrlOn
        KeyKind.ALT -> altOn
        else -> false
    }

    private fun drawKey(canvas: Canvas, cell: Cell) {
        val key = cell.key
        if (key.kind == KeyKind.GAP) return
        val r = cell.rect
        var bg = keyFill(key)
        val active = isActive(key)
        val isPressed = pressed === cell

        if (isPressed) bg = Themes.blend(bg, palette.accent, 0.30f)
        else if (active) bg = Themes.blend(bg, palette.accent, 0.12f)

        fill.style = Paint.Style.FILL
        fill.color = bg
        canvas.drawRoundRect(r, radiusPx, radiusPx, fill)

        val border = when {
            active -> palette.accent
            key.kind == KeyKind.ENTER -> 0
            palette.light -> Themes.blend(palette.line, palette.text, 0.10f)
            else -> palette.line
        }
        if (border != 0) {
            stroke.color = border
            stroke.strokeWidth = if (active) dp(1.8f) else dp(0.7f)
            canvas.drawRoundRect(r, radiusPx, radiusPx, stroke)
        }

        val label = when {
            key.kind == KeyKind.SPACE -> ""
            key.kind == KeyKind.SHIFT -> if (capsOn) "⇪" else "⇧"
            (shiftOn || capsOn) && key.isLetter -> upper(key.label)
            else -> key.label
        }
        val fg = when {
            key.kind == KeyKind.ENTER -> palette.onAccent
            active -> palette.accent
            else -> palette.text
        }

        if (key.kind == KeyKind.SPACE) {
            val cy = r.centerY() - dp(1f)
            val half = Math.min(r.width() * 0.16f, dp(28f))
            stroke.color = Themes.alpha(palette.text, 150)
            stroke.strokeWidth = dp(1.4f)
            canvas.drawLine(r.centerX() - half, cy, r.centerX() + half, cy, stroke)
            hintPaint.color = Themes.alpha(palette.muted, 225)
            hintPaint.textSize = sp(7.5f) * fontScale
            canvas.drawText(if (turkish) "TR" else "EN", r.centerX(), cy - dp(7f), hintPaint)
            return
        }

        text.color = fg
        if (key.kind == KeyKind.EMOJI) {
            drawEmojiFace(canvas, r, fg)
            return
        }
        val base = when {
            label.length <= 1 -> 0.34f
            label.length == 2 -> 0.27f
            label.length == 3 -> 0.22f
            label.length <= 5 -> 0.18f
            else -> 0.145f
        }
        text.textSize = keyHeightPx * base * fontScale * 1.18f
        val fm = text.fontMetrics
        canvas.drawText(label, r.centerX(), r.centerY() - (fm.ascent + fm.descent) / 2f, text)

        key.hint?.takeIf { it.isNotEmpty() }?.let { h ->
            hintPaint.color = Themes.alpha(palette.text, if (key.isLetter) 150 else 130)
            hintPaint.textSize = keyHeightPx * 0.21f * fontScale * 1.18f
            canvas.drawText(h, r.right - dp(4.5f), r.top + keyHeightPx * 0.25f, hintPaint)
        }
    }

    private fun drawEmojiFace(canvas: Canvas, r: RectF, color: Int) {
        val size = Math.min(r.width(), r.height())
        val radius = size * 0.19f
        val cx = r.centerX()
        val cy = r.centerY()
        stroke.color = color
        stroke.strokeWidth = dp(1.6f)
        canvas.drawCircle(cx, cy, radius, stroke)
        fill.color = color
        val eye = dp(1.35f)
        canvas.drawCircle(cx - radius * 0.36f, cy - radius * 0.16f, eye, fill)
        canvas.drawCircle(cx + radius * 0.36f, cy - radius * 0.16f, eye, fill)
        stroke.strokeWidth = dp(1.4f)
        val face = RectF(cx - radius * 0.52f, cy - radius * 0.04f, cx + radius * 0.52f, cy + radius * 0.62f)
        canvas.drawArc(face, 18f, 144f, false, stroke)
    }

    private fun drawTrail(canvas: Canvas) {
        val p = Path()
        val first = glidePoints.first()
        p.moveTo(first.first, first.second)
        for (i in 1 until glidePoints.size) {
            val prev = glidePoints[i - 1]
            val cur = glidePoints[i]
            val mx = (prev.first + cur.first) / 2f
            val my = (prev.second + cur.second) / 2f
            p.quadTo(prev.first, prev.second, mx, my)
        }
        val last = glidePoints.last()
        p.lineTo(last.first, last.second)
        trailPaint.color = Themes.alpha(palette.accent, 190)
        trailPaint.strokeWidth = dp(5.5f)
        canvas.drawPath(p, trailPaint)
        trailPaint.color = Themes.alpha(palette.accent, 90)
        trailPaint.strokeWidth = dp(13f)
        canvas.drawPath(p, trailPaint)
        fill.color = palette.accent
        canvas.drawCircle(last.first, last.second, dp(5.5f), fill)
    }

    private fun drawPreview(canvas: Canvas, cell: Cell) {
        val r = cell.rect
        val label = when (cell.key.kind) {
            KeyKind.SPACE -> "␣"
            KeyKind.SHIFT -> if (capsOn) "⇪" else "⇧"
            else -> if ((shiftOn || capsOn) && cell.key.isLetter) upper(cell.key.label) else cell.key.label
        }
        if (cell.key.kind == KeyKind.GAP) return
        val h = dp(46f)
        val w = Math.max(r.width() + dp(10f), dp(40f))
        val cx = r.centerX().coerceIn(w / 2 + dp(3f), width - w / 2 - dp(3f))
        val below = r.top < h + dp(10f)
        val top = if (below) r.bottom + dp(6f) else r.top - h - dp(6f)
        val rect = RectF(cx - w / 2, top, cx + w / 2, top + h)
        fill.color = palette.raised
        canvas.drawRoundRect(rect, dp(9f), dp(9f), fill)
        stroke.color = Themes.alpha(palette.accent, 150)
        stroke.strokeWidth = dp(1f)
        canvas.drawRoundRect(rect, dp(9f), dp(9f), stroke)
        text.color = palette.text
        text.textSize = h * 0.42f
        val fm = text.fontMetrics
        canvas.drawText(label, rect.centerX(), rect.centerY() - (fm.ascent + fm.descent) / 2f, text)
    }

    private fun buildAltCells() {
        val chars = altChars ?: return
        val cellW = Math.min(dp(46f), width / (chars.length + 1.5f))
        val total = cellW * chars.length
        val left = (width - total) / 2f
        val top = dp(4f)
        val h = dp(46f)
        altCells = (0 until chars.length).map { i ->
            RectF(left + i * cellW, top, left + (i + 1) * cellW - dp(2f), top + h)
        }
    }

    private fun drawAltPopup(canvas: Canvas) {
        val chars = altChars ?: return
        fill.color = palette.raised
        val full = RectF(dp(4f), dp(2f), width - dp(4f), dp(52f))
        canvas.drawRoundRect(full, dp(10f), dp(10f), fill)
        stroke.color = palette.line
        stroke.strokeWidth = dp(1f)
        canvas.drawRoundRect(full, dp(10f), dp(10f), stroke)

        for (i in chars.indices) {
            val r = altCells.getOrNull(i) ?: continue
            if (i == altSel) {
                fill.color = palette.accent
                canvas.drawRoundRect(r, dp(7f), dp(7f), fill)
            }
            text.color = if (i == altSel) palette.onAccent else palette.text
            text.textSize = keyHeightPx * 0.30f * fontScale
            val fm = text.fontMetrics
            canvas.drawText(
                chars[i].toString(), r.centerX(),
                r.centerY() - (fm.ascent + fm.descent) / 2f, text,
            )
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val cell = keyAt(e.x, e.y) ?: return false
                resetTouchState()
                pressed = cell
                downX = e.x; downY = e.y; lastX = e.x
                spaceAnchorX = e.x
                suppressTap = false
                moved = false
                longPressed = false
                sentOnDown = false
                glidePath = StringBuilder()
                glidePoints.clear()

                listener?.onFeedback()
                if (cell.key.repeat) {
                    listener?.onKey(cell.key)
                    sentOnDown = true
                    handler.postDelayed(repeatRunnable, 380)
                }
                if (glideEnabled && cell.key.isLetter) {
                    glidePath.append(cell.key.label)
                    glidePoints.add(e.x to e.y)
                }
                handler.postDelayed(
                    longPressRunnable,
                    if (cell.key.kind == KeyKind.SPACE) 520 else 330,
                )
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val cell = pressed ?: return true
                val dx = e.x - downX
                val dy = e.y - downY
                if (Math.abs(dx) > dp(7f) || Math.abs(dy) > dp(7f)) moved = true

                if (altChars != null) {
                    altSel = altIndexAt(e.x)
                    invalidate()
                    return true
                }

                if (cell.key.kind == KeyKind.SPACE) {
                    val step = dp(19f)
                    if (Math.abs(e.x - spaceAnchorX) > step) {
                        val dir = if (e.x > spaceAnchorX) 1 else -1
                        listener?.onCursorMove(dir)
                        listener?.onFeedback()
                        spaceAnchorX = e.x
                        spaceMoved = true
                        suppressTap = true
                    }
                }

                if (cell.key.kind == KeyKind.BACKSPACE && dx < -dp(34f)) {
                    backspaceSwipe = true
                    suppressTap = true
                    handler.removeCallbacks(repeatRunnable)
                }

                if (glideEnabled && cell.key.isLetter && altChars == null) {
                    if (Math.abs(dx) > dp(10f) || Math.abs(dy) > dp(10f)) gliding = true
                    if (gliding) {
                        glidePoints.add(e.x to e.y)
                        val hit = keyAt(e.x, e.y)
                        if (hit != null && hit.key.isLetter && glidePath.lastOrNull() != hit.key.label[0]) {
                            glidePath.append(hit.key.label)
                        }
                    }
                }

                lastX = e.x
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPressRunnable)
                handler.removeCallbacks(repeatRunnable)
                val cell = pressed
                if (cell != null) {
                    if (altChars != null) {
                        val chars = altChars!!
                        val c = chars.getOrNull(altSel)
                        if (c != null) listener?.onKey(Key(c.toString(), KeyKind.CHAR))
                    } else if (gliding && glidePath.length >= 2) {
                        listener?.onGlide(glidePath.toString())
                    } else if (backspaceSwipe) {
                        listener?.onBackspaceWord()
                    } else if (!suppressTap && !longPressed && !sentOnDown) {
                        listener?.onKey(cell.key)
                    }
                }
                resetTouchState()
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                handler.removeCallbacks(repeatRunnable)
                resetTouchState()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(e)
    }

    private fun resetTouchState() {
        pressed = null
        gliding = false
        glidePoints.clear()
        glidePath = StringBuilder()
        altChars = null
        altCells = emptyList()
        altSel = 0
        backspaceSwipe = false
        spaceMoved = false
        suppressTap = false
        handler.removeCallbacks(longPressRunnable)
        handler.removeCallbacks(repeatRunnable)
    }

    private fun keyAt(x: Float, y: Float): Cell? = cells.firstOrNull { it.rect.contains(x, y) }

    private fun altIndexAt(x: Float): Int {
        for (i in altCells.indices) if (x <= altCells[i].right) return i
        return altCells.lastIndex.coerceAtLeast(0)
    }

    private fun upper(s: String): String {
        if (!turkish) return s.uppercase()
        return when (s) {
            "i" -> "İ"
            "ı" -> "I"
            else -> s.uppercase()
        }
    }

    // ------------------------------------------------------------------ accessibility

    /**
     * Exposes every painted key as a virtual node. TalkBack can swipe through the
     * keys, hear their label and activate them, even though the keyboard is a
     * single Canvas view.
     */
    override fun getAccessibilityNodeProvider(): AccessibilityNodeProvider = nodeProvider

    /**
     * Explore-by-touch: with TalkBack on, dragging a finger reports the key under
     * it as a hovered virtual node instead of typing. Double-tap then clicks it
     * through [KeyNodeProvider.performAction].
     */
    override fun dispatchHoverEvent(event: MotionEvent): Boolean {
        val manager = accessibility ?: return super.dispatchHoverEvent(event)
        if (!manager.isEnabled || !manager.isTouchExplorationEnabled) {
            return super.dispatchHoverEvent(event)
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE -> {
                val id = virtualIdAt(event.x, event.y)
                if (id != hoveredVirtualId) {
                    if (hoveredVirtualId != -1) {
                        sendVirtualEvent(hoveredVirtualId, AccessibilityEvent.TYPE_VIEW_HOVER_EXIT)
                    }
                    hoveredVirtualId = id
                    if (id != -1) {
                        sendVirtualEvent(id, AccessibilityEvent.TYPE_VIEW_HOVER_ENTER)
                    }
                }
                return true
            }
            MotionEvent.ACTION_HOVER_EXIT -> {
                if (hoveredVirtualId != -1) {
                    sendVirtualEvent(hoveredVirtualId, AccessibilityEvent.TYPE_VIEW_HOVER_EXIT)
                    hoveredVirtualId = -1
                }
                return true
            }
        }
        return super.dispatchHoverEvent(event)
    }

    private fun virtualIdAt(x: Float, y: Float): Int {
        val cell = keyAt(x, y) ?: return -1
        val index = cells.indexOfFirst { it === cell }
        return if (index >= 0) index + 1 else -1
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = "android.inputmethodservice.KeyboardView"
        for (i in cells.indices) info.addChild(this, i + 1)
    }

    private inner class KeyNodeProvider : AccessibilityNodeProvider() {
        override fun createAccessibilityNodeInfo(virtualViewId: Int): AccessibilityNodeInfo? {
            if (virtualViewId == HOST_VIEW_ID) {
                val info = AccessibilityNodeInfo.obtain(this@KeyCanvas)
                onInitializeAccessibilityNodeInfo(info)
                return info
            }
            val cell = cells.getOrNull(virtualViewId - 1) ?: return null
            @Suppress("DEPRECATION")
            val info = AccessibilityNodeInfo.obtain(this@KeyCanvas, virtualViewId)
            info.packageName = getContext().packageName
            info.className = "android.widget.Button"
            info.contentDescription = describeKey(cell.key)
            info.isEnabled = true
            info.isClickable = true
            info.isFocusable = true
            info.isSelected = pressed === cell
            info.setParent(this@KeyCanvas)
            val local = android.graphics.Rect()
            cell.rect.round(local)
            info.setBoundsInParent(local)
            val screen = android.graphics.Rect(local)
            val loc = IntArray(2)
            getLocationOnScreen(loc)
            screen.offset(loc[0], loc[1])
            info.setBoundsInScreen(screen)
            info.addAction(AccessibilityNodeInfo.ACTION_CLICK)
            info.addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
            info.addAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
            return info
        }

        override fun performAction(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
            val cell = cells.getOrNull(virtualViewId - 1) ?: return false
            return when (action) {
                AccessibilityNodeInfo.ACTION_CLICK -> {
                    listener?.onFeedback()
                    listener?.onKey(cell.key)
                    sendVirtualEvent(virtualViewId, AccessibilityEvent.TYPE_VIEW_CLICKED)
                    invalidate()
                    true
                }
                AccessibilityNodeInfo.ACTION_LONG_CLICK -> {
                    listener?.onFeedback()
                    listener?.onLongPress(cell.key)
                    sendVirtualEvent(virtualViewId, AccessibilityEvent.TYPE_VIEW_LONG_CLICKED)
                    true
                }
                AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS -> {
                    sendVirtualEvent(virtualViewId, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)
                    true
                }
                AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS -> {
                    sendVirtualEvent(virtualViewId, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED)
                    true
                }
                else -> false
            }
        }
    }

    private fun sendVirtualEvent(virtualViewId: Int, type: Int) {
        val cell = cells.getOrNull(virtualViewId - 1) ?: return
        val event = AccessibilityEvent.obtain(type)
        event.packageName = getContext().packageName
        event.className = "android.widget.Button"
        event.contentDescription = describeKey(cell.key)
        event.isEnabled = true
        event.setSource(this, virtualViewId)
        runCatching { parent?.requestSendAccessibilityEvent(this, event) }
    }

    private fun describeKey(key: Key): String {
        val tr = uiLang == "tr"
        return when (key.kind) {
            KeyKind.SPACE -> if (tr) "boşluk" else "space"
            KeyKind.ENTER -> if (tr) "enter" else "enter"
            KeyKind.BACKSPACE -> if (tr) "geri silme" else "backspace"
            KeyKind.SHIFT -> if (tr) "shift" else "shift"
            KeyKind.CTRL -> if (tr) "kontrol" else "control"
            KeyKind.ALT -> "alt"
            KeyKind.EMOJI -> "emoji"
            KeyKind.LAYER -> if (tr) "katman ${key.label}" else "switch layer ${key.label}"
            KeyKind.CUSTOM -> key.label
            else -> key.label
        }
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity
}
