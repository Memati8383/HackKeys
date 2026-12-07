package dev.hackkeys;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;


/**
 * HackKeys 4.0 — tek dosya.
 * Arayüz dilleri: Türkçe, İngilizce.
 */
public class MainActivity extends Activity {

    static final String ACT_VOICE = "dev.hackkeys.VOICE";
    static final String ACT_SHOT = "dev.hackkeys.SHOT";
    static final String ACT_BG = "dev.hackkeys.BG";
    static final int RC_BG = 21;
    static final int M = ViewGroup.LayoutParams.MATCH_PARENT, W = ViewGroup.LayoutParams.WRAP_CONTENT;

    // id, ad, bg, tuş, basılı, vurgu, yazı, mod arka planı
    static final String[][] TH = {
        {"terminal", "Terminal",      "#05080A", "#0E1A14", "#1B4030", "#22FF88", "#7BFFB0", "#123524"},
        {"matrix",   "Matrix",        "#000000", "#07130A", "#0F2A16", "#00FF41", "#39FF6A", "#0C2414"},
        {"amber",    "Amber CRT",     "#0A0705", "#1A1208", "#3A2A10", "#FFB000", "#FFC24D", "#2A1E08"},
        {"dracula",  "Dracula",       "#1E1F29", "#282A36", "#44475A", "#BD93F9", "#F8F8F2", "#3A3C4E"},
        {"nord",     "Nord",          "#2E3440", "#3B4252", "#4C566A", "#88C0D0", "#ECEFF4", "#434C5E"},
        {"gruvbox",  "Gruvbox",       "#1D2021", "#3C3836", "#504945", "#FABD2F", "#EBDBB2", "#32302F"},
        {"tokyo",    "Tokyo Night",   "#1A1B26", "#24283B", "#414868", "#7AA2F7", "#C0CAF5", "#2F334D"},
        {"synth",    "Synthwave",     "#1A1033", "#2B1B54", "#4A2C8F", "#FF2E97", "#F6E7FF", "#3A2570"},
        {"cyber",    "Cyberpunk",     "#0D0221", "#1B0B3A", "#2F1A66", "#00F0FF", "#FCEE0A", "#240B4E"},
        {"rose",     "Rosé Pine",     "#191724", "#26233A", "#403D52", "#EBBCBA", "#E0DEF4", "#2A2740"},
        {"monokai",  "Monokai",       "#272822", "#3E3D32", "#75715E", "#A6E22E", "#F8F8F2", "#49483E"},
        {"ocean",    "Okyanus",       "#06141F", "#0B2536", "#123E5C", "#29B6F6", "#B3E5FC", "#0F3550"},
        {"blood",    "Kan Kırmızı",   "#0A0000", "#1A0505", "#3D0B0B", "#FF1744", "#FF8A80", "#2A0707"},
        {"amoled",   "AMOLED",        "#000000", "#0D0D0D", "#262626", "#FFFFFF", "#E6E6E6", "#1F1F1F"},
        {"light",    "Buz Mavisi",    "#ECEFF1", "#FFFFFF", "#CFD8DC", "#0091EA", "#102027", "#B2EBF2"},
        {"sakura",   "Sakura",        "#FFF0F5", "#FFFFFF", "#F8BBD0", "#D81B60", "#4A1428", "#FCE4EC"},
        {"solar",    "Solarized",     "#FDF6E3", "#EEE8D5", "#D6CFB8", "#268BD2", "#586E75", "#E3DCC4"}
    };

    // id, tr ad, en ad, üst, alt, parçacık
    static final String[][] ANIM = {
        {"off",       "Kapalı",         "Off",              "#000000", "#000000", "off"},
        {"newyear",   "Yılbaşı",        "New Year",         "#071426", "#10406E", "snow"},
        {"ramazan",   "Ramazan",        "Ramadan",          "#0B0A20", "#2A1F5E", "star"},
        {"kandil",    "Kandil",         "Kandil",           "#150B22", "#3A1F5E", "dot"},
        {"kurban",    "Kurban Bayramı", "Eid al-Adha",      "#08170F", "#1E5B3A", "star"},
        {"nisan23",   "23 Nisan",       "23 April",         "#2A0A12", "#8E1020", "confetti"},
        {"mayis19",   "19 Mayıs",       "19 May",           "#0A1420", "#0F3D63", "confetti"},
        {"ekim29",    "29 Ekim",        "29 October",       "#1A0308", "#A50E1E", "confetti"},
        {"agustos30", "30 Ağustos",     "30 August",        "#0A0F1A", "#1C3E6B", "confetti"}
    };

    static final String[][] LANGS = {{"tr", "🇹🇷", "Türkçe"}, {"en", "🇬🇧", "English"}};
    static final String[][] VOICE_LANGS = {{"tr-TR", "🇹🇷 TR"}, {"en-US", "🇺🇸 EN-US"}, {"en-GB", "🇬🇧 EN-GB"}};

    // anahtar, tr, en
    static final String[][] STR = {
        {"nav_home", "Ana sayfa", "Home"},
        {"nav_look", "Görünüm", "Appearance"},
        {"nav_voice", "Sesle yazma", "Voice typing"},
        {"nav_help", "Yardım", "Help"},
        {"app_sub", "Terminal ve hızlı yazım için kendi klavyen", "Your own keyboard for terminals and fast typing"},
        {"setup", "Kurulum", "Setup"},
        {"step_enable", "Klavyeyi etkinleştir", "Enable the keyboard"},
        {"step_select", "HackKeys'i seç", "Select HackKeys"},
        {"step_mic", "Mikrofon izni (sesle yazma)", "Microphone permission (voice typing)"},
        {"step_media", "Ekran görüntüsü izni (panoya kopyalama)", "Screenshot access (copy to clipboard)"},
        {"done", "Tamam", "Done"},
        {"open", "Aç", "Open"},
        {"grant", "İzin ver", "Grant"},
        {"test_title", "Deneme alanı", "Try it out"},
        {"test_hint", "Buraya dokun ve yaz…", "Tap here and type…"},
        {"tip", "Tüm ayarlar klavyedeki ⚙ düğmesinde.", "All settings live behind the ⚙ button on the keyboard."},
        {"sec_theme", "Tema", "Theme"},
        {"sec_accent", "Vurgu rengi", "Accent color"},
        {"sec_bg", "Arka plan fotoğrafı", "Background photo"},
        {"sec_anim", "Animasyonlu tema", "Animated theme"},
        {"sec_keys", "Tuşlar", "Keys"},
        {"sec_size", "Boyut", "Size"},
        {"sec_layout", "Düzen", "Layout"},
        {"sec_opts", "Seçenekler", "Options"},
        {"sec_float", "Yüzen klavye", "Floating keyboard"},
        {"sec_split", "Bölünmüş klavye", "Split keyboard"},
        {"sec_onehand", "Tek el modu", "One-hand mode"},
        {"sec_bar", "Araç çubuğu", "Toolbar"},
        {"sec_voice_lang", "Dikte dili", "Dictation language"},
        {"sec_voice_opts", "Seçenekler", "Options"},
        {"sec_typing", "Yazım", "Typing"},
        {"sec_suggest", "Öneriler", "Suggestions"},
        {"sec_timing", "Zamanlama", "Timing"},
        {"sec_sound", "Ses", "Sound"},
        {"sec_vibrate", "Titreşim", "Vibration"},
        {"sec_shot", "Ekran görüntüsü", "Screenshots"},
        {"sec_clip", "Pano", "Clipboard"},
        {"sec_short", "Metin kısayolları", "Text shortcuts"},
        {"sec_maint", "Bakım", "Maintenance"},
        {"sec_backup", "Yedek", "Backup"},
        {"sec_reset", "Sıfırla", "Reset"},
        {"lbl_theme", "Tema", "Theme"},
        {"lbl_accent", "Vurgu rengi", "Accent color"},
        {"lbl_style", "Tuş stili", "Key style"},
        {"lbl_font", "Yazı tipi", "Font"},
        {"lbl_layout", "Düzen", "Layout"},
        {"lbl_height", "Tuş yüksekliği", "Key height"},
        {"lbl_gap", "Tuş aralığı", "Key gap"},
        {"lbl_pad", "Alt boşluk", "Bottom gap"},
        {"lbl_radius", "Köşe yuvarlaklığı", "Corner radius"},
        {"lbl_fontsize", "Yazı boyutu", "Font size"},
        {"lbl_toprow", "Terminal satırı", "Terminal row"},
        {"lbl_cursor", "İmleç ok satırı", "Cursor arrow row"},
        {"lbl_floatw", "Yüzen klavye genişliği", "Floating keyboard width"},
        {"lbl_ohw", "Tek el klavye genişliği", "One-hand keyboard width"},
        {"lbl_zoom", "Yakınlaştır", "Zoom"},
        {"lbl_bgx", "Yatay kaydır", "Shift horizontally"},
        {"lbl_bgy", "Dikey kaydır", "Shift vertically"},
        {"lbl_dim", "Karartma", "Dim"},
        {"lbl_keyalpha", "Tuş saydamlığı", "Key transparency"},
        {"lbl_density", "Yoğunluk", "Density"},
        {"lbl_volume", "Ses seviyesi", "Volume"},
        {"lbl_vibms", "Süre", "Duration"},
        {"lbl_longms", "Uzun basma süresi", "Long-press delay"},
        {"lbl_repdelay", "Tekrar başlangıcı", "Repeat start"},
        {"lbl_repms", "Tekrar aralığı", "Repeat interval"},
        {"lbl_shotwin", "Öneri çubuğunda kalma süresi", "Time in suggestion bar"},
        {"style_fill", "Dolgu", "Filled"},
        {"style_outline", "Çerçeve", "Outline"},
        {"style_gradient", "Degrade", "Gradient"},
        {"top_auto", "Otomatik", "Auto"},
        {"top_on", "Hep açık", "Always on"},
        {"top_off", "Kapalı", "Off"},
        {"split_auto", "Otomatik", "Auto"},
        {"split_on", "Hep", "Always"},
        {"split_off", "Kapalı", "Off"},
        {"cursor_off", "Kapalı", "Off"},
        {"cursor_auto", "Terminalde", "In terminals"},
        {"cursor_on", "Hep açık", "Always on"},
        {"oh_off", "Kapalı", "Off"},
        {"oh_left", "Sola", "Left"},
        {"oh_right", "Sağa", "Right"},
        {"accent_theme", "Temanın", "Theme default"},
        {"accent_custom", "Özel ton (0 = kapalı)", "Custom hue (0 = off)"},
        {"o_compact", "Kompakt görünüm (Gboard benzeri)", "Compact layout (Gboard-like)"},
        {"o_numrow", "Ayrı sayı satırı", "Separate number row"},
        {"o_numpad", "Sayı/telefon alanlarında tuş takımı", "Numpad in number/phone fields"},
        {"o_caps", "Shift'te harfler büyük görünsün", "Uppercase letters while shifted"},
        {"o_spacelabel", "Boşluk tuşunda düzen adı", "Layout name on spacebar"},
        {"o_hints", "Üst satırda rakam ipuçları", "Digit hints on top row"},
        {"o_glide", "Harflerin üzerinden kaydırarak yaz", "Swipe typing"},
        {"o_trail", "Parmak izi çizgisi", "Gesture trail"},
        {"o_autocap", "Otomatik büyük harf", "Auto capitalize"},
        {"o_autocorrect", "Otomatik düzeltme", "Auto correct"},
        {"o_dsp", "Çift boşluk = nokta", "Double space = period"},
        {"o_swipecursor", "Boşlukta kaydır = imleç", "Swipe on space = cursor"},
        {"o_preview", "Tuş önizleme balonu", "Key preview bubble"},
        {"o_swipedel", "⌫'yi sola kaydır = kelime sil", "Swipe ⌫ left = delete word"},
        {"o_suggest", "Kelime önerisi çubuğu", "Suggestion bar"},
        {"o_nextword", "Sonraki kelime tahmini", "Next-word prediction"},
        {"o_learn", "Yazdığım kelimeleri öğren", "Learn my words"},
        {"o_sound", "Tuş sesi", "Key sound"},
        {"o_vibrate", "Titreşim", "Vibration"},
        {"o_toolbar", "Araç çubuğunu göster", "Show toolbar"},
        {"o_navpad", "Sistem düğmeleri için alt boşluk", "Bottom gap for system buttons"},
        {"o_float", "Yüzen klavye", "Floating keyboard"},
        {"o_shotauto", "Yeni ekran görüntüsünü panoya kopyala", "Copy new screenshots to clipboard"},
        {"o_voicecont", "Sürekli dinle", "Keep listening"},
        {"o_voicespace", "Sonuna boşluk ekle", "Append a space"},
        {"o_voicepartial", "Konuşurken canlı yazdır", "Show live partial text"},
        {"o_voiceoffline", "Çevrimdışı tercih et", "Prefer offline"},
        {"o_voicecmds", "Sesli noktalama", "Spoken punctuation"},
        {"o_voiceclose", "Bitince klavyeye dön", "Return to keyboard when done"},
        {"o_emojifilter", "Desteklenmeyen emojileri gizle", "Hide unsupported emoji"},
        {"note_navpad", "Gizle ⌄ ve dil 🌐 düğmeleri alt tuşların üstüne binerse bunu açık bırak.", "Keep on if the ⌄ and 🌐 buttons overlap your bottom row."},
        {"note_float", "Üstteki ⠿ çubuğundan sürükle, ⇱ ile kapat. Konum hatırlanır.", "Drag by the ⠿ bar, close with ⇱. Position is remembered."},
        {"note_split", "Otomatik = yalnızca yatay çevrimde.", "Auto = landscape only."},
        {"note_bg", "Fotoğraf ekranı kaplar; bu değerlerle kırpma ve okunurluk ayarlanır.", "The photo fills the screen; these values control crop and legibility."},
        {"note_anim", "Bayram ve yılbaşı temaları arka planda parçacık çizer. Fotoğrafla birlikte çalışır.", "Holiday themes draw particles behind the keys. Works alongside a photo."},
        {"note_pins", "Pano panelinde uzun bas: sabitle/kaldır. Sabitler sınırdan etkilenmez.", "Long-press in the clipboard panel to pin/unpin. Pinned items ignore the cap."},
        {"note_short", "Panoya 'tetik=genişleme' yazıp düğmeye bas. Listede uzun bas: sil.", "Put 'trigger=expansion' on the clipboard, then press the button. Long-press in the list to delete."},
        {"note_shot", "🖼 düğmesine dokun: yapıştır. Basılı tut: önizle.", "Tap 🖼 to paste. Long-press to preview."},
        {"note_learned", "HackKeys ağ izni istemez. Tüm veriler cihazda kalır.", "HackKeys needs no network. All data stays on device."},
        {"mic_ok", "Mikrofon izni verildi", "Microphone access granted"},
        {"mic_no", "Mikrofon izni yok", "No microphone access"},
        {"btn_pick", "Fotoğraf seç", "Pick a photo"},
        {"btn_pick_change", "Fotoğrafı değiştir", "Change photo"},
        {"btn_pick_remove", "Fotoğrafı kaldır", "Remove photo"},
        {"btn_mic", "Mikrofon iznini ver", "Grant microphone access"},
        {"btn_media", "Medya iznini ver", "Grant media access"},
        {"btn_media_ok", "Medya izni verildi", "Media access granted"},
        {"btn_picker", "Klavye seçiciyi aç", "Open keyboard picker"},
        {"btn_app", "Uygulamayı aç", "Open app"},
        {"btn_clearsnips", "Snippet'larımı sil", "Delete my snippets"},
        {"btn_clearwords", "Öğrenilen kelimeleri sil", "Delete learned words"},
        {"btn_clips", "Panoyu temizle (sabitler kalır)", "Clear clipboard (pins kept)"},
        {"btn_pins", "Sabitleri sil", "Delete pins"},
        {"btn_export", "Ayarları panoya yedekle", "Back up settings to clipboard"},
        {"btn_import", "Panodan ayarları geri yükle", "Restore settings from clipboard"},
        {"btn_reset", "Tüm ayarları sıfırla", "Reset all settings"},
        {"btn_reset_sure", "Emin misin? Tekrar dokun", "Sure? Tap again"},
        {"btn_addshort", "Panodan ekle (tetik=genişleme)", "Add from clipboard (trigger=expansion)"},
        {"help_title", "Nasıl kullanılır", "How to use"},
        {"help_body",
            "• ⚙ ayarlar: sol raydan bölüm seç.\n"
            + "• 🎤 dikte • 📋 pano • {} komutlar • ☺ emoji • ⇆ tek el • 🖼 son ekran görüntüsü.\n"
            + "• Harflerin üzerinden kaydırarak kelime yaz.\n"
            + "• Harfe uzun bas, üstteki harfe/rakama sürükle.\n"
            + "• ?123 → semboller → FN (F1–F12, ^C…) → harfler. Uzun bas: ayarlar.\n"
            + "• ⇧ uzun bas: Caps Lock. Ctrl/Alt uzun bas: kilitle.\n"
            + "• Boşlukta kaydır: imleç. ⌫'yi sola kaydır: kelime sil.",
            "• ⚙ settings: pick a section from the left rail.\n"
            + "• 🎤 dictation • 📋 clipboard • {} commands • ☺ emoji • ⇆ one-handed • 🖼 latest screenshot.\n"
            + "• Swipe across letters to type a word.\n"
            + "• Long-press a letter, drag to an accent/digit.\n"
            + "• ?123 → symbols → FN (F1–F12, ^C…) → letters. Long-press for settings.\n"
            + "• Long-press ⇧ for Caps Lock, Ctrl/Alt to lock.\n"
            + "• Swipe on space for cursor. Swipe ⌫ left to delete a word."},
        {"language", "Dil", "Language"},
        {"menu_pages", "Sayfalar", "Pages"},
        {"menu_actions", "Hızlı işlemler", "Quick actions"},
        {"dark", "Koyu tema", "Dark theme"},
        {"light", "Açık tema", "Light theme"}
    };

    private boolean permMode, pickMode, dark, drawerOpen, tracking;
    private int page, langIdx, cBg, cSurface, cCard, cLine, cTx, cSub, cAc, cOnAc;
    private float tx0, ty0;
    private FrameLayout root;
    private LinearLayout pageHost, navBar, drawer;
    private View scrim;
    private TextView titleTv;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("hackkeys", MODE_PRIVATE); }
    static SharedPreferences sp(Context c) { return c.getSharedPreferences("hackkeys", MODE_PRIVATE); }



    static int blend(int a, int b, float t) {
        return Color.rgb(
            (int) (Color.red(a) * (1 - t) + Color.red(b) * t),
            (int) (Color.green(a) * (1 - t) + Color.green(b) * t),
            (int) (Color.blue(a) * (1 - t) + Color.blue(b) * t));
    }

    static int al(int c, int a) { return Color.argb(a, Color.red(c), Color.green(c), Color.blue(c)); }

    private String t(String key) {
        for (String[] r : STR) if (r[0].equals(key)) return r[langIdx + 1];
        return key;
    }

    @Override protected void onCreate(Bundle b) {
        permMode = getIntent().getBooleanExtra("perm", false);
        pickMode = getIntent().getBooleanExtra("pick", false);
        if (permMode || pickMode) setTheme(android.R.style.Theme_Translucent_NoTitleBar);
        super.onCreate(b);
        if (permMode) {
            if ("media".equals(getIntent().getStringExtra("perm_kind"))) {
                boolean t33 = Build.VERSION.SDK_INT >= 33 && getApplicationInfo().targetSdkVersion >= 33;
                requestPermissions(new String[]{t33 ? "android.permission.READ_MEDIA_IMAGES"
                        : Manifest.permission.READ_EXTERNAL_STORAGE}, 9);
            } else requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
            return;
        }
        if (pickMode) {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            try { startActivityForResult(i, RC_BG); } catch (Exception e) { finish(); }
            return;
        }
        buildUi();
    }

    @Override protected void onActivityResult(int rc, int res, Intent data) {
        super.onActivityResult(rc, res, data);
        if (rc != RC_BG) return;
        if (res == RESULT_OK && data != null && data.getData() != null) {
            Uri u = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
            prefs(this).edit().putString("bg_uri", u.toString()).apply();
            Intent b = new Intent(ACT_BG);
            b.setPackage(getPackageName());
            sendBroadcast(b);
        }
        finish();
    }

    @Override public void onRequestPermissionsResult(int rc, String[] perms, int[] res) {
        super.onRequestPermissionsResult(rc, perms, res);
        boolean ok = res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED;
        if (permMode) {
            if (ok) {
                Intent i = new Intent(rc == 9 ? ACT_SHOT : ACT_VOICE);
                i.setPackage(getPackageName());
                sendBroadcast(i);
            }
            finish();
        } else if (root != null) refresh();
    }

    @Override protected void onResume() {
        super.onResume();
        if (!permMode && !pickMode && root != null) refresh();
    }

    @Override public void onBackPressed() {
        if (drawerOpen) closeDrawer(); else super.onBackPressed();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (root != null && !permMode && !pickMode) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tx0 = e.getRawX();
                    ty0 = e.getRawY();
                    tracking = drawerOpen || tx0 < dp(24);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (tracking) {
                        float dx = e.getRawX() - tx0, dy = Math.abs(e.getRawY() - ty0);
                        if (!drawerOpen && dx > dp(60) && dy < dx / 2) { openDrawer(); tracking = false; }
                        else if (drawerOpen && dx < -dp(60) && dy < -dx / 2) { closeDrawer(); tracking = false; }
                    }
                    break;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    // ---------- palet ----------

    @SuppressWarnings("deprecation")
    private void palette() {
        SharedPreferences p = prefs(this);
        dark = p.getBoolean("app_dark", true);
        langIdx = "en".equals(p.getString("ui_lang", "tr")) ? 1 : 0;
        if (dark) {
            cBg = 0xFF0B0F12; cSurface = 0xFF111A1F; cCard = 0xFF162229; cLine = 0xFF22323A;
            cTx = 0xFFEAF2F0; cSub = 0xFF8FA3A8; cAc = 0xFF22FF88; cOnAc = 0xFF03150C;
        } else {
            cBg = 0xFFF3F7F5; cSurface = 0xFFFFFFFF; cCard = 0xFFFFFFFF; cLine = 0xFFDCE5E1;
            cTx = 0xFF10201A; cSub = 0xFF5B6B66; cAc = 0xFF00A862; cOnAc = 0xFFFFFFFF;
        }
        getWindow().setStatusBarColor(cSurface);
        getWindow().setNavigationBarColor(cSurface);
        View dv = getWindow().getDecorView();
        int f = dv.getSystemUiVisibility();
        if (dark) f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; else f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26) {
            if (dark) f &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR; else f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        dv.setSystemUiVisibility(f);
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable box(int fill, float r, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(r));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView tv(String s, float size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private LinearLayout col() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout card() {
        LinearLayout c = col();
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setBackground(box(cCard, 18, cLine));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, 0, 0, dp(12));
        c.setLayoutParams(lp);
        return c;
    }

    private TextView head(String s) {
        TextView v = tv(s, 12, cAc, true);
        v.setPadding(dp(4), dp(6), 0, dp(8));
        return v;
    }

    private TextView button(String label, boolean primary, View.OnClickListener l) {
        TextView b = tv(label, 14, primary ? cOnAc : cAc, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        b.setBackground(primary ? box(cAc, 14, 0) : box(Color.TRANSPARENT, 14, cAc));
        b.setOnClickListener(l);
        return b;
    }

    private TextView chip(String s, boolean sel) {
        TextView c = tv(s, 13, sel ? cOnAc : cTx, sel);
        c.setSingleLine(true);
        c.setGravity(Gravity.CENTER);
        c.setPadding(dp(14), dp(8), dp(14), dp(8));
        c.setBackground(sel ? box(cAc, 18, 0) : box(cSurface, 18, cLine));
        return c;
    }

    private TextView swatch(String s, int fill, int color, boolean sel) {
        TextView c = tv(s, 13, color, sel);
        c.setSingleLine(true);
        c.setGravity(Gravity.CENTER);
        c.setPadding(dp(14), dp(8), dp(14), dp(8));
        GradientDrawable d = box(fill, 18, cLine);
        if (sel) d.setStroke(dp(2.5f), cAc);
        c.setBackground(d);
        return c;
    }

    private View toggle(boolean on) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(box(on ? cAc : cLine, 14, 0));
        View knob = new View(this);
        GradientDrawable kd = new GradientDrawable();
        kd.setShape(GradientDrawable.OVAL);
        kd.setColor(on ? cOnAc : cSub);
        knob.setBackground(kd);
        FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(dp(20), dp(20));
        kp.gravity = (on ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL;
        kp.setMargins(dp(4), 0, dp(4), 0);
        f.addView(knob, kp);
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(28)));
        return f;
    }

    private void rowToggle(LinearLayout c, String label, final String key, boolean def) {
        final boolean on = prefs(this).getBoolean(key, def);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(8), 0, dp(8));
        r.addView(tv(label, 15, cTx, false), new LinearLayout.LayoutParams(0, W, 1f));
        r.addView(toggle(on));
        r.setOnClickListener(v -> { prefs(this).edit().putBoolean(key, !on).apply(); refresh(); });
        c.addView(r);
    }

    private TextView round(String s) {
        TextView b = tv(s, 18, cTx, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(box(cSurface, 18, cLine));
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(36)));
        return b;
    }

    private void rowStep(LinearLayout c, String label, final String key, final int min, final int max,
                         final int st, int def, String unit) {
        final int val = prefs(this).getInt(key, def);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, dp(6), 0, dp(6));
        r.addView(tv(label, 15, cTx, false), new LinearLayout.LayoutParams(0, W, 1f));
        TextView m = round("−");
        m.setOnClickListener(v -> { prefs(this).edit().putInt(key, Math.max(min, val - st)).apply(); refresh(); });
        TextView vt = tv(val + " " + unit, 14, cAc, true);
        vt.setGravity(Gravity.CENTER);
        vt.setMinWidth(dp(64));
        TextView p = round("+");
        p.setOnClickListener(v -> { prefs(this).edit().putInt(key, Math.min(max, val + st)).apply(); refresh(); });
        r.addView(m);
        r.addView(vt);
        r.addView(p);
        c.addView(r);
    }

    private void rowChips(LinearLayout c, String label, final String key, String def, String[][] o) {
        if (label != null) {
            TextView v = tv(label, 13, cSub, false);
            v.setPadding(0, dp(12), 0, dp(6));
            c.addView(v);
        }
        Flow f = new Flow(this, dp(8));
        String cur = prefs(this).getString(key, def);
        for (final String[] x : o) {
            boolean sel = x[0].equals(cur);
            TextView ch = x[0].startsWith("#") ? swatch(x[1], cSurface, Color.parseColor(x[0]), sel) : chip(x[1], sel);
            ch.setOnClickListener(v -> { prefs(this).edit().putString(key, x[0]).apply(); refresh(); });
            f.addView(ch);
        }
        c.addView(f);
    }

    // ---------- iskelet ----------

    private void buildUi() {
        palette();
        root = new FrameLayout(this);
        root.setBackgroundColor(cSurface);
        root.setFitsSystemWindows(true);

        LinearLayout main = col();
        main.addView(topBar());
        pageHost = new LinearLayout(this);
        pageHost.setBackgroundColor(cBg);
        main.addView(pageHost, new LinearLayout.LayoutParams(M, 0, 1f));

        LinearLayout navWrap = col();
        navWrap.setBackgroundColor(cSurface);
        View line = new View(this);
        line.setBackgroundColor(cLine);
        navWrap.addView(line, new LinearLayout.LayoutParams(M, dp(1)));
        navBar = new LinearLayout(this);
        navWrap.addView(navBar, new LinearLayout.LayoutParams(M, W));
        main.addView(navWrap);
        root.addView(main, new FrameLayout.LayoutParams(M, M));

        scrim = new View(this);
        scrim.setBackgroundColor(0x99000000);
        scrim.setAlpha(0f);
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(v -> closeDrawer());
        root.addView(scrim, new FrameLayout.LayoutParams(M, M));

        drawer = drawer();
        root.addView(drawer, new FrameLayout.LayoutParams(dp(280), M));
        drawer.setTranslationX(-dp(300));
        drawerOpen = false;

        setContentView(root);
        showPage(page, false);
    }

    private TextView iconBtn(String s, int color, View.OnClickListener l) {
        TextView b = tv(s, 20, color, false);
        b.setGravity(Gravity.CENTER);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        b.setOnClickListener(l);
        return b;
    }

    private View topBar() {
        LinearLayout wrap = col();
        wrap.setBackgroundColor(cSurface);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), 0, dp(8), 0);
        bar.addView(iconBtn("☰", cTx, v -> openDrawer()));
        titleTv = tv("", 20, cTx, true);
        titleTv.setPadding(dp(8), 0, 0, 0);
        bar.addView(titleTv, new LinearLayout.LayoutParams(0, W, 1f));
        bar.addView(iconBtn(LANGS[langIdx][1], cTx, v -> langDialog()));
        bar.addView(iconBtn(dark ? "☀" : "🌙", dark ? 0xFFFFC107 : 0xFF5C6BC0, v -> toggleDark()));
        wrap.addView(bar, new LinearLayout.LayoutParams(M, dp(56)));
        View line = new View(this);
        line.setBackgroundColor(cLine);
        wrap.addView(line, new LinearLayout.LayoutParams(M, dp(1)));
        return wrap;
    }

    private void toggleDark() {
        prefs(this).edit().putBoolean("app_dark", !dark).apply();
        buildUi();
    }

    private static final String[] NAV_ICONS = {"🏠", "🎨", "🎤", "❓"};
    private static final String[] NAV_KEYS = {"nav_home", "nav_look", "nav_voice", "nav_help"};

    private void refreshNav() {
        navBar.removeAllViews();
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            boolean sel = i == page;
            LinearLayout it = col();
            it.setGravity(Gravity.CENTER_HORIZONTAL);
            it.setPadding(0, dp(8), 0, dp(8));
            TextView icon = tv(NAV_ICONS[i], 20, cTx, false);
            icon.setGravity(Gravity.CENTER);
            icon.setPadding(dp(20), dp(4), dp(20), dp(4));
            if (sel) icon.setBackground(box(blend(cSurface, cAc, 0.22f), 16, 0));
            icon.setAlpha(sel ? 1f : 0.65f);
            TextView lb = tv(t(NAV_KEYS[i]), 11, sel ? cAc : cSub, sel);
            lb.setGravity(Gravity.CENTER);
            lb.setSingleLine(true);
            it.addView(icon, new LinearLayout.LayoutParams(W, W));
            it.addView(lb);
            it.setOnClickListener(v -> { if (idx != page) showPage(idx, true); });
            navBar.addView(it, new LinearLayout.LayoutParams(0, W, 1f));
        }
    }

    private void refresh() { showPage(page, false); }

    private void showPage(int p, boolean anim) {
        int keepY = 0;
        if (!anim && pageHost.getChildCount() > 0 && pageHost.getChildAt(0) instanceof ScrollView)
            keepY = ((ScrollView) pageHost.getChildAt(0)).getScrollY();
        page = p;
        titleTv.setText(p == 0 ? "HackKeys" : t(NAV_KEYS[p]));
        refreshNav();
        final ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(cBg);
        LinearLayout c = col();
        c.setPadding(dp(16), dp(16), dp(16), dp(28));
        sv.addView(c);
        switch (p) {
            case 0: pageHome(c); break;
            case 1: pageLook(c); break;
            case 2: pageVoice(c); break;
            default: pageHelp(c);
        }
        pageHost.removeAllViews();
        pageHost.addView(sv, new LinearLayout.LayoutParams(M, M));
        if (anim) {
            sv.setAlpha(0f);
            sv.setTranslationY(dp(10));
            sv.animate().alpha(1f).translationY(0).setDuration(180).start();
        } else if (keepY > 0) {
            final int fy = keepY;
            sv.post(() -> sv.scrollTo(0, fy));
        }
    }

    // ---------- çekmece ----------

    private void openDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        scrim.setVisibility(View.VISIBLE);
        scrim.animate().alpha(1f).setDuration(180).start();
        drawer.animate().translationX(0).setDuration(220).start();
    }

    private void closeDrawer() {
        if (!drawerOpen) return;
        drawerOpen = false;
        scrim.animate().alpha(0f).setDuration(180).withEndAction(() -> scrim.setVisibility(View.GONE)).start();
        drawer.animate().translationX(-dp(300)).setDuration(220).start();
    }

    private View drawerItem(String icon, String label, boolean sel, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (sel) r.setBackground(box(blend(cSurface, cAc, 0.16f), 14, 0));
        TextView ic = tv(icon, 18, cTx, false);
        ic.setGravity(Gravity.CENTER);
        r.addView(ic, new LinearLayout.LayoutParams(dp(34), W));
        r.addView(tv(label, 15, sel ? cAc : cTx, sel), new LinearLayout.LayoutParams(0, W, 1f));
        r.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, dp(2), 0, dp(2));
        r.setLayoutParams(lp);
        return r;
    }

    private LinearLayout drawer() {
        LinearLayout d = col();
        d.setBackgroundColor(cSurface);
        d.setElevation(dp(16));
        d.setClickable(true);

        LinearLayout hd = col();
        hd.setPadding(dp(20), dp(28), dp(20), dp(20));
        hd.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{blend(cSurface, cAc, 0.24f), cSurface}));
        hd.addView(tv("⌨", 38, cAc, true));
        hd.addView(tv("HackKeys", 22, cTx, true));
        hd.addView(tv("v4.0", 12, cSub, false));
        d.addView(hd);

        ScrollView sc = new ScrollView(this);
        LinearLayout items = col();
        items.setPadding(dp(10), dp(8), dp(10), dp(16));
        sc.addView(items);
        d.addView(sc, new LinearLayout.LayoutParams(M, 0, 1f));

        TextView l1 = tv(t("menu_pages").toUpperCase(), 11, cSub, true);
        l1.setPadding(dp(14), dp(10), 0, dp(6));
        items.addView(l1);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            items.addView(drawerItem(NAV_ICONS[i], t(NAV_KEYS[i]), page == i, v -> { closeDrawer(); showPage(idx, true); }));
        }
        TextView l2 = tv(t("menu_actions").toUpperCase(), 11, cSub, true);
        l2.setPadding(dp(14), dp(16), 0, dp(6));
        items.addView(l2);
        items.addView(drawerItem("⌨", t("step_enable"), false, v -> {
            closeDrawer();
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        }));
        items.addView(drawerItem("👆", t("step_select"), false, v -> {
            closeDrawer();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        }));
        items.addView(drawerItem(LANGS[langIdx][1], t("language") + " · " + LANGS[langIdx][2], false, v -> {
            closeDrawer();
            langDialog();
        }));
        items.addView(drawerItem(dark ? "☀" : "🌙", dark ? t("light") : t("dark"), false, v -> toggleDark()));
        return d;
    }

    private void langDialog() {
        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = col();
        box.setPadding(dp(10), dp(14), dp(10), dp(10));
        box.setBackground(box(cCard, 22, cLine));
        TextView h = tv("🌐  " + t("language"), 17, cTx, true);
        h.setPadding(dp(10), 0, 0, dp(10));
        box.addView(h);
        for (final String[] lg : LANGS) {
            boolean sel = lg[0].equals(LANGS[langIdx][0]);
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(12), dp(10), dp(12), dp(10));
            if (sel) r.setBackground(box(blend(cCard, cAc, 0.18f), 14, 0));
            r.addView(tv(lg[1], 26, cTx, false));
            TextView nm = tv(lg[2], 16, cTx, sel);
            nm.setPadding(dp(14), 0, 0, 0);
            r.addView(nm, new LinearLayout.LayoutParams(0, W, 1f));
            if (sel) r.addView(tv("✓", 18, cAc, true));
            r.setOnClickListener(v -> {
                prefs(this).edit().putString("ui_lang", lg[0]).apply();
                d.dismiss();
                buildUi();
            });
            box.addView(r);
        }
        d.setContentView(box);
        d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.show();
        d.getWindow().setLayout(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    // ---------- durum ----------

    private boolean enabled() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) for (InputMethodInfo i : imm.getEnabledInputMethodList())
            if (i.getPackageName().equals(getPackageName())) return true;
        return false;
    }

    private boolean selected() {
        String d = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        return d != null && d.startsWith(getPackageName() + "/");
    }

    private boolean micOk() {
        return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean mediaOk() {
        return checkSelfPermission("android.permission.READ_MEDIA_IMAGES") == PackageManager.PERMISSION_GRANTED
            || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void askMic() { requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 8); }

    private void askMedia() {
        boolean t33 = Build.VERSION.SDK_INT >= 33 && getApplicationInfo().targetSdkVersion >= 33;
        requestPermissions(new String[]{t33 ? "android.permission.READ_MEDIA_IMAGES"
                : Manifest.permission.READ_EXTERNAL_STORAGE}, 10);
    }

    private EditText testField() {
        EditText e = new EditText(this);
        e.setTextColor(cTx);
        e.setHintTextColor(cSub);
        e.setHint(t("test_hint"));
        e.setBackground(null);
        e.setMinLines(3);
        e.setGravity(Gravity.TOP);
        e.setTextSize(16);
        return e;
    }

    // ---------- ana sayfa ----------

    private View step(int n, String label, boolean done, String btn, View.OnClickListener l) {
        LinearLayout r = card();
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView num = tv(done ? "✓" : String.valueOf(n), 15, done ? cOnAc : cSub, true);
        num.setGravity(Gravity.CENTER);
        GradientDrawable cd = new GradientDrawable();
        cd.setShape(GradientDrawable.OVAL);
        cd.setColor(done ? cAc : cLine);
        num.setBackground(cd);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(dp(32), dp(32));
        np.setMargins(0, 0, dp(12), 0);
        r.addView(num, np);
        r.addView(tv(label, 15, cTx, false), new LinearLayout.LayoutParams(0, W, 1f));
        if (!done) r.addView(button(btn, true, l));
        else r.addView(tv(t("done"), 13, cAc, true));
        return r;
    }

    private void pageHome(LinearLayout c) {
        LinearLayout hero = card();
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{blend(cCard, cAc, 0.30f), cCard});
        hg.setCornerRadius(dp(18));
        hero.setBackground(hg);
        hero.setPadding(dp(20), dp(22), dp(20), dp(22));
        hero.addView(tv("⌨", 40, cAc, true));
        hero.addView(tv("HackKeys", 28, cTx, true));
        TextView sub = tv(t("app_sub"), 14, cSub, false);
        sub.setPadding(0, dp(4), 0, 0);
        hero.addView(sub);
        c.addView(hero);

        boolean en = enabled(), se = selected(), mi = micOk(), me = mediaOk();
        int n = (en ? 1 : 0) + (se ? 1 : 0) + (mi ? 1 : 0) + (me ? 1 : 0);
        c.addView(head(t("setup").toUpperCase() + "  " + n + "/4"));
        c.addView(step(1, t("step_enable"), en, t("open"),
                v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        c.addView(step(2, t("step_select"), se, t("open"), v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        }));
        c.addView(step(3, t("step_mic"), mi, t("grant"), v -> askMic()));
        c.addView(step(4, t("step_media"), me, t("grant"), v -> askMedia()));

        c.addView(head(t("test_title").toUpperCase()));
        LinearLayout tc = card();
        tc.addView(testField());
        c.addView(tc);

        LinearLayout tip = card();
        tip.setBackground(box(blend(cCard, cAc, 0.10f), 18, cLine));
        tip.addView(tv("💡  " + t("tip"), 14, cTx, false));
        c.addView(tip);
    }

    // ---------- görünüm ----------

    private LinearLayout pvRow(String[] labs, float[] w, int pkey, int ptx, int pac, int pbg, int rad, String style) {
        LinearLayout r = new LinearLayout(this);
        for (int i = 0; i < labs.length; i++) {
            if (labs[i].isEmpty()) {
                r.addView(new View(this), new LinearLayout.LayoutParams(0, dp(34), w[i]));
                continue;
            }
            boolean enter = labs[i].equals("↵");
            TextView k = tv(labs[i].equals("⎵") ? "" : labs[i], 14, enter ? pbg : ptx, false);
            k.setGravity(Gravity.CENTER);
            k.setTypeface(Typeface.MONOSPACE);
            int fill = enter ? pac : pkey;
            GradientDrawable d;
            if (style.equals("gradient") && !enter) {
                d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{blend(fill, Color.WHITE, 0.10f), fill});
            } else {
                d = new GradientDrawable();
                if (style.equals("outline") && !enter) {
                    d.setColor(Color.TRANSPARENT);
                    d.setStroke(dp(1), blend(pbg, pac, 0.55f));
                } else d.setColor(fill);
            }
            d.setCornerRadius(dp(enter || labs[i].equals("?123") ? 17 : Math.min(rad, 17)));
            k.setBackground(d);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), w[i]);
            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
            r.addView(k, lp);
        }
        return r;
    }

    private View previewCard() {
        SharedPreferences p = prefs(this);
        String[] th = TH[0];
        String id = p.getString("theme", "terminal");
        for (String[] x : TH) if (x[0].equals(id)) th = x;
        int pbg = Color.parseColor(th[2]), pkey = Color.parseColor(th[3]), ptx = Color.parseColor(th[6]);
        int pac = Color.parseColor(th[5]);
        String a = p.getString("accent", "");
        if (!a.isEmpty()) { try { pac = Color.parseColor(a); } catch (Exception ignored) {} }
        int rad = p.getInt("radius", 10);
        String style = p.getString("style", "fill");
        LinearLayout b = col();
        b.setBackground(box(pbg, 18, cLine));
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
        lp.setMargins(0, 0, 0, dp(12));
        b.setLayoutParams(lp);
        b.addView(pvRow(new String[]{"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
                new float[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, pkey, ptx, pac, pbg, rad, style));
        b.addView(pvRow(new String[]{"", "a", "s", "d", "f", "g", "h", "j", "k", "l", ""},
                new float[]{.5f, 1, 1, 1, 1, 1, 1, 1, 1, 1, .5f}, pkey, ptx, pac, pbg, rad, style));
        b.addView(pvRow(new String[]{"⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"},
                new float[]{1.4f, 1, 1, 1, 1, 1, 1, 1, 1.4f}, pkey, ptx, pac, pbg, rad, style));
        b.addView(pvRow(new String[]{"?123", ",", "☺", "⎵", ".", "↵"},
                new float[]{1.5f, 1, 1, 4.2f, 1, 1.5f}, pkey, ptx, pac, pbg, rad, style));
        return b;
    }

    private void pageLook(LinearLayout c) {
        c.addView(previewCard());

        LinearLayout c1 = card();
        c1.addView(head(t("sec_theme").toUpperCase()));
        Flow f = new Flow(this, dp(8));
        String cur = prefs(this).getString("theme", "terminal");
        for (final String[] th : TH) {
            TextView ch = swatch(th[1], Color.parseColor(th[3]), Color.parseColor(th[5]), th[0].equals(cur));
            ch.setOnClickListener(v -> { prefs(this).edit().putString("theme", th[0]).apply(); refresh(); });
            f.addView(ch);
        }
        c1.addView(f);
        rowChips(c1, t("sec_accent"), "accent", "", new String[][]{
            {"", "∅"}, {"#22FF88", "●"}, {"#00E5FF", "●"}, {"#FF4FA3", "●"}, {"#FF9100", "●"},
            {"#B388FF", "●"}, {"#FF5252", "●"}, {"#FFEA00", "●"}, {"#FFFFFF", "●"}});
        rowStep(c1, t("accent_custom"), "accent_h", 0, 360, 10, 0, "°");
        c.addView(c1);

        LinearLayout c2 = card();
        c2.addView(head(t("sec_bg").toUpperCase()));
        boolean hasBg = !TextUtils.isEmpty(prefs(this).getString("bg_uri", ""));
        c2.addView(button(t(hasBg ? "btn_pick_change" : "btn_pick"), true, v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("pick", true);
            startActivity(i);
        }));
        if (hasBg) {
            TextView rem = tv(t("btn_pick_remove"), 13, cAc, false);
            rem.setPadding(dp(4), dp(10), 0, dp(6));
            rem.setOnClickListener(v -> { prefs(this).edit().remove("bg_uri").apply(); refresh(); });
            c2.addView(rem);
            rowStep(c2, t("lbl_zoom"), "bg_scale", 100, 300, 10, 100, "%");
            rowStep(c2, t("lbl_bgx"), "bg_x", -400, 400, 20, 0, "dp");
            rowStep(c2, t("lbl_bgy"), "bg_y", -400, 400, 20, 0, "dp");
            rowStep(c2, t("lbl_dim"), "bg_dim", 0, 90, 5, 25, "%");
            rowStep(c2, t("lbl_keyalpha"), "key_alpha", 20, 100, 5, 84, "%");
            TextView nt = tv(t("note_bg"), 11.5f, cSub, false);
            nt.setPadding(0, dp(8), 0, 0);
            c2.addView(nt);
        }
        c.addView(c2);

        LinearLayout c3 = card();
        c3.addView(head(t("sec_anim").toUpperCase()));
        Flow af = new Flow(this, dp(8));
        String anim = prefs(this).getString("anim_theme", "off");
        for (final String[] a : ANIM) {
            TextView ch = chip(a[langIdx + 1], a[0].equals(anim));
            ch.setOnClickListener(v -> { prefs(this).edit().putString("anim_theme", a[0]).apply(); refresh(); });
            af.addView(ch);
        }
        c3.addView(af);
        rowStep(c3, t("lbl_density"), "anim_density", 10, 100, 10, 50, "%");
        TextView an = tv(t("note_anim"), 11.5f, cSub, false);
        an.setPadding(0, dp(8), 0, 0);
        c3.addView(an);
        c.addView(c3);

        LinearLayout c4 = card();
        c4.addView(head(t("sec_keys").toUpperCase()));
        rowChips(c4, t("lbl_style"), "style", "fill", new String[][]{
            {"fill", t("style_fill")}, {"outline", t("style_outline")}, {"gradient", t("style_gradient")}});
        rowChips(c4, t("lbl_font"), "font", "mono", new String[][]{
            {"mono", "Mono"}, {"sans", "Sans"}, {"serif", "Serif"}});
        rowStep(c4, t("lbl_radius"), "radius", 0, 24, 2, 10, "dp");
        rowStep(c4, t("lbl_fontsize"), "font_scale", 70, 140, 5, 100, "%");
        c.addView(c4);

        LinearLayout c5 = card();
        c5.addView(head(t("sec_size").toUpperCase()));
        rowStep(c5, t("lbl_height"), "key_height", 36, 90, 2, 54, "dp");
        rowStep(c5, t("lbl_gap"), "key_gap", 1, 8, 1, 3, "dp");
        rowStep(c5, t("lbl_pad"), "bottom_pad", 0, 48, 4, 0, "dp");
        rowToggle(c5, t("o_navpad"), "nav_pad", true);
        TextView nv = tv(t("note_navpad"), 11.5f, cSub, false);
        nv.setPadding(0, dp(4), 0, 0);
        c5.addView(nv);
        c.addView(c5);

        LinearLayout c6 = card();
        c6.addView(head(t("sec_float").toUpperCase()));
        rowToggle(c6, t("o_float"), "float", false);
        rowStep(c6, t("lbl_floatw"), "float_pct", 50, 85, 5, 72, "%");
        TextView nf = tv(t("note_float"), 11.5f, cSub, false);
        nf.setPadding(0, dp(4), 0, 0);
        c6.addView(nf);
        c.addView(c6);

        LinearLayout c7 = card();
        c7.addView(head(t("sec_split").toUpperCase()));
        rowChips(c7, null, "split", "auto", new String[][]{
            {"auto", t("split_auto")}, {"on", t("split_on")}, {"off", t("split_off")}});
        TextView ns = tv(t("note_split"), 11.5f, cSub, false);
        ns.setPadding(0, dp(4), 0, 0);
        c7.addView(ns);
        c7.addView(head(t("sec_onehand").toUpperCase()));
        rowChips(c7, null, "onehand", "off", new String[][]{
            {"off", t("oh_off")}, {"left", t("oh_left")}, {"right", t("oh_right")}});
        rowStep(c7, t("lbl_ohw"), "oh_pct", 55, 95, 5, 80, "%");
        rowToggle(c7, t("o_toolbar"), "toolbar", true);
        c.addView(c7);
    }

    // ---------- ses ----------

    private void pageVoice(LinearLayout c) {
        boolean mi = micOk();
        LinearLayout c0 = card();
        c0.setOrientation(LinearLayout.HORIZONTAL);
        c0.setGravity(Gravity.CENTER_VERTICAL);
        c0.addView(tv(mi ? "🎤" : "🔇", 28, cTx, false));
        TextView st = tv(t(mi ? "mic_ok" : "mic_no"), 15, mi ? cAc : cTx, true);
        st.setPadding(dp(14), 0, dp(8), 0);
        c0.addView(st, new LinearLayout.LayoutParams(0, W, 1f));
        if (!mi) c0.addView(button(t("grant"), true, v -> askMic()));
        c.addView(c0);

        LinearLayout c1 = card();
        c1.addView(head(t("sec_voice_lang").toUpperCase()));
        rowChips(c1, null, "voice_lang", "tr-TR", VOICE_LANGS);
        c.addView(c1);

        LinearLayout c2 = card();
        c2.addView(head(t("sec_voice_opts").toUpperCase()));
        rowToggle(c2, t("o_voicecont"), "voice_cont", false);
        rowToggle(c2, t("o_voicespace"), "voice_space", true);
        rowToggle(c2, t("o_voicepartial"), "voice_partial", true);
        rowToggle(c2, t("o_voiceoffline"), "voice_offline", false);
        rowToggle(c2, t("o_voicecmds"), "voice_cmds", true);
        rowToggle(c2, t("o_voiceclose"), "voice_close", false);
        c.addView(c2);

        c.addView(head(t("test_title").toUpperCase()));
        LinearLayout tc = card();
        tc.addView(testField());
        c.addView(tc);
    }

    // ---------- yardım ----------

    private void pageHelp(LinearLayout c) {
        LinearLayout a = card();
        a.addView(head(t("help_title").toUpperCase()));
        TextView body = tv(t("help_body"), 14, cTx, false);
        body.setLineSpacing(dp(4), 1f);
        a.addView(body);
        c.addView(a);

        LinearLayout b = card();
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.addView(tv("⌨", 30, cAc, true));
        LinearLayout tx = col();
        tx.setPadding(dp(14), 0, 0, 0);
        tx.addView(tv("HackKeys 4.0", 16, cTx, true));
        tx.addView(tv(t("app_sub"), 12, cSub, false));
        b.addView(tx, new LinearLayout.LayoutParams(0, W, 1f));
        c.addView(b);
    }

    // =====================================================================
    //  VERİ
    // =====================================================================

    static final class K {
        final int t, code, meta;
        final String l, ex;
        final float w;
        final boolean rep;
        boolean hint;
        K(int t, String l, int code, float w, boolean rep, String ex, int meta) {
            this.t = t; this.l = l; this.code = code; this.w = w; this.rep = rep; this.ex = ex; this.meta = meta;
        }
    }

    static final class Flow extends ViewGroup {
        final int gap;
        Flow(Context c, int gap) { super(c); this.gap = gap; }

        @Override protected void onMeasure(int wms, int hms) {
            int w = MeasureSpec.getSize(wms);
            int maxW = w - getPaddingLeft() - getPaddingRight();
            int x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                c.measure(MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int cw = c.getMeasuredWidth(), ch = c.getMeasuredHeight();
                if (x > 0 && x + cw > maxW) { x = 0; y += rowH + gap; rowH = 0; }
                x += cw + gap;
                rowH = Math.max(rowH, ch);
            }
            setMeasuredDimension(w, y + rowH + getPaddingTop() + getPaddingBottom());
        }

        @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
            int maxW = r - l - getPaddingLeft() - getPaddingRight();
            int x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                int cw = c.getMeasuredWidth(), chh = c.getMeasuredHeight();
                if (x > 0 && x + cw > maxW) { x = 0; y += rowH + gap; rowH = 0; }
                int left = getPaddingLeft() + x, top = getPaddingTop() + y;
                c.layout(left, top, left + cw, top + chh);
                x += cw + gap;
                rowH = Math.max(rowH, chh);
            }
        }
    }

    static final class KeyTv extends TextView {
        String hint;
        final Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
        KeyTv(Context c) { super(c); }
        @Override protected void onDraw(Canvas cv) {
            super.onDraw(cv);
            if (hint != null) {
                float pad = getWidth() * 0.13f;
                cv.drawText(hint, getWidth() - hp.measureText(hint) - pad,
                        hp.getTextSize() + getHeight() * 0.11f, hp);
            }
        }
    }

    static String exOf(char c) {
        switch (c) {
            case 'a': return "àáâäãåā";
            case 'e': return "èéêëēę€";
            case 'i': return "ıîíìï";
            case 'o': return "öôóòõø";
            case 'u': return "üûúù";
            case 's': return "şśšß";
            case 'c': return "çćč";
            case 'g': return "ğĝ";
            case 'n': return "ñń";
            case 'y': return "ýÿ";
            case 'z': return "žź";
            case '1': return "!¹½";
            case '2': return "@²";
            case '3': return "#³";
            case '4': return "$";
            case '5': return "%";
            case '6': return "^";
            case '7': return "&";
            case '8': return "*";
            case '9': return "(";
            case '0': return ")°";
            case '-': return "–—";
            case '.': return "…";
            case ',': return ";";
            case '/': return "\\";
            case '=': return "≠≈";
            case '?': return "¿";
            case '!': return "¡";
            case '$': return "€£¥¢";
            case '%': return "‰";
            case '&': return "§";
            case '+': return "±";
            case '(': return "[{<";
            case ')': return "]}>";
            case '"': return "«»“”";
            case '\'': return "‘’`´";
            case '*': return "†•";
            case '@': return "©®";
            default: return null;
        }
    }

    static char shifted(char c) {
        switch (c) {
            case '1': return '!'; case '2': return '@'; case '3': return '#'; case '4': return '$';
            case '5': return '%'; case '6': return '^'; case '7': return '&'; case '8': return '*';
            case '9': return '('; case '0': return ')'; case '-': return '_'; case '=': return '+';
            case ';': return ':'; case '\'': return '"'; case ',': return '<'; case '.': return '>';
            case '/': return '?'; case '[': return '{'; case ']': return '}'; case '\\': return '|';
            case '`': return '~';
            default: return c;
        }
    }

    static Integer kc(char c) {
        if (c >= 'a' && c <= 'z') return KeyEvent.KEYCODE_A + (c - 'a');
        if (c >= '0' && c <= '9') return KeyEvent.KEYCODE_0 + (c - '0');
        switch (c) {
            case '-': return KeyEvent.KEYCODE_MINUS;
            case '=': return KeyEvent.KEYCODE_EQUALS;
            case '[': return KeyEvent.KEYCODE_LEFT_BRACKET;
            case ']': return KeyEvent.KEYCODE_RIGHT_BRACKET;
            case '\\': return KeyEvent.KEYCODE_BACKSLASH;
            case ';': return KeyEvent.KEYCODE_SEMICOLON;
            case '\'': return KeyEvent.KEYCODE_APOSTROPHE;
            case ',': return KeyEvent.KEYCODE_COMMA;
            case '.': return KeyEvent.KEYCODE_PERIOD;
            case '/': return KeyEvent.KEYCODE_SLASH;
            case '`': return KeyEvent.KEYCODE_GRAVE;
            default: return null;
        }
    }

    static final String[][] NEXT_TR = {
        {"bir", "şey", "de", "kez", "tane"}, {"bu", "bir", "kadar", "gün", "akşam"},
        {"ve", "bir", "bu", "sonra", "daha"}, {"ne", "var", "zaman", "kadar", "olur"},
        {"çok", "iyi", "güzel", "teşekkür", "fazla"}, {"iyi", "günler", "akşamlar", "misin"},
        {"günaydın", "nasılsın", "efendim"}, {"teşekkür", "ederim", "ediyorum", "ler"},
        {"nasıl", "sın", "sınız", "olur"}, {"ben", "de", "bir", "iyiyim"},
        {"sen", "de", "nasılsın", "bir"}, {"o", "bir", "kadar", "zaman"},
        {"evet", "tamam", "doğru", "olur"}, {"hayır", "teşekkürler", "olmaz"},
        {"tamam", "mı", "dır", "o"}, {"peki", "tamam", "o"},
        {"şimdi", "de", "mi", "ne"}, {"sonra", "da", "görüşürüz"},
        {"yarın", "görüşürüz", "sabah"}, {"bugün", "çok", "hava"},
        {"saat", "kaç", "kaçta"}, {"kaç", "saat", "para"},
        {"nerede", "sin", "sınız", "ya"}, {"neden", "ki", "olmuyor"},
        {"ama", "bir", "çok"}, {"için", "bir", "bu"},
        {"gibi", "bir", "bu"}, {"daha", "iyi", "fazla"},
        {"en", "iyi", "çok"}, {"her", "şey", "gün"},
        {"hiç", "bir", "yok"}, {"yok", "mu", "ki", "sorun"},
        {"var", "mı", "dır"}, {"değil", "mi", "ya"},
        {"olur", "mu", "tabi"}, {"gel", "buraya", "bak"},
        {"git", "hadi", "bakalım"}, {"hadi", "gidelim", "bakalım"},
        {"görüşürüz", "sonra", "yarın"}, {"hoşça", "kal", "kalın"},
        {"özür", "dilerim"}, {"rica", "ederim"},
        {"lütfen", "bir", "bak"}, {"adın", "ne"},
        {"müsait", "misin"}, {"sorun", "yok", "değil"},
        {"yardım", "eder", "edebilir"}, {"sanırım", "öyle", "evet"},
        {"belki", "bir", "de"}, {"zaten", "de", "var"},
        {"sadece", "bir", "bu"}, {"böyle", "bir", "olmaz"},
        {"nasılsın", "iyi", "sen"}, {"iyiyim", "sen", "teşekkürler"},
        {"görüşmek", "üzere"}, {"kolay", "gelsin", "olsun"},
        {"geçmiş", "olsun"}, {"afiyet", "olsun"},
        {"eline", "sağlık"}, {"hayırlı", "olsun", "sabahlar"},
        {"mutlu", "yıllar", "günler"}, {"doğum", "günün"},
        {"yeni", "yıl", "bir"}, {"başarılar", "dilerim"},
        {"hava", "durumu", "çok"}, {"sabah", "erken", "kahvaltı"},
        {"akşam", "yemeği", "saat"}, {"yemek", "yiyelim", "hazır"},
        {"kahve", "içelim", "alır"}, {"çay", "içelim", "koy"},
        {"su", "iç", "al"}, {"para", "yok", "var"},
        {"iş", "var", "yok"}, {"okul", "gidiyorum", "çıkışı"},
        {"eve", "gidiyorum", "geldim"}, {"işe", "gidiyorum", "gittim"},
        {"beni", "ara", "bekle"}, {"seni", "seviyorum", "ararım"}
    };

    static final String[][] NEXT_EN = {
        {"the", "same", "best", "first", "only"}, {"a", "lot", "bit", "little", "few"},
        {"i", "am", "have", "will", "think"}, {"you", "are", "can", "have", "will"},
        {"it", "is", "was", "will"}, {"is", "not", "a", "the"},
        {"to", "be", "do", "the"}, {"and", "the", "a", "then"},
        {"of", "the", "course", "it"}, {"in", "the", "a", "my"},
        {"we", "are", "can", "will"}, {"they", "are", "will", "have"},
        {"he", "is", "was", "will"}, {"she", "is", "was", "will"},
        {"this", "is", "was", "one"}, {"that", "is", "was", "one"},
        {"for", "the", "you", "me"}, {"on", "the", "my", "a"},
        {"with", "the", "you", "me"}, {"at", "the", "home", "work"},
        {"be", "a", "the", "able"}, {"have", "a", "to", "been"},
        {"do", "you", "not", "it"}, {"will", "be", "not", "you"},
        {"can", "you", "be", "not"}, {"not", "be", "a", "the"},
        {"are", "you", "not", "the"}, {"was", "a", "the", "not"},
        {"my", "name", "own", "friend"}, {"your", "name", "own"},
        {"thank", "you", "god"}, {"thanks", "for", "a"},
        {"hello", "there", "world"}, {"hi", "there", "how"},
        {"good", "morning", "luck", "idea"}, {"morning", "good", "all"},
        {"night", "good", "all"}, {"how", "are", "much", "many"},
        {"what", "is", "are", "the"}, {"when", "is", "are", "you"},
        {"where", "is", "are", "you"}, {"why", "is", "not", "you"},
        {"who", "is", "are", "the"}, {"yes", "please", "of"},
        {"no", "problem", "thanks"}, {"okay", "then", "thanks"},
        {"please", "let", "help"}, {"sorry", "for", "about"},
        {"sure", "thing", "enough"}, {"maybe", "later", "not"},
        {"just", "a", "the", "now"}, {"very", "good", "well", "much"},
        {"too", "much", "many", "late"}, {"see", "you", "it"},
        {"love", "you", "it"}, {"need", "to", "a", "help"},
        {"want", "to", "a", "it"}, {"like", "this", "that", "it"},
        {"know", "what", "that", "how"}, {"think", "so", "about", "that"},
        {"going", "to", "home", "out"}, {"come", "here", "back", "on"},
        {"let", "me", "us", "it"}, {"don't", "know", "worry", "forget"},
        {"can't", "wait", "do", "be"}, {"time", "to", "for", "is"},
        {"today", "is", "at", "we"}, {"tomorrow", "morning", "at"},
        {"week", "end", "and"}, {"day", "and", "is", "at"},
        {"year", "old", "and"}, {"work", "and", "is", "from"},
        {"home", "and", "from", "to"}, {"again", "and", "please"}
    };

    static final String EMO_KEYS =
        "😀 gülen mutlu gülümseme smile happy\n😃 gülen ağız\n😄 gülen gözler mutlu\n😁 sırıtma diş\n😆 kahkaha\n" +
        "😅 ter soğuk\n🤣 yuvarlanarak gülmek\n😂 gözyaşı gülmek\n🙂 hafif gülümseme\n🙃 ters\n😉 göz kırpma\n" +
        "😊 mutlu\n😇 melek\n🥰 aşk sevgi\n😍 aşk gözler\n🤩 yıldız gözler\n😘 öpücük\n😋 lezzetli\n😛 dil\n" +
        "😜 çılgın\n🤪 çılgın\n🤑 para\n🤗 sarılma\n🤭 el ağız\n🤫 sessiz şşşt\n🤔 düşünme\n😐 nötr\n😑 ifadesiz\n" +
        "😶 sessiz\n😏 sinsi\n😒 memnuniyetsiz\n🙄 göz devirme\n😬 gergin\n😌 rahat\n😔 üzgün\n😪 uykulu\n🤤 salya\n" +
        "😴 uyku\n😷 maske\n🤒 ateş hasta\n🤕 yaralı\n🤢 bulantı\n🤮 kusmak\n🤧 hapşırma\n🥵 sıcak\n🥶 soğuk\n" +
        "🥴 baş dönmesi\n😵 baygın\n🤯 kafa patlaması\n🤠 kovboy\n🥳 parti\n😎 gözlük havalı\n🤓 gözlük\n🧐 monokl\n" +
        "😕 karışık\n😟 endişeli\n🙁 üzgün\n☹️ üzgün\n😮 şaşkın\n😲 şok\n😳 utanmış\n🥺 yalvaran\n😨 korku\n😰 ter korku\n" +
        "😢 ağlamak\n😭 hıçkırma\n😱 çığlık\n😖 eziyet\n😞 hayal kırıklığı\n😩 yorgun\n😫 bitkin\n🥱 esneme\n😤 öfke\n" +
        "😡 kızgın\n😠 öfkeli\n🤬 küfür\n😈 şeytan\n💀 kafatası\n💩 kaka\n🤡 palyaço\n👻 hayalet\n👽 uzaylı\n🤖 robot\n" +
        "😺 kedi\n😸 kedi gülümseme\n😻 kedi aşk\n🙈 görmeyen\n🙉 duymayan\n🙊 konuşmayan\n❤️ kalp aşk\n🧡 turuncu kalp\n" +
        "💛 sarı kalp\n💚 yeşil kalp\n💙 mavi kalp\n💜 mor kalp\n🖤 siyah kalp\n🤍 beyaz kalp\n💔 kırık kalp\n💕 iki kalp\n" +
        "💖 parlayan kalp\n💘 ok kalp\n💋 öpücük izi\n💯 yüz puan\n💤 uyku\n💬 balon\n👋 merhaba el\n🤚 el kaldırma\n" +
        "✋ el dur\n👌 tamam\n✌️ zafer\n🤞 şans\n🤟 seni seviyorum\n🤘 rock\n🤙 ara beni\n👈 sol\n👉 sağ\n👆 yukarı\n" +
        "👇 aşağı\n☝️ işaret\n👍 beğen\n👎 beğenmeme\n✊ yumruk\n👊 yumruk\n👏 alkış\n🙌 iki el\n🤝 tokalaşma\n" +
        "🙏 dua teşekkür\n💪 güç\n👀 gözler\n👁️ göz\n👄 ağız\n🧠 beyin\n👶 bebek\n🧒 çocuk\n👦 erkek çocuk\n👧 kız çocuk\n" +
        "👨 adam\n👩 kadın\n👴 dede\n👵 nine\n👮 polis\n👷 işçi\n🧑‍💻 yazılımcı\n🧑‍🍳 aşçı\n🧑‍🏫 öğretmen\n🧑‍⚕️ doktor\n" +
        "🏃 koşma\n🚶 yürüme\n💃 dans\n🧘 yoga\n👨‍👩‍👧 aile\n🐶 köpek\n🐱 kedi\n🐭 fare\n🐹 hamster\n🐰 tavşan\n" +
        "🦊 tilki\n🐻 ayı\n🐼 panda\n🐨 koala\n🐯 kaplan\n🦁 aslan\n🐮 inek\n🐷 domuz\n🐸 kurbağa\n🐵 maymun\n" +
        "🐔 tavuk\n🐧 penguen\n🐦 kuş\n🦅 kartal\n🦉 baykuş\n🦋 kelebek\n🐝 arı\n🐞 böcek\n🐢 kaplumbağa\n🐍 yılan\n" +
        "🐙 ahtapot\n🐬 yunus\n🐳 balina\n🦈 köpekbalığı\n🐟 balık\n🐴 at\n🦄 tek boynuzlu\n🌵 kaktüs\n🌲 ağaç\n🌴 palmiye\n" +
        "🌱 filiz\n🍀 yonca\n🍁 yaprak\n🌹 gül\n🌻 ayçiçeği\n🌷 lale\n🌸 kiraz çiçeği\n💐 buket\n🍇 üzüm\n🍉 karpuz\n" +
        "🍊 portakal\n🍋 limon\n🍌 muz\n🍎 elma\n🍐 armut\n🍑 şeftali\n🍒 kiraz\n🍓 çilek\n🥑 avokado\n🍅 domates\n" +
        "🌽 mısır\n🥕 havuç\n🥔 patates\n🍞 ekmek\n🧀 peynir\n🥚 yumurta\n🍔 hamburger\n🍟 kızartma\n🍕 pizza\n🌭 sosisli\n" +
        "🥪 sandviç\n🌮 taco\n🍜 erişte\n🍝 makarna\n🍣 suşi\n🍤 karides\n🍦 dondurma\n🍩 donut\n🍪 kurabiye\n🎂 pasta\n" +
        "🍰 pasta\n🧁 kek\n🍫 çikolata\n🍬 şeker\n🍯 bal\n☕ kahve\n🍵 çay\n🥤 içecek\n🍺 bira\n🍷 şarap\n🥂 kadeh\n" +
        "🧊 buz\n🌍 dünya\n🗺️ harita\n🧭 pusula\n🏔️ dağ\n🌋 yanardağ\n🏕️ kamp\n🏖️ plaj\n🏝️ ada\n🏠 ev\n" +
        "🏢 ofis\n🏥 hastane\n🏦 banka\n🏫 okul\n🏰 kale\n⛪ kilise\n🕌 cami\n🗼 kule\n🚗 araba\n🚕 taksi\n" +
        "🚌 otobüs\n🚑 ambulans\n🚒 itfaiye\n🚓 polis arabası\n🚚 kamyon\n🚲 bisiklet\n🏍️ motosiklet\n✈️ uçak\n🚀 roket\n" +
        "🚁 helikopter\n🚢 gemi\n⛵ yelkenli\n🚂 tren\n🚇 metro\n⛽ benzin\n⌚ saat\n⏰ alarm\n📱 telefon\n💻 bilgisayar\n" +
        "🖥️ masaüstü\n⌨️ klavye\n🖱️ fare\n🖨️ yazıcı\n📷 fotoğraf makinesi\n📸 fotoğraf\n🎥 kamera\n📺 televizyon\n📻 radyo\n" +
        "🎧 kulaklık\n🎤 mikrofon\n🎸 gitar\n🎹 piyano\n🥁 davul\n🎺 trompet\n🎻 keman\n🎮 oyun\n🎲 zar\n🧩 yapboz\n" +
        "⚽ futbol\n🏀 basketbol\n🎾 tenis\n🏐 voleybol\n🏓 masa tenisi\n🏆 kupa\n🥇 madalya\n🎯 hedef\n🎨 sanat\n📚 kitap\n" +
        "📝 not\n✏️ kalem\n📌 raptiye\n📎 ataş\n✂️ makas\n📅 takvim\n📊 grafik\n💰 para\n💳 kart\n💵 dolar\n" +
        "💶 euro\n🧾 fiş\n📦 kutu\n📧 e-posta\n✉️ zarf\n🔒 kilit\n🔓 açık kilit\n🔑 anahtar\n🔨 çekiç\n⚙️ ayar\n" +
        "💡 fikir\n🔦 fener\n🕯️ mum\n🔋 pil\n🔌 fiş\n🧪 deney\n🔬 mikroskop\n🔭 teleskop\n💉 iğne\n💊 ilaç\n" +
        "🩺 stetoskop\n🚪 kapı\n🛏️ yatak\n🛋️ koltuk\n🚿 duş\n🧹 süpürge\n🛒 alışveriş\n🚬 sigara\n🏳️ bayrak\n" +
        "🚩 kırmızı bayrak\n🇹🇷 türkiye\n🇬🇧 ingiltere\n🇺🇸 abd\n✅ onay\n❌ çarpı\n➕ artı\n➖ eksi\n❓ soru\n❗ ünlem\n" +
        "⚠️ uyarı\n♻️ geri dönüşüm\n🔴 kırmızı\n🟠 turuncu\n🟡 sarı\n🟢 yeşil\n🔵 mavi\n🟣 mor\n⚫ siyah\n⚪ beyaz\n" +
        "⭐ yıldız\n✨ pırıltı\n🔥 ateş\n💧 su\n☀️ güneş\n🌙 ay\n☁️ bulut\n🌧️ yağmur\n❄️ kar\n⛄ kardan adam\n" +
        "🌈 gökkuşağı\n⚡ yıldırım\n🌊 dalga\n🎉 parti\n🎊 konfeti\n🎁 hediye\n🎈 balon\n🎄 noel ağacı\n🎃 cadılar bayramı\n";

    static final String WORDS_EN = "the be to of and a in that have i it for not on with he as you do at this but his by from they we say her she or an will my one all would there their what so up out if about who get which go me when make can like time no just him know take people into year your good some could them see other than then now look only come its over think also back after use two how our work first well way even new want because any these give day most us is are was were been has had did does done said made went came got put set let find tell ask seem feel try leave call keep need mean become show hear play run move live believe hold bring happen write provide sit stand lose pay meet include continue learn change lead understand watch follow stop create speak read allow add spend grow open walk win offer remember love consider appear buy wait serve die send expect build stay fall cut reach kill remain suggest raise pass sell require report decide pull thing man world life hand part child eye woman place week case point government company number group problem fact home water room mother area money story month lot right study book word business issue side kind head house service friend father power hour game line end member law car city community name president team minute idea kid body information school face others level office door health person art war history party result morning reason research girl guy moment air teacher force education foot boy age policy music market sense nation plan college interest death experience effect class control care field development role effort rate heart drug leader light voice wife police mind price decision son view relationship town road arm difference value building action model season society tax director position player record paper space ground form event official matter center couple site project activity star table court oil situation cost industry figure street image phone data picture practice piece land product doctor wall patient worker news test movie north support technology step baby computer type attention film tree source organization hair window culture chance brother energy period course summer plant opportunity term letter condition choice rule daughter fire south husband floor campaign material population economy medical hospital church close thousand risk current fine future wrong involve defense anyone increase security bank certain east simple rest cold deal nice hard sure little very big great high old long small large young important different early able free best better bad sorry happy ready true real whole full special clear short possible low late hot dark easy fast quick strong main beautiful single social public local human national international general sometimes always never often usually really probably maybe already still again today tomorrow yesterday tonight here where why everything something nothing anything everyone someone together another every each both many much more less enough almost quite rather too yes okay thanks thank please hello hey welcome goodbye congratulations evening night weekend monday tuesday wednesday thursday friday saturday sunday january february march april june july august september october november december server file folder terminal command install update upgrade error password username user connect connection solution message meeting email account system software hardware network internet website browser download upload backup version debug code script program function variable object array string boolean database query request response session token key secret private default config setting option feature release deploy compile commit branch merge push clone fork repo ticket review docker linux android windows google github python java javascript keyboard screen mobile app application device battery storage memory camera photo video sound volume bluetooth wifi signal location map search list item menu button page link text font color theme style design layout width height size";
    static final String WORDS_TR = "bir ve bu da de için çok ne daha ama gibi ile en var ben sen o biz siz onlar değil evet hayır tamam merhaba nasılsın nasılsınız iyi güzel kötü teşekkürler teşekkür ederim lütfen özür dilerim pardon rica günaydın akşamlar geceler hoşgeldin hoşgeldiniz görüşürüz hoşça kal şimdi sonra önce yarın bugün dün bence belki mutlaka kesinlikle aslında sadece zaten hâlâ hala artık hemen biraz fazla az çünkü veya ya hem ki ise eğer fakat ancak yani mesela özellikle genellikle bazen her hiç hep hiçbir bütün tüm bazı birçok başka diğer herkes kimse birisi şey şeyler nerede nereye nereden neden niçin nasıl zaman kim kimin hangi kaç kadar sanki üzerinde altında içinde dışında yanında arasında karşı rağmen göre doğru beri boyunca sırasında sonunda başında bunu şunu onu bunlar şunlar bura burada şura şurada orada buraya oraya buradan oradan böyle şöyle öyle bunun şunun onun benim senin bizim sizin onların bana sana ona bize size onlara beni seni bizi sizi onları bende sende onda bizde sizde onlarda benden senden ondan bizden sizden onlardan olmak olan oldu olur olacak olabilir olmaz oluyor olmuş olsun ol yok vardı yoktu vardır yoktur etmek ediyor etti eder edecek et yapmak yapıyor yaptı yapar yapacak yap yapıyorum yapıyorsun gitmek gidiyor gitti gider gidecek git gidiyorum gelmek geliyor geldi gelir gelecek gel geliyorum bakmak bakıyor baktı bakar bak bakalım almak alıyor aldı alır alacak al vermek veriyor verdi verir verecek ver görmek görüyor gördü görür görecek gör bilmek biliyor bildi bilir bilecek bil biliyorum bilmiyorum istemek istiyor istedi ister isteyecek iste istiyorum istemiyorum söylemek söylüyor söyledi söyler söyleyecek söyle demek diyor dedi der diyecek düşünmek düşünüyor düşündü düşünür düşün konuşmak konuşuyor konuştu konuşur konuş anlamak anlıyor anladı anlar anla anlıyorum anlamıyorum çalışmak çalışıyor çalıştı çalışır çalış çalışıyorum beklemek bekliyor bekledi bekler bekle bekliyorum başlamak başlıyor başladı başlar başla bitmek bitiyor bitti biter bitir kalmak kalıyor kaldı kalır çıkmak çıkıyor çıktı çıkar çık girmek giriyor girdi girer gir yazmak yazıyor yazdı yazar yaz okumak okuyor okudu okur oku açmak açıyor açtı açar aç kapatmak kapatıyor kapattı kapat kapı pencere ev oda masa sandalye yatak mutfak banyo bahçe sokak cadde şehir ülke dünya hayat insan adam kadın çocuk kız erkek anne baba kardeş abla abi arkadaş dost sevgili eş aile akraba komşu öğretmen öğrenci doktor hasta hemşire polis asker işçi patron müdür başkan müşteri çalışan iş okul üniversite sınıf ders sınav ödev kitap defter kalem kağıt harf kelime cümle soru cevap konu fikir düşünce sorun problem çözüm hata deneme sonuç sebep amaç hedef plan program proje toplantı görüşme randevu telefon bilgisayar klavye ekran tuş dosya klasör uygulama yazılım donanım sistem sunucu ağ bağlantı internet site sayfa hesap kullanıcı şifre parola giriş çıkış kayıt ayar ayarlar güncelleme yedek yedekleme indirme yükleme kurulum sürüm komut kod terminal mesaj bildirim arama rehber kişi numara adres posta saat dakika saniye gün hafta ay yıl sabah öğle öğleden akşam gece pazartesi salı çarşamba perşembe cuma cumartesi pazar ocak şubat mart nisan mayıs haziran temmuz ağustos eylül ekim kasım aralık yemek kahvaltı su çay kahve süt ekmek peynir yumurta tavuk balık pilav çorba salata meyve sebze elma portakal muz domates patates soğan şeker tuz yağ para fiyat ücret maaş banka kart nakit alışveriş market mağaza araba otobüs tren uçak gemi yol köprü havaalanı istasyon durak bilet yolculuk tatil otel deniz göl nehir dağ orman hava yağmur kar rüzgar güneş bulut sıcak soğuk ılık büyük küçük uzun kısa geniş dar yüksek alçak ağır hafif hızlı yavaş yeni eski genç yaşlı güçlü zayıf zengin fakir kolay zor yanlış açık kapalı dolu boş temiz kirli çirkin mutlu üzgün kızgın yorgun sağlıklı tok susuz uykulu sevmek seviyorum sevdim sevgi aşk nefret korku endişe heyecan sevinç mutluluk üzüntü acı gülmek gülüyor güldü ağlamak ağlıyor ağladı oynamak oynuyor oynadı oyun müzik şarkı film dizi video resim fotoğraf kamera ses sessiz harika süper muhteşem mükemmel olağanüstü inanılmaz tabii tabi elbette peki tamamdır anladım emin değilim sanırım galiba herhalde sence kesin muhtemelen asla ilk son birinci ikinci üçüncü sıfır iki üç dört beş altı yedi sekiz dokuz on yirmi otuz kırk elli altmış yetmiş seksen doksan yüz bin milyon milyar yarım çeyrek çift tek hepsi birkaç birlikte beraber başına kendi kendim kendin kendisi hiçbiri ikisi üçü";
    static final String[][] CMDS = {
        {"Termux",
            "pkg update && pkg upgrade -y", "pkg install ¦ -y", "pkg search ¦", "pkg uninstall ¦", "pkg list-installed",
            "pkg install python git nodejs clang openssh -y", "pkg install termux-api -y", "termux-setup-storage",
            "termux-change-repo", "termux-reload-settings", "termux-info", "termux-wake-lock", "termux-wake-unlock",
            "termux-battery-status", "termux-clipboard-get", "termux-clipboard-set \"¦\"", "termux-toast \"¦\"",
            "termux-vibrate -d 300", "termux-tts-speak \"¦\"", "termux-torch on", "termux-open-url https://¦",
            "termux-open ¦", "termux-share ¦", "termux-wifi-connectioninfo", "termux-location", "cd ~/storage/shared",
            "cd /sdcard", "echo $PREFIX", "nano ~/.bashrc", "source ~/.bashrc", "proot-distro install ubuntu",
            "proot-distro login ubuntu", "sshd", "whoami", "ifconfig", "pm list packages | grep ¦"},
        {"Bash",
            "ls -la", "ls -lh", "cd ..", "cd ~", "pwd", "clear", "mkdir -p ¦", "touch ¦", "cp -r ¦ ¦", "mv ¦ ¦", "rm -rf ¦",
            "ln -s ¦ ¦", "cat ¦", "less ¦", "head -n 20 ¦", "tail -f ¦", "grep -rn \"¦\" .", "find . -name \"*¦*\"",
            "chmod +x ¦", "du -sh *", "df -h", "free -h", "ps aux | grep ¦", "kill -9 ¦", "history | grep ¦", "echo \"¦\"",
            "export ¦=", "which ¦", "tar -czf ¦.tar.gz ¦", "tar -xzf ¦", "zip -r ¦.zip ¦", "sed -i 's/¦//g' ¦",
            "sort | uniq -c | sort -nr", "wc -l ¦", "diff ¦ ¦", "date", "uname -a", "env", "sudo ¦", "nohup ¦ &",
            "| grep ¦", "&& ", "|| ", "> /dev/null 2>&1", "$(¦)", "#!/bin/bash", "for i in {1..10}; do ¦; done"},
        {"Git",
            "git status", "git add .", "git add -p", "git commit -m \"¦\"", "git commit --amend", "git push",
            "git push -u origin ¦", "git pull", "git fetch --all", "git clone ¦", "git checkout -b ¦", "git switch ¦",
            "git branch -a", "git branch -d ¦", "git merge ¦", "git rebase ¦", "git log --oneline --graph --all",
            "git diff", "git stash", "git stash pop", "git reset --hard HEAD", "git restore ¦", "git remote -v", "git init",
            "git tag ¦", "git cherry-pick ¦", "git clean -fd", "git revert ¦", "git reflog"},
        {"Python",
            "python3 ¦.py", "python3 -m venv venv", "source venv/bin/activate", "pip install ¦", "pip list",
            "pip uninstall ¦", "python3 -m http.server 8000", "python3 -c \"¦\"", "print(¦)", "def ¦():\n    ",
            "class ¦:\n    def __init__(self):\n        ", "if __name__ == \"__main__\":\n    ", "for i in range(¦):\n    ",
            "for x in ¦:\n    ", "while True:\n    ", "import os", "import sys", "import json", "import re",
            "try:\n    ¦\nexcept Exception as e:\n    print(e)", "lambda x: ¦", "[x for x in ¦]", "f\"{¦}\"", "len(¦)",
            "json.dumps(¦, indent=2)", "return ¦", "self.¦", "None", "True", "False"},
        {"JavaScript",
            "console.log(¦);", "const ¦ = ;", "let ¦ = ;", "function ¦() {\n  \n}", "() => {¦}", "async function ¦() {\n  \n}",
            "await ¦", "import ¦ from \"¦\";", "export default ¦;", "require(\"¦\")", "if (¦) {\n  \n}",
            "for (let i = 0; i < ¦; i++) {\n  \n}", "arr.map(x => ¦)", "arr.filter(x => ¦)", "JSON.stringify(¦)",
            "JSON.parse(¦)", "document.querySelector(\"¦\")", "addEventListener(\"click\", () => {¦});",
            "try {\n  ¦\n} catch (e) {\n  console.error(e);\n}", "`${¦}`", "===", "=>", "?.", "??"},
        {"Java",
            "public static void main(String[] args) {\n    ¦\n}", "System.out.println(¦);", "public class ¦ {\n    \n}",
            "private ¦", "public ¦", "@Override", "import java.util.*;", "ArrayList<¦> list = new ArrayList<>();",
            "for (int i = 0; i < ¦; i++) {\n    \n}", "if (¦) {\n    \n}",
            "try {\n    ¦\n} catch (Exception e) {\n    e.printStackTrace();\n}", "Log.d(\"¦\", \"\");",
            "findViewById(R.id.¦)", "startActivity(new Intent(this, ¦.class));", "javac ¦.java", "java ¦", "return ¦;", "null"},
        {"Kotlin",
            "fun main() {\n    ¦\n}", "println(\"¦\")", "val ¦ = ", "var ¦ = ", "fun ¦() {\n    \n}", "class ¦ {\n    \n}",
            "data class ¦(val ¦: String)", "when (¦) {\n    else -> \n}", "for (i in 0 until ¦) {\n    \n}",
            "list.map { ¦ }", "list.filter { ¦ }", "?.let { ¦ }", "\"${¦}\"", "lateinit var ¦: ¦", "./gradlew assembleDebug"},
        {"C",
            "#include <stdio.h>", "#include <stdlib.h>", "#include <string.h>",
            "int main(void) {\n    ¦\n    return 0;\n}", "printf(\"¦\\n\");", "scanf(\"%d\", &¦);",
            "for (int i = 0; i < ¦; i++) {\n    \n}", "if (¦) {\n    \n}", "malloc(sizeof(¦))", "free(¦);",
            "struct ¦ {\n    \n};", "void ¦(void) {\n    \n}", "return 0;", "NULL", "gcc ¦.c -o ¦", "./¦", "make"},
        {"C++",
            "#include <iostream>", "#include <vector>", "#include <string>", "#include <algorithm>", "using namespace std;",
            "int main() {\n    ¦\n    return 0;\n}", "cout << ¦ << endl;", "cin >> ¦;", "std::vector<¦> ¦;",
            "for (int i = 0; i < ¦; i++) {\n    \n}", "for (auto &x : ¦) {\n    \n}", "auto ¦ = ;",
            "class ¦ {\npublic:\n    ¦();\n};", "nullptr", "g++ -std=c++17 ¦.cpp -o ¦", "./¦"},
        {"Go",
            "package main", "import \"fmt\"", "func main() {\n\t¦\n}", "fmt.Println(¦)", "func ¦() {\n\t\n}",
            "if err != nil {\n\treturn err\n}", "for i := 0; i < ¦; i++ {\n\t\n}", "for _, v := range ¦ {\n\t\n}",
            "type ¦ struct {\n\t\n}", "make([]¦, 0)", "errors.New(\"¦\")", "go run ¦.go", "go build", "go mod init ¦", "go test ./..."},
        {"Rust",
            "fn main() {\n    ¦\n}", "println!(\"{}\", ¦);", "let ¦ = ;", "let mut ¦ = ;", "fn ¦() {\n    \n}",
            "struct ¦ {\n    \n}", "impl ¦ {\n    \n}", "match ¦ {\n    _ => ,\n}", "for x in ¦.iter() {\n    \n}",
            "Option<¦>", "Some(¦)", "None", ".unwrap()", "&mut ", "Vec<¦>", "vec![¦]", "cargo new ¦", "cargo run",
            "cargo build --release", "cargo test"},
        {"SQL",
            "SELECT * FROM ¦;", "SELECT ¦ FROM ¦ WHERE ¦;", "INSERT INTO ¦ (¦) VALUES (¦);", "UPDATE ¦ SET ¦ = ¦ WHERE ¦;",
            "DELETE FROM ¦ WHERE ¦;", "CREATE TABLE ¦ (\n  id INTEGER PRIMARY KEY,\n  \n);", "DROP TABLE ¦;",
            "JOIN ¦ ON ¦ = ¦", "WHERE ¦", "ORDER BY ¦ DESC", "LIMIT ¦", "COUNT(*)", "GROUP BY ¦", "sqlite3 ¦.db", ".tables"},
        {"HTML",
            "<!DOCTYPE html>", "<html lang=\"tr\">", "<head>", "<meta charset=\"UTF-8\">", "<title>¦</title>", "<body>",
            "</body>", "</html>", "<div class=\"¦\">\n  \n</div>", "<p>¦</p>", "<a href=\"¦\">¦</a>", "<img src=\"¦\" alt=\"\">",
            "<input type=\"text\" id=\"¦\">", "<button onclick=\"¦\">¦</button>", "<style>\n¦\n</style>", "<script>\n¦\n</script>"},
        {"CSS",
            "display: flex;", "display: grid;", "justify-content: center;", "align-items: center;", "gap: ¦px;",
            "margin: 0 auto;", "padding: ¦px;", "background: ¦;", "color: ¦;", "font-size: ¦px;", "border-radius: ¦px;",
            "position: absolute;", "overflow: hidden;", "transition: all 0.3s ease;", "@media (max-width: ¦px) {\n  \n}",
            ":hover {\n  ¦\n}"},
        {"Docker",
            "docker ps", "docker ps -a", "docker images", "docker build -t ¦ .", "docker run -it --rm ¦",
            "docker run -d -p ¦:¦ ¦", "docker exec -it ¦ sh", "docker logs -f ¦", "docker stop ¦", "docker rm ¦",
            "docker pull ¦", "docker compose up -d", "docker compose down", "docker system prune -a", "FROM ¦", "WORKDIR /app",
            "COPY . .", "RUN ¦", "CMD [\"¦\"]"},
        {"SSH/Ağ",
            "ssh ¦@¦", "ssh -p ¦ ¦@¦", "ssh-keygen -t ed25519 -C \"¦\"", "scp ¦ ¦@¦:¦", "rsync -avz ¦ ¦@¦:¦", "ping -c 4 ¦",
            "curl -I ¦", "curl -s ¦", "wget ¦", "dig ¦", "nmap -sV ¦", "ip a", "ss -tulpn", "lsof -i :¦", "nc -lvnp ¦", "whois ¦"},
        {"Regex",
            "\\d+", "\\w+", "\\s+", "^¦$", ".*", ".+", "[a-z]+", "[^¦]", "(¦)", "(?:¦)", "(?P<¦>¦)", "¦|¦", "¦{2,5}", "\\n", "\\t"}
    };
    static final String EMO_SMILE = "😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 🫠 😉 😊 😇 🥰 😍 🤩 😘 😗 ☺️ 😚 😙 🥲 😋 😛 😜 🤪 😝 🤑 🤗 🤭 🫢 🫣 🤫 🤔 🫡 🤐 🤨 😐 😑 😶 🫥 😶‍🌫️ 😏 😒 🙄 😬 😮‍💨 🤥 🫨 😌 😔 😪 🤤 😴 🫩 😷 🤒 🤕 🤢 🤮 🤧 🥵 🥶 🥴 😵 😵‍💫 🤯 🤠 🥳 🥸 😎 🤓 🧐 😕 🫤 😟 🙁 ☹️ 😮 😯 😲 😳 🥺 🥹 😦 😧 😨 😰 😥 😢 😭 😱 😖 😣 😞 😓 😩 😫 🥱 😤 😡 😠 🤬 😈 👿 💀 ☠️ 💩 🤡 👹 👺 👻 👽 👾 🤖 😺 😸 😹 😻 😼 😽 🙀 😿 😾 🙈 🙉 🙊 💌 💘 💝 💖 💗 💓 💞 💕 💟 ❣️ 💔 ❤️‍🔥 ❤️‍🩹 ❤️ 🩷 🧡 💛 💚 💙 🩵 💜 🤎 🖤 🩶 🤍 💋 💯 💢 💥 💫 💦 💨 💬 💭 💤";
    static final String EMO_PEOPLE = "👋=👋🏻 🤚=🤚🏻 🖐️=🖐🏻 ✋=✋🏻 🖖=🖖🏻 👌=👌🏻 🤌=🤌🏻 ✌️=✌🏻 🤞=🤞🏻 🤟=🤟🏻 🤘=🤘🏻 🤙=🤙🏻 👈=👈🏻 👉=👉🏻 👆=👆🏻 👇=👇🏻 ☝️=☝🏻 👍=👍🏻 👎=👎🏻 ✊=✊🏻 👊=👊🏻 👏=👏🏻 🙌=🙌🏻 🤝=🤝🏻 🙏=🙏🏻 ✍️=✍🏻 💅=💅🏻 💪=💪🏻 🦾 🦵=🦵🏻 🦶=🦶🏻 👂=👂🏻 👃=👃🏻 🧠 🫀 🫁 🦷 🦴 👀 👁️ 👅 👄 👶=👶🏻 🧒=🧒🏻 👦=👦🏻 👧=👧🏻 🧑=🧑🏻 👨=👨🏻 🧔=🧔🏻 👩=👩🏻 🧓=🧓🏻 👴=👴🏻 👵=👵🏻 🙍=🙍🏻 🙎=🙎🏻 🙅=🙅🏻 🙆=🙆🏻 💁=💁🏻 🙋=🙋🏻 🤦=🤦🏻 🤷=🤷🏻 🧑‍⚕️=🧑🏻‍⚕️ 👨‍⚕️=👨🏻‍⚕️ 👩‍⚕️=👩🏻‍⚕️ 🧑‍🎓=🧑🏻‍🎓 🧑‍🏫=🧑🏻‍🏫 🧑‍🍳=🧑🏻‍🍳 🧑‍💻=🧑🏻‍💻 🧑‍🔬=🧑🏻‍🔬 🧑‍🚀=🧑🏻‍🚀 👮=👮🏻 👷=👷🏻 🤴=🤴🏻 👸=👸🏻 🤵=🤵🏻 👰=👰🏻 🤰=🤰🏻 👼=👼🏻 🎅=🎅🏻 🦸=🦸🏻 🦹=🦹🏻 🧙=🧙🏻 🧛=🧛🏻 🧜=🧜🏻 🧝=🧝🏻 🧟 🧌 💆=💆🏻 💇=💇🏻 🚶=🚶🏻 🧍=🧍🏻 🧎=🧎🏻 🏃=🏃🏻 💃=💃🏻 🕺=🕺🏻 🧖=🧖🏻 🧗=🧗🏻 🏇=🏇🏻 🏂=🏂🏻 🏄=🏄🏻 🏊=🏊🏻 🚴=🚴🏻 🤸=🤸🏻 🧘=🧘🏻 👭 👫 👬 👨‍👩‍👦 👨‍👩‍👧 👨‍👩‍👧‍👦 👪 👤 👥 🗣️ 👣";
    static final String EMO_ANIMAL = "🐵 🐒 🦍 🦧 🐶 🐕 🐩 🐺 🦊 🦝 🐱 🐈 🐈‍⬛ 🦁 🐯 🐅 🐆 🐴 🐎 🦄 🦓 🦌 🐮 🐂 🐄 🐷 🐖 🐗 🐏 🐑 🐐 🐪 🦙 🦒 🐘 🦏 🦛 🐭 🐁 🐀 🐹 🐰 🐇 🦔 🦇 🐻 🐻‍❄️ 🐨 🐼 🦥 🦦 🦨 🦘 🦡 🦃 🐔 🐓 🐣 🐤 🐥 🐦 🐧 🕊️ 🦅 🦆 🦢 🦉 🦩 🦚 🦜 🐸 🐊 🐢 🦎 🐍 🐲 🐉 🦕 🦖 🐳 🐋 🐬 🦭 🐟 🐠 🐡 🦈 🐙 🐚 🦀 🦞 🦐 🦑 🐌 🦋 🐛 🐜 🐝 🐞 🦗 🕷️ 🕸️ 🦂 🦟 🐾 💐 🌸 💮 🌹 🥀 🌺 🌻 🌼 🌷 🌱 🪴 🌲 🌳 🌴 🌵 🌾 🌿 ☘️ 🍀 🍁 🍂 🍃 🍄";
    static final String EMO_FOOD = "🍇 🍈 🍉 🍊 🍋 🍌 🍍 🥭 🍎 🍏 🍐 🍑 🍒 🍓 🫐 🥝 🍅 🥥 🥑 🍆 🥔 🥕 🌽 🌶️ 🥒 🥬 🥦 🧄 🧅 🥜 🌰 🍞 🥐 🥖 🥨 🥯 🥞 🧇 🧀 🍖 🍗 🥩 🥓 🍔 🍟 🍕 🌭 🥪 🌮 🌯 🥙 🥚 🍳 🥘 🍲 🥣 🥗 🍿 🧈 🧂 🥫 🍱 🍘 🍙 🍚 🍛 🍜 🍝 🍠 🍢 🍣 🍤 🍥 🍡 🥟 🥠 🥡 🍦 🍧 🍨 🍩 🍪 🎂 🍰 🧁 🥧 🍫 🍬 🍭 🍮 🍯 🍼 🥛 ☕ 🫖 🍵 🍶 🍾 🍷 🍸 🍹 🍺 🍻 🥂 🥃 🥤 🧋 🧃 🧊 🥢 🍽️ 🍴 🥄 🔪";
    static final String EMO_TRAVEL = "🌍 🌎 🌏 🌐 🗺️ 🗾 🧭 🏔️ ⛰️ 🌋 🗻 🏕️ 🏖️ 🏜️ 🏝️ 🏞️ 🏟️ 🏛️ 🏗️ 🧱 🪨 🪵 🏘️ 🏚️ 🏠 🏡 🏢 🏣 🏤 🏥 🏦 🏨 🏩 🏪 🏫 🏬 🏭 🏯 🏰 💒 🗼 🗽 ⛪ 🕌 🛕 🕍 ⛩️ 🕋 ⛲ ⛺ 🌁 🌃 🏙️ 🌄 🌅 🌆 🌇 🌉 ♨️ 🎠 🎡 🎢 🎪 🚂 🚃 🚄 🚅 🚆 🚇 🚈 🚉 🚋 🚌 🚍 🚎 🚐 🚑 🚒 🚓 🚔 🚕 🚖 🚗 🚘 🚙 🛻 🚚 🚛 🚜 🏎️ 🏍️ 🛵 🦽 🦼 🛺 🚲 🛴 🛹 🚏 🛣️ 🛤️ ⛽ 🚨 🚥 🚦 🛑 🚧 ⚓ ⛵ 🛶 🚤 🛳️ ⛴️ 🛥️ 🚢 ✈️ 🛩️ 🛫 🛬 🪂 💺 🚁 🚠 🚡 🛰️ 🚀 🛸 🛎️ 🧳 ⌛ ⏳ ⌚ ⏰ ⏱️ ⏲️ 🕰️ 🕛 🕐 🕑 🕒 🕓 🕔 🕕 🕖 🕗 🕘 🕙 🕚 🌑 🌒 🌓 🌔 🌕 🌖 🌗 🌘 🌙 🌚 🌛 🌜 🌡️ ☀️ 🌝 🌞 🪐 ⭐ 🌟 🌠 🌌 ☁️ ⛅ ⛈️ 🌤️ 🌥️ 🌦️ 🌧️ 🌨️ 🌩️ 🌪️ 🌫️ 🌬️ 🌀 🌈 🌂 ☂️ ☔ ⛱️ ⚡ ❄️ ☃️ ⛄ ☄️ 🔥 💧 🌊";
    static final String EMO_ACT = "🎃 🎄 🎆 🎇 🧨 ✨ 🎈 🎉 🎊 🎋 🎍 🎎 🎏 🎐 🎑 🧧 🎀 🎁 🎗️ 🎟️ 🎫 🎖️ 🏆 🏅 🥇 🥈 🥉 ⚽ ⚾ 🥎 🏀 🏐 🏈 🏉 🎾 🥏 🎳 🏏 🏑 🏒 🥍 🏓 🏸 🥊 🥋 🥅 ⛳ ⛸️ 🎣 🤿 🎽 🎿 🛷 🥌 🎯 🪀 🪁 🔫 🎱 🔮 🪄 🎮 🕹️ 🎰 🎲 🧩 🧸 🪅 🪩 ♠️ ♥️ ♦️ ♣️ ♟️ 🃏 🀄 🎴 🎭 🖼️ 🎨 🧵 🪡 🧶 🪢";
    static final String EMO_OBJ = "👓 🕶️ 🥽 🥼 🦺 👔 👕 👖 🧣 🧤 🧥 🧦 👗 👘 🥻 🩱 🩲 🩳 👙 👚 👛 👜 👝 🛍️ 🎒 🩴 👞 👟 🥾 🥿 👠 👡 🩰 👢 👑 👒 🎩 🎓 🧢 ⛑️ 📿 💄 💍 💎 🔇 🔈 🔉 🔊 📢 📣 📯 🔔 🔕 🎼 🎵 🎶 🎙️ 🎚️ 🎛️ 🎤 🎧 📻 🎷 🎸 🎹 🎺 🎻 🪕 🥁 📱 📲 ☎️ 📞 📟 📠 🔋 🔌 💻 🖥️ 🖨️ ⌨️ 🖱️ 💽 💾 💿 📀 🧮 🎥 🎞️ 📽️ 🎬 📺 📷 📸 📹 📼 🔍 🔎 🕯️ 💡 🔦 🏮 📔 📕 📖 📗 📘 📙 📚 📓 📒 📃 📜 📄 📰 📑 🔖 🏷️ 💰 🪙 💴 💵 💶 💷 💸 💳 🧾 💹 ✉️ 📧 📨 📩 📤 📥 📦 📫 📪 📬 📭 📮 🗳️ ✏️ ✒️ 🖋️ 🖊️ 🖌️ 🖍️ 📝 💼 📁 📂 🗂️ 📅 📆 🗒️ 🗓️ 📇 📈 📉 📊 📋 📌 📍 📎 🖇️ 📏 📐 ✂️ 🗃️ 🗄️ 🗑️ 🔒 🔓 🔏 🔐 🔑 🗝️ 🔨 🪓 ⛏️ ⚒️ 🛠️ 🗡️ ⚔️ 💣 🏹 🛡️ 🔧 🪛 🔩 ⚙️ 🗜️ ⚖️ 🔗 ⛓️ 🪝 🧰 🧲 🪜 ⚗️ 🧪 🧫 🧬 🔬 🔭 📡 💉 🩸 💊 🩹 🩺 🚪 🛗 🪞 🪟 🛏️ 🛋️ 🪑 🚽 🚿 🛁 🪒 🧴 🧷 🧹 🧺 🧻 🪣 🧼 🫧 🪥 🧽 🧯 🛒 🚬 ⚰️ 🪦 ⚱️ 🧿 🗿";
    static final String EMO_SYM = "🏧 🚮 🚰 ♿ 🚹 🚺 🚻 🚼 🚾 🛂 🛃 🛄 🛅 ⚠️ 🚸 ⛔ 🚫 🚳 🚭 🚯 🚱 🚷 📵 🔞 ☢️ ☣️ ⬆️ ↗️ ➡️ ↘️ ⬇️ ↙️ ⬅️ ↖️ ↕️ ↔️ ↩️ ↪️ ⤴️ ⤵️ 🔃 🔄 🔙 🔚 🔛 🔜 🔝 🛐 ⚛️ 🕉️ ✡️ ☸️ ☯️ ✝️ ☦️ ☪️ ☮️ 🕎 🔯 ♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ⛎ 🔀 🔁 🔂 ▶️ ⏩ ⏭️ ⏯️ ◀️ ⏪ ⏮️ 🔼 ⏫ 🔽 ⏬ ⏸️ ⏹️ ⏺️ ⏏️ 🎦 🔅 🔆 📶 📳 📴 ♀️ ♂️ ⚧️ ✖️ ➕ ➖ ➗ 🟰 ♾️ ‼️ ⁉️ ❓ ❔ ❕ ❗ 〰️ 💱 💲 ⚕️ ♻️ ⚜️ 🔱 📛 🔰 ⭕ ✅ ☑️ ✔️ ❌ ❎ ➰ ➿ 〽️ ✳️ ✴️ ❇️ ©️ ®️ ™️ #️⃣ *️⃣ 0️⃣ 1️⃣ 2️⃣ 3️⃣ 4️⃣ 5️⃣ 6️⃣ 7️⃣ 8️⃣ 9️⃣ 🔟 🔠 🔡 🔢 🔣 🔤 🅰️ 🆎 🅱️ 🆑 🆒 🆓 ℹ️ 🆔 Ⓜ️ 🆕 🆖 🅾️ 🆗 🅿️ 🆘 🆙 🆚 🈁 🈂️ 🈷️ 🈶 🈯 🉐 🈹 🈚 🈲 🉑 🈸 🈴 🈳 ㊗️ ㊙️ 🈺 🈵 🔴 🟠 🟡 🟢 🔵 🟣 🟤 ⚫ ⚪ 🟥 🟧 🟨 🟩 🟦 🟪 🟫 ⬛ ⬜ ◼️ ◻️ ◾ ◽ ▪️ ▫️ 🔶 🔷 🔸 🔹 🔺 🔻 💠 🔘 🔳 🔲";
    static final String EMO_FLAG = "🏁 🚩 🎌 🏴 🏳️ 🏳️‍🌈 🏳️‍⚧️ 🏴‍☠️ 🇦🇪 🇦🇫 🇦🇷 🇦🇹 🇦🇺 🇦🇿 🇧🇪 🇧🇬 🇧🇷 🇨🇦 🇨🇭 🇨🇳 🇨🇿 🇩🇪 🇩🇰 🇩🇿 🇪🇬 🇪🇸 🇪🇺 🇫🇮 🇫🇷 🇬🇧 🇬🇷 🇭🇺 🇮🇩 🇮🇪 🇮🇱 🇮🇳 🇮🇶 🇮🇷 🇮🇸 🇮🇹 🇯🇵 🇰🇷 🇰🇼 🇰🇿 🇱🇧 🇱🇾 🇲🇦 🇲🇽 🇲🇾 🇳🇱 🇳🇴 🇳🇿 🇵🇰 🇵🇱 🇵🇹 🇶🇦 🇷🇴 🇷🇸 🇷🇺 🇸🇦 🇸🇪 🇸🇬 🇸🇾 🇹🇭 🇹🇳 🇹🇷 🇹🇼 🇺🇦 🇦🇪 🇺🇸 🇺🇿 🇻🇳 🇾🇪 🇿🇦 🏴󠁧󠁢󠁥󠁮󠁧󠁿 🏴󠁧󠁢󠁳󠁣󠁴󠁿 🏴󠁧󠁢󠁷󠁬󠁳󠁿";

    // =====================================================================
    //  KLAVYE
    // =====================================================================

    public static class Ime extends InputMethodService {

        int bg, key, fn, pr, ac, tx, mb, kh, gap, radius, bodyH, surf, line;
        float dn, fs;
        String lay, style;
        boolean trq;
        Typeface tf = Typeface.MONOSPACE;

        boolean ctrl, alt, shift, lock, listening, confirmReset, ctrlLock, altLock, ignoreClip;
        int dirtyWords, dictVer;
        String curWord = "";
        List<String> builtinWords;
        HashSet<String> builtinSet;
        LinearLayout suggBar;
        final Map<String, Integer> words = new HashMap<>();
        final Map<String, Integer> bigrams = new HashMap<>();
        Map<String, String[]> nextMap;
        int layer, panel, tab, savedScroll, cmdTab = -1, emoTab = 1;
        long lastSpace;
        String statusText = "";
        EditorInfo ei;
        int navInset;

        boolean floating;
        int dragPadX, dragPadY;
        float dragRawX, dragRawY;
        boolean dragMoved;

        String emoQuery = "";
        List<String[]> emoData = new ArrayList<>();
        BaseAdapter emoAdapter;

        String bgUriStr = "";
        String bgLoadedUri = "";
        Bitmap bgBmp;
        boolean bgLoading;
        boolean overlay;
        String animId = "off";

        FrameLayout outer;
        LinearLayout wrap, kb;
        Backdrop backdrop;
        TrailView trail;
        ScrollView settingsSv;
        TextView statusTv;
        final List<TextView> modViews = new ArrayList<>(), letterViews = new ArrayList<>();
        PopupWindow pop, prev, shotPrev;

        final Handler h = new Handler(Looper.getMainLooper());
        SpeechRecognizer sr;
        ClipboardManager cm;
        final List<String> clips = new ArrayList<>();
        final List<String> pins = new ArrayList<>();

        Uri shotUri;
        long shotId = -1, shotAdded;
        Bitmap shotBmp, shotThumb;
        boolean shotLoading;

        VoiceView voiceView;
        TextView voiceStatus, voiceTx;
        String voiceFinal = "";

        int uiLang;

        final BroadcastReceiver rx = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                if (ACT_VOICE.equals(i.getAction()))
                    h.postDelayed(() -> { if (!listening) { panel = 5; build(); startListening(); } }, 700);
                else if (ACT_SHOT.equals(i.getAction()))
                    h.postDelayed(() -> checkShot(false), 400);
                else if (ACT_BG.equals(i.getAction()))
                    h.postDelayed(() -> { bgBmp = null; bgLoadedUri = ""; build(); }, 200);
            }
        };

        final ClipboardManager.OnPrimaryClipChangedListener clipL = () -> {
            if (ignoreClip) return;
            try {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0) {
                    if (cd.getDescription().hasMimeType("image/*")) return;
                    android.os.PersistableBundle px = cd.getDescription().getExtras();
                    boolean sens = px != null && px.getBoolean("android.content.extra.IS_SENSITIVE", false);
                    CharSequence s = cd.getItemAt(0).coerceToText(this);
                    if (!sens && s != null && s.length() > 0) addClip(s.toString());
                }
            } catch (Exception ignored) {}
        };

        final ContentObserver shotObs = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override public void onChange(boolean selfChange) {
                h.removeCallbacks(shotRun);
                h.postDelayed(shotRun, 700);
            }
        };
        final Runnable shotRun = () -> checkShot(true);

        // ---------- yaşam döngüsü ----------

        @Override public void onCreate() {
            super.onCreate();
            dn = getResources().getDisplayMetrics().density;
            IntentFilter f = new IntentFilter(ACT_VOICE);
            f.addAction(ACT_SHOT);
            f.addAction(ACT_BG);
            if (Build.VERSION.SDK_INT >= 33) registerReceiver(rx, f, Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(rx, f);
            for (String s : gs("clips", "").split("\u0001")) if (!s.isEmpty()) clips.add(s);
            for (String s : gs("pins", "").split("\u0001")) if (!s.isEmpty()) pins.add(s);
            cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) cm.addPrimaryClipChangedListener(clipL);
            try {
                getContentResolver().registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, shotObs);
            } catch (Exception ignored) {}
            loadWords();
            checkShot(false);
        }

        @Override public void onDestroy() {
            try { unregisterReceiver(rx); } catch (Exception ignored) {}
            try { getContentResolver().unregisterContentObserver(shotObs); } catch (Exception ignored) {}
            if (cm != null) cm.removePrimaryClipChangedListener(clipL);
            destroySr();
            super.onDestroy();
        }

        @Override public boolean onEvaluateFullscreenMode() { return false; }

        @Override public View onCreateInputView() {
            outer = new Root(this);
            backdrop = new Backdrop(this);
            outer.addView(backdrop, new FrameLayout.LayoutParams(M, M));
            wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.HORIZONTAL);
            outer.addView(wrap, new FrameLayout.LayoutParams(M, W));
            kb = new LinearLayout(this);
            kb.setOrientation(LinearLayout.VERTICAL);
            trail = new TrailView(this);
            outer.addView(trail, new FrameLayout.LayoutParams(M, M));
            trackInsets();
            build();
            return outer;
        }

        @Override public void onStartInputView(EditorInfo info, boolean restarting) {
            super.onStartInputView(info, restarting);
            ei = info;
            ctrl = alt = shift = lock = ctrlLock = altLock = false;
            layer = 0;
            glideAlts = null;
            if (panel != 1 && panel != 5) panel = 0;
            build();
            autoCap();
            checkShot(false);
            if (outer != null) {
                outer.requestApplyInsets();
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsets wi = outer.getRootWindowInsets();
                    if (wi != null) {
                        int b = wi.getInsets(WindowInsets.Type.navigationBars()
                                | WindowInsets.Type.mandatorySystemGestures()).bottom;
                        if (b != navInset) { navInset = b; applyPad(); }
                    }
                }
            }
        }

        @Override public void onFinishInput() {
            super.onFinishInput();
            ctrl = alt = shift = lock = ctrlLock = altLock = false;
            saveWords();
            dismissPopups();
            if (listening) stopVoice();
        }

        // ---------- ayarlar ----------

        boolean gb(String k, boolean d) { return sp(this).getBoolean(k, d); }
        int gi(String k, int d) { return sp(this).getInt(k, d); }
        String gs(String k, String d) { return sp(this).getString(k, d); }
        int dp(float v) { return Math.round(v * dn); }
        Locale loc() { return trq ? new Locale("tr", "TR") : Locale.ROOT; }
        void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

        String t(String key) {
            for (String[] r : STR) if (r[0].equals(key)) return r[uiLang + 1];
            return key;
        }

        LinearLayout.LayoutParams LP(int w, int hh, float wt) { return new LinearLayout.LayoutParams(w, hh, wt); }

        LinearLayout.LayoutParams mlp() {
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(W, W);
            l.setMargins(dp(3), dp(2), dp(3), dp(2));
            return l;
        }

        void load() {
            String[] th = curTheme();
            int bgB = Color.parseColor(th[2]);
            int keyB = Color.parseColor(th[3]);
            int acB = Color.parseColor(th[5]);
            String a = gs("accent", "");
            int hue = gi("accent_h", 0);
            if (!a.isEmpty()) acB = pc(a, acB);
            else if (hue > 0) acB = Color.HSVToColor(new float[]{hue % 360, 0.8f, 1f});
            int fnB = blend(keyB, acB, 0.14f);
            int surfB = blend(bgB, keyB, 0.75f);

            overlay = !bgUriStr.isEmpty() || !animId.equals("off");
            int alpha = overlay ? Math.max(20, Math.min(255, gi("key_alpha", 84) * 255 / 100)) : 255;

            bg = bgB;
            ac = acB;
            key = al(keyB, alpha);
            fn = al(fnB, alpha);
            surf = al(surfB, Math.min(255, alpha + 40));
            tx = Color.parseColor(th[6]);
            mb = al(Color.parseColor(th[7]), 240);
            pr = Color.parseColor(th[4]);
            line = al(Color.parseColor(th[6]), 60);

            int baseH = Math.max(30, Math.min(120, gi("key_height", 54)));
            if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE)
                baseH = Math.max(32, baseH * 72 / 100);
            kh = dp(baseH);
            gap = dp(gi("key_gap", 3));
            radius = dp(gi("radius", 10));
            fs = gi("font_scale", 100) / 100f;
            lay = gs("layout", "qwerty");
            trq = lay.equals("trq");
            style = gs("style", "fill");
            String f = gs("font", "mono");
            tf = f.equals("sans") ? Typeface.SANS_SERIF : f.equals("serif") ? Typeface.SERIF : Typeface.MONOSPACE;
            bodyH = 5 * (kh + 2 * gap);
        }

        // ---------- inşa ----------

        int screenW() { return getResources().getDisplayMetrics().widthPixels; }
        int screenH() { return getResources().getDisplayMetrics().heightPixels; }

        void build() {
            if (outer == null) return;
            uiLang = "en".equals(gs("ui_lang", "tr")) ? 1 : 0;
            bgUriStr = gs("bg_uri", "");
            animId = gs("anim_theme", "off");
            load();
            modViews.clear();
            letterViews.clear();
            statusTv = null;
            settingsSv = null;
            suggBar = null;
            voiceView = null;
            voiceStatus = null;
            voiceTx = null;
            dismissPopups();
            boolean tb = gb("toolbar", true);
            outer.setBackgroundColor(bg);

            floating = gb("float", false) && panel != 1;
            String oh = gs("onehand", "off");
            boolean one = !oh.equals("off") && panel != 1 && !floating;
            int sw = screenW();
            int kbW = M;
            if (floating) {
                kbW = sw * Math.max(50, Math.min(85, gi("float_pct", 72))) / 100;
                int fx = Math.max(0, Math.min(sw - kbW, dp(gi("float_x", 0))));
                int fy = Math.max(0, Math.min((int) (screenH() * 0.45f), dp(gi("float_y", 0))));
                outer.setPadding(fx, fy, 0, bottomPad());
            } else {
                outer.setPadding(0, 0, 0, bottomPad());
            }
            configureBackdrop();
            kb.removeAllViews();
            wrap.removeAllViews();
            if (kb.getParent() != null) ((ViewGroup) kb.getParent()).removeView(kb);
            kb.setPadding(gap, gap, gap, gap);

            if (floating) kb.addView(floatBar(), new LinearLayout.LayoutParams(M, dp(26)));
            if (tb) kb.addView(toolbar(), new LinearLayout.LayoutParams(M, dp(40)));

            switch (panel) {
                case 1: kb.addView(settingsPanel(), new LinearLayout.LayoutParams(M, settingsH())); break;
                case 2: kb.addView(clipPanel(), new LinearLayout.LayoutParams(M, bodyH + dp(36))); break;
                case 3: kb.addView(cmdPanel(), new LinearLayout.LayoutParams(M, bodyH + dp(36))); break;
                case 4: kb.addView(emojiPanel(), new LinearLayout.LayoutParams(M, bodyH + dp(36))); break;
                case 5: kb.addView(voicePanel(), new LinearLayout.LayoutParams(M, bodyH + dp(36))); break;
                default:
                    if (cursorRowOn()) kb.addView(cursorRow(), new LinearLayout.LayoutParams(M, dp(34)));
                    if (gb("suggest", true) && !isNumeric())
                        kb.addView(suggestBar(), new LinearLayout.LayoutParams(M, dp(36)));
                    for (List<K> r : rows()) kb.addView(makeRow(r));
            }

            if (floating) {
                wrap.addView(kb, new LinearLayout.LayoutParams(kbW, W));
            } else if (one) {
                boolean left = oh.equals("left");
                View side = sideBar(left);
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(sw - kbW, M);
                LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(kbW, W);
                if (left) { wrap.addView(kb, klp); wrap.addView(side, slp); }
                else { wrap.addView(side, slp); wrap.addView(kb, klp); }
            } else {
                wrap.addView(kb, new LinearLayout.LayoutParams(M, W));
            }
        }

        int settingsH() { return Math.min((int) (screenH() * 0.62f), bodyH + dp(96)); }

        void configureBackdrop() {
            if (backdrop == null) return;
            backdrop.configure(bg, animId, Math.round(gi("bg_dim", 25) * 255 / 100f),
                    gi("bg_scale", 100) / 100f, dp(gi("bg_x", 0)), dp(gi("bg_y", 0)),
                    gi("anim_density", 50) / 50f);
            if (!bgUriStr.isEmpty()) {
                if (bgBmp != null && bgUriStr.equals(bgLoadedUri)) backdrop.setBitmap(bgBmp);
                else if (!bgLoading) loadBg();
            } else backdrop.setBitmap(null);
            backdrop.invalidate();
        }

        void loadBg() {
            if (bgUriStr.isEmpty() || bgLoading) return;
            bgLoading = true;
            final String u = bgUriStr;
            new Thread(() -> {
                Bitmap bm = null;
                InputStream in = null;
                try {
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inJustDecodeBounds = true;
                    in = getContentResolver().openInputStream(Uri.parse(u));
                    BitmapFactory.decodeStream(in, null, o);
                    if (in != null) in.close();
                    int s = 1, target = Math.max(720, screenW());
                    while (Math.max(o.outWidth, o.outHeight) / (s * 2) >= target) s *= 2;
                    BitmapFactory.Options o2 = new BitmapFactory.Options();
                    o2.inSampleSize = s;
                    in = getContentResolver().openInputStream(Uri.parse(u));
                    bm = BitmapFactory.decodeStream(in, null, o2);
                } catch (Exception ignored) {
                } finally {
                    try { if (in != null) in.close(); } catch (Exception ignored) {}
                }
                final Bitmap fb = bm;
                h.post(() -> {
                    bgLoading = false;
                    if (fb != null) {
                        bgBmp = fb;
                        bgLoadedUri = u;
                        if (backdrop != null) { backdrop.setBitmap(fb); backdrop.invalidate(); }
                    }
                });
            }).start();
        }

        void trackInsets() {
            if (Build.VERSION.SDK_INT >= 30) {
                outer.setOnApplyWindowInsetsListener((v, ins) -> {
                    int b = ins.getInsets(WindowInsets.Type.navigationBars()
                            | WindowInsets.Type.mandatorySystemGestures()
                            | WindowInsets.Type.systemGestures()).bottom;
                    if (b != navInset) { navInset = b; applyPad(); }
                    return ins;
                });
                outer.requestApplyInsets();
            } else if (Build.VERSION.SDK_INT >= 29) {
                try {
                    if (Settings.Secure.getInt(getContentResolver(), "navigation_mode", 0) == 2) {
                        int id = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
                        if (id > 0) navInset = getResources().getDimensionPixelSize(id);
                    }
                } catch (Exception ignored) {}
            }
        }

        int bottomPad() {
            int auto = gb("nav_pad", true) ? Math.min(navInset, dp(64)) : 0;
            return Math.max(auto, dp(gi("bottom_pad", 0)));
        }

        void applyPad() {
            if (outer == null) return;
            outer.setPadding(outer.getPaddingLeft(), outer.getPaddingTop(), 0, bottomPad());
        }

        void refresh() {
            if (settingsSv != null) savedScroll = settingsSv.getScrollY();
            build();
        }

        void togglePanel(int p) {
            if (panel == 5 && p != 5) stopVoice();
            panel = panel == p ? 0 : p;
            savedScroll = 0;
            glideAlts = null;
            build();
        }

        // ---------- yüzen ----------

        View floatBar() {
            LinearLayout bar = new LinearLayout(this);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(dp(6), 0, dp(4), 0);
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(8));
            d.setColor(surf);
            bar.setBackground(d);
            TextView grip = txt("⠿", 15, al(tx, 190));
            grip.setGravity(Gravity.CENTER);
            bar.addView(grip, LP(0, M, 1f));
            TextView out = txt("⇱", 15, ac);
            out.setGravity(Gravity.CENTER);
            out.setPadding(dp(10), 0, dp(10), 0);
            out.setOnClickListener(v -> { sp(this).edit().putBoolean("float", false).apply(); build(); });
            bar.addView(out, new LinearLayout.LayoutParams(W, M));
            bar.setOnTouchListener(new View.OnTouchListener() {
                @Override public boolean onTouch(View v, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            dragRawX = e.getRawX();
                            dragRawY = e.getRawY();
                            dragPadX = outer.getPaddingLeft();
                            dragPadY = outer.getPaddingTop();
                            dragMoved = false;
                            return true;
                        case MotionEvent.ACTION_MOVE: {
                            dragMoved = true;
                            int sw = screenW();
                            int kw = kb.getWidth() > 0 ? kb.getWidth() : sw * gi("float_pct", 72) / 100;
                            int nx = Math.max(0, Math.min(sw - kw, dragPadX + (int) (e.getRawX() - dragRawX)));
                            int ny = Math.max(0, Math.min((int) (screenH() * 0.45f), dragPadY + (int) (dragRawY - e.getRawY())));
                            outer.setPadding(nx, ny, 0, bottomPad());
                            outer.requestLayout();
                            return true;
                        }
                        case MotionEvent.ACTION_UP:
                            if (dragMoved) sp(Ime.this).edit()
                                    .putInt("float_x", Math.round(outer.getPaddingLeft() / dn))
                                    .putInt("float_y", Math.round(outer.getPaddingTop() / dn)).apply();
                            return true;
                    }
                    return false;
                }
            });
            return bar;
        }

        // ---------- araç çubuğu ----------

        LinearLayout toolbar() {
            LinearLayout t = new LinearLayout(this);
            t.setGravity(Gravity.CENTER_VERTICAL);
            String name = statusText.isEmpty() ? curTheme()[1] : statusText;
            statusTv = txt(name, 11, listening ? ac : al(tx, 150));
            statusTv.setSingleLine(true);
            statusTv.setPadding(dp(6), 0, 0, 0);
            t.addView(statusTv, LP(0, M, 2.2f));
            boolean oneOn = !gs("onehand", "off").equals("off");
            boolean hasShot = shotUri != null;
            String[] ic = {"⚙", "🎤", "📋", "{}", "☺", "⇆", "🖼"};
            for (int i = 0; i < ic.length; i++) {
                final int id = i;
                boolean act = (i == 0 && panel == 1) || (i == 2 && panel == 2) || (i == 3 && panel == 3)
                        || (i == 4 && panel == 4) || (i == 1 && panel == 5) || (i == 5 && oneOn);
                boolean mic = i == 1 && listening;
                TextView b = new TextView(this);
                b.setText(ic[i]);
                b.setGravity(Gravity.CENTER);
                b.setTextSize(17);
                b.setTextColor(mic ? Color.WHITE : act ? ac : tx);
                if (i == 6 && !hasShot) b.setAlpha(0.4f);
                GradientDrawable d = new GradientDrawable();
                d.setCornerRadius(dp(10));
                d.setColor(mic ? 0xFFE53935 : act ? mb : key);
                if (act && !mic) d.setStroke(dp(1), ac);
                b.setBackground(d);
                if (i == 6) bindShot(b);
                else b.setOnClickListener(v -> { feedback(); barTap(id); });
                LinearLayout.LayoutParams lp = LP(0, M, 1f);
                lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                t.addView(b, lp);
            }
            return t;
        }

        void barTap(int id) {
            switch (id) {
                case 0: togglePanel(1); break;
                case 1: toggleVoice(); break;
                case 2: togglePanel(2); break;
                case 3: togglePanel(3); break;
                case 4: togglePanel(4); break;
                case 5: oneHand(); break;
            }
        }

        void oneHand() {
            SharedPreferences.Editor e = sp(this).edit();
            if (gs("onehand", "off").equals("off")) e.putString("onehand", gs("oh_side", "right"));
            else e.putString("onehand", "off");
            e.apply();
            build();
        }

        View sideBar(final boolean left) {
            LinearLayout s = new LinearLayout(this);
            s.setOrientation(LinearLayout.VERTICAL);
            s.setPadding(dp(3), gap, dp(3), gap);
            GradientDrawable sbg = new GradientDrawable();
            sbg.setColor(surf);
            s.setBackground(sbg);
            String[] ic = {"↔", left ? "→" : "←", "⚙"};
            for (int i = 0; i < ic.length; i++) {
                final int id = i;
                TextView b = new TextView(this);
                b.setText(ic[i]);
                b.setGravity(Gravity.CENTER);
                b.setTextSize(20);
                b.setTextColor(i == 1 ? ac : tx);
                GradientDrawable d = new GradientDrawable();
                d.setCornerRadius(radius);
                d.setColor(key);
                b.setBackground(d);
                b.setOnClickListener(v -> {
                    feedback();
                    SharedPreferences.Editor e = sp(Ime.this).edit();
                    if (id == 0) e.putString("onehand", "off");
                    else if (id == 1) {
                        String ns = left ? "right" : "left";
                        e.putString("onehand", ns);
                        e.putString("oh_side", ns);
                    } else { e.apply(); togglePanel(1); return; }
                    e.apply();
                    build();
                });
                LinearLayout.LayoutParams lp = LP(M, 0, 1f);
                lp.setMargins(0, gap, 0, gap);
                s.addView(b, lp);
            }
            return s;
        }

        // ---------- imleç satırı ----------

        boolean cursorRowOn() {
            String m = gs("cursor_row", "off");
            if (m.equals("off")) return false;
            if (m.equals("on")) return true;
            return ei != null && ei.inputType == 0;
        }

        View cursorRow() {
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            int[][] d = {{KeyEvent.KEYCODE_DPAD_LEFT, '←'}, {KeyEvent.KEYCODE_DPAD_UP, '↑'},
                    {KeyEvent.KEYCODE_DPAD_DOWN, '↓'}, {KeyEvent.KEYCODE_DPAD_RIGHT, '→'},
                    {KeyEvent.KEYCODE_MOVE_HOME, '⇱'}, {KeyEvent.KEYCODE_MOVE_END, '⇲'},
                    {KeyEvent.KEYCODE_PAGE_UP, '⇞'}, {KeyEvent.KEYCODE_PAGE_DOWN, '⇟'}};
            for (final int[] x : d) {
                TextView b = new TextView(this);
                b.setText(String.valueOf((char) x[1]));
                b.setGravity(Gravity.CENTER);
                b.setTextSize(15);
                b.setTextColor(tx);
                GradientDrawable g = new GradientDrawable();
                g.setCornerRadius(radius);
                g.setColor(fn);
                b.setBackground(g);
                b.setOnTouchListener(new View.OnTouchListener() {
                    Runnable rp;
                    @Override public boolean onTouch(View v, MotionEvent e) {
                        switch (e.getActionMasked()) {
                            case MotionEvent.ACTION_DOWN:
                                feedback();
                                sendKey(x[0], 0);
                                rp = new Runnable() {
                                    @Override public void run() { sendKey(x[0], 0); h.postDelayed(this, 60); }
                                };
                                h.postDelayed(rp, 350);
                                return true;
                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:
                                h.removeCallbacks(rp);
                                return true;
                        }
                        return true;
                    }
                });
                LinearLayout.LayoutParams lp = LP(0, M, 1f);
                lp.setMargins(gap, gap, gap, gap);
                r.addView(b, lp);
            }
            return r;
        }

        // ---------- tuşlar ----------

        K ch(String s) { return new K(0, s, 0, 1f, false, s.length() == 1 ? exOf(s.charAt(0)) : null, 0); }
        K cd(String l, int code, boolean rep) { return new K(1, l, code, 1f, rep, null, 0); }
        K md(String l, int t, float w) { return new K(t, l, 0, w, false, null, 0); }
        K mc(String l, int code) {
            return new K(7, l, code, 1f, false, null, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON);
        }
        K bs() { return new K(1, "⌫", KeyEvent.KEYCODE_DEL, 1.4f, true, null, 0); }

        List<K> chars(String s) {
            List<K> r = new ArrayList<>();
            for (char c : s.toCharArray()) r.add(ch(String.valueOf(c)));
            return r;
        }

        String[] letterRows() {
            return lay.equals("trq")
                    ? new String[]{"qwertyuıopğü", "asdfghjklşi", "zxcvbnmöç"}
                    : new String[]{"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        }

        boolean topRowOn() {
            String m = gs("top_mode", "auto");
            if (m.equals("on")) return true;
            if (m.equals("off")) return false;
            return ei != null && ei.inputType == 0;
        }

        boolean splitOn() {
            if (floating) return false;
            if (!gs("onehand", "off").equals("off")) return false;
            String m = gs("split", "auto");
            if (m.equals("off")) return false;
            if (m.equals("on")) return true;
            return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        }

        List<List<K>> rows() {
            if (isNumeric()) return numRows();
            boolean compact = gb("compact", true);
            boolean showNum = gb("number_row", false);
            boolean hintDigits = gb("hint_digits", true) && !showNum && layer == 0;
            List<List<K>> o = new ArrayList<>();

            if (topRowOn()) {
                List<K> r0 = new ArrayList<>();
                r0.add(cd("Esc", KeyEvent.KEYCODE_ESCAPE, false));
                r0.add(cd("Tab", KeyEvent.KEYCODE_TAB, false));
                r0.add(md("Ctrl", 2, 1.15f));
                r0.add(md("Alt", 3, 1.15f));
                r0.add(ch("/")); r0.add(ch("|")); r0.add(ch("-")); r0.add(ch("_"));
                r0.add(cd("←", KeyEvent.KEYCODE_DPAD_LEFT, true));
                r0.add(cd("↑", KeyEvent.KEYCODE_DPAD_UP, true));
                r0.add(cd("↓", KeyEvent.KEYCODE_DPAD_DOWN, true));
                r0.add(cd("→", KeyEvent.KEYCODE_DPAD_RIGHT, true));
                o.add(r0);
            }

            if (showNum) {
                List<K> r1 = new ArrayList<>(chars("1234567890"));
                r1.add(ch("="));
                o.add(r1);
            }

            String[] L = letterRows();
            List<K> a = new ArrayList<>(), b, c = new ArrayList<>();
            if (layer == 0) {
                String digits = "1234567890";
                for (int i = 0; i < L[0].length(); i++) {
                    char c0 = L[0].charAt(i);
                    if (hintDigits && i < 10) {
                        String e0 = exOf(c0);
                        K k = new K(0, String.valueOf(c0), 0, 1f, false, digits.charAt(i) + (e0 == null ? "" : e0), 0);
                        k.hint = true;
                        a.add(k);
                    } else a.add(ch(String.valueOf(c0)));
                }
                b = chars(L[1]);
                if (compact && L[1].length() <= 9) {
                    b.add(0, new K(8, "", 0, 0.5f, false, null, 0));
                    b.add(new K(8, "", 0, 0.5f, false, null, 0));
                }
                c.add(md("⇧", 4, 1.4f));
                c.addAll(chars(L[2]));
                c.add(bs());
            } else if (layer == 1) {
                if (showNum) {
                    a = chars("~`€£¥°§•©®");
                    b = chars("[]{}<>\\|;:\"");
                    c.add(md("⇧", 4, 1.4f));
                    c.addAll(chars("?!+=%#@&"));
                    c.add(bs());
                } else {
                    a = chars("1234567890");
                    b = chars("@#$%&-+()/");
                    c.add(md("⇧", 4, 1.4f));
                    c.addAll(chars("*\"':;!?"));
                    c.add(bs());
                }
            } else {
                for (int i = 0; i < 12; i++) a.add(cd("F" + (i + 1), KeyEvent.KEYCODE_F1 + i, false));
                b = new ArrayList<>();
                b.add(cd("Home", KeyEvent.KEYCODE_MOVE_HOME, true));
                b.add(cd("End", KeyEvent.KEYCODE_MOVE_END, true));
                b.add(cd("PgUp", KeyEvent.KEYCODE_PAGE_UP, true));
                b.add(cd("PgDn", KeyEvent.KEYCODE_PAGE_DOWN, true));
                b.add(cd("Ins", KeyEvent.KEYCODE_INSERT, false));
                b.add(cd("Del", KeyEvent.KEYCODE_FORWARD_DEL, true));
                c.add(mc("^C", KeyEvent.KEYCODE_C)); c.add(mc("^D", KeyEvent.KEYCODE_D));
                c.add(mc("^Z", KeyEvent.KEYCODE_Z)); c.add(mc("^L", KeyEvent.KEYCODE_L));
                c.add(mc("^R", KeyEvent.KEYCODE_R)); c.add(mc("^A", KeyEvent.KEYCODE_A));
                c.add(mc("^E", KeyEvent.KEYCODE_E)); c.add(mc("^U", KeyEvent.KEYCODE_U));
                c.add(mc("^W", KeyEvent.KEYCODE_W)); c.add(mc("^X", KeyEvent.KEYCODE_X));
                c.add(bs());
            }
            o.add(a); o.add(b); o.add(c);

            List<K> r5 = new ArrayList<>();
            if (compact) {
                r5.add(md(layer == 0 ? "?123" : layer == 1 ? "FN" : "ABC", 5, 1.5f));
                r5.add(ch(","));
                r5.add(new K(9, "☺", 1, 1f, false, null, 0));
                r5.add(new K(6, "", 0, 4.2f, false, null, 0));
                r5.add(ch("."));
                r5.add(new K(1, "↵", KeyEvent.KEYCODE_ENTER, 1.5f, false, null, 0));
            } else {
                r5.add(md(layer == 0 ? "SYM" : layer == 1 ? "FN" : "ABC", 5, 1.4f));
                r5.add(md("Ctrl", 2, 1.2f));
                r5.add(md("Alt", 3, 1.2f));
                r5.add(ch(","));
                r5.add(new K(6, "", 0, 4.2f, false, null, 0));
                r5.add(ch("."));
                r5.add(new K(1, "↵", KeyEvent.KEYCODE_ENTER, 1.4f, false, null, 0));
            }
            o.add(r5);
            return o;
        }

        LinearLayout makeRow(List<K> keysIn) {
            List<K> keys = keysIn;
            if (splitOn() && keysIn.size() >= 5) {
                keys = new ArrayList<>(keysIn);
                keys.add(keys.size() / 2, new K(8, "", 0, 0.9f, false, null, 0));
            }
            LinearLayout row = new LinearLayout(this);
            float sum = 0;
            for (K k : keys) sum += k.w;
            row.setWeightSum(sum);
            for (K k : keys) {
                if (k.t == 8) {
                    row.addView(new View(this), new LinearLayout.LayoutParams(0, M, k.w));
                    continue;
                }
                KeyTv v = new KeyTv(this);
                if (k.hint && k.ex != null && !k.ex.isEmpty()) {
                    v.hint = k.ex.substring(0, 1);
                    v.hp.setTextSize(kh * 0.26f * fs);
                    v.hp.setColor(al(tx, 180));
                    v.hp.setTypeface(Typeface.SANS_SERIF);
                }
                v.setTag(k);
                v.setGravity(Gravity.CENTER);
                v.setTypeface(tf);
                String label = k.l;
                if (k.t == 6) label = gb("space_label", true) ? (trq ? "TR" : "EN") : "";
                v.setText(label);
                v.setTextSize(TypedValue.COMPLEX_UNIT_PX, (k.l.length() > 1 ? 0.27f : 0.36f) * kh * fs);
                v.setIncludeFontPadding(false);
                v.setSingleLine(true);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, M, k.w);
                lp.setMargins(gap, gap, gap, gap);
                v.setLayoutParams(lp);
                paint(v, false);
                if (k.t >= 2 && k.t <= 4) modViews.add(v);
                if (k.t == 0 && k.l.length() == 1 && Character.isLetter(k.l.charAt(0))) letterViews.add(v);
                attach(v, k);
                row.addView(v);
            }
            row.setLayoutParams(new LinearLayout.LayoutParams(M, kh + gap * 2));
            return row;
        }

        boolean on(K k) {
            return (k.t == 2 && ctrl) || (k.t == 3 && alt) || (k.t == 4 && (shift || lock));
        }

        void paint(TextView v, boolean pressed) {
            K k = (K) v.getTag();
            boolean a = on(k);
            boolean enter = k.t == 1 && k.code == KeyEvent.KEYCODE_ENTER;
            int base = (k.t == 0 || k.t == 6 || k.t == 9) ? key : fn;
            int fill = pressed ? pr : a ? mb : enter ? ac : base;
            GradientDrawable d;
            if (style.equals("gradient") && !pressed && !a && !enter) {
                d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{blend(fill, Color.WHITE, 0.10f), fill});
            } else {
                d = new GradientDrawable();
                if (style.equals("outline") && !pressed && !a && !enter) {
                    d.setColor(Color.TRANSPARENT);
                    d.setStroke(Math.max(1, dp(1.5f)), al(ac, 150));
                } else d.setColor(fill);
            }
            if (a) d.setStroke(dp(locked(k) ? 3.5f : 2), ac);
            d.setCornerRadius((enter || k.t == 5) && gb("compact", true) ? Math.max(radius, kh / 2) : radius);
            v.setBackground(d);
            v.setTextColor(enter && !pressed ? bg : a ? ac : tx);
        }

        void upd() {
            for (TextView v : modViews) paint(v, false);
            boolean up = (shift || lock) && gb("caps_labels", true);
            for (TextView v : letterViews) {
                String s = ((K) v.getTag()).l;
                v.setText(up ? s.toUpperCase(loc()) : s);
            }
        }

        // ---------- dokunma ----------

        List<TextView> altCells;
        String altStr = "";
        int altLeft, altCell, altSel = -1, altKeyTop, altKeyH;
        final Runnable dismissAltR = () -> dismissPopups();

        boolean glideOn() {
            return gb("glide", true) && layer == 0 && suggestOk() && !isNumeric();
        }

        void attach(final TextView v, final K k) {
            final boolean letter = k.t == 0 && k.l.length() == 1 && Character.isLetter(k.l.charAt(0));
            v.setOnTouchListener(new View.OnTouchListener() {
                boolean sent, fired, moved, glide;
                float lastX, downX, downRawX, downRawY;
                Runnable lpR, rpR;

                @Override public boolean onTouch(View x, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            dismissPopups();
                            sent = fired = moved = glide = false;
                            lastX = e.getX();
                            downX = lastX;
                            downRawX = e.getRawX();
                            downRawY = e.getRawY();
                            paint(v, true);
                            feedback();
                            if (k.t == 0 && gb("preview", true)) showPreview(v, k);
                            if (k.t == 0 && k.ex != null) {
                                lpR = () -> { fired = true; paint(v, false); dismissPrev(); showAlternates(v, k); };
                                h.postDelayed(lpR, gi("long_ms", 350));
                            } else if (k.t == 4) {
                                lpR = () -> { fired = true; lock = !lock; shift = lock; upd(); };
                                h.postDelayed(lpR, gi("long_ms", 350));
                            } else if (k.t == 2 || k.t == 3) {
                                lpR = () -> {
                                    fired = true;
                                    if (k.t == 2) { ctrlLock = !ctrlLock; ctrl = ctrlLock; }
                                    else { altLock = !altLock; alt = altLock; }
                                    upd();
                                };
                                h.postDelayed(lpR, gi("long_ms", 350));
                            } else if (k.t == 5) {
                                lpR = () -> { fired = true; panel = 1; savedScroll = 0; build(); };
                                h.postDelayed(lpR, 500);
                            } else if (k.rep) {
                                press(k);
                                sent = true;
                                rpR = new Runnable() {
                                    @Override public void run() { press(k); h.postDelayed(this, gi("repeat_ms", 55)); }
                                };
                                h.postDelayed(rpR, gi("repeat_delay", 400));
                            }
                            return true;

                        case MotionEvent.ACTION_MOVE:
                            if (fired && altCells != null) { updateAlt(e.getRawX(), e.getRawY()); return true; }
                            if (glide) { glideMove(e.getRawX(), e.getRawY()); return true; }
                            if (letter && !fired && !moved && glideOn()) {
                                float ddx = e.getRawX() - downRawX, ddy = e.getRawY() - downRawY;
                                boolean out = e.getX() < 0 || e.getX() > v.getWidth() || e.getY() < 0 || e.getY() > v.getHeight();
                                if (out && Math.hypot(ddx, ddy) > dp(10)) {
                                    glide = true;
                                    if (lpR != null) h.removeCallbacks(lpR);
                                    dismissPrev();
                                    paint(v, false);
                                    glideStart(downRawX, downRawY);
                                    glideMove(e.getRawX(), e.getRawY());
                                    return true;
                                }
                            }
                            if (k.t == 6 && gb("swipe_cursor", true)) {
                                float dx = e.getX() - lastX;
                                if (Math.abs(dx) > dp(18)) {
                                    moved = true;
                                    sendKey(dx > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT, 0);
                                    lastX = e.getX();
                                }
                            } else if (k.t == 1 && k.code == KeyEvent.KEYCODE_DEL && gb("swipe_del", true)) {
                                if (!moved && e.getX() - downX < -dp(60)) {
                                    moved = true;
                                    if (rpR != null) h.removeCallbacks(rpR);
                                    deleteWord();
                                }
                            }
                            return true;

                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            boolean up = e.getActionMasked() == MotionEvent.ACTION_UP;
                            if (lpR != null) h.removeCallbacks(lpR);
                            if (rpR != null) h.removeCallbacks(rpR);
                            lpR = rpR = null;
                            dismissPrev();
                            paint(v, false);
                            if (glide) {
                                if (up) glideEnd(k); else glideCancel();
                                return true;
                            }
                            if (fired && altCells != null) {
                                if (up && altSel >= 0) commitAlt(altSel);
                                else if (up) h.postDelayed(dismissAltR, 4000);
                                else dismissPopups();
                                return true;
                            }
                            if (up && !fired && !sent && !moved) press(k);
                            return true;
                    }
                    return false;
                }
            });
        }

        void press(K k) {
            glideAlts = null;
            switch (k.t) {
                case 2: ctrl = !ctrl; if (!ctrl) ctrlLock = false; upd(); return;
                case 3: alt = !alt; if (!alt) altLock = false; upd(); return;
                case 4: shift = !shift; if (!shift) lock = false; upd(); return;
                case 5: layer = (layer + 1) % 3; build(); return;
                case 9: togglePanel(4); return;
                case 6: space(); break;
                case 1: sendKey(k.code, meta()); break;
                case 7: sendKey(k.code, k.meta); break;
                default: chr(k.l.charAt(0));
            }
            if (!k.rep) { clear(); autoCap(); }
        }

        // ---------- aksan balonu ----------

        void showAlternates(TextView anchor, K k) {
            dismissPopups();
            altStr = k.ex;
            altCells = new ArrayList<>();
            altSel = -1;
            int p = dp(4);
            altCell = Math.max(kh * 9 / 10, dp(42));
            LinearLayout box = new LinearLayout(this);
            GradientDrawable d = new GradientDrawable();
            d.setColor(fn);
            d.setStroke(dp(1.5f), ac);
            d.setCornerRadius(dp(12));
            box.setBackground(d);
            box.setPadding(p, p, p, p);
            for (int i = 0; i < altStr.length(); i++) {
                final int idx = i;
                TextView t = new TextView(this);
                t.setGravity(Gravity.CENTER);
                t.setText(String.valueOf(altStr.charAt(i)));
                t.setTypeface(tf);
                t.setTextSize(TypedValue.COMPLEX_UNIT_PX, kh * 0.42f);
                t.setTextColor(tx);
                t.setLayoutParams(new LinearLayout.LayoutParams(altCell, kh));
                t.setOnClickListener(v -> commitAlt(idx));
                altCells.add(t);
                box.addView(t);
            }
            int boxW = altStr.length() * altCell + 2 * p, boxH = kh + 2 * p;
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            int left = loc[0] + anchor.getWidth() / 2 - boxW / 2;
            left = Math.max(dp(2), Math.min(screenW() - boxW - dp(2), left));
            altLeft = left + p;
            altKeyTop = loc[1];
            altKeyH = anchor.getHeight();
            try {
                pop = new PopupWindow(box, boxW, boxH, false);
                pop.setClippingEnabled(false);
                pop.setOutsideTouchable(true);
                pop.showAsDropDown(anchor, left - loc[0], -(anchor.getHeight() + boxH + dp(6)));
            } catch (Exception ex) { pop = null; altCells = null; }
        }

        void updateAlt(float rx, float ry) {
            if (altCells == null) return;
            int idx = -1;
            if (ry < altKeyTop + altKeyH * 0.55f) {
                idx = (int) Math.floor((rx - altLeft) / (float) altCell);
                idx = Math.max(0, Math.min(altCells.size() - 1, idx));
            }
            if (idx == altSel) return;
            altSel = idx;
            for (int i = 0; i < altCells.size(); i++) {
                TextView t = altCells.get(i);
                GradientDrawable g = new GradientDrawable();
                g.setCornerRadius(dp(8));
                g.setColor(i == idx ? ac : Color.TRANSPARENT);
                t.setBackground(g);
                t.setTextColor(i == idx ? bg : tx);
            }
        }

        void commitAlt(int idx) {
            if (idx < 0 || idx >= altStr.length()) return;
            String s = String.valueOf(altStr.charAt(idx));
            put(shift || lock ? s.toUpperCase(loc()) : s);
            clear();
            autoCap();
            dismissPopups();
        }

        void dismissPopups() {
            dismissPrev();
            h.removeCallbacks(dismissAltR);
            if (pop != null) { try { pop.dismiss(); } catch (Exception ignored) {} pop = null; }
            altCells = null;
            altSel = -1;
            dismissShotPrev();
        }

        // ---------- kaydırarak yazma ----------

        final List<float[]> gPath = new ArrayList<>();
        char[] gKeys = new char[0];
        float[] gx = new float[0], gy = new float[0];
        float gKw = 1;
        int trailX, trailY;
        List<String> glideAlts;
        int glideLen;
        String[] gw = new String[0];
        int[] gr = new int[0];
        int gVer = -1;
        String gLay = "";

        void ensureGlideDict() {
            if (gVer == dictVer && gLay.equals(lay) && gw.length > 0) return;
            gVer = dictVer;
            gLay = lay;
            Map<String, Integer> rank = new HashMap<>();
            String a = trq ? WORDS_TR : WORDS_EN, b = trq ? WORDS_EN : WORDS_TR;
            int i = 0;
            for (String s : a.split(" ")) if (!s.isEmpty() && !rank.containsKey(s)) rank.put(s, i++);
            i = 0;
            for (String s : b.split(" ")) if (!s.isEmpty() && !rank.containsKey(s)) rank.put(s, 700 + i++);
            for (Map.Entry<String, Integer> e : words.entrySet()) {
                int r = Math.max(0, 160 - Math.min(e.getValue(), 60) * 2);
                Integer o = rank.get(e.getKey());
                if (o == null || r < o) rank.put(e.getKey(), r);
            }
            gw = new String[rank.size()];
            gr = new int[rank.size()];
            int n = 0;
            for (Map.Entry<String, Integer> e : rank.entrySet()) { gw[n] = e.getKey(); gr[n] = e.getValue(); n++; }
        }

        void glideStart(float rx, float ry) {
            gPath.clear();
            int n = letterViews.size();
            gKeys = new char[n];
            gx = new float[n];
            gy = new float[n];
            int[] l = new int[2];
            float ws = 0;
            for (int i = 0; i < n; i++) {
                TextView t = letterViews.get(i);
                t.getLocationOnScreen(l);
                gKeys[i] = ((K) t.getTag()).l.charAt(0);
                gx[i] = l[0] + t.getWidth() / 2f;
                gy[i] = l[1] + t.getHeight() / 2f;
                ws += t.getWidth();
            }
            gKw = n > 0 ? ws / n : dp(36);
            gPath.add(new float[]{rx, ry});
            int[] tl = new int[2];
            trail.getLocationOnScreen(tl);
            trailX = tl[0];
            trailY = tl[1];
            if (gb("glide_trail", true)) {
                trail.begin(ac, dp(7));
                trail.add(rx - trailX, ry - trailY);
            }
            ensureGlideDict();
        }

        void glideMove(float rx, float ry) {
            if (gPath.isEmpty()) return;
            float[] last = gPath.get(gPath.size() - 1);
            if (Math.abs(rx - last[0]) + Math.abs(ry - last[1]) < dp(2)) return;
            gPath.add(new float[]{rx, ry});
            if (gb("glide_trail", true)) trail.add(rx - trailX, ry - trailY);
        }

        void glideCancel() {
            trail.end();
            gPath.clear();
        }

        void glideEnd(K startKey) {
            trail.end();
            List<String> c = decodeGlide();
            float len = pathLen();
            gPath.clear();
            if (c.isEmpty()) {
                if (len < gKw * 1.3f) press(startKey);
                return;
            }
            commitGlide(c);
        }

        float pathLen() {
            float s = 0;
            for (int i = 1; i < gPath.size(); i++) {
                float[] a = gPath.get(i - 1), b = gPath.get(i);
                s += (float) Math.hypot(a[0] - b[0], a[1] - b[1]);
            }
            return s;
        }

        int keyIdx(char c) {
            for (int i = 0; i < gKeys.length; i++) if (gKeys[i] == c) return i;
            return -1;
        }

        void resample(float[] xs, float[] ys, int m, float[] ox, float[] oy, int n) {
            float total = 0;
            for (int i = 1; i < m; i++) total += (float) Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
            if (total <= 0 || m < 2) {
                for (int i = 0; i < n; i++) { ox[i] = xs[0]; oy[i] = ys[0]; }
                return;
            }
            float step = total / (n - 1);
            int seg = 1;
            float segStart = 0;
            for (int i = 0; i < n; i++) {
                float target = i * step;
                while (seg < m - 1) {
                    float sl = (float) Math.hypot(xs[seg] - xs[seg - 1], ys[seg] - ys[seg - 1]);
                    if (segStart + sl >= target) break;
                    segStart += sl;
                    seg++;
                }
                float sl = (float) Math.hypot(xs[seg] - xs[seg - 1], ys[seg] - ys[seg - 1]);
                float t = sl > 0 ? Math.max(0, Math.min(1, (target - segStart) / sl)) : 0;
                ox[i] = xs[seg - 1] + (xs[seg] - xs[seg - 1]) * t;
                oy[i] = ys[seg - 1] + (ys[seg] - ys[seg - 1]) * t;
            }
        }

        List<String> decodeGlide() {
            List<String> out = new ArrayList<>();
            int np = gPath.size();
            if (np < 3 || gKeys.length == 0) return out;
            float len = pathLen();
            if (len < gKw * 1.2f) return out;
            float[] pxs = new float[np], pys = new float[np];
            for (int i = 0; i < np; i++) { pxs[i] = gPath.get(i)[0]; pys[i] = gPath.get(i)[1]; }
            final int N = 32, D = 96;
            float[] ux = new float[N], uy = new float[N], dx = new float[D], dy = new float[D];
            resample(pxs, pys, np, ux, uy, N);
            resample(pxs, pys, np, dx, dy, D);
            float sx = pxs[0], sy = pys[0], ex = pxs[np - 1], ey = pys[np - 1];

            double[] bestSc = {1e9, 1e9, 1e9, 1e9};
            int[] best = {-1, -1, -1, -1};
            float[] qx = new float[32], qy = new float[32], ix = new float[N], iy = new float[N];
            for (int w = 0; w < gw.length; w++) {
                String s = gw[w];
                int L = s.length();
                if (L < 2 || L > 24) continue;
                int fi = keyIdx(s.charAt(0)), li = keyIdx(s.charAt(L - 1));
                if (fi < 0 || li < 0) continue;
                if (Math.hypot(gx[fi] - sx, gy[fi] - sy) > gKw * 2.2f) continue;
                if (Math.hypot(gx[li] - ex, gy[li] - ey) > gKw * 2.2f) continue;
                int m = 0;
                boolean ok = true;
                for (int i = 0; i < L; i++) {
                    int ki = keyIdx(s.charAt(i));
                    if (ki < 0) { ok = false; break; }
                    if (m > 0 && qx[m - 1] == gx[ki] && qy[m - 1] == gy[ki]) continue;
                    qx[m] = gx[ki];
                    qy[m] = gy[ki];
                    m++;
                }
                if (!ok || m < 2) continue;
                float il = 0;
                for (int i = 1; i < m; i++) il += (float) Math.hypot(qx[i] - qx[i - 1], qy[i] - qy[i - 1]);
                float ratio = il / len;
                if (ratio < 0.4f || ratio > 2.4f) continue;
                resample(qx, qy, m, ix, iy, N);
                double sum = 0;
                for (int i = 0; i < N; i++) sum += Math.hypot(ux[i] - ix[i], uy[i] - iy[i]);
                double sc = sum / N / gKw;
                int miss = 0;
                for (int i = 1; i < m - 1; i++) {
                    double md = 1e9;
                    for (int j = 0; j < D; j++) md = Math.min(md, Math.hypot(qx[i] - dx[j], qy[i] - dy[j]));
                    if (md > gKw * 0.9) miss++;
                }
                sc += 0.5 * miss + 0.35 * Math.abs(Math.log(ratio)) + 0.1 * Math.log(gr[w] + 20);
                for (int r = 0; r < 4; r++) {
                    if (sc < bestSc[r]) {
                        for (int q = 3; q > r; q--) { bestSc[q] = bestSc[q - 1]; best[q] = best[q - 1]; }
                        bestSc[r] = sc;
                        best[r] = w;
                        break;
                    }
                }
            }
            for (int r = 0; r < 4; r++) if (best[r] >= 0 && bestSc[r] < 3.2) out.add(gw[best[r]]);
            return out;
        }

        String caseWord(String s) {
            if (lock) return s.toUpperCase(loc());
            if (shift) return s.substring(0, 1).toUpperCase(loc()) + s.substring(1);
            return s;
        }

        void commitGlide(List<String> c) {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            List<String> cased = new ArrayList<>();
            for (String s : c) cased.add(caseWord(s));
            CharSequence b = ic.getTextBeforeCursor(1, 0);
            if (b != null && b.length() == 1) {
                char pc = b.charAt(0);
                if (Character.isLetterOrDigit(pc) || ".,;:!?)".indexOf(pc) >= 0) put(" ");
            }
            String w = cased.get(0);
            put(w + " ");
            glideAlts = cased;
            glideLen = w.length() + 1;
            clear();
            autoCap();
            updateSuggest();
        }

        void replaceGlide(String s) {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            feedback();
            ic.deleteSurroundingText(glideLen, 0);
            ic.commitText(s + " ", 1);
            glideLen = s.length() + 1;
            if (glideAlts != null) { glideAlts.remove(s); glideAlts.add(0, s); }
            learnWord(s);
            updateSuggest();
        }

        // ---------- kısayollar ----------

        List<String[]> shortcuts() {
            List<String[]> l = new ArrayList<>();
            for (String s : gs("shortcuts", "").split("\u0001")) {
                int i = s.indexOf('\u0002');
                if (i <= 0) continue;
                l.add(new String[]{s.substring(0, i), s.substring(i + 1)});
            }
            return l;
        }

        void saveShortcuts(List<String[]> l) {
            StringBuilder sb = new StringBuilder();
            for (String[] x : l) {
                if (sb.length() > 0) sb.append('\u0001');
                sb.append(x[0]).append('\u0002').append(x[1]);
            }
            sp(this).edit().putString("shortcuts", sb.toString()).apply();
        }

        void addShortcut(String trig, String exp) {
            List<String[]> l = shortcuts();
            for (Iterator<String[]> it = l.iterator(); it.hasNext(); )
                if (it.next()[0].equalsIgnoreCase(trig)) it.remove();
            l.add(new String[]{trig, exp});
            saveShortcuts(l);
        }

        String shortcutFor(String w) {
            if (w.isEmpty()) return null;
            for (String[] x : shortcuts()) if (x[0].equalsIgnoreCase(w)) return x[1];
            return null;
        }

        // ---------- sonraki kelime ----------

        Map<String, String[]> nextMap() {
            if (nextMap == null) {
                nextMap = new HashMap<>();
                for (String[] x : NEXT_TR) nextMap.put(x[0], x);
                for (String[] x : NEXT_EN) if (!nextMap.containsKey(x[0])) nextMap.put(x[0], x);
            }
            return nextMap;
        }

        String prevWord() {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return "";
            CharSequence b = ic.getTextBeforeCursor(40, 0);
            if (b == null) return "";
            int i = b.length();
            while (i > 0 && Character.isWhitespace(b.charAt(i - 1))) i--;
            int e = i;
            while (i > 0 && Character.isLetter(b.charAt(i - 1))) i--;
            return e > i ? b.subSequence(i, e).toString() : "";
        }

        List<String> nextCandidates(String w) {
            List<String> out = new ArrayList<>();
            if (w.isEmpty()) return out;
            String lw = w.toLowerCase(loc());
            String[] st = nextMap().get(lw);
            if (st != null) for (int i = 1; i < st.length; i++) out.add(st[i]);
            List<String> learned = new ArrayList<>();
            for (Map.Entry<String, Integer> e : bigrams.entrySet()) {
                int i = e.getKey().indexOf('\u0002');
                if (i <= 0 || !e.getKey().substring(0, i).equals(lw)) continue;
                String n = e.getKey().substring(i + 1);
                if (!out.contains(n)) learned.add(n);
            }
            Collections.sort(learned, (a, b) -> bigrams.get(lw + "\u0002" + b) - bigrams.get(lw + "\u0002" + a));
            for (String s : learned) { out.add(0, s); if (out.size() >= 4) break; }
            while (out.size() > 3) out.remove(out.size() - 1);
            return out;
        }

        void applyNext(String s) {
            feedback();
            put(s + " ");
            learnWord(s);
            clear();
            autoCap();
        }

        // ---------- düzeltme ----------

        HashSet<String> builtinSet() {
            if (builtinSet == null) builtinSet = new HashSet<>(builtin());
            return builtinSet;
        }

        boolean near(String a, String b) {
            int la = a.length(), lb = b.length();
            if (la == lb) {
                int d = 0;
                for (int i = 0; i < la; i++) if (a.charAt(i) != b.charAt(i)) { if (++d > 1) return false; }
                return d == 1;
            }
            if (Math.abs(la - lb) != 1) return false;
            String s = la < lb ? a : b, l = la < lb ? b : a;
            int i = 0, j = 0, d = 0;
            while (i < s.length() && j < l.length()) {
                if (s.charAt(i) == l.charAt(j)) { i++; j++; continue; }
                if (++d > 1) return false;
                j++;
            }
            return true;
        }

        String autoCorrect(String w) {
            if (!gb("autocorrect", true) || !suggestOk() || w.length() < 3) return w;
            String lw = w.toLowerCase(loc());
            if (words.containsKey(lw) || builtinSet().contains(lw)) return w;
            String best = null;
            int bestN = 0;
            for (String c : builtin()) {
                if (!near(lw, c)) continue;
                Integer uc = words.get(c);
                int n = 1 + (uc == null ? 0 : uc);
                if (n > bestN) { bestN = n; best = c; }
            }
            for (Map.Entry<String, Integer> e : words.entrySet()) {
                if (e.getValue() > bestN && near(lw, e.getKey())) { best = e.getKey(); bestN = e.getValue(); }
            }
            if (best == null) return w;
            return Character.isUpperCase(w.charAt(0))
                    ? best.substring(0, 1).toUpperCase(loc()) + best.substring(1) : best;
        }

        void space() {
            if (ctrl || alt) { sendKey(KeyEvent.KEYCODE_SPACE, meta()); return; }
            String cur = currentWord();

            String sc = shortcutFor(cur);
            if (sc != null) {
                InputConnection icc = getCurrentInputConnection();
                if (icc != null) {
                    icc.deleteSurroundingText(cur.length(), 0);
                    icc.commitText(sc, 1);
                }
                put(" ");
                lastSpace = 0;
                return;
            }

            String pw = prevWord();
            if (!pw.isEmpty() && !cur.isEmpty()) {
                String key = pw.toLowerCase(loc()) + "\u0002" + cur.toLowerCase(loc());
                Integer c = bigrams.get(key);
                bigrams.put(key, c == null ? 1 : c + 1);
            }

            String fix = autoCorrect(cur);
            if (!cur.isEmpty() && !fix.equals(cur)) {
                InputConnection icc = getCurrentInputConnection();
                if (icc != null) {
                    icc.deleteSurroundingText(cur.length(), 0);
                    icc.commitText(fix, 1);
                }
            }
            learnWord(fix);

            long now = System.currentTimeMillis();
            InputConnection ic = getCurrentInputConnection();
            if (gb("dsp", false) && ic != null && now - lastSpace < 450) {
                CharSequence b = ic.getTextBeforeCursor(2, 0);
                if (b != null && b.length() == 2 && b.charAt(1) == ' ' && Character.isLetterOrDigit(b.charAt(0))) {
                    ic.deleteSurroundingText(1, 0);
                    put(". ");
                    lastSpace = 0;
                    return;
                }
            }
            put(" ");
            lastSpace = now;
        }

        void chr(char c) {
            if (ctrl || alt) {
                Integer code = kc(Character.toLowerCase(c));
                if (code != null) { sendKey(code, meta()); return; }
            }
            String s = String.valueOf(c);
            if (shift || lock) {
                if (Character.isLetter(c)) s = s.toUpperCase(loc());
                else s = String.valueOf(shifted(c));
            }
            put(s);
        }

        int meta() {
            int m = 0;
            if (ctrl) m |= KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
            if (alt) m |= KeyEvent.META_ALT_ON | KeyEvent.META_ALT_LEFT_ON;
            if (shift || lock) m |= KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
            return m;
        }

        void sendKey(int code, int m) {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            long t = System.currentTimeMillis();
            ic.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0, m));
            ic.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, code, 0, m));
        }

        void put(String s) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(s, 1);
        }

        void clear() {
            if (!ctrlLock) ctrl = false;
            if (!altLock) alt = false;
            if (!lock) shift = false;
            upd();
        }

        void autoCap() {
            if (!gb("auto_cap", true) || ei == null || lock) return;
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            boolean s = ic.getCursorCapsMode(ei.inputType) != 0;
            if (s != shift) { shift = s; upd(); }
        }

        @SuppressWarnings("deprecation")
        void feedback() {
            if (gb("vibrate", true)) {
                int ms = gi("vib_ms", 12);
                if (ms > 0) {
                    Vibrator vb = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                    if (vb != null && vb.hasVibrator()) {
                        if (Build.VERSION.SDK_INT >= 26)
                            vb.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
                        else vb.vibrate(ms);
                    }
                }
            }
            if (gb("sound", true)) {
                AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                if (am != null) am.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, gi("sound_vol", 60) / 100f);
            }
        }

        void showPreview(TextView anchor, K k) {
            dismissPrev();
            String s = k.l;
            if (shift || lock) s = Character.isLetter(s.charAt(0)) ? s.toUpperCase(loc()) : String.valueOf(shifted(s.charAt(0)));
            TextView t = new TextView(this);
            t.setText(s);
            t.setGravity(Gravity.CENTER);
            t.setTypeface(tf);
            t.setTextColor(tx);
            t.setTextSize(TypedValue.COMPLEX_UNIT_PX, kh * 0.55f);
            GradientDrawable d = new GradientDrawable();
            d.setColor(fn);
            d.setStroke(dp(1.5f), ac);
            d.setCornerRadius(radius);
            t.setBackground(d);
            int w = Math.max(anchor.getWidth(), (int) (kh * 0.9f));
            int hh = (int) (kh * 1.1f);
            try {
                prev = new PopupWindow(t, w, hh, false);
                prev.setTouchable(false);
                prev.setClippingEnabled(false);
                prev.showAsDropDown(anchor, (anchor.getWidth() - w) / 2, -(anchor.getHeight() + hh + dp(4)));
            } catch (Exception ex) { prev = null; }
        }

        void dismissPrev() {
            if (prev != null) { try { prev.dismiss(); } catch (Exception ignored) {} prev = null; }
        }

        TextView txt(String s, float sizeSp, int color) {
            TextView v = new TextView(this);
            v.setText(s);
            v.setTextSize(sizeSp);
            v.setTextColor(color);
            return v;
        }

        LinearLayout vl() {
            LinearLayout l = new LinearLayout(this);
            l.setOrientation(LinearLayout.VERTICAL);
            return l;
        }

        TextView rawChip(String s, int fill, int color, boolean sel, int stroke) {
            TextView c = new TextView(this);
            c.setText(s);
            c.setTextSize(13);
            c.setSingleLine(true);
            c.setEllipsize(TextUtils.TruncateAt.END);
            c.setGravity(Gravity.CENTER);
            c.setPadding(dp(12), dp(7), dp(12), dp(7));
            c.setTextColor(color);
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(16));
            d.setColor(fill);
            if (sel) d.setStroke(dp(2), stroke);
            c.setBackground(d);
            return c;
        }

        TextView chip(String s, boolean sel) { return rawChip(s, sel ? mb : key, sel ? ac : tx, sel, ac); }

        TextView closeChip() {
            TextView x = chip("✕", false);
            x.setOnClickListener(v -> { panel = 0; build(); });
            return x;
        }

        void menu(int id) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.performContextMenuAction(id);
        }

        String ellip(String s) {
            String one = s.replace('\n', ' ').trim();
            return one.length() > 30 ? one.substring(0, 30) + "…" : one;
        }

        void addClip(String s) {
            if (pins.contains(s)) return;
            clips.remove(s);
            clips.add(0, s);
            while (clips.size() > 30) {
                boolean removed = false;
                for (int i = clips.size() - 1; i >= 0; i--) {
                    if (!pins.contains(clips.get(i))) { clips.remove(i); removed = true; break; }
                }
                if (!removed) break;
            }
            sp(this).edit().putString("clips", TextUtils.join("\u0001", clips)).apply();
        }

        void savePins() { sp(this).edit().putString("pins", TextUtils.join("\u0001", pins)).apply(); }

        void togglePin(String s) {
            if (pins.remove(s)) {
                savePins();
                if (!clips.contains(s)) {
                    clips.add(0, s);
                    sp(this).edit().putString("clips", TextUtils.join("\u0001", clips)).apply();
                }
            } else {
                pins.add(0, s);
                savePins();
                clips.remove(s);
                sp(this).edit().putString("clips", TextUtils.join("\u0001", clips)).apply();
            }
            build();
        }

        List<String> snips() {
            List<String> l = new ArrayList<>();
            for (String s : gs("snips", "").split("\u0001")) if (!s.isEmpty()) l.add(s);
            return l;
        }

        void saveSnips(List<String> l) { sp(this).edit().putString("snips", TextUtils.join("\u0001", l)).apply(); }

        void addSnip(String s) {
            List<String> l = snips();
            l.remove(s);
            l.add(0, s);
            saveSnips(l);
        }

        // ---------- AYARLAR ----------

        static final String[][] SECS = {
            {"🎨", "sec_theme"}, {"📐", "sec_size"}, {"⌨", "sec_layout"}, {"✍", "sec_typing"},
            {"🔔", "sec_sound"}, {"🎤", "sec_voice_lang"}, {"📋", "sec_clip"}, {"🧰", "sec_maint"}};

        View settingsPanel() {
            LinearLayout w = new LinearLayout(this);
            w.setOrientation(LinearLayout.VERTICAL);

            LinearLayout head = new LinearLayout(this);
            head.setGravity(Gravity.CENTER_VERTICAL);
            TextView back = rawChip("‹  " + (uiLang == 0 ? "Klavye" : "Keyboard"), key, tx, false, ac);
            back.setOnClickListener(v -> { panel = 0; build(); });
            head.addView(back, mlp());
            TextView ttl = txt(SECS[tab][0] + "  " + t(SECS[tab][1]), 16, ac);
            ttl.setTypeface(Typeface.DEFAULT_BOLD);
            ttl.setPadding(dp(10), 0, 0, 0);
            head.addView(ttl, LP(0, W, 1f));
            w.addView(head, new LinearLayout.LayoutParams(M, dp(40)));

            LinearLayout body = new LinearLayout(this);
            ScrollView rail = new ScrollView(this);
            rail.setVerticalScrollBarEnabled(false);
            LinearLayout rl = vl();
            rl.setPadding(dp(2), dp(2), dp(2), dp(2));
            for (int i = 0; i < SECS.length; i++) {
                final int ti = i;
                boolean sel = i == tab;
                LinearLayout it = vl();
                it.setGravity(Gravity.CENTER);
                it.setPadding(0, dp(7), 0, dp(7));
                GradientDrawable d = new GradientDrawable();
                d.setCornerRadius(dp(12));
                d.setColor(sel ? mb : Color.TRANSPARENT);
                if (sel) d.setStroke(dp(1), ac);
                it.setBackground(d);
                TextView ic = txt(SECS[i][0], 19, sel ? ac : tx);
                ic.setGravity(Gravity.CENTER);
                TextView lb = txt(t(SECS[i][1]), 9.5f, sel ? ac : al(tx, 160));
                lb.setGravity(Gravity.CENTER);
                lb.setSingleLine(true);
                it.addView(ic);
                it.addView(lb);
                it.setOnClickListener(v -> { tab = ti; savedScroll = 0; confirmReset = false; build(); });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
                lp.setMargins(0, dp(1), 0, dp(1));
                rl.addView(it, lp);
            }
            rail.addView(rl);
            body.addView(rail, new LinearLayout.LayoutParams(dp(66), M));

            final ScrollView sv = new ScrollView(this);
            sv.setVerticalScrollBarEnabled(false);
            LinearLayout c = vl();
            c.setPadding(dp(6), dp(2), dp(4), dp(14));
            sv.addView(c);
            fillTab(c);
            body.addView(sv, LP(0, M, 1f));
            settingsSv = sv;
            if (savedScroll > 0) {
                final int y = savedScroll;
                sv.post(() -> sv.scrollTo(0, y));
            }
            w.addView(body, LP(M, 0, 1f));
            return w;
        }

        LinearLayout card(String titleKey) {
            LinearLayout c = vl();
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(14));
            d.setColor(surf);
            c.setBackground(d);
            c.setPadding(dp(12), dp(8), dp(12), dp(8));
            if (titleKey != null) {
                TextView t = txt(t(titleKey).toUpperCase(Locale.ROOT), 11, ac);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setPadding(0, dp(2), 0, dp(4));
                c.addView(t);
            }
            return c;
        }

        void addCard(LinearLayout col, LinearLayout c) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
            lp.setMargins(0, dp(4), 0, dp(4));
            col.addView(c, lp);
        }

        void note(LinearLayout c, String key) {
            TextView v = txt(t(key), 11.5f, al(tx, 160));
            v.setPadding(0, dp(2), 0, dp(4));
            c.addView(v);
        }

        void sep(LinearLayout c) {
            View v = new View(this);
            v.setBackgroundColor(line);
            c.addView(v, new LinearLayout.LayoutParams(M, 1));
        }

        View swView(boolean on) {
            FrameLayout f = new FrameLayout(this);
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(13));
            d.setColor(on ? ac : al(tx, 70));
            f.setBackground(d);
            View knob = new View(this);
            GradientDrawable kd = new GradientDrawable();
            kd.setShape(GradientDrawable.OVAL);
            kd.setColor(on ? bg : al(tx, 200));
            knob.setBackground(kd);
            FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(dp(20), dp(20));
            kp.gravity = (on ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL;
            kp.setMargins(dp(3), 0, dp(3), 0);
            f.addView(knob, kp);
            f.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(26)));
            return f;
        }

        void tog(LinearLayout c, String labelKey, final String k, boolean def) {
            final boolean on = gb(k, def);
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(0, dp(8), 0, dp(8));
            r.addView(txt(t(labelKey), 13.5f, tx), LP(0, W, 1f));
            View s = swView(on);
            ((LinearLayout.LayoutParams) s.getLayoutParams()).setMargins(dp(8), 0, 0, 0);
            r.addView(s);
            r.setOnClickListener(v -> { feedback(); sp(this).edit().putBoolean(k, !on).apply(); refresh(); });
            c.addView(r);
        }

        void step(LinearLayout c, String labelKey, final String k, final int min, final int max, final int st, int def, final String unit) {
            final int val = Math.max(min, Math.min(max, gi(k, def)));
            LinearLayout r = vl();
            r.setPadding(0, dp(6), 0, dp(2));
            LinearLayout top = new LinearLayout(this);
            top.addView(txt(t(labelKey), 13.5f, tx), LP(0, W, 1f));
            final TextView vt = txt(val + " " + unit, 13, ac);
            vt.setTypeface(Typeface.DEFAULT_BOLD);
            top.addView(vt);
            r.addView(top);
            final SeekBar sb = new SeekBar(this);
            sb.setMax((max - min) / st);
            sb.setProgress((val - min) / st);
            if (Build.VERSION.SDK_INT >= 21) {
                sb.setProgressTintList(ColorStateList.valueOf(ac));
                sb.setThumbTintList(ColorStateList.valueOf(ac));
                sb.setProgressBackgroundTintList(ColorStateList.valueOf(al(tx, 80)));
            }
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                    vt.setText((min + p * st) + " " + unit);
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {
                    sp(Ime.this).edit().putInt(k, min + s.getProgress() * st).apply();
                    h.post(() -> refresh());
                }
            });
            r.addView(sb, new LinearLayout.LayoutParams(M, dp(32)));
            c.addView(r);
        }

        void seg(LinearLayout c, String labelKey, final String k, String def, String[][] o) {
            if (labelKey != null) {
                TextView t = txt(t(labelKey), 13.5f, tx);
                t.setPadding(0, dp(8), 0, dp(4));
                c.addView(t);
            }
            String cur = gs(k, def);
            View host;
            if (o.length <= 4) {
                LinearLayout row = new LinearLayout(this);
                GradientDrawable bgd = new GradientDrawable();
                bgd.setCornerRadius(dp(12));
                bgd.setColor(al(bg, 200));
                row.setBackground(bgd);
                row.setPadding(dp(3), dp(3), dp(3), dp(3));
                for (final String[] x : o) {
                    boolean sel = x[0].equals(cur);
                    TextView t = txt(t(x[1]), 12.5f, sel ? bg : tx);
                    t.setGravity(Gravity.CENTER);
                    t.setSingleLine(true);
                    t.setPadding(dp(4), dp(8), dp(4), dp(8));
                    GradientDrawable d = new GradientDrawable();
                    d.setCornerRadius(dp(10));
                    d.setColor(sel ? ac : Color.TRANSPARENT);
                    t.setBackground(d);
                    t.setOnClickListener(v -> { sp(this).edit().putString(k, x[0]).apply(); refresh(); });
                    row.addView(t, LP(0, W, 1f));
                }
                host = row;
            } else {
                Flow f = new Flow(this, dp(6));
                for (final String[] x : o) {
                    boolean sel = x[0].equals(cur);
                    TextView t = x[0].startsWith("#")
                            ? rawChip(x[1], sel ? mb : key, Color.parseColor(x[0]), sel, ac) : chip(t(x[1]), sel);
                    t.setOnClickListener(v -> { sp(this).edit().putString(k, x[0]).apply(); refresh(); });
                    f.addView(t);
                }
                host = f;
            }
            c.addView(host);
        }

        void btn(LinearLayout c, String labelKey, View.OnClickListener l) {
            TextView t = chip(t(labelKey), false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
            lp.setMargins(0, dp(4), 0, dp(4));
            t.setOnClickListener(l);
            c.addView(t, lp);
        }

        void fillTab(LinearLayout col) {
            switch (tab) {
                case 0: {
                    LinearLayout c = card(null);
                    Flow f = new Flow(this, dp(8));
                    String cur = gs("theme", "terminal");
                    for (final String[] th : TH) {
                        TextView ch = rawChip(th[1], Color.parseColor(th[3]), Color.parseColor(th[5]), th[0].equals(cur), ac);
                        ch.setOnClickListener(v -> { sp(this).edit().putString("theme", th[0]).apply(); refresh(); });
                        f.addView(ch);
                    }
                    c.addView(f);
                    addCard(col, c);

                    c = card("sec_accent");
                    Flow af = new Flow(this, dp(8));
                    String acc = gs("accent", "");
                    String[][] cols = {{"", "∅"}, {"#22FF88", "●"}, {"#00E5FF", "●"}, {"#FF4FA3", "●"},
                            {"#FF9100", "●"}, {"#B388FF", "●"}, {"#FF5252", "●"}, {"#FFEA00", "●"}, {"#FFFFFF", "●"}};
                    for (final String[] x : cols) {
                        TextView ch = x[0].isEmpty() ? chip("∅", acc.isEmpty())
                                : rawChip("●", Color.parseColor(x[0]), Color.parseColor(x[0]), x[0].equals(acc), ac);
                        ch.setOnClickListener(v -> { sp(this).edit().putString("accent", x[0]).apply(); refresh(); });
                        af.addView(ch);
                    }
                    c.addView(af);
                    step(c, "accent_custom", "accent_h", 0, 360, 10, 0, "°");
                    addCard(col, c);

                    c = card("sec_bg");
                    btn(c, bgUriStr.isEmpty() ? "btn_pick" : "btn_pick_change", v -> {
                        Intent i = new Intent(this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        i.putExtra("pick", true);
                        startActivity(i);
                    });
                    if (!bgUriStr.isEmpty()) {
                        btn(c, "btn_pick_remove", v -> {
                            sp(this).edit().remove("bg_uri").apply();
                            bgBmp = null;
                            bgLoadedUri = "";
                            refresh();
                        });
                        step(c, "lbl_zoom", "bg_scale", 100, 300, 10, 100, "%");
                        step(c, "lbl_bgx", "bg_x", -400, 400, 20, 0, "dp");
                        step(c, "lbl_bgy", "bg_y", -400, 400, 20, 0, "dp");
                        step(c, "lbl_dim", "bg_dim", 0, 90, 5, 25, "%");
                        step(c, "lbl_keyalpha", "key_alpha", 20, 100, 5, 84, "%");
                        note(c, "note_bg");
                    }
                    addCard(col, c);

                    c = card("sec_anim");
                    Flow anf = new Flow(this, dp(8));
                    for (final String[] a : ANIM) {
                        TextView ch = chip(a[uiLang + 1], a[0].equals(animId));
                        ch.setOnClickListener(v -> { sp(this).edit().putString("anim_theme", a[0]).apply(); refresh(); });
                        anf.addView(ch);
                    }
                    c.addView(anf);
                    step(c, "lbl_density", "anim_density", 10, 100, 10, 50, "%");
                    note(c, "note_anim");
                    addCard(col, c);

                    c = card("sec_keys");
                    seg(c, "lbl_style", "style", "fill", new String[][]{
                        {"fill", "style_fill"}, {"outline", "style_outline"}, {"gradient", "style_gradient"}});
                    seg(c, "lbl_font", "font", "mono", new String[][]{{"mono", "Mono"}, {"sans", "Sans"}, {"serif", "Serif"}});
                    step(c, "lbl_radius", "radius", 0, 24, 2, 10, "dp");
                    step(c, "lbl_fontsize", "font_scale", 70, 140, 5, 100, "%");
                    addCard(col, c);
                    break;
                }
                case 1: {
                    LinearLayout c = card("sec_size");
                    step(c, "lbl_height", "key_height", 36, 90, 2, 54, "dp");
                    step(c, "lbl_gap", "key_gap", 1, 8, 1, 3, "dp");
                    step(c, "lbl_pad", "bottom_pad", 0, 48, 4, 0, "dp");
                    tog(c, "o_navpad", "nav_pad", true);
                    note(c, "note_navpad");
                    addCard(col, c);

                    c = card("sec_float");
                    tog(c, "o_float", "float", false);
                    step(c, "lbl_floatw", "float_pct", 50, 85, 5, 72, "%");
                    note(c, "note_float");
                    addCard(col, c);

                    c = card("sec_onehand");
                    seg(c, null, "onehand", "off", new String[][]{
                        {"off", "oh_off"}, {"left", "oh_left"}, {"right", "oh_right"}});
                    step(c, "lbl_ohw", "oh_pct", 55, 95, 5, 80, "%");
                    addCard(col, c);

                    c = card("sec_bar");
                    tog(c, "o_toolbar", "toolbar", true);
                    addCard(col, c);
                    break;
                }
                case 2: {
                    LinearLayout c = card("sec_layout");
                    seg(c, null, "layout", "qwerty", new String[][]{{"trq", "Türkçe Q"}, {"qwerty", "QWERTY"}});
                    addCard(col, c);

                    c = card("sec_opts");
                    tog(c, "o_compact", "compact", true);
                    sep(c);
                    tog(c, "o_numrow", "number_row", false);
                    sep(c);
                    tog(c, "o_numpad", "numpad_auto", true);
                    seg(c, "lbl_cursor", "cursor_row", "off", new String[][]{
                        {"off", "cursor_off"}, {"auto", "cursor_auto"}, {"on", "cursor_on"}});
                    seg(c, "lbl_toprow", "top_mode", "auto", new String[][]{
                        {"auto", "top_auto"}, {"on", "top_on"}, {"off", "top_off"}});
                    addCard(col, c);

                    c = card("sec_split");
                    seg(c, null, "split", "auto", new String[][]{
                        {"auto", "split_auto"}, {"on", "split_on"}, {"off", "split_off"}});
                    note(c, "note_split");
                    addCard(col, c);

                    c = card(null);
                    tog(c, "o_caps", "caps_labels", true);
                    sep(c);
                    tog(c, "o_spacelabel", "space_label", true);
                    sep(c);
                    tog(c, "o_hints", "hint_digits", true);
                    addCard(col, c);
                    break;
                }
                case 3: {
                    LinearLayout c = card("sec_typing");
                    tog(c, "o_glide", "glide", true);
                    sep(c);
                    tog(c, "o_trail", "glide_trail", true);
                    sep(c);
                    tog(c, "o_autocap", "auto_cap", true);
                    sep(c);
                    tog(c, "o_autocorrect", "autocorrect", true);
                    sep(c);
                    tog(c, "o_dsp", "dsp", false);
                    sep(c);
                    tog(c, "o_swipecursor", "swipe_cursor", true);
                    sep(c);
                    tog(c, "o_preview", "preview", true);
                    sep(c);
                    tog(c, "o_swipedel", "swipe_del", true);
                    addCard(col, c);

                    c = card("sec_suggest");
                    tog(c, "o_suggest", "suggest", true);
                    sep(c);
                    tog(c, "o_nextword", "next_word", true);
                    sep(c);
                    tog(c, "o_learn", "learn", true);
                    addCard(col, c);

                    c = card("sec_timing");
                    step(c, "lbl_longms", "long_ms", 150, 800, 50, 350, "ms");
                    step(c, "lbl_repdelay", "repeat_delay", 200, 800, 50, 400, "ms");
                    step(c, "lbl_repms", "repeat_ms", 20, 150, 10, 55, "ms");
                    addCard(col, c);
                    break;
                }
                case 4: {
                    LinearLayout c = card("sec_sound");
                    tog(c, "o_sound", "sound", true);
                    step(c, "lbl_volume", "sound_vol", 0, 100, 10, 60, "%");
                    addCard(col, c);
                    c = card("sec_vibrate");
                    tog(c, "o_vibrate", "vibrate", true);
                    step(c, "lbl_vibms", "vib_ms", 0, 60, 5, 12, "ms");
                    addCard(col, c);
                    break;
                }
                case 5: {
                    LinearLayout c = card("sec_voice_lang");
                    Flow f = new Flow(this, dp(6));
                    String vl = gs("voice_lang", "tr-TR");
                    for (final String[] x : VOICE_LANGS) {
                        TextView ch = chip(x[1], x[0].equals(vl));
                        ch.setOnClickListener(v -> { sp(this).edit().putString("voice_lang", x[0]).apply(); refresh(); });
                        f.addView(ch);
                    }
                    c.addView(f);
                    addCard(col, c);

                    c = card("sec_voice_opts");
                    tog(c, "o_voicecont", "voice_cont", false);
                    sep(c);
                    tog(c, "o_voicespace", "voice_space", true);
                    sep(c);
                    tog(c, "o_voicepartial", "voice_partial", true);
                    sep(c);
                    tog(c, "o_voiceoffline", "voice_offline", false);
                    sep(c);
                    tog(c, "o_voicecmds", "voice_cmds", true);
                    sep(c);
                    tog(c, "o_voiceclose", "voice_close", false);
                    addCard(col, c);

                    c = card(null);
                    btn(c, "btn_mic", v -> requestMic());
                    addCard(col, c);
                    break;
                }
                case 6: {
                    LinearLayout c = card("sec_shot");
                    tog(c, "o_shotauto", "shot_auto", true);
                    step(c, "lbl_shotwin", "shot_window", 30, 600, 30, 120, "sn");
                    btn(c, hasMedia() ? "btn_media_ok" : "btn_media", v -> requestMedia());
                    note(c, "note_shot");
                    addCard(col, c);
                    c = card("sec_clip");
                    btn(c, "btn_clips", v -> {
                        clips.clear();
                        sp(this).edit().remove("clips").apply();
                        toast(uiLang == 0 ? "Temizlendi" : "Cleared");
                    });
                    btn(c, "btn_pins", v -> {
                        pins.clear();
                        savePins();
                        toast(uiLang == 0 ? "Sabitler silindi" : "Pins deleted");
                    });
                    note(c, "note_pins");
                    addCard(col, c);
                    break;
                }
                default: {
                    LinearLayout c = card("sec_short");
                    btn(c, "btn_addshort", v -> {
                        try {
                            ClipData cd = cm.getPrimaryClip();
                            if (cd == null || cd.getItemCount() == 0) return;
                            String s = cd.getItemAt(0).coerceToText(this).toString().trim();
                            int i = s.indexOf('=');
                            if (i <= 0 || i == s.length() - 1) return;
                            addShortcut(s.substring(0, i).trim(), s.substring(i + 1));
                            refresh();
                        } catch (Exception ignored) {}
                    });
                    List<String[]> scs = shortcuts();
                    if (scs.isEmpty()) note(c, "note_short");
                    for (final String[] x : scs) {
                        TextView t = chip(x[0] + " → " + ellip(x[1]), true);
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(M, W);
                        lp.setMargins(0, dp(3), 0, dp(3));
                        t.setOnLongClickListener(v -> {
                            List<String[]> l = shortcuts();
                            for (Iterator<String[]> it = l.iterator(); it.hasNext(); )
                                if (it.next()[0].equalsIgnoreCase(x[0])) it.remove();
                            saveShortcuts(l);
                            refresh();
                            return true;
                        });
                        c.addView(t, lp);
                    }
                    addCard(col, c);

                    c = card("sec_maint");
                    btn(c, "btn_picker", v -> {
                        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showInputMethodPicker();
                    });
                    btn(c, "btn_app", v -> {
                        Intent i = new Intent(this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    });
                    btn(c, "btn_clearsnips", v -> saveSnips(new ArrayList<String>()));
                    btn(c, "btn_clearwords", v -> {
                        words.clear();
                        bigrams.clear();
                        dirtyWords = 0;
                        dictVer++;
                        sp(this).edit().remove("words").apply();
                    });
                    tog(c, "o_emojifilter", "emoji_filter", true);
                    addCard(col, c);

                    c = card("sec_backup");
                    btn(c, "btn_export", v -> exportSettings());
                    btn(c, "btn_import", v -> importSettings());
                    addCard(col, c);

                    c = card("sec_reset");
                    btn(c, confirmReset ? "btn_reset_sure" : "btn_reset", v -> {
                        if (!confirmReset) { confirmReset = true; refresh(); return; }
                        confirmReset = false;
                        SharedPreferences p = sp(this);
                        SharedPreferences.Editor e = p.edit();
                        for (Map.Entry<String, ?> en : p.getAll().entrySet()) {
                            String k = en.getKey();
                            if (!k.equals("clips") && !k.equals("snips") && !k.equals("words") && !k.equals("pins")) e.remove(k);
                        }
                        e.apply();
                        bgBmp = null;
                        bgLoadedUri = "";
                        refresh();
                    });
                    note(c, "note_learned");
                    addCard(col, c);
                }
            }
        }

        // ---------- ekran görüntüsü ----------

        boolean hasMedia() {
            return checkSelfPermission("android.permission.READ_MEDIA_IMAGES") == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }

        void requestMedia() {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("perm", true);
            i.putExtra("perm_kind", "media");
            startActivity(i);
        }

        void requestMic() {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            i.putExtra("perm", true);
            startActivity(i);
        }

        void checkShot(final boolean auto) {
            if (!hasMedia()) return;
            new Thread(() -> {
                long id = -1, added = 0;
                Uri uri = null;
                Cursor c = null;
                try {
                    String pathCol = Build.VERSION.SDK_INT >= 29 ? "relative_path" : "_data";
                    c = getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            new String[]{"_id", "_display_name", "date_added", pathCol}, null, null, "date_added DESC");
                    int n = 0;
                    while (c != null && c.moveToNext() && n++ < 30) {
                        String name = String.valueOf(c.getString(1)).toLowerCase(Locale.ROOT);
                        String path = String.valueOf(c.getString(3)).toLowerCase(Locale.ROOT);
                        if (name.contains("screenshot") || name.contains("screen_shot") || name.contains("ekran")
                                || path.contains("screenshot") || path.contains("ekran")) {
                            id = c.getLong(0);
                            added = c.getLong(2);
                            uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                            break;
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    if (c != null) c.close();
                }
                final long fid = id, fadded = added;
                final Uri furi = uri;
                h.post(() -> onShot(fid, fadded, furi, auto));
            }).start();
        }

        void onShot(long id, long added, Uri uri, boolean auto) {
            if (uri == null || id == shotId) return;
            shotId = id;
            shotAdded = added;
            shotUri = uri;
            shotBmp = null;
            shotThumb = null;
            long age = System.currentTimeMillis() / 1000 - added;
            if (auto && age < 60 && gb("shot_auto", true)) {
                copyShot();
                toast("📸");
            }
            loadShot();
        }

        void copyShot() {
            if (shotUri == null || cm == null) return;
            try {
                ignoreClip = true;
                cm.setPrimaryClip(ClipData.newUri(getContentResolver(), "screenshot", shotUri));
                h.postDelayed(() -> ignoreClip = false, 1200);
            } catch (Exception ex) { ignoreClip = false; }
        }

        Bitmap decode(Uri u, int maxDim) {
            InputStream in = null;
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                in = getContentResolver().openInputStream(u);
                BitmapFactory.decodeStream(in, null, o);
                in.close();
                int s = 1;
                while (Math.max(o.outWidth, o.outHeight) / (s * 2) >= maxDim) s *= 2;
                BitmapFactory.Options o2 = new BitmapFactory.Options();
                o2.inSampleSize = s;
                in = getContentResolver().openInputStream(u);
                return BitmapFactory.decodeStream(in, null, o2);
            } catch (Exception ex) {
                return null;
            } finally {
                try { if (in != null) in.close(); } catch (Exception ignored) {}
            }
        }

        void loadShot() {
            if (shotLoading || shotUri == null) return;
            shotLoading = true;
            final Uri u = shotUri;
            new Thread(() -> {
                final Bitmap big = decode(u, 1280);
                final Bitmap th = decode(u, 160);
                h.post(() -> {
                    shotLoading = false;
                    if (u.equals(shotUri)) {
                        shotBmp = big;
                        shotThumb = th;
                        if (panel == 0 || panel == 2) build();
                    } else loadShot();
                });
            }).start();
        }

        boolean shotFresh() {
            return shotUri != null && System.currentTimeMillis() / 1000 - shotAdded < gi("shot_window", 120);
        }

        String shotAge() {
            long s = Math.max(0, System.currentTimeMillis() / 1000 - shotAdded);
            if (s < 60) return s + (uiLang == 0 ? " sn önce" : "s ago");
            if (s < 3600) return (s / 60) + (uiLang == 0 ? " dk önce" : "m ago");
            if (s < 86400) return (s / 3600) + (uiLang == 0 ? " sa önce" : "h ago");
            return (s / 86400) + (uiLang == 0 ? " gün önce" : "d ago");
        }

        String[] imgMimes() {
            try {
                String[] a = (String[]) EditorInfo.class.getField("contentMimeTypes").get(ei);
                if (a != null) return a;
            } catch (Throwable ignored) {}
            if (ei != null && ei.extras != null) {
                String[] a = ei.extras.getStringArray("androidx.core.view.inputmethod.EditorInfoCompat.CONTENT_MIME_TYPES");
                if (a != null) return a;
            }
            return new String[0];
        }

        boolean takesImage() {
            for (String m : imgMimes()) if (m != null && (m.startsWith("image/") || m.equals("*/*"))) return true;
            return false;
        }

        void pasteShot() {
            if (shotUri == null) return;
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            if (Build.VERSION.SDK_INT >= 25 && takesImage()) {
                try {
                    String mt = getContentResolver().getType(shotUri);
                    if (mt == null) mt = "image/png";
                    InputContentInfo info = new InputContentInfo(shotUri,
                            new ClipDescription("screenshot", new String[]{mt}), null);
                    if (ic.commitContent(info, InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, null)) return;
                } catch (Exception ignored) {}
            }
            copyShot();
            h.postDelayed(() -> {
                InputConnection c2 = getCurrentInputConnection();
                if (c2 != null) c2.performContextMenuAction(android.R.id.paste);
            }, 120);
        }

        void bindShot(final View v) {
            v.setOnTouchListener(new View.OnTouchListener() {
                boolean shown;
                Runnable r;
                @Override public boolean onTouch(View x, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            shown = false;
                            r = () -> { shown = true; shotPreview(); };
                            h.postDelayed(r, 280);
                            return true;
                        case MotionEvent.ACTION_UP:
                            h.removeCallbacks(r);
                            if (shown) dismissShotPrev();
                            else { feedback(); pasteShot(); }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            h.removeCallbacks(r);
                            dismissShotPrev();
                            return true;
                    }
                    return true;
                }
            });
        }

        void shotPreview() {
            dismissShotPrev();
            if (shotUri == null) return;
            if (shotBmp == null) { loadShot(); return; }
            feedback();
            int[] ol = new int[2];
            outer.getLocationOnScreen(ol);
            int p = dp(4);
            float ar = shotBmp.getWidth() / (float) shotBmp.getHeight();
            int availH = Math.max(dp(120), ol[1] - dp(16) - 2 * p);
            int ph = Math.min(availH, (int) ((screenW() * 0.92f - 2 * p) / ar));
            int pw = (int) (ph * ar);
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(shotBmp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout box = new FrameLayout(this);
            GradientDrawable d = new GradientDrawable();
            d.setColor(bg);
            d.setStroke(dp(2), ac);
            d.setCornerRadius(dp(10));
            box.setBackground(d);
            box.setPadding(p, p, p, p);
            box.addView(iv, new FrameLayout.LayoutParams(pw, ph));
            try {
                shotPrev = new PopupWindow(box, pw + 2 * p, ph + 2 * p, false);
                shotPrev.setTouchable(false);
                shotPrev.setClippingEnabled(false);
                shotPrev.showAsDropDown(outer, (outer.getWidth() - pw - 2 * p) / 2, -(outer.getHeight() + ph + 2 * p + dp(8)));
            } catch (Exception ex) { shotPrev = null; }
        }

        void dismissShotPrev() {
            if (shotPrev != null) { try { shotPrev.dismiss(); } catch (Exception ignored) {} shotPrev = null; }
        }

        View shotCard() {
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setPadding(dp(8), dp(6), dp(8), dp(6));
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(12));
            d.setColor(mb);
            d.setStroke(dp(1), ac);
            r.setBackground(d);
            ImageView th = new ImageView(this);
            if (shotThumb != null) th.setImageBitmap(shotThumb);
            th.setScaleType(ImageView.ScaleType.CENTER_CROP);
            r.addView(th, new LinearLayout.LayoutParams(dp(44), dp(60)));
            LinearLayout t = vl();
            t.setPadding(dp(10), 0, 0, 0);
            TextView a = txt("🖼 " + (uiLang == 0 ? "Son ekran görüntüsü" : "Latest screenshot"), 13.5f, tx);
            a.setTypeface(Typeface.DEFAULT_BOLD);
            t.addView(a);
            t.addView(txt(shotAge(), 11, al(tx, 170)));
            r.addView(t, LP(0, W, 1f));
            bindShot(r);
            return r;
        }

        // ---------- pano ----------

        View clipPanel() {
            LinearLayout w = vl();
            Flow act = new Flow(this, dp(6));
            act.setPadding(dp(4), dp(4), dp(4), dp(2));
            act.addView(closeChip());
            String[][] a = {{uiLang == 0 ? "Tümünü seç" : "Select all", "" + android.R.id.selectAll},
                    {uiLang == 0 ? "Kopyala" : "Copy", "" + android.R.id.copy},
                    {uiLang == 0 ? "Kes" : "Cut", "" + android.R.id.cut},
                    {uiLang == 0 ? "Yapıştır" : "Paste", "" + android.R.id.paste}};
            for (final String[] x : a) {
                TextView c = chip(x[0], false);
                c.setOnClickListener(v -> menu(Integer.parseInt(x[1])));
                act.addView(c);
            }
            TextView undo = chip("↶", false);
            undo.setOnClickListener(v -> { feedback(); sendKey(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON); });
            act.addView(undo);
            TextView redo = chip("↷", false);
            redo.setOnClickListener(v -> { feedback(); sendKey(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON | KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON); });
            act.addView(redo);
            TextView clr = chip(uiLang == 0 ? "Temizle" : "Clear", false);
            clr.setOnClickListener(v -> {
                clips.clear();
                sp(this).edit().remove("clips").apply();
                build();
            });
            act.addView(clr);
            w.addView(act);

            ScrollView sv = new ScrollView(this);
            LinearLayout inner = vl();
            inner.setPadding(dp(4), dp(4), dp(4), dp(8));
            if (shotUri != null) {
                LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(M, W);
                sl.setMargins(0, 0, 0, dp(6));
                inner.addView(shotCard(), sl);
            }
            if (!pins.isEmpty()) {
                TextView hd = txt("📌", 10.5f, ac);
                hd.setTypeface(Typeface.DEFAULT_BOLD);
                hd.setPadding(0, dp(2), 0, dp(4));
                inner.addView(hd);
                Flow pf = new Flow(this, dp(6));
                for (final String c : new ArrayList<>(pins)) {
                    TextView t = chip("📌 " + ellip(c), true);
                    t.setOnClickListener(v -> put(c));
                    t.setOnLongClickListener(v -> { togglePin(c); return true; });
                    pf.addView(t);
                }
                inner.addView(pf);
            }
            Flow f = new Flow(this, dp(6));
            if (clips.isEmpty())
                f.addView(txt(uiLang == 0 ? "Pano boş." : "Clipboard is empty.", 13, tx));
            for (final String c : new ArrayList<>(clips)) {
                TextView t = chip(ellip(c), false);
                t.setOnClickListener(v -> put(c));
                t.setOnLongClickListener(v -> { togglePin(c); return true; });
                f.addView(t);
            }
            inner.addView(f);
            sv.addView(inner);
            w.addView(sv, LP(M, 0, 1f));
            return w;
        }

        // ---------- komutlar ----------

        String cmdLabel(String s) {
            String one = s.replace("¦", "│");
            int nl = one.indexOf('\n');
            if (nl >= 0) one = one.substring(0, nl).trim() + " ⏎…";
            return one.length() > 34 ? one.substring(0, 34) + "…" : one;
        }

        View cmdPanel() {
            if (cmdTab < 0) cmdTab = Math.max(0, gi("cmd_tab", 1));
            LinearLayout w = vl();
            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.setPadding(dp(2), dp(2), dp(2), dp(2));
            TextView x = chip("✕", false);
            x.setOnClickListener(v -> { panel = 0; build(); });
            top.addView(x, mlp());
            HorizontalScrollView hs = new HorizontalScrollView(this);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout tabs = new LinearLayout(this);
            for (int i = 0; i <= CMDS.length; i++) {
                final int ti = i;
                TextView c = chip(i == 0 ? "★" : CMDS[i - 1][0], i == cmdTab);
                c.setOnClickListener(v -> { cmdTab = ti; sp(this).edit().putInt("cmd_tab", ti).apply(); build(); });
                tabs.addView(c, mlp());
            }
            hs.addView(tabs);
            top.addView(hs, LP(0, W, 1f));
            w.addView(top);

            ScrollView sv = new ScrollView(this);
            Flow f = new Flow(this, dp(6));
            f.setPadding(dp(4), dp(4), dp(4), dp(8));
            if (cmdTab == 0) {
                TextView add = chip("+", false);
                add.setOnClickListener(v -> {
                    try {
                        ClipData cd = cm.getPrimaryClip();
                        if (cd != null && cd.getItemCount() > 0) {
                            CharSequence s = cd.getItemAt(0).coerceToText(this);
                            if (s != null && s.length() > 0) { addSnip(s.toString()); build(); return; }
                        }
                    } catch (Exception ignored) {}
                });
                f.addView(add);
                for (final String s : snips()) {
                    TextView t = chip("★ " + cmdLabel(s), true);
                    t.setOnClickListener(v -> insertSnip(s));
                    t.setOnLongClickListener(v -> {
                        List<String> l = snips();
                        l.remove(s);
                        saveSnips(l);
                        build();
                        return true;
                    });
                    f.addView(t);
                }
            } else {
                String[] g = CMDS[Math.min(cmdTab, CMDS.length) - 1];
                for (int i = 1; i < g.length; i++) {
                    final String s = g[i];
                    TextView t = chip(cmdLabel(s), false);
                    t.setOnClickListener(v -> insertSnip(s));
                    t.setOnLongClickListener(v -> { addSnip(s.replace("¦", "")); return true; });
                    f.addView(t);
                }
            }
            sv.addView(f);
            w.addView(sv, LP(M, 0, 1f));
            return w;
        }

        void insertSnip(String s) {
            int ci = s.indexOf('¦');
            String t = s.replace("¦", "");
            put(t);
            if (ci >= 0) {
                int back = Math.min(300, t.length() - ci);
                for (int i = 0; i < back; i++) sendKey(KeyEvent.KEYCODE_DPAD_LEFT, 0);
            }
        }

        // ---------- emoji ----------

        static final String[] EMO_ICON = {"🕘", "😀", "👋", "🐶", "🍔", "🚗", "⚽", "💡", "🔣", "🏳️"};
        static final String[] TONES = {"\uD83C\uDFFB", "\uD83C\uDFFC", "\uD83C\uDFFD", "\uD83C\uDFFE", "\uD83C\uDFFF"};
        final Map<Integer, List<String[]>> emoCache = new HashMap<>();

        List<String[]> emoList(int cat) {
            List<String[]> cached = emoCache.get(cat);
            if (cached != null && cat != 0) return cached;
            List<String[]> out = new ArrayList<>();
            String[] raw;
            if (cat == 0) raw = gs("emo_recent", "").split(" ");
            else {
                String[] all = {EMO_SMILE, EMO_PEOPLE, EMO_ANIMAL, EMO_FOOD, EMO_TRAVEL, EMO_ACT, EMO_OBJ, EMO_SYM, EMO_FLAG};
                raw = all[cat - 1].split(" ");
            }
            android.graphics.Paint pt = new android.graphics.Paint();
            boolean filter = Build.VERSION.SDK_INT >= 23 && gb("emoji_filter", true);
            for (String e : raw) {
                if (e.isEmpty()) continue;
                String plain = e, light = null;
                int i = e.indexOf('=');
                if (i > 0) { plain = e.substring(0, i); light = e.substring(i + 1); }
                if (filter && !pt.hasGlyph(plain)) continue;
                out.add(new String[]{plain, light});
            }
            if (cat != 0) emoCache.put(cat, out);
            return out;
        }

        List<String[]> emoSearch(String q) {
            List<String[]> out = new ArrayList<>();
            String s = q.toLowerCase(Locale.ROOT).trim();
            if (s.isEmpty()) return out;
            HashSet<String> seen = new HashSet<>();
            for (String line : EMO_KEYS.split("\n")) {
                int sp = line.indexOf(' ');
                if (sp <= 0) continue;
                String e = line.substring(0, sp);
                if (!line.substring(sp + 1).toLowerCase(Locale.ROOT).contains(s) || !seen.add(e)) continue;
                out.add(new String[]{e, null});
            }
            return out;
        }

        void emoRecent(String e) {
            List<String> l = new ArrayList<>();
            l.add(e);
            for (String s : gs("emo_recent", "").split(" ")) if (!s.isEmpty() && !s.equals(e) && l.size() < 36) l.add(s);
            sp(this).edit().putString("emo_recent", TextUtils.join(" ", l)).apply();
        }

        void emoPut(String e) {
            feedback();
            put(e);
            emoRecent(e);
        }

        void refillEmoji() {
            emoData.clear();
            if (emoQuery.trim().isEmpty()) emoData.addAll(emoList(emoTab));
            else emoData.addAll(emoSearch(emoQuery));
            if (emoAdapter != null) emoAdapter.notifyDataSetChanged();
        }

        View emojiPanel() {
            LinearLayout w = vl();
            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.setPadding(dp(2), dp(2), dp(2), dp(2));
            TextView x = chip("✕", false);
            x.setOnClickListener(v -> { panel = 0; build(); });
            top.addView(x, mlp());
            final EditText search = new EditText(this);
            search.setSingleLine(true);
            search.setTextSize(13);
            search.setHint("🔍");
            search.setTextColor(tx);
            search.setHintTextColor(al(tx, 130));
            search.setPadding(dp(10), dp(2), dp(10), dp(2));
            GradientDrawable sd = new GradientDrawable();
            sd.setCornerRadius(dp(14));
            sd.setColor(key);
            search.setBackground(sd);
            search.setText(emoQuery);
            top.addView(search, LP(0, dp(32), 1f));
            TextView del = chip("⌫", false);
            del.setOnTouchListener(new View.OnTouchListener() {
                Runnable rp;
                @Override public boolean onTouch(View vv, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            feedback();
                            sendKey(KeyEvent.KEYCODE_DEL, 0);
                            rp = new Runnable() {
                                @Override public void run() { sendKey(KeyEvent.KEYCODE_DEL, 0); h.postDelayed(this, 55); }
                            };
                            h.postDelayed(rp, 400);
                            return true;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            h.removeCallbacks(rp);
                            return true;
                    }
                    return true;
                }
            });
            top.addView(del, mlp());
            w.addView(top);

            HorizontalScrollView hs = new HorizontalScrollView(this);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout tabs = new LinearLayout(this);
            for (int i = 0; i < EMO_ICON.length; i++) {
                final int ti = i;
                TextView c = chip(EMO_ICON[i], i == emoTab);
                c.setTextSize(16);
                c.setOnClickListener(v -> {
                    emoTab = ti;
                    emoQuery = "";
                    search.setText("");
                    refillEmoji();
                });
                tabs.addView(c, mlp());
            }
            hs.addView(tabs);
            w.addView(hs);

            emoData.clear();
            emoData.addAll(emoList(emoTab));

            GridView g = new GridView(this);
            g.setNumColumns(GridView.AUTO_FIT);
            g.setColumnWidth(dp(44));
            g.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
            g.setVerticalScrollBarEnabled(false);
            g.setSelector(new ColorDrawable(Color.TRANSPARENT));
            emoAdapter = new BaseAdapter() {
                @Override public int getCount() { return emoData.size(); }
                @Override public Object getItem(int i) { return emoData.get(i); }
                @Override public long getItemId(int i) { return i; }
                @Override public View getView(int i, View cv, ViewGroup parent) {
                    TextView t = cv instanceof TextView ? (TextView) cv : new TextView(Ime.this);
                    t.setGravity(Gravity.CENTER);
                    t.setTextSize(25);
                    t.setLayoutParams(new AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT, dp(44)));
                    t.setText(emoData.get(i)[0]);
                    return t;
                }
            };
            g.setAdapter(emoAdapter);
            g.setOnItemClickListener((p, v, i, id) -> emoPut(emoData.get(i)[0]));
            g.setOnItemLongClickListener((p, v, i, id) -> {
                String[] e = emoData.get(i);
                if (e[1] == null) return false;
                tones(v, e);
                return true;
            });

            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable s) {
                    emoQuery = s.toString();
                    refillEmoji();
                }
            });

            w.addView(g, LP(M, 0, 1f));
            return w;
        }

        void tones(View anchor, String[] e) {
            dismissPopups();
            LinearLayout box = new LinearLayout(this);
            GradientDrawable d = new GradientDrawable();
            d.setColor(fn);
            d.setStroke(dp(1.5f), ac);
            d.setCornerRadius(dp(12));
            box.setBackground(d);
            box.setPadding(dp(4), dp(4), dp(4), dp(4));
            android.graphics.Paint pt = new android.graphics.Paint();
            List<String> vars = new ArrayList<>();
            vars.add(e[0]);
            for (String t : TONES) {
                String s = e[1].replace(TONES[0], t);
                if (Build.VERSION.SDK_INT < 23 || pt.hasGlyph(s)) vars.add(s);
            }
            for (final String s : vars) {
                TextView t = new TextView(this);
                t.setText(s);
                t.setTextSize(26);
                t.setGravity(Gravity.CENTER);
                t.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(46)));
                t.setOnClickListener(v -> { emoPut(s); dismissPopups(); });
                box.addView(t);
            }
            int bw = vars.size() * dp(44) + dp(8), bh = dp(54);
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            int left = Math.max(dp(2), Math.min(screenW() - bw - dp(2), loc[0] + anchor.getWidth() / 2 - bw / 2));
            try {
                pop = new PopupWindow(box, bw, bh, false);
                pop.setClippingEnabled(false);
                pop.setOutsideTouchable(true);
                pop.showAsDropDown(anchor, left - loc[0], -(anchor.getHeight() + bh + dp(4)));
                h.postDelayed(dismissAltR, 5000);
            } catch (Exception ex) { pop = null; }
        }

        // ---------- ses ----------

        void toggleVoice() {
            if (panel == 5) { stopVoice(); panel = 0; build(); return; }
            panel = 5;
            savedScroll = 0;
            build();
            startListening();
        }

        String voiceLangShort() {
            String l = gs("voice_lang", "tr-TR");
            for (String[] x : VOICE_LANGS) if (x[0].equals(l)) return x[1];
            return l;
        }

        View voicePanel() {
            LinearLayout w = vl();
            LinearLayout top = new LinearLayout(this);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.setPadding(dp(2), dp(2), dp(2), dp(2));
            TextView x = chip("✕", false);
            x.setOnClickListener(v -> { stopVoice(); panel = 0; build(); });
            top.addView(x, mlp());
            voiceStatus = txt(listening ? (uiLang == 0 ? "Dinliyorum…" : "Listening…")
                    : (uiLang == 0 ? "Mikrofona dokun" : "Tap the mic"), 13, listening ? ac : al(tx, 150));
            voiceStatus.setGravity(Gravity.CENTER);
            voiceStatus.setSingleLine(true);
            top.addView(voiceStatus, LP(0, W, 1f));
            final TextView lang = chip("🌐 " + voiceLangShort(), false);
            lang.setOnClickListener(v -> {
                String cur = gs("voice_lang", "tr-TR");
                int idx = 0;
                for (int i = 0; i < VOICE_LANGS.length; i++) if (VOICE_LANGS[i][0].equals(cur)) idx = i;
                String nx = VOICE_LANGS[(idx + 1) % VOICE_LANGS.length][0];
                sp(this).edit().putString("voice_lang", nx).apply();
                boolean was = listening;
                if (was) stopVoice();
                build();
                if (was) startListening();
            });
            top.addView(lang, mlp());
            w.addView(top);

            voiceView = new VoiceView(this);
            voiceView.setup(ac, tx, bg, dn);
            voiceView.active = listening;
            voiceView.setOnClickListener(v -> {
                feedback();
                if (listening) stopVoice(); else startListening();
            });
            w.addView(voiceView, LP(M, 0, 1f));

            voiceTx = txt(voiceFinal.isEmpty() ? "" : "✓ " + voiceFinal, 14.5f,
                    voiceFinal.isEmpty() ? tx : al(tx, 180));
            voiceTx.setGravity(Gravity.CENTER);
            voiceTx.setMaxLines(2);
            voiceTx.setEllipsize(TextUtils.TruncateAt.START);
            voiceTx.setPadding(dp(10), 0, dp(10), 0);
            w.addView(voiceTx, new LinearLayout.LayoutParams(M, dp(42)));

            LinearLayout bot = new LinearLayout(this);
            bot.setGravity(Gravity.CENTER);
            bot.setPadding(0, dp(2), 0, dp(2));
            TextView del = chip("⌫", false);
            del.setOnClickListener(v -> { feedback(); deleteWord(); });
            bot.addView(del, mlp());
            final boolean cont = gb("voice_cont", false);
            TextView ct = chip(cont ? "●" : "○", cont);
            ct.setOnClickListener(v -> { sp(this).edit().putBoolean("voice_cont", !cont).apply(); build(); });
            bot.addView(ct, mlp());
            TextView en = chip("↵", false);
            en.setOnClickListener(v -> { feedback(); sendKey(KeyEvent.KEYCODE_ENTER, 0); });
            bot.addView(en, mlp());
            TextView kbd = chip("⌨", false);
            kbd.setOnClickListener(v -> { stopVoice(); panel = 0; build(); });
            bot.addView(kbd, mlp());
            w.addView(bot, new LinearLayout.LayoutParams(M, dp(44)));
            return w;
        }

        String[] curTheme() {
            String id = gs("theme", "terminal");
            for (String[] t : TH) if (t[0].equals(id)) return t;
            return TH[0];
        }

        int pc(String s, int fb) {
            try { return Color.parseColor(s); } catch (Exception e) { return fb; }
        }

        boolean locked(K k) {
            return (k.t == 2 && ctrlLock) || (k.t == 3 && altLock) || (k.t == 4 && lock);
        }

        void deleteWord() {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            CharSequence b = ic.getTextBeforeCursor(64, 0);
            if (b == null) {
                sendKey(KeyEvent.KEYCODE_W, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON);
                return;
            }
            int i = b.length();
            while (i > 0 && Character.isWhitespace(b.charAt(i - 1))) i--;
            while (i > 0 && !Character.isWhitespace(b.charAt(i - 1))) i--;
            if (b.length() - i > 0) ic.deleteSurroundingText(b.length() - i, 0);
        }

        boolean isNumeric() {
            if (ei == null || !gb("numpad_auto", true)) return false;
            int c = ei.inputType & InputType.TYPE_MASK_CLASS;
            return c == InputType.TYPE_CLASS_NUMBER || c == InputType.TYPE_CLASS_PHONE;
        }

        List<List<K>> numRows() {
            boolean phone = (ei.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_PHONE;
            List<List<K>> o = new ArrayList<>();
            List<K> a = chars("123"); a.add(bs()); o.add(a);
            List<K> b = chars("456"); b.add(ch("+")); o.add(b);
            List<K> c = chars("789"); c.add(ch("-")); o.add(c);
            List<K> d = chars(phone ? "*0#" : ".0,");
            d.add(new K(1, "↵", KeyEvent.KEYCODE_ENTER, 1f, false, null, 0));
            o.add(d);
            return o;
        }

        boolean suggestOk() {
            if (ei == null || ei.inputType == 0) return false;
            if ((ei.inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) return false;
            if ((ei.inputType & InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0) return false;
            int vr = ei.inputType & InputType.TYPE_MASK_VARIATION;
            return vr != InputType.TYPE_TEXT_VARIATION_PASSWORD
                    && vr != InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    && vr != InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    && vr != InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    && vr != InputType.TYPE_TEXT_VARIATION_URI;
        }

        String currentWord() {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return "";
            CharSequence b = ic.getTextBeforeCursor(24, 0);
            if (b == null) return "";
            int i = b.length();
            while (i > 0 && Character.isLetter(b.charAt(i - 1))) i--;
            return b.subSequence(i, b.length()).toString();
        }

        List<String> builtin() {
            if (builtinWords == null) {
                builtinWords = new ArrayList<>();
                String a = trq ? WORDS_TR : WORDS_EN, b = trq ? WORDS_EN : WORDS_TR;
                for (String s : (a + " " + b).split(" ")) if (!s.isEmpty()) builtinWords.add(s);
            }
            return builtinWords;
        }

        List<String> suggestions(String p) {
            List<String> out = new ArrayList<>();
            if (p.isEmpty() || !suggestOk()) return out;
            String lp = p.toLowerCase(loc());
            List<String> cand = new ArrayList<>();
            for (Map.Entry<String, Integer> e : words.entrySet())
                if (e.getKey().startsWith(lp) && e.getKey().length() > lp.length()) cand.add(e.getKey());
            Collections.sort(cand, (x, y) -> words.get(y) - words.get(x));
            for (String s : cand) { out.add(s); if (out.size() >= 3) break; }
            if (out.size() < 3) {
                for (String s : builtin()) {
                    if (s.startsWith(lp) && s.length() > lp.length() && !out.contains(s)) {
                        out.add(s);
                        if (out.size() >= 3) break;
                    }
                }
            }
            if (Character.isUpperCase(p.charAt(0))) {
                for (int i = 0; i < out.size(); i++) {
                    String s = out.get(i);
                    out.set(i, s.substring(0, 1).toUpperCase(loc()) + s.substring(1));
                }
            }
            return out;
        }

        LinearLayout suggestBar() {
            suggBar = new LinearLayout(this);
            suggBar.setGravity(Gravity.CENTER_VERTICAL);
            updateSuggest();
            return suggBar;
        }

        void sChip(String label, View.OnClickListener cl) {
            TextView t = txt(label, 15, tx);
            t.setGravity(Gravity.CENTER);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            GradientDrawable d = new GradientDrawable();
            d.setColor(al(key, 190));
            d.setCornerRadius(dp(8));
            t.setBackground(d);
            t.setOnClickListener(cl);
            LinearLayout.LayoutParams lp = LP(0, M, 1f);
            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
            suggBar.addView(t, lp);
        }

        void applySuggestion(String s) {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            feedback();
            glideAlts = null;
            String w = currentWord();
            ic.deleteSurroundingText(w.length(), 0);
            ic.commitText(s + " ", 1);
            learnWord(s);
            clear();
            autoCap();
        }

        @Override public void onUpdateSelection(int os, int oe, int ns, int ne, int cs, int ce) {
            super.onUpdateSelection(os, oe, ns, ne, cs, ce);
            updateSuggest();
        }

        void learnWord(String w0) {
            if (!gb("learn", true) || !suggestOk()) return;
            String w = w0.toLowerCase(loc());
            if (w.length() < 3 || w.length() > 24) return;
            Integer c = words.get(w);
            words.put(w, c == null ? 1 : c + 1);
            dictVer++;
            if (++dirtyWords >= 15) saveWords();
        }

        void loadWords() {
            words.clear();
            for (String line : gs("words", "").split("\u0001")) {
                int i = line.indexOf('\u0002');
                if (i <= 0) continue;
                try { words.put(line.substring(0, i), Integer.parseInt(line.substring(i + 1))); }
                catch (Exception ignored) {}
            }
        }

        void saveWords() {
            if (dirtyWords == 0) return;
            dirtyWords = 0;
            if (words.size() > 3000) {
                Iterator<Map.Entry<String, Integer>> it = words.entrySet().iterator();
                while (it.hasNext() && words.size() > 2500) if (it.next().getValue() <= 1) it.remove();
            }
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> e : words.entrySet()) {
                if (sb.length() > 0) sb.append('\u0001');
                sb.append(e.getKey()).append('\u0002').append(e.getValue());
            }
            sp(this).edit().putString("words", sb.toString()).apply();
        }

        void exportSettings() {
            StringBuilder sb = new StringBuilder("HACKKEYS1\n");
            for (Map.Entry<String, ?> e : sp(this).getAll().entrySet()) {
                String k = e.getKey();
                if (k.equals("clips") || k.equals("words")) continue;
                Object o = e.getValue();
                String t = o instanceof Boolean ? "b" : o instanceof Integer ? "i" : "s";
                sb.append(k).append('\t').append(t).append('\t').append(Uri.encode(String.valueOf(o))).append('\n');
            }
            try {
                ignoreClip = true;
                cm.setPrimaryClip(ClipData.newPlainText("HackKeys", sb.toString()));
                h.postDelayed(() -> ignoreClip = false, 800);
            } catch (Exception ex) { ignoreClip = false; }
        }

        void importSettings() {
            try {
                ClipData cd = cm.getPrimaryClip();
                if (cd == null || cd.getItemCount() == 0) return;
                String[] ls = cd.getItemAt(0).coerceToText(this).toString().split("\n");
                if (ls.length == 0 || !ls[0].trim().equals("HACKKEYS1")) return;
                SharedPreferences.Editor e = sp(this).edit();
                for (int i = 1; i < ls.length; i++) {
                    String[] p = ls[i].split("\t", 3);
                    if (p.length < 3 || p[0].equals("clips") || p[0].equals("words")) continue;
                    String v = Uri.decode(p[2]);
                    if (p[1].equals("b")) e.putBoolean(p[0], Boolean.parseBoolean(v));
                    else if (p[1].equals("i")) e.putInt(p[0], Integer.parseInt(v));
                    else e.putString(p[0], v);
                }
                e.apply();
                bgBmp = null;
                bgLoadedUri = "";
                refresh();
            } catch (Exception ignored) {}
        }

        String voiceFix(String s) {
            if (!gb("voice_cmds", true)) return s;
            String[] w = s.split(" ");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < w.length; i++) {
                String a = w[i].toLowerCase(Locale.ROOT);
                String b = i + 1 < w.length ? a + " " + w[i + 1].toLowerCase(Locale.ROOT) : "";
                String p = null;
                int n = 1;
                if (b.equals("soru işareti") || b.equals("question mark")) { p = "?"; n = 2; }
                else if (b.equals("ünlem işareti") || b.equals("exclamation mark")) { p = "!"; n = 2; }
                else if (b.equals("yeni satır") || b.equals("new line")) { p = "\n"; n = 2; }
                else if (b.equals("iki nokta")) { p = ":"; n = 2; }
                else if (a.equals("nokta") || a.equals("period")) p = ".";
                else if (a.equals("virgül") || a.equals("comma")) p = ",";
                else if (a.equals("ünlem")) p = "!";
                if (p == null) {
                    if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') sb.append(' ');
                    sb.append(w[i]);
                } else {
                    while (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') sb.setLength(sb.length() - 1);
                    sb.append(p);
                    i += n - 1;
                }
            }
            return sb.toString();
        }

        void updateSuggest() {
            if (suggBar == null) return;
            suggBar.removeAllViews();
            if (glideAlts != null) {
                InputConnection ic = getCurrentInputConnection();
                CharSequence b = ic == null ? null : ic.getTextBeforeCursor(glideLen, 0);
                if (b != null && b.toString().equals(glideAlts.get(0) + " ")) {
                    for (final String s : glideAlts) sChip(s, v -> replaceGlide(s));
                    return;
                }
                glideAlts = null;
            }
            curWord = currentWord();
            List<String> l = suggestions(curWord);
            if (l.isEmpty()) {
                if (curWord.isEmpty() && suggestOk()) {
                    if (gb("next_word", true)) {
                        List<String> nx = nextCandidates(prevWord());
                        for (final String s : nx) sChip(s, v -> applyNext(s));
                        if (!nx.isEmpty()) return;
                    }
                    if (!pins.isEmpty()) {
                        final String c = pins.get(0);
                        sChip("📌 " + ellip(c), v -> { feedback(); put(c); });
                    } else if (!clips.isEmpty()) {
                        final String c = clips.get(0);
                        sChip("📋 " + ellip(c), v -> { feedback(); put(c); });
                    }
                }
                return;
            }
            for (final String s : l) sChip(s, v -> applySuggestion(s));
        }

        void setStatus(String s) {
            statusText = s;
            if (statusTv != null) {
                statusTv.setText(s.isEmpty() ? curTheme()[1] : s);
                statusTv.setTextColor(listening ? ac : al(tx, 150));
            }
            if (voiceStatus != null) {
                voiceStatus.setText(s);
                voiceStatus.setTextColor(listening ? ac : al(tx, 150));
            }
        }

        void startListening() {
            if (listening) return;
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                toast(uiLang == 0 ? "Konuşma servisi yok" : "No speech service");
                return;
            }
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestMic();
                return;
            }
            listening = true;
            voiceFinal = "";
            build();
            listen();
        }

        void listen() {
            if (!listening) return;
            destroySr();
            sr = SpeechRecognizer.createSpeechRecognizer(this);
            sr.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle p) { setStatus("🎙"); }
                @Override public void onBeginningOfSpeech() { setStatus("🎙 …"); }
                @Override public void onRmsChanged(float rms) {
                    if (voiceView != null) voiceView.feed(Math.max(0f, Math.min(1f, (rms + 2f) / 12f)));
                }
                @Override public void onBufferReceived(byte[] b) {}
                @Override public void onEndOfSpeech() { setStatus("…"); }
                @Override public void onEvent(int t, Bundle p) {}

                @Override public void onPartialResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (r == null || r.isEmpty()) return;
                    if (voiceTx != null) { voiceTx.setText(r.get(0)); voiceTx.setTextColor(tx); }
                    if (!gb("voice_partial", true)) return;
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.setComposingText(r.get(0), 1);
                }

                @Override public void onResults(Bundle b) {
                    ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) {
                        if (r != null && !r.isEmpty()) {
                            String fx = voiceFix(r.get(0));
                            ic.commitText(fx + (gb("voice_space", true) ? " " : ""), 1);
                            voiceFinal = fx;
                        } else ic.finishComposingText();
                    }
                    if (voiceTx != null && !voiceFinal.isEmpty()) voiceTx.setText("✓ " + voiceFinal);
                    if (listening && gb("voice_cont", false)) h.postDelayed(() -> listen(), 250);
                    else h.post(() -> {
                        stopVoice();
                        if (gb("voice_close", false)) { panel = 0; build(); }
                    });
                }

                @Override public void onError(int e) {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.finishComposingText();
                    if (!listening) return;
                    boolean soft = e == SpeechRecognizer.ERROR_NO_MATCH || e == SpeechRecognizer.ERROR_SPEECH_TIMEOUT;
                    if (soft && gb("voice_cont", false)) { h.postDelayed(() -> listen(), 250); return; }
                    h.post(() -> stopVoice());
                }
            });
            Intent in = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            in.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            in.putExtra(RecognizerIntent.EXTRA_LANGUAGE, gs("voice_lang", "tr-TR"));
            in.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            in.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, gb("voice_offline", false));
            in.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
            try { sr.startListening(in); } catch (Exception ex) { stopVoice(); }
        }

        void stopVoice() {
            boolean was = listening;
            listening = false;
            destroySr();
            statusText = "";
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.finishComposingText();
            if (was) build();
        }

        void destroySr() {
            if (sr != null) {
                try { sr.cancel(); sr.destroy(); } catch (Exception ignored) {}
                sr = null;
            }
        }
    }

    // =====================================================================
    //  GÖRÜNÜMLER
    // =====================================================================

    static final class Root extends FrameLayout {
        Root(Context c) { super(c); }

        @Override protected void onMeasure(int wms, int hms) {
            View a = getChildAt(1), t = getChildAt(2);
            int w = MeasureSpec.getSize(wms);
            int inner = w - getPaddingLeft() - getPaddingRight();
            a.measure(MeasureSpec.makeMeasureSpec(inner, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(hms), MeasureSpec.AT_MOST));
            int hh = a.getMeasuredHeight() + getPaddingTop() + getPaddingBottom();
            setMeasuredDimension(w, hh);
            t.measure(MeasureSpec.makeMeasureSpec(inner, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(a.getMeasuredHeight(), MeasureSpec.EXACTLY));
        }
    }

    static final class Backdrop extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        final ArrayList<float[]> parts = new ArrayList<>();
        Bitmap bmp;
        int bgColor = Color.BLACK, g1 = Color.BLACK, g2 = Color.BLACK, dim;
        float userScale = 1f, dx, dy, density = 1f;
        String kind = "off";
        boolean running;
        LinearGradient grad;
        final int[] palette = {0xFFFFFFFF, 0xFFFFD54F, 0xFFE53935, 0xFF90CAF9, 0xFFA5D6A7};

        Backdrop(Context c) {
            super(c);
            setClickable(false);
            tp.setStyle(Paint.Style.FILL);
        }

        void configure(int bgColor, String kind, int dim, float scale, float dx, float dy, float density) {
            this.bgColor = bgColor;
            this.kind = kind;
            this.dim = dim;
            this.userScale = scale;
            this.dx = dx;
            this.dy = dy;
            this.density = density;
            g1 = bgColor;
            g2 = bgColor;
            for (String[] a : ANIM) if (a[0].equals(kind)) { g1 = Color.parseColor(a[3]); g2 = Color.parseColor(a[4]); break; }
            grad = null;
            if (kind.equals("off")) parts.clear();
        }

        void setBitmap(Bitmap b) { bmp = b; }

        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            if (w > 0 && h > 0 && !kind.equals("off"))
                grad = new LinearGradient(0, 0, 0, h, g1, g2, Shader.TileMode.CLAMP);
            seed(w, h);
        }

        void seed(int w, int h) {
            parts.clear();
            if (kind.equals("off") || w <= 0) return;
            int n = Math.max(6, Math.min(70, (int) (w / 26f * density)));
            for (int i = 0; i < n; i++) parts.add(newPart(w, h, true));
        }

        float[] newPart(int w, int h, boolean anywhere) {
            float[] f = new float[8];
            f[0] = (float) (Math.random() * w);
            f[1] = anywhere ? (float) (Math.random() * h) : -20f;
            f[2] = kind.equals("dot") ? -(18f + (float) Math.random() * 30f) : (30f + (float) Math.random() * 70f);
            f[3] = ((float) Math.random() - 0.5f) * 26f;
            f[4] = 2.4f + (float) Math.random() * 4.2f;
            f[5] = (float) (Math.random() * Math.PI);
            f[6] = ((float) Math.random() - 0.5f) * 2.6f;
            f[7] = (float) (Math.random() * palette.length);
            return f;
        }

        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            if (!kind.equals("off") && grad != null) {
                p.setShader(grad);
                p.setColor(Color.WHITE);
                cv.drawRect(0, 0, w, h, p);
                p.setShader(null);
            } else cv.drawColor(bgColor);
            if (bmp != null) {
                float base = Math.max(w / (float) bmp.getWidth(), h / (float) bmp.getHeight());
                float sc = base * userScale;
                cv.save();
                cv.translate(w / 2f + dx, h / 2f + dy);
                cv.scale(sc, sc);
                cv.drawBitmap(bmp, -bmp.getWidth() / 2f, -bmp.getHeight() / 2f, p);
                cv.restore();
            }
            if (dim > 0) cv.drawColor(dim << 24);
            if (!kind.equals("off")) drawParts(cv, w, h);
        }

        void drawParts(Canvas cv, int w, int h) {
            long now = System.nanoTime();
            for (int i = 0; i < parts.size(); i++) {
                float[] f = parts.get(i);
                f[1] += f[2] * 0.016f;
                f[0] += f[3] * 0.016f + (float) Math.sin(now / 9e8 + i) * 0.6f;
                f[5] += f[6] * 0.016f;
                if (f[1] > h + 24 || f[1] < -40) { parts.set(i, newPart(w, h, false)); continue; }
                if (f[0] < -30) f[0] = w + 20;
                if (f[0] > w + 30) f[0] = -20;
                int col = palette[(int) f[7] % palette.length];
                float size = f[4] * density;
                if (kind.equals("confetti")) {
                    cv.save();
                    cv.rotate((float) Math.toDegrees(f[5]), f[0], f[1]);
                    tp.setColor(col);
                    tp.setAlpha(215);
                    cv.drawRect(f[0] - size, f[1] - size * 0.5f, f[0] + size, f[1] + size * 0.5f, tp);
                    cv.restore();
                } else if (kind.equals("star")) {
                    tp.setColor(col);
                    tp.setAlpha(200);
                    cv.drawCircle(f[0], f[1], size * 0.42f, tp);
                    tp.setStrokeWidth(1.4f);
                    tp.setStyle(Paint.Style.STROKE);
                    cv.drawLine(f[0] - size, f[1], f[0] + size, f[1], tp);
                    cv.drawLine(f[0], f[1] - size, f[0], f[1] + size, tp);
                    tp.setStyle(Paint.Style.FILL);
                } else {
                    tp.setColor(col);
                    tp.setAlpha(kind.equals("dot") ? 130 : 220);
                    cv.drawCircle(f[0], f[1], size * 0.5f, tp);
                }
            }
            if (running) postInvalidateOnAnimation();
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            running = true;
            postInvalidateOnAnimation();
        }

        @Override protected void onDetachedFromWindow() {
            running = false;
            super.onDetachedFromWindow();
        }
    }

    static final class TrailView extends View {
        final ArrayList<float[]> pts = new ArrayList<>();
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int color = Color.WHITE;
        float w = 12;
        boolean on;

        TrailView(Context c) {
            super(c);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }

        void begin(int col, float width) { color = col; w = width; pts.clear(); on = true; invalidate(); }

        void add(float x, float y) {
            pts.add(new float[]{x, y});
            if (pts.size() > 220) pts.remove(0);
            invalidate();
        }

        void end() {
            on = false;
            postDelayed(new Runnable() {
                @Override public void run() { if (!on) { pts.clear(); invalidate(); } }
            }, 220);
        }

        @Override protected void onDraw(Canvas c) {
            int n = pts.size();
            if (n < 2) return;
            for (int i = 1; i < n; i++) {
                float t = i / (float) n;
                p.setColor(color);
                p.setAlpha((int) (40 + 215 * t));
                p.setStrokeWidth(w * (0.35f + 0.65f * t));
                float[] a = pts.get(i - 1), b = pts.get(i);
                c.drawLine(a[0], a[1], b[0], b[1], p);
            }
        }
    }

    static final class VoiceView extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF rf = new RectF();
        final float[] hist = new float[15];
        int ac, tx, bg;
        float dn = 1, level, target;
        boolean active, running;
        long t0 = System.currentTimeMillis(), lastPush;
        RadialGradient orb;
        float orbR;

        VoiceView(Context c) { super(c); }

        void setup(int ac, int tx, int bg, float dn) { this.ac = ac; this.tx = tx; this.bg = bg; this.dn = dn; }

        void feed(float lv) { target = lv; }

        final Runnable anim = new Runnable() {
            @Override public void run() {
                if (!running) return;
                invalidate();
                postOnAnimation(this);
            }
        };

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            running = true;
            postOnAnimation(anim);
        }

        @Override protected void onDetachedFromWindow() {
            running = false;
            removeCallbacks(anim);
            super.onDetachedFromWindow();
        }

        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            orbR = Math.min(w * 0.22f, h * 0.30f);
            orb = new RadialGradient(w / 2f, h / 2f - orbR * 0.35f, orbR * 1.4f,
                    new int[]{blend(ac, Color.WHITE, 0.45f), ac, blend(ac, bg, 0.5f)}, null, Shader.TileMode.CLAMP);
        }

        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0 || orb == null) return;
            float cx = w / 2f, cy = h / 2f;
            float t = (System.currentTimeMillis() - t0) / 1000f;
            if (!active) target = 0;
            level += (target - level) * 0.22f;
            long now = System.currentTimeMillis();
            if (now - lastPush > 70) {
                lastPush = now;
                System.arraycopy(hist, 0, hist, 1, hist.length - 1);
                hist[0] = active ? Math.min(1f, level * (0.8f + 0.4f * (float) Math.abs(Math.sin(t * 7)))) : 0;
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2 * dn);
            for (int i = 0; i < 3; i++) {
                float ph = (t * (active ? 0.9f : 0.3f) + i / 3f) % 1f;
                p.setColor(ac);
                p.setAlpha((int) ((1 - ph) * (active ? 110 : 35)));
                cv.drawCircle(cx, cy, orbR * (1.08f + ph * 0.75f + level * 0.3f), p);
            }
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(4 * dn);
            float x0 = orbR * 1.55f;
            float gapx = Math.min(cx - x0 - 8 * dn, hist.length * 11 * dn) / hist.length;
            for (int i = 0; i < hist.length; i++) {
                float bh = h * 0.05f + h * 0.34f * hist[i];
                float dx = x0 + i * gapx;
                p.setColor(ac);
                p.setAlpha((int) (255 * (1f - i / (float) hist.length * 0.75f)));
                cv.drawLine(cx - dx, cy - bh, cx - dx, cy + bh, p);
                cv.drawLine(cx + dx, cy - bh, cx + dx, cy + bh, p);
            }
            cv.save();
            float sc = 1f + level * 0.14f + (active ? (float) Math.sin(t * 3f) * 0.02f : 0f);
            cv.scale(sc, sc, cx, cy);
            p.setStyle(Paint.Style.FILL);
            p.setAlpha(255);
            p.setShader(orb);
            cv.drawCircle(cx, cy, orbR, p);
            p.setShader(null);
            p.setColor(blend(bg, Color.BLACK, 0.2f));
            rf.set(cx - orbR * 0.17f, cy - orbR * 0.46f, cx + orbR * 0.17f, cy + orbR * 0.10f);
            cv.drawRoundRect(rf, orbR * 0.17f, orbR * 0.17f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(orbR * 0.08f);
            rf.set(cx - orbR * 0.32f, cy - orbR * 0.25f, cx + orbR * 0.32f, cy + orbR * 0.30f);
            cv.drawArc(rf, 0, 180, false, p);
            cv.drawLine(cx, cy + orbR * 0.30f, cx, cy + orbR * 0.48f, p);
            cv.drawLine(cx - orbR * 0.18f, cy + orbR * 0.48f, cx + orbR * 0.18f, cy + orbR * 0.48f, p);
            cv.restore();
        }
    }
}