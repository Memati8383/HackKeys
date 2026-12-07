# HackKeys

**Geliştirici odaklı, tamamen çevrimdışı Android klavyesi.**

Kotlin ile yazıldı, sıfır üçüncü parti bağımlılık, tek amaç: terminalde ve kod
yazarken telefonda klavye ile boğuşmamak. Ağ izni yok — hiçbir tuş, hiçbir kelime
cihazdan çıkmaz.

[![Android CI](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml/badge.svg)](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml)
![minSdk](https://img.shields.io/badge/minSdk-26-3ddc84)
![targetSdk](https://img.shields.io/badge/targetSdk-35-3ddc84)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7f52ff)

<table>
  <tr>
    <td><img src="docs/screenshots/01-home.jpg" width="200" alt="Kurulum ekranı"></td>
    <td><img src="docs/screenshots/02-themes.jpg" width="200" alt="Temalar ve ayarlar"></td>
    <td><img src="docs/screenshots/04-keyboard.jpg" width="200" alt="Klavye"></td>
    <td><img src="docs/screenshots/05-suggestions.jpg" width="200" alt="Öneri çubuğu"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/06-accents.jpg" width="200" alt="Aksan alternatifleri"></td>
    <td><img src="docs/screenshots/07-glide.jpg" width="200" alt="Kaydırmalı yazma"></td>
    <td><img src="docs/screenshots/08-symbols.jpg" width="200" alt="Sembol katmanı"></td>
    <td><img src="docs/screenshots/09-functions.jpg" width="200" alt="FN katmanı"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/10-keyboard-settings.jpg" width="200" alt="Klavye ayarları"></td>
    <td><img src="docs/screenshots/11-clipboard.jpg" width="200" alt="Pano geçmişi"></td>
    <td><img src="docs/screenshots/12-commands.jpg" width="200" alt="Komutlar"></td>
    <td><img src="docs/screenshots/13-emoji.jpg" width="200" alt="Emoji paneli"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/14-voice.jpg" width="200" alt="Sesle yazma"></td>
    <td><img src="docs/screenshots/15-onehand.jpg" width="200" alt="Tek el modu"></td>
    <td><img src="docs/screenshots/16-paper.jpg" width="200" alt="Paper teması"></td>
  </tr>
</table>

<p align="center">
  🎬 <a href="docs/hk_demo.mp4">Demo videosu</a> — klavyenin cihazdaki hâli
</p>

## Özellikler

**Yazma**
- Türkçe Q ve İngilizce Q düzenleri, üç katman: harf → sembol → FN
- FN katmanında `F1–F12`, `Home/End/PgUp/PgDn/Ins/Del` ve `Ctrl` kombinasyonları
  (`^C ^D ^Z ^L ^R ^A ^E ^U ^W ^X`)
- Terminal algılama: terminal uygulamalarında üst satıra otomatik olarak
  `Esc / Tab / Ctrl / Alt` ve ok tuşları gelir
- Kaydırmalı yazma (glide), parmak izi animasyonu, tuş önizlemesi
- Öneri çubuğu, otomatik düzeltme, kelime ve bigram öğrenme (tamamen yerel)
- Türkçe/İngilizce sözlük, aksanlı karakter alternatifleri (`a` basılı tut → `á à ä`)
- Çift boşluk → nokta, kelime silme, sayısal giriş alanlarında otomatik sayı takımı

**Paneller**
- **Pano:** son 40 kopyalanan metin, sabitleme ve tek dokunuşla yapıştırma
- **Komutlar:** `gm=Günaydın` tarzı kısayol → genişletme snippet'leri
- **Emoji:** gruplanmış emoji ızgarası
- **Ses:** `SpeechRecognizer` ile sesle yazma ve canlı dalga formu
- **Ayarlar:** her şey klavyenin içinden, uygulamaya gitmeden değiştirilebilir

**Görünüm**
- 8 tema: Graphite, Paper, Midnight, Nord, Solar, Amber CRT, Matrix, Rosé
- İstenen vurgu rengi (hex) ile tema üzerine aksan
- Tuş yüksekliği, tuş aralığı, köşe yarıçapı ve yazı ölçeği ayarı
- Tek el modu (sol/sağ), yüzen klavye, sayı satırı ve imleç satırı

## Kurulum

Gereksinimler: **JDK 17+**, **Android SDK 35** (build-tools 35.0.0).

```bash
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
./gradlew :app:assembleDebug
```

APK çıktısı: `app/build/outputs/apk/debug/app-debug.apk`

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Telefonda: **Ayarlar → Sistem → Diller ve giriş → Klavyeler → HackKeys**'i
etkinleştir, ardından giriş yöntemi olarak seç. Uygulama açılışta kurulum
adımlarını gösterir.

`local.properties` gerekmez; `ANDROID_HOME` / `ANDROID_SDK_ROOT` tanımlıysa
Gradle SDK'yı bulur.

## Proje yapısı

```
app/src/main/java/dev/hackkeys/
├── MainActivity.kt        # kurulum + ayarlar ekranı (sistem durumunu yönetir)
├── ime/
│   ├── HackIme.kt         # InputMethodService: tuş basımı, paneller, ses, pano
│   ├── KeyCanvas.kt       # tuş çizimi, dokunma/kaydırma jestleri
│   ├── Layouts.kt         # saf düzen üretimi (Android bağımsız, test edilebilir)
│   └── Keys.kt            # Key / KeyKind modelleri
├── core/
│   ├── TextEngine.kt      # sözlük, bigram öğrenme, otomatik düzeltme, glide çözümü
│   ├── Prefs.kt           # tek SharedPreferences kaynağı (klavye + ekran ortak)
│   ├── Themes.kt          # tasarım token'ları / paletler
│   ├── ClipboardStore.kt  # pano geçmişi + sabitlenenler
│   ├── SnippetStore.kt    # kısayol → genişletme
│   └── Data.kt            # çevrimdışı sözlük, emoji, sembol alternatifleri
└── ui/                    # özel view'lar ve ortak görünüm yardımcıları
```

Tasarım kararları:
- Klavye servisi mümkün olduğunca az UI durumu tutar; tuşlar `Layouts` tarafından
  üretilir, `KeyCanvas` tarafından çizilir, tercihler `Prefs`'ten canlı okunur.
- `Layouts`, `Keys` ve `Themes` saf Kotlin'dir — Android'e bağımlı olmadıkları için
  birim testine uygundur.
- Tüm yazma motoru (sözlük, öğrenme, düzeltme, glide) yerel ve senkron çalışır.

## Gizlilik

- `INTERNET` izni **yoktur**; uygulama hiçbir veri göndermez.
- Sözlük, pano geçmişi, snippet'ler ve öğrenilen kelimeler yalnızca
  `SharedPreferences` içinde, cihazda tutulur.
- Sesle yazma, cihazdaki `RecognitionService` üzerinden çalışır; izin yalnızca
  ses paneli ilk açıldığında istenir.
- `allowBackup` açıktır: ayarlar Android yedeğiyle taşınabilir.

## Durum

v5.0.0 — ilk açık kaynak sürüm. `legacy/` klasöründe tek dosyalık ilk prototip
arşiv olarak duruyor (derlemeye dahil değil).
