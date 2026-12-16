# Öneri motoru geliştirme ve denetimi — 14 Aralık 2026

## Faz A

Üç ana hata için `AuditRegressionTest` önce çalıştırıldı: **3 tests completed,
3 failed** (`audit-red.txt`). Bağlamlı `LanguageModel.decide`, seed/kişisel
kanıt toplama ve sınırlı Türkçe isim çekimi sonrasında aynı üç test geçti
(`audit-green.txt`). Ardından bigram dil ayrımı testi önce başarısız oldu
(`audit-language-red.txt`), etiketli kayıt değişikliğinden sonra geçti
(`audit-language-green.txt`). Ek uyumu testiyle toplam beş yeni test var.

Ekran ve boşluk `TextEngine.decide` üzerinden aynı çekirdek fonksiyonuna gider.
Morfoloji; isim kökü, çoğul, 1./2. çoğul iyelik ve ayrılma durumunu üretir;
yalnız kitap -> kitab yumuşaması leksik olarak tanımlıdır. Genel Türkçe
çözümleyici değildir. Tanınan biçimler otomatik değiştirmeden korunur;
önerilerde aynı biçimin üretileceği garantisi verilmez.

Commitler oluşturulmadı: ilgili çekirdek dosyaları önceki çalışma ağacından
izlenmeyen dosyalardır; önceki çalışmayı bu turun değişikliği olarak commit
etmekten kaçınıldı. Kullanıcının ayrı commit koşulu karşılanmadı.

## Cihaz koşusu ve düzeltmeler (aynı gün, devam)

Telefon bağlandı (`2201116TG`, Android 13 / API 33). Kurulu paket imzası debug
anahtarıyla eşleşti (SHA-256 `142ebe…98f8`), bu yüzden kurulum engeli kalktı.

Cihaz testleri beş turda çalıştırıldı; her test 60 sn sınırla ayrı koşuldu,
emoji testi en sona bırakıldı:

| Tur | Sonuç | Ana bulgu |
|---|---|---|
| 1 | 8 geçti / 10 kaldı / 1 takıldı | Test düzeneği kusurları: yanlış katman adı, telefon alanında boşluk tuşu bekleme, erişilebilirlik önbelleği, editör yeniden kullanımı |
| 2 | 9 geçti / 11 kaldı | İlk dokunuşlar klavye animasyonu sırasında eski koordinatlara gidiyordu |
| 3 | 18 geçti / 2 kaldı | Uzak `InputConnection` yazmayı uygulamasa da `true` dönebiliyor |
| 4 | 19 geçti / 1 kaldı | Geçiş sırasında eski IME penceresi görünür kalıyor; tuşlar yanlış pencerede bulunuyordu |
| 5 | **20/20 geçti**, emoji testi ayrıca **OK (1 test)** | — |

Test düzeneği düzeltmeleri (klavye davranışı değişmedi): önceki editörü kapatma,
sayısal/telefon alanında doğru tuşu bekleme, `katman ?123` ile doğru sembol
katmanı, `uiAutomation.clearCache()`, açılış sonrası 700 ms yerleşme beklemesi ve
her dokunuştan önce tuş sınırlarının üç kez sabit kalmasının doğrulanması ve
tuş ararken yalnız `dev.hackkeys` paketli IME penceresinin kabul edilmesi.
Son madde, `ime set` geçişinde eski klavyenin (Gboard) penceresine dokunulmasını
engeller; çoklu dokunma testi bu yüzden ilk harfi kaybediyordu. Emoji testinin
takılması da bu düzenle düzeldi; test beklentileri değiştirilmedi.

Ürün hatası düzeltmesi: `ComposingSync` + `HackIme.resyncCurrentWord`,
`commitApplied`. Yazma sonrası editörün gerçek metni geri okunur; eşleşmezse
yerel kelime editördeki metne göre düzeltilir ve reddedilen kelime bitirme
sonraki tuşta yeniden denenir. Şifre/okunamayan alanlarda geri okuma yapılmaz.

Dil/sözcük düzeltmeleri: öğrenilen sözcükler ve bigramlar `tr:`/`en:` etiketli;
`WordContext` kesme işaretli bağlamı editör metninden okur; geçerli Türkçe
çekimli biçim kendisi olarak önerilir. Kanıt: `AuditRegressionTest` içindeki
`learnedWordsDoNotLeakAcrossLanguages`, `contractionsProvideContext`,
`validInflectedWordIsOfferedAsItself`.

Doğrulama:

```text
Tests=191 Failures=0 Errors=0 Skipped=0
Warning=15   (lint: 0 hata)
BUILD SUCCESSFUL  (test + lint + debug + release + androidTest APK)
app-debug.apk=1382287 bytes   app-release.apk=224733 bytes
```

Cihaz sonucu: `audit-device-resume.txt` (20/20), emoji: `audit-emoji.txt`
(OK 1 test).

### Hâlâ karşılanmayan koşullar

`golden_set.tsv` (150 TR + 150 EN) ve koşucusu yok; doğruluk yüzdesi verilmez.
10k/dil frekanslı sözlük, şifreli kişisel depo, %80 kapsam ve boşluk dışı tek
dokunuşlu geri alma tamamlanmadı. Cihazda p50/p95 gecikme, bellek ve 10 dakika
pil ölçümü yapılmadı. Cihaz testleri geçti; bu, öneri doğruluğunun ölçüldüğü
anlamına gelmez ve 10/10 iddiası kurulmaz.

## Faz B (bu noktada kaynak değiştirilmedi)

- `gradlew.bat test --console=plain`: BUILD SUCCESSFUL in 3s;
  50 actionable tasks: 6 executed, 44 up-to-date (`audit-test.txt`).
- Debug XML toplamı: **185 test / 0 failure / 0 error / 0 skipped**.
- `gradlew.bat :app:connectedAndroidTest --console=plain`: BUILD FAILED;
  `DeviceException: No connected devices!` (`audit-connected.txt`).
- Lint + debug/release build: BUILD SUCCESSFUL in 16s;
  94 actionable tasks: 19 executed, 75 up-to-date (`audit-build.txt`).
- Önceki örnekler `tools/audit-reproductions.jsh` ile tekrar çalıştırıldı;
  ham çıktı `audit-reproductions.txt`. Java çağrılarına Kotlin default
  argümanı yerine açık null verildi; davranış girdileri değiştirilmedi.
- Geçerli dildeki `some cat cut` sözlüğünde bağlamlı sonuç:
  `visible=[cut, cat] decision=Decision(suggestions=[cut, cat], correction=cut)`
  (`audit-context.txt`). Eski `cat cut` örneğinde `some` sözlükte olmadığı
  için hazır bağlam filtrelenir; tek başına bu eski örnek yeterli kanıt değildir.
- Dört Türkçe biçimin korunması JVM Unicode testinde doğrulandı.
  PowerShell -> jshell örneğinde Türkçe ı karakterleri ? olarak taşındığından
  `audit-context.txt` içindeki iki kitap biçimi geçerli dil kanıtı değildir.

## Açık kalan bulgular

Bu bölümdeki 1–3 numaralı bulgular sonraki turda düzeltildi; kanıtları aşağıda.

1. ~~Öğrenilmiş sözcük havuzu dil etiketsiz.~~ Düzeltildi: yeni kayıtlar `tr:`/`en:`
   etiketli; `learnedCount`, öneri, düzeltme, glide ve bigram yolları dile göre
   süzülüyor. Eski etiketsiz kayıtlar her iki dilde okunmaya devam ediyor.
   Kanıt: `AuditRegressionTest.learnedWordsDoNotLeakAcrossLanguages`
   (Türkçe öğrenilen `merhaba` İngilizce listede yok, snapshot sonrası da yok).
2. ~~Kesme işaretli önceki kelime tanınmıyor.~~ Düzeltildi: `WordContext`
   bağlamı editör metninden okuyor; `don't ` ve `Ankara'da ` bağlam sayılıyor,
   sondaki `hello' ` noktalama olarak ayrılıyor.
   Kanıt: `AuditRegressionTest.contractionsProvideContext`.
3. ~~Morfolojik koruma var ama aynı biçim önerilmiyor.~~ Düzeltildi: geçerli
   çekimli biçim kendisi olarak aday ekleniyor; başka kişi eki öneri olarak
   dayatılmıyor. Kanıt: `AuditRegressionTest.validInflectedWordIsOfferedAsItself`.
4. Denetimde regresyon testinin `some` sözcüğünü içermemesi saptandı;
   bağlamlı davranış ayrıca JShell ile doğrulandı, test Faz B'de değiştirilmedi.
5. Yeni karar fonksiyonu öneri yenilenirken düzeltme adaylarını da hesaplıyor;
   ek maliyet gerçek cihazda ölçülmedi.

## Karşılanmayan kabul koşulları

300 satırlık bağımsız `golden_set.tsv` ve koşucusu yok; doğruluk yüzdesi
verilmez. 10k/dil frekanslı sözlük, şifreli kişisel depo, %80 kapsam,
boşluk dışı tek dokunuşlu geri alma ve yeni E2E akışı tamamlanmadı.
Cihaz bulunmadığı için p50/p95, bellek ve 10 dakika pil ölçümü yok.
12 kategorinin tamamı için dosya/satır + test adı + çıktı üçlüsü oluşturulmadı;
kanıtsız kategoriye sayısal puan ve ağırlıklı genel puan verilmez.
10/10 veya 'tavan tetikleyicisi yok' iddiası yapılmaz.
