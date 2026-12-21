# Yeniden yazım

## Cihaz kabulü — 16 Aralık 2026

Bağlı telefonda (2201116TG, Android 13 / API 33, `TP1A.220624.014`) 23 gerçek IME
senaryosu çalıştırıldı; **23/23 geçti**, timeout yok, orijinal IME geri yüklendi.
Testler kurulu sürümün verisini bozmamak için `dev.hackkeys.audit` paketiyle
(aynı debug anahtarı, ayrı veri) çalıştırıldı.

- **Gerçek terminal:** `TerminalAppTest` sahte editör yerine **Termux 0.118.1**
  ile çalışır; yazma, `Ctrl+C` kesintisi ve sol ok ile imleç içine ekleme Termux
  tarafında bırakılan dosya işaretleriyle doğrulanır (bu ROM'da logd ~10 saniyede
  temizlendiği için logcat oracle olarak kullanılmaz).
- **Yeni ürün yetenekleri:** tam düzen (sayı satırı + ayrı ok kümesi, terminalde
  otomatik), FN katmanında sağ `Ctrl`/`Alt` (`⌃R`/`⌥R`), makroları klavyeye tuş
  olarak sabitleme (en fazla 6, `KEYS` sayfası).
- **Erişilebilirlik hatası:** `KeyCanvas` katman değişimini yalnız
  `AccessibilityManager.isEnabled` açıkken ve `CONTENT_CHANGE_TYPE_SUBTREE`
  olmadan bildiriyordu. Sonuç: yardımcı istemciler eski katmanın sanal tuş
  düğümlerini tutuyor, ağaç iki düzeni karıştırıyordu (`katman FN` + bir önceki
  katmanın satırları). Bildirim artık alt ağacı kapsıyor; cihaz testi bunu
  doğruluyor.
- **Tam düzen sayı satırı:** `?123` katmanında sayı satırı sembol satırına
  dönüşüyordu; tam düzende artık `1…0` kalıyor (`LayoutsTest`).
- **Cihaz testi kararlılığı:** `ToolsActivityTest` Termux önde kaldığında arka
  plan aktivite başlatma kısıtı yüzünden takılıyordu; test kendi görevini öne
  alıp kabuk çıktısını tüketiyor.
- Test düzeneği düzeltmeleri: doğru katman/alan tuşları, editör yeniden
  kullanımı, dokunuş öncesi koordinat sabitliği, yalnız hedef paketin IME
  penceresini kabul etme, ekranı uyanık tutma.
- Ürün hatası: uzak `InputConnection` uygulanmayan yazmada `true` dönebiliyor.
  `ComposingSync` ile editörden geri okuma ve kelime koruma eklendi; reddedilen
  composing ve kelime bitirme senaryoları artık geçiyor.
- Dil: öğrenilen sözcükler ve bigramlar `tr:`/`en:` etiketli, kesme işaretli
  bağlam editörden okunuyor, geçerli Türkçe çekimli biçim kendisi olarak öneriliyor.
- JVM: **208 test, 0 başarısızlık**; lint **0 hata / 14 uyarı**.
- `targetSdk` ve `compileSdk` **36**. Bu cihaz API 33; API 36 davranışları
  (kenardan kenara zorunluluğu, geri tuşu öngörüsü) burada doğrulanamaz.

Cihaz testleri geçse de bağımsız altın set, öneri doğruluk ölçümü, p50/p95
gecikme, bellek ve pil ölçümü yoktur; 10/10 iddiası kurulmaz. Ayrıntı:
[ONERI-DENETIMI.md](ONERI-DENETIMI.md).

## Hacker klavye turu — 21 Aralık 2026

- **Esc/Tab her zaman erişilebilir:** FN katmanı satırına `Esc` ve `Tab` eklendi;
  araç satırı kapalıyken de tek dokunuşla erişilir.
- **Yeni CTRL araç sayfası:** `SHELL → CODE → EDIT → NAV → MOD → CTRL → KEYS`.
  `^SP` (NUL), `^\` (SIGQUIT), `^]` (telnet/mosh), `^^`, `^_` ve readline/emacs
  tuşları (`^A ^E ^K ^N ^P ^T ^Y`). `Keys.ctrl` artık Shift bayrağı taşır;
  kontrol tuşları terminalde gerçek `KeyEvent` meta bitiyle gider.
- **Terminal modu:** `terminal_mode` (oto/açık/kapalı) + `terminal_packages`
  (en fazla 100 paket). Ayarlar → Sistem'de etkin uygulamanın paketi tek
  dokunuşla listeye eklenir/çıkarılır.
- **Alt = ESC öneki:** terminalde `alt_escape` açıkken Alt+tuş önce `ESC`
  gönderir, karakter ALT biti olmadan gider (Meta-as-Escape).
- **Basılı tut = tekrar:** `hold_repeat` açıkken karakter ve Tab tuşları
  basılı tutulunca tekrarlar (bu modda aksan popup'ı kapalıdır); varsayılan kapalı.
- **Makro bekleme ve gecikme:** `{WAIT:n}` (1–30000 ms) adımı eklendi;
  adım aralığı `macro_delay` (0–500 ms, varsayılan 16) ile ayarlanır.
  `MacroPlayback` Zamanlayıcı `(gecikme, blok)` imzasına geçti; bekleme adımları
  editöre gitmez.
- **Yeni çevrimdışı araçlar (40'a çıktı):** hexdump (offset + ASCII, 4096 bayt
  sınırı), URL ayrıştırıcı, XOR/unXOR (ilk satır anahtar), Base32 kodla/çöz
  (RFC 4648), HTTP istek/yanıt ayrıştırıcı.
- **Tuş eşleme:** `key_overrides` (en fazla 16, `tuş=metin`) ile bir karakter
  tuşu kendi metnine dönüştürülür; Ayarlar → Tuş eşleme ekranından eklenir/silinir,
  yedek doğrulamasına dahildir.
- **Dvorak ve Workman düzenleri:** `layout` tercihine `dvorak` ve `workman`
  eklendi; uygulama ve klavye ayarlarından seçilir.
- **Gizlilik:** `secure_screen` açıkken uygulama ekranları `FLAG_SECURE` ile
  korunur; `clip_persist` kapalıyken pano geçmişi diske yazılmaz ve mevcut
  dosya temizlenir; cihaza bağlı AES-256-GCM şifreli yedek (`*.hkb`) eklendi
  (Android Keystore anahtarı, aynı cihazda geri yüklenir). JSON yedek korunur.

Doğrulama: `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug
:app:assembleRelease` başarılı; **225 test, 0 başarısızlık/hata**; lint 0 hata /
14 uyarı. Debug APK 1.187.129 bayt; release APK 238.369 bayt.

Cihaz testi (25069PTEBG, Android 16): `dev.hackkeys.audit` paketiyle ayrı
veride, audit IME varsayılan seçilerek 24 cihaz testi çalıştırıldı; **23/24
geçti**. `DeviceKeyboardTest` 22/22 ve `ToolsActivityTest` geçti; FN Esc/Tab,
CTRL sayfası ve yeni tuş sayacı cihazda doğrulandı. `TerminalAppTest` bu cihazda
ortam nedeniyle düştü: testin dosya tanığı `/sdcard/Android/data/com.termux/files`
Termux tarafından yazılamıyor (adb ile oluşturulan dizin "Permission denied").
Ekran görüntüsüyle Termux'un tuşları, `cd / touch` komutlarını ve Enter'ı
aldığı doğrulandı; testin dosya oracle'ı geçmedi. Test sonrası varsayılan IME
`dev.hackkeys`'e geri alındı, audit paketleri kaldırıldı ve normal debug APK
telefona kuruldu.

## Kod incelemesi düzeltmeleri — 21 Aralık 2026

- Hakkında ekranı minSdk/targetSdk değerlerini sabit metin yerine
  `applicationInfo` üzerinden okuyor (önceden yanlışlıkla 26 / 35 yazıyordu).
- `TurkishMorphology.recognizes` kök kümesi başına bir kez form indeksi kuruyor;
  her tuşta ~760 kök için `forms()` yeniden hesaplanmıyor. Farklı kök kümesi
  (testler) indeksi yeniler; `forms()` saf API olarak kaldı.
- `Tools` URL kodlama aracının kimliği `"url e"` → `"urle"` olarak düzeltildi
  (çağrı ve `ToolsTest` birlikte).
- `HackIme`: pano dinleyicisindeki yinelenen parola/gizlilik kontrolü ve
  `commentLine` içindeki ölü dal kaldırıldı; editör reddi toast'ı 1,5 saniyede
  bire sınırlandı (bozuk uzak editörde toast yağmuru önlendi).
- `KeyCanvas`: alternatif karakter erişilebilirlik eylem kimliği sihirli
  0x01000000 sabitinden adlandırılmış `ALT_ACTION_BASE` + 256 aralığına
  taşındı; platform eylemleri artık bu dalla çakışmıyor.
- CI action'ları commit SHA'sına sabitlendi (`actions/checkout` v7, `setup-java` v6,
  `gradle/actions/setup-gradle` v6, `upload-artifact` v7). Cihaz testlerinin
  CI'da çalıştırılması hâlâ açık; test sayısı iddiası `@org.junit.Test` dahil
  sayımla doğrulandı (208).

Doğrulama: `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug
:app:assembleRelease` başarılı; 208 test, 0 başarısızlık/hata; lint 0 hata /
14 uyarı. Debug APK 1.284.685 bayt; release APK 227.801 bayt.

## İki fazlı öneri çalışması — kısmi kabul

Bağlamlı ortak karar, seed/kişisel bigram toplama, dil etiketli yeni bigram
kayıtları ve sınırlı Türkçe isim çekimi koruması eklendi. Beş yeni testle
debug JVM toplamı 185/0 başarısızlık. `test`, lint ve debug/release derlemeleri
geçti; connectedAndroidTest cihaz bulunmadığından başarısız oldu.
Ayrıntı ve karşılanmayan koşullar: [ONERI-DENETIMI.md](ONERI-DENETIMI.md).
Altın set, ayrı commitler, cihaz ölçümü ve 12 kategorilik kanıtlı kabul
tamamlanmadı; bu aşama 10/10 veya tamamlanmış sayılmaz.

## Öneri motoru iyileştirmesi — 14 Aralık 2026

- Tam eşleşme ayrı en yüksek sınıfta; IME özgün girdiyi son aday olarak korur.
  Yerleşik adaylar etkin dilde filtrelenir; ASCII alanı dil tercihi bütün motor
  çağrılarına taşınır. Eski öğrenilmiş kayıtlar korunur, henüz dil etiketli değildir.
- Frekans logaritmiktir; eski 1000 puan doygunluğu kaldırıldı. Önek/sadeleştirilmiş
  önek ve uzunluk indeksleri aday havuzunu daraltır. Öğrenilmiş havuz hâlâ taranır;
  büyük sözlük ölçeklenmesi ve cihaz gecikmesi ölçülmedi.
- Otomatik düzeltme iki aday arası güven farkını ve ilk görünür adayı kontrol eder;
  Türkçe sadeleştirilmiş tamamlamayı alakasız kısa sözcükle değiştirmez.
  Düzeltme geri alındığında ilişkili öğrenme artışı telafi edilir ve aynı girdi
  oturum boyunca otomatik değiştirilmez. Ret metni kalıcı depoya yazılmaz.
- Bağlam editörün gerçek imleç öncesi metninden toparlanır; normal seçim bildirimi
  önceki sözcüğü koşulsuz silmez. Cümle/yeni satır ve token sınırları testlidir.
- Kesme işaretli kelime composing/öğrenme desteği; proje içinde yazılmış günlük
  kelime ekleri ve başlangıç bigramları eklendi. Birleşik listeler 760 TR/700 EN
  benzersiz token içerir. Ağırlıklar editoryal öncüllerdir; corpus frekansı değildir.
  Bu liste geniş kapsamlı sözlük veya Türkçe morfoloji olarak sunulmaz.
- Öğrenme kaydı 1,5 saniyelik gecikmeli/birleştirilmiş checkpoint ve oturum sonunda
  yazılır; bekleme penceresinde süreç ölümünde son öğrenme kaybı hâlâ mümkündür.
- 12 yeni saf regresyon ve bir kesme işareti cihaz senaryosu eklendi. Sabit örnekler
  gerçek Top-1/Top-3 doğruluğunu temsil eden bağımsız bir benchmark değildir.

Son doğrulama: **180 JVM testi, 0 başarısızlık/hata/atlanan; lint 0 hata/15 uyarı;
debug/release ve Android test APK derlemeleri başarılı.** Debug 1.271.115 bayt,
release 219.213 bayt. Cihaz senaryosu derlendi, çalıştırılmadı. Ağ izni/bağımlılık,
test atlama, baseline veya yeni bastırma eklenmedi; eski kayıt biçimi korunur.

Hedef 10/10'dur, mevcut sonuç için bu iddia yapılmaz: geniş lisanslı frekanslı
sözlük, morfoloji, dil etiketli kişisel depo geçişi, temsili doğruluk/yanlış düzeltme
ölçümü ve gerçek cihaz performans/erişilebilirlik kabulü açık işlerdir.

## Ayrıntılı klavye incelemesi sonrası düzeltmeler — 14 Aralık 2026

- Otomatik eşleme aktif composing bölgesini tamamlamadan metin yazmaz.
  Kelime tamponu 128 UTF-16 biriminde tamamlanır; kullanıcı metni kırpılmaz.
- Satır çoğaltma/yorum, çift boşluk ve düzeltme geri alma önce silmez: aralık
  seçilip içeriği doğrulanır ve tek commit ile değiştirilir (`EditorReplacement`).
  Rette özgün metin korunur, imleç geri yüklenmeye çalışılır. Uzak editörde
  atomiklik garantisi yoktur; seçim desteklemeyen editörde işlem reddedilir.
- Makro adımları arasında bağlam/bağlantı ve seçim kontrolü; araç/ses/makro
  arasında iptal, durum satırında durdurma kontrolü eklendi. Terminal ve gecikmeli
  editör uyumluluğu cihazda sınanmalıdır; bağlam vermeyen editör güvenli reddeder.
- Makro kaydı ham tuş sözleşmesine geçirildi: kayıt sırasında öneri, otomatik
  düzeltme, eşleme, genişletme ve jest düzenlemeleri kapalı. Noktalama/rakam
  kısayolları parser ve oynatıcıda desteklenir; sayısal geri silme ortak türdedir.
  Limitte uygulanıp kaydedilmeyen son tuş engellenir. Editörün kısmi reddi halinde
  kaydın bütünüyle sonuç-eşdeğer olduğu henüz garanti edilmez.
- Telefon için */#, tarih-saat için : erişimi; Android caps/ASCII bayrakları,
  TR/EN subtype geçişi ve onStartInput güvenlik durumu eklendi.
- Unicode silmede sınırlı pencere surrogate koruması, Hangul ve virama desteği
  eklendi. Bu tam sürümlenmiş Unicode grapheme standardı uygulaması değildir.
- Tekrar tuştan çıkınca durur, modifier anlık görüntüsü korunur; yeniden girişte
  eski callback tekrar kurulmaz. Glide izi 256 nokta ve yol 128 harfle sınırlı;
  ara tuş içeren yollar eşleşebilir. Glide kapalıyken sürükleyerek tuş düzeltme,
  uzun basmada ilk alternatif seçimi eklendi. Çoklu dokunma hâlâ en yeni pointer
  sahipliğidir; bağımsız fiziksel modifier tutma olarak sunulmaz.
- Öneri hücreleri yeniden oluşturulmaz; sanal tuşlara Tab/D-pad/Enter/Space
  erişimi, odak çizimi, shift/durum ve Enter eylem adları eklendi. İşlevsiz uzun
  basma eylemleri kaldırıldı. Ana yüzey yüksekliği ve metin boyutu sınırlandırıldı.
- Ses yalnız başarılı eklemede başarı bildirir; sonuç aynı bağlantı/bağlamı arar.
  Pano TTL açıklaması tembel temizlemeyi ve sabit kayıt istisnasını doğru anlatır.

Doğrulama: 168 JVM testi; debug/release ve Android test APK derlemesi; lint
0 hata/15 uyarı. Otomatik eşleme ve telefon için iki cihaz regresyonu eklendi,
yalnız derlendi. Cihaz kurulumu/çalıştırması yapılmadı; paket kimliği engeli sürer.
TalkBack, hızlı çoklu dokunma, fiziksel gezinme, büyük yazı/yatay ekran, editör/
terminal uyumluluğu, gecikme/bellek/batarya ölçümleri açık kabul işleridir.
Bu bölüm tüm inceleme maddelerinin cihazda kapandığı veya 10/10 olduğu iddiası değildir.

## İkinci sağlamlaştırma — 14 Aralık 2026

- `MacroPlayback` saf çekirdeği eklendi: adımlar zamanlanır, editör reddi/hatası
  sonraki adımları durdurur, yeni yürütme eski kuyruğu geçersiz kılar. IME'de
  adımlar arasında 16 ms beklenir; alan kapanışı, panel değişimi, fiziksel/sanal
  tuş ve hareket girişleri yürütmeyi iptal eder. Uygulanmış adımlar geri alınmaz.
- Öneri, composing harf/silme ve kelimeyi boşlukla tamamlama yollarında editör
  reddederse kelime tamponu ilerletilmez ve öğrenme yapılmaz. Glide ve doğrudan
  metin eklemenin sonuçları da kontrol edilir. Bu, bütün editör işlemlerinin
  merkezi adaptöre taşındığı veya tüm yolların atomik olduğu anlamına gelmez.
- `WordCase` İngilizce tekil `I` gösterimini ve Türkçe/İngilizce büyük harf
  dönüşümünü cihaz dilinden bağımsız saf testlerle kapsar.
- Araç sonucu için seçime ek olarak imlecin iki yanında 64'er UTF-16 birimlik
  bağlam karşılaştırılır; bağlam vermeyen editörde güvenli reddetme uygulanır.
  Bu iyimser kontrol uzak editörle atomik işlem garantisi vermez.
- Panel açıkken arka plan gruplarının odak alması engellenir; önceki odak ve
  erişilebilirlik modları kapanışta geri yüklenir. Ortak düğmeler Space ile
  etkinleştirilebilir, ortak arka planda odak durumu ve önerilerde düğme rolü var.
  TalkBack/kontrast/fiziksel klavye cihaz kabulü henüz yapılmadı.
- CI Android test APK'sını da derler; checkout kimlik bilgilerini saklamaz,
  iş süresi ve artefakt saklama süresi sınırlıdır. Action SHA sabitlemesi ve
  cihaz testlerinin CI'da çalıştırılması henüz tamamlanmadı.
- Reddedilen composing/commit işlemini taklit eden debug editörü ve iki cihaz
  regresyon senaryosu eklendi. Cihaz senaryoları yalnız derlendi, çalıştırılmadı.

Son doğrulama: **158 JVM testi, 0 başarısızlık/hata/atlanan; lint 0 hata ve
15 uyarı; debug, release ve Android test APK derlemeleri başarılı.** Debug APK
1.249.991 bayt, release APK 208.873 bayt. Boyut farkı performans ölçümü değildir.
Çalışma zamanı bağımlılığı, ağ izni, baseline veya yeni bastırma eklenmedi.
Atomik restore, tam kapasite yedekleme, büyük sözlük/morfoloji, mimari ayrıştırma
ve gerçek cihaz performans/erişilebilirlik kabulü hâlâ açıktır; 10/10 iddiası yoktur.

## Kalite sağlamlaştırma — 14 Aralık 2026

- Yedek yazımı ve okuması ortak 2.000.000 UTF-8 bayt sınırında; büyük dışa
  aktarma hedef belge açılmadan reddedilir. Büyük depolar için parçalı yedek
  henüz yoktur. Bozuk UTF-8 sessiz değiştirilmez.
- Komut yedeği doğrulaması kayıt sayısı/tek kayıt uzunluğunu esas alır;
  geçerli büyük listeler keyfi 100.000 karakter sınırına takılmaz.
- Pano geri yükleme kapasitesi bütün depolar değiştirilmeden doğrulanır;
  taşma sessiz kırpılmaz. Eski yerel kayıt okuma davranışı korunur.
- Belge sağlayıcısı I/O ve JSON okuma arka planda; dosya işlemleri tekil.
  Depolar arası atomik geri yükleme ve süreç ölümü toparlaması henüz yoktur.
- Ses yalnız Android 12+ cihaz içi tanıyıcıyla; destek yoksa genel/ağ motoruna
  geri dönüş yok. Gizli mod/parola alanında başlatılmaz.
- Makro ad çakışması reddedilir; başarısız kayıtta tampon korunur. Komut
  ekleme sonucu kontrol edilir. Klavye bakım/silme işlemleri yazılı onay ister.
- IME araç dönüşümleri tek arka plan işçisine taşındı; oturum, tuş ve seçim
  değişiminde geç sonuç iptal edilir. Cihazda editör yarışları ayrıca sınanmalı.
- Alternatif karakterler sanal tuşlarda adlandırılmış erişilebilirlik
  eylemleridir. Panel arka planı erişilebilirlikten gizlenir; açılış/kapanış
  odağı ve pane metadata eklendi. Gerçek TalkBack kabulü yapılmadı.
- Çakışan dokunuşlar pointer kimliğiyle işlenir; eski basış yeni parmak
  inerken tamamlanır, bırakma sırası metin sırasını değiştirmez. Yeni parmak
  gesture/repeat sahibidir; eşzamanlı fiziksel modifier tutma semantiği değildir.
- İngilizce `I`/`a` ve Türkçe `o` tek harfli sözcük desteği ve kalıcılık testi.
- Android testlerine alternatif karakter ve iki farklı parmak bırakma sırası
  kabul senaryoları eklendi; derlendi, cihazda çalıştırılmadı.

Doğrulama: 143 JVM testi, 0 başarısızlık; lint 0 hata/15 uyarı; debug/release
ve Android test APK derlemeleri başarılı. Debug APK 1.420.803 bayt; release APK
206.269 bayt. `git diff --check` başarılı (mevcut CRLF uyarısı sürüyor).
Bağımlılık, ağ izni, baseline veya yeni bastırma yok; testler kaldırılmadı.
Cihaz kurulumu yapılmadı. Büyük sözlük, morfoloji, gecikme/bellek ölçümleri,
tam mimari ayrıştırma ve CI cihaz matrisi tamamlanmadı; 10/10 iddiası yoktur.

## Yöntem

Uygulama kimliği ve veri biçimleri korunur. Yeniden yazılan saf çekirdek,
mevcut Android adaptörlerinin arkasına takılır; ekranlar ve servis daha sonra
bu çekirdeğe taşınır. Eski özelliklerin yerine boş ekran veya örnek uygulama konmaz.

## Aşamalar

1. Dil motoru: Android'den bağımsız sözlük, sıralama, öğrenme ve kayıt doğrulama.
2. Depolama: pano, komut, kısayol ve makro için sürümlü/atomik veri geçişi.
3. Giriş motoru: editör portu, oturum durumu, değiştiriciler, makro yorumlayıcısı.
4. Klavye yüzeyi: dokunma/jest ve erişilebilirlik odağı, alternatif tuşlar.
5. Kurulum/ayarlar: küçük ekran bileşenleri ve ayrı yedekleme koordinatörü.
6. Ses: oturum kimliğiyle sonuç yönlendirme ve iptal yönetimi.
7. Cihaz kabulü: terminal, parola, pano, geri yükleme, yatay ekran, TalkBack.

Bu liste tam yeniden yazımın kapsamıdır; yalnızca uygulanan ve doğrulanan
aşamalar sonuç raporunda tamamlandı olarak belirtilir.

## Uygulanan çekirdek

- `LanguageModel`: sözlük, öneriler, düzeltme, glide, öğrenme, eski kayıt codec'i.
  Öğrenme bellekte 2.500 kelime/2.500 bigram ile sınırlıdır; yeni kayıtlar için
  en uzun süredir kullanılmayan kayıt elenir. Öneri seçimi en fazla 100 kazanan
  saklayan öncelik kuyruğunu kullanır; eşit puanlar alfabetik çözülür.
- `TextEngine`: aynı genel API ve SharedPreferences anahtarlarıyla Android adaptörü.
- `ClipboardHistory`: saat, TTL, sıralama, sabitleme ve eski depolama codec'i.
- `ClipboardStore`: gizlilik tercihi ve kalıcılık adaptörü. Pano listeleri dışarıya
  değiştirilebilir iç koleksiyon olarak verilmez.
- `NamedTextModel`: makro/kısayol kayıtları için ortak doğrulama ve codec.
  En fazla 500 kayıt; ad 128, gövde 8.000 karakter. Eski ayırıcı formatı korunur.
- `Macros` / `SnippetStore`: varsayılan/boş depo ayrımını koruyan yeni adaptörler.
- `MacroProgram`: Android'den bağımsız, tipli makro ayrıştırıcısı. Bilinmeyen veya
  bozuk token'lar metin olarak korunur; Ctrl/Alt/Shift harf ve gezinme tuşlarına
  uygulanır. IME artık ayrıştırma yerine bu adımları yürütür.
- `SessionGate`: iptal edilmiş veya değiştirilmiş ses oturumunun geç sonuçları
  yeni oturuma yazamaz; her son sonuç yalnızca bir kez tüketilir.
- `KeyCanvas` erişilebilirlik geçişi: sanal odak tutulur, `findFocus` yanıtlanır,
  odaklı düğüm temizleme eylemi sunar, boş hücreler dokunma/erişilebilirlikten
  çıkarılır, katman değişiminde jest/zamanlayıcı durumu temizlenir. Bu, yüzeyin
  tamamının yeniden yazılması veya TalkBack cihaz kabulü değildir.

Eski biçimin korunması nedeniyle bu aşama sürümlü/atomik veri geçişinin
tamamlandığı anlamına gelmez. Ayarlar, yedekleme koordinatörü, komut geçmişi,
giriş servisi ve ekranlar halen sonraki aşamalardadır.

## Test kapsamı

Yeni saf testler: `LanguageModelTest`, `ClipboardHistoryTest`, `NamedTextModelTest`.
Türkçe harfler, cihaz dilinden bağımsızlık, deterministik sıralama, bozuk kayıtlar,
bellek sınırı, eski veri round-trip, TTL sınırı, pin tekilliği, depolama ayırıcıları,
geçersiz adlar ve boş depolar kontrol edilir. Bunlar gerçek cihaz kabul testinin
veya test kapsamı yüzdesinin yerine geçmez.

`MacroProgramTest` token sırası, bilinmeyen sözdizimi, değiştiriciler ve boyut
sınırını; `SessionGateTest` eski oturum ve çift sonuç reddini doğrular.

## Son doğrulama

`gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease --console=plain`
başarılı. XML raporlarında 62 test, 0 başarısızlık, 0 hata.
`git diff --check` başarılı (önceden mevcut MainActivity satır sonu uyarısı var).
Debug APK 1.141.056 bayt; release APK 175.901 bayt (başlangıca göre +5.984 bayt).
Lint ve deprecated API uyarıları sıfırlanmadı. Cihaz kurulumu/TalkBack/perf ölçümü
yapılmadı. Tam uygulama yeniden yazımı tamamlanmadı.

## Ek geliştirmeler — 14 Aralık 2026

- Saf `CodeEditing`: çift parantez içinde blok açma, `:` sonrası girinti,
  seçili satırlarda girinti ekleme/kaldırma ve iki yönlü `//` yorumlama.
  IME adaptörü terminalde akıllı girintiyi çalıştırmaz.
- Saf `TextTransforms`: 13 ek çevrimdışı metin aracı; açık locale ile harf
  dönüşümü, Unicode identifier ayrımı, kararlı satır tekilleştirme, POSIX
  tırnaklama, JSON kaçışları, kod noktası ve UTF-8 boyut sayımı.
- Araç yürütmesinde `Result` ile hata/veri ayrımı; hata durumunda seçim korunur.
  100.000 karakter sınırı ve parola alanı engeli eklenir.
- Komut araması artık araç adını yapıştırmaz; doğru aracı çalıştırır. Makrolar
  da ad/gövde üzerinden aranabilir.
- Makro ayrıştırma ve kayıtta F1–F12, Insert, PgUp/PgDn ve gezinme
  değiştiricileri; gerçek süslü parantezleri güvenle kaydetme token'ları.
- Sanal karakter eşlemesinden dönen ACTION_DOWN/ACTION_UP olayları korunur;
  her olayın ayrıca tam basışa çevrilerek iki kez gönderilmesi kaldırılır.

Bu eklemeler giriş motorunun, ekranların veya depolamanın tam yeniden yazıldığı
anlamına gelmez. Gerçek cihaz, TalkBack ve terminal kabulü halen yapılmadı.

Bu tur doğrulaması: `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug
:app:assembleRelease --console=plain` başarılı; 76 test, 0 başarısızlık, 0 hata.
Lint hata sayısı sıfır; 15 uyarı var. Debug APK 1.143.133 bayt, release APK
185.441 bayt. Önceki rapordaki release boyutuna göre artış 9.540 bayt.
Yeni bastırma/baseline veya çalışma zamanı bağımlılığı eklenmedi.

## İkinci geliştirme turu — 14 Aralık 2026

- `PaletteSearch`: saf, çok terimli ve aksan/Türkçe harf farklarını tolere eden
  arama; komut ve pano panellerine bağlandı.
- `CommandList`: eski ayırıcı biçimini koruyan doğrulama ve sıralama. Yeni
  özel komutlar 500 kayıt/8.000 karakter, favoriler 100 kayıt ile sınırlı;
  eski kayıtları okurken toplu silme veya veri geçişi yapılmaz.
- Favori komutlar, yedekte `cmd_favorites` doğrulaması; gizli modda ve öğrenmeye
  kapalı editörlerde son komut kaydı yok.
- Pano araması, sabit filtresi ve ayrı sabitleme düğmesi; gizli mod/parola
  alanında geçmiş içeriği gösterilmez. Sil/sabitle hedefleri büyütüldü.
- `CommandTemplate`: ilk `¦` işareti imleç hedefi, tüm işaretler kaldırılır;
  kuyruk kod noktasıyla sayılır, 80 karakterlik sessiz kesme kaldırılır,
  hareketler eksiksiz aşağı/yukarı olayları olarak gönderilir.
- Prompt alanında Shift/sembol katmanı, 128/8.000 karakter sınırları ve
  Unicode kod noktası silme; eksik genel onay callback'i bağlandı.
- `OfflineCalculator`: DECIMAL128 aritmetiği, öncelik/parantez/işaret ve kalan;
  1.024 karakter ve 32 katman sınırı; betik veya değişken yürütmesi yok.
- `DeveloperConversions`: UTF-8/hex, onluk/onaltılık/ikilik, Unix saniye/ISO;
  bozuk UTF-8 hatayla reddedilir. Dokuz yeni araç ile toplam 33 araç var.
- `CorrectionUndo`: tek kullanımlık ve kalıcı olmayan düzeltme/açılım geri alma;
  IME oturumunda ve imleç/hedef metin denetimleriyle çalışır.
- E-posta, URI, filtre ve NO_SUGGESTIONS alanlarında prose özellikleri kapalı;
  bu alanlarda öğrenme/düzeltme/glide/çift boşluk/kısayol/eşleme yok.
- Base64 standart Java API'sine taşındı (ek bağımlılık yok), geçersiz içerik ve
  UTF-8 reddi saf JVM testleriyle doğrulandı. UUID/tarih üreticileri panoyu okumaz.

Doğrulama: 108 JVM testi, 0 başarısızlık, 0 hata; debug/release ve lint başarılı.
Debug APK 1.228.585 bayt; release APK 191.357 bayt. Manifestte yalnız mikrofon
ve titreşim izinleri var; ağ izni/bağımlılık/baseline/bastırma eklenmedi.
`git diff --check` başarılı; önceden mevcut MainActivity CRLF uyarısı sürüyor.
Cihaz kurulumu veya görsel/TalkBack/terminal kabulü yapılmadı; bu sonuçlar
cihaz etkileşimlerini veya tüm yeniden yazımın tamamlandığını kanıtlamaz.

## Android uygulaması geliştirme turu — 14 Aralık 2026

- `ToolsActivity`: dışa kapalı ayrı araç çalışma alanı; 33 araç için giriş,
  seçici, açık pano okuma/kopyalama, sonuç zincirleme ve temizleme. Dönüşüm
  tek arka plan işçisinde; aynı anda bir işlem, hata halinde önceki sonuç korunur.
  Metinler saved-state'e yazılmaz; ekran dönüşünde aynı Activity korunur.
  Sistem/IME insets ayrılır; tüm işlem düğmeleri en az 48dp.
- Ana Kur sayfasından ve Ayarlar → Veri bölümünden araçlara erişim.
- Uygulama içinde makro arama/oluşturma/çok satırlı düzenleme/yeniden adlandırma,
  saf parser ile adım inceleme ve onaylı silme. Düzenleyici makroyu yürütmez.
- Kısayol kaydına dokunarak çok satırlı düzenleme ve yeniden adlandırma;
  eklemede çakışma uyarısı, silmede onay; aksan toleranslı arama.
- `NamedTextModel.update`: çakışmayı ve bozuk güncellemeyi reddeder, sıralamayı
  korur ve kapasite doluyken yeniden adlandırmayı tek kayıt yazımıyla destekler.
  Makro/kısayol adaptörleri tek persist kullanır.
- Geri yükleme, makro/kısayol bölümlerinde 500 üstü kayıtları ve baş/son boşluklu
  adları tüm depoları değiştirmeden önce reddeder; sessiz kırpma önlenir.
- Ana uygulama pano ekranı gizli modda içeriği göstermez; mini işlem hedefleri
  48dp; form etiketleri ve NO_PERSONALIZED_LEARNING bayrakları eklendi.
- Ana sekme saved-state ile korunur; metin taslakları bilinçli olarak kopyalanmaz.

Doğrulama: 110 JVM testi, sıfır hata/başarısızlık; lint sıfır hata/15 uyarı;
debug, release ve Android test APK derlemesi başarılı. `ToolsActivityTest`
hesap makinesi sonucunu ve girişin korunmasını gerçek Activity üzerinden
kontrol etmek için eklendi; derlendi ancak cihazda çalıştırılmadı.
Debug APK 1.312.146 bayt; release APK 197.057 bayt. `git diff --check` başarılı
(önceden mevcut CRLF uyarısı sürüyor). Yeni bağımlılık/ağ izni/bastırma yok.
Cihaz görsel/TalkBack/yatay ekran kabulü ve tüm yeniden yazım tamamlanmadı.

## Klavye gezinme ve silme turu — 14 Aralık 2026

- Dördüncü araç satırı NAV: SEL, All/Copy/Cut/Paste/Undo/Redo, Tab ve dört ok.
  Mevcut üç sayfa korunur, döngü dört sayfaya genişler; tüm satırlar 13 tuştur.
- SEL yalnız gezinme tuşlarına Shift meta ekler; boşluk üzerinde imleç hareketi
  de desteklenir. Yeni editör, panel değiştirme, yazma/silme ve doğrudan metin
  ekleme modu kapatır. Durum satırı SEL gösterir. Yerel editör işlemi başarısız
  olursa kullanıcıya bildirilir; uygulama metin geçmişini ayrıca depolamaz.
- Saf `TextDeletion`: yaygın ZWJ dizileri, ten rengi, bölgesel bayrak çiftleri,
  varyasyon/aksan/tuş işaretleri ve CRLF; tam Unicode grafem segmentasyonu
  iddiası yok. Normal Backspace en fazla 256 birim çevre okur; terminalde
  geleneksel DEL tuş olayı korunur. Composing silme de aynı yardımcıyı kullanır.
- Ctrl/Alt+Backspace sondaki boşluklarla önceki sözcüğü siler; swipe yolunun
  touch-down sonrası boşlukta durma davranışı korunur. Çevre penceresi 1.024.
- Komut paneline AÇILIM sekmesi ve genel aramaya kayıtlı kısayollar eklendi;
  metin aynen eklenir, parola alanlarında engellenir.
- NAV eylemleri için Türkçe/İngilizce erişilebilir adlar eklendi. Skill:
  better-accessibility; gerçek TalkBack incelemesi yapılmadı.

Doğrulama: 117 JVM testi, 0 başarısızlık; lint 0 hata/15 uyarı; debug/release
ve Android test APK derlemeleri başarılı. Eklenen cihaz testleri birleşik emoji
ve Ctrl+Backspace içindir; yalnız derlendi, cihazda çalıştırılmadı.
Debug APK 1.231.779 bayt; release APK 198.493 bayt (yalnız güncel çıktı ölçümü).
Yeni bağımlılık/ağ izni/baseline/bastırma yok. Gerçek cihaz, terminal ve seçim
uyumluluğu kabulü açık; yeniden yazımın tamamlandığı iddia edilmez.

## Kod düzenleme turu — 14 Aralık 2026

- Beşinci araç sayfası MOD; 13 tuşluk yapı korunur. Seçim sarma (altı tür),
  çoğaltma, yorum, girinti, satır seçme/silme. Komut panelinde DÜZENLE sekmesi
  aynı işlemleri tam metinli düğmelerle sunar. Erişilebilir tuş adları eklendi.
- `CodeEditing.lineSpan`, `deleteLine`, `surround`: Android'den bağımsız,
  satır sınırı/CRLF/boş satır/Unicode/sarma testleriyle doğrulanan yardımcılar.
- Çoğaltma sentetik Home/End seçimine bağlı değil. Tam mantıksal satır
  alınamazsa yazmaz; seçim varsa seçim iki kez yazılır. Silme/çoğaltma/sarma
  terminal ve parola alanlarında kapalı; indent/dedent parola alanında kapalı.
- Satır yorumlama delete işlemi başarısızsa metin eklemez; imleç UTF-16
  mutlak konumla korunur, desteklenmezse kod noktası sayımlı ok fallback'i var.
- Çevre okuma iki yönde 4.096 birim; sarma/çoğaltma seçimi en fazla 32.000.
  Bu değişiklikler tüm editörlerde atomiklik veya geri alma garantisi vermez.

Doğrulama: 124 JVM testi, 0 başarısızlık; lint 0 hata/15 uyarı; debug/release
ve Android test APK derlemeleri başarılı. Debug 1.236.179 bayt, release 201.109
bayt. Gerçek cihaz/TalkBack/terminal kabulü yapılmadı; cihaz testleri yalnız
derlendi. Bağımlılık/ağ izni/baseline/bastırma eklenmedi.

## Kelime önerisi turu

- `LanguageModel.suggestions`: önce tam önek, sonra en az üç harflik Türkçe
  ASCII öneği, sonra tek düzenleme uzaklığındaki adaylar. Tam kelime de adaydır.
  Kişisel frekans ve öğrenilmiş önceki-kelime çiftleri aynı aday katmanında
  sıralamayı etkiler; popüler hatalı eşleşme tam öneği geçmez.
- Komşu harf yer değiştirme uzaklıkta tek işlem sayılır; ilk harf hataları
  da önerilebilir. NFC normalizasyonu eşdeğer Unicode yazımları birleştirir.
- Otomatik düzeltme en fazla tek işlem; aynı uzaklık/frekans/uzunluktaki iki
  aday arasında otomatik karar yok. İki hatalık önceki otomatik değiştirme
  kaldırıldı; öneri toleransı otomatik düzeltme garantisi değildir.
- Cümle sonu noktalama, Enter ve çift boşlukla nokta önceki kelime bağlamını
  sıfırlar. Öneri yenileme/seçme noktasında gizli mod/alan/ayar kontrolü eklenir.
- Eski öğrenilmiş kelime/ikili kayıt biçimi korunur; yeni bağımlılık veya ağ yok.

Doğrulama: 133 JVM testi geçti; lint 0 hata/15 uyarı, debug/release başarılı.
Yeni dokuz test bağlam, Türkçe karakter, harf değişimi, belirsizlik, giriş
sınırı ve Unicode davranışını kapsar. Cihazda yazma gecikmesi/öneri doğruluğu
ölçülmedi; genel dil modeli veya tüm Türkçe ekleri kapsama iddiası yok.

## Önceki araştırmalar

- `find-skills`: skills.sh ve CLI üzerinden Android/Kotlin/test/güvenlik araştırması.
- `constraint-driven-development`: kullanıcıyla kalite barı ve kademeli kontroller.
- `minimax-ai/skills/android-native-dev`: yaklaşık 2.900 kurulum, 14.000 yıldız;
  skills.sh üzerinde üç tarama geçer. Proje dışındaki geçici dizine kuruldu ve
  talimatları okundu. Derleme, yaşam döngüsü ve erişilebilirlik ilkeleri kullanılır;
  Compose/AndroidX bağımlılık şablonları bu projeye taşınmaz.
- `Jeffallan/claude-skills/kotlin-specialist`: araştırıldı; güvenlik taraması
  başarısızlığı ve kullanılan sürümle ilgisiz tavsiyeler nedeniyle kurulmadı.
- Az kullanılan mobil güvenlik/test paketleri otomatik yüklenmedi. Skill sayısı
  kalite ölçütü değildir; kaynak incelemesi olmadan script çalıştırılmaz.
