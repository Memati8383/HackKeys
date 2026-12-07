package dev.hackkeys

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.animation.DecelerateInterpolator
import android.view.WindowInsetsController
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Prefs
import dev.hackkeys.core.Themes
import dev.hackkeys.ui.HkSwitch
import dev.hackkeys.ui.MiniKeyboardView
import dev.hackkeys.ui.card
import dev.hackkeys.ui.chip
import dev.hackkeys.ui.dp
import dev.hackkeys.ui.dpf
import dev.hackkeys.ui.hl
import dev.hackkeys.ui.label
import dev.hackkeys.ui.pressable
import dev.hackkeys.ui.rounded
import dev.hackkeys.ui.tv
import dev.hackkeys.ui.vl

/**
 * Setup + settings surface. The keyboard itself lives in [dev.hackkeys.ime.HackIme];
 * this screen only toggles system state and edits the same preference file.
 */
class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var pal: Palette
    private lateinit var root: FrameLayout
    private lateinit var shell: LinearLayout
    private lateinit var headerHost: LinearLayout
    private lateinit var navHost: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var content: LinearLayout
    private var testField: EditText? = null

    /** 0 = Kurulum, 1 = Dene, 2 = Görünüm, 3 = Ayarlar. */
    private var tab = 0
    private var navShown = true
    private var insetTop = -1
    private var insetNav = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        pal = prefs.palette()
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

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) refresh()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refresh()
        if (requestCode == 7) {
            val ok = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            toast(if (ok) "Mikrofon izni verildi" else "Mikrofon izni verilmedi")
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (tab != 0) setTab(0) else super.onBackPressed()
    }

    // ------------------------------------------------------------------ scaffold

    private fun build() {
        pal = prefs.palette()
        root = FrameLayout(this)
        root.setBackgroundColor(pal.bg)
        root.addView(GridBackdrop(this, pal), FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))

        shell = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        headerHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18f), dp(10f), dp(18f), dp(4f))
        }
        shell.addView(headerHost, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        scroll = ScrollView(this)
        scroll.isVerticalScrollBarEnabled = false
        scroll.clipToPadding = false
        content = vl()
        content.setPadding(dp(18f), dp(2f), dp(18f), dp(26f))
        scroll.addView(content)
        shell.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f,
        ))

        navHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        shell.addView(navHost, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        root.addView(shell, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))

        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            root.setOnApplyWindowInsetsListener { _, insets ->
                val top = insets.getInsets(WindowInsets.Type.statusBars()).top
                val nav = insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                val ime = insets.getInsets(WindowInsets.Type.ime()).bottom

                if (top != insetTop) {
                    insetTop = top
                    headerHost.setPadding(dp(18f), top + dp(8f), dp(18f), dp(4f))
                }
                if (nav != insetNav) {
                    insetNav = nav
                    navHost.setPadding(0, 0, 0, nav)
                }
                // The window does not resize itself here; the IME inset becomes
                // scrollable room so the demo field can rise above the keyboard.
                if (scroll.paddingBottom != ime) scroll.setPadding(0, 0, 0, ime)
                setNavVisible(ime == 0)
                if (ime > 0) bringTestFieldIntoView()
                insets
            }
        }

        setContentView(root)
        applySystemBars()
        refresh()
    }

    private fun refresh() {
        pal = prefs.palette()
        applySystemBars()
        root.setBackgroundColor(pal.bg)

        headerHost.removeAllViews()
        headerHost.addView(header())

        navHost.setBackgroundColor(pal.surface)
        navHost.removeAllViews()
        navHost.addView(View(this).apply { setBackgroundColor(pal.line) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))
        navHost.addView(bottomNav(), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(58f),
        ))

        content.removeAllViews()
        when (tab) {
            1 -> pageTry()
            2 -> pageLook()
            3 -> pageSettings()
            else -> pageSetup()
        }
    }

    // ------------------------------------------------------------------ tabs

    private val tabTitles = listOf("KURULUM", "DENE", "GÖRÜNÜM", "AYARLAR")

    private fun setTab(i: Int) {
        if (i == tab) {
            scroll.smoothScrollTo(0, 0)
            return
        }
        tab = i
        testField = null
        refresh()
        scroll.scrollTo(0, 0)
        content.alpha = 0f
        content.translationY = dpf(10f)
        content.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(180)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    /** Hide the tab bar while the IME is up; the demo field gets the room. */
    private fun setNavVisible(show: Boolean) {
        if (navShown == show || !::navHost.isInitialized) return
        navShown = show
        navHost.animate().cancel()
        if (show) {
            navHost.visibility = View.VISIBLE
            navHost.alpha = 0f
            navHost.animate().alpha(1f).setDuration(140).start()
        } else {
            navHost.animate().alpha(0f).setDuration(120).withEndAction {
                navHost.visibility = View.GONE
                navHost.alpha = 1f
            }.start()
        }
    }

    private fun bottomNav(): View {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(10f), dp(7f), dp(10f), dp(7f))
        }
        for (i in tabTitles.indices) {
            val selected = i == tab
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = if (selected)
                    rounded(Themes.alpha(pal.accent, 14), 10f, Themes.alpha(pal.accent, 80), 1f)
                else
                    pressable(0x00000000, 10f, Themes.alpha(pal.text, 11))
            }
            val num = tv("0${i + 1}", 8f, if (selected) pal.accent else Themes.alpha(pal.muted, 200), mono = true, bold = true)
            num.gravity = Gravity.CENTER
            num.letterSpacing = 0.12f
            val name = tv(tabTitles[i], 10.5f, if (selected) pal.text else pal.muted, mono = true, bold = selected)
            name.gravity = Gravity.CENTER
            name.letterSpacing = 0.1f
            item.addView(num)
            item.addView(space(2f))
            item.addView(name)
            item.setOnClickListener { setTab(i) }
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(dp(3f), 0, dp(3f), 0)
            bar.addView(item, lp)
        }
        return bar
    }

    // ------------------------------------------------------------------ pages

    private fun pageSetup() {
        content.addView(hero())
        content.addView(space(18f))
        content.addView(setupSection())
        content.addView(space(14f))
        content.addView(privacyCard())
        content.addView(space(16f))
        content.addView(footer())
    }

    private fun pageTry() {
        content.addView(trySection())
        content.addView(space(14f))
        content.addView(tipsCard())
    }

    private fun pageLook() {
        content.addView(appearanceSection())
        content.addView(space(14f))
        content.addView(sizeCard())
        content.addView(space(10f))
        content.addView(hintCard("Tema ve ölçü değişiklikleri klavyeye anında uygulanır."))
    }

    private fun pageSettings() {
        content.addView(quickSettings())
        content.addView(space(12f))
        content.addView(hintCard("Sayı satırı, tek el, yüzen klavye ve daha fazlası klavyenin kendi ayar panelinde."))
        content.addView(space(14f))
        content.addView(footer())
    }

    private fun header(): View {
        val row = hl()
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher_foreground)
        logo.setPadding(dp(5f), dp(5f), dp(5f), dp(5f))
        logo.background = rounded(pal.surface, 10f, pal.line, 1f)
        row.addView(logo, LinearLayout.LayoutParams(dp(38f), dp(38f)))

        val names = vl()
        names.setPadding(dp(10f), 0, 0, 0)
        names.addView(tv("HACKKEYS", 15f, pal.text, mono = true, bold = true).apply {
            letterSpacing = 0.18f
        })
        names.addView(tv("IME / 05", 9f, pal.muted, mono = true).apply { letterSpacing = 0.14f })
        row.addView(names, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val pill = tv("YEREL", 9f, pal.accent, mono = true, bold = true)
        pill.gravity = Gravity.CENTER
        pill.letterSpacing = 0.12f
        pill.background = rounded(Themes.alpha(pal.accent, 20), 20f, Themes.alpha(pal.accent, 70), 1f)
        pill.setPadding(dp(9f), dp(5f), dp(9f), dp(5f))
        row.addView(pill)
        return row
    }

    private fun hero(): View {
        val box = vl()
        box.setPadding(0, dp(2f), 0, 0)
        box.addView(tv("CEBİNDE BİR TERMİNAL.", 9f, pal.muted, mono = true, bold = true).apply {
            letterSpacing = 0.18f
        })
        box.addView(space(7f))
        val title = tv("Yaz. Kaydır.\nTerminalde kal.", 29f, pal.text, mono = false, bold = true)
        title.setLineSpacing(dpf(2f), 1f)
        box.addView(title)
        box.addView(space(9f))
        val sub = tv(
            "Sessiz, hızlı ve tamamen yerel bir hacker klavyesi. " +
                "Sunucu yok, reklam yok, ağ izni yok.",
            13f, pal.muted,
        )
        sub.setLineSpacing(dpf(2f), 1f)
        box.addView(sub)
        box.addView(space(16f))

        val preview = FrameLayout(this)
        preview.background = rounded(pal.surface, 14f, pal.line, 1f)
        preview.setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
        val mini = MiniKeyboardView(this).apply { palette = pal }
        preview.addView(mini, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(92f),
        ).apply { topMargin = dp(20f) })
        val cap = tv(if (prefs.layout == "trq") "TÜRKÇE Q · YEREL" else "QWERTY · YEREL", 8.5f, pal.muted, mono = true)
        cap.letterSpacing = 0.12f
        preview.addView(cap, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.TOP or Gravity.START })
        val theme = tv(pal.name.uppercase(), 8.5f, pal.accent, mono = true, bold = true)
        theme.letterSpacing = 0.12f
        preview.addView(theme, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.TOP or Gravity.END })
        box.addView(preview)
        return box
    }

    // ------------------------------------------------------------------ setup

    private fun setupSection(): View {
        val col = vl()
        col.addView(sectionLabel("01", "KURULUM"))
        val enabled = imeEnabled()
        val selected = imeSelected()
        val mic = micGranted()
        val done = listOf(enabled, selected, mic).count { it }

        val status = tv("$done/3 tamam", 10f, if (done == 3) pal.accent else pal.muted, mono = true, bold = true)
        status.gravity = Gravity.CENTER
        status.background = rounded(if (done == 3) Themes.alpha(pal.accent, 18) else pal.raised, 20f, pal.line, 1f)
        status.setPadding(dp(9f), dp(4f), dp(9f), dp(4f))
        val statusRow = hl()
        statusRow.addView(status)
        col.addView(statusRow)
        col.addView(space(8f))

        col.addView(step(
            1, "Klavyeyi etkinleştir",
            "Sistem ayarlarında HackKeys'i aç.",
            enabled, if (enabled) "TAMAM" else "AÇ",
        ) { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })

        col.addView(step(
            2, "HackKeys'i seç",
            "Aktif klavye olarak HackKeys'i seç.",
            selected, if (selected) "TAMAM" else "SEÇ",
        ) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        col.addView(step(
            3, "Mikrofon izni",
            "Sesle yazma için isteğe bağlı.",
            mic, if (mic) "TAMAM" else "İZİN",
        ) {
            if (!mic) requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
            else toast("Mikrofon izni zaten açık")
        })
        return col
    }

    private fun step(index: Int, title: String, desc: String, done: Boolean, action: String, onClick: () -> Unit): View {
        val row = hl()
        row.background = pressable(pal.surface, 12f, Themes.blend(pal.surface, pal.accent, 0.08f), pal.line)
        row.setPadding(dp(10f), dp(11f), dp(9f), dp(11f))
        row.setOnClickListener { onClick() }

        val num = tv(if (done) "✓" else index.toString(), 11f, if (done) pal.accent else pal.muted, mono = true, bold = true)
        num.gravity = Gravity.CENTER
        num.background = rounded(if (done) Themes.alpha(pal.accent, 18) else pal.raised, 7f, if (done) Themes.alpha(pal.accent, 60) else pal.line, 1f)
        row.addView(num, LinearLayout.LayoutParams(dp(28f), dp(28f)))

        val texts = vl()
        texts.setPadding(dp(10f), 0, dp(4f), 0)
        texts.addView(tv(title, 13.5f, pal.text, mono = false, bold = true))
        texts.addView(tv(desc, 10.5f, pal.muted))
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val act = tv(action, 9.5f, if (done) pal.muted else pal.onAccent, mono = true, bold = true)
        act.gravity = Gravity.CENTER
        act.background = rounded(if (done) 0x00000000 else pal.accent, 8f)
        act.setPadding(dp(9f), dp(6f), dp(9f), dp(6f))
        row.addView(act)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, dp(3f), 0, dp(3f))
        row.layoutParams = lp
        return row
    }

    // ------------------------------------------------------------------ try it

    private fun trySection(): View {
        val col = vl()
        col.addView(sectionLabel("02", "DENE"))
        val box = card(pal, 14f)
        val head = hl()
        head.addView(tv("DENEME ALANI", 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val open = tv("KLAVYEYİ AÇ", 9f, pal.accent, mono = true, bold = true)
        open.setPadding(dp(8f), dp(5f), dp(8f), dp(5f))
        open.background = pressable(Themes.alpha(pal.accent, 14), 7f, Themes.alpha(pal.accent, 30))
        head.addView(open)
        box.addView(head)
        box.addView(space(8f))

        val field = EditText(this)
        field.hint = "> buraya dokun ve yaz…"
        field.setTextColor(pal.text)
        field.setHintTextColor(Themes.alpha(pal.muted, 190))
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        field.typeface = Typeface.MONOSPACE
        field.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        field.gravity = Gravity.TOP or Gravity.START
        field.minLines = 4
        field.setPadding(dp(12f), dp(11f), dp(12f), dp(11f))
        field.background = rounded(pal.bg, 10f, pal.line, 1f)
        field.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                testField = field
                field.post { showKeyboard(field) }
                field.postDelayed({ bringTestFieldIntoView() }, 260)
            }
        }
        testField = field
        box.addView(field, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(118f)))

        open.setOnClickListener {
            field.requestFocus()
            field.post { showKeyboard(field) }
            field.postDelayed({ bringTestFieldIntoView() }, 260)
        }
        col.addView(box)

        val note = tv(
            "İpucu: boşluk tuşunda kaydır → imleç. ⌫ sola kaydır → kelime sil.",
            10f, Themes.alpha(pal.muted, 200), mono = false,
        )
        note.setPadding(dp(2f), dp(7f), dp(2f), 0)
        col.addView(note)
        return col
    }

    private fun showKeyboard(v: View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT)
    }

    /** Keep the demo field above the keyboard when the IME opens. */
    private fun bringTestFieldIntoView() {
        val field = testField ?: return
        if (!::scroll.isInitialized || scroll.height == 0) return
        val fieldLoc = IntArray(2)
        val scrollLoc = IntArray(2)
        field.getLocationInWindow(fieldLoc)
        scroll.getLocationInWindow(scrollLoc)
        val visibleTop = scrollLoc[1] + scroll.paddingTop
        // Leave room for the section label and card header of the demo block.
        val target = scroll.scrollY + (fieldLoc[1] - visibleTop) - dp(86f)
        scroll.smoothScrollTo(0, target.coerceAtLeast(0))
    }

    // ------------------------------------------------------------------ appearance

    private fun appearanceSection(): View {
        val col = vl()
        col.addView(sectionLabel("03", "GÖRÜNÜM"))
        val grid = GridLayout(this).apply { columnCount = 2 }
        for (theme in Themes.all) {
            val cell = vl()
            val selected = theme.id == prefs.theme
            cell.setPadding(dp(7f), dp(7f), dp(7f), dp(7f))
            cell.background = if (selected) rounded(Themes.alpha(pal.accent, 12), 12f, pal.accent, 1f)
            else rounded(pal.surface, 12f, pal.line, 1f)
            val mini = MiniKeyboardView(this).apply { palette = theme }
            cell.addView(mini, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54f)))
            val row = hl()
            row.setPadding(0, dp(6f), 0, 0)
            row.addView(tv(theme.name, 10.5f, if (selected) pal.accent else pal.text, mono = true, bold = selected),
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            val dot = View(this)
            dot.background = rounded(theme.accent, 20f).apply { shape = android.graphics.drawable.GradientDrawable.OVAL }
            row.addView(dot, LinearLayout.LayoutParams(dp(10f), dp(10f)))
            cell.addView(row)
            cell.setOnClickListener {
                prefs.theme = theme.id
                prefs.accent = ""
                pal = prefs.palette()
                refresh()
            }
            val lp = GridLayout.LayoutParams()
            lp.width = 0
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            lp.setMargins(dp(3f), dp(3f), dp(3f), dp(3f))
            grid.addView(cell, lp)
        }
        col.addView(grid)
        col.addView(space(8f))

        val accents = hl()
        accents.setPadding(dp(2f), dp(2f), dp(2f), dp(2f))
        for (c in listOf("", "#C8FF5E", "#6EE7F9", "#FF8A65", "#FFB000", "#FF6B9A", "#B39DFF", "#FFFFFF")) {
            val dot = View(this)
            val colr = if (c.isEmpty()) pal.accent else android.graphics.Color.parseColor(c)
            dot.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(colr)
                setStroke(dp(2f), if (prefs.accent == c) pal.text else pal.line)
            }
            dot.setOnClickListener {
                prefs.accent = c
                pal = prefs.palette()
                refresh()
            }
            val lp = LinearLayout.LayoutParams(0, dp(28f), 1f)
            lp.setMargins(dp(3f), 0, dp(3f), 0)
            accents.addView(dot, lp)
        }
        col.addView(accents)
        return col
    }

    // ------------------------------------------------------------------ settings

    private fun quickSettings(): View {
        val col = vl()
        col.addView(sectionLabel("04", "AYARLAR"))

        val layoutRow = card(pal, 12f)
        layoutRow.addView(tv("DÜZEN", 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        val chips = hl()
        chips.setPadding(0, dp(6f), 0, 0)
        for ((id, name) in listOf("qwerty" to "QWERTY", "trq" to "TÜRKÇE Q")) {
            val c = chip(name, pal, prefs.layout == id) {
                prefs.layout = id
                refresh()
            }
            val lp = LinearLayout.LayoutParams(0, dp(34f), 1f)
            lp.setMargins(dp(2f), 0, dp(2f), 0)
            chips.addView(c, lp)
        }
        layoutRow.addView(chips)
        col.addView(layoutRow)
        col.addView(space(8f))

        val opts = card(pal, 12f)
        opts.addView(toggle("Kelime önerileri", prefs.suggestions) { prefs.suggestions = it })
        opts.addView(toggle("Otomatik düzeltme", prefs.autocorrect) { prefs.autocorrect = it })
        opts.addView(toggle("Kaydırarak yaz", prefs.glide) { prefs.glide = it })
        opts.addView(toggle("Tuş sesi", prefs.sound) { prefs.sound = it })
        opts.addView(toggle("Titreşim", prefs.vibrate) { prefs.vibrate = it })
        col.addView(opts)
        return col
    }

    /** Key height lives with the visual settings, not with the behaviour toggles. */
    private fun sizeCard(): View {
        val size = card(pal, 12f)
        size.addView(tv("TUŞ YÜKSEKLİĞİ", 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        val sizeRow = hl()
        sizeRow.setPadding(0, dp(5f), 0, 0)
        val minus = tiny("−")
        val value = tv("${prefs.keyHeight} dp", 12f, pal.accent, mono = true, bold = true).apply { gravity = Gravity.CENTER }
        val plus = tiny("+")
        minus.setOnClickListener {
            prefs.keyHeight -= 2
            refresh()
        }
        plus.setOnClickListener {
            prefs.keyHeight += 2
            refresh()
        }
        sizeRow.addView(minus, LinearLayout.LayoutParams(dp(34f), dp(32f)))
        sizeRow.addView(value, LinearLayout.LayoutParams(0, dp(32f), 1f))
        sizeRow.addView(plus, LinearLayout.LayoutParams(dp(34f), dp(32f)))
        size.addView(sizeRow)
        return size
    }

    private fun tipsCard(): View {
        val box = card(pal, 14f)
        box.addView(tv("KISAYOLLAR", 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        val tips = listOf(
            "boşluk + kaydır" to "imleci harf harf gezdir",
            "⌫ sola kaydır" to "son kelimeyi sil",
            "tuşu basılı tut" to "aksenli ve alternatif karakterler",
            "boşluğa çift dokun" to "nokta ve boşluk",
            "FN katmanı" to "F1–F12, Ctrl kombinasyonları, oklar",
        )
        for ((i, tip) in tips.withIndex()) {
            if (i > 0) box.addView(hairline(), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1f),
            ))
            val row = vl()
            row.setPadding(0, dp(8f), 0, dp(8f))
            row.addView(tv(tip.first, 10.5f, pal.accent, mono = true, bold = true))
            row.addView(space(2f))
            row.addView(tv(tip.second, 10.5f, pal.muted))
            box.addView(row)
        }
        return box
    }

    private fun hintCard(text: String): View {
        val box = card(pal, 12f)
        box.background = rounded(Themes.alpha(pal.accent, 6), 12f, Themes.alpha(pal.accent, 40), 1f)
        box.addView(tv(text, 11f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        return box
    }

    private fun hairline(): View = View(this).apply {
        setBackgroundColor(Themes.alpha(pal.line, 220))
    }

    private fun toggle(text: String, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val row = hl()
        row.setPadding(0, dp(6f), 0, dp(6f))
        row.addView(tv(text, 12.5f, pal.text), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val sw = HkSwitch(this).apply {
            palette = pal
            setChecked(checked)
            onChanged = onChange
        }
        row.addView(sw, LinearLayout.LayoutParams(dp(42f), dp(26f)))
        return row
    }

    private fun tiny(text: String): TextView = tv(text, 16f, pal.text, mono = true).apply {
        gravity = Gravity.CENTER
        background = pressable(pal.raised, 8f, Themes.blend(pal.raised, pal.accent, 0.18f), pal.line)
    }

    // ------------------------------------------------------------------ privacy + footer

    private fun privacyCard(): View {
        val box = card(pal, 14f)
        box.background = rounded(Themes.blend(pal.surface, pal.accent, 0.05f), 14f, Themes.alpha(pal.accent, 55), 1f)
        box.addView(tv("GİZLİLİK", 9.5f, pal.accent, mono = true, bold = true).apply { letterSpacing = 0.14f })
        box.addView(space(7f))
        box.addView(tv("Ağ izni yok.", 18f, pal.text, mono = false, bold = true))
        box.addView(space(4f))
        box.addView(tv(
            "Klavye hiçbir veri göndermez. Öğrenilen kelimeler, pano ve kısayollar " +
                "yalnızca cihazda saklanır. Android manifestinde INTERNET izni bulunmaz.",
            12f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        return box
    }

    private fun footer(): View {
        val col = vl()
        col.gravity = Gravity.CENTER_HORIZONTAL
        col.addView(tv("HACKKEYS 5.0.0", 9f, pal.muted, mono = true).apply { letterSpacing = 0.18f })
        col.addView(space(3f))
        col.addView(tv("MIT · yerel · reklamsız", 9f, Themes.alpha(pal.muted, 170), mono = true))
        return col
    }

    // ------------------------------------------------------------------ helpers

    private fun sectionLabel(index: String, title: String): View {
        val row = hl()
        row.setPadding(0, 0, 0, dp(8f))
        row.addView(tv(index, 9f, pal.accent, mono = true, bold = true).apply { letterSpacing = 0.12f })
        row.addView(tv(" / $title", 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        return row
    }

    private fun space(h: Float): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(h))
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

    /** Faint engineering grid behind the whole app. */
    private class GridBackdrop(context: android.content.Context, private val palette: Palette) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val step = 34f * resources.displayMetrics.density
            paint.color = Themes.alpha(palette.text, if (palette.light) 10 else 9)
            paint.strokeWidth = 1f
            var x = 0f
            while (x < width) {
                canvas.drawLine(x, 0f, x, height.toFloat(), paint)
                x += step
            }
            var y = 0f
            while (y < height) {
                canvas.drawLine(0f, y, width.toFloat(), y, paint)
                y += step
            }
        }
    }
}
