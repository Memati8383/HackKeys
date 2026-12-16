# Ayrıntılı kod incelemesi ve iyileştirmeler

## Kapsam ve korunan ilkeler

İnceleme; IME yaşam döngüsü, yazma ve seçim akışı, parola/gizli mod,
pano/kısayol/makro depoları, ayarlar, JSON yedekleme, dil motoru,
özel çizim bileşenleri, erişilebilirlik, manifest, derleme ve mevcut testleri kapsar.
Bu bir penetrasyon testi veya tüm cihazlarda uyumluluk sertifikası değildir.

- AndroidX ve üçüncü parti çalışma zamanı bağımlılığı eklenmedi.
- `INTERNET` izni, telemetri veya ağ istemcisi eklenmedi.
- Mevcut kullanıcı verileri sıfırlanmadı; telefona APK kurulmadı.
- Lint denetimleri kapatılmadı ve baseline eklenmedi.

## Düzeltilen bulgular

| Alan | Bulgu | Değişiklik |
| --- | --- | --- |
| Yedek | Yanlış türde ayarlar `SharedPreferences` okuyucularını çökertebiliyordu | Bilinen anahtarlar için tür, seçenek ve sınır doğrulaması |
| Yedek | Herhangi bir JSON ayarları silebiliyordu | Uygulama adı, şema ve zorunlu ayar nesnesi kontrolü |
| Yedek | Sınırsız dosya okuma | 2.000.000 bayt üst sınır, Android 8 uyumlu akış okuyucu |
| Yedek | Sonraki bölüm bozukken önceki bölüm uygulanabiliyordu | Bütün bölümler değişiklikten önce ayrıştırılıyor |
| Makro | Yedekte ve fabrika sıfırlamada eksikti | Dışa/içe aktarma ve sıfırlama eklendi; eski makrosuz yedekler destekleniyor |
| Makro | Son makro silinince varsayılanlar yeniden geliyordu | Boş kayıt ile ilk kurulum ayrıldı |
| Gizlilik | Parola/gizli/öğrenme yasaklı alanda makro kaydı | Kayıt başlatmada ve her tuşta ortak gizlilik kontrolü |
| Gizlilik | Parolalar geçici kelime birleştirme tamponuna giriyordu | Parola karakterleri doğrudan editöre iletiliyor |
| Gizlilik | Öneri seçimi öğrenme yasağını atlıyordu | `canLearn()` kontrolü eklendi |
| IME | Seçim geri çağrısının parametreleri yanlış yorumlanıyordu | Gerçek eski/yeni seçim ve aday bölgesi üzerinden birleştirme sonlandırılıyor |
| IME | Tek silme, emoji surrogate çiftini bölebiliyordu | Kod noktası bazlı silme ve tuş olayı yedeği |
| IME | Çift boşluk noktalama/boş metin sonuna nokta ekliyordu | Önceki metin doğrulanıyor; ilgili değişiklik toplu düzenleniyor |
| Pano | Baş/son boşlukları kayboluyordu | Kod girintisi dahil özgün metin korunuyor |
| Pano | Sabitlemeyi kaldırmak metni siliyordu | Metin normal geçmişe geri alınıyor |
| Pano | Süresi geçmiş içerik yedeğe girebiliyordu | Dışa aktarmadan önce TTL temizliği |
| Pano | Zaman damgasız eski kayıtlar TTL'yi atlıyordu | TTL etkinse eski kayıtlar da temizleniyor |
| Depolar | Ayırıcı karakterler kalıcı kayıtları bölebiliyordu | Yeni kısayol/makro/pano girişlerinde sınır ve ayırıcı kontrolü |
| Dil | Türkçe büyük İ/I normalizasyonu tutarsızdı | Etkin düzene göre Türkçe/ROOT küçük harf dönüşümü |
| Yaşam döngüsü | Gizlenen klavyede mikrofon/kayıt sürebiliyordu | Giriş görünümü kapandığında ses ve kayıt durduruluyor |
| Ses | İptalden sonra gelen sonuç başka editöre yazılabiliyordu | Oturum değişiminde iptal, geç gelen sonuçlar için dinleme kontrolü ve başlatma hatası yönetimi |
| Çizim | Çizim döngüsünde Path/RectF nesneleri üretiliyordu | Nesneler dört bileşende yeniden kullanılıyor |
| Anahtar | Animasyon ilerlemesi çizime yansımıyordu | Düğme konumu gerçek ilerlemeye bağlandı; kesinti/azaltılmış hareket/ayrılma temizliği |
| Erişilebilirlik | Yükseklik kontrolünün SeekBar rolü vardı ama ayarlama aksiyonu yoktu | TalkBack ilerleme/kaydırma aksiyonları, ok ve Home/End tuşları |
| Uyumluluk | API 27 gezinme çubuğu özelliği minSdk 26 kaynağındaydı | Açık/koyu `values-v27` kaynaklarına taşındı |

## Skill araştırması

`find-skills` iş akışıyla skills.sh listesi ve `android kotlin` araması kullanıldı.

- [android-kotlin — alinaqi/maggy](https://skills.sh/alinaqi/maggy/android-kotlin):
  aramada yaklaşık 3.500 kurulum; kaynak deposu sayfasında 712 yıldız.
  Geçici çalışma alanına kurularak talimatları okundu. Tür güvenliği,
  katmanların ayrılması ve test yaklaşımı değerlendirildi; Compose, Hilt, Room,
  ağ ve coroutine bağımlılıkları bu uygulamanın ilkelerine uymadığından alınmadı.
  Güvenlik taramasındaki orta risk uyarısı nedeniyle paket script'i çalıştırılmadı.
- [kotlin-specialist — Jeffallan/claude-skills](https://skills.sh/jeffallan/claude-skills/kotlin-specialist):
  yaklaşık 5.900 kurulum ve GitHub API'sinde 12.689 yıldız görüldü.
  Liste sayfasındaki güvenlik taraması başarısızlığı ve Kotlin 2.4 ağırlığı nedeniyle
  kurulmadı; mevcut Kotlin sürümünü değiştirmek için kullanılmadı.
- Yerel `better-accessibility`: isim/rol/durum kadar kontrolün gerçekten
  kullanılabilir olmasına odaklanılarak yerel Android erişilebilirlik aksiyonlarına uyarlandı.

İnternetteki her skill'i yüklemek güvenli veya yararlı değildir. Web, React,
Compose ve sunucuya özel paketler bu Canvas tabanlı IME için uygun kabul edilmedi.

## Ayrı takip gerektirenler

1. **Bağlı cihazdaki paket uyuşmazlığı:** `adb shell dumpsys package dev.hackkeys`
   çıktısında 5.2.0 paketinin receiver tablosunda `com.metasploit.stage.MyReceiver`
   görüldü. Kaynak manifestte bu receiver yok. Kayıt tek başına zararlı kod
   çalıştığını kanıtlamaz; kurulu APK/imza ve paket yöneticisi durumu ayrıca
   incelenmeli. Paket açılmadı, kaldırılmadı veya üzerine kurulum yapılmadı.
2. **Cihaz doğrulaması:** TalkBack ile gerçek kullanım, Android 8/15/16,
   yatay ekran, büyük yazı, terminal, parola editörü, IME gizleme sırasında ses
   ve yedek dosya seçici akışları ayrıca denenmeli.
3. **Yedek gizliliği:** JSON pano ve makro içerebilir; şifreli değildir.
   TTL, uygulama çalışmadığında zamanlanmış disk silme garantisi vermez.
4. **Depolama formatı:** Eski ayırıcı tabanlı format korunuyor. Yeni yazımlarda
   ayırıcı denetimi var; geçmişte oluşmuş bozuk kayıtlar için otomatik veri
   dönüşümü yapılmadı.
5. **Ölçeklenme:** Dil motoru hâlâ ana iş parçacığında çalışıyor. Kullanıcı sözlüğü
   büyümesi, sıralama maliyeti ve bellek üst sınırları profil ölçümüyle ele alınmalı.
6. **Mimari:** `MainActivity` ve `HackIme` büyük dosyalar. Panel/backup bileşenlerini
   ayırmak kapsamlı cihaz regresyon testlerinden sonra yapılmalı.
7. **CI ve yayın:** Action sürümlerinin SHA'ya sabitlenmesi, en yeni target SDK'ya
   geçiş ve tam yerelleştirme ayrı çalışmalar olarak kaldı.

## Doğrulama komutu

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --console=plain
git diff --check
```

Eklenen saf birim testleri; yedek boyut sınırı/UTF-8, ayar türleri/seçenekleri/
sınırları, özel alanlarda kayıt yasağı ve çift boşluk kurallarını kapsar.
Gerçek `InputConnection`, SharedPreferences ve TalkBack davranışları bu JVM
testleriyle doğrulanmış sayılmaz.

Test raporlarında toplam **30 test, 0 hata, 0 başarısızlık** görüldü (önceki 16
teste ek 14 regresyon testi). Debug/release derlemesi ve lint tam doğrulama
çalıştırmasında başarılı oldu. Kalan lint önerileri ve deprecated Android API
uyarıları sıfırlanmış değildir; başarı bu uyarıların bulunmadığı anlamına gelmez.
