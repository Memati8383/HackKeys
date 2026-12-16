# Gizlilik ve güvenlik

HackKeys'in temel kuralı: **klavye çekirdeği ağa çıkmaz.** Bu belge neyin nerede
tutulduğunu, neyin dışarı gidebileceğini ve bunu nasıl doğrulayabileceğinizi
anlatır.

## Tek cümlede veri modeli

| Veri | Nerede? | Ağa çıkar mı? | Not |
| --- | --- | --- | --- |
| Ayarlar (tema, düzen, ölçüler…) | `hackkeys_v5` SharedPreferences | Hayır | Düz metin |
| Öğrenilen kelimeler + bigramlar | `hackkeys_words` | Hayır | En fazla 2.500 + 2.500 kayıt |
| Pano geçmişi + sabitler | `hackkeys_clip` | Hayır | Varsayılan 40, kod sınırı 100 |
| Kısayollar (snippet) | `hackkeys_snippets` | Hayır | Tetikleyici → genişleme |
| JSON yedeği | Senin seçtiğin belge sağlayıcısı | Sağlayıcıya bağlı | Şifrelenmez; bulut sağlayıcısı seçebilirsin |
| Ses girdisi | Cihaz içi konuşma tanıma motoru | Ağ motoruna geri dönüş yok | Android 12+ ve cihaz içi destek gerekir |

Hiçbir veri HackKeys sunucusuna gitmez; böyle bir sunucu yoktur.

## İzinler

Manifestte yalnızca iki izin vardır:

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.VIBRATE" />
```

- **`INTERNET` yoktur.** Klavye ağ isteği yapamaz; güncelleme denetimi, telemetri
  veya reklam SDK'sı da yoktur.
- **`RECORD_AUDIO`** yalnızca ses panelinde **DİNLE**'ye bastığında kullanılır.
  Panel açılırken kendiliğinden dinlemez. İzin vermezseniz klavyenin diğer tüm
  özellikleri çalışır.
- **`VIBRATE`** dokunsal geri bildirim içindir; kapatılabilir.

Doğrulamak için:

```bash
aapt dump permissions app/build/outputs/apk/debug/app-debug.apk
```

Beklenen çıktı yalnızca `RECORD_AUDIO` ve `VIBRATE` olmalıdır.

## Yedekleme ve veri çıkışı

Android'in otomatik yedeği kapatılmıştır:

```xml
<application
    android:allowBackup="false"
    android:fullBackupContent="false"
    android:dataExtractionRules="@xml/data_extraction_rules" ...>
```

`data_extraction_rules.xml`, bulut yedeği ve cihaz transferinde `sharedpref`,
`database`, `file` ve `external` alanlarının tamamını hariç tutar. Böylece pano,
öğrenilen kelimeler ve kısayollar Google hesabına veya yeni telefona sessizce
taşınmaz.

`usesCleartextTraffic="false"` da savunma katmanı olarak açıktır: ileride bir
bağımlılık eklenirse HTTP trafiği varsayılan olarak reddedilir.

## Pano koruması

Pano geçmişi varsayılan olarak açıktır ama üç koruma uygular:

1. **Parola alanları atlanır.** `InputType.TYPE_TEXT_VARIATION_PASSWORD`,
   `VISIBLE_PASSWORD`, `WEB_PASSWORD` ve `NUMBER_PASSWORD` tespit edilirse
   kopyalanan içerik arşivlenmez.
2. **`IS_SENSITIVE` işaretli içerik atlanır** (`ClipDescription` üzerinden).
   Android 13+ ve parola yöneticileri bu bayrağı kullanır.
3. **Görseller ve aşırı uzun metinler atlanır.** 8.000 karakterden uzun içerik
   ve `image/*` MIME türü kaydedilmez.

Ayrıca **Sistem → Pano geçmişi** anahtarıyla kayıt tamamen kapatılabilir. Kapalıyken
pano paneli bunu açıkça söyler; yeni kopyalanan metinler arşivlenmez.

> Pano geçmişi düz `SharedPreferences` dosyasındadır (AndroidX olmadığı için
> `EncryptedSharedPreferences` kullanılmıyor). Ortak kullanılan cihazlarda
> kapatmanız önerilir.
>
> Araçlar (ör. base64, hash, JSON biçimlendirme) seçili metin yokken **sen
> çalıştırdığında** girdi olarak panoyu okur; HackKeys panoyu kendiliğinden
> okumaz veya arka planda izlemez. Panoyu hemen temizlemek için
> **Sistem → Panoyu temizle** kullanılabilir.

## Yazım motoru izolasyonu

Parola alanları yalnızca panoda değil, yazım motorunda da izole edilir:

- `InputType` varyantları (`PASSWORD`, `VISIBLE_PASSWORD`, `WEB_PASSWORD`) ve
  sayısal `NUMBER_PASSWORD` alanları tespit edilir.
- Öneri çubuğu, otomatik düzeltme, kısayol genişletme, sözlük öğrenmesi ve
  kaydırarak yazma kapatılır.
- `IME_FLAG_NO_PERSONALIZED_LEARNING` bayrağına uyulur.
- Bu kurallar `core/InputRules.kt` içinde saf fonksiyonlardır ve birim testleriyle
  doğrulanır.

## Sesle yazma

Ses tanıma yalnız **cihaz içi `SpeechRecognizer`** API'si ile başlatılır.
HackKeys'in kendisi ses kaydetmez ve saklamaz.

- Android 12'den eski cihazlarda veya cihaz içi motor yoksa işlem başlatılmaz.
- Genel sistem/ağ tanıyıcısına geri dönüş yapılmaz.
- Parola alanları ve gizli modda ses başlatılmaz.
- Dil seçenekleri: `tr-TR`, `en-US`, `en-GB`.
- Motorun ilgili dil modeli yoksa hata alınabilir; model indirme başlatılmaz.

## JSON yedeği

**AYARLAR → VERİ → Yedekle / geri yükle** ile oluşturulan dosya:

- `prefs` (ayarlar), `snippets` (kısayollar), `macros` ve `clipboard` (pano + sabitler)
  bölümlerini içerir.
- **Öğrenilen kelimeleri ve bigramları içermez.**
- Şifrelenmez. Pano geçmişi içerdiği için güvenli bir yerde saklayın.
- Okuma/yazma sınırı 2.000.000 UTF-8 bayttır. Daha büyük yedek hedef dosya
  açılmadan reddedilir; büyük depolar için parçalı yedek henüz yoktur.
- Pano kapasitesini aşan dosya sessiz kırpılmaz, uygulanmadan reddedilir.
- Yalnızca senin seçtiğin dosyaya yazılır; uygulama kendi kendine dosya okumaz
  veya yüklemez.

## Verileri silme

| İşlem | Etkisi |
| --- | --- |
| **Sistem → Öğrenilenleri sil** | Kelime ve bigram sözlüğünü sıfırlar |
| **Sistem → Panoyu temizle** | Sabitler hariç panoyu siler |
| **Sistem → Tüm ayarları sıfırla** | Tercihler, kısayollar, pano ve öğrenilenler |
| Uygulamayı kaldırma | Tüm yerel veriler |

## Raporlama

Güvenlik açığı bildirimi için depoda **Issues** kullanın. Lütfen herkese açık
şekilde kişisel veri veya istismar adımı paylaşmayın; önce özel iletişim kurun.

## Bilinen sınırlar

- Yerel SharedPreferences düz metindir; cihazınızın kilit ekranı ve şifreleme
  durumu sizin sorumluluğunuzdadır.
- Sistem ses motorunun bulut davranışı HackKeys'in denetiminde değildir.
- Üçüncü parti klavye uygulamaları gibi, kötü niyetli bir cihaz yöneticisi veya
  root erişimi bu sınırların dışındadır.
