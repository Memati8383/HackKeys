# SSS

## Genel

**HackKeys nedir?**
Terminal, SSH ve kod yazımına odaklanan, tamamen çevrimdışı bir Android
klavyesi. `Esc`, `Ctrl`, `Tab`, ok tuşları, FN katmanı ve hazır komutlar
içerir.

**Ücretsiz mi?**
Evet, MIT lisanslı ve açık kaynak. Reklam, abonelik veya uygulama içi satın alma
yoktur.

**Hacker's Keyboard ile ilgisi var mı?**
Hayır. Aynı ihtiyaca hitap eden, bağımsız ve sıfırdan yazılmış bir projedir.

**Hangi Android sürümleri?**
Android 8.0 (API 26) ve üzeri. Hedef API 35.

**Play Store'da var mı?**
Henüz değil. İmzalı APK ve AAB
[Releases](https://github.com/Memati8383/HackKeys/releases/latest) sayfasında;
mağaza yayını için kalan adımlar [Mağaza bilgileri](MAGAZA.md) ve
[Yol haritası](../ROADMAP.md) içinde.

## Gizlilik

**İnternete bağlanıyor mu?**
Hayır. Manifestte `INTERNET` izni yoktur; ağ isteği yapacak kod da yoktur.

**Verilerim nereye gidiyor?**
Hiçbir yere. Ayarlar, pano, kısayollar ve öğrenilen kelimeler cihazdaki
SharedPreferences dosyalarında kalır.

**Pano geçmişim neden kaydedilmiyor?**
Üç olası neden:

1. Bir parola alanına yapıştırdınız; parola alanları her zaman atlanır.
2. İçerik `IS_SENSITIVE` olarak işaretli.
3. **Sistem → Pano geçmişi** kapalı.

**Sesim sunucuya gidiyor mu?**
HackKeys ses kaydetmez; tanımayı cihazdaki sistem motoruna devreder ve
`EXTRA_PREFER_OFFLINE` ister. Ancak bazı üretici motorları çevrimdışı model
yoksa sesi buluta gönderebilir. Bu, HackKeys'in kontrolünde değildir.

**Yedek dosyam şifreli mi?**
Hayır. JSON yedeği düz metindir ve pano geçmişini içerir; güvenli saklayın.
Öğrenilen kelimeler yedeğe dahil değildir.

## Klavye

**Klavye görünmüyor / listede yok.**
Uygulamayı bir kez açın, cihazı yeniden başlatın, sonra **Ayarlar → Sistem →
Diller ve giriş → Sanal klavye → Klavyeleri yönet** yolundan etkinleştirin.
Ayrıntı: [Kurulum](KURULUM.md).

**Varsayılan klavye seçemiyorum.**
Önce başka bir klavyeyi varsayılan yapın, sonra HackKeys'i yeniden seçin. Bazı
üreticiler (özellikle Xiaomi) ek onay ister.

**Türkçe karakterler nerede?**
Türkçe Q düzeninde `ğ ü ş ç ö` harf katmanındadır. Uzun basınca aksan/alternatif
popup'ı açılır. Boşluk tuşunu basılı tutarak QWERTY ↔ Türkçe Q arasında hızlıca
geçebilirsiniz; kalıcı seçim için klavye içi **Ayarlar → Yazım → Düzen**.

**Öneriler çıkmıyor.**
- **Yazım → Öneriler** açık mı?
- Terminal veya sayısal alanda mısınız? Buralarda öneri çubuğu bilinçli olarak
  gizlenir.
- Sözlük boşsa birkaç kelime yazıp öğrenmesini bekleyin.

**Otomatik düzeltme neden bazen hiçbir şey yapmıyor?**
Kasıtlı olarak temkinlidir: 3+ harf, aynı ilk harf, 1 düzenleme mesafesi
(6+ harfte 2), kod benzeri token yok ve kelime hâlâ yazılmakta olan bir kelimenin
öneki değilse uygulanır.

**Kısayolum neden genişlemiyor?**
Tetikleyici tek kelime olmalı ve boşluk/enter ile bitmelidir. Büyük/küçük harf
duyarsızdır. **AYARLAR → VERİ → Kısayollar** ekranından kontrol edin.

**Glide (kaydırarak yazma) çalışmıyor.**
Yalnızca harf katmanında açıktır; terminal ve sayısal alanlarda kapalıdır.
**Yazım → Glide** ayarını kontrol edin.

**Tek el modu nasıl kapanır?**
Araç çubuğundaki **Tek el** düğmesi `KAPALI → SAĞ → SOL` sırasıyla geçer; iki kez
daha dokunun veya **Sistem → Tek el → KAPALI**.

## Ses

**Ses paneli "Mikrofon izni yok" diyor.**
Sistem ayarlarından HackKeys'e mikrofon izni verin veya **Ayarlar**
sekmesindeki **İZİN** düğmesini kullanın.

**"Motor yok" hatası.**
Cihazda sistem konuşma tanıma hizmeti yok veya devre dışı. Google uygulamalarını
veya üreticinin tanıma hizmetini etkinleştirin.

**Panel açılınca dinlemiyor.**
Bu bilinçli bir tasarım: mikrofon yalnızca **DİNLE**'ye basınca açılır.

**Hangi diller?**
Türkçe (`tr-TR`), İngilizce ABD (`en-US`) ve İngiltere (`en-GB`).

## Görünüm

**Kaç tema var?**
8 palet (Graphite, Paper, Midnight, Nord, Solar, Amber CRT, Matrix, Rosé) ve 8
vurgu seçeneği (biri tema varsayılanı). Klavye içi **Ayarlar → Tema**.

**Kurulum uygulamasında açık tema var mı?**
Evet. Sağ üstteki güneş/ay düğmesi (`Açık`/`Koyu`/`Otomatik`) yalnızca kurulum
uygulamasını etkiler; klavye teması ayrıdır.

**Tuşlar çok küçük/büyük.**
**Tuşlar → Tuş yüksekliği / yazı ölçeği / aralık / köşe**.

**Sayı satırı nasıl açılır?**
**Tuşlar → Ayrı sayı satırı** veya **Yazım** sekmesindeki ilgili anahtar.

## Veri ve yedek

**Yedek neleri içeriyor?**
Ayarlar, kısayollar ve pano (sabitler dahil). Öğrenilen kelimeler ve bigramlar
dahil değildir.

**Geri yükleme mevcut verimi siler mi?**
Evet; onay istenir. Mevcut ayarlar, kısayollar ve pano dosyayla değiştirilir.

**Her şeyi nasıl sıfırlarım?**
**Sistem → Tüm ayarları sıfırla**. Bu; tercihleri, kısayolları, panoyu ve
öğrenilen kelimeleri siler.

**Güncelleme verilerimi siler mi?**
`adb install -r` kullanırsanız hayır. Kaldırıp yeniden kurmak tüm verileri siler.

## Geliştirme

**Neden AndroidX yok?**
Sıfır bağımlılık, küçük APK ve tam kontrol için. `android.useAndroidX=false`.

**Neden ağ izni yok?**
Gizlilik garantisi ve saldırı yüzeyini küçültmek için. Güncelleme denetimi bile
yapılmaz.

**Katkı nasıl gönderilir?**
[Geliştirme](GELISTIRME.md) belgesine bakın: dal açın, testleri çalıştırın,
Türkçe commit mesajıyla PR gönderin.

**Hata nasıl bildirilir?**
[GitHub Issues](https://github.com/Memati8383/HackKeys/issues/new). Cihaz modeli,
Android sürümü ve `adb logcat -s AndroidRuntime:E` çıktısını ekleyin.
