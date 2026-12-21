package dev.hackkeys

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.Build
import android.text.InputFilter
import android.text.InputType
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import dev.hackkeys.core.Prefs
import dev.hackkeys.core.Tools
import dev.hackkeys.ui.buttonRole
import dev.hackkeys.ui.dp
import dev.hackkeys.ui.pressable
import dev.hackkeys.ui.tv
import dev.hackkeys.ui.vl
import java.util.Locale

/** Explicit-input offline workspace. Nothing is read from the clipboard automatically. */
class ToolsActivity : Activity() {
    private lateinit var input: EditText
    private lateinit var output: TextView
    private lateinit var status: TextView
    private lateinit var picker: Spinner
    private var resultText = ""
    private var running = false
    private var destroyed = false
    private val worker = java.util.concurrent.Executors.newSingleThreadExecutor()
    private lateinit var prefs: Prefs
    private fun s(tr: String, en: String) = if (prefs.uiLang == "en") en else tr

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        if (prefs.secureScreen) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        val pal = prefs.appPalette()
        val body = vl().apply {
            setPadding(dp(20f), dp(20f), dp(20f), dp(28f))
            setBackgroundColor(pal.bg)
        }
        fun button(text: String, action: () -> Unit) {
            body.addView(tv(text, 14f, pal.text).apply {
                minHeight = dp(48f)
                setPadding(dp(12f), dp(12f), dp(12f), dp(12f))
                background = pressable(pal.raised, 12f, pal.surface, pal.line)
                buttonRole(text)
                setOnClickListener { action() }
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(8f)
            })
        }
        button(s("Geri", "Back")) { finish() }
        body.addView(tv(s("Çevrimdışı araçlar", "Offline tools"), 26f, pal.text, bold = true))
        body.addView(tv(s("Metin yalnız bu ekranda işlenir. Panoyu okumak ve sonucu kopyalamak senin seçimin.",
            "Text is processed on this screen. Clipboard reading and copying are explicit actions."), 14f, pal.muted))
        picker = Spinner(this)
        val names = Tools.all.map { if (prefs.uiLang == "en") it.en else it.tr }
        picker.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        picker.contentDescription = s("Araç seç", "Choose tool")
        body.addView(picker, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56f)))
        input = EditText(this).apply {
            hint = s("İşlenecek metin", "Input text")
            contentDescription = hint
            setTextColor(pal.text)
            setHintTextColor(pal.muted)
            setTextSize(16f)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            filters = arrayOf(InputFilter.LengthFilter(100_000))
            minLines = 4
            maxLines = 10
            isSaveEnabled = false
        }
        body.addView(input)
        button(s("Panodan al", "Read clipboard")) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val text = runCatching { clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() }.getOrNull()
            if (text != null && text.length <= 100_000) input.setText(text)
            else Toast.makeText(this, s("Pano boş veya metin çok uzun", "Clipboard empty or text too long"), Toast.LENGTH_SHORT).show()
        }
        status = tv("", 14f, pal.muted).apply { accessibilityLiveRegion = android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE }
        button(s("Çalıştır", "Run")) {
            if (!running) {
                running = true
                val tool = Tools.all[picker.selectedItemPosition]
                val source = if (tool.requiresInput) input.text.toString() else ""
                status.text = s("İşleniyor…", "Processing…")
                val locale = if (prefs.isTurkishLayout()) Locale("tr") else Locale.ROOT
                worker.execute {
                    val result = Tools.execute(tool.id, source, locale)
                    runOnUiThread {
                        if (!destroyed) {
                            running = false
                            result.onSuccess {
                                resultText = it
                                output.text = it
                                status.text = s("Sonuç hazır", "Result ready")
                            }.onFailure {
                                status.text = s("Dönüştürülemedi. Girişi kontrol et; önceki sonuç korundu.",
                                    "Conversion failed. Check the input; previous result was kept.")
                            }
                        }
                    }
                }
            }
        }
        body.addView(status)
        output = tv("", 16f, pal.text, mono = true).apply {
            setTextIsSelectable(true)
            isSaveEnabled = false
            contentDescription = s("Sonuç", "Result")
        }
        body.addView(output)
        button(s("Sonucu kopyala", "Copy result")) {
            if (resultText.isNotEmpty()) {
                (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                    .setPrimaryClip(ClipData.newPlainText("HackKeys", resultText))
                Toast.makeText(this, s("Kopyalandı", "Copied"), Toast.LENGTH_SHORT).show()
            }
        }
        button(s("Sonucu girişe taşı", "Use result as input")) {
            if (resultText.length <= 100_000) input.setText(resultText)
        }
        button(s("Metinleri temizle", "Clear text")) {
            if (!running) { input.setText(""); resultText = ""; output.text = ""; status.text = "" }
        }
        body.addView(tv(s("JWT çözme imza doğrulamaz. MD5 güvenli parola özeti değildir. Shell tırnaklama tek argüman içindir.",
            "JWT decoding does not verify signatures. MD5 is not a secure password hash. Shell quoting protects one argument."), 14f, pal.muted))
        val scroll = ScrollView(this).apply { addView(body) }
        if (Build.VERSION.SDK_INT >= 30) {
            scroll.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                val keyboard = insets.getInsets(WindowInsets.Type.ime())
                view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
                insets
            }
        }
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        if (prefs.secureScreen) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun onDestroy() {
        destroyed = true
        worker.shutdownNow()
        super.onDestroy()
    }
}
