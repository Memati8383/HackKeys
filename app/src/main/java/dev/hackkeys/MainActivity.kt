package dev.hackkeys

import android.Manifest
import android.animation.ValueAnimator
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.hackkeys.core.ClipboardStore
import dev.hackkeys.core.Macros
import dev.hackkeys.core.MacroProgram
import dev.hackkeys.core.PaletteSearch
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Prefs
import dev.hackkeys.core.SnippetStore
import dev.hackkeys.core.TextEngine
import dev.hackkeys.core.Themes
import dev.hackkeys.ui.DockView
import dev.hackkeys.ui.GlyphView
import dev.hackkeys.ui.HkSwitch
import dev.hackkeys.ui.MiniKeyboardView
import dev.hackkeys.ui.ModeIconView
import dev.hackkeys.ui.Motion
import dev.hackkeys.ui.RulerSliderView
import dev.hackkeys.ui.buttonRole
import dev.hackkeys.ui.display
import dev.hackkeys.ui.dp
import dev.hackkeys.ui.dpf
import dev.hackkeys.ui.fadeRise
import dev.hackkeys.ui.hl
import dev.hackkeys.ui.micro
import dev.hackkeys.ui.pressFeedback
import dev.hackkeys.ui.pressable
import dev.hackkeys.ui.rounded
import dev.hackkeys.ui.selectionPop
import dev.hackkeys.ui.tv
import dev.hackkeys.ui.vl
import org.json.JSONArray
import org.json.JSONObject

/**
 * HackKeys companion app.
 *
 * Visual direction: a technical field manual — warm paper or ink, serif display
 * type, mono structure, a single cobalt signal colour, and one inverted
 * "terminal" surface per page. Navigation is a floating three-stop dock; there is
 * no drawer. Motion is deliberately quiet: tabs are seen often, sheets are not,
 * and only the first paint gets a small stagger.
 */
class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var pal: Palette
    private lateinit var root: FrameLayout
    private lateinit var headerHost: LinearLayout
    private lateinit var dockHost: FrameLayout
    private lateinit var dock: DockView
    private lateinit var scroll: ScrollHost
    private lateinit var content: LinearLayout
    private lateinit var sheetScrim: View
    private lateinit var sheet: FrameLayout

    private var sheetOpen = false
    private var fileOperationRunning = false
    private var sheetReturnFocus: View? = null
    private val sheetBackgroundFocus = LinkedHashMap<ViewGroup, Int>()
    private val sheetBackgroundAccessibility = LinkedHashMap<View, Int>()
    private var testField: EditText? = null
    private var stats: TextView? = null
    private var previewHeight: TextView? = null
    private var draft = ""
    private var tab = 0
    private var dockShown = true
    private var insetTop = -1
    private var insetNav = -1

    private val appVersion: String by lazy {
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()
            ?: BuildConfig.VERSION_NAME
    }

    private val isTr: Boolean get() = prefs.uiLang != "en"
    private fun s(tr: String, en: String): String = if (isTr) tr else en

    private val danger: Int get() = if (pal.light) 0xFFC0281C.toInt() else 0xFFFF8168.toInt()
    private val warn: Int get() = if (pal.light) 0xFF9A5B00.toInt() else 0xFFFFC14D.toInt()

    /** Inverted "terminal" surface used by the setup hero and the privacy card. */
    private val heroBg: Int get() = if (pal.light) 0xFF111419.toInt() else 0xFFF2EFE7.toInt()
    private val heroInk: Int get() = if (pal.light) 0xFFF6F3EA.toInt() else 0xFF111419.toInt()
    private val heroMuted: Int get() = if (pal.light) 0xFFA6ADBA.toInt() else 0xFF5D6158.toInt()
    private val heroAccent: Int get() = if (pal.light) 0xFF9DB0FF.toInt() else 0xFF2547F0.toInt()

    private val termBg = 0xFF0C0E12.toInt()
    private val termLine = 0xFF252A33.toInt()
    private val termText = 0xFFE9EDF5.toInt()
    private val termMuted = 0xFF7C8493.toInt()
    private val termAccent = 0xFF9DB0FF.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        tab = savedInstanceState?.getInt("selectedTab", 0)?.coerceIn(0, 2) ?: 0
        build()
        if (intent?.getBooleanExtra("request_mic", false) == true && !micGranted()) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent?.getBooleanExtra("request_mic", false) == true && !micGranted()) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selectedTab", tab)
        // Input drafts are intentionally not copied into saved-state parcels.
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        if (::prefs.isInitialized) applySecureScreen()
        if (::content.isInitialized) refresh(keepScroll = true)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refresh(keepScroll = true)
        if (requestCode == 7) {
            val ok = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            toast(
                if (ok) s("Mikrofon izni verildi", "Microphone permission granted")
                else s("Mikrofon izni verilmedi", "Microphone permission denied"),
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        if (fileOperationRunning) {
            toast(s("Dosya işlemi sürüyor", "A file operation is already running"))
            return
        }
        when (requestCode) {
            RC_BACKUP -> {
                val json = backupJson()
                fileOperationRunning = true
                Thread({
                    val result = runCatching {
                        // Validate before opening/truncating the destination document.
                        val bytes = dev.hackkeys.core.BackupIO.encode(json)
                        requireNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
                    }
                    runOnUiThread {
                        fileOperationRunning = false
                        if (!isFinishing && !isDestroyed) {
                            closeSheet()
                            toast(if (result.isSuccess) s("Yedek yazıldı", "Backup written")
                                else s("Yedek yazılamadı; dosya boyutunu ve erişimi kontrol et", "Backup not written; check size and access"))
                        }
                    }
                }, "HackKeys-backup").start()
            }
            RC_BACKUP_ENC -> {
                val json = backupJson()
                fileOperationRunning = true
                Thread({
                    val result = runCatching {
                        val plain = dev.hackkeys.core.BackupIO.encode(json)
                        val sealed = dev.hackkeys.core.BackupCrypto.encrypt(plain)
                        requireNotNull(contentResolver.openOutputStream(uri, "wt")).use { it.write(sealed) }
                    }
                    runOnUiThread {
                        fileOperationRunning = false
                        if (!isFinishing && !isDestroyed) {
                            closeSheet()
                            toast(if (result.isSuccess) s("Şifreli yedek yazıldı", "Encrypted backup written")
                                else s("Yedek yazılamadı; dosya boyutunu ve erişimi kontrol et", "Backup not written; check size and access"))
                        }
                    }
                }, "HackKeys-backup-enc").start()
            }
            RC_RESTORE -> {
                fileOperationRunning = true
                Thread({
                val text = runCatching {
                    val bytes = contentResolver.openInputStream(uri)?.use {
                        dev.hackkeys.core.BackupIO.readBytes(it)
                    } ?: return@runCatching null
                    val plain = if (dev.hackkeys.core.BackupCrypto.isEncrypted(bytes))
                        dev.hackkeys.core.BackupCrypto.decrypt(bytes) else bytes
                    dev.hackkeys.core.BackupIO.decodeText(plain)
                }.getOrNull()
                val parsed = runCatching {
                    JSONObject(text ?: "").also {
                        require(it.getString("app") == "HackKeys" && it.getInt("schema") == 1)
                        require(it.get("prefs") is JSONObject)
                    }
                }.getOrNull()
                runOnUiThread {
                    fileOperationRunning = false
                    if (!isFinishing && !isDestroyed) {
                        closeSheet()
                        if (parsed == null) toast(s("Dosya okunamadı", "Could not read the file"))
                        else confirmRestore(parsed)
                    }
                }
                }, "HackKeys-restore").start()
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when {
            sheetOpen -> closeSheet()
            tab != 0 -> setTab(0)
            else -> super.onBackPressed()
        }
    }

    // ------------------------------------------------------------------ scaffold

    private fun build() {
        pal = prefs.appPalette()
        root = FrameLayout(this)
        root.setBackgroundColor(pal.bg)
        root.addView(
            Backdrop(this, pal),
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )

        val shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        headerHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(10f), dp(16f), dp(6f))
        }
        shell.addView(
            headerHost,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )

        scroll = ScrollHost(this).apply {
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        content = vl().apply { setPadding(dp(20f), dp(6f), dp(20f), dp(28f)) }
        scroll.addView(
            content,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        shell.addView(
            scroll,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
        )
        root.addView(
            shell,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )

        dockHost = FrameLayout(this)
        dock = DockView(this).apply {
            labels = tabTitles()
            onSelect = { setTab(it) }
        }
        dockHost.addView(
            dock,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(62f)).apply {
                gravity = Gravity.BOTTOM
                leftMargin = dp(16f)
                rightMargin = dp(16f)
            },
        )
        root.addView(
            dockHost,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.BOTTOM
            },
        )

        sheetScrim = View(this).apply {
            setBackgroundColor(0xCC05060A.toInt())
            alpha = 0f
            visibility = View.GONE
            isClickable = true
            setOnClickListener { closeSheet() }
        }
        root.addView(
            sheetScrim,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )

        sheet = FrameLayout(this).apply {
            visibility = View.GONE
            translationY = dpf(760f)
        }
        root.addView(
            sheet,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (resources.displayMetrics.heightPixels * 0.72f).toInt(),
            ).apply { gravity = Gravity.BOTTOM },
        )

        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            root.setOnApplyWindowInsetsListener { _, insets ->
                val top = insets.getInsets(WindowInsets.Type.statusBars()).top
                val nav = insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                val ime = insets.getInsets(WindowInsets.Type.ime()).bottom
                if (top != insetTop) {
                    insetTop = top
                    headerHost.setPadding(dp(20f), top + dp(8f), dp(16f), dp(6f))
                }
                if (nav != insetNav) {
                    insetNav = nav
                    dockHost.setPadding(0, 0, 0, nav + dp(12f))
                }
                val sheetPad = maxOf(nav, ime)
                if (sheet.paddingBottom != sheetPad) sheet.setPadding(0, 0, 0, sheetPad)
                val contentBottom = if (ime > 0) ime else nav + dp(104f)
                if (scroll.paddingBottom != contentBottom) scroll.setPadding(0, 0, 0, contentBottom)
                setDockVisible(ime == 0)
                if (ime > 0) bringTestFieldIntoView()
                insets
            }
        } else {
            dockHost.setPadding(0, 0, 0, dp(12f))
            scroll.setPadding(0, 0, 0, dp(104f))
        }

        setContentView(root)
        applySystemBars()
        refresh(animate = true)
    }

    private fun refresh(keepScroll: Boolean = false, animate: Boolean = false, fade: Boolean = false) {
        if (!::content.isInitialized) return
        val keepY = if (keepScroll) scroll.scrollY else 0
        pal = prefs.appPalette()
        applySystemBars()
        root.setBackgroundColor(pal.bg)
        (root.getChildAt(0) as? Backdrop)?.palette = pal

        headerHost.removeAllViews()
        headerHost.addView(header())

        dock.palette = pal
        dock.labels = tabTitles()
        dock.setSelected(tab, animate)

        content.removeAllViews()
        testField = null
        stats = null
        previewHeight = null
        when (tab) {
            1 -> pageLook()
            2 -> pageSettings()
            else -> pageSetup()
        }
        scroll.restoreY = if (keepScroll) keepY else 0
        if (animate) {
            content.post { pageStagger() }
        } else if (fade) {
            content.alpha = 0.35f
            content.animate().alpha(1f).setDuration(Motion.ms(180)).start()
        }
    }

    private fun setTab(i: Int) {
        if (i == tab) {
            scroll.smoothScrollTo(0, 0)
            return
        }
        tab = i
        refresh(animate = true)
        scroll.scrollTo(0, 0)
    }

    private fun pageStagger() {
        if (!Motion.enabled()) return
        val count = minOf(content.childCount, 7)
        for (i in 0 until count) {
            val v = content.getChildAt(i)
            v.alpha = 0f
            v.translationY = dpf(12f)
            v.animate().alpha(1f).translationY(0f)
                .setStartDelay(Motion.delay(i * 24L))
                .setDuration(Motion.ms(230))
                .setInterpolator(Motion.OUT)
                .start()
        }
    }

    private fun setDockVisible(show: Boolean) {
        if (dockShown == show || !::dockHost.isInitialized) return
        dockShown = show
        dockHost.animate().cancel()
        if (show) {
            dockHost.visibility = View.VISIBLE
            dockHost.alpha = 0f
            dockHost.translationY = dpf(24f)
            dockHost.animate().alpha(1f).translationY(0f)
                .setDuration(Motion.ms(220)).setInterpolator(Motion.OUT).start()
        } else {
            dockHost.animate().alpha(0f).translationY(dpf(24f))
                .setDuration(Motion.ms(160)).withEndAction {
                    dockHost.visibility = View.GONE
                    dockHost.alpha = 1f
                    dockHost.translationY = 0f
                }.start()
        }
    }

    // ------------------------------------------------------------------ header

    private fun header(): View {
        val row = hl()
        val mark = FrameLayout(this)
        mark.background = rounded(pal.accent, 11f)
        mark.addView(
            GlyphView(this, GlyphView.LOGO, pal.onAccent),
            FrameLayout.LayoutParams(dp(20f), dp(20f)).apply { gravity = Gravity.CENTER },
        )
        row.addView(mark, LinearLayout.LayoutParams(dp(38f), dp(38f)))

        val ready = imeEnabled() && imeSelected()
        val names = vl().apply {
            setPadding(dp(11f), 0, dp(8f), 0)
            gravity = Gravity.CENTER_VERTICAL
        }
        names.addView(display("HackKeys", 20f, pal.text, bold = true).apply { letterSpacing = -0.01f })
        val sub = hl()
        sub.addView(dot(if (ready) pal.accent else warn, 5f))
        sub.addView(
            micro(
                if (ready) s("HAZIR · v$appVersion", "READY · v$appVersion")
                else s("KURULUM · v$appVersion", "SETUP · v$appVersion"),
                if (ready) pal.muted else warn,
                7.5f,
            ).apply { setPadding(dp(6f), 0, 0, 0) },
        )
        names.addView(sub)
        row.addView(names, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        row.addView(
            langButton(),
            LinearLayout.LayoutParams(dp(44f), dp(38f)).apply { rightMargin = dp(8f) },
        )
        row.addView(modeButton(), LinearLayout.LayoutParams(dp(44f), dp(38f)))
        return row
    }

    private fun langButton(): FrameLayout {
        val box = FrameLayout(this)
        box.background = pressable(0x00000000, 12f, Themes.alpha(pal.text, 14), pal.line)
        box.addView(
            tv(if (isTr) "TR" else "EN", 10f, pal.text, mono = true, bold = true, gravity = Gravity.CENTER),
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER
            },
        )
        box.buttonRole(s("Dili değiştir: şu an Türkçe", "Switch language: English now"))
        box.pressFeedback()
        box.setOnClickListener {
            prefs.uiLang = if (isTr) "en" else "tr"
            refresh(keepScroll = true, fade = true)
        }
        return box
    }

    private fun modeButton(): FrameLayout {
        val mode = prefs.appMode
        val box = FrameLayout(this)
        box.background = pressable(0x00000000, 12f, Themes.alpha(pal.text, 14), pal.line)
        val icon = ModeIconView(
            this,
            sun = mode == "light",
            tint = pal.text,
            auto = mode == "auto",
        )
        box.addView(
            icon,
            FrameLayout.LayoutParams(dp(20f), dp(20f)).apply { gravity = Gravity.CENTER },
        )
        box.buttonRole(s("Uygulama teması: ${modeName(mode)}", "App theme: ${modeName(mode)}"))
        box.pressFeedback()
        box.setOnClickListener {
            val next = when (prefs.appMode) {
                "auto" -> "light"
                "light" -> "dark"
                else -> "auto"
            }
            prefs.appMode = next
            toast(s("Uygulama teması: ${modeName(next)}", "App theme: ${modeName(next)}"))
            refresh(keepScroll = true, fade = true)
        }
        return box
    }

    private fun modeName(mode: String): String = when (mode) {
        "light" -> s("açık", "light")
        "dark" -> s("koyu", "dark")
        else -> s("otomatik", "automatic")
    }

    private fun tabTitles(): List<String> = listOf(
        s("KUR", "SETUP"),
        s("GÖRÜNÜM", "STYLE"),
        s("AYARLAR", "SETTINGS"),
    )

    // ------------------------------------------------------------------ sheets

    private fun showSheet(
        title: String,
        body: View,
        fraction: Float = 0.82f,
        subtitle: String? = null,
    ) {
        val slide = !sheetOpen
        if (slide) sheetReturnFocus = currentFocus
        for (i in 0 until root.childCount) {
            val child = root.getChildAt(i)
            if (child !== sheet && child !== sheetScrim) {
                if (child !in sheetBackgroundAccessibility) sheetBackgroundAccessibility[child] = child.importantForAccessibility
                child.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                if (child is ViewGroup) {
                    if (child !in sheetBackgroundFocus) sheetBackgroundFocus[child] = child.descendantFocusability
                    child.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                }
            }
        }
        sheet.removeAllViews()
        (sheet.layoutParams as FrameLayout.LayoutParams).apply {
            height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
        sheet.requestLayout()
        val cap = maxOf((resources.displayMetrics.heightPixels * fraction).toInt(), dp(180f))
        val bodyCap = maxOf(cap - dp(112f), dp(96f))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = topRounded(pal.surface, 28f, pal.line)
            setPadding(dp(20f), dp(10f), dp(20f), dp(20f))
        }
        panel.addView(
            View(this).apply { background = rounded(Themes.alpha(pal.muted, 110), 2f) },
            LinearLayout.LayoutParams(dp(38f), dp(4f)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(16f)
            },
        )

        val head = hl()
        val titleView = display(title, 24f, pal.text, bold = true)
        head.addView(titleView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val close = FrameLayout(this).apply {
            background = pressable(pal.raised, 12f, Themes.alpha(pal.text, 16), pal.line)
            buttonRole(s("Kapat", "Close"))
            pressFeedback(0.94f)
            setOnClickListener { closeSheet() }
        }
        close.addView(
            GlyphView(this, GlyphView.CLOSE, pal.muted),
            FrameLayout.LayoutParams(dp(15f), dp(15f)).apply { gravity = Gravity.CENTER },
        )
        head.addView(close, LinearLayout.LayoutParams(dp(40f), dp(40f)))
        panel.addView(head)

        if (subtitle != null) {
            panel.addView(space(6f))
            panel.addView(tv(subtitle, 11.5f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        }
        panel.addView(space(14f))

        val sv = CappedScrollView(this).apply {
            isFillViewport = false
            maxHeightPx = bodyCap
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        sv.addView(
            body,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        panel.addView(
            sv,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        sheet.addView(
            panel,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )

        sheetScrim.animate().cancel()
        sheet.animate().cancel()
        sheetScrim.visibility = View.VISIBLE
        sheet.visibility = View.VISIBLE
        sheetOpen = true
        if (android.os.Build.VERSION.SDK_INT >= 28) sheet.accessibilityPaneTitle = title
        close.requestFocus()
        if (android.os.Build.VERSION.SDK_INT < 28) titleView.announceForAccessibility(title)
        if (slide) {
            sheetScrim.alpha = 0f
            sheetScrim.animate().alpha(1f).setDuration(Motion.ms(190)).start()
            sheet.translationY = dpf(760f)
            sheet.animate().translationY(0f).setDuration(Motion.ms(320))
                .setInterpolator(Motion.DRAWER).start()
        } else {
            sheetScrim.alpha = 1f
            sheet.translationY = 0f
        }
        body.fadeRise(8f, 200)
    }

    private fun closeSheet() {
        if (!sheetOpen) return
        sheetOpen = false
        sheetBackgroundFocus.forEach { (view, mode) -> view.descendantFocusability = mode }
        sheetBackgroundFocus.clear()
        sheetBackgroundAccessibility.forEach { (view, mode) -> view.importantForAccessibility = mode }
        sheetBackgroundAccessibility.clear()
        sheetReturnFocus?.takeIf { it.isAttachedToWindow }?.requestFocus()
        sheetReturnFocus = null
        sheet.animate().cancel()
        sheetScrim.animate().cancel()
        sheetScrim.animate().alpha(0f).setDuration(Motion.ms(160)).withEndAction {
            sheetScrim.visibility = View.GONE
        }.start()
        sheet.animate().translationY(maxOf(sheet.height.toFloat(), dpf(480f)))
            .setDuration(Motion.ms(220)).setInterpolator(Motion.DRAWER)
            .withEndAction { sheet.visibility = View.GONE }.start()
    }

    private fun sheetButton(
        label: String,
        danger: Boolean = false,
        ghost: Boolean = false,
        onClick: () -> Unit,
    ): View {
        val tint = if (danger) this.danger else pal.accent
        val b = tv(
            label, 12f,
            when {
                ghost -> pal.text
                danger -> if (pal.light) 0xFFFFFFFF.toInt() else 0xFF1B0A06.toInt()
                else -> pal.onAccent
            },
            mono = true, bold = true, gravity = Gravity.CENTER,
        )
        b.setPadding(dp(14f), dp(14f), dp(14f), dp(14f))
        b.background = when {
            ghost -> pressable(0x00000000, 14f, Themes.alpha(pal.text, 10), pal.line)
            else -> pressable(tint, 14f, Themes.blend(tint, pal.text, 0.16f))
        }
        b.minHeight = dp(50f)
        b.buttonRole(label)
        b.pressFeedback()
        b.setOnClickListener { onClick() }
        return b
    }

    private fun sheetField(hint: String, mono: Boolean = true): EditText = EditText(this).apply {
        this.hint = hint
        contentDescription = hint
        isSaveEnabled = false
        imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        setHintTextColor(Themes.alpha(pal.muted, 225))
        setTextColor(pal.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        if (mono) typeface = Typeface.MONOSPACE
        isSingleLine = true
        background = rounded(pal.raised, 12f, pal.line, 1f)
        setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
    }

    private fun confirm(
        title: String,
        body: String,
        actionLabel: String,
        destructive: Boolean = false,
        onConfirm: () -> Unit,
    ) {
        val col = vl()
        col.addView(tv(body, 12.5f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        col.addView(space(18f))
        col.addView(sheetButton(actionLabel, danger = destructive) {
            closeSheet()
            onConfirm()
        })
        col.addView(space(8f))
        col.addView(sheetButton(s("Vazgeç", "Cancel"), ghost = true) { closeSheet() })
        showSheet(title, col, 0.44f)
    }

    // ------------------------------------------------------------------ shared pieces

    private fun panel(radius: Float, fill: Int = pal.surface, stroke: Int = pal.line): LinearLayout = vl().apply {
        background = rounded(fill, radius, stroke, 1f)
        setPadding(dp(17f), dp(16f), dp(17f), dp(16f))
    }

    private fun pageIntro(index: String, eyebrow: String, title: String, sub: String): View {
        val col = vl()
        val row = hl()
        row.addView(micro(index, pal.accent, 10f))
        row.addView(
            View(this).apply { setBackgroundColor(Themes.alpha(pal.line, 235)) },
            LinearLayout.LayoutParams(dp(26f), dp(1f)).apply { leftMargin = dp(9f); rightMargin = dp(9f) },
        )
        row.addView(micro(eyebrow, pal.muted, 10f))
        col.addView(row)
        col.addView(space(13f))
        col.addView(display(title, 33f, pal.text))
        col.addView(space(8f))
        col.addView(tv(sub, 13f, pal.muted).apply { setLineSpacing(dpf(3f), 1f) })
        return col
    }

    private fun sectionHeader(title: String, note: String? = null): View {
        val row = hl()
        row.addView(micro(title, pal.muted, 9f))
        if (note != null) {
            row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            row.addView(micro(note, Themes.alpha(pal.muted, 215), 8.5f))
        }
        return row
    }

    private fun dot(color: Int, size: Float): View = View(this).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
        layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
    }

    private fun iconBadge(glyph: Int, tint: Int, bg: Int, size: Float, radius: Float = 12f): FrameLayout {
        val box = FrameLayout(this)
        box.background = rounded(bg, radius)
        box.addView(
            GlyphView(this, glyph, tint),
            FrameLayout.LayoutParams(dp(size * 0.5f), dp(size * 0.5f)).apply { gravity = Gravity.CENTER },
        )
        return box
    }

    private fun steelButton(glyph: Int, label: String, onClick: () -> Unit): View {
        val box = FrameLayout(this)
        box.background = pressable(pal.raised, 13f, Themes.blend(pal.raised, pal.accent, 0.15f), pal.line)
        box.addView(
            GlyphView(this, glyph, pal.text),
            FrameLayout.LayoutParams(dp(17f), dp(17f)).apply { gravity = Gravity.CENTER },
        )
        box.buttonRole(label)
        box.pressFeedback(0.94f)
        box.setOnClickListener { onClick() }
        return box
    }

    private fun hairline(start: Float = 0f): View = View(this).apply {
        setBackgroundColor(Themes.alpha(pal.line, 220))
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)).apply {
            leftMargin = dp(start)
        }
    }

    private fun space(h: Float): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(h))
    }

    private fun topRounded(fill: Int, radius: Float, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            val r = dpf(radius)
            cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
            if (stroke != 0) setStroke(dp(1f).coerceAtLeast(1), stroke)
        }

    private fun footer(): View {
        val col = vl()
        col.gravity = Gravity.CENTER_HORIZONTAL
        col.addView(micro("HACKKEYS $appVersion", pal.muted, 8.5f).apply { letterSpacing = 0.2f })
        col.addView(space(4f))
        col.addView(micro(s("MIT · YEREL · REKLAMSIZ", "MIT · LOCAL · NO ADS"), Themes.alpha(pal.muted, 210), 8f))
        return col
    }

    // ------------------------------------------------------------------ system glue

    private fun showKeyboard(v: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun bringTestFieldIntoView() {
        val field = testField ?: return
        if (!::scroll.isInitialized || scroll.height == 0) return
        val fieldLoc = IntArray(2)
        val scrollLoc = IntArray(2)
        field.getLocationInWindow(fieldLoc)
        scroll.getLocationInWindow(scrollLoc)
        val visibleTop = scrollLoc[1] + scroll.paddingTop
        val target = scroll.scrollY + (fieldLoc[1] - visibleTop) - dp(86f)
        scroll.smoothScrollTo(0, target.coerceAtLeast(0))
    }

    private fun focusPlayground() {
        val f = testField ?: return
        f.requestFocus()
        f.post { showKeyboard(f) }
        f.postDelayed({ bringTestFieldIntoView() }, 260)
    }

    private fun updateStats() {
        val chars = draft.length
        val words = if (draft.isBlank()) 0 else draft.trim().split(Regex("\\s+")).size
        stats?.text = s("$chars karakter · $words kelime", "$chars chars · $words words")
    }

    private fun imeEnabled(): Boolean {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        return imm.enabledInputMethodList.any { it.packageName == packageName }
    }

    private fun imeSelected(): Boolean {
        val cur = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        return cur != null && cur.startsWith(packageName)
    }

    private fun micGranted(): Boolean =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun applySecureScreen() {
        if (prefs.secureScreen) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun applySystemBars() {
        window.statusBarColor = pal.bg
        window.navigationBarColor = pal.bg
        if (Build.VERSION.SDK_INT >= 30) {
            val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(if (pal.light) mask else 0, mask)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                if (pal.light) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR else 0
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private companion object {
        const val RC_BACKUP = 11
        const val RC_RESTORE = 12
        const val RC_BACKUP_ENC = 13
    }

    // ------------------------------------------------------------------ page 1 · setup

    private fun pageSetup() {
        content.addView(
            pageIntro(
                "01", s("KURULUM", "SETUP"),
                s("Klavyeni hazırla.", "Set up your keyboard."),
                s(
                    "İki zorunlu adım, tek isteğe bağlı izin. Hesap, sunucu ve reklam yok.",
                    "Two required steps, one optional permission. No account, server or ads.",
                ),
            ),
        )
        content.addView(space(20f))
        content.addView(statusHero())
        content.addView(space(24f))
        content.addView(stepsCard())
        content.addView(space(26f))
        content.addView(playground())
        content.addView(space(28f))
        content.addView(toolsRow())
        content.addView(space(28f))
        content.addView(gestureGrid())
        content.addView(space(30f))
        content.addView(footer())
    }

    private fun statusHero(): View {
        val enabled = imeEnabled()
        val selected = imeSelected()
        val done = (if (enabled) 1 else 0) + (if (selected) 1 else 0)
        val ready = done == 2

        val card = vl()
        card.background = rounded(heroBg, 26f)
        card.setPadding(dp(18f), dp(17f), dp(18f), dp(18f))

        val top = hl()
        top.addView(dot(if (ready) heroAccent else warn, 6f))
        top.addView(
            micro("DURUM", heroMuted, 8.5f).apply { setPadding(dp(7f), 0, 0, 0) },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        top.addView(micro("v$appVersion", heroMuted, 8.5f))
        card.addView(top)
        card.addView(space(16f))

        card.addView(
            display(
                when {
                    ready -> s("Klavye hazır.", "Keyboard ready.")
                    enabled -> s("Son adım: seç.", "One step left.")
                    else -> s("Kurulumu tamamla.", "Finish setup.")
                },
                27f, heroInk, bold = true,
            ),
        )
        card.addView(space(6f))
        card.addView(
            tv(
                when {
                    ready -> s(
                        "HackKeys etkin ve seçili. Aşağıdaki terminalde hemen dene.",
                        "HackKeys is on and selected. Try it in the terminal below.",
                    )
                    enabled -> s(
                        "Klavye sistemde etkin; şimdi varsayılan olarak seç.",
                        "The keyboard is enabled; now pick it as the default.",
                    )
                    else -> s(
                        "Sistem ayarlarından HackKeys'i etkinleştir, sonra buraya dön.",
                        "Enable HackKeys in system settings, then come back here.",
                    )
                },
                11.5f, heroMuted,
            ).apply { setLineSpacing(dpf(3f), 1f) },
        )
        card.addView(space(18f))

        val progress = StepProgressView(this, Themes.alpha(heroInk, 22), heroAccent)
        card.addView(
            progress,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(26f)),
        )
        card.addView(space(10f))

        val checks = hl()
        checks.addView(
            heroStat(s("ETKİN", "ENABLED"), enabled),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(4f) },
        )
        checks.addView(
            heroStat(s("VARSAYILAN", "DEFAULT"), selected),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(4f) },
        )
        card.addView(checks)
        card.addView(space(16f))

        val cta = hl()
        cta.gravity = Gravity.CENTER
        cta.background = pressable(heroAccent, 14f, Themes.blend(heroAccent, heroInk, 0.16f))
        cta.setPadding(dp(16f), dp(14f), dp(14f), dp(14f))
        val onHero = if (Themes.luminance(heroAccent) > 0.55f) 0xFF0B0D10.toInt() else 0xFFFFFFFF.toInt()
        cta.addView(tv(
            when {
                ready -> s("Deneme alanına git", "Go to playground")
                enabled -> s("Klavyeyi seç", "Select keyboard")
                else -> s("Etkinleştir", "Enable")
            },
            12f, onHero, mono = true, bold = true,
        ), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        cta.addView(
            GlyphView(this, GlyphView.ARROW, onHero),
            LinearLayout.LayoutParams(dp(16f), dp(16f)),
        )
        cta.minimumHeight = dp(50f)
        cta.buttonRole(cta.getChildAt(0).let { (it as TextView).text.toString() })
        cta.pressFeedback()
        cta.setOnClickListener {
            when {
                !enabled -> startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                !selected -> {
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                }
                else -> focusPlayground()
            }
        }
        card.addView(cta)
        progress.show(done, 2)

        return card
    }

    private fun heroStat(label: String, on: Boolean): View {
        val row = hl()
        row.background = rounded(Themes.alpha(heroInk, 12), 11f)
        row.setPadding(dp(9f), dp(8f), dp(9f), dp(8f))
        row.addView(
            GlyphView(this, if (on) GlyphView.CHECK else GlyphView.MINUS, if (on) heroAccent else heroMuted),
            LinearLayout.LayoutParams(dp(13f), dp(13f)),
        )
        row.addView(
            tv(label, 8.5f, if (on) heroInk else heroMuted, mono = true, bold = true)
                .apply { letterSpacing = 0.08f; setPadding(dp(6f), 0, 0, 0) },
        )
        return row
    }

    private fun stepsCard(): View {
        val enabled = imeEnabled()
        val selected = imeSelected()
        val mic = micGranted()
        val done = (if (enabled) 1 else 0) + (if (selected) 1 else 0)

        val card = panel(24f)
        val head = hl()
        head.addView(micro(s("ADIMLAR", "STEPS"), pal.muted, 9f))
        head.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        head.addView(statusChip("$done/2", done == 2))
        card.addView(head)
        card.addView(space(4f))

        card.addView(stepRow(
            1, s("Klavyeyi etkinleştir", "Enable the keyboard"),
            s("Sistem ayarlarında HackKeys'i aç.", "Turn HackKeys on in system settings."),
            enabled, if (enabled) s("TAMAM", "DONE") else s("AÇ", "OPEN"),
        ) { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
        card.addView(hairline(45f))
        card.addView(stepRow(
            2, s("HackKeys'i seç", "Select HackKeys"),
            s("Aktif klavye olarak HackKeys'i seç.", "Pick HackKeys as the active keyboard."),
            selected, if (selected) s("TAMAM", "DONE") else s("SEÇ", "PICK"),
        ) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        card.addView(hairline(45f))
        card.addView(stepRow(
            3, s("Mikrofon izni", "Microphone"),
            s("Sesle yazma için isteğe bağlı.", "Optional, for voice typing."),
            mic, if (mic) s("AÇIK", "ON") else s("İZİN", "ALLOW"), optional = true,
        ) {
            if (!mic) requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
            else toast(s("Mikrofon izni zaten açık", "Microphone permission is already granted"))
        })
        return card
    }

    private fun stepRow(
        index: Int,
        title: String,
        desc: String,
        done: Boolean,
        action: String,
        optional: Boolean = false,
        onClick: () -> Unit,
    ): View {
        val row = hl()
        row.setPadding(0, dp(13f), 0, dp(13f))
        row.minimumHeight = dp(58f)
        row.buttonRole("$title. $desc. $action")
        row.isFocusable = true
        row.setOnClickListener { onClick() }

        val badge = FrameLayout(this)
        badge.background = if (done)
            rounded(Themes.alpha(pal.accent, 16), 10f, Themes.alpha(pal.accent, 80), 1f)
        else
            rounded(pal.raised, 10f, pal.line, 1f)
        if (done) {
            badge.addView(
                GlyphView(this, GlyphView.CHECK, pal.accent),
                FrameLayout.LayoutParams(dp(15f), dp(15f)).apply { gravity = Gravity.CENTER },
            )
        } else {
            badge.addView(
                tv(index.toString(), 11f, pal.muted, mono = true, bold = true, gravity = Gravity.CENTER),
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
        }
        row.addView(badge, LinearLayout.LayoutParams(dp(32f), dp(32f)).apply { rightMargin = dp(12f) })

        val texts = vl()
        val titleRow = hl()
        titleRow.addView(tv(title, 13.5f, pal.text, bold = true))
        if (optional) {
            titleRow.addView(
                tv(s("İSTEĞE BAĞLI", "OPTIONAL"), 7f, pal.muted, mono = true, bold = true).apply {
                    letterSpacing = 0.1f
                    setPadding(dp(7f), dp(2f), dp(7f), dp(2f))
                    background = rounded(pal.raised, 20f, pal.line, 1f)
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { leftMargin = dp(7f) },
            )
        }
        texts.addView(titleRow)
        texts.addView(tv(desc, 10.5f, pal.muted))
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        if (done) {
            row.addView(micro(action, pal.muted, 8.5f))
        } else {
            val act = tv(action, 9f, pal.onAccent, mono = true, bold = true, gravity = Gravity.CENTER)
            act.background = rounded(pal.accent, 9f)
            act.setPadding(dp(9f), dp(7f), dp(9f), dp(7f))
            row.addView(act)
        }
        return row
    }

    private fun statusChip(text: String, good: Boolean): TextView = tv(
        text, 9f, if (good) pal.accent else pal.muted, mono = true, bold = true, gravity = Gravity.CENTER,
    ).apply {
        background = rounded(
            if (good) Themes.alpha(pal.accent, 15) else pal.raised,
            20f, if (good) Themes.alpha(pal.accent, 60) else pal.line, 1f,
        )
        setPadding(dp(9f), dp(3f), dp(9f), dp(3f))
    }

    private fun playground(): View {
        val card = vl()
        card.background = rounded(termBg, 26f, termLine, 1f)

        val bar = hl()
        bar.setPadding(dp(16f), dp(13f), dp(14f), dp(11f))
        val red = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xFFFF5F57.toInt())
            }
        }
        val yellow = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xFFFEBC2E.toInt())
            }
        }
        val green = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xFF28C840.toInt())
            }
        }
        bar.addView(red, LinearLayout.LayoutParams(dp(8f), dp(8f)))
        bar.addView(yellow, LinearLayout.LayoutParams(dp(8f), dp(8f)).apply { leftMargin = dp(5f) })
        bar.addView(green, LinearLayout.LayoutParams(dp(8f), dp(8f)).apply { leftMargin = dp(5f) })
        bar.addView(
            micro(s("HACKKEYS — DENEME", "HACKKEYS — PLAYGROUND"), termMuted, 8f)
                .apply { setPadding(dp(12f), 0, 0, 0) },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        stats = tv("", 8.5f, termAccent, mono = true, bold = true)
        bar.addView(stats)
        card.addView(bar)

        card.addView(View(this).apply { setBackgroundColor(termLine) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))

        val field = EditText(this).apply {
            hint = s("❯ komut yaz…", "❯ type a command…")
            setHintTextColor(termMuted)
            setTextColor(termText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.MONOSPACE
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            gravity = Gravity.TOP or Gravity.START
            minLines = 4
            setPadding(dp(16f), dp(14f), dp(16f), dp(8f))
            background = null
            isSingleLine = false
        }
        if (draft.isNotEmpty()) {
            field.setText(draft)
            field.setSelection(draft.length)
        }
        testField = field
        updateStats()
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun afterTextChanged(e: Editable?) {
                draft = e?.toString().orEmpty()
                updateStats()
            }
        })
        field.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                testField = field
                field.post { showKeyboard(field) }
                field.postDelayed({ bringTestFieldIntoView() }, 260)
            }
        }
        card.addView(field, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(126f)))

        card.addView(View(this).apply { setBackgroundColor(termLine) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))

        val foot = hl()
        foot.setPadding(dp(16f), dp(11f), dp(12f), dp(12f))
        foot.addView(
            tv(
                s("İpucu: boşlukta kaydır → imleç", "Tip: drag on space → cursor"),
                9.5f, termMuted,
            ),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        val open = tv(s("KLAVYEYİ AÇ", "OPEN KEYBOARD"), 8.5f, termAccent, mono = true, bold = true, gravity = Gravity.CENTER)
        open.background = pressable(Themes.alpha(termAccent, 16), 9f, Themes.alpha(termAccent, 34), Themes.alpha(termAccent, 65))
        open.setPadding(dp(10f), dp(7f), dp(10f), dp(7f))
        open.buttonRole(open.text.toString())
        open.pressFeedback()
        open.setOnClickListener { focusPlayground() }
        foot.addView(open)
        card.addView(foot)
        return card
    }

    private fun toolsRow(): View {
        val col = vl()
        col.addView(sectionHeader(s("ARAÇLAR", "TOOLS"), s("hızlı erişim", "quick access")))
        col.addView(space(9f))
        val row = hl()
        val clips = ClipboardStore(this, prefs).all().size
        val snips = SnippetStore(this).items.size
        row.addView(
            toolTile(
                GlyphView.CLIPBOARD, s("Pano", "Clipboard"),
                if (clips == 0) s("boş", "empty") else s("$clips kayıt", "$clips items"),
            ) { openClipboardSheet() },
            LinearLayout.LayoutParams(0, dp(102f), 1f).apply { rightMargin = dp(4f) },
        )
        row.addView(
            toolTile(
                GlyphView.CODE, s("Kısayollar", "Snippets"),
                if (snips == 0) s("boş", "empty") else s("$snips kayıt", "$snips items"),
            ) { openSnippetsSheet() },
            LinearLayout.LayoutParams(0, dp(102f), 1f).apply { leftMargin = dp(4f); rightMargin = dp(4f) },
        )
        row.addView(
            toolTile(GlyphView.ARCHIVE, s("Yedek", "Backup"), "JSON") { openBackupSheet() },
            LinearLayout.LayoutParams(0, dp(102f), 1f).apply { leftMargin = dp(4f) },
        )
        col.addView(row)
        col.addView(space(8f))
        col.addView(steelButton(GlyphView.CODE, s("Çevrimdışı araçları aç", "Open offline tools")) {
            startActivity(Intent(this, ToolsActivity::class.java))
        })
        return col
    }

    private fun toolTile(glyph: Int, title: String, sub: String, onClick: () -> Unit): View {
        val tile = vl()
        tile.background = pressable(pal.surface, 18f, Themes.blend(pal.surface, pal.accent, 0.07f), pal.line)
        tile.setPadding(dp(12f), dp(12f), dp(12f), dp(12f))
        tile.addView(
            iconBadge(glyph, pal.accent, Themes.alpha(pal.accent, 13), 32f, 10f),
            LinearLayout.LayoutParams(dp(32f), dp(32f)),
        )
        tile.addView(space(11f))
        tile.addView(tv(title, 11.5f, pal.text, bold = true))
        tile.addView(tv(sub, 9f, pal.muted, mono = true))
        tile.buttonRole("$title, $sub")
        tile.pressFeedback()
        tile.setOnClickListener { onClick() }
        return tile
    }

    private fun gestureGrid(): View {
        val col = vl()
        col.addView(sectionHeader(s("JESTLER", "GESTURES"), s("klavyede", "on the keyboard")))
        col.addView(space(9f))
        val tips = if (isTr) listOf(
            Triple("␣", "Boşluk + kaydır", "İmleci harf harf gezdir"),
            Triple("⌫", "Sil + sola kaydır", "Son kelimeyi sil"),
            Triple("á", "Tuşu basılı tut", "Aksan ve alternatifler"),
            Triple("FN", "FN katmanı", "F1–F12, oklar, Ctrl"),
        ) else listOf(
            Triple("␣", "Drag on space", "Walk the cursor by letter"),
            Triple("⌫", "Swipe delete left", "Delete the last word"),
            Triple("á", "Hold a key", "Accents and alternates"),
            Triple("FN", "FN layer", "F1–F12, arrows, Ctrl"),
        )
        for (pair in tips.chunked(2)) {
            val row = hl()
            for ((i, tip) in pair.withIndex()) {
                val cell = vl()
                cell.background = rounded(pal.surface, 18f, pal.line, 1f)
                cell.setPadding(dp(12f), dp(12f), dp(12f), dp(12f))
                val top = hl()
                val cap = tv(tip.first, 11.5f, pal.accent, mono = true, bold = true, gravity = Gravity.CENTER)
                cap.background = rounded(Themes.alpha(pal.accent, 13), 8f, Themes.alpha(pal.accent, 45), 1f)
                cap.setPadding(dp(8f), dp(5f), dp(8f), dp(5f))
                cap.minimumWidth = dp(34f)
                top.addView(
                    cap,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ).apply { rightMargin = dp(8f) },
                )
                top.addView(
                    tv(tip.second, 11.5f, pal.text, bold = true),
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                )
                cell.addView(top)
                cell.addView(space(6f))
                cell.addView(tv(tip.third, 10.5f, pal.muted))
                val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(if (i == 0) 0 else dp(4f), 0, if (i == 0) dp(4f) else 0, 0)
                row.addView(cell, lp)
            }
            col.addView(row)
            col.addView(space(8f))
        }
        return col
    }

    // ------------------------------------------------------------------ page 2 · style

    private fun pageLook() {
        content.addView(
            pageIntro(
                "02", s("GÖRÜNÜM", "STYLE"),
                s("Stilini seç.", "Pick your style."),
                s(
                    "Tema, vurgu ve tuş ölçüsü klavyeye anında uygulanır.",
                    "Theme, accent and key size apply to the keyboard instantly.",
                ),
            ),
        )
        content.addView(space(20f))
        content.addView(livePreview())
        content.addView(space(24f))
        content.addView(sectionHeader(s("DÜZEN", "LAYOUT"), s("anında", "instant")))
        content.addView(space(9f))
        content.addView(layoutPicker())
        content.addView(space(24f))
        content.addView(sectionHeader(s("TEMALAR", "THEMES"), "8"))
        content.addView(space(9f))
        content.addView(themeGrid())
        content.addView(space(24f))
        content.addView(sectionHeader(s("KLAVYE VURGUSU", "KEYBOARD ACCENT"), s("isteğe bağlı", "optional")))
        content.addView(space(9f))
        content.addView(accentGrid())
        content.addView(space(24f))
        content.addView(keyHeightCard())
        content.addView(space(16f))
        content.addView(hintCard(s(
            "Değişiklikler klavyeye anında uygulanır; buradaki önizleme gerçek tuşları gösterir.",
            "Changes apply to the keyboard instantly; this preview reflects the real keys.",
        )))
        content.addView(space(26f))
        content.addView(footer())
    }

    private fun livePreview(): View {
        val kb = prefs.palette()
        val card = vl()
        card.background = rounded(kb.surface, 24f, kb.line, 1f)
        card.setPadding(dp(14f), dp(14f), dp(14f), dp(13f))

        val head = hl()
        head.addView(micro(s("CANLI ÖNİZLEME", "LIVE PREVIEW"), kb.muted, 8.5f))
        head.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        head.addView(micro(kb.name.uppercase(), kb.accent, 8.5f))
        card.addView(head)
        card.addView(space(12f))

        card.addView(
            MiniKeyboardView(this).apply {
                palette = kb
                labels = true
            },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(116f)),
        )
        card.addView(space(11f))

        val foot = hl()
        foot.addView(
            micro(if (prefs.layout == "trq") s("TÜRKÇE Q", "TURKISH Q") else "QWERTY", kb.muted, 8.5f),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        previewHeight = micro("${prefs.keyHeight} dp", kb.accent, 8.5f)
        foot.addView(previewHeight)
        card.addView(foot)
        return card
    }

    private fun layoutPicker(): View {
        val col = vl()
        val options = listOf(
            Triple("qwerty", "QWERTY", s("İngilizce dizilim", "English layout")),
            Triple("trq", s("TÜRKÇE Q", "TURKISH Q"), s("ğ ü ş ç ı", "ğ ü ş ç ı")),
            Triple("dvorak", "DVORAK", s("Dvorak dizilimi", "Dvorak layout")),
            Triple("workman", "WORKMAN", s("Workman dizilimi", "Workman layout")),
        )
        for (pair in options.chunked(2)) {
            val row = hl()
            for ((i, item) in pair.withIndex()) {
                val id = item.first
                val name = item.second
                val sub = item.third
                val selected = prefs.layout == id
                val cell = vl()
                cell.setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
                cell.background = if (selected)
                    rounded(Themes.alpha(pal.accent, 13), 16f, Themes.alpha(pal.accent, 130), 1f)
                else rounded(pal.surface, 16f, pal.line, 1f)
                val titleRow = hl()
                titleRow.addView(
                    tv(name, 12.5f, if (selected) pal.accent else pal.text, mono = true, bold = true),
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                )
                if (selected) {
                    titleRow.addView(
                        GlyphView(this, GlyphView.CHECK, pal.accent),
                        LinearLayout.LayoutParams(dp(15f), dp(15f)),
                    )
                }
                cell.addView(titleRow)
                cell.addView(space(3f))
                cell.addView(tv(sub, 10f, pal.muted))
                cell.isFocusable = true
                cell.isSelected = selected
                cell.buttonRole(name)
                cell.pressFeedback(0.98f)
                cell.setOnClickListener {
                    if (prefs.layout != id) {
                        prefs.layout = id
                        it.selectionPop()
                        refresh(keepScroll = true, fade = true)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(if (i == 0) 0 else dp(4f), 0, if (i == 0) dp(4f) else 0, 0)
                row.addView(cell, lp)
            }
            col.addView(row)
            col.addView(space(8f))
        }
        return col
    }

    private fun themeGrid(): View {
        val col = vl()
        for (pair in Themes.all.chunked(2)) {
            val row = hl()
            for ((i, theme) in pair.withIndex()) {
                val selected = theme.id == prefs.theme
                val cell = vl()
                cell.setPadding(dp(8f), dp(8f), dp(8f), dp(10f))
                cell.background = if (selected)
                    rounded(Themes.alpha(pal.accent, 12), 20f, Themes.alpha(pal.accent, 170), 1.5f)
                else rounded(pal.surface, 20f, pal.line, 1f)

                val preview = FrameLayout(this)
                preview.addView(
                    MiniKeyboardView(this).apply { palette = theme },
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60f)),
                )
                if (selected) {
                    val badge = FrameLayout(this)
                    badge.background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(pal.accent)
                    }
                    badge.addView(
                        GlyphView(
                            this, GlyphView.CHECK,
                            if (Themes.luminance(pal.accent) > 0.55f) 0xFF0B0D10.toInt() else 0xFFFFFFFF.toInt(),
                        ),
                        FrameLayout.LayoutParams(dp(10f), dp(10f)).apply { gravity = Gravity.CENTER },
                    )
                    preview.addView(
                        badge,
                        FrameLayout.LayoutParams(dp(18f), dp(18f)).apply {
                            gravity = Gravity.TOP or Gravity.END
                            topMargin = dp(4f)
                            rightMargin = dp(4f)
                        },
                    )
                }
                cell.addView(
                    preview,
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60f)),
                )
                cell.addView(space(8f))
                val nameRow = hl()
                nameRow.addView(
                    tv(theme.name, 10.5f, if (selected) pal.accent else pal.text, mono = true, bold = selected),
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
                )
                val swatch = View(this)
                swatch.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(theme.accent)
                }
                nameRow.addView(swatch, LinearLayout.LayoutParams(dp(8f), dp(8f)))
                cell.addView(nameRow)

                cell.isFocusable = true
                cell.isSelected = selected
                cell.buttonRole(s("${theme.name} teması", "${theme.name} theme"))
                cell.pressFeedback(0.98f)
                cell.setOnClickListener {
                    if (prefs.theme != theme.id) {
                        prefs.theme = theme.id
                        prefs.accent = ""
                        it.selectionPop()
                        refresh(keepScroll = true, fade = true)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(if (i == 0) 0 else dp(4f), 0, if (i == 0) dp(4f) else 0, dp(8f))
                row.addView(cell, lp)
            }
            col.addView(row)
        }
        return col
    }

    private fun accentGrid(): View {
        val col = vl()
        val colors = listOf("", "#C8FF5E", "#6EE7F9", "#FF8A65", "#FFB000", "#FF6B9A", "#B39DFF", "#FFFFFF")
        for (group in colors.chunked(4)) {
            val row = hl()
            for (c in group) {
                val dotColor = if (c.isEmpty()) prefs.palette().accent else Color.parseColor(c)
                val selected = prefs.accent == c
                val cell = FrameLayout(this)
                cell.buttonRole(if (c.isEmpty()) s("Varsayılan vurgu", "Default accent") else s("Vurgu $c", "Accent $c"))
                cell.isSelected = selected
                cell.pressFeedback(0.9f)
                val disc = View(this)
                disc.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(dotColor)
                    setStroke(dp(if (selected) 2f else 1f), if (selected) pal.text else Themes.alpha(pal.line, 230))
                }
                cell.addView(
                    disc,
                    FrameLayout.LayoutParams(dp(29f), dp(29f)).apply { gravity = Gravity.CENTER },
                )
                if (selected) {
                    cell.addView(
                        GlyphView(
                            this, GlyphView.CHECK,
                            if (Themes.luminance(dotColor) > 0.55f) 0xFF0B0D10.toInt() else 0xFFFFFFFF.toInt(),
                        ),
                        FrameLayout.LayoutParams(dp(12f), dp(12f)).apply { gravity = Gravity.CENTER },
                    )
                }
                cell.setOnClickListener {
                    if (prefs.accent != c) {
                        prefs.accent = c
                        it.selectionPop()
                        refresh(keepScroll = true, fade = true)
                    }
                }
                row.addView(cell, LinearLayout.LayoutParams(0, dp(50f), 1f))
            }
            col.addView(row)
        }
        return col
    }

    private fun keyHeightCard(): View {
        val card = panel(24f)
        val head = hl()
        head.addView(micro(s("TUŞ YÜKSEKLİĞİ", "KEY HEIGHT"), pal.muted, 9f))
        head.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val value = display("${prefs.keyHeight}", 27f, pal.text, bold = true)
        head.addView(value)
        head.addView(
            micro("dp", pal.muted, 8.5f).apply { setPadding(dp(4f), dp(6f), 0, 0) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.BOTTOM
            },
        )
        card.addView(head)
        card.addView(space(10f))

        val row = hl()
        val ruler = RulerSliderView(this, pal)
        ruler.setValue(prefs.keyHeight, false)
        ruler.onValueChange = { v ->
            prefs.keyHeight = v
            value.text = v.toString()
            previewHeight?.text = "$v dp"
        }
        row.addView(
            steelButton(GlyphView.MINUS, s("Tuş yüksekliğini azalt", "Decrease key height")) {
                applyHeight(-2, ruler, value)
            },
            LinearLayout.LayoutParams(dp(44f), dp(44f)),
        )
        row.addView(
            ruler,
            LinearLayout.LayoutParams(0, dp(56f), 1f).apply {
                leftMargin = dp(8f)
                rightMargin = dp(8f)
            },
        )
        row.addView(
            steelButton(GlyphView.PLUS, s("Tuş yüksekliğini artır", "Increase key height")) {
                applyHeight(2, ruler, value)
            },
            LinearLayout.LayoutParams(dp(44f), dp(44f)),
        )
        card.addView(row)

        val range = hl()
        range.addView(micro("38", Themes.alpha(pal.muted, 210), 8f))
        range.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        range.addView(micro("76", Themes.alpha(pal.muted, 210), 8f))
        card.addView(range)
        return card
    }

    private fun applyHeight(delta: Int, ruler: RulerSliderView, value: TextView) {
        val next = (prefs.keyHeight + delta).coerceIn(38, 76)
        prefs.keyHeight = next
        ruler.setValue(next, true)
        value.text = next.toString()
        previewHeight?.text = "$next dp"
    }

    // ------------------------------------------------------------------ page 3 · settings

    private fun pageSettings() {
        content.addView(
            pageIntro(
                "03", s("AYARLAR", "SETTINGS"),
                s("İnce ayar.", "Fine tuning."),
                s(
                    "Yazma tercihleri, veri ve gizlilik tek yerde. Hepsi cihazda kalır.",
                    "Typing preferences, data and privacy in one place. All of it stays on device.",
                ),
            ),
        )
        content.addView(space(20f))
        content.addView(statusStrip())
        content.addView(space(24f))
        content.addView(settingsGroup(s("YAZMA", "TYPING"), listOf(
            ToggleSpec(
                s("Kelime önerileri", "Word suggestions"),
                s("Önek ve bigram tahmini", "Prefix and bigram prediction"),
                { prefs.suggestions }, { prefs.suggestions = it },
            ),
            ToggleSpec(
                s("Otomatik düzeltme", "Autocorrect"),
                s("Temkinli, cihaz içinde", "Cautious, on device"),
                { prefs.autocorrect }, { prefs.autocorrect = it },
            ),
            ToggleSpec(
                s("Kaydırarak yaz", "Swipe typing"),
                s("Parmak iziyle kelime çözümü", "Path-based word matching"),
                { prefs.glide }, { prefs.glide = it },
            ),
            ToggleSpec(
                s("Pano geçmişi", "Clipboard history"),
                s("Son 40 kopya, parolalar hariç", "Last 40 copies, passwords excluded"),
                { prefs.clipHistory }, { prefs.clipHistory = it },
            ),
        )))
        content.addView(space(16f))
        content.addView(settingsGroup(s("GERİ BİLDİRİM", "FEEDBACK"), listOf(
            ToggleSpec(
                s("Tuş sesi", "Key sound"),
                s("Sistem tıklama sesi", "System click sound"),
                { prefs.sound }, { prefs.sound = it },
            ),
            ToggleSpec(
                s("Titreşim", "Vibration"),
                s("Kısa dokunma geri bildirimi", "Short haptic feedback"),
                { prefs.vibrate }, { prefs.vibrate = it },
            ),
        )))
        content.addView(space(24f))
        content.addView(dataGroup())
        content.addView(space(18f))
        content.addView(privacyCard())
        content.addView(space(16f))
        content.addView(settingsGroup(s("GİZLİLİK", "PRIVACY"), listOf(
            ToggleSpec(
                s("Ekran görüntüsünü engelle", "Block screenshots"),
                s("Görüntü ve son uygulamalar önizlemesi kapalı", "Blocks screenshots and the recents preview"),
                { prefs.secureScreen }, { prefs.secureScreen = it; applySecureScreen() },
            ),
            ToggleSpec(
                s("Panoyu diske yaz", "Persist clipboard"),
                s("Kapalıyken pano yalnız bellekte tutulur", "Off keeps clipboard history in memory only"),
                { prefs.clipPersist }, { prefs.clipPersist = it; ClipboardStore(this, prefs).reload() },
            ),
        )))
        content.addView(space(16f))
        content.addView(aboutGroup())
        content.addView(space(20f))
        content.addView(resetRow())
        content.addView(space(26f))
        content.addView(footer())
    }

    private fun statusStrip(): View {
        val enabled = imeEnabled()
        val selected = imeSelected()
        val ready = enabled && selected
        val card = panel(20f)
        card.setPadding(dp(15f), dp(13f), dp(13f), dp(13f))
        val row = hl()
        row.addView(dot(if (ready) pal.accent else warn, 8f).apply {
            (layoutParams as LinearLayout.LayoutParams).rightMargin = dp(11f)
        })
        val col = vl()
        col.addView(
            tv(
                when {
                    ready -> s("Klavye etkin ve seçili", "Keyboard on and selected")
                    !enabled -> s("Klavye etkin değil", "Keyboard not enabled")
                    else -> s("Klavye seçili değil", "Keyboard not selected")
                },
                12.5f, pal.text, bold = true,
            ),
        )
        col.addView(
            tv(
                when {
                    ready -> s("Sistem ayarlarını aç", "Open system settings")
                    !enabled -> s("Etkinleştirmek için dokun", "Tap to enable")
                    else -> s("Seçmek için dokun", "Tap to select")
                },
                10f, pal.muted,
            ),
        )
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(
            tv(
                if (ready) s("AYARLAR", "SETTINGS") else s("DÜZELT", "FIX"),
                8.5f, if (ready) pal.accent else warn, mono = true, bold = true,
            ),
        )
        row.addView(
            GlyphView(this, GlyphView.CHEVRON, pal.muted),
            LinearLayout.LayoutParams(dp(14f), dp(14f)).apply { leftMargin = dp(3f) },
        )
        row.buttonRole(if (ready) s("Klavye ayarları", "Keyboard settings") else s("Klavyeyi ayarla", "Fix keyboard"))
        row.isFocusable = true
        row.setOnClickListener {
            when {
                !enabled -> startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                !selected -> {
                    val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
                }
                else -> startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }
        card.addView(row)
        return card
    }

    private class ToggleSpec(
        val title: String,
        val sub: String,
        val get: () -> Boolean,
        val set: (Boolean) -> Unit,
    )

    private fun settingsGroup(title: String, specs: List<ToggleSpec>): View {
        val card = panel(24f)
        card.addView(micro(title, pal.muted, 9f))
        card.addView(space(3f))
        for ((i, spec) in specs.withIndex()) {
            if (i > 0) card.addView(hairline())
            card.addView(toggleRow(spec))
        }
        return card
    }

    private fun toggleRow(spec: ToggleSpec): View {
        val row = hl()
        row.setPadding(0, dp(11f), 0, dp(11f))
        row.minimumHeight = dp(58f)
        val col = vl()
        col.addView(tv(spec.title, 13f, pal.text))
        col.addView(space(2f))
        col.addView(tv(spec.sub, 10.5f, pal.muted))
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val sw = HkSwitch(this).apply {
            palette = pal
            label = spec.title
            setChecked(spec.get())
            onChanged = { spec.set(it) }
        }
        row.addView(sw, LinearLayout.LayoutParams(dp(42f), dp(26f)))
        row.isFocusable = true
        row.setOnClickListener { sw.setChecked(!sw.checked, true) }
        return row
    }

    private fun dataGroup(): View {
        val card = panel(24f)
        card.addView(micro(s("VERİ", "DATA"), pal.muted, 9f))
        card.addView(space(3f))
        val clips = ClipboardStore(this, prefs).all().size
        val snips = SnippetStore(this).items.size
        card.addView(dataRow(
            GlyphView.CLIPBOARD, s("Pano", "Clipboard"),
            if (clips == 0) s("boş", "empty") else s("$clips kayıt", "$clips items"),
        ) { openClipboardSheet() })
        card.addView(hairline(41f))
        card.addView(dataRow(
            GlyphView.CODE, s("Kısayollar", "Snippets"),
            if (snips == 0) s("boş", "empty") else s("$snips kayıt", "$snips items"),
        ) { openSnippetsSheet() })
        card.addView(hairline(41f))
        card.addView(dataRow(GlyphView.CODE, s("Makrolar", "Macros"),
            s("Oluştur, düzenle, incele", "Create, edit, inspect")) { openMacrosSheet() })
        card.addView(hairline(41f))
        val remaps = prefs.keyOverrides().size
        card.addView(dataRow(GlyphView.CODE, s("Tuş eşleme", "Key remap"),
            if (remaps == 0) s("özel tuş yok", "no custom keys") else s("$remaps tuş", "$remaps keys")) {
            openKeyMapSheet()
        })
        card.addView(hairline(41f))
        card.addView(dataRow(GlyphView.CODE, s("Çevrimdışı araçlar", "Offline tools"),
            s("${dev.hackkeys.core.Tools.all.size} araç · açık giriş ve sonuç",
                "${dev.hackkeys.core.Tools.all.size} tools · explicit input and output")) {
            startActivity(Intent(this, ToolsActivity::class.java))
        })
        card.addView(hairline(41f))
        card.addView(dataRow(
            GlyphView.ARCHIVE, s("Yedekle / geri yükle", "Back up / restore"),
            s("JSON dosyası", "JSON file"),
        ) { openBackupSheet() })
        card.addView(hairline(41f))
        card.addView(dataRow(
            GlyphView.TRASH, s("Öğrenilen kelimeleri sil", "Clear learned words"),
            s("Hazır sözlük korunur", "Built-in dictionary stays"),
            destructive = true,
        ) { confirmClearLearned() })
        return card
    }

    private fun dataRow(
        glyph: Int,
        title: String,
        sub: String,
        destructive: Boolean = false,
        onClick: () -> Unit,
    ): View {
        val tint = if (destructive) danger else pal.accent
        val row = hl()
        row.setPadding(0, dp(12f), 0, dp(12f))
        row.minimumHeight = dp(58f)
        row.addView(
            iconBadge(glyph, tint, Themes.alpha(tint, 12), 34f, 10f),
            LinearLayout.LayoutParams(dp(34f), dp(34f)).apply { rightMargin = dp(11f) },
        )
        val col = vl()
        col.addView(tv(title, 12.5f, if (destructive) danger else pal.text))
        col.addView(tv(sub, 10f, pal.muted))
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(
            GlyphView(this, GlyphView.CHEVRON, Themes.alpha(pal.muted, 200)),
            LinearLayout.LayoutParams(dp(14f), dp(14f)),
        )
        row.buttonRole(title)
        row.pressFeedback(0.99f)
        row.setOnClickListener { onClick() }
        return row
    }

    private fun privacyCard(): View {
        val card = vl()
        card.background = rounded(heroBg, 24f)
        card.setPadding(dp(17f), dp(16f), dp(17f), dp(16f))
        val row = hl()
        row.addView(
            iconBadge(GlyphView.SHIELD, heroAccent, Themes.alpha(heroInk, 14), 42f, 13f),
            LinearLayout.LayoutParams(dp(42f), dp(42f)).apply { rightMargin = dp(13f) },
        )
        val col = vl()
        col.addView(display(s("Ağ izni yok.", "No network permission."), 19f, heroInk, bold = true))
        col.addView(space(3f))
        col.addView(
            tv(
                s(
                    "Veri toplanmaz. Pano, kısayollar ve öğrenilen kelimeler yalnızca bu cihazda kalır.",
                    "Nothing is collected. Clipboard, snippets and learned words stay on this device.",
                ),
                10.5f, heroMuted,
            ).apply { setLineSpacing(dpf(2f), 1f) },
        )
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(row)
        card.addView(space(13f))
        val tags = hl()
        tags.addView(micro("0 BYTE", heroAccent, 8f))
        tags.addView(micro("·", heroMuted, 8f).apply { setPadding(dp(6f), 0, dp(6f), 0) })
        tags.addView(micro(s("ÇEVRİMDIŞI", "OFFLINE"), heroMuted, 8f))
        card.addView(tags)
        return card
    }

    private fun aboutGroup(): View {
        val card = panel(24f)
        card.addView(micro(s("HAKKINDA", "ABOUT"), pal.muted, 9f))
        card.addView(space(3f))
        card.addView(dataRow(
            GlyphView.INFO, s("Hakkında ve sürüm", "About and version"), "v$appVersion",
        ) { openAboutSheet() })
        card.addView(hairline(41f))
        card.addView(dataRow(
            GlyphView.CODE, s("Kaynak kodu", "Source code"), "GitHub",
        ) {
            runCatching {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Memati8383/HackKeys")))
            }
        })
        return card
    }

    private fun resetRow(): View {
        val box = hl()
        box.gravity = Gravity.CENTER
        box.background = pressable(
            Themes.alpha(danger, if (pal.light) 8 else 10), 16f,
            Themes.alpha(danger, if (pal.light) 18 else 22), Themes.alpha(danger, 85),
        )
        box.setPadding(dp(14f), dp(15f), dp(14f), dp(15f))
        box.minimumHeight = dp(52f)
        box.addView(
            GlyphView(this, GlyphView.TRASH, danger),
            LinearLayout.LayoutParams(dp(16f), dp(16f)).apply { rightMargin = dp(8f) },
        )
        box.addView(tv(s("Her şeyi sıfırla", "Reset everything"), 11.5f, danger, mono = true, bold = true))
        box.buttonRole(s("Her şeyi sıfırla", "Reset everything"))
        box.pressFeedback()
        box.setOnClickListener { confirmReset() }
        return box
    }

    private fun hintCard(text: String): View {
        val box = vl()
        box.background = rounded(Themes.alpha(pal.accent, 8), 18f, Themes.alpha(pal.accent, 40), 1f)
        box.setPadding(dp(15f), dp(13f), dp(15f), dp(13f))
        box.addView(tv(text, 11f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        return box
    }

    // PAGE_MARKER

    // ------------------------------------------------------------------ clipboard

    private fun openClipboardSheet() {
        if (prefs.incognito) {
            showSheet(s("Pano", "Clipboard"), tv(s("Gizli modda pano geçmişi gösterilmez.",
                "Clipboard history is hidden in private mode."), 14f, pal.muted), 0.4f)
            return
        }
        val store = ClipboardStore(this, prefs)
        val all = store.all()
        val body = vl()
        if (all.isEmpty()) {
            body.addView(emptyState(
                GlyphView.CLIPBOARD,
                s("Pano boş", "Clipboard is empty"),
                s("Klavyeyle kopyaladığın metinler burada birikir.", "Text you copy with the keyboard lands here."),
            ))
        } else {
            body.addView(micro(
                s("${all.size} kayıt · ${store.pins.size} sabit", "${all.size} items · ${store.pins.size} pinned"),
                pal.muted, 8.5f,
            ))
            body.addView(space(7f))
            for (item in all) body.addView(clipRow(item, store.isPinned(item)))
        }
        body.addView(space(12f))
        body.addView(sheetButton(
            s("Panoyu temizle (sabitler kalır)", "Clear clipboard (pins stay)"),
            danger = all.isNotEmpty(), ghost = all.isEmpty(),
        ) {
            store.clear(keepPins = true)
            toast(s("Pano temizlendi", "Clipboard cleared"))
            openClipboardSheet()
        })
        showSheet(
            s("Pano", "Clipboard"), body,
            fraction = if (all.isEmpty()) 0.36f else (0.5f + minOf(all.size, 7) * 0.05f).coerceAtMost(0.85f),
            subtitle = s("Dokun: kopyala · ★: sabitle · sil: kaldır", "Tap: copy · ★: pin · trash: remove"),
        )
    }

    private fun clipRow(text: String, pinned: Boolean): View {
        val row = hl()
        row.setPadding(dp(12f), dp(10f), dp(4f), dp(10f))
        row.background = rounded(pal.raised, 14f, pal.line, 1f)
        val col = vl()
        col.addView(tv(text.replace('\n', ' '), 11.5f, pal.text, mono = true).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        if (pinned) {
            col.addView(micro(s("SABİT", "PINNED"), pal.accent, 7.5f).apply { setPadding(0, dp(2f), 0, 0) })
        }
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(sheetMini(if (pinned) "★" else "☆", if (pinned) pal.accent else pal.muted,
            if (pinned) s("Sabitlemeyi kaldır", "Unpin") else s("Sabitle", "Pin")) {
            ClipboardStore(this, prefs).togglePin(text)
            openClipboardSheet()
        })
        row.addView(sheetMini("×", danger, s("Sil", "Delete")) {
            ClipboardStore(this, prefs).remove(text)
            openClipboardSheet()
        })
        row.setOnClickListener {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("HackKeys", text))
            toast(s("Kopyalandı", "Copied"))
        }
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, dp(3f), 0, 0)
        row.layoutParams = lp
        return row
    }

    private fun sheetMini(text: String, tint: Int, label: String, onClick: () -> Unit): View {
        val b = tv(text, 15f, tint, mono = true, gravity = Gravity.CENTER)
        b.background = pressable(0x00000000, 10f, Themes.alpha(pal.text, 12))
        b.contentDescription = label
        b.isFocusable = true
        b.pressFeedback(0.9f)
        b.setOnClickListener { onClick() }
        return b.also { it.layoutParams = LinearLayout.LayoutParams(dp(48f), dp(48f)) }
    }

    // ------------------------------------------------------------------ snippets

    private fun openMacrosSheet() {
        val store = Macros(this)
        val body = vl()
        body.addView(sheetButton(s("Yeni makro", "New macro")) { editMacro(null, "") })
        val filter = sheetField(s("Makrolarda ara", "Search macros"))
        body.addView(space(8f))
        body.addView(filter)
        val list = vl()
        body.addView(list)
        fun render(query: String) {
            list.removeAllViews()
            val rows = store.items.filter { PaletteSearch.matches(query, it.key, it.value) }
            if (rows.isEmpty()) list.addView(tv(s("Makro bulunamadı. Yeni makro ekleyebilir veya klavyeden kayıt yapabilirsin.",
                "No macros found. Add a macro or record one from the keyboard."), 14f, pal.muted))
            for ((name, value) in rows) {
                list.addView(dataRow(GlyphView.CODE, name, value.replace('\n', ' ').take(100)) { editMacro(name, value) })
            }
        }
        filter.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = render(s?.toString().orEmpty())
        })
        render("")
        showSheet(s("Makrolar", "Macros"), body, subtitle = s(
            "Dokunarak düzenle. Burada makro yürütülmez; klavyedeki makro panelinden çalıştırılır.",
            "Tap to edit. This screen never runs macros; use the keyboard macro panel to play them.",
        ))
    }

    private fun editMacro(originalName: String?, originalBody: String) {
        val body = vl()
        val name = sheetField(s("Makro adı", "Macro name")).apply {
            filters = arrayOf(android.text.InputFilter.LengthFilter(128))
            setText(originalName.orEmpty())
        }
        val value = sheetField(s("Metin ve {TOKEN} dizisi", "Text and {TOKEN} sequence")).apply {
            isSingleLine = false
            minLines = 4
            maxLines = 10
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            filters = arrayOf(android.text.InputFilter.LengthFilter(8000))
            setText(originalBody)
        }
        val error = tv("", 14f, danger).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        body.addView(name)
        body.addView(space(8f))
        body.addView(value)
        body.addView(tv(s("{ENTER} {TAB} {CTRL+C} {SHIFT+LEFT} {F1}…{F12}\nGerçek süslü parantez: {LBRACE} / {RBRACE}",
            "{ENTER} {TAB} {CTRL+C} {SHIFT+LEFT} {F1}…{F12}\nLiteral braces: {LBRACE} / {RBRACE}"), 13f, pal.muted, mono = true))
        body.addView(error)
        body.addView(sheetButton(s("Adımları incele", "Inspect steps"), ghost = true) {
            val steps = MacroProgram.parse(value.text.toString())
            val keys = steps.count { it is MacroProgram.Step.Key }
            error.setTextColor(pal.muted)
            error.text = s("${steps.size} adım · $keys tuş eylemi. Bilinmeyen token metin olarak kalır.",
                "${steps.size} steps · $keys key actions. Unknown tokens remain literal text.")
        })
        body.addView(space(8f))
        body.addView(sheetButton(s("Kaydet", "Save")) {
            val store = Macros(this)
            val key = name.text.toString().trim()
            error.setTextColor(danger)
            if (key != originalName && key in store.items) {
                error.text = s("Bu ad kullanılıyor. Farklı bir ad seç.", "This name is in use. Choose another.")
            } else if (if (originalName == null) store.save(key, value.text.toString())
                else store.update(originalName, key, value.text.toString())) {
                if (originalName != null && originalName != key) prefs.renamePinnedMacro(originalName, key)
                toast(s("Makro kaydedildi", "Macro saved"))
                openMacrosSheet()
            } else error.text = s("Ad 1–128 karakter olmalı; = içeremez. Gövde 1–8.000 karakter olmalı; en fazla 500 makro.",
                "Name must be 1–128 characters without =. Body must be 1–8,000 characters; at most 500 macros.")
        })
        if (originalName != null) {
            body.addView(space(8f))
            body.addView(sheetButton(s("Makroyu sil", "Delete macro"), danger = true) {
                confirm(s("Makro silinsin mi?", "Delete this macro?"), originalName, s("Sil", "Delete"), true) {
                    Macros(this).remove(originalName)
                    if (prefs.isPinnedMacro(originalName)) prefs.togglePinnedMacro(originalName)
                    openMacrosSheet()
                }
            })
        }
        showSheet(s("Makro düzenleyici", "Macro editor"), body, 0.92f)
    }

    private fun openSnippetsSheet() {
        val store = SnippetStore(this)
        val body = vl()

        val addRow = hl()
        val trigger = sheetField("gm")
        val expansion = sheetField(s("açılım: Günaydın", "expansion: Good morning"), mono = false)
        trigger.filters = arrayOf(android.text.InputFilter.LengthFilter(128))
        expansion.filters = arrayOf(android.text.InputFilter.LengthFilter(8000))
        val plus = FrameLayout(this).apply {
            background = pressable(pal.accent, 12f, Themes.blend(pal.accent, pal.text, 0.16f))
            buttonRole(s("Kısayol ekle", "Add snippet"))
            pressFeedback(0.94f)
        }
        plus.addView(
            GlyphView(this, GlyphView.PLUS, pal.onAccent),
            FrameLayout.LayoutParams(dp(17f), dp(17f)).apply { gravity = Gravity.CENTER },
        )
        plus.setOnClickListener {
            if (trigger.text.toString().trim() in store.items) {
                toast(s("Bu tetikleyici var. Düzenlemek için kayda dokun.", "This trigger exists. Tap the entry to edit it."))
            } else if (store.add(trigger.text.toString(), expansion.text.toString())) openSnippetsSheet()
            else toast(s("Tetikleyici boşluksuz ve açılım dolu olmalı", "Trigger must have no spaces, expansion non-empty"))
        }
        addRow.addView(trigger, LinearLayout.LayoutParams(dp(82f), dp(46f)).apply { rightMargin = dp(5f) })
        addRow.addView(expansion, LinearLayout.LayoutParams(0, dp(46f), 1f).apply { rightMargin = dp(5f) })
        addRow.addView(plus, LinearLayout.LayoutParams(dp(46f), dp(46f)))
        body.addView(addRow)
        body.addView(space(11f))

        val filter = sheetField(s("Kısayollarda ara", "Search snippets"))
        body.addView(filter)
        body.addView(space(9f))

        val list = vl()
        body.addView(list)
        fun render(query: String) {
            list.removeAllViews()
            val rows = store.items.entries.filter {
                PaletteSearch.matches(query, it.key, it.value)
            }
            if (rows.isEmpty()) {
                list.addView(emptyState(
                    GlyphView.CODE,
                    if (store.items.isEmpty()) s("Henüz kısayol yok", "No snippets yet")
                    else s("Eşleşme yok", "No match"),
                    if (store.items.isEmpty())
                        s("Tetikleyici + boşluk yazınca açılan metinler ekle.", "Add text that expands when you type its trigger.")
                    else s("Farklı bir kelime dene.", "Try another word."),
                ))
                return
            }
            for ((triggerKey, value) in rows) {
                val row = hl()
                row.setPadding(dp(11f), dp(10f), dp(4f), dp(10f))
                row.background = rounded(pal.raised, 13f, pal.line, 1f)
                val key = tv(triggerKey, 10.5f, pal.onAccent, mono = true, bold = true, gravity = Gravity.CENTER)
                key.background = rounded(pal.accent, 7f)
                key.setPadding(dp(7f), dp(4f), dp(7f), dp(4f))
                row.addView(
                    key,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ).apply { rightMargin = dp(9f) },
                )
                val col = vl()
                col.addView(tv(value.replace('\n', ' '), 11.5f, pal.muted).apply {
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                })
                row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(sheetMini("×", danger, s("Sil", "Delete")) {
                    confirm(s("Kısayol silinsin mi?", "Delete snippet?"), triggerKey, s("Sil", "Delete"), true) {
                        store.remove(triggerKey)
                        openSnippetsSheet()
                    }
                })
                row.buttonRole(s("$triggerKey kısayolunu düzenle", "Edit snippet $triggerKey"))
                row.setOnClickListener { editSnippet(triggerKey, value) }
                list.addView(row)
                list.addView(space(4f))
            }
        }
        render("")
        filter.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun afterTextChanged(e: Editable?) = render(e?.toString().orEmpty())
        })

        showSheet(
            s("Kısayollar", "Snippets"), body,
            subtitle = s(
                "Klavyede tetikleyici + boşluk yazınca açılır.",
                "Type the trigger plus a space on the keyboard to expand it.",
            ),
        )
    }

    // ------------------------------------------------------------------ about

    private fun editSnippet(original: String, originalValue: String) {
        val body = vl()
        val trigger = sheetField(s("Tetikleyici", "Trigger")).apply {
            filters = arrayOf(android.text.InputFilter.LengthFilter(128))
            setText(original)
        }
        val value = sheetField(s("Açılım", "Expansion"), false).apply {
            isSingleLine = false
            minLines = 4
            maxLines = 10
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            filters = arrayOf(android.text.InputFilter.LengthFilter(8000))
            setText(originalValue)
        }
        body.addView(trigger)
        body.addView(space(8f))
        body.addView(value)
        val error = tv("", 14f, danger).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        body.addView(error)
        body.addView(sheetButton(s("Değişiklikleri kaydet", "Save changes")) {
            if (SnippetStore(this).update(original, trigger.text.toString(), value.text.toString())) openSnippetsSheet()
            else error.text = s("Tetikleyici boşluksuz, benzersiz ve 1–128 karakter olmalı. Açılım 1–8.000 karakter olmalı.",
                "Trigger must be unique, without spaces, and 1–128 characters. Expansion must be 1–8,000 characters.")
        })
        showSheet(s("Kısayolu düzenle", "Edit snippet"), body, 0.85f)
    }

    private fun openAboutSheet() {
        val body = vl()
        val brand = hl()
        val mark = FrameLayout(this)
        mark.background = rounded(pal.accent, 13f)
        mark.addView(
            GlyphView(this, GlyphView.LOGO, pal.onAccent),
            FrameLayout.LayoutParams(dp(26f), dp(26f)).apply { gravity = Gravity.CENTER },
        )
        brand.addView(mark, LinearLayout.LayoutParams(dp(48f), dp(48f)))
        val names = vl().apply { setPadding(dp(12f), 0, 0, 0) }
        names.addView(display("HackKeys", 23f, pal.text, bold = true))
        names.addView(tv(s("Tamamen yerel klavye", "Fully local keyboard"), 10.5f, pal.muted))
        brand.addView(names, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        body.addView(brand)
        body.addView(space(18f))

        body.addView(micro(s("BAĞLANTILAR", "LINKS"), pal.muted, 9f))
        body.addView(space(2f))
        body.addView(socialRow(
            R.drawable.ic_github, "GitHub", "@Memati8383",
            "https://github.com/Memati8383", 0.46f,
        ))
        body.addView(hairline(45f))
        body.addView(socialRow(
            R.drawable.ic_instagram, "Instagram", "@ferit22901",
            "https://instagram.com/ferit22901", 0.54f,
        ))
        body.addView(space(20f))

        @Suppress("DEPRECATION")
        val pkg = packageManager.getPackageInfo(packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= 28) pkg.longVersionCode else pkg.versionCode.toLong()
        aboutRow(body, s("PAKET", "PACKAGE"), packageName)
        aboutRow(body, s("SÜRÜM", "VERSION"), "$appVersion ($code)")
        val sdk = applicationInfo
        aboutRow(body, "MINSDK / TARGETSDK", "${sdk.minSdkVersion} / ${sdk.targetSdkVersion}")
        aboutRow(body, s("CİHAZ", "DEVICE"), "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        aboutRow(body, "ANDROID", "${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
        aboutRow(body, s("LİSANS", "LICENSE"), "MIT")
        aboutRow(body, s("AĞ İZNİ", "NETWORK"), s("yok", "none"))

        body.addView(space(16f))
        body.addView(tv(
            s(
                "HackKeys hiçbir veri toplamaz. Ayarlar, kısayollar, pano ve öğrenilen " +
                    "kelimeler yalnızca bu cihazda durur.",
                "HackKeys collects nothing. Settings, snippets, clipboard and learned " +
                    "words never leave this device.",
            ),
            12f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        body.addView(space(18f))
        body.addView(sheetButton(s("Hata bildir / öneri", "Report a bug / idea")) {
            val url = "https://github.com/Memati8383/HackKeys/issues/new" +
                "?title=" + Uri.encode("[bug] ") +
                "&body=" + Uri.encode(
                    "\n\n---\nHackKeys $appVersion ($code)\n" +
                        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
                        "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n",
                )
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        })
        body.addView(space(8f))
        body.addView(sheetButton(s("Kaynak kodu", "Source code"), ghost = true) {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Memati8383/HackKeys"))) }
        })
        showSheet(s("Hakkında", "About"), body, 0.72f)
    }

    private fun aboutRow(parent: LinearLayout, label: String, value: String) {
        val row = hl()
        row.setPadding(0, dp(9f), 0, dp(9f))
        row.addView(
            micro(label, Themes.alpha(pal.muted, 220), 8.5f),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        row.addView(tv(value, 10.5f, pal.text, mono = true))
        parent.addView(row)
        parent.addView(hairline())
    }

    /** Tappable profile row with a custom vector brand icon. */
    private fun socialRow(
        iconRes: Int,
        name: String,
        handle: String,
        url: String,
        glyphScale: Float,
    ): View {
        val row = hl()
        row.setPadding(0, dp(9f), 0, dp(9f))
        row.minimumHeight = dp(56f)
        row.addView(
            brandBadge(iconRes, pal.accent, Themes.alpha(pal.accent, 12), 34f, 10f, glyphScale),
            LinearLayout.LayoutParams(dp(34f), dp(34f)).apply { rightMargin = dp(11f) },
        )
        val col = vl()
        col.addView(tv(name, 12.5f, pal.text))
        col.addView(tv(handle, 10f, pal.muted, mono = true))
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(
            GlyphView(this, GlyphView.CHEVRON, Themes.alpha(pal.muted, 200)),
            LinearLayout.LayoutParams(dp(14f), dp(14f)),
        )
        row.buttonRole("$name · $handle")
        row.pressFeedback(0.99f)
        row.setOnClickListener {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                .onFailure { toast(s("Bağlantı açılamadı", "Could not open the link")) }
        }
        return row
    }

    /** Rounded icon plate for a vector drawable, tinted to match the glyph family. */
    private fun brandBadge(
        iconRes: Int,
        tint: Int,
        bg: Int,
        size: Float,
        radius: Float,
        glyphScale: Float,
    ): FrameLayout {
        val box = FrameLayout(this)
        box.background = rounded(bg, radius)
        box.addView(
            ImageView(this).apply {
                setImageResource(iconRes)
                setColorFilter(tint)
            },
            FrameLayout.LayoutParams(
                dp(size * glyphScale),
                dp(size * glyphScale),
            ).apply { gravity = Gravity.CENTER },
        )
        return box
    }

    // ------------------------------------------------------------------ backup

    private fun openBackupSheet() {
        val body = vl()
        body.addView(tv(
            s(
                "Ayarlar, kısayollar, makrolar ve pano tek bir JSON dosyasına yazılır. " +
                    "Dosya şifrelenmez; hassas içerik barındırabilir. Güvenli bir yerde sakla.",
                "Settings, snippets, macros and clipboard go into one JSON file. " +
                    "It is not encrypted and may contain sensitive text. Store it securely.",
            ),
            12.5f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        body.addView(space(18f))
        body.addView(sheetButton(s("Yedek al (JSON)", "Create backup (JSON)")) {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "hackkeys-backup.json")
            }
            runCatching { startActivityForResult(intent, RC_BACKUP) }
        })
        body.addView(space(8f))
        body.addView(sheetButton(s("Şifreli yedek al (bu cihaz)", "Encrypted backup (this device)"), ghost = true) {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_TITLE, "hackkeys-backup.hkb")
            }
            runCatching { startActivityForResult(intent, RC_BACKUP_ENC) }
        })
        body.addView(space(8f))
        body.addView(sheetButton(s("Yedekten geri yükle", "Restore from backup"), ghost = true) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            runCatching { startActivityForResult(intent, RC_RESTORE) }
        })
        showSheet(s("Yedek", "Backup"), body, 0.56f)
    }

    // ------------------------------------------------------------------ key remap

    private fun openKeyMapSheet() {
        val body = vl()
        val keyField = sheetField(s("tuş: | - ; gibi", "key: like | - ;"))
        val valueField = sheetField(s("yazılacak metin", "text to insert"), mono = false)
        keyField.filters = arrayOf(android.text.InputFilter.LengthFilter(8))
        valueField.filters = arrayOf(android.text.InputFilter.LengthFilter(128))
        val addRow = hl()
        addRow.addView(keyField, LinearLayout.LayoutParams(dp(76f), dp(46f)).apply { rightMargin = dp(5f) })
        addRow.addView(valueField, LinearLayout.LayoutParams(0, dp(46f), 1f).apply { rightMargin = dp(5f) })
        val plus = FrameLayout(this).apply {
            background = pressable(pal.accent, 12f, Themes.blend(pal.accent, pal.text, 0.16f))
            buttonRole(s("Tuş eşlemesi ekle", "Add key remap"))
            pressFeedback(0.94f)
        }
        plus.addView(
            GlyphView(this, GlyphView.PLUS, pal.onAccent),
            FrameLayout.LayoutParams(dp(17f), dp(17f)).apply { gravity = Gravity.CENTER },
        )
        plus.setOnClickListener {
            val key = keyField.text.toString().trim()
            val value = valueField.text.toString()
            val current = prefs.keyOverrides().toMutableMap()
            if (!dev.hackkeys.core.KeyOverrides.validKey(key) ||
                !dev.hackkeys.core.KeyOverrides.validValue(value)) {
                toast(s("Tuş 1–8 karakter (boşluksuz), metin 1–128 karakter olmalı",
                    "Key must be 1–8 characters without spaces, text 1–128 characters"))
            } else if (key !in current && current.size >= dev.hackkeys.core.KeyOverrides.MAX) {
                toast(s("En fazla ${dev.hackkeys.core.KeyOverrides.MAX} eşleme", "At most ${dev.hackkeys.core.KeyOverrides.MAX} remaps"))
            } else {
                current[key] = value
                prefs.setKeyOverrides(current)
                openKeyMapSheet()
            }
        }
        addRow.addView(plus, LinearLayout.LayoutParams(dp(46f), dp(46f)))
        body.addView(addRow)
        body.addView(space(9f))
        val rows = prefs.keyOverrides()
        if (rows.isEmpty()) {
            body.addView(emptyState(
                GlyphView.CODE,
                s("Özel tuş yok", "No custom keys"),
                s("Bir tuşu kendi metninle değiştir; klavyede o tuşa basınca metin yazılır.",
                    "Replace a key with your own text; tapping it types that text."),
            ))
        } else {
            for ((key, value) in rows) {
                val row = hl()
                row.setPadding(dp(11f), dp(10f), dp(4f), dp(10f))
                row.background = rounded(pal.raised, 13f, pal.line, 1f)
                val cap = tv(key, 10.5f, pal.onAccent, mono = true, bold = true, gravity = Gravity.CENTER)
                cap.background = rounded(pal.accent, 7f)
                cap.setPadding(dp(7f), dp(4f), dp(7f), dp(4f))
                row.addView(cap, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { rightMargin = dp(9f) })
                row.addView(tv(value, 11.5f, pal.muted, mono = true).apply {
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(sheetMini("×", danger, s("Sil", "Delete")) {
                    val next = prefs.keyOverrides().toMutableMap()
                    next.remove(key)
                    prefs.setKeyOverrides(next)
                    openKeyMapSheet()
                })
                body.addView(row)
                body.addView(space(4f))
            }
        }
        showSheet(s("Tuş eşleme", "Key remap"), body, 0.82f, subtitle = s(
            "Klavyedeki bir karakter tuşunu kendi metninle değiştirir. Parola alanlarında çalışmaz.",
            "Replaces a character key with your own text. Disabled in password fields.",
        ))
    }

    private fun backupJson(): String {
        val root = JSONObject()
        root.put("app", "HackKeys")
        root.put("schema", 1)
        root.put("version", appVersion)

        val prefsObj = JSONObject()
        for ((k, v) in prefs.snapshot()) {
            val box = JSONObject()
            when (v) {
                is Boolean -> box.put("b", v)
                is Int -> box.put("i", v)
                is Long -> box.put("l", v)
                is Float -> box.put("f", v.toDouble())
                is String -> box.put("s", v)
                else -> continue
            }
            prefsObj.put(k, box)
        }
        root.put("prefs", prefsObj)

        val snipsObj = JSONObject()
        for ((k, v) in SnippetStore(this).items) snipsObj.put(k, v)
        root.put("snippets", snipsObj)

        val macrosObj = JSONObject()
        for ((k, v) in dev.hackkeys.core.Macros(this).items) macrosObj.put(k, v)
        root.put("macros", macrosObj)

        val clipObj = JSONObject()
        val store = ClipboardStore(this, prefs)
        clipObj.put("items", JSONArray(store.items()))
        clipObj.put("pins", JSONArray(store.pins))
        root.put("clipboard", clipObj)
        return root.toString(2)
    }

    private fun applyRestore(root: JSONObject) {
        require(root.getString("app") == "HackKeys" && root.getInt("schema") == 1)
        val prefsObj = root.getJSONObject("prefs")
        val map = HashMap<String, Any>()
        val keys = prefsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val box = prefsObj.getJSONObject(k)
            require(box.length() == 1) { "Invalid preference tag" }
            when {
                box.has("b") -> map[k] = (box.get("b") as? Boolean ?: error("Expected boolean"))
                box.has("i") -> map[k] = (box.get("i") as? Int ?: error("Expected integer"))
                box.has("l") -> map[k] = box.getLong("l")
                box.has("f") -> map[k] = box.getDouble("f").toFloat()
                box.has("s") -> map[k] = (box.get("s") as? String ?: error("Expected string"))
                else -> error("Unknown preference tag")
            }
        }
        val validated = dev.hackkeys.core.PreferenceRules.validate(map)
        // Parse every section before mutating any store: malformed files must not
        // leave a partially restored keyboard behind.
        fun readRows(section: String): Map<String, String>? {
            if (!root.has(section)) return null
            val obj = root.getJSONObject(section)
            val rows = LinkedHashMap<String, String>()
            require(obj.length() <= 500)
            val it = obj.keys()
            while (it.hasNext()) {
                val k = it.next()
                val value = obj.get(k) as? String ?: error("Expected text")
                require(k.isNotBlank() && k == k.trim() && k.length <= 128 && '=' !in k && '\u0001' !in k)
                require(value.isNotEmpty() && value.length <= 8000 && '\u0001' !in value)
                if (section == "snippets") require(k.none { c -> c.isWhitespace() })
                rows[k] = value
            }
            return rows
        }
        val snippets = readRows("snippets")
        val macros = readRows("macros")
        val clipboard = if (root.has("clipboard")) root.getJSONObject("clipboard") else null
        val items = clipboard?.let { readList(it.getJSONArray("items")) }
        val pins = clipboard?.let { readList(it.getJSONArray("pins")) }
        if (items != null && pins != null) {
            // Validate capacity before changing preferences or any other store.
            dev.hackkeys.core.ClipboardHistory().validateRestore(items, pins, (validated["clip_cap"] as? Int) ?: 40)
        }
        prefs.restore(validated)
        snippets?.let { SnippetStore(this).replaceAll(it) }
        macros?.let { dev.hackkeys.core.Macros(this).replaceAll(it) }
        if (items != null && pins != null) {
            ClipboardStore(this, prefs).restore(items, pins)
        }
        toast(s("Yedek geri yüklendi", "Backup restored"))
        recreate()
    }

    private fun readList(a: JSONArray?): List<String> {
        if (a == null) return emptyList()
        require(a.length() <= 1000)
        val out = ArrayList<String>(a.length())
        for (i in 0 until a.length()) {
            val text = a.get(i) as? String ?: error("Expected clipboard text")
            require(text.length <= 8000 && '\u0001' !in text)
            out.add(text)
        }
        return out.filter { it.isNotEmpty() }
    }

    private fun confirmRestore(root: JSONObject) {
        confirm(
            s("Yedek geri yüklensin mi?", "Restore this backup?"),
            s(
                "Mevcut ayarlar, kısayollar ve pano bu dosyayla değiştirilecek. Dosyada makrolar varsa onlar da değiştirilecek.",
                "Your settings, snippets and clipboard will be replaced. Macros will also be replaced if included in the file.",
            ),
            s("Geri yükle", "Restore"),
            destructive = true,
        ) {
            runCatching { applyRestore(root) }.onFailure {
                toast(s("Yedek uygulanamadı", "Could not apply the backup"))
            }
        }
    }

    private fun confirmClearLearned() {
        confirm(
            s("Öğrenilenler silinsin mi?", "Clear learned words?"),
            s(
                "Klavyenin senin yazdıklarından öğrendiği kelimeler ve ikili geçişler silinir. " +
                    "Hazır sözlük korunur.",
                "The words and pairs learned from your typing are removed. The built-in " +
                    "dictionary stays.",
            ),
            s("Sil", "Clear"),
            destructive = true,
        ) {
            TextEngine.get(this, prefs).clearLearned()
            toast(s("Öğrenilen kelimeler silindi", "Learned words cleared"))
        }
    }

    private fun confirmReset() {
        confirm(
            s("Her şey sıfırlansın mı?", "Reset everything?"),
            s(
                "Tüm ayarlar, kısayollar, makrolar, pano ve öğrenilen kelimeler sıfırlanır. Bu işlem geri alınamaz.",
                "All settings, snippets, macros, clipboard and learned words are reset. This cannot be undone.",
            ),
            s("Sıfırla", "Reset"),
            destructive = true,
        ) {
            prefs.reset()
            SnippetStore(this).reset()
            dev.hackkeys.core.Macros(this).reset()
            ClipboardStore(this, prefs).clear(keepPins = false)
            TextEngine.get(this, prefs).clearLearned()
            recreate()
        }
    }

    private fun emptyState(glyph: Int, title: String, sub: String): View {
        val col = vl()
        col.gravity = Gravity.CENTER_HORIZONTAL
        col.setPadding(dp(4f), dp(24f), dp(4f), dp(18f))
        col.addView(
            iconBadge(glyph, pal.muted, pal.raised, 52f, 26f),
            LinearLayout.LayoutParams(dp(52f), dp(52f)),
        )
        col.addView(space(11f))
        col.addView(tv(title, 13.5f, pal.text, bold = true, gravity = Gravity.CENTER))
        col.addView(space(4f))
        col.addView(tv(sub, 10.5f, pal.muted, gravity = Gravity.CENTER).apply {
            setLineSpacing(dpf(2f), 1f)
        })
        return col
    }

    // SHEET_MARKER

    // ------------------------------------------------------------------ custom views

    /** Two-step progress rail for the setup hero; animates once when the page lands. */
    private class StepProgressView(
        context: Context,
        private val trackColor: Int,
        private val fillColor: Int,
    ) : View(context) {

        var done = 0
        var total = 2
        private var fraction = 0f

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        private val node = Paint(Paint.ANTI_ALIAS_FLAG)

        fun show(done: Int, total: Int) {
            this.done = done
            this.total = total
            val target = if (total <= 0) 0f else done.toFloat() / total
            if (!Motion.enabled()) {
                fraction = target
                invalidate()
                return
            }
            post {
                ValueAnimator.ofFloat(0f, target).apply {
                    duration = 700
                    interpolator = Motion.OUT
                    addUpdateListener {
                        fraction = it.animatedValue as Float
                        invalidate()
                    }
                    start()
                }
            }
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (width == 0 || total <= 0) return
            val d = resources.displayMetrics.density
            val left = 4f * d
            val right = width - 4f * d
            val mid = height / 2f
            val usable = right - left
            if (usable <= 0f) return

            paint.strokeWidth = 3f * d
            paint.color = trackColor
            canvas.drawLine(left, mid, right, mid, paint)
            paint.color = fillColor
            canvas.drawLine(left, mid, left + usable * fraction, mid, paint)

            for (i in 0..total) {
                val x = left + usable * i / total
                val reached = i <= done
                node.color = if (reached) fillColor else trackColor
                canvas.drawCircle(x, mid, 4.2f * d, node)
                if (reached) {
                    paint.style = Paint.Style.FILL
                    paint.color = trackColor
                    canvas.drawCircle(x, mid, 1.6f * d, paint)
                    paint.style = Paint.Style.STROKE
                }
            }
        }
    }

    /** Faint engineering grid plus one accent wash; no looping motion, no bitmaps. */
    private class Backdrop(context: Context, initial: Palette) : View(context) {

        var palette: Palette = initial
            set(value) {
                field = value
                applyShaders(width, height)
                invalidate()
            }

        private val fill = Paint()
        private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
        private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            applyShaders(w, h)
        }

        private fun applyShaders(w: Int, h: Int) {
            if (w <= 0 || h <= 0) return
            fill.shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                Themes.blend(palette.bg, palette.accent, if (palette.light) 0.035f else 0.028f),
                palette.bg,
                Shader.TileMode.CLAMP,
            )
            glow.shader = RadialGradient(
                w * 0.92f, -h * 0.03f, w * 1.05f,
                Themes.alpha(palette.accent, if (palette.light) 20 else 30),
                0x00000000,
                Shader.TileMode.CLAMP,
            )
            grid.color = Themes.alpha(palette.text, if (palette.light) 7 else 10)
            grid.strokeWidth = resources.displayMetrics.density
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fill)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glow)
            val step = 28f * resources.displayMetrics.density
            var x = 0f
            while (x < width) {
                canvas.drawLine(x, 0f, x, height.toFloat(), grid)
                x += step
            }
            var y = 0f
            while (y < height) {
                canvas.drawLine(0f, y, width.toFloat(), y, grid)
                y += step
            }
        }
    }

    /**
     * Re-applies a scroll offset in the same layout pass, so a full rebuild never
     * flashes the page back to the top.
     */
    private class ScrollHost(context: Context) : ScrollView(context) {

        var restoreY = -1

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            super.onLayout(changed, l, t, r, b)
            val y = restoreY
            if (y >= 0) {
                restoreY = -1
                scrollTo(0, y)
            }
        }
    }

    /** Scrolls its content but never grows past [maxHeightPx], so sheets hug short content. */
    private class CappedScrollView(context: Context) : ScrollView(context) {
        var maxHeightPx = 0

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val cap = maxHeightPx
            if (cap > 0) {
                super.onMeasure(
                    widthMeasureSpec,
                    MeasureSpec.makeMeasureSpec(cap, MeasureSpec.AT_MOST),
                )
            } else {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            }
        }
    }
}
