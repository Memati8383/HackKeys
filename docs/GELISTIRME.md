# Geliştirme

Bu belge HackKeys'i yerelde derlemeyi, test etmeyi ve yayınlamayı anlatır.

## Gereksinimler

- **JDK 17** (Temurin önerilir)
- **Android SDK 36** + `platform-tools` + `build-tools`
- **Git**
- Windows, macOS veya Linux

`ANDROID_HOME` (veya `local.properties` içinde `sdk.dir`) tanımlı olmalıdır.

## Depoyu al

```bash
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
```

## Derleme

```bash
./gradlew :app:assembleDebug
```

Windows PowerShell:

```powershell
cmd /c "gradlew.bat :app:assembleDebug --console=plain"
```

Çıktı: `app/build/outputs/apk/debug/app-debug.apk`

Kurulum:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Klavyeyi etkinleştirme adımları: [Kurulum](KURULUM.md).

## Testler

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

- 208 birim testi: `Keys`, `Layouts`, `InputRules`, dil motoru, yedekleme,
  pano ve düzeltme kuralları için saf Kotlin kontrolleri. Cihaz senaryoları
  `app/src/androidTest` altındadır (23 test, ayrı paketle koşar).
- Test sonuçları: `app/build/test-results/testDebugUnitTest/`
- Lint raporu: `app/build/reports/lint-results-debug.html`
- Lint ayrı bir Gradle görevidir; hata bulursa komut başarısız olur. CI'da da
  ayrı adım olarak çalışır.

Yalnızca belirli bir test:

```bash
./gradlew :app:testDebugUnitTest --tests "dev.hackkeys.ime.LayoutsTest"
```

## CI

`.github/workflows/android.yml` her `main` push'unda ve pull request'te şunları
çalıştırır:

1. JDK 17 kurulumu
2. Gradle önbelleği
3. `:app:assembleDebug`
4. `:app:assembleRelease` (imza anahtarı yoksa imzasız)
5. `:app:testDebugUnitTest`
6. `:app:lintDebug`
7. Debug ve release APK'larını artifact olarak yükleme

Durum rozeti README'de görünür.

Etiket (`v*`) push'u ayrı bir koşu başlatmaz; `concurrency` ayarı aynı dal için
eski koşuları iptal eder. Release dosyaları yerelde derlenip `gh release` ile
yüklenir.

## GitHub deposu ayarları

Bu ayarlar sürüm kontrolünde tutulmaz, GitHub arayüzünden veya `gh` ile yönetilir.

| Ayar | Değer |
| --- | --- |
| Açıklama | `Terminal, SSH ve kod yazımı için geliştirici odaklı, tamamen çevrimdışı Android klavyesi. Kotlin, sıfır bağımlılık, ağ izni yok.` |
| Web sitesi | `https://github.com/Memati8383/HackKeys/releases/latest` |
| Etiketler | `android`, `android-keyboard`, `developer-tools`, `foss`, `ime`, `input-method`, `keyboard`, `kotlin`, `kotlin-android`, `offline`, `privacy`, `ssh`, `terminal`, `zero-dependencies` |
| Wiki | Kapalı (belgeler depoda) |
| PR birleştirmede dal silme | Açık |
| Sosyal önizleme | `docs/screenshots/social-preview.png` (1280×640) |

Sosyal önizleme **Settings → General → Social preview** bölümünden yüklenir;
GitHub API'si bu alanı desteklemez.

Aynı ayarları komut satırından uygulamak için:

```bash
gh repo edit Memati8383/HackKeys \
  --description "Terminal, SSH ve kod yazımı için geliştirici odaklı, tamamen çevrimdışı Android klavyesi. Kotlin, sıfır bağımlılık, ağ izni yok." \
  --homepage https://github.com/Memati8383/HackKeys/releases/latest \
  --add-topic android,android-keyboard,developer-tools,foss,ime,input-method,keyboard,kotlin,kotlin-android,offline,privacy,ssh,terminal,zero-dependencies \
  --enable-wiki=false --delete-branch-on-merge
```

## Kod stili

- Kotlin resmi stil (`kotlin.code.style=official`).
- 4 boşluk girinti; satırlar mümkün olduğunca 100–120 karakter.
- **AndroidX kullanılmaz.** `android.useAndroidX=false`. Yeni bir bağımlılık
  eklemeden önce framework API'siyle çözülebiliyor mu kontrol edin.
- **Ağ izni eklenmez.** `INTERNET` ekleyen bir değişiklik kabul edilmez.
- Saf katmanlar (`Keys`, `Layouts`) Android view/Context'e bağımlı kalmamalıdır;
  bu, testlerin emülatörsüz çalışmasını sağlar.
- Arayüz metinleri klavye içinde `s(tr, en)` ile çift dilli yazılır.
- Yeni ayar eklerken `Prefs` alanı + klavye paneli satırı + (gerekirse) kurulum
  uygulaması anahtarı birlikte güncellenir.

## Sürümleme

Sürüm tek yerde: `app/build.gradle.kts`

```kotlin
versionCode = 530
versionName = "5.3.0"
```

- `versionCode` her yayında artmalıdır.
- `versionName` semantik sürüm: `MAJOR.MINOR.PATCH`.
- Klavye içi **Sistem** paneli ve kurulum uygulaması sürümü
  `BuildConfig.VERSION_NAME` üzerinden okur; ayrıca güncellemeyin.

Etiket:

```bash
git tag -a vX.Y.Z -m "HackKeys X.Y.Z"
git push origin vX.Y.Z
```

## Release derlemesi

Release derlemesi R8 ile küçültülür (`isMinifyEnabled` + `isShrinkResources`).
İmza isteğe bağlıdır: depo kökünde `keystore.properties` varsa release imzalanır,
yoksa `app-release-unsigned.apk` üretilir.

1. Anahtar oluşturun (`signing/` klasörü `.gitignore` kapsamındadır):

   ```bash
   keytool -genkeypair -v -keystore signing/hackkeys-release.jks \
     -alias hackkeys -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Depo köküne `keystore.properties` ekleyin (`.gitignore`'dadır):

   ```properties
   storeFile=signing/hackkeys-release.jks
   storePassword=…
   keyAlias=hackkeys
   keyPassword=…
   ```

   `storeFile` depo köküne göre çözülür; mutlak yol da kullanılabilir.

3. Derleyin:

   ```bash
   ./gradlew :app:assembleRelease
   ```

   Çıktı: `app/build/outputs/apk/release/app-release.apk` (imzalı) veya
   `app-release-unsigned.apk` (anahtar yoksa).

4. Play Store için AAB:

   ```bash
   ./gradlew :app:bundleRelease
   ```

   Çıktı: `app/build/outputs/bundle/release/app-release.aab`

Anahtarı ve `keystore.properties` dosyasını **asla** depoya commit etmeyin.
Anahtarı kaybetmek, yayındaki uygulamaya güncelleme gönderememek demektir; iki
dosyayı da ayrı bir yere yedekleyin. CI'da anahtar bulunmadığı için orada
üretilen release APK imzasızdır.

Mağaza metinleri, Data safety yanıtları ve görsel varlıklar:
**[Mağaza bilgileri](MAGAZA.md)**.

## Cihazda hızlı döngü

```bash
./gradlew :app:assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n dev.hackkeys/.MainActivity
```

Klavyeyi zorla seçmek:

```bash
adb shell ime enable dev.hackkeys/.ime.HackIme
adb shell ime set dev.hackkeys/.ime.HackIme
```

### Cihaz testleri (yan yana paket)

Kurulu bir sürümün imzasını ve verisini bozmadan test etmek için ayrı uygulama
kimliğiyle derleyin:

```bash
./gradlew "-PhackkeysAppId=dev.hackkeys.audit" :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
```

Tek seferlik çalıştırma:

```bash
adb shell ime set dev.hackkeys.audit/dev.hackkeys.ime.HackIme
adb shell am instrument -w -r \
  -e class dev.hackkeys.DeviceKeyboardTest#test01RealTouchTypingAndBackspace \
  dev.hackkeys.audit.test/android.test.InstrumentationTestRunner
```

Tümü (her test ayrı süreçte, zaman aşımında `force-stop`, sonunda özgün IME geri):

```bash
powershell -ExecutionPolicy Bypass -File tools/resume-device-tests.ps1 -All \
  -Package dev.hackkeys.audit -TimeoutSeconds 180
```

Notlar:

- Ekran uykuya dalarsa IME hiç açılmaz; betik her testten önce ekranı uyandırır
  ve kilit ekranını kapatır.
- `TerminalAppTest` gerçek **Termux 0.118.1** ile çalışır. Termux kurulu değilse
  test açıkça başarısız olur; sahte bir editörle değiştirilmez.
- Termux'un `PATH`'i yalnızca kendi önekini içerir; sistem araçları
  `/system/bin/...` ile çağrılır. Test, dosya işaretleriyle sonucu doğrular.
- Testler uygulamayı kaldırmaz ve verisini temizlemez.

Log:

```bash
adb logcat -s AndroidRuntime:E
```

## Sürüm kontrolü kuralları

- `README.md` ve `docs/` kodla birlikte sürümlenir; davranış değişikliğinde aynı
  pull request'te güncellenir.
- Büyük tanıtım görselleri (demo, ekran görüntüleri) ayrı bir commit'te eklenir.
- Commit mesajları Türkçedir ve kısa bir başlık + maddeler içerir.
- `LICENSE` ve `ROADMAP.md` depoda izlenir.
- `local.properties`, `.jks`, `*.apk` ve `build/` commit edilmez.

## Katkı

1. Konuyu bir issue'da açıklayın.
2. Küçük, tek amaçlı bir dal açın.
3. `assembleDebug`, `testDebugUnitTest` ve `lintDebug` çalıştırın.
4. Davranış değişikliği varsa `docs/` belgesini güncelleyin.
5. Türkçe commit mesajıyla pull request açın.

## Sorun giderme

| Sorun | Çözüm |
| --- | --- |
| `SDK location not found` | `local.properties` içine `sdk.dir=…` ekleyin |
| `Unsupported class file major version` | JDK 17 kullanın |
| Gradle indirme hatası | Ağ/proxy; `--offline` önbellek deneyin |
| Lint `NewApi` hatası | API 26 koşulu ekleyin veya özniteliği kaldırın |
| Testler `NoClassDefFoundError` | `testImplementation("junit:junit:4.13.2")` var mı kontrol edin |
| CI "429 Too Many Requests" | Maven Central kotası; işi yeniden çalıştırın |
