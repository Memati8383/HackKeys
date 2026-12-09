package dev.hackkeys

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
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
import dev.hackkeys.core.ClipboardStore
import dev.hackkeys.core.Palette
import dev.hackkeys.core.Prefs
import dev.hackkeys.core.SnippetStore
import dev.hackkeys.core.TextEngine
import dev.hackkeys.core.Themes
import dev.hackkeys.ui.FlagView
import dev.hackkeys.ui.HkSwitch
import dev.hackkeys.ui.MiniKeyboardView
import dev.hackkeys.ui.ModeIconView
import dev.hackkeys.ui.buttonRole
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
import org.json.JSONArray
import org.json.JSONObject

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
    private lateinit var drawerScrim: View
    private lateinit var drawer: FrameLayout
    private lateinit var sheetScrim: View
    private lateinit var sheet: FrameLayout
    private var drawerOpen = false
    private var drawerWidth = 0
    private var sheetOpen = false
    private var testField: EditText? = null

    /** Drawer rows registered for the inline search. */
    private val drawerEntries = ArrayList<DrawerEntry>()

    private class DrawerEntry(val row: View, val haystack: String, val caption: View?)

    /** 0 = Dene, 1 = Görünüm, 2 = Ayarlar. */
    private var tab = 0
    private var navShown = true
    private var insetTop = -1
    private var insetNav = -1

    private val appVersion: String by lazy {
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull()
            ?: BuildConfig.VERSION_NAME
    }

    private val isTr: Boolean get() = prefs.uiLang != "en"

    /** Tiny inline translator: the setup app is the only surface with a language switch. */
    private fun s(tr: String, en: String): String = if (isTr) tr else en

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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        when (requestCode) {
            RC_BACKUP -> {
                val json = backupJson()
                val ok = runCatching {
                    contentResolver.openOutputStream(uri, "wt")?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    } != null
                }.getOrDefault(false)
                closeSheet()
                toast(if (ok) s("Yedek yazıldı", "Backup written") else s("Yedek yazılamadı", "Could not write backup"))
            }
            RC_RESTORE -> {
                val text = runCatching {
                    contentResolver.openInputStream(uri)?.use {
                        it.readBytes().toString(Charsets.UTF_8)
                    }
                }.getOrNull()
                val parsed = runCatching { JSONObject(text ?: "") }.getOrNull()
                closeSheet()
                if (parsed == null) {
                    toast(s("Dosya okunamadı", "Could not read the file"))
                } else {
                    confirmRestore(parsed)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (sheetOpen) {
            closeSheet()
        } else if (drawerOpen) {
            closeDrawer()
        } else if (tab != 0) {
            setTab(0)
        } else {
            super.onBackPressed()
        }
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

        drawerWidth = minOf((resources.displayMetrics.widthPixels * 0.84f).toInt(), dp(340f))
        drawerScrim = View(this).apply {
            setBackgroundColor(0x99000000.toInt())
            alpha = 0f
            visibility = View.GONE
            isClickable = true
            setOnClickListener { closeDrawer() }
        }
        root.addView(drawerScrim, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))
        drawer = FrameLayout(this).apply {
            visibility = View.GONE
            translationX = -drawerWidth.toFloat()
        }
        root.addView(drawer, FrameLayout.LayoutParams(drawerWidth, ViewGroup.LayoutParams.MATCH_PARENT).apply {
            gravity = Gravity.START
        })

        // Bottom sheet host: reused for clipboard, snippets, about, backup and confirmations.
        sheetScrim = View(this).apply {
            setBackgroundColor(0x99000000.toInt())
            alpha = 0f
            visibility = View.GONE
            isClickable = true
            setOnClickListener { closeSheet() }
        }
        root.addView(sheetScrim, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))
        sheet = FrameLayout(this).apply {
            visibility = View.GONE
            translationY = dpf(600f)
        }
        root.addView(sheet, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.7f).toInt(),
        ).apply { gravity = Gravity.BOTTOM })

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
                if (top != drawer.paddingTop || maxOf(nav, ime) != drawer.paddingBottom) {
                    drawer.setPadding(0, top, 0, maxOf(nav, ime))
                }
                if (sheet.paddingBottom != maxOf(nav, ime)) {
                    sheet.setPadding(0, 0, 0, maxOf(nav, ime))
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
        pal = prefs.appPalette()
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

        drawer.setBackgroundColor(pal.surface)
        refreshDrawer()

        content.removeAllViews()
        when (tab) {
            1 -> pageLook()
            2 -> pageSettings()
            else -> pageTry()
        }
    }

    /** The drawer carries live state (keyboard status, clipboard counts), so rebuild it. */
    private fun refreshDrawer() {
        drawer.setBackgroundColor(pal.surface)
        drawer.removeAllViews()
        drawer.addView(drawerPanel(), FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
        ))
    }

    // ------------------------------------------------------------------ drawer

    private fun openDrawer() {
        if (drawerOpen) return
        if (sheetOpen) closeSheet()
        // Live rows (keyboard status, counts) may have changed since the last build.
        refreshDrawer()
        drawerOpen = true
        drawerScrim.animate().cancel()
        drawer.animate().cancel()
        drawerScrim.visibility = View.VISIBLE
        drawerScrim.alpha = 0f
        drawerScrim.animate().alpha(1f).setDuration(180).start()
        drawer.visibility = View.VISIBLE
        drawer.translationX = -drawerWidth.toFloat()
        drawer.animate()
            .translationX(0f)
            .setDuration(230)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun closeDrawer() {
        if (!drawerOpen) return
        drawerOpen = false
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(drawer.windowToken, 0)
        drawerScrim.animate().cancel()
        drawer.animate().cancel()
        drawerScrim.animate().alpha(0f).setDuration(150).withEndAction {
            drawerScrim.visibility = View.GONE
        }.start()
        drawer.animate()
            .translationX(-drawerWidth.toFloat())
            .setDuration(200)
            .withEndAction { drawer.visibility = View.GONE }
            .start()
    }

    // ------------------------------------------------------------------ sheets

    private fun showSheet(
        title: String,
        body: View,
        fraction: Float = 0.82f,
        subtitle: String? = null,
    ) {
        if (drawerOpen) closeDrawer()
        val slide = !sheetOpen
        sheet.removeAllViews()
        (sheet.layoutParams as FrameLayout.LayoutParams).apply {
            height = ViewGroup.LayoutParams.WRAP_CONTENT
        }
        sheet.requestLayout()
        // Height budget for the scrolling area: the panel chrome (handle, title,
        // subtitle, paddings) eats roughly this much of the sheet.
        val cap = maxOf((resources.displayMetrics.heightPixels * fraction).toInt(), dp(180f))
        val bodyCap = maxOf(cap - dp(78f), dp(96f))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(pal.surface, 18f, pal.line, 1f)
            setPadding(dp(18f), dp(12f), dp(18f), dp(16f))
        }
        panel.addView(View(this).apply { background = rounded(Themes.alpha(pal.muted, 130), 3f) },
            LinearLayout.LayoutParams(dp(34f), dp(4f)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(10f)
            })
        val head = hl()
        head.addView(tv(title.uppercase(), 11f, pal.accent, mono = true, bold = true).apply {
            letterSpacing = 0.16f
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val close = tv("×", 18f, pal.muted, mono = true)
        close.gravity = Gravity.CENTER
        close.setPadding(dp(10f), 0, dp(10f), 0)
        close.background = pressable(0x00000000, 8f, Themes.alpha(pal.text, 12))
        close.setOnClickListener { closeSheet() }
        head.addView(close, LinearLayout.LayoutParams(dp(34f), dp(30f)))
        panel.addView(head)
        if (subtitle != null) {
            panel.addView(space(3f))
            panel.addView(tv(subtitle, 11f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        }
        panel.addView(space(8f))
        val sv = CappedScrollView(this).apply {
            isFillViewport = false
            maxHeightPx = bodyCap
        }
        sv.addView(body, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        panel.addView(sv, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        sheet.addView(panel, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ))

        sheetScrim.animate().cancel()
        sheet.animate().cancel()
        sheetScrim.visibility = View.VISIBLE
        sheet.visibility = View.VISIBLE
        sheetOpen = true
        if (slide) {
            sheetScrim.alpha = 0f
            sheetScrim.animate().alpha(1f).setDuration(160).start()
            sheet.translationY = dpf(640f)
            sheet.animate().translationY(0f).setDuration(240)
                .setInterpolator(DecelerateInterpolator()).start()
        } else {
            sheetScrim.alpha = 1f
            sheet.translationY = 0f
        }
    }

    private fun closeSheet() {
        if (!sheetOpen) return
        sheetOpen = false
        sheet.animate().cancel()
        sheetScrim.animate().cancel()
        sheetScrim.animate().alpha(0f).setDuration(140)
            .withEndAction { sheetScrim.visibility = View.GONE }.start()
        sheet.animate().translationY(maxOf(sheet.height.toFloat(), dpf(420f)))
            .setDuration(190)
            .withEndAction { sheet.visibility = View.GONE }
            .start()
    }

    private fun sheetButton(label: String, danger: Boolean = false, ghost: Boolean = false, onClick: () -> Unit): View {
        val color = if (danger) 0xFFFF8A65.toInt() else pal.accent
        val b = tv(
            label, 11f,
            if (ghost || danger) pal.text else pal.bg,
            mono = true, bold = true,
        )
        b.gravity = Gravity.CENTER
        b.setPadding(dp(12f), dp(13f), dp(12f), dp(13f))
        b.background = when {
            ghost -> rounded(0x00000000, 10f, pal.line, 1f)
            danger -> rounded(Themes.alpha(color, 26), 10f, Themes.alpha(color, 130), 1f)
            else -> rounded(color, 10f)
        }
        b.setOnClickListener { onClick() }
        return b
    }

    private fun sheetField(hint: String, mono: Boolean = true): EditText = EditText(this).apply {
        this.hint = hint
        setHintTextColor(Themes.alpha(pal.muted, 225))
        setTextColor(pal.text)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        if (mono) typeface = Typeface.MONOSPACE
        isSingleLine = true
        background = rounded(pal.bg, 8f, pal.line, 1f)
        setPadding(dp(10f), dp(9f), dp(10f), dp(9f))
    }

    private fun confirm(
        title: String,
        body: String,
        actionLabel: String,
        destructive: Boolean = false,
        onConfirm: () -> Unit,
    ) {
        val col = vl()
        col.addView(tv(body, 12f, pal.muted).apply { setLineSpacing(dpf(2f), 1f) })
        col.addView(space(14f))
        col.addView(sheetButton(actionLabel, danger = destructive) {
            closeSheet()
            onConfirm()
        })
        showSheet(title, col, 0.36f)
    }

    private fun openClipboardSheet() {
        val store = ClipboardStore(this, prefs)
        val all = store.all()
        val body = vl()
        if (all.isEmpty()) {
            body.addView(tv(
                s(
                    "Pano boş. Klavyeyle kopyaladığın metinler burada birikir.",
                    "Clipboard is empty. Text you copy with the keyboard lands here.",
                ),
                12f, pal.muted,
            ).apply { setLineSpacing(dpf(2f), 1f) })
        } else {
            body.addView(tv(
                s("${all.size} kayıt · ${store.pins.size} sabit", "${all.size} items · ${store.pins.size} pinned"),
                9f, pal.muted, mono = true,
            ))
            body.addView(space(4f))
            for (item in all) body.addView(clipRow(item, store.isPinned(item)))
        }
        body.addView(space(10f))
        body.addView(sheetButton(
            s("Panoyu temizle (sabitler kalır)", "Clear clipboard (pins stay)"),
            danger = all.isNotEmpty(), ghost = all.isEmpty(),
        ) {
            store.clear(keepPins = true)
            toast(s("Pano temizlendi", "Clipboard cleared"))
            openClipboardSheet()
        })
        showSheet(
            s("PANO", "CLIPBOARD"), body,
            fraction = if (all.isEmpty()) 0.36f else (0.5f + minOf(all.size, 7) * 0.05f).coerceAtMost(0.85f),
            subtitle = s("Dokun: kopyala · ★: sabitle · ×: sil", "Tap: copy · ★: pin · ×: delete"),
        )
    }

    private fun clipRow(text: String, pinned: Boolean): View {
        val row = hl()
        row.setPadding(dp(10f), dp(9f), dp(4f), dp(9f))
        row.background = pressable(pal.raised, 9f, Themes.alpha(pal.text, 12))
        val col = vl()
        col.addView(tv(text.replace('\n', ' '), 11.5f, pal.text, mono = true).apply {
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        if (pinned) {
            col.addView(tv(s("SABİT", "PINNED"), 8f, pal.accent, mono = true, bold = true).apply {
                letterSpacing = 0.14f
            })
        }
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(sheetMini(if (pinned) "★" else "☆", if (pinned) pal.accent else pal.muted) {
            ClipboardStore(this, prefs).togglePin(text)
            openClipboardSheet()
        })
        row.addView(sheetMini("×", 0xFFFF8A65.toInt()) {
            ClipboardStore(this, prefs).remove(text)
            openClipboardSheet()
        })
        row.setOnClickListener {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("HackKeys", text))
            toast(s("Kopyalandı", "Copied"))
        }
        return row
    }

    private fun sheetMini(glyph: String, tint: Int, onClick: () -> Unit): View {
        val b = tv(glyph, 15f, tint, mono = true)
        b.gravity = Gravity.CENTER
        b.background = pressable(0x00000000, 8f, Themes.alpha(pal.text, 12))
        b.setOnClickListener { onClick() }
        return b.also { it.layoutParams = LinearLayout.LayoutParams(dp(34f), dp(34f)) }
    }

    private fun openSnippetsSheet() {
        val store = SnippetStore(this)
        val body = vl()

        val addRow = hl()
        val trigger = sheetField("gm")
        val expansion = sheetField(s("açılım: Günaydın", "expansion: Good morning"), mono = false)
        val plus = tv("+", 16f, pal.bg, mono = true, bold = true)
        plus.gravity = Gravity.CENTER
        plus.background = rounded(pal.accent, 8f)
        plus.setOnClickListener {
            val ok = store.add(trigger.text.toString(), expansion.text.toString())
            if (ok) openSnippetsSheet()
            else toast(s("Tetikleyici boşluksuz ve açılım dolu olmalı", "Trigger must have no spaces, expansion non-empty"))
        }
        addRow.addView(trigger, LinearLayout.LayoutParams(dp(78f), dp(38f)).apply { rightMargin = dp(4f) })
        addRow.addView(expansion, LinearLayout.LayoutParams(0, dp(38f), 1f).apply { rightMargin = dp(4f) })
        addRow.addView(plus, LinearLayout.LayoutParams(dp(38f), dp(38f)))
        body.addView(addRow)
        body.addView(space(8f))

        val filter = sheetField(s("Kısayollarda ara", "Search snippets"))
        body.addView(filter)
        body.addView(space(8f))

        val list = vl()
        body.addView(list)
        fun render(query: String) {
            list.removeAllViews()
            val q = query.trim().lowercase()
            val rows = store.items.entries.filter {
                q.isEmpty() || it.key.lowercase().contains(q) || it.value.lowercase().contains(q)
            }
            if (rows.isEmpty()) {
                list.addView(tv(
                    if (store.items.isEmpty()) s("Henüz kısayol yok.", "No snippets yet.")
                    else s("Eşleşen kısayol yok.", "No matching snippet."),
                    11f, pal.muted,
                ))
                return
            }
            for ((triggerKey, value) in rows) {
                val row = hl()
                row.setPadding(dp(10f), dp(9f), dp(4f), dp(9f))
                row.background = pressable(pal.raised, 9f, Themes.alpha(pal.text, 12))
                val col = vl()
                col.addView(tv(triggerKey, 11.5f, pal.accent, mono = true, bold = true))
                col.addView(tv(value.replace('\n', ' '), 11f, pal.muted).apply {
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                })
                row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                row.addView(sheetMini("×", 0xFFFF8A65.toInt()) {
                    store.remove(triggerKey)
                    openSnippetsSheet()
                })
                list.addView(row)
                list.addView(space(3f))
            }
        }
        render("")
        filter.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
            override fun afterTextChanged(e: Editable?) = render(e?.toString().orEmpty())
        })

        showSheet(
            s("KISAYOLLAR", "SNIPPETS"), body,
            subtitle = s(
                "Klavyede tetikleyici + boşluk yazınca açılır.",
                "Type the trigger plus a space on the keyboard to expand it.",
            ),
        )
    }

    private fun openAboutSheet() {
        val body = vl()
        body.addView(tv("HACKKEYS", 24f, pal.text, mono = true, bold = true).apply { letterSpacing = 0.16f })
        body.addView(tv(
            s("$appVersion · tamamen yerel klavye", "$appVersion · fully local keyboard"),
            10f, pal.muted, mono = true,
        ))
        body.addView(space(12f))

        val info = packageManager.getPackageInfo(packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        aboutRow(body, s("PAKET", "PACKAGE"), packageName)
        aboutRow(body, s("SÜRÜM", "VERSION"), "$appVersion ($code)")
        aboutRow(body, "minSdk / targetSdk", "26 / 35")
        aboutRow(body, s("CİHAZ", "DEVICE"), "${Build.MANUFACTURER} ${Build.MODEL}".trim())
        aboutRow(body, "Android", "${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
        aboutRow(body, s("LİSANS", "LICENSE"), "MIT")
        aboutRow(body, s("AĞ İZNİ", "NETWORK"), s("yok", "none"))

        body.addView(space(12f))
        body.addView(tv(
            s(
                "HackKeys hiçbir veri toplamaz. Ayarlar, kısayollar, pano ve öğrenilen " +
                    "kelimeler yalnızca bu cihazda durur.",
                "HackKeys collects nothing. Settings, snippets, clipboard and learned " +
                    "words never leave this device.",
            ),
            11f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        body.addView(space(14f))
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
        body.addView(space(6f))
        body.addView(sheetButton(s("Kaynak kodu", "Source code"), ghost = true) {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Memati8383/HackKeys"))) }
        })
        showSheet(s("HAKKINDA", "ABOUT"), body, 0.62f)
    }

    private fun aboutRow(parent: LinearLayout, label: String, value: String) {
        val row = hl()
        row.setPadding(0, dp(7f), 0, dp(7f))
        row.addView(tv(label, 9f, Themes.alpha(pal.muted, 220), mono = true, bold = true).apply {
            letterSpacing = 0.12f
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(tv(value, 10.5f, pal.text, mono = true))
        parent.addView(row)
    }

    private fun openBackupSheet() {
        val body = vl()
        body.addView(tv(
            s(
                "Ayarlar, kısayollar ve pano tek bir JSON dosyasına yazılır. Dosya senin " +
                    "seçtiğin yerde kalır; uygulama ağa çıkmaz.",
                "Settings, snippets and clipboard go into one JSON file. The file stays " +
                    "where you choose; the app never touches the network.",
            ),
            12f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        body.addView(space(14f))
        body.addView(sheetButton(s("Yedek al (JSON)", "Create backup (JSON)")) {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "hackkeys-backup.json")
            }
            runCatching { startActivityForResult(intent, RC_BACKUP) }
        })
        body.addView(space(8f))
        body.addView(sheetButton(s("Yedekten geri yükle", "Restore from backup"), ghost = true) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            runCatching { startActivityForResult(intent, RC_RESTORE) }
        })
        showSheet(s("YEDEK", "BACKUP"), body, 0.4f)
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

        val clipObj = JSONObject()
        val store = ClipboardStore(this, prefs)
        clipObj.put("items", JSONArray(store.items))
        clipObj.put("pins", JSONArray(store.pins))
        root.put("clipboard", clipObj)
        return root.toString(2)
    }

    private fun applyRestore(root: JSONObject) {
        val prefsObj = root.optJSONObject("prefs") ?: JSONObject()
        val map = HashMap<String, Any>()
        val keys = prefsObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val box = prefsObj.optJSONObject(k) ?: continue
            when {
                box.has("b") -> map[k] = box.getBoolean("b")
                box.has("i") -> map[k] = box.getInt("i")
                box.has("l") -> map[k] = box.getLong("l")
                box.has("f") -> map[k] = box.getDouble("f").toFloat()
                box.has("s") -> map[k] = box.getString("s")
            }
        }
        prefs.restore(map)

        root.optJSONObject("snippets")?.let { snipsObj ->
            val rows = LinkedHashMap<String, String>()
            val it = snipsObj.keys()
            while (it.hasNext()) {
                val k = it.next()
                rows[k] = snipsObj.optString(k)
            }
            SnippetStore(this).replaceAll(rows)
        }
        root.optJSONObject("clipboard")?.let { clipObj ->
            ClipboardStore(this, prefs).restore(
                readList(clipObj.optJSONArray("items")),
                readList(clipObj.optJSONArray("pins")),
            )
        }
        toast(s("Yedek geri yüklendi", "Backup restored"))
        recreate()
    }

    private fun readList(a: JSONArray?): List<String> {
        if (a == null) return emptyList()
        val out = ArrayList<String>(a.length())
        for (i in 0 until a.length()) out.add(a.optString(i))
        return out.filter { it.isNotEmpty() }
    }

    private fun confirmRestore(root: JSONObject) {
        confirm(
            s("Yedek geri yüklensin mi?", "Restore this backup?"),
            s(
                "Mevcut ayarlar, kısayollar ve pano bu dosyayla değiştirilecek.",
                "Your current settings, snippets and clipboard will be replaced by this file.",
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
                "Tüm ayarlar, kısayollar, pano ve öğrenilen kelimeler silinir. Bu işlem geri alınamaz.",
                "All settings, snippets, clipboard and learned words are deleted. This cannot be undone.",
            ),
            s("Sıfırla", "Reset"),
            destructive = true,
        ) {
            prefs.reset()
            SnippetStore(this).reset()
            ClipboardStore(this, prefs).clear(keepPins = false)
            TextEngine.get(this, prefs).clearLearned()
            recreate()
        }
    }

    private fun drawerPanel(): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.setPadding(dp(14f), dp(16f), dp(14f), dp(10f))
        drawerEntries.clear()

        val head = hl()
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher_foreground)
        logo.setPadding(dp(5f), dp(5f), dp(5f), dp(5f))
        logo.background = rounded(pal.raised, 10f, pal.line, 1f)
        head.addView(logo, LinearLayout.LayoutParams(dp(40f), dp(40f)))
        val names = vl()
        names.setPadding(dp(11f), 0, 0, 0)
        names.addView(tv("HACKKEYS", 15f, pal.text, mono = true, bold = true).apply {
            letterSpacing = 0.18f
        })
        names.addView(tv(s("SÜRÜM $appVersion · YEREL", "VERSION $appVersion · LOCAL"), 9f, pal.muted, mono = true))
        head.addView(names, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        col.addView(head)
        col.addView(space(12f))

        // Inline search. "/" is the terminal convention, so no icon asset is needed.
        val searchWrap = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(pal.raised, 9f, pal.line, 1f)
            setPadding(dp(10f), 0, dp(10f), 0)
        }
        val search = EditText(this).apply {
            hint = s("/ menüde ara", "/ search menu")
            setHintTextColor(Themes.alpha(pal.muted, 225))
            setTextColor(pal.text)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.MONOSPACE
            background = null
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT
            setPadding(0, dp(9f), 0, dp(9f))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
                override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) = Unit
                override fun afterTextChanged(e: Editable?) = applyDrawerFilter(e?.toString().orEmpty())
            })
        }
        searchWrap.addView(search, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        col.addView(searchWrap)
        col.addView(space(10f))

        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val sc = ScrollView(this).apply {
            isFillViewport = false
            addView(body, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ))
        }
        col.addView(sc, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val titles = tabTitles()
        for (i in titles.indices) {
            addDrawerRow(body, drawerItem(i, titles[i]), null, "${titles[i]} 0${i + 1}")
        }

        body.addView(space(6f))
        body.addView(hairline(), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))
        body.addView(space(6f))
        body.addView(drawerStatusRow())

        body.addView(space(8f))
        val dataCap = drawerCaption(s("VERİ", "DATA"))
        body.addView(dataCap)
        val clipCount = ClipboardStore(this, prefs).all().size
        addDrawerRow(body, drawerDataRow(s("Pano", "Clipboard"), clipCount) {
            closeDrawer()
            openClipboardSheet()
        }, dataCap, "pano clipboard ${s("pano", "clipboard")}")
        val snipCount = SnippetStore(this).items.size
        addDrawerRow(body, drawerDataRow(s("Kısayollar", "Snippets"), snipCount) {
            closeDrawer()
            openSnippetsSheet()
        }, dataCap, "kısayollar snippets ${s("kısayol", "snippet")}")
        addDrawerRow(body, drawerAction(s("Öğrenilen kelimeleri sil", "Clear learned words"), "×") {
            closeDrawer()
            confirmClearLearned()
        }, dataCap, "öğrenilen öğrenilenler learned words temizle clear")
        addDrawerRow(body, drawerAction(s("Yedekle / geri yükle", "Back up / restore"), "⇄") {
            closeDrawer()
            openBackupSheet()
        }, dataCap, "yedek yedekle backup restore geri yükle")

        body.addView(space(4f))
        val systemCap = drawerCaption(s("SİSTEM", "SYSTEM"))
        body.addView(systemCap)
        addDrawerRow(body, drawerAction(s("Klavye ayarları", "Keyboard settings"), "↗") {
            closeDrawer()
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, systemCap, "klavye keyboard ayarları settings işlev")
        addDrawerRow(body, drawerAction(s("Klavye seç", "Choose keyboard"), "↗") {
            closeDrawer()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }, systemCap, "klavye keyboard seç choose picker")

        body.addView(space(4f))
        addDrawerRow(body, drawerAction(s("Hakkında", "About"), "›") {
            closeDrawer()
            openAboutSheet()
        }, null, "hakkında about sürüm version lisans license")
        addDrawerRow(body, drawerAction(s("Kaynak kodu", "Source code"), "→") {
            closeDrawer()
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Memati8383/HackKeys"))) }
        }, null, "kaynak source code github")
        addDrawerRow(body, drawerAction(s("Her şeyi sıfırla", "Reset everything"), "!", destructive = true) {
            closeDrawer()
            confirmReset()
        }, null, "sıfırla reset fabrika factory verileri data")

        col.addView(space(4f))
        col.addView(hairline(), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))
        col.addView(space(6f))
        col.addView(tv("MIT · ${s("yerel", "local")} · v$appVersion", 9f, Themes.alpha(pal.muted, 220), mono = true))
        return col
    }

    private fun addDrawerRow(parent: LinearLayout, row: View, caption: View?, haystack: String) {
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrap.addView(row)
        wrap.addView(space(3f))
        parent.addView(wrap, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ))
        drawerEntries.add(DrawerEntry(wrap, haystack.lowercase(), caption))
    }

    /** Hides rows that do not match the search box; captions follow their rows. */
    private fun applyDrawerFilter(raw: String) {
        val q = raw.trim().lowercase()
        val alive = HashSet<View>()
        for (e in drawerEntries) {
            val show = q.isEmpty() || e.haystack.contains(q)
            e.row.visibility = if (show) View.VISIBLE else View.GONE
            if (show) e.caption?.let { alive.add(it) }
        }
        for (e in drawerEntries) {
            val cap = e.caption ?: continue
            cap.visibility = if (q.isEmpty() || cap in alive) View.VISIBLE else View.GONE
        }
    }

    private fun drawerStatusRow(): View {
        val enabled = imeEnabled()
        val selected = imeSelected()
        val ready = enabled && selected
        val row = hl()
        row.setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
        row.background = pressable(0x00000000, 10f, Themes.alpha(pal.text, 10))
        val dot = View(this)
        dot.background = rounded(
            if (ready) pal.accent else 0xFFFFB000.toInt(), 10f,
        ).apply { shape = android.graphics.drawable.GradientDrawable.OVAL }
        row.addView(dot, LinearLayout.LayoutParams(dp(8f), dp(8f)).apply { rightMargin = dp(9f) })
        val text = when {
            ready -> s("Klavye etkin ve seçili", "Keyboard on and selected")
            !enabled -> s("Klavye etkin değil", "Keyboard not enabled")
            else -> s("Klavye seçili değil", "Keyboard not selected")
        }
        row.addView(tv(text, 11f, if (ready) pal.muted else pal.text, mono = true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(tv(if (ready) "✓" else "→", 12f, if (ready) pal.accent else 0xFFFFB000.toInt(), mono = true))
        row.buttonRole(text)
        row.setOnClickListener {
            if (!enabled) startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            else if (!selected) {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            } else startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        return row
    }

    private fun drawerCaption(text: String): View =
        tv(text, 8.5f, Themes.alpha(pal.muted, 210), mono = true, bold = true).apply {
            letterSpacing = 0.18f
            setPadding(dp(2f), dp(2f), dp(2f), dp(7f))
        }

    private fun drawerItem(index: Int, title: String): View {
        val selected = index == tab
        val row = hl()
        row.setPadding(dp(10f), dp(11f), dp(10f), dp(11f))
        row.background = if (selected)
            rounded(Themes.alpha(pal.accent, 12), 10f, Themes.alpha(pal.accent, 70), 1f)
        else
            pressable(0x00000000, 10f, Themes.alpha(pal.text, 10))
        val num = tv("0${index + 1}", 9f, if (selected) pal.accent else pal.muted, mono = true, bold = true)
        num.gravity = Gravity.CENTER
        num.letterSpacing = 0.1f
        row.addView(num, LinearLayout.LayoutParams(dp(30f), ViewGroup.LayoutParams.WRAP_CONTENT))
        row.addView(tv(title, 13f, pal.text, mono = true, bold = selected),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(tv("›", 15f, if (selected) pal.accent else pal.muted, mono = true).apply { gravity = Gravity.CENTER })
        row.buttonRole(title)
        row.isSelected = selected
        row.setOnClickListener {
            closeDrawer()
            setTab(index)
        }
        return row
    }

    private fun drawerDataRow(title: String, count: Int, onClick: () -> Unit): View {
        val row = hl()
        row.setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
        row.background = pressable(0x00000000, 9f, Themes.alpha(pal.text, 10))
        row.addView(tv(title, 12f, pal.text, mono = false),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (count > 0) {
            val badge = tv("$count", 9f, pal.accent, mono = true, bold = true)
            badge.gravity = Gravity.CENTER
            badge.background = rounded(Themes.alpha(pal.accent, 16), 20f, Themes.alpha(pal.accent, 50), 1f)
            badge.setPadding(dp(7f), dp(2f), dp(7f), dp(2f))
            row.addView(badge, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { rightMargin = dp(8f) })
        }
        row.addView(tv("›", 14f, pal.muted, mono = true).apply { gravity = Gravity.CENTER })
        row.buttonRole(if (count > 0) "$title, $count" else title)
        row.setOnClickListener { onClick() }
        return row
    }

    private fun drawerAction(
        title: String,
        glyph: String,
        destructive: Boolean = false,
        onClick: () -> Unit,
    ): View {
        val row = hl()
        row.setPadding(dp(10f), dp(10f), dp(10f), dp(10f))
        row.background = pressable(0x00000000, 9f, Themes.alpha(pal.text, 10))
        row.addView(tv(title, 12f, if (destructive) 0xFFFF8A65.toInt() else pal.text, mono = false),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(tv(glyph, 13f, if (destructive) 0xFFFF8A65.toInt() else pal.muted, mono = true).apply { gravity = Gravity.CENTER })
        row.buttonRole(title)
        row.setOnClickListener { onClick() }
        return row
    }

    // ------------------------------------------------------------------ tabs

    private fun tabTitles(): List<String> = listOf(
        s("DENE", "TRY"),
        s("GÖRÜNÜM", "STYLE"),
        s("AYARLAR", "SETTINGS"),
    )

    private fun setTab(i: Int) {
        if (i == tab) {
            scroll.smoothScrollTo(0, 0)
            return
        }
        tab = i
        testField = null
        refresh()
        scroll.scrollTo(0, 0)
        fadeIn()
    }

    private fun fadeIn() {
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
            setPadding(dp(6f), dp(5f), dp(6f), dp(5f))
        }
        val titles = tabTitles()
        for (i in titles.indices) {
            val selected = i == tab
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(0, dp(5f), 0, dp(5f))
                background = if (selected)
                    rounded(
                        Themes.alpha(pal.accent, if (pal.light) 22 else 10), 12f,
                        Themes.alpha(pal.accent, if (pal.light) 90 else 55), 1f,
                    )
                else
                    pressable(0x00000000, 12f, Themes.alpha(pal.text, 10))
            }
            val mark = View(this)
            mark.background = rounded(if (selected) pal.accent else 0x00000000, 2f)
            item.addView(mark, LinearLayout.LayoutParams(dp(26f), dp(2f)))
            item.addView(space(5f))
            val name = tv(titles[i], 11f, if (selected) pal.text else pal.muted, mono = true, bold = selected)
            name.gravity = Gravity.CENTER
            name.letterSpacing = 0.1f
            item.addView(name)
            item.addView(space(2f))
            val num = tv(
                "0${i + 1}", 8f,
                if (selected) pal.accent else Themes.alpha(pal.muted, 215),
                mono = true, bold = true,
            )
            num.gravity = Gravity.CENTER
            num.letterSpacing = 0.14f
            item.addView(num)
            item.isSelected = selected
            item.buttonRole(titles[i])
            item.setOnClickListener { setTab(i) }
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            lp.setMargins(dp(4f), 0, dp(4f), 0)
            bar.addView(item, lp)
        }
        return bar
    }

    // ------------------------------------------------------------------ pages

    private fun pageTry() {
        content.addView(hero())
        content.addView(space(18f))
        content.addView(trySection())
        content.addView(space(14f))
        content.addView(tipsCard())
        content.addView(space(16f))
        content.addView(footer())
    }

    private fun pageLook() {
        content.addView(appearanceSection())
        content.addView(space(14f))
        content.addView(sizeCard())
        content.addView(space(10f))
        content.addView(hintCard(s(
            "Tema ve ölçü değişiklikleri klavyeye anında uygulanır.",
            "Theme and size changes apply to the keyboard instantly.",
        )))
        content.addView(space(16f))
        content.addView(footer())
    }

    private fun pageSettings() {
        content.addView(sectionLabel("03", s("AYARLAR", "SETTINGS")))
        content.addView(keyboardStatus())
        content.addView(space(14f))
        content.addView(quickSettings())
        content.addView(space(12f))
        content.addView(hintCard(s(
            "Sayı satırı, tek el, imleç satırı ve daha fazlası klavyenin kendi ayar panelinde.",
            "Number row, one-handed mode, cursor row and more live in the keyboard's own settings panel.",
        )))
        content.addView(space(14f))
        content.addView(privacyCard())
        content.addView(space(16f))
        content.addView(footer())
    }

    private fun header(): View {
        val row = hl()
        row.addView(menuButton(), LinearLayout.LayoutParams(dp(32f), dp(36f)))

        val logo = ImageView(this)
        logo.setImageResource(R.drawable.ic_launcher_foreground)
        logo.setPadding(dp(5f), dp(5f), dp(5f), dp(5f))
        logo.background = rounded(pal.surface, 10f, pal.line, 1f)
        row.addView(logo, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { leftMargin = dp(8f) })

        val names = vl()
        names.setPadding(dp(9f), 0, dp(6f), 0)
        names.addView(tv("HACKKEYS", 15f, pal.text, mono = true, bold = true).apply {
            letterSpacing = 0.16f
        })
        names.addView(tv("IME / 05", 9f, pal.muted, mono = true).apply { letterSpacing = 0.14f })
        row.addView(names, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        row.addView(langSwitch(), LinearLayout.LayoutParams(dp(52f), dp(28f)).apply { rightMargin = dp(6f) })
        row.addView(themeSwitch(), LinearLayout.LayoutParams(dp(76f), dp(28f)))
        return row
    }

    private fun menuButton(): View {
        val box = FrameLayout(this).apply {
            background = pressable(0x00000000, 10f, Themes.alpha(pal.text, 14))
            isClickable = true
            contentDescription = s("Menü", "Menu")
            setOnClickListener { openDrawer() }
        }
        val lines = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        for (i in 0 until 3) {
            val lp = LinearLayout.LayoutParams(dp(16f), dp(1.8f))
            if (i > 0) lp.topMargin = dp(3.5f)
            lines.addView(View(this).apply { setBackgroundColor(pal.text) }, lp)
        }
        box.addView(lines, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.CENTER })
        return box
    }

    /** Two-cell segmented control: used for the flag pair and the sun/moon pair. */
    private fun segment(
        count: Int,
        selected: Int,
        describe: (Int) -> String,
        cell: (Int) -> View,
        onPick: (Int) -> Unit,
    ): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = rounded(pal.raised, 8f, pal.line, 1f)
            setPadding(dp(2f), dp(2f), dp(2f), dp(2f))
        }
        for (i in 0 until count) {
            val holder = FrameLayout(this).apply {
                isClickable = true
                isFocusable = true
                isSelected = i == selected
                contentDescription = describe(i)
                background = if (i == selected)
                    rounded(Themes.alpha(pal.accent, if (pal.light) 40 else 24), 6f)
                else null
                setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
                setOnClickListener { onPick(i) }
            }
            holder.addView(cell(i), FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
            ))
            box.addView(holder, LinearLayout.LayoutParams(dp(24f), ViewGroup.LayoutParams.MATCH_PARENT))
        }
        return box
    }

    private fun langSwitch(): View = segment(
        count = 2,
        selected = if (isTr) 0 else 1,
        describe = { i -> if (i == 0) s("Türkçe", "Turkish") else s("İngilizce", "English") },
        cell = { i -> FlagView(this, if (i == 0) "tr" else "uk") },
        onPick = { i ->
            val lang = if (i == 0) "tr" else "en"
            if (prefs.uiLang != lang) {
                prefs.uiLang = lang
                refresh()
                fadeIn()
            }
        },
    )

    private fun themeSwitch(): View {
        val mode = prefs.appMode
        val sel = when (mode) {
            "light" -> 0
            "dark" -> 1
            else -> 2
        }
        return segment(
            count = 3,
            selected = sel,
            describe = { i ->
                when (i) {
                    0 -> s("Açık tema", "Light theme")
                    1 -> s("Koyu tema", "Dark theme")
                    else -> s("Otomatik tema", "Automatic theme")
                }
            },
            cell = { i ->
                val active = i == sel
                ModeIconView(
                    this,
                    sun = i == 0,
                    tint = if (active) pal.accent else pal.muted,
                    auto = i == 2,
                )
            },
            onPick = { i ->
                val next = when (i) {
                    0 -> "light"
                    1 -> "dark"
                    else -> "auto"
                }
                if (prefs.appMode != next) {
                    prefs.appMode = next
                    refresh()
                    fadeIn()
                }
            },
        )
    }

    private fun hero(): View {
        val box = vl()
        box.setPadding(0, dp(2f), 0, 0)
        box.addView(tv(s("CEBİNDE BİR TERMİNAL.", "A TERMINAL IN YOUR POCKET."), 9f, pal.muted, mono = true, bold = true).apply {
            letterSpacing = 0.18f
        })
        box.addView(space(7f))
        val title = tv(s("Yaz. Kaydır.\nTerminalde kal.", "Type. Swipe.\nStay in the terminal."), 29f, pal.text, mono = false, bold = true)
        title.setLineSpacing(dpf(2f), 1f)
        box.addView(title)
        box.addView(space(9f))
        val sub = tv(
            s(
                "Sessiz, hızlı ve tamamen yerel bir hacker klavyesi. " +
                    "Sunucu yok, reklam yok, ağ izni yok.",
                "A quiet, fast, fully local hacker keyboard. " +
                    "No server, no ads, no network permission.",
            ),
            13f, pal.muted,
        )
        sub.setLineSpacing(dpf(2f), 1f)
        box.addView(sub)
        box.addView(space(16f))

        val preview = FrameLayout(this)
        // The mini keyboard must show the real keyboard theme, not the app's
        // light/dark override, otherwise the preview lies about the keyboard.
        val kb = prefs.palette()
        preview.background = rounded(pal.surface, 14f, pal.line, 1f)
        preview.setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
        val mini = MiniKeyboardView(this).apply { palette = kb }
        preview.addView(mini, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(92f),
        ).apply { topMargin = dp(20f) })
        val cap = tv(
            if (prefs.layout == "trq") s("TÜRKÇE Q · YEREL", "TURKISH Q · LOCAL")
            else s("QWERTY · YEREL", "QWERTY · LOCAL"),
            8.5f, pal.muted, mono = true,
        )
        cap.letterSpacing = 0.12f
        preview.addView(cap, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.TOP or Gravity.START })
        val theme = tv(kb.name.uppercase(), 8.5f, kb.accent, mono = true, bold = true)
        theme.letterSpacing = 0.12f
        preview.addView(theme, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.TOP or Gravity.END })
        box.addView(preview)
        return box
    }

    // ------------------------------------------------------------------ setup

    private fun keyboardStatus(): View {
        val col = vl()
        val enabled = imeEnabled()
        val selected = imeSelected()
        val mic = micGranted()
        val done = listOf(enabled, selected, mic).count { it }

        val head = hl()
        head.addView(tv(
            s("KLAVYE DURUMU", "KEYBOARD STATUS"),
            9f, pal.muted, mono = true, bold = true,
        ).apply { letterSpacing = 0.14f }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val status = tv("$done/3", 9f, if (done == 3) pal.accent else pal.muted, mono = true, bold = true)
        status.gravity = Gravity.CENTER
        status.background = rounded(if (done == 3) Themes.alpha(pal.accent, 18) else pal.raised, 20f, pal.line, 1f)
        status.setPadding(dp(9f), dp(3f), dp(9f), dp(3f))
        head.addView(status)
        col.addView(head)
        col.addView(space(7f))

        col.addView(step(
            1, s("Klavyeyi etkinleştir", "Enable the keyboard"),
            s("Sistem ayarlarında HackKeys'i aç.", "Turn HackKeys on in system settings."),
            enabled, if (enabled) s("TAMAM", "DONE") else s("AÇ", "OPEN"),
        ) { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })

        col.addView(step(
            2, s("HackKeys'i seç", "Select HackKeys"),
            s("Aktif klavye olarak HackKeys'i seç.", "Pick HackKeys as the active keyboard."),
            selected, if (selected) s("TAMAM", "DONE") else s("SEÇ", "PICK"),
        ) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        col.addView(step(
            3, s("Mikrofon izni", "Microphone"),
            s("Sesle yazma için isteğe bağlı.", "Optional, for voice typing."),
            mic, if (mic) s("TAMAM", "DONE") else s("İZİN", "ALLOW"),
        ) {
            if (!mic) requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7)
            else toast(s("Mikrofon izni zaten açık", "Microphone permission is already granted"))
        })
        return col
    }

    private fun step(index: Int, title: String, desc: String, done: Boolean, action: String, onClick: () -> Unit): View {
        val row = hl()
        row.background = pressable(pal.surface, 12f, Themes.blend(pal.surface, pal.accent, 0.08f), pal.line)
        row.setPadding(dp(10f), dp(11f), dp(9f), dp(11f))
        row.buttonRole("$title. $desc. $action")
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
        col.addView(sectionLabel("01", s("DENE", "TRY")))
        val box = card(pal, 14f)
        val head = hl()
        head.addView(tv(s("DENEME ALANI", "PLAYGROUND"), 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val open = tv(s("KLAVYEYİ AÇ", "OPEN KEYBOARD"), 9f, pal.accent, mono = true, bold = true)
        open.setPadding(dp(8f), dp(5f), dp(8f), dp(5f))
        open.background = pressable(Themes.alpha(pal.accent, 14), 7f, Themes.alpha(pal.accent, 30))
        head.addView(open)
        box.addView(head)
        box.addView(space(8f))

        val field = EditText(this)
        field.hint = s("> buraya dokun ve yaz…", "> tap here and type…")
        field.setTextColor(pal.text)
        field.setHintTextColor(Themes.alpha(pal.muted, 225))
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
            s(
                "İpucu: boşluk tuşunda kaydır → imleç. Sil tuşunu sola kaydır → kelime sil.",
                "Tip: drag on space → cursor. Swipe the delete key left → delete word.",
            ),
            10f, Themes.alpha(pal.muted, 225), mono = false,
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
        col.addView(sectionLabel("02", s("GÖRÜNÜM", "STYLE")))
        val grid = GridLayout(this).apply { columnCount = 2 }
        for (theme in Themes.all) {
            val cell = vl()
            val selected = theme.id == prefs.theme
            cell.setPadding(dp(7f), dp(7f), dp(7f), dp(7f))
            cell.background = if (selected)
                rounded(Themes.alpha(pal.accent, if (pal.light) 26 else 12), 12f, pal.accent, 1f)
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
            cell.isFocusable = true
            cell.isSelected = selected
            cell.contentDescription = s("${theme.name} teması", "${theme.name} theme")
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
            dot.isFocusable = true
            dot.isSelected = prefs.accent == c
            dot.contentDescription = if (c.isEmpty()) s("Varsayılan vurgu", "Default accent")
            else s("Vurgu rengi $c", "Accent color $c")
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

        val layoutRow = card(pal, 12f)
        layoutRow.addView(tv(s("DÜZEN", "LAYOUT"), 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        val chips = hl()
        chips.setPadding(0, dp(6f), 0, 0)
        for ((id, name) in listOf("qwerty" to "QWERTY", "trq" to s("TÜRKÇE Q", "TURKISH Q"))) {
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
        opts.addView(toggle(s("Kelime önerileri", "Word suggestions"), prefs.suggestions) { prefs.suggestions = it })
        opts.addView(toggle(s("Otomatik düzeltme", "Autocorrect"), prefs.autocorrect) { prefs.autocorrect = it })
        opts.addView(toggle(s("Kaydırarak yaz", "Swipe typing"), prefs.glide) { prefs.glide = it })
        opts.addView(toggle(s("Pano geçmişi", "Clipboard history"), prefs.clipHistory) { prefs.clipHistory = it })
        opts.addView(toggle(s("Tuş sesi", "Key sound"), prefs.sound) { prefs.sound = it })
        opts.addView(toggle(s("Titreşim", "Vibration"), prefs.vibrate) { prefs.vibrate = it })
        col.addView(opts)
        return col
    }

    /** Key height lives with the visual settings, not with the behaviour toggles. */
    private fun sizeCard(): View {
        val size = card(pal, 12f)
        size.addView(tv(s("TUŞ YÜKSEKLİĞİ", "KEY HEIGHT"), 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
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
        box.addView(tv(s("KISAYOLLAR", "SHORTCUTS"), 9f, pal.muted, mono = true, bold = true).apply { letterSpacing = 0.14f })
        val tips = if (isTr) listOf(
            "boşluk + kaydır" to "imleci harf harf gezdir",
            "sil tuşu + sola kaydır" to "son kelimeyi sil",
            "tuşu basılı tut" to "aksenli ve alternatif karakterler",
            "boşluğa çift dokun" to "nokta ve boşluk",
            "FN katmanı" to "F1–F12, Ctrl kombinasyonları, oklar",
        ) else listOf(
            "drag on space" to "walk the cursor letter by letter",
            "swipe delete left" to "delete the last word",
            "hold a key" to "accented and alternate characters",
            "double-tap space" to "period and space",
            "FN layer" to "F1–F12, Ctrl combos, arrows",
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
            label = text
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
        box.addView(tv(s("GİZLİLİK", "PRIVACY"), 9.5f, pal.accent, mono = true, bold = true).apply { letterSpacing = 0.14f })
        box.addView(space(7f))
        box.addView(tv(s("Ağ izni yok.", "No network permission."), 18f, pal.text, mono = false, bold = true))
        box.addView(space(4f))
        box.addView(tv(
            s(
                "Klavye hiçbir veri göndermez. Öğrenilen kelimeler, pano ve kısayollar " +
                    "yalnızca cihazda saklanır; Android yedeğine de dahil edilmez. " +
                    "Android manifestinde INTERNET izni bulunmaz. Sesle yazma sistem " +
                    "tanıma motorunu kullanır ve motor sesi buluta gönderebilir.",
                "The keyboard never sends data. Learned words, clipboard and shortcuts " +
                    "stay on the device and are excluded from Android backup. The manifest " +
                    "has no INTERNET permission. Voice typing uses the system recognizer, " +
                    "which may send audio to the cloud.",
            ),
            12f, pal.muted,
        ).apply { setLineSpacing(dpf(2f), 1f) })
        return box
    }

    private fun footer(): View {
        val col = vl()
        col.gravity = Gravity.CENTER_HORIZONTAL
        col.addView(tv("HACKKEYS $appVersion", 9f, pal.muted, mono = true).apply { letterSpacing = 0.18f })
        col.addView(space(3f))
        col.addView(tv(s("MIT · yerel · reklamsız", "MIT · local · no ads"), 9f, Themes.alpha(pal.muted, 215), mono = true))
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

    private companion object {
        const val RC_BACKUP = 11
        const val RC_RESTORE = 12
    }

    /** Scrolls its content but never grows past [maxHeightPx], so sheets hug short content. */
    private class CappedScrollView(context: android.content.Context) : ScrollView(context) {
        var maxHeightPx = 0

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val cap = maxHeightPx
            if (cap > 0) {
                super.onMeasure(
                    widthMeasureSpec,
                    View.MeasureSpec.makeMeasureSpec(cap, View.MeasureSpec.AT_MOST),
                )
            } else {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            }
        }
    }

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
