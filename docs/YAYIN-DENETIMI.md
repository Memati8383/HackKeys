# Yayın denetimi: "hacker klavyesi" olarak çıkış

Bu belge HackKeys'i herkese açık bir **hacker klavyesi** olarak yayımlamadan
önce yapılan ürün, güvenlik, gizlilik ve mağaza hazırlığı denetimini kaydeder.
Her bulgu kaynak dosya/satır veya ölçüm kanıtıyla eşleştirilmiştir. Ölçülmeyen
başlıklar açıkça "ölçülmedi" olarak işaretlidir.

## 1. Özet karar

| Alan | Durum |
| --- | --- |
| Çekirdek yazma/IME davranışı | Güçlü; 208 birim testi ve 23 gerçek cihaz IME testi geçiyor |
| Gizlilik mimarisi | Sektör ortalamasının üzerinde (ağ izni yok, yedek kapalı, cihaz içi ses) |
| Mağaza teknik hazırlığı | `targetSdk 36` ve imzalı AAB tamam; **gizlilik politikası URL'si yok** |
| Ürün olgunluğu | Sözlük ve doğruluk ölçümü yayın için yetersiz |
| Yayına hazır mı? | **Hayır.** Dört engelleyici madde var (bkz. §7) |

En büyük iki risk: (1) ürün iddiası ile sözlük gerçekliği arasındaki fark,
(2) Play'in zorunlu kıldığı gizlilik politikası URL'sinin ve mağaza hesabının
henüz bulunmaması. Güvenlik tarafında kritik bir açık bulunmadı.

## 2. Ürün: hacker klavyesi olarak ne vaat ediyor?

### Güçlü farklılaştırıcılar

- **Terminal katmanı:** `Esc`, `Tab`, `Ctrl`, `Alt`, ok tuşları, `| / - _`,
  gerçek değiştirici kombinasyonları (`Ctrl`+ok, `Ctrl`+`Backspace`).
- **FN katmanı:** F1–F12, Home/End/PgUp/PgDn, Ins/Del, hazır `^C ^D ^Z ^L`.
- **Komut paneli:** 8 kategori (Termux, Bash, Git, Python, JS, SSH, SQL, Docker)
  içinde hazır komutlar; seçim yoksa panoyu girdi olarak kullanır.
- **Makrolar:** ham tuş kaydı; F1–F12 ve gezinme tuşları dahil. Makro listesindeki
  `☆` ile en fazla 6 makro klavyenin **KEYS** sayfasına tuş olarak sabitlenir.
- **Tam düzen:** sayı satırı ve ayrı ok kümesi; terminal uygulamalarında kendiliğinden
  açılır, ayardan `AÇIK`/`KAPALI` yapılabilir.
- **Sağ taraf değiştiricileri:** FN katmanındaki `⌃R`/`⌥R` gerçek
  `META_CTRL_RIGHT_ON` / `META_ALT_RIGHT_ON` bitlerini gönderir.
- **Türkçe Q + QWERTY**, TR/EN arayüz, 8 tema, tek el modu, 200+ emoji.
- **Tamamen çevrimdışı**, sıfır çalışma zamanı bağımlılığı, ~0,22 MB release APK.

Bu kombinasyon, piyasadaki "Hacker's Keyboard" (2010'lar) ve Termux eklentisi
klavyelerine göre modern bir arayüz + Türkçe desteği + çevrimdışı araçlar
sunuyor. Konumlandırma doğru: "terminal/SSH/geliştirici klavyesi".

### İncelemedeki dört boşluk (kapatıldı)

| Boşluk | Kapanış | Kanıt |
| --- | --- | --- |
| Yalnızca sahte editörde test | Gerçek **Termux 0.118.1** ile uçtan uca test | `TerminalAppTest`: yazma, `Ctrl+C` kesintisi ve sol ok ile imleç içine ekleme dosya işaretleriyle doğrulandı |
| 4 satırlık düzen, ok kümesi yok | Tam düzen: sayı satırı + harflerin altında ok kümesi | `LayoutsTest` (satır sayısı, ok tuşları, `?123` sayı satırı) + Termux testi tam düzen açıkken geçiyor |
| Yalnızca sol değiştiriciler | FN katmanında sağ `Ctrl`/`Alt` | `ModifierStateTest` bitleri, `test15RightControlReportsTheRightSide` cihazda iletilen `metaState`'i doğruluyor |
| Makrolar yalnızca panelde | Makroyu klavyeye tuş olarak sabitleme (en fazla 6) | `PinnedKeysTest`, `LayoutsTest`, `PreferenceRulesTest` + `test14PinnedMacroPlaysFromKeyboard` cihazda `KEYS` sayfasından makroyu oynatıyor |

### Zayıf noktalar (yayın öncesi kapatılmalı)

| Bulgu | Kanıt | Etki |
| --- | --- | --- |
| Sözlük çok küçük | `core/Data.kt`: ~559 TR + ~543 EN kök kelime | Öneri/düzeltme çoğu kelimeyi tanımaz; glide neredeyse işe yaramaz |
| Doğruluk ölçülmedi | `golden_set.tsv` ve ölçüm betiği yok | Mağaza metnindeki "öneri/otomatik düzeltme" iddiası kanıtsız |
| Türkçe morfoloji sınırlı | `TurkishMorphology.recognizes` yalnızca ek kalıpları | Yeni türetilmiş kelimelerde yanlış "bilinmiyor" |
| Gecikme/bellek/ pil ölçülmedi | Yalnızca tek seferlik soğuk açılış 637 ms, PSS ~34,7 MB | Regresyon ve cihaz çeşitliliği bilinmiyor |
| Tek cihazda test | 2201116TG, Android 13 (API 33) | Başka OEM/sürümlerde klavye/IME davranışı doğrulanmadı |

## 3. Güvenlik ve gizlilik: kanıtlı durum

| Kontrol | Durum | Kanıt |
| --- | --- | --- |
| `INTERNET` izni | Yok | `AndroidManifest.xml` yalnızca `RECORD_AUDIO`, `VIBRATE` |
| Ağ istemcisi / WebView / dinamik kod | Yok | `app/src` taraması; `DexClassLoader`, `Runtime.exec` yok |
| Otomatik yedek / cihaz transferi | Kapalı | `allowBackup=false`, `dataExtractionRules` tüm alanları hariç tutar |
| Cleartext trafik | Kapalı | `usesCleartextTraffic=false` |
| Ses tanıma | Yalnızca cihaz içi | `createOnDeviceSpeechRecognizer`, motor yoksa ağa düşmez |
| Parola alanları | Öneri/düzeltme/öğrenme/pano kapalı | `InputRules.isPasswordType` üç metin + sayı parola varyantı |
| Pano hassas içerik | `IS_SENSITIVE` atlanır, parola alanında kayıt yok | `HackIme.clipListener` |
| Dışa açık bileşenler | Yalnızca launcher + IME servisi (`BIND_INPUT_METHOD`) | Manifest |
| Sırlar | Depoda anahtar/API anahtarı yok | `signing/` ve `keystore.properties` git-ignored |
| İmza | 4096-bit RSA, SHA384withRSA, 2054'e kadar geçerli | `keytool -list -v` |
| Release imzası | V2 imzalı, debug değil | `apksigner verify` |

### Kalan gizlilik riskleri (engelleyici değil, ama bilinmeli)

1. **Pano geçmişi varsayılan açık.** `Prefs.clipHistory` varsayılanı `true`.
   Parola yöneticileri `IS_SENSITIVE` işaretlerse atlanır, ama işaretlemeyen
   uygulamalardan kopyalanan metin (ör. 2FA kodu) `hackkeys_clip` içinde düz
   metin kalır. Öneri: ilk açılışta isteğe bağlı hâle getirmek.
2. **Tüm yerel depolar düz metin.** Öğrenilen kelimeler, pano, kısayol, makro
   `SharedPreferences` içinde şifresiz. Cihaz şifreliyse Android FBE korur;
   root'lu cihazda açıktır. `docs/GIZLILIK.md` bunu zaten yazıyor.
3. **JSON yedeği şifresiz** ve pano geçmişini içerir; kullanıcı bulut sağlayıcı
   seçebilir. Yedek ekranı bunu uyarıyor; yine de "pano geçmişini temizle"
   önerisi eklenebilir.
4. **Araçlar seçim yoksa panoyu okur** (`HackIme.kt` `clipboardText()`).
   Kullanıcı tetiklediğinde olur, otomatik değil; belgeye açıkça yazılmalı.
5. **`dev.hackkeys` paket adı** bir alan adına ait değil. İlk yüklemeden sonra
   değiştirilemez; marka için sahiplenilen bir alan adı tercih edilmeli.

## 4. Mağaza (Play) hazırlığı

| Madde | Durum | Not |
| --- | --- | --- |
| `targetSdk` | **36** (güncellendi) | Ağustos 2026'dan beri yeni uygulamalar için zorunlu |
| `compileSdk` | 36 | AGP 8.7.2 ile uyarı veriyor ama derleme/testler geçiyor |
| İmzalı AAB | Üretildi | `app/build/outputs/bundle/release/app-release.aab`, jar doğrulandı |
| İmzalı APK | Üretildi | V2 imzalı, `RECORD_AUDIO` + `VIBRATE` |
| Uygulama kimliği | `dev.hackkeys` | Yayından sonra değiştirilemez |
| Simge 512×512 | Var | `docs/screenshots/play/icon-512.png` |
| Öne çıkan görsel 1024×500 | Var | `feature-1024x500.png` |
| Telefon ekran görüntüleri | 7 adet | 976×1949 ve 900×703; Play oranlarına uygun |
| Mağaza metinleri | Var | `docs/MAGAZA.md`; ses iddiası cihaz içi olarak düzeltildi |
| Data safety formu | Hazır | "Veri toplamıyor"; ağ izni yokluğuyla tutarlı |
| İçerik derecelendirmesi | Hazır | Herkes (3+) |
| **Gizlilik politikası URL'si** | **YOK** | Play zorunlu tutuyor; barındırılmış bir URL gerekli |
| Play geliştirici hesabı | Yok | 25 USD + kimlik doğrulama |
| Play App Signing | Önerilir | Yükleme anahtarı ayrı tutulmalı |
| Mağaza sürümü | `5.3.0` / `530` | Etiket `v5.3.0` henüz atılmadı |
| Sürüm notları | Güncellendi | `docs/MAGAZA.md` §6 v5.3.0 |

## 5. Derleme ve sürüm durumu

- `:app:assembleDebug`, `:app:assembleRelease`, `:app:bundleRelease`,
  `:app:assembleDebugAndroidTest` başarılı.
- JVM: **208 test, 0 hata**; lint **0 hata / 14 uyarı**.
- Cihaz (2201116TG, Android 13 / API 33, `dev.hackkeys.audit`): **23/23 gerçek IME
  testi geçti**; timeout yok, her test ayrı süreçte, orijinal IME geri yüklendi.
- Release APK 226.889 bayt; AAB 424.659 bayt; ikisi de aynı 4096-bit RSA
  anahtarıyla imzalı (SHA-256 `8d5e6d842008ce1b730ec909b90dd7e26ee5c5f46f0a71fe2b02a95bd60cdb70`).
- Soğuk açılış ve PSS ölçümleri 13 Aralık'taki tek seferlik ölçümdür (637 ms,
  ~34,7 MB) ve bu sürümde yenilenmedi.
- Kalan lint uyarıları: `ObsoleteSdkInt`, `VectorPath`, `ViewConstructor` ×3,
  `ClickableViewAccessibility` ×2 (ikisi de yanlış pozitif: `KeyCanvas`
  tam erişilebilirlik düğümü sağlıyor, `pressFeedback` tıklamayı engellemiyor),
  `SetTextI18n` (uygulama metinleri kaynak yerine kod içi TR/EN çiftinden geliyor).

## 6. Belge tutarlılığı

Bu denetimde düzeltilenler:

- `docs/MAGAZA.md`: sesle yazma "cihaz içi, ağ yedeği yok" olarak düzeltildi;
  sürüm notları ve kontrol listesi v5.3.0'a çekildi; APK boyutu güncellendi.
- `README.md`: 16 → 208 test, 24 → 51 Kotlin dosyası, cihaz kabul durumu, tam
  düzen / sağ değiştirici / sabitlenmiş makro tuşları.
- `docs/MIMARI.md`, `docs/GELISTIRME.md`: sürüm, test sayıları, yeni çekirdek
  dosyaları ve yan yana paketle cihaz testi akışı güncellendi.
- `docs/KULLANIM.md`, `docs/KISAYOLLAR.md`: tam düzen, `KEYS` sayfası ve sağ
  `Ctrl`/`Alt` anlatımı eklendi.
- `docs/GIZLILIK.md`: araçların seçim yokken panoyu okuduğu notu eklendi.

Açık kalan: `ROADMAP.md` tarihsel v5.2 belgesi olarak duruyor; içindeki
"ses buluta gidebilir" cümlesi güncel kodla çelişiyor ama belge arşiv niteliğinde.

## 7. Engelleyiciler ve önceliklendirilmiş eylemler

### P0 — yayından önce zorunlu

1. **Gizlilik politikası URL'si** yayımla (GitHub Pages veya benzeri) ve Play
   Console'a gir. Metin `docs/GIZLILIK.md`'den türetilebilir.
2. **Sözlüğü büyüt**: dil başına ~10.000 kelime + lisans/atıf kaydı. Aksi hâlde
   mağaza açıklamasındaki öneri/düzeltme iddiası yanıltıcı olur.
3. **Doğruluk ölçümü**: 300 satırlık `golden_set.tsv` ve koşucu; öneri ilk-1 /
   düzeltme kesinliği raporla. Sayı yayınlanmadan "akıllı" iddiası kullanılmasın.
4. **`v5.3.0` etiketi + imzalı APK/AAB** GitHub Releases'e yükle; AAB'yi Play'e
   yükle ve kapalı testi başlat.

### P1 — yayın kalitesi

5. Pano geçmişini ilk açılışta isteğe bağlı yap (varsayılan kapalı) veya
   "parola/2FA kopyaladıysan temizle" akışını panele ekle.
6. Öğrenilen veriler ve pano için şifreli depolama (AndroidX olmadan
   `EncryptedFile` yerine PBKDF2 + AES-GCM yardımcı sınıfı) veya en azından
   yedek/geri yükleme akışında şifreleme seçeneği.
7. En az iki farklı üreticide (Samsung, Pixel) kurulum + IME testi; Xiaomi
   dışındaki OEM'lerde `adjustResize` ve kenar boşlukları doğrulanmalı.
8. `targetSdk 36` davranışları: kenardan kenara zorunluluğu ve geri tuşu
   öngörüsü **API 36 donanımında doğrulanmadı**; mevcut cihaz API 33. Bu
   davranışlar farklı ekran oranlarında da test edilmeli.
9. AGP'yi 8.9+ sürümüne yükseltip `compileSdk 36` uyarısını kaldır.

### P2 — cila

10. Kalan 14 lint uyarısını gerekçeli bastır veya düzelt.
11. Gecikme/bellek/pil ölçümlerini tekrarlanabilir betiğe bağla (`gfxinfo`,
    `meminfo`, `batterystats`).
12. Mağaza ekran görüntülerini 1080×1920 tabanına yükselt (şu an 900–976 px).

## 8. Kanıtlanan / kanıtlanmayan

**Kanıtlandı:** ağ izni yokluğu, yedek kapalılığı, parola alanı izolasyonu,
cihaz içi ses, imzalı AAB/APK, `targetSdk 36`, 208 JVM testi, lint 0 hata,
23 gerçek cihaz IME testi (Termux dahil), tek cihazda açılış süresi ve bellek.

**Kanıtlanmadı:** öneri/düzeltme doğruluk oranı, 10.000 kelimelik sözlük,
cihaz çeşitliliği, pil tüketimi, 10 dakikalık oturum gecikmesi, şifreli yerel
depolama, %80 test kapsamı, mağaza hesabı ve gizlilik politikası URL'si.
