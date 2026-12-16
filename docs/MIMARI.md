# Mimari

HackKeys tek modüllü (`:app`), sıfır çalışma zamanı bağımlılıklı bir Android
uygulamasıdır. Bu belge dosya haritasını, veri akışını, depolama biçimini ve
tasarım kararlarını açıklar.

## Sayılarla

| Ölçü | Değer |
| --- | --- |
| Uygulama Kotlin dosyası | 51 |
| Uygulama kodu | ~10.000 satır (51 Kotlin dosyası) |
| Test dosyası | 31 birim testi dosyası (208 test) + 3 cihaz kabul testi dosyası (23 senaryo) |
| Çalışma zamanı bağımlılığı | 0 |
| minSdk / target / compile | 26 / 36 / 36 |
| Sürüm | 5.3.0 (versionCode 530) |
| Debug APK | ~1 MB |
| Release APK | 226.889 bayt (~0,22 MB, R8, imzalı) |
| Release AAB | 424.659 bayt |
| AGP / Kotlin / Gradle | 8.7.2 / 1.9.24 / 8.14.8 |
| JDK | 17 |

`android.useAndroidX=false` ve `android.nonTransitiveRClass=true` korunur.
Kotlin stdlib dışında hiçbir kütüphane yoktur; testlerde yalnızca JUnit 4.13.2
bulunur ve bu bağımlılık APK'ya girmez.

## Katmanlar

```
┌──────────────────────────────────────────────────────────┐
│ MainActivity            kurulum uygulaması (3 sekme)     │
│   ├─ ui/Chrome, Ui, HkSwitch, WaveView, MiniKeyboardView │
│   └─ sheet'ler: pano, kısayol, hakkında, yedek, onay     │
├──────────────────────────────────────────────────────────┤
│ HackIme : InputMethodService                             │
│   ├─ giriş mantığı, öneri, otomatik düzeltme, kısayol    │
│   ├─ paneller: ayarlar, pano, komut, emoji, ses, tek el  │
│   └─ KeyCanvas.Listener uygulaması                       │
├──────────────────────────────────────────────────────────┤
│ KeyCanvas : View          tek Canvas'ta çizim + jest     │
│ Layouts : object          saf satır/tuş üretimi          │
│ Keys : Key/KeyKind        saf veri modeli                │
├──────────────────────────────────────────────────────────┤
│ core/                                                    │
│   Prefs, Themes, Data, InputRules                        │
│   TextEngine (sözlük + bigram + autocorrect + glide)     │
│   ClipboardStore, SnippetStore                           │
└──────────────────────────────────────────────────────────┘
```

Kural: **saf katmanlar Android'e bağımlı değildir.** `Keys` ve `Layouts`
`android.view.KeyEvent` dışında Android sınıfı kullanmaz; bu yüzden birim
testleri emülatörsüz çalışır.

## Dosya haritası

| Dosya | Sorumluluk |
| --- | --- |
| `ime/Keys.kt` | `Key`, `KeyKind`; tuş fabrikaları (`ch`, `shift`, `backspace`…), sağ taraf bayrağı |
| `ime/Layouts.kt` | Katman başına satır üretimi; sayı/imleç/terminal satırları, tam düzen, 6 araç sayfası, numpad |
| `ime/KeyCanvas.kt` | Çizim, dokunma, uzun basış, aksan popup'ı, glide, erişilebilirlik |
| `ime/HackIme.kt` | `InputMethodService`; metin girişi, paneller, pano dinleyicisi, ses |
| `core/Prefs.kt` | Tüm kalıcı ayarlar; `hackkeys_v5`, tam düzen ve sabit makrolar |
| `core/ModifierState.kt` | Sol/sağ Ctrl–Alt meta bitleri ve durum çipi etiketi |
| `core/PinnedKeys.kt` | Klavyeye sabitlenen makro adları; en fazla 6, `\u0001` ayraçlı |
| `core/InputRules.kt` | Parola/sayısal alan tespiti; öneri ve öğrenme izolasyonu |
| `core/Themes.kt` | 8 palet, vurgu rengi, renk yardımcıları |
| `core/Data.kt` | Aksanlar, sözlük tohumları, komutlar, emoji, varsayılan kısayollar |
| `core/TextEngine.kt` | Öneri, bigram, otomatik düzeltme, glide çözümü, öğrenme |
| `core/ClipboardStore.kt` | Pano geçmişi + sabitler; `hackkeys_clip` |
| `core/SnippetStore.kt` | Tetikleyici → genişleme; `hackkeys_snippets` |
| `MainActivity.kt` | Kurulum/deneme uygulaması, tema, sekmeler, yedekleme |
| `ui/Chrome.kt`, `ui/Ui.kt` | Ortak görünüm yardımcıları, kartlar, düğmeler |
| `ui/HkSwitch.kt` | Özel anahtar (AndroidX `SwitchCompat` yok) |
| `ui/WaveView.kt` | Ses panelindeki canlı dalga formu |
| `ui/MiniKeyboardView.kt` | Kurulum ekranındaki küçük klavye önizlemesi |
| `ui/EmojiFaceView.kt` | Emoji sekmesi simgesi |

## Giriş akışı

1. **Tuş üretimi.** `HackIme.rebuild()` → `Layouts.rows(...)` → `KeyCanvas.setRows()`.
   Girdiler: katman, TR/EN, kompakt, sayı satırı, terminal, imleç satırı, numeric.
2. **Dokunma.** `KeyCanvas` hücreyi bulur (`keyAt`), basılı tutmayı zamanlar,
   aksan popup'ı veya `Listener.onKey` üretir.
3. **Giriş.** `HackIme.onKey`:
   - Harf → `commitText` (composing buffer'ı günceller),
   - `Ctrl` + harf → gerçek `KeyEvent` (`metaCtrl`),
   - Boşluk → kısayol genişletme + otomatik düzeltme + öğrenme,
   - `Enter`/`Backspace`/oklar → `sendKeyEvent` veya özel silme.
4. **Öneri.** `TextEngine.suggestions(prefix, previous)` veya `nextWords`;
   `pickSuggestion` seçimi commit eder ve `lastSpaceAt`'i günceller.
5. **Öğrenme.** Kelime commit edilince `TextEngine.learn`; `onFinishInput` ve
   servis kapanışında `save()` (en fazla 2.500 kelime + 2.500 bigram).

### Composing ve seçim

`onUpdateSelection` her imleç hareketinde çağrılır. Composing bölgesi
kaybolduysa `currentWord` ve `composing` sıfırlanır; böylece kullanıcı imleci
başka yere taşıyınca öneriler eski kelimeye takılı kalmaz. `Backspace` ve
kelime silme önce aktif seçimi siler.

## Çizim ve performans

- Klavye **tek bir `View`**dir; tuş başına View yoktur. View ağacı düz kalır.
- `Paint` nesneleri yeniden kullanılır; `RectF` ve `Path` yalnızca düzen veya
  popup değişiminde oluşturulur, sıcak çizim yolunda ayırma yapılmaz.
- `buildCells()` yalnızca satır/ölçü değişiminde çalışır; dokunma sırasında
  hücre listesi yeniden hesaplanmaz.
- Basılı tuş, aksan popup'ı ve glide izi ayrı `invalidate()` çağrılarıyla
  çizilir; tüm klavye yeniden çizilmez.
- `keyHeightPx`, `gapPx`, `radiusPx` değişimleri `requestLayout()` tetikler.
- Glide izi `glidePoints` listesinde tutulur (başlangıç kapasitesi 64); noktalar
  hareket sırasında eklenir ve parmak kalkınca temizlenir.

## Jestler

| Jest | Uygulama |
| --- | --- |
| Boşlukta kaydır | `spaceAnchorX`; her harf için `onCursorMove(±1)` |
| Sil tuşunu sola kaydır | `backspaceSwipe` → `onBackspaceWord()` |
| Uzun bas | `longPressRunnable` (330 ms) → aksan veya `onLongPress` |
| Boşluğa basılı tut | `longPressRunnable` (520 ms) → `onLongPress` → QWERTY ↔ Türkçe Q |
| Glide | `gliding`, `glidePath`; `TextEngine.glide` ile çözülür |
| Çift boşluk | `lastSpaceAt` zaman penceresi → `. ` |

## Depolama

Dört ayrı SharedPreferences dosyası:

| Dosya | Anahtarlar | Boyut sınırı |
| --- | --- | --- |
| `hackkeys_v5` | Tüm `Prefs` alanları | — |
| `hackkeys_words` | `user_words`, `bigrams` | 2.500 + 2.500 |
| `hackkeys_clip` | `items`, `pins` (`\u0001` ile ayrık) | `clipCap` (10–100) |
| `hackkeys_snippets` | `items` (`tetikleyici=genişleme`) | — |

`ClipboardStore.reload()` ve `SnippetStore.reload()` sayesinde kurulum
uygulamasında yapılan değişiklikler çalışan klavyeye `onStartInputView` anında
yansır.

### JSON yedeği

```json
{
  "app": "HackKeys",
  "schema": 1,
  "version": "5.3.0",
  "prefs": { "theme": { "s": "graphite" }, "sound": { "b": true } },
  "snippets": { "gm": "Günaydın 👋" },
  "clipboard": { "items": [], "pins": [] }
}
```

Her tercih tür etiketiyle saklanır: `b` boolean, `i` int, `l` long, `f` float,
`s` string. Geri yüklemede `Prefs.restore` tipleri korur. Öğrenilen kelimeler
bu şemada yoktur.

## Erişilebilirlik

`KeyCanvas`, `AccessibilityNodeProvider` ile **sanal tuş düğümleri** üretir:

- Her hücre 1 tabanlı sanal kimlik alır (`index + 1`).
- `contentDescription` tuş etiketidir; `ACTION_CLICK` ve `ACTION_LONG_CLICK`
  desteklenir.
- `onInitializeAccessibilityNodeInfo` host düğümüne tüm tuşları çocuk olarak
  ekler.
- `dispatchHoverEvent`, TalkBack parmakla keşif modunda hover giren/çıkan tuşu
  bildirir. Tek dokunuş yazmaz; çift dokunuş `performAction` ile tuşu çalıştırır.
- `setRows` içerik değişim olayı gönderir ve hover durumunu sıfırlar.

## Tema ve yerelleştirme

- **Klavye teması** `Prefs.theme` + `Prefs.accent` ile `Themes` paletinden gelir.
- **Kurulum uygulaması** `Prefs.appMode` (`auto`/`light`/`dark`) ile ayrı bir
  palet kullanır; klavyeyi etkilemez.
- **Arayüz dili** `Prefs.uiLang` (`tr`/`en`) klavye panellerini ve kurulum
  uygulamasını çevirir. Klavye düzeni `Prefs.layout` (`trq`/`enq`) ayrıdır.

## Genişletme noktaları

- **Yeni tuş**: `Layouts` içinde `Keys.ch/action/mod` ile ekle; `KeyCanvas`
  otomatik çizer.
- **Yeni panel**: `HackIme` içinde `panel` sabiti + `showPanel` + `when` dalı.
- **Yeni komut/emoji**: `Data.commands` / `Data.emoji` listelerine ekle.
- **Yeni ayar**: `Prefs` alanı + klavye içi `settingsPanel()` satırı + gerekirse
  `MainActivity` anahtarı.
- **Yeni dil**: `Prefs.uiLang` değeri ve `s(tr, en)` çağrıları; tam çok dilli
  kaynak altyapısı bilinçli olarak yok (APK boyutu ve bağımlılık sıfır).

## Bilinçli sınırlar

- Sözlük taraması O(n); kelime sayısı çok artarsa trie gerekir.
- Pano düz metin SharedPreferences'ta; şifreleme yok.
- `floating` tercihi kodda duruyor ama arayüzde sunulmuyor (gelecek sürüm).
- Release R8 ile küçültülür; gerçek imza anahtarı ve mağaza yüklemesi Faz 8'de
  manuel yapılır.
