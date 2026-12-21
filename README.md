<div align="center">

# HackKeys

**Cebinde terminal. Geliştirici odaklı, tamamen çevrimdışı Android klavyesi.**

[![Android CI](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml/badge.svg)](https://github.com/Memati8383/HackKeys/actions/workflows/android.yml)
[![Lisans: MIT](https://img.shields.io/badge/lisans-MIT-c8ff5e)](LICENSE)
[![Sürüm](https://img.shields.io/badge/sürüm-5.3.0-6ee7f9)](https://github.com/Memati8383/HackKeys/releases)
[![minSdk](https://img.shields.io/badge/minSdk-26-3ddc84)](https://developer.android.com/about/versions/oreo)
[![targetSdk](https://img.shields.io/badge/targetSdk-36-3ddc84)](https://developer.android.com/about/versions/16)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7f52ff)](https://kotlinlang.org)

<img src="docs/demo.gif" width="300" alt="HackKeys demo: yazma, öneriler, katmanlar, paneller ve ayarlar" />

[Güncel demo (MP4)](docs/demo.mp4) · gerçek cihaz kaydı (720 × 1560, sessiz)

</div>

---

## Neden HackKeys?

Telefonda terminale, SSH oturumuna veya kod editörüne bağlanınca klavye ilk
engel oluyor: `Esc` yok, `Ctrl` yok, `Tab` yok, ok tuşları yok. HackKeys bunun
için yazıldı:

- **Terminal katmanı**: `Esc`, `Tab`, `Ctrl`, `Alt`, `|`, `/`, `-`, `_`, oklar.
- **Tam düzen**: sayı satırı ve ayrı ok kümesi; terminalde kendiliğinden açılır.
- **Kendi tuşların**: bir makroyu klavyeye tuş olarak sabitle (en fazla 6).
- **Gerçek kısayollar**: `Ctrl`/`Alt`/`Shift` kilitleyip harfe basınca uygulamaya
  gerçek `Ctrl+C`, `Ctrl+V`, `Ctrl+Z`, `Ctrl+A`, `Ctrl+←` gibi tuş olayları gider.
  FN katmanında sağ `Ctrl`/`Alt` da vardır (`⌃R`, `⌥R`).
- **Geliştirici katmanları**: araç satırında `SHELL` · `CODE` · `EDIT` · `NAV` · `MOD` · `KEYS` sayfaları;
- **FN katmanı**: `F1–F12`, `Home/End/PgUp/PgDn`, `Ins/Del`, hazır `^C ^D ^Z ^L`…
- **Komut paleti**: arama, son kullanılanlar, çevrimdışı araçlar ve kendi komutların.
- **Makrolar**: tuş dizisini kaydet, ad ver, tek dokunuşla oynat.
- **Çevrimdışı araçlar**: base64, SHA-256/MD5, UUID, Unix saat, JSON, JWT.
- **Komut paneli**: Termux, Bash, Git, Python, JS, SSH, SQL ve Docker için
  imleç konumlu hazır komutlar.
- **Gizlilik**: pano ömrü, gizli mod, ağ izni yok.
- **Ağ izni yok**: Klavye çekirdeği hiçbir veri göndermez; sözlük, öğrenme,
  pano ve kısayollar cihazda kalır.

Çalışma zamanında **üçüncü parti bağımlılık yoktur** (`android.useAndroidX=false`).
APK boyutları derlemeye göre değişir; güncel ölçümler `docs/YENIDEN-YAZIM.md` içindedir.

## Öne çıkanlar

| Alan | Ne var? |
| --- | --- |
| **Düzen** | QWERTY, Türkçe Q, Dvorak, Workman; kompakt ve ayrı sayı satırı; tam düzen (sayı satırı + ayrı ok kümesi); tek el (sol/sağ); tuş eşleme |
| **Katmanlar** | Harf → `?123` (tam ASCII) → `FN` (F1–F12, Esc/Tab, Ctrl kombinasyonları, sağ `Ctrl`/`Alt`, oklar) |
| **Araç satırı** | `SHELL` · `CODE` · `EDIT` · `NAV` · `MOD` · `CTRL` · `KEYS`: Esc/Tab/oklar, parantezler, `^C ^D ^Z ^R`, seçim/girinti/çoğalt/yorumla, `^SP ^\ ^] ^^ ^_` ve readline tuşları, sabitlenmiş makrolar |
| **Kısayollar** | Gerçek `Ctrl`/`Alt`/`Shift` kombinasyonları; sağ `Ctrl`/`Alt` ayrı meta bitiyle; metin alanında seç/kopyala/yapıştır/geri al, terminalde ham tuş |
| **Terminal** | `Esc`, `Tab`, `Ctrl`, `Alt`, `|`, `/`, `-`, `_`, ok tuşları; otomatik/manuel terminal modu, ek paket listesi, Alt = ESC öneki, ham tuş modu |
| **Yazma** | Kaydırarak yazma, kelime önerileri, bigram tahmini, temkinli otomatik düzeltme |
| **Kod yazma** | Parantez/tırnak eşleme, boş çifti tek tuşla silme, girintiyi koru, seçimi parantezle sarma |
| **Makrolar** | Tuş dizisi kaydı (`{ENTER}`, `{CTRL+C}`, `{WAIT:500}`…), ayarlanabilir adım gecikmesi, otomatik isim, tek dokunuşla oynatma, `☆` ile klavyeye tuş olarak sabitleme |
| **Komut paleti** | Arama, son kullanılanlar, 8 kategori, özel komutlar, kısayol kartı |
| **Araçlar** | 40 çevrimdışı araç: Base64/Base32, SHA-256/MD5, URL kodla/ayrıştır, hexdump, XOR, HTTP ayrıştırma, UUID, tarih, JSON/JWT; harf ve identifier dönüşümü, satır işlemleri, shell tırnaklama, hesap makinesi, metin istatistikleri |
| **Aksan** | Tuşu basılı tutunca aksan/alternatif popup'ı (Türkçe `ğ ü ö ş ç` dahil) |
| **Jestler** | Boşlukta kaydır → imleç; sil tuşunu sola kaydır → son kelimeyi sil |
| **Pano** | Son 40 kopya, sabitleme, tek dokunuşla yapıştırma; TTL ve gizli mod |
| **Gizlilik** | Pano ömrü (5 dk / 1 sa / 1 gün), gizli mod, bellekte-only pano seçeneği, ekran görüntüsü engeli, cihaza bağlı şifreli yedek, `INTERNET` izni yok |
| **Emoji** | 6 grup, 200'den fazla emoji |
| **Ses** | Android 12+ cihaz içi tanıyıcı, TR / EN-US / EN-GB; destek yoksa ağ motoruna geçilmez |
| **Görünüm** | 8 tema, 8 vurgu seçeneği, tuş yüksekliği/aralığı/köşe/yazı ölçeği |
| **Kurulum** | 3 sekmeli uygulama (Kur · Görünüm · Ayarlar), çekmecesiz tek ekran, JSON ve şifreli yedek/geri yükleme, tuş eşleme |
| **Erişilebilirlik** | TalkBack için sanal tuş düğümleri ve parmakla keşif desteği |

## Ekran görüntüleri

### Çalışma ağacındaki yeni geliştirmeler

- **Geliştirilmiş kelime önerileri:** Türkçe karakter toleransı (`guz → güzel`),
  tek harf hataları/yer değiştirme, önceki kelimeye göre öğrenilmiş bağlam ve
  geçerli kelimeyi önerilerde tutma. Belirsiz düzeltmeler otomatik uygulanmaz.
- **MOD kod düzenleme satırı:** NAV'dan sonraki sayfa. Seçimi altı tür
  parantez/tırnakla sarma, çoğaltma, yorum, girinti, satırı seçme/silme.
  Aynı işlemler Komut → DÜZENLE sekmesinden de erişilebilir.
- **Güvenli satır çoğaltma:** sentetik Home/End seçimi yerine sınırları okunmuş
  mantıksal satır kullanılır; uzun/kısmi satır değiştirilmez. Seçim varsa aynen
  iki kez eklenir; terminal ve parola alanlarında satır işlemleri kapalıdır.
- **NAV araç satırı:** SHELL → CODE → EDIT → NAV → MOD döngüsü. SEL ile ok tuşları
  veya boşluk sürükleme seçimi genişletir; All/Copy/Cut/Paste/Undo/Redo
  editörün sunduğu metin işlemlerini çağırır.
- **Emoji ve kelime silme:** yaygın ZWJ/ten rengi/bayrak/tuş emojileri tek
  Backspace ile silinir; Ctrl/Alt+Backspace sondaki boşluklarla önceki kelimeyi
  siler. Terminalde normal Backspace tuş olayı korunur.
- **Klavyeden açılım seçme:** Komut → AÇILIM ve genel arama, kayıtlı metin
  kısayollarını otomatik genişletme gerektirmeden doğrudan ekler.
- **Android araç çalışma alanı:** Kur → Çevrimdışı araçları aç veya Ayarlar →
  Çevrimdışı araçlar. 40 araç için açık giriş/sonuç, kopyalama ve sonucu yeniden
  işleme; ağır dönüşümler tek arka plan işçisinde yürütülür, pano otomatik okunmaz.
- **Uygulamada makro düzenleyici:** Ayarlar → Makrolar. Oluşturma, yeniden
  adlandırma, çok satırlı düzenleme, arama, adım sayımı ve onaylı silme.
- **Kısayol düzenleme:** kayda dokunarak tetikleyici/açılımı değiştir;
  ad çakışması mevcut kaydı ezmez. Makro/kısayol adları kapasite doluyken de
  yeniden adlandırılabilir.
- **Favori komutlar:** hazır/son kullanılan komuta uzun basarak favorilere ekle;
  FAVORİ sekmesinde uzun basarak kaldır. Favoriler JSON ayar yedeğine dahildir.
- **Pano filtreleri:** aksan farklarını tolere eden arama, yalnız sabitlenenleri
  gösterme ve ayrı sabitleme düğmesi. Gizli mod/parola alanında geçmiş gizlenir.
- **9 ek geliştirici aracı:** parantezli ondalık hesap makinesi, UTF-8/hex,
  onluk/onaltılık/ikilik ve Unix saniye/ISO tarih dönüşümleri.
- **Düzeltmeyi geri al:** otomatik düzeltme veya kısayol açılımından hemen sonra
  sil tuşu özgün kelimeyi geri getirir. Araya tuş/konum değişimi girerse iptal olur.
- E-posta/URL alanlarında düzeltme, kısayol açılımı, çift boşlukla nokta,
  parantez eşleme ve glide devre dışıdır; bu alanlardan kelime öğrenilmez.
- Komut araması araçları ve makroları da bulur; seçilen sonuç kendi işlemini çalıştırır.
- Akıllı girinti `{`, `[` ve `(` sonrasında bir seviye açar; boş çiftin içine
  yeni satır ekler. `:` ile biten satırlarda da girinti artırılır.
- Seçili satırlarda girinti ekleme/kaldırma ve `//` yorumunu açma/kapatma.
- Makrolarda `F1–F12`, `Ins`, `PgUp/PgDn` ve gezinme tuşlarıyla değiştirici kaydı.
- Araç hatalarında seçili metin korunur; parola alanlarında araçlar çalıştırılmaz.

Bu eklemeler tek bir gerçek cihazda (2201116TG, Android 13 / API 33) 23 gerçek IME
kabul testiyle doğrulandı; başka cihaz ve sürümlerde ayrıca denetlenmelidir.
Cihaz testleri kurulu sürümün verisini bozmamak için ayrı paketle
(`dev.hackkeys.audit`) çalıştırılır.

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
→ `app-release.apk` (yayın varlığı; yerel derlemelerden ayrı doğrulanmalıdır).

### APK'yı kendin derle

```bash
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows'ta `./gradlew` yerine `gradlew.bat` kullanın.

> **Sürüm notu:** `v5.3.0` gerçek değiştirici kombinasyonları, geliştirici araç
> satırı, komut paleti araması, makrolar, çevrimdışı araçlar ve pano gizliliği
> ekler. `v5.2.0` imzalı ve küçültülmüş release APK'sını içerir.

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
| Araç satırının ilk tuşu | `SHELL` → `CODE` → `EDIT` → `NAV` → `MOD` → `KEYS` sayfalarını gezer |
| `Ctrl` + `C/V/X/A/Z/Y` | Metin alanında kopyala/yapıştır/kes/tümünü seç/geri al/yinele |
| `Ctrl` + ok | Kelime kelime git (terminalde `Alt` ile aynı) |
| `Ctrl` + `⌫` | Önceki kelimeyi sil |
| Araç satırı `⇥` / `⇤` | Girinti ekle / kaldır |
| `SHELL` sayfası | `Esc`, `Tab`, `Ctrl`, `Alt`, `/ | - _`, oklar |
| `CODE` sayfası | `( ) [ ] { } < > ~ \ |` tek dokunuşta |
| `EDIT` sayfası | `Home/End/PgUp/PgDn/Ins/Del`, `⧉` satırı çoğalt, `//` yorumla, `^C ^D ^Z ^R` |
| `FN` | F1–F12, navigasyon, `^C … ^X`, `⧉ //` ve sembol yedeği |
| `(` `[` `{` `"` | Yanına kapanışı ekler, imleci içine alır; seçim varsa seçimi sarar |
| Boşluk tuşunda kaydır | İmleci harf harf gezdir |
| Boşluğa basılı tut | QWERTY ↔ Türkçe Q düzenini değiştir |
| Sil tuşunu sola kaydır | Son kelimeyi sil |
| Bir tuşu basılı tut | Aksanlı/alternatif karakter popup'ı |
| Boşluğa çift dokun | Nokta ve boşluk (`. `) |
| Öneriye dokun | Öneriyi ve ardından boşluğu yaz |
| `?123` | Tam ASCII sembol katmanı (4 satır) |
| Araç çubuğu | Ayarlar · Pano · Komut · Makrolar · Emoji · Ses · Tek el |
| Durum çipi (`⌃ ⇧ ● REC GİZLİ`) | Açık değiştiricileri ve kaydı gösterir; kayıtta durdurur |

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
- **Sesle yazma** yalnız Android 12+ cihaz içi `SpeechRecognizer` API'sini kullanır.
  Cihaz içi tanıyıcı yoksa işlem başlamaz; genel/ağ tanıyıcısına geri dönüş yoktur.
  Parola alanlarında ve gizli modda ses kapalıdır. HackKeys ses kaydetmez.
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
    I --> MC[Macros]
    I --> TL[Tools]
    T --> W[(hackkeys_words)]
    CB --> CL[(hackkeys_clip)]
    SN --> SP[(hackkeys_snippets)]
    MC --> MP[(hackkeys_macros)]
```

- **Tek `Canvas`**: tuş başına View yok; düz view ağacı, düşük jank.
- **Katman ayrımı**: `Layouts` (saf veri) → `Keys` → `KeyCanvas` (çizim/jest) →
  `HackIme` (giriş) → `TextEngine` (yerel dil motoru).
- **55 Kotlin dosyası**, yaklaşık **11.600 satır** uygulama kodu; 32 birim test
  dosyası (225 test) ve 3 cihaz kabul testi dosyası (24 test).
- Sözlük, bigram, otomatik düzeltme, glide, makrolar ve araçlar tamamen cihazda çalışır.

Ayrıntılar: **[Mimari](docs/MIMARI.md)**.

## Geliştirme

```bash
./gradlew :app:assembleDebug      # APK
./gradlew :app:testDebugUnitTest  # 225 birim testi
./gradlew :app:lintDebug          # Android Lint
```

CI her push'ta debug/release derlemesi, birim testleri ve lint çalıştırır. Kod stili, sürümleme
ve imzalı release adımları: **[Geliştirme](docs/GELISTIRME.md)**.

## Dokümantasyon

| Belge | İçerik |
| --- | --- |
| **[Kurulum](docs/KURULUM.md)** | APK, klavyeyi etkinleştirme, izinler, güncelleme |
| **[Kullanım](docs/KULLANIM.md)** | Katmanlar, jestler, paneller, ayarlar, yedekleme |
| **[Kısayollar](docs/KISAYOLLAR.md)** | Tek sayfalık kısayol kartları: Ctrl/Alt, araç satırı, FN, makro token'ları |
| **[Gizlilik](docs/GIZLILIK.md)** | Veri modeli, izinler, yedekleme, ses tanıma |
| **[Mimari](docs/MIMARI.md)** | Modüller, veri akışı, depolama, performans, erişilebilirlik |
| **[Kod incelemesi](docs/INCELEME.md)** | Güvenlik ve doğruluk iyileştirmeleri, skill araştırması, doğrulama sınırları |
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
network permission. Runtime dependencies: none. minSdk 26, targetSdk 36.

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Enable **HackKeys** under *Settings → System → Languages & input → On-screen
keyboard*, then select it as the default keyboard. See [docs/](docs/README.md)
for the full documentation (Turkish).

</details>
