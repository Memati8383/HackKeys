# Kullanım

Bu belge klavyenin tüm katmanlarını, jestlerini, panellerini ve ayarlarını
anlatır. Kurulum için [Kurulum](KURULUM.md) belgesine bakın.

## Kurulum uygulaması

Uygulama üç sekmeli tek bir ekrandan oluşur; sol çekmece yoktur. Alt dock'taki
sekmeler arasında geçiş yapılır:

| Sekme | İçerik |
| --- | --- |
| **KUR** | Kurulum durumu, adımlar, canlı deneme alanı, araçlar (pano, kısayollar, yedek) ve jest ipuçları |
| **GÖRÜNÜM** | Canlı klavye önizlemesi, düzen, 8 tema, 8 vurgu, tuş yüksekliği cetveli |
| **AYARLAR** | Klavye durumu, yazma ve geri bildirim anahtarları, veri (pano, kısayollar, yedek, öğrenilenler), gizlilik, hakkında, sıfırlama |

Pano, kısayollar ve yedekleme **KUR → ARAÇLAR** karolarından ya da
**AYARLAR → VERİ** satırlarından açılır. Sağ üstteki dil düğmesi
(TR/EN) ve güneş/ay düğmesi yalnızca **kurulum uygulamasının** arayüzünü
değiştirir (tema düğmesi otomatik → açık → koyu sırasıyla döner); klavyenin
kendi teması ve düzeni ayrı ayarlardır.

## Klavye haritası

### Harf katmanı

```
q w e r t y u ı o p ğ ü        (Türkçe Q)
a s d f g h j k l ş i
⇧ z x c v b n m ö ç        ⌫
?123  Ctrl  Alt  ,  ☺  [boşluk]  .  ↵
```

İngilizce QWERTY düzeninde Türkçe harfler yerine `q w e r t y u i o p` dizilimi
kullanılır. Düzen klavye içi **Ayarlar → Yazım → Düzen** veya kurulum
uygulamasının **Ayarlar** sekmesinden değiştirilir.

### Katmanlar

| Düğme | Katman | İçerik |
| --- | --- | --- |
| `?123` | Semboller | `1–0`, `@ # $ % & - + ( ) /`, `* " ' : ; ! ?` ve alternatifleri |
| `FN` | Fonksiyon | `F1–F12`, `Home/End/PgUp/PgDn/Ins/Del`, `^C ^D ^Z ^L ^R ^A ^E ^U ^W ^X` |
| `ABC` | Harfler | Geri döner |

`⇧` bir kez basınca büyük harf, ikinci kez basınca Caps Lock olur; üçüncü kez
kapatır. Büyük harf modunda Türkçe `i → İ`, `ı → I` dönüşümü doğru uygulanır.

`Ctrl` ve `Alt` için: ilk dokunuş açar, ikinci dokunuş kilitler (sonraki tuştan
sonra da açık kalır), üçüncü dokunuş kapatır. `Ctrl` + harf gerçek bir Control
kombinasyonu gönderir (ör. `Ctrl+C`).

### Terminal ve imleç satırları

- **Terminal satırı**: `Esc`, `Tab`, `Ctrl`, `Alt`, `/`, `|`, `-`, `_` ve oklar.
  Termux, SSH istemcileri ve `TYPE_NULL` kullanan editörlerde otomatik açılır;
  ayardan `AÇIK`/`KAPALI` yapılabilir.
- **İmleç satırı**: `← ↑ ↓ →`, `Home`, `End`, `PgUp`, `PgDn`. Varsayılan olarak
  kapalıdır; **TERMİNAL** yalnızca terminalde gösterir, **AÇIK** her yerde.
- **Sayı satırı**: İsteğe bağlı üst sıra; harf tuşlarının sağ üst köşesinde
  rakam ipuçları gösterilir.
- Sayısal alanlarda (`number`, `phone`, `datetime`) otomatik olarak 4 satırlık
  numpad açılır.

### Jestler

| Jest | Sonuç |
| --- | --- |
| Boşlukta parmağı kaydır | İmleci harf harf sola/sağa taşı |
| Sil tuşunu sola kaydır | Son kelimeyi sil |
| Bir tuşa basılı tut | Aksan/alternatif popup'ı; seçmek için parmağı kaydır |
| Boşluğa basılı tut | QWERTY ↔ Türkçe Q düzenini değiştir |
| Boşluğa çift dokun | `. ` yaz (çift boşluk = nokta) |
| Harf tuşları arasında kaydır | Kaydırarak yazma (glide) |
| Öneriye dokun | Kelimeyi ve ardından boşluğu yaz |

Glide yalnızca harf katmanında açıktır; terminal, sayısal ve parola alanlarında
kapalıdır. Parmak izi (trail) ve tuş önizlemesi ayarlardan kapatılabilir.

### Yazma davranışı

- **Öneriler**: yazarken önek eşleşmesi; kelime bittikten sonra bigram (ikili
  kelime) tahmini. Öğrenme açıksa kullandığın kelimeler ve kelime çiftleri
  yerel sözlüğe eklenir.
- **Otomatik düzeltme**: yalnızca 3+ harfli, harf dışı karakter içermeyen
  kelimelerde; aynı ilk harf, 1 düzenleme (uzun kelimelerde 2) mesafesi.
  Kod benzeri token'lara ve hâlâ yazılmakta olan kelimenin öneki olduğu
  durumlara dokunmaz. Ayarlardan kapatılabilir.
- **Parola alanları**: öneriler, otomatik düzeltme, kısayol genişletme, öğrenme ve
  kaydırarak yazma kapatılır; yazdıklarınız sözlüğe eklenmez.
- **Kısayollar (snippet)**: `gm`, `tsk`, `brb`, `yol`, `sig`, `todo`, `code`,
  `mail` yazıp boşluğa basınca genişler. Büyük/küçük harf duyarsızdır.
  **KUR → ARAÇLAR → Kısayollar** (veya **AYARLAR → VERİ → Kısayollar**)
  ekranından ekleyebilir, arayabilir ve silebilirsin.

## Paneller

Klavye araç çubuğundaki altı düğme sırasıyla şunları açar. Aynı düğmeye ikinci
kez basmak klavyeye döner.

### 1. Ayarlar

| Sekme | Ayarlar |
| --- | --- |
| **TEMA** | 8 palet (Graphite, Paper, Midnight, Nord, Solar, Amber CRT, Matrix, Rosé) + 8 vurgu seçeneği (biri tema varsayılanı) |
| **TUŞLAR** | Tuş yüksekliği, aralık, köşe yarıçapı, yazı ölçeği; ses, titreşim, önizleme, kompakt düzen, ayrı sayı satırı |
| **YAZIM** | Düzen, terminal satırı, imleç satırı; öneriler, otomatik düzeltme, glide, parmak izi, çift boşluk, öğrenme |
| **SİSTEM** | Tek el, arayüz dili, araç çubuğu, pano geçmişi; öğrenilenleri sil, panoyu temizle, tüm ayarları sıfırla |

"Arayüz dili" klavye panellerinin metinlerini de değiştirir; klavye düzeni ve
teması bundan bağımsızdır.

### 2. Pano

- Son **40** kopyalanan metin.
- Satıra **dokun** → yapıştır; **uzun bas** → sabitle/sabitlemeyi kaldır.
- `×` → tek kaydı sil; başlıktaki **TEMİZLE** → sabitler hariç tümünü sil.
- **Parola alanlarında** ve `IS_SENSITIVE` işaretli içerikte kayıt yapılmaz.
- Pano geçmişi **Sistem → Pano geçmişi** ile tamamen kapatılabilir. Kapalıyken
  panel bunu açıkça söyler.
- Pano geçmişi düz `SharedPreferences` dosyasında tutulur; ortak cihazlarda
  kapatmanız önerilir.

### 3. Komutlar

8 kategori: **Termux, Bash, Git, Python, JS, SSH, SQL, Docker**.

Bir komuta dokununca metin imlece yazılır ve klavyeye dönülür. Komut içindeki
`¦` işareti imlecin nereye konacağını belirtir (ör. `git commit -m "¦"`).
İşaret metinden temizlenir; imleç ilk `¦` konumuna gelir.

### 4. Emoji

6 grup: **Sık, El, Kod, Doğa, Nesne, Sembol**. Bir emojiye dokunmak onu
doğrudan yazar; panel açık kalır.

### 5. Ses

- **DİNLE** ile başlar, **DUR** ile durur. Panel açılırken kendiliğinden
  dinlemez; mikrofon yalnızca açık istekle çalışır.
- Dil: **TR**, **EN-US**, **EN-GB**.
- Kısmi sonuçlar ve canlı dalga formu gösterilir.
- Tanıma sistem motorunda çalışır; motor çevrimdışı model yoksa sesi buluta
  gönderebilir. HackKeys ses kaydetmez ve `EXTRA_PREFER_OFFLINE` ister.

### 6. Tek el

Klavyeyi sola veya sağa yaslar; `KAPALI → SAĞ → SOL` sırasıyla geçer. Ayar
kalıcıdır ve klavye içi **Sistem → Tek el** ile de değiştirilir.

## Yedekleme ve geri yükleme

**AYARLAR → VERİ → Yedekle / geri yükle** (veya **KUR → ARAÇLAR → Yedek**):

- **Yedek al (JSON)**: ayarlar, kısayollar ve pano (sabitler dahil) tek bir JSON
  dosyasına yazılır. Dosya senin seçtiğin yerdedir.
- **Yedekten geri yükle**: mevcut ayarlar, kısayollar ve pano dosyayla
  değiştirilir; onay istenir.

JSON şeması:

```json
{
  "app": "HackKeys",
  "schema": 1,
  "version": "5.2.0",
  "prefs": { "theme": { "s": "graphite" } },
  "snippets": { "gm": "Günaydın 👋" },
  "clipboard": { "items": [], "pins": [] }
}
```

> **Not:** Öğrenilen kelimeler ve bigramlar JSON yedeğine dahil değildir.
> Yedek dosyası şifrelenmez; pano geçmişi içerdiği için güvenli bir yerde
> saklayın.

## Sıfırlama

**Sistem → Tüm ayarları sıfırla**:

- Tüm tercihler silinir (tema, dil, düzen, ölçüler…).
- Kısayollar fabrika varsayılanlarına döner.
- Pano geçmişi ve sabitler silinir.
- Öğrenilen kelimeler ve bigramlar silinir.

Bu işlem geri alınamaz.

## Sorun giderme

[SSS](SSS.md) ve [Kurulum → Sorun giderme](KURULUM.md#sorun-giderme).
