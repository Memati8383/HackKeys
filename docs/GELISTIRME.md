# Geliştirme

Bu belge HackKeys'i yerelde derlemeyi, test etmeyi ve yayınlamayı anlatır.

## Gereksinimler

- **JDK 17** (Temurin önerilir)
- **Android SDK 35** + `platform-tools` + `build-tools`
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

- 12 birim testi: `Keys` ve `Layouts` için saf Kotlin kontrolleri.
- Test sonuçları: `app/build/test-results/testDebugUnitTest/`
- Lint raporu: `app/build/reports/lint-results-debug.html`
- Lint ayrı bir Gradle görevidir; hata bulursa komut başarısız olur. CI'da da
  ayrı adım olarak çalışır.

Yalnızca belirli bir test:

```bash
./gradlew :app:testDebugUnitTest --tests "dev.hackkeys.ime.LayoutsTest"
```

## CI

`.github/workflows/android.yml` her `main` push'unda, `v*` etiketinde ve pull
request'te şunları çalıştırır:

1. JDK 17 kurulumu
2. Gradle önbelleği
3. `:app:assembleDebug`
4. `:app:testDebugUnitTest`
5. `:app:lintDebug`
6. Debug APK'yı artifact olarak yükleme

Durum rozeti README'de görünür.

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
versionCode = 500
versionName = "5.0.0"
```

- `versionCode` her yayında artmalıdır.
- `versionName` semantik sürüm: `MAJOR.MINOR.PATCH`.
- Klavye içi **Sistem** paneli ve kurulum uygulaması sürümü
  `BuildConfig.VERSION_NAME` üzerinden okur; ayrıca güncellemeyin.

Etiket:

```bash
git tag -a v5.0.0 -m "HackKeys 5.0.0"
git push origin v5.0.0
```

## Release derlemesi

Şu anda release imzalama yapılandırması yoktur; `bundleRelease` imzasız üretir.
Mağaza için:

1. Anahtar oluşturun:

   ```bash
   keytool -genkeypair -v -keystore hackkeys-release.jks \
     -alias hackkeys -keyalg RSA -keysize 4096 -validity 10000
   ```

2. `~/.gradle/gradle.properties` (veya ortam değişkenleri) içine koyun:

   ```properties
   HACKKEYS_STORE_FILE=/absolute/path/hackkeys-release.jks
   HACKKEYS_STORE_PASSWORD=…
   HACKKEYS_KEY_ALIAS=hackkeys
   HACKKEYS_KEY_PASSWORD=…
   ```

3. `app/build.gradle.kts` içine `signingConfigs` ve `buildTypes.release` ekleyin.
   Anahtarı **asla** depoya commit etmeyin.

4. Derleyin:

   ```bash
   ./gradlew :app:bundleRelease
   ```

   Çıktı: `app/build/outputs/bundle/release/app-release.aab`

5. APK dağıtacaksanız:

   ```bash
   ./gradlew :app:assembleRelease
   ```

Release için küçültme (`isMinifyEnabled`) şu an kapalıdır. R8 açmadan önce
reflection kullanılmadığını doğrulayın; proguard kuralları buna göre eklenir.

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

Log:

```bash
adb logcat -s AndroidRuntime:E
```

## Sürüm kontrolü kuralları

- `README.md`, `docs/` ve ekran görüntüleri dışarıda üretilir; kod
  değişiklikleriyle aynı commit'e karıştırılmaz.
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
