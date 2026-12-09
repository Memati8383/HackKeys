# HackKeys ikon seti

Kurulum uygulamasının (`MainActivity`) tek ikon ailesi. Klavye/IME tarafı bu
setten bağımsızdır.

**[preview.html](preview.html)** dosyasını tarayıcıda açarak 24 ikonu açık, koyu
ve vurgu renginde 16 / 24 / 40 px boyutlarında karşılaştırabilirsin.

## Tasarım kuralları

| Kural | Değer |
|---|---|
| Izgara | 24 × 24 birim |
| Güvenli alan | 1,5 birim (çizgi kalınlığı dahil) |
| Çizgi | 2 birim, yuvarlatılmış uç ve birleşim |
| Dolgu | Yalnızca nokta, mandal ve spark gibi vurgu detaylarında |
| Renk | `currentColor` / çalışma anında `setTint()` |
| Hizalama | Optik merkez; tüm ikonlar aynı çizgi ağırlığında |

İkonlar tek renk çizilir; uygulama içinde `GlyphView` bunları palete göre
renklendirir. Böylece aynı dosya açık, koyu ve kullanıcı vurgusuyla çalışır.

## Dosyalar

| # | Ad | Kullanım |
|---|---|---|
| 1 | `keyboard.svg` | KUR sekmesi / klavye |
| 2 | `look.svg` | GÖRÜNÜM sekmesi |
| 3 | `sliders.svg` | AYARLAR sekmesi |
| 4 | `clipboard.svg` | Pano |
| 5 | `code.svg` | Kısayollar, kaynak kodu |
| 6 | `archive.svg` | Yedekle / geri yükle |
| 7 | `shield.svg` | Gizlilik |
| 8 | `trash.svg` | Sil / sıfırla |
| 9 | `info.svg` | Hakkında |
| 10 | `check.svg` | Tamam / seçili |
| 11 | `plus.svg` | Artır / ekle |
| 12 | `minus.svg` | Azalt |
| 13 | `mic.svg` | Mikrofon izni |
| 14 | `chevron.svg` | Satır oku |
| 15 | `close.svg` | Kapat |
| 16 | `arrow.svg` | İleri / birincil eylem |
| 17 | `download.svg` | Geri yükle |
| 18 | `upload.svg` | Yedek al |
| 19 | `lock.svg` | Kilit |
| 20 | `globe.svg` | Dil |
| 21 | `terminal.svg` | Deneme alanı |
| 22 | `file.svg` | Dosya |
| 23 | `spark.svg` | Vurgu / yeni |
| 24 | `logo.svg` | HackKeys marka işareti (`>_`) |

## Android'de kullanım

Uygulama ikonları `GlyphView` üzerinden çizer:

```kotlin
GlyphView(context, GlyphView.CLIPBOARD, palette.accent)
GlyphView(context, GlyphView.CHEVRON, palette.muted)
```

`GlyphView` kaynak dosyayı `res/drawable/ic_hk_*.xml` olarak yükler ve
`setTint()` ile renklendirir. Tek başına bir görsel gerekiyorsa:

```kotlin
ImageView(context).apply {
    setImageResource(R.drawable.ic_hk_shield)
    setColorFilter(palette.text)
}
```

## Yeniden üretme

SVG'ler ve Android vector drawable'ları aynı tablodan üretilir; ikisini elle
ayrı ayrı düzenleme. Değişikliği `generate-icons.ps1` içindeki ikon tablosuna
yaz, sonra çalıştır:

```powershell
powershell -ExecutionPolicy Bypass -File docs/icons/generate-icons.ps1
```

Script şunları yeniler:

- `docs/icons/*.svg` — taşınabilir, `currentColor` kullanan 24 × 24 SVG'ler
- `app/src/main/res/drawable/ic_hk_*.xml` — uygulamanın yüklediği vector drawable'lar

`preview.html` ikonları göreli yollardan okur; yeni ikon eklersen listedeki
`icons` dizisine de ekle.
