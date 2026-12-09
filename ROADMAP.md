# HackKeys · Yayın Yol Haritası (v5.2)

Bu belge, HackKeys'i halka açık bir "hacker klavyesi" olarak yayınlamadan önce
kapatılması gereken tüm işleri uçtan uca listeler. Her madde uygulanıp
doğrulandıkça işaretlenir. Faz 0–7 tamamlandı; Faz 8 mağaza sürecidir;
Faz 9–15 yayın öncesi cila ve sertleştirme işleridir ve tamamlanmıştır.

## İlkeler

- **Sıfır üçüncü parti çalışma zamanı bağımlılığı** korunur; yalnızca
  `testImplementation("junit:junit:4.13.2")` vardır ve APK'ya girmez.
- **Ağ izni yok** politikası korunur; `INTERNET` eklenmez.
- `android.useAndroidX=false` korunur; AndroidX bileşeni kullanılmaz.
- Değişiklikler mevcut mimariye (Layouts → KeyCanvas → HackIme → TextEngine)
  uygun, küçük ve geri alınabilir olur.
- README ve docs kodla birlikte sürümlenir; tanıtım görselleri ayrı commit'te
  eklenir.
- Kod, manifest, test ve CI dosyaları küçük ve tek konulu commit'lerle ilerler.
- Commit mesajları Türkçe ve tek konu odaklıdır.

## Durum tablosu

| Faz | Konu | Öncelik | Durum |
|-----|------|---------|-------|
| 0 | Güvenlik ağı | — | Tamam |
| 1 | Gizlilik ve güvenlik | P0 | Tamam |
| 2 | Giriş doğruluğu | P1 | Tamam |
| 3 | Erişilebilirlik temeli | P1 | Tamam |
| 4 | Yerelleştirme temeli | P2 | Tamam |
| 5 | Dokümantasyon ve repo | P2 | Tamam |
| 6 | Test ve CI | P1 | Tamam |
| 7 | Derleme, cihaz testi, teslim | P0 | Tamam |
| 8 | Mağaza / yayın (manuel) | P1 | Hazırlık tamam |
| 9 | Parola alanı izolasyonu | P0 | Tamam |
| 10 | Erişilebilirlik derinleştirme | P1 | Tamam |
| 11 | Yerelleştirme tutarlılığı | P2 | Tamam |
| 12 | Görsel cila | P2 | Tamam |
| 13 | UX iyileştirmeleri | P2 | Tamam |
| 14 | Yayın hazırlığı (R8/imza/CI) | P1 | Tamam |
| 15 | Doğrulama ve teslim | P0 | Tamam |

---

## Faz 0 · Güvenlik ağı (tamamlandı)

- [x] Mevcut `git status` ve derleme durumunu doğrula.
- [x] Değişiklik öncesi temiz bir `assembleDebug` al.
- [x] Dış dosyaları (README, docs, ekran görüntüleri) ayrı hazırla; yayın
      öncesinde tek docs commit'iyle ekle.

## Faz 1 · Gizlilik ve güvenlik (P0, tamamlandı)

- [x] `allowBackup=false`, `fullBackupContent="false"` ve
      `dataExtractionRules` ile bulut yedeği ve cihaz transferi kapatıldı.
- [x] `usesCleartextTraffic=false`.
- [x] Ses tanımaya `EXTRA_PREFER_OFFLINE=true`; otomatik dinleme yok.
- [x] Sesin sistem motorunu (ve olası bulutu) kullanabileceği arayüzde yazıyor.
- [x] Pano geçmişi anahtarı; parola alanlarında ve `IS_SENSITIVE` içerikte kayıt yok.
- [x] Pano panelinde geçmiş kapalıyken bilgilendirme.
- [x] `LICENSE` (MIT).

## Faz 2 · Giriş doğruluğu (P1, tamamlandı)

- [x] `onUpdateSelection` ile composing/imleç senkronizasyonu.
- [x] Backspace ve kelime silmede metin seçimi desteği.
- [x] Pano/kısayol depolarının `onStartInputView` anında yenilenmesi.
- [x] Öneri sonrası boşluk ve çift boşluk davranışı.
- [x] Türkçe özel harflere uzun basış alternatifleri.
- [x] Terminal paket listesi ve `BuildConfig.VERSION_NAME`.

## Faz 3 · Erişilebilirlik temeli (P1, tamamlandı)

- [x] `KeyCanvas` için `AccessibilityNodeProvider` ile sanal tuş düğümleri.
- [x] TalkBack explore-by-touch (`dispatchHoverEvent`).
- [x] Tıklama/uzun tıklama/odak aksiyonları (`performAction`).
- [x] Satır/katman değişiminde erişilebilirlik içeriği güncelleme.

## Faz 4 · Yerelleştirme temeli (P2, tamamlandı)

- [x] `HackIme` ve `MainActivity` içine `s(tr, en)` yardımcıları.
- [x] Ses paneli, klavye içi ayarlar, pano/komut/emoji başlıkları.

## Faz 5 · Dokümantasyon ve repo (P2, tamamlandı)

- [x] README sıfırdan yazıldı.
- [x] `docs/` altında 8 Türkçe belge.
- [x] Bağlantılar ve görsel yolları doğrulandı.
- [x] README/docs hazırlandı ve yayın öncesi docs commit'iyle depoya eklendi.

## Faz 6 · Test ve CI (P1, tamamlandı)

- [x] `Layouts`, `Keys` ve `InputRules` birim testleri (16 test).
- [x] CI'da `testDebugUnitTest` ve `lintDebug`.
- [x] Yerel test/lint/derleme başarılı.

## Faz 7 · Derleme, cihaz testi, teslim (P0, tamamlandı)

- [x] `assembleDebug`, cihaza kurulum, IME seçimi.
- [x] Duman testi: yazma, çift boşluk → nokta, çökme yok.
- [x] Türkçe commit'ler, `main` push, CI başarılı.

---

## Faz 8 · Mağaza / yayın hazırlığı (manuel)

- [x] "Hacker Keyboard" adı/markası kararı: ad **HackKeys**; README'de
      Hacker's Keyboard ile bağlantılı olmadığı yazılı.
- [x] Gizlilik politikası URL'si (GitHub'daki `docs/GIZLILIK.md`) ve Play
      Data safety yanıtları hazır.
- [x] Release imzalama anahtarı (`signing/hackkeys-release.jks`, depo dışı) ve
      `bundleRelease` derlemesi.
- [x] GitHub'daki sürüm `v5.2.0` etiketi + imzalı APK/AAB ile yenilendi
      (eski `v5.0.0` debug önizlemesi arşivde kaldı).
- [x] Mağaza metinleri, ekran görüntüleri, ikon, öne çıkan görsel ve sürüm
      notları (`docs/MAGAZA.md`).
- [ ] Play Console hesabı, AAB yüklemesi ve üretim yayını.

> Not: Faz 14 imza **iskeletini** hazırlar; gerçek anahtar, mağaza metinleri ve
> yükleme bu fazda yapılır. Yüklemeyi yalnızca hesap sahibi yapabilir.

---

## Faz 9 · Parola alanı izolasyonu (P0)

Amaç: Pano korunuyordu; aynı korumayı yazım motoruna da yaymak.

- [x] `core/InputRules.kt` saf yardımcıyı ekle:
      `isPasswordType(type)`, `isNumericType(type)`.
- [x] `isPasswordType` metin, görünür, web ve **sayısal PIN** varyantlarını kapsasın.
- [x] `HackIme` parola alanında öneri çubuğunu göstermesin.
- [x] `commitSpace` parola alanında otomatik düzeltme ve kısayol açılımı yapmasın.
- [x] `commitSpace` / `finalizeWord` / glide parola alanında sözlüğe yazmasın.
- [x] `IME_FLAG_NO_PERSONALIZED_LEARNING` bayrağına saygı göster.
- [x] `KeyCanvas.glideEnabled` parola alanında kapansın.
- [x] `InputRulesTest`: metin/görünür/web parola, sayısal PIN, normal metin,
      sayı, telefon, tarih kombinasyonları.
- [x] **Kabul:** parola alanında öneri/otomatik düzeltme/öğrenme/glide yok;
      testler yeşil; mevcut 12 test bozulmuyor.

## Faz 10 · Erişilebilirlik derinleştirme (P1)

Amaç: TalkBack'in anahtarları, tema/dil seçicilerini ve satırları doğru okuması.

- [x] `HkSwitch`: `android.widget.Switch` rolü, `isCheckable`, `isChecked`,
      etiket (`contentDescription`) ve durum değişiminde erişilebilirlik olayı.
- [x] `HkSwitch` kullanan tüm satırlarda (`MainActivity.toggle`,
      `HackIme.toggleRow`) etiketi bağla.
- [x] `MainActivity.segment`: her hücreye `contentDescription` + `isSelected`.
- [x] Dil seçici: "Türkçe" / "English"; tema seçici: "Açık/Koyu/Otomatik tema".
- [x] Tema kartlarına "<ad> teması" + seçili durumu.
- [x] Vurgu renk noktalarına "Varsayılan vurgu" / "Vurgu rengi #..." + seçili.
- [x] `Ui.kt` içine `View.buttonRole(label)` yardımcısı (Button rolü).
- [x] Çekmece satırları, adım kartları, pano satırı ve alt sekmelere uygula.
- [x] Pano "×" düğmesine "Kaldır" etiketi.
- [x] **Kabul:** TalkBack anahtarları "açık/kapalı" okur; dil/tema seçicileri
      etiketlidir; tıklanabilir satırlar düğme olarak duyurulur.

## Faz 11 · Yerelleştirme tutarlılığı (P2)

- [x] `HackIme.buildToolbar` araç çubuğu `desc` listesini `s(tr, en)` ile üret.
- [x] `KeyCanvas`'a `uiLang` alanı ekle; `configureCanvas` beslesin.
- [x] `KeyCanvas.describeKey` tüm sabit İngilizce metinleri yerelleştir
      (space/enter/backspace/shift/control/alt/emoji/katman).
- [x] Sabit metin taraması: `grep` ile kalan TR/EN dışı literal kontrolü.
- [x] **Kabul:** İngilizce arayüzde Türkçe TalkBack metni kalmaz; Türkçe
      arayüzde "space/enter" yerine Türkçe okunur.

## Faz 12 · Görsel cila (P2)

- [x] `MiniKeyboardView` tuşlara `palette.line` sınırı çizsin.
- [x] `Paper` ve `Solar` paletlerinde `line` biraz güçlensin.
- [x] `KeyCanvas` açık tema sınırını `blend(line, text, 0.10f)` yap.
- [x] İpucu/footer metinlerinin alfa değerlerini 210–225 aralığına çek.
- [x] Öneri şeridinde yazılan kelimeyi accent yerine nötr renkte göster.
- [x] Tek el genişliğini %92 → %86.
- [x] Komut kategori gliflerini kaldır; chip yalnızca kategori adını göstersin.
- [x] Komut sekmelerine sağ kenar fade'i ekle (kaydırılabilirlik ipucu).
- [x] **Kabul:** Paper/Solar önizlemeleri görünür; küçük metin okunur;
      komut şeridinde devamı olduğu anlaşılır.

## Faz 13 · UX iyileştirmeleri (P2)

- [x] Boşluk tuşu uzun basışı (≈520 ms) TR/EN düzenini değiştirsin.
- [x] Uzun basışta `onFeedback` ve `rebuild`; `longPressed` boşluk yazımını engeller.
- [x] KULLANIM/SSS belgelerine boşluk uzun basışını ekle.
- [x] **Kabul:** Boşluk basılı tutulunca düzen değişir, boşluk yazılmaz,
      imleç kaydırma ile çakışmaz.

## Faz 14 · Yayın hazırlığı (P1)

- [x] `release` için `isMinifyEnabled=true`, `isShrinkResources=true`.
- [x] `proguard-rules.pro`: IME servisi ve gerekli özel bileşen keep'leri.
- [x] `keystore.properties` varsa release imza yapılandırmasını kullan;
      yoksa imzasız derleme üret (sır commit edilmez).
- [x] `.gitignore`'a `keystore.properties` ve `*.jks` ekle.
- [x] CI'a `:app:assembleRelease` adımı ekle.
- [x] **Kabul:** `assembleRelease` başarılı; imzasız/imzalı APK üretilir;
      debug akışı etkilenmez.

## Faz 15 · Doğrulama ve teslim (P0)

- [x] `gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
- [x] `gradlew :app:assembleRelease`.
- [x] Cihaz duman testi: klavye açılışı, yazma, çift boşluk, öneri, pano,
      komut, emoji, ses paneli, düzen değiştirme.
- [x] Parola davranışını statik + birim testle doğrula (cihazda parola alanı yok).
- [x] Türkçe commit'ler; README/docs ayrı docs commit'iyle depoda.
- [x] (Opsiyonel) `main` push + CI doğrulaması.
- [x] **Kabul:** tüm komutlar yeşil, cihazda çökme yok, commit geçmişi temiz.

---

## Doğrulama matrisi

| Kontrol | Komut / yöntem | Beklenen |
|---------|----------------|----------|
| Birim testler | `:app:testDebugUnitTest` | 16 test, 0 hata |
| Lint | `:app:lintDebug` | Yeni hata yok |
| Debug derleme | `:app:assembleDebug` | Başarılı |
| Release derleme | `:app:assembleRelease` | Başarılı |
| İzinler | `aapt dump permissions` | Yalnızca RECORD_AUDIO + VIBRATE |
| Ağ | manifest taraması | `INTERNET` yok |
| Yedek | manifest | `allowBackup=false` |
| Cihaz | `adb install -r` + duman testi | Çökme yok |

## Commit planı

1. `guvenlik: parola alanlarinda oneri, otomatik duzeltme ve ogrenmeyi kapat`
2. `erisilebilirlik: anahtar, tema ve dil secicilerine TalkBack destegi ekle`
3. `erisilebilirlik: klavye etiketlerini arayuz diline gore yerellestir`
4. `gorsel: acik tema kontrasti, serit ipucu ve bosluk etkilesimi`
5. `yayin: release kucultme, imza iskeleti ve CI release adimi`
6. `docs: yol haritasini v5.2 sonuclariyla guncelle`
7. `docs: readme, kullanim belgeleri ve tanitim gorsellerini ekle`
8. `docs: eski sayim, release ve surum kontrolu bilgilerini duzelt`
9. `bakim: ikili dosya ve derleme ciktisi kurallarini duzelt`
10. `docs: readme surum notu ve CI kapsamini guncelle`
11. `bakim: gradle dagitim ozetini sabitle`
12. `docs: surum notu, etiket ornegi ve aapt komutunu duzelt`
13. `docs: pano ve glide davranisini kodla eslestir`
14. `yayin: surum 5.2.0 ve imza klasoru kurali`
15. `docs: magaza metinleri, play gorselleri ve yayin adimlari`

## Son doğrulama (v5.2)

- `:app:testDebugUnitTest`: **16 test, 0 hata** (`InputRulesTest` dahil).
- `:app:lintDebug`: yeni hata yok; yalnızca bilinen `OldTargetApi`/`DrawAllocation` uyarıları.
- `:app:assembleRelease` ve `:app:bundleRelease` başarılı (sürüm 5.2.0 / 520).
- `app-release.apk`: **0,112 MB**, V2 imzalı; yalnızca `RECORD_AUDIO` + `VIBRATE`.
- `app-release.aab`: **0,199 MB** (Play yüklemesi için).
- Cihaz duman testi (SDK 36, 1280×2772): IME seçimi, yazma, öneri, paneller,
  Paper açık tema, boşluk uzun basışıyla QWERTY ↔ Türkçe Q, parola alanı yok.
- Erişilebilirlik: `uiautomator` çıktısında dil/tema hücreleri, tema kartları,
  vurgu noktaları ve alt sekmeler etiketli ve seçili durumu bildiriyor.

## Bilinen sınırlar (bilinçli olarak ertelenenler)

- Pano geçmişi düz `SharedPreferences`'ta; AndroidX olmadığı için
  `EncryptedSharedPreferences` yok. Yedekleme kapalı, parola alanları hariç.
- Sözlük taraması O(n); kelime sayısı çok artarsa trie gerekir.
- TalkBack sanal düğüm ağacı ve parmakla keşif var; tam test TalkBack açık
  cihazda yapılmalı.
- Play Console hesabı, AAB yüklemesi ve inceleme süreci yalnızca hesap sahibi
  tarafından yapılabilir.
