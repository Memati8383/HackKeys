# HackKeys · Yayın Yol Haritası (v5.1)

Bu belge, HackKeys'i halka açık bir "hacker klavyesi" olarak yayınlamadan önce
kapatılması gereken tüm işleri uçtan uca listeler. Her madde uygulanıp
doğrulandıkça işaretlenir.

## İlkeler

- **Sıfır üçüncü parti bağımlılık** korunur (test bağımlılığı APK'ya girmez).
- **Ağ izni yok** politikası korunur.
- Değişiklikler mevcut mimariye (Layouts → KeyCanvas → HackIme → TextEngine)
  uygun, küçük ve geri alınabilir olur.
- README, docs ve ekran görüntüleri dışarıda üretildiği için commit edilmez;
  kod/manifest/test dosyaları commit edilir.

## Faz 0 · Güvenlik ağı

- [x] Mevcut `git status` ve derleme durumunu doğrula.
- [x] Değişiklik öncesi temiz bir `assembleDebug` al.
- [x] Dış dosyaları (README, docs, ekran görüntüleri) commit dışında tut.

## Faz 1 · Gizlilik ve güvenlik (P0)

- [x] `allowBackup=false`; `fullBackupContent="false"` ve
      `dataExtractionRules` ile bulut yedeği ve cihaz transferi kapatıldı.
- [x] `usesCleartextTraffic=false` (savunma katmanı).
- [x] Ses tanımaya `EXTRA_PREFER_OFFLINE=true` eklendi.
- [x] Ses paneli açılışında otomatik dinleme kaldırıldı; yalnızca DİNLE ile başlar.
- [x] Ses tanımanın sistem motorunu (ve olası bulutu) kullanabileceği UI'da yazıyor.
- [x] Pano geçmişi anahtarı (`clipHistory`) eklendi; parola alanlarında kayıt yok.
- [x] Pano panelinde geçmiş kapalıyken bilgilendirme gösteriliyor.
- [x] `LICENSE` (MIT) dosyası repoya eklendi.

## Faz 2 · Giriş doğruluğu (P1)

- [x] `onUpdateSelection` ile composing durumu imleçle senkronize edildi.
- [x] Backspace ve kelime silmede metin seçimini destekliyor.
- [x] Pano ve kısayol depoları `onStartInputView` anında yenileniyor (`reload`).
- [x] Öneri sonrası boşluk/çift boşluk davranışı düzeltildi.
- [x] Türkçe özel harflere (`ğ ü ö ş ç`) uzun basış alternatifleri eklendi.
- [x] Terminal algılama bilinen terminal/SSH paketleriyle genişletildi.
- [x] Sürüm bilgisi `BuildConfig.VERSION_NAME`'den okunuyor.

## Faz 3 · Erişilebilirlik

- [x] `KeyCanvas` için `AccessibilityNodeProvider` ile sanal tuş düğümleri.
- [ ] TalkBack explore-by-touch (`dispatchHoverEvent`) desteği — sanal ağaç var;
      parmakla gezinme ayrı bir turda eklenecek.
- [x] Tuş tıklama/uzun tıklama/odak aksiyonları (`performAction`).
- [x] Satır/katman değişiminde erişilebilirlik içeriği güncelleme.

## Faz 4 · Yerelleştirme tutarlılığı

- [x] `HackIme` içine `s(tr, en)` yardımcı fonksiyonu eklendi.
- [x] Ses paneli metinleri (durum, hata, DİNLE/DUR, not).
- [x] Klavye içi ayar sekmeleri ve bölüm başlıkları.
- [x] Pano/komut/emoji panel başlıkları.

## Faz 5 · Dokümantasyon ve repo

- [x] Bu `ROADMAP.md` dosyasını oluştur.
- [ ] README gizlilik bölümünü gerçekle uyumlu hale getir — README dışarıda
      üretildiği için **commit edilmedi**; yayın öncesi elle senkronlanmalı.
- [ ] README metrik/sekme sayılarını güncelle — aynı gerekçeyle commit dışı.
- [x] `LICENSE` dosyasını doğrula.

## Faz 6 · Test ve CI

- [x] `Layouts` ve `Keys` için birim testleri eklendi.
- [x] CI'a `testDebugUnitTest` ve `lintDebug` adımları eklendi.
- [x] Yerel `testDebugUnitTest` ve `lintDebug` başarılı.

## Faz 7 · Derleme, cihaz testi, teslim

- [x] `assembleDebug` derlendi.
- [x] APK cihaza kuruldu (GQ59BMXW4DAU5LPV), IME seçildi.
- [x] Duman testi: yazma (`ase`), çift boşluk → nokta (`ask. `), çökme yok.
- [ ] Değişiklikleri Türkçe commit mesajlarıyla commit et.
- [ ] `main` dalına push et ve CI'ı doğrula.

## Faz 8 · Mağaza / yayın hazırlığı (manuel)

- [ ] "Hacker Keyboard" adı/markası kararını netleştir (isim çakışması riski).
- [ ] Gizlilik politikası URL'si ve Play Data Safety formu.
- [ ] Release imzalama anahtarı ve `bundleRelease` derlemesi.
- [ ] Mağaza metinleri, ekran görüntüleri ve sürüm notları.

## Bilinen sınırlar (bilinçli olarak ertelenenler)

- Pano geçmişi düz `SharedPreferences`'ta; AndroidX olmadığı için
  `EncryptedSharedPreferences` eklenmedi. Yedekleme kapalı ve parola alanları
  hariç tutuldu; ileride şifreleme düşünülebilir.
- Sözlük taraması hâlâ O(n); kelime sayısı çok artarsa trie gerekir.
- TalkBack için sanal düğüm ağacı var, parmakla keşif modu yok.
- Release derlemesi küçültülmüyor ve imzalanmıyor; mağaza için ayrı iş.
