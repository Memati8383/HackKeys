<div align="center">

# HackKeys

**Cebinde terminal. Geliştirici odaklı, tamamen çevrimdışı Android klavyesi.**

[![Android CI](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml/badge.svg)](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml)
[![Lisans: MIT](https://img.shields.io/badge/lisans-MIT-c8ff5e)](LICENSE)
[![Sürüm](https://img.shields.io/badge/sürüm-5.2.0-6ee7f9)](https://github.com/Memati8383/HackKeys/releases)
[![minSdk](https://img.shields.io/badge/minSdk-26-3ddc84)](https://developer.android.com/about/versions/oreo)
[![targetSdk](https://img.shields.io/badge/targetSdk-35-3ddc84)](https://developer.android.com/about/versions/15)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7f52ff)](https://kotlinlang.org)

<img src="docs/demo.gif" width="300" alt="HackKeys demo: yazma, öneriler, katmanlar, paneller ve ayarlar" />

[17 saniyelik demo (MP4)](docs/demo.mp4) · gerçek cihaz kaydı (720 × 1560, sessiz)

</div>

---

## Neden HackKeys?

Telefonda terminale, SSH oturumuna veya kod editörüne bağlanınca klavye ilk
engel oluyor: `Esc` yok, `Ctrl` yok, `Tab` yok, ok tuşları yok. HackKeys bunun
için yazıldı:

- **Terminal katmanı**: `Esc`, `Tab`, `Ctrl`, `Alt`, `|`, `/`, `-`, `_`, oklar.
- **FN katmanı**: `F1–F12`, `Home/End/PgUp/PgDn`, `Ins/Del`, hazır `^C ^D ^Z ^L`…
- **Komut paneli**: Termux, Bash, Git, Python, JS, SSH, SQL ve Docker için
  imleç konumlu hazır komutlar.
- **Ağ izni yok**: Klavye çekirdeği hiçbir veri göndermez; sözlük, öğrenme,
  pano ve kısayollar cihazda kalır.

Çalışma zamanında **üçüncü parti bağımlılık yoktur** (`android.useAndroidX=false`).
Debug APK yaklaşık **1 MB**, R8 ile küçültülmüş release APK yaklaşık **0,11 MB**'dır.

## Öne çıkanlar

| Alan | Ne var? |
| --- | --- |
| **Düzen** | QWERTY ve Türkçe Q; kompakt ve ayrı sayı satırı; tek el (sol/sağ) |
| **Katmanlar** | Harf → `?123` sembol → `FN` (F1–F12, Ctrl kombinasyonları, oklar) |
| **Terminal** | `Esc`, `Tab`, `Ctrl`, `Alt`, `|`, `/`, `-`, `_`, ok tuşları; otomatik algılama |
| **Yazma** | Kaydırarak yazma, kelime önerileri, bigram tahmini, temkinli otomatik düzeltme |
| **Aksan** | Tuşu basılı tutunca aksan/alternatif popup'ı (Türkçe `ğ ü ö ş ç` dahil) |
| **Jestler** | Boşlukta kaydır → imleç; sil tuşunu sola kaydır → son kelimeyi sil |
| **Pano** | Son 40 kopya, sabitleme, tek dokunuşla yapıştırma; geçmiş kapatılabilir |
| **Komutlar** | 8 kategori; `¦` imleç işaretiyle komutu imlecin istediği yere yazma |
| **Emoji** | 6 grup, 200'den fazla emoji |
| **Ses** | Sistem tanıyıcısı, TR / EN-US / EN-GB, canlı dalga formu |
| **Görünüm** | 8 tema, 8 vurgu seçeneği, tuş yüksekliği/aralığı/köşe/yazı ölçeği |
| **Kurulum** | 3 sekmeli uygulama (Kur · Görünüm · Ayarlar), çekmecesiz tek ekran, JSON yedek/geri yükleme |
| **Erişilebilirlik** | TalkBack için sanal tuş düğümleri ve parmakla keşif desteği |

## Ekran görüntüleri

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-home.jpg" width="260" alt="Kur sekmesi" /><br/><sub>Kur: adımlar ve deneme alanı</sub></td>
    <td align="center"><img src="docs/screenshots/02-themes.jpg" width="260" alt="Görünüm sekmesi" /><br/><sub>Görünüm: canlı önizleme ve 8 tema</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/04-keyboard.jpg" width="260" alt="Klavye" /><br/><sub>Harf katmanı</sub></td>
    <td align="center"><img src="docs/screenshots/05-suggestions.jpg" width="260" alt="Öneriler" /><br/><sub>Öneri çubuğu</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/09-functions.jpg" width="260" alt="FN katmanı" /><br/><sub>FN: F1–F12 ve Ctrl</sub></td>
    <td align="center"><img src="docs/screenshots/12-commands.jpg" width="260" alt="Komutlar" /><br/><sub>Komut paneli</sub></td>
  </tr>
</table>

Tüm görseller: **[Ekran görüntüleri galerisi](docs/EKRAN-GORUNTULERI.md)**.

## Kurulum

### APK'yı indir

En son sürüm: **[Releases](https://github.com/Memati8383/HackKeys/releases/latest)**
→ `app-release.apk` (imzalı, R8 ile küçültülmüş, ~0,11 MB).

### APK'yı kendin derle

```bash
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.

> **Sürüm notu:** `v5.2.0` imzalı ve küçültülmüş release APK'sını içerir.
> Daha eski `v5.0.0` paketi ilk debug önizlemesiydi.

### Klavyeyi aç

1. **Ayarlar → Sistem → Diller ve giriş → Sanal klavye → Klavyeleri yönet**
   yolundan **HackKeys**'i etkinleştir.
2. Aynı menüde **Varsayılan klavye → HackKeys** seç.
3. Uygulamadaki **KUR** sekmesinde **DENEME ALANI**'na dokunup yazmaya başla.
4. Sesle yazma isteğe bağlıdır; izin vermeden de tüm klavye özellikleri çalışır.

Ayrıntılı adımlar: **[Kurulum](docs/KURULUM.md)**.

## Kullanım

| Hareket | Sonuç |
| --- | --- |
| Boşluk tuşunda kaydır | İmleci harf harf gezdir |
| Boşluğa basılı tut | QWERTY ↔ Türkçe Q düzenini değiştir |
| Sil tuşunu sola kaydır | Son kelimeyi sil |
| Bir tuşu basılı tut | Aksanlı/alternatif karakter popup'ı |
| Boşluğa çift dokun | Nokta ve boşluk (`. `) |
| Öneriye dokun | Öneriyi ve ardından boşluğu yaz |
| `?123` | Sembol katmanı |
| `FN` | F1–F12, Ctrl kombinasyonları, Home/End/PgUp/PgDn, Del |
| `Ctrl` + harf | Control kombinasyonu (ör. `Ctrl+C`) |
| Pano satırına dokun / uzun bas | Yapıştır / sabitle |
| Araç çubuğu | Ayarlar · Pano · Komut · Emoji · Ses · Tek el |

Katmanlar, paneller ve tüm ayarlar: **[Kullanım kılavuzu](docs/KULLANIM.md)**.

## Gizlilik

HackKeys'in çekirdeği çevrimdışıdır:

- Manifestte **`INTERNET` izni yoktur**; uygulama kodu ağ isteği yapmaz.
- **Android otomatik yedeği kapalıdır** (`allowBackup=false` +
  `dataExtractionRules`); pano, öğrenilen kelimeler ve kısayollar bulut yedeğine
  çıkmaz.
- Öğrenilen kelimeler, pano geçmişi ve kısayollar yalnızca cihazdaki
  `SharedPreferences` dosyalarında tutulur.
- Pano geçmişi **parola alanlarında kaydedilmez**; `IS_SENSITIVE` işaretli
  içerik atlanır ve geçmiş tamamen kapatılabilir.
- **Parola alanlarında** öneri, otomatik düzeltme, kısayol genişletme, öğrenme ve
  kaydırarak yazma kapalıdır; yazdıklarınız sözlüğe eklenmez.
- **Sesle yazma** sistemdeki `SpeechRecognizer` motorunu kullanır. Bazı
  cihazlarda bu motor sesi buluta gönderebilir; HackKeys `EXTRA_PREFER_OFFLINE`
  ister ama motor bunu yok sayabilir. HackKeys ses kaydetmez.
- JSON yedek yalnızca senin seçtiğin dosyaya yazılır; uygulama dosyayı kendisi
  yüklemez.

Ayrıntılı tehdit modeli: **[Gizlilik ve güvenlik](docs/GIZLILIK.md)**.

## Mimari

```mermaid
flowchart LR
    A[MainActivity<br/>kurulum + deneme] --> P[(hackkeys_v5<br/>ayarlar)]
    L[Layouts<br/>saf tuş üretimi] --> C[KeyCanvas<br/>çizim + jest]
    C --> I[HackIme<br/>giriş mantığı]
    I --> T[TextEngine<br/>sözlük + bigram]
    I --> CB[ClipboardStore]
    I --> SN[SnippetStore]
    T --> W[(hackkeys_words)]
    CB --> CL[(hackkeys_clip)]
    SN --> SP[(hackkeys_snippets)]
```

- **Tek `Canvas`**: tuş başına View yok; düz view ağacı, düşük jank.
- **Katman ayrımı**: `Layouts` (saf veri) → `Keys` → `KeyCanvas` (çizim/jest) →
  `HackIme` (giriş) → `TextEngine` (yerel dil motoru).
- **18 Kotlin dosyası**, yaklaşık **5.400 satır** uygulama kodu; 3 test dosyası.
- Sözlük, bigram, otomatik düzeltme ve glide tamamen cihazda çalışır.

Ayrıntılar: **[Mimari](docs/MIMARI.md)**.

## Geliştirme

```bash
./gradlew :app:assembleDebug      # APK
./gradlew :app:testDebugUnitTest  # 16 birim testi
./gradlew :app:lintDebug          # Android Lint
```

CI her push'ta debug/release derlemesi, birim testleri ve lint çalıştırır. Kod stili, sürümleme
ve imzalı release adımları: **[Geliştirme](docs/GELISTIRME.md)**.

## Dokümantasyon

| Belge | İçerik |
| --- | --- |
| **[Kurulum](docs/KURULUM.md)** | APK, klavyeyi etkinleştirme, izinler, güncelleme |
| **[Kullanım](docs/KULLANIM.md)** | Katmanlar, jestler, paneller, ayarlar, yedekleme |
| **[Gizlilik](docs/GIZLILIK.md)** | Veri modeli, izinler, yedekleme, ses tanıma |
| **[Mimari](docs/MIMARI.md)** | Modüller, veri akışı, depolama, performans, erişilebilirlik |
| **[Geliştirme](docs/GELISTIRME.md)** | Derleme, test, lint, CI, release, katkı |
| **[SSS](docs/SSS.md)** | Sık sorulan sorular ve sorun giderme |
| **[Ekran görüntüleri](docs/EKRAN-GORUNTULERI.md)** | Tüm ekranlar ve açıklamaları |
| **[Mağaza bilgileri](docs/MAGAZA.md)** | Play metinleri, Data safety, yayın kontrol listesi |
| **[Yol haritası](ROADMAP.md)** | Yayın öncesi yapılanlar ve kalan işler |

## Lisans

[MIT](LICENSE) © 2026 Memati8383.

HackKeys, piyasadaki **Hacker's Keyboard** uygulamasıyla bağlantılı değildir;
ayrı ve bağımsız bir projedir.

---

<details>
<summary><b>English quick start</b></summary>

HackKeys is a local-only, developer-focused Android keyboard: terminal and FN
layers, command/emoji/clipboard/voice panels, 8 themes, TR/EN layouts, and no
network permission. Runtime dependencies: none. minSdk 26, targetSdk 35.

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Enable **HackKeys** under *Settings → System → Languages & input → On-screen
keyboard*, then select it as the default keyboard. See [docs/](docs/README.md)
for the full documentation (Turkish).

</details>
