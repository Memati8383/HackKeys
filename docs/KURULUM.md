# Kurulum

HackKeys, Android 8.0 (API 26) ve üzeri sürümlerde çalışır. Google Play
Hizmetleri'ne veya herhangi bir hesaba ihtiyaç duymaz.

## 1. APK'yı edin

### Hazır APK (en kolay)

[Releases](https://github.com/Memati8383/HackKeys/releases/latest) sayfasından
`app-release.apk` dosyasını indirin. Bu paket imzalıdır, R8 ile küçültülmüştür
ve 226.889 bayttır (yaklaşık 0,22 MB). Boyut derlemeye göre birkaç KB değişebilir.

### Kaynaktan derleme

Gereksinimler:

- JDK 17
- Android SDK 36 (build-tools ve platform-tools)
- Git

```bash
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
./gradlew :app:assembleDebug
```

Windows PowerShell'de:

```powershell
git clone https://github.com/Memati8383/HackKeys.git
cd HackKeys
cmd /c "gradlew.bat :app:assembleDebug --console=plain"
```

APK yolu: `app/build/outputs/apk/debug/app-debug.apk`

### Cihaza kur

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

veya APK'yı telefona kopyalayıp dosya yöneticisinden açın. Android,
"bilinmeyen kaynaklardan uygulama yükleme" iznini isteyebilir.

## 2. Klavyeyi etkinleştir

Menü adları üreticiye göre değişir; genel yol:

1. **Ayarlar → Sistem → Diller ve giriş → Sanal klavye → Klavyeleri yönet**
2. Listede **HackKeys**'i aç.
3. **Varsayılan klavye → HackKeys** seç.

Bazı cihazlarda kısayol:

- Samsung: **Ayarlar → Genel yönetim → Dil ve giriş → Ekran klavyesi**
- Xiaomi/Redmi: **Ayarlar → Ek ayarlar → Diller ve giriş → Klavye**
- Stok Android: **Ayarlar → Sistem → Diller ve giriş → Klavyeler**

Klavye açıkken ekranın altındaki klavye simgesine dokunarak da klavye
seçicisini açabilirsiniz.

## 3. İlk açılış

Uygulamayı açınca **KUR** sekmesi gelir:

1. Üstteki **kurulum durumu** kartı ilerlemeyi halka olarak gösterir (`1/2`,
   `2/2`); düğmesi sıradaki adımı açar: etkinleştir → seç → deneme alanı.
2. **ADIMLAR** kartı iki zorunlu adımı ve isteğe bağlı mikrofon iznini listeler:
   klavyeyi etkinleştir, HackKeys'i seç, mikrofon izni (isteğe bağlı).
   Her adımın düğmesi doğru sistem ekranını açar.
3. **DENEME ALANI**'na dokunun; HackKeys açılır. Sağ üstteki durum satırı
   **HAZIR** ya da **KURULUM** yazar.
4. Mikrofon izni **isteğe bağlıdır**. Vermeden de yazma, öneri, pano, komut ve
   emoji panelleri çalışır.

## 4. Mikrofon izni (isteğe bağlı)

Sesle yazma için **RECORD_AUDIO** izni gerekir. İzin vermek için:

- Klavye araç çubuğundan **Ses** panelini açın ve **DİNLE**'ye basın; uygulama
  izin isteğini gösterir, veya
- **KUR** sekmesindeki **ADIMLAR** kartının 3. adımındaki **İZİN**
  düğmesine dokunun.

Ses tanıma, cihazdaki sistem motorunu kullanır. Ayrıntılar ve gizlilik notları
için [Gizlilik](GIZLILIK.md) belgesine bakın.

## 5. Güncelleme

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

`-r` mevcut ayarları, öğrenilen kelimeleri, panoyu ve kısayolları korur.
Kaldırıp yeniden kurmak tüm verileri siler; önce JSON yedeği alın
([Kullanım → Yedekleme](KULLANIM.md#yedekleme-ve-geri-yükleme)).

## Sorun giderme

| Belirti | Çözüm |
| --- | --- |
| HackKeys klavye listesinde yok | Uygulamayı bir kez açın, cihazı yeniden başlatın, tekrar etkinleştirin |
| Klavye seçilmiyor | Başka bir klavyeyi varsayılan yapıp HackKeys'i yeniden seçin |
| Ses paneli "Mikrofon izni yok" diyor | Sistem ayarlarından HackKeys'e mikrofon izni verin |
| Ses tanıma "motor yok" diyor | Cihazda sistem konuşma tanıma hizmeti kurulu değil |
| Güncelleme sonrası ayarlar eski | `adb install -r` kullanın; kaldırma verileri siler |
| Klavye çok küçük/büyük | Klavye içi **Ayarlar → Tuşlar → Tuş yüksekliği** |

Daha fazlası: [SSS](SSS.md).
