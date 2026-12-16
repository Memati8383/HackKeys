# Kullanım

Bu belge klavyenin tüm katmanlarını, jestlerini, panellerini ve ayarlarını
anlatır. Kurulum için [Kurulum](KURULUM.md), kısayol kartları için
[Kısayollar](KISAYOLLAR.md) belgesine bakın.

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

Araç satırı açıkken harf katmanı beş satırdır:

```
SHELL  Esc  Tab  Ctrl  Alt  /  |  -  _  ←  ↑  ↓  →     (araç satırı)
q w e r t y u ı o p ğ ü                                 (Türkçe Q)
a s d f g h j k l ş i
⇧ z x c v b n m ö ç ⌫
?123  Ctrl  Alt  ,  ☺  [boşluk]  .  ↵
```

İngilizce QWERTY düzeninde Türkçe harfler yerine `q w e r t y u i o p` dizilimi
kullanılır. Düzen klavye içi **Ayarlar → Yazım → Düzen** veya kurulum
uygulamasının **Ayarlar** sekmesinden değiştirilir.

Araç satırının ilk tuşu (`SHELL`) her dokunuşta `SHELL → CODE → EDIT`
sayfalarını gezer. Araç satırı varsayılan olarak **AÇIK**'tır;
**Ayarlar → Yazım → Araç satırı** ile `OTO` (yalnız terminalde) veya
`KAPALI` yapılabilir.

### Katmanlar

| Düğme | Katman | İçerik |
| --- | --- | --- |
| `?123` | Semboller | Tam ASCII: `1–0`, `( ) [ ] { } < > \ \|`, `@ # $ % & * = + - /`, `" ' : ; ! ? _ ~ ^` |
| `FN` | Fonksiyon | `F1–F12`, `Home/End/PgUp/PgDn/Ins/Del`, `^C ^D ^Z ^L ^R ^A ^E ^U ^W ^X`, `⧉ //`, sembol yedeği |
| `ABC` | Harfler | Geri döner |

Sembol katmanı dört içerik satırı kullanır; her yazdırılabilir ASCII karakteri
tek dokunuşta verir. Uzun basınca `Data.symbolAlts` içindeki alternatifler
(ör. `=` üstünde `==`, `!` üstünde `!=`) açılır.

`⇧` bir kez basınca büyük harf, ikinci kez basınca Caps Lock olur; üçüncü kez
kapatır. Büyük harf modunda Türkçe `i → İ`, `ı → I` dönüşümü doğru uygulanır.

### Değiştiriciler

`Ctrl`, `Alt` ve `⇧` yapışkan değiştiricilerdir:

- İlk dokunuş açar (bir sonraki tuşla kullanılır).
- İkinci dokunuş kilitler (sonraki tuşlardan sonra da açık kalır).
- Üçüncü dokunuş kapatır.

Açık değiştiriciler araç çubuğunun solundaki durum çipinde `⌃`, `⌥`, `⇧`
olarak görünür. Fiziksel klavye bağlıyken **Ayarlar → Sistem → Fiziksel klavye
göstergesi** açıksa gerçek `Ctrl/Alt/Shift` tuşları da aynı çipte yansıtılır.

Metin alanlarında `Ctrl + C/V/X/A/Z/Y` gerçek uygulama komutlarına
(`performContextMenuAction`) gider; terminalde ise daima ham tuş olayı gönderilir,
yani `Ctrl+C` gerçekten `SIGINT` üretir.

### Terminal ve imleç satırları

- **Terminal satırı**: `Esc`, `Tab`, `Ctrl`, `Alt`, `/`, `|`, `-`, `_` ve oklar.
  Termux, SSH istemcileri ve `TYPE_NULL` kullanan editörlerde otomatik açılır;
  ayardan `AÇIK`/`KAPALI` yapılabilir.
- **İmleç satırı**: `← ↑ ↓ →`, `Home`, `End`, `PgUp`, `PgDn`. Varsayılan olarak
  kapalıdır; **TERMİNAL** yalnızca terminalde gösterir, **AÇIK** her yerde.
- **Tam düzen**: sayı satırını ve ayrı ok kümesini birlikte açar. **TERMİNAL**
  (varsayılan) yalnızca terminal uygulamalarında, **AÇIK** her yerde gösterir.
  Ok kümesi harflerin hemen altında, başparmağın eriştiği yerde durur.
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
- **Parantez eşleme** (`Geliştirici → Parantez eşle`): `(` `[` `{` `"` `'`
  yazınca kapanışı eklenir ve imleç içine alınır. Kapanış karakterine basınca
  varsa üzerinden atlanır, boş çiftte `⌫` ikisini birden siler, seçim varsa
  seçim parantezle sarılır. Terminalde ve parola alanlarında kapalıdır.
- **Girintiyi koru** (`Geliştirici → Girintiyi koru`): `↵` sonrası önceki
  satırın girintisi kopyalanır; `{`/`(`/`[` sonrası bir seviye eklenir.
- **Terminalde ham tuş** (`Geliştirici → Terminalde ham tuş`): terminalde
  kompozisyon, otomatik düzeltme ve öneriler tamamen kapanır; her karakter
  doğrudan gönderilir.
- **Parola alanları**: öneriler, otomatik düzeltme, kısayol genişletme, öğrenme,
  parantez eşleme ve kaydırarak yazma kapatılır; yazdıklarınız sözlüğe eklenmez.
- **Kısayollar (snippet)**: `gm`, `tsk`, `brb`, `yol`, `sig`, `todo`, `code`,
  `mail` yazıp boşluğa basınca genişler. Büyük/küçük harf duyarsızdır.
  **KUR → ARAÇLAR → Kısayollar** (veya **AYARLAR → VERİ → Kısayollar**)
  ekranından ekleyebilir, arayabilir ve silebilirsin.

## Paneller

Klavye araç çubuğundaki yedi düğme sırasıyla şunları açar. Aynı düğmeye ikinci
kez basmak (veya panel başlığına dokunmak) klavyeye döner.

### 1. Ayarlar

| Sekme | Bölümler | Ayarlar |
| --- | --- | --- |
| **TEMA** | `PALET`, `VURGU` | 8 palet (Graphite, Paper, Midnight, Nord, Solar, Amber CRT, Matrix, Rosé) + 8 vurgu (biri tema varsayılanı) |
| **TUŞLAR** | `ÖLÇÜ`, `DAVRANIŞ` | Tuş yüksekliği, aralık, köşe, yazı ölçeği; ses, titreşim, önizleme, kompakt düzen, ayrı sayı satırı |
| **YAZIM** | `DÜZEN`, `YAZIM`, `GELİŞTİRİCİ` | Düzen, araç satırı, imleç satırı, tam düzen; öneriler, otomatik düzeltme, glide, parmak izi, çift boşluk, öğrenme; parantez eşleme, girintiyi koru, terminalde ham tuş |
| **SİSTEM** | `SİSTEM`, `GİZLİLİK`, `BAKIM` | Tek el, arayüz dili, araç çubuğu, pano geçmişi, pano ömrü, gizli mod, fiziksel klavye göstergesi; öğrenilenleri sil, panoyu temizle, tüm ayarları sıfırla |

"Arayüz dili" klavye panellerinin metinlerini de değiştirir; klavye düzeni ve
teması bundan bağımsızdır.

### 2. Pano

- Son **40** kopyalanan metin; her kayıt zaman damgasıyla listelenir.
- Satıra **dokun** → yapıştır; **uzun bas** → sabitle/sabitlemeyi kaldır.
- `×` → tek kaydı sil; başlıktaki **TEMİZLE** → sabitler hariç tümünü sil.
- **Pano ömrü** (`5 dk / 1 sa / 1 gün`) dolan kayıtlar kendiliğinden silinir.
- **Gizli mod** açıkken yeni kopyalar kaydedilmez; pano paneli bunu söyler.
- **Parola alanlarında** ve `IS_SENSITIVE` işaretli içerikte kayıt yapılmaz.
- Pano geçmişi **Sistem → Pano geçmişi** ile tamamen kapatılabilir. Kapalıyken
  panel bunu açıkça söyler.
- Pano geçmişi düz `SharedPreferences` dosyasında tutulur; ortak cihazlarda
  kapatmanız önerilir.

### 3. Komutlar (komut paleti)

Başlıktaki `⌕` aramayı açar; arama açıkken `×` kapatır. Sekmeler yatay
kaydırılır:

| Sekme | İçerik |
| --- | --- |
| `SON` | Son kullandığın komutlar (en çok 12) |
| `Termux` … `Docker` | 8 kategori: Termux, Bash, Git, Python, JS, SSH, SQL, Docker |
| `ARAÇ` | Çevrimdışı araçlar (aşağıya bakın) |
| `ÖZEL` | Kendi komutların; `＋` ile ekle, uzun basarak sil |
| `KISAYOL` | `Data.shortcuts` kısayol kartları (ne işe yarar) |

Bir komuta dokununca metin imlece yazılır ve klavyeye dönülür. Komut içindeki
`¦` işareti imlecin nereye konacağını belirtir (ör. `git commit -m "¦"`).
İşaret metinden temizlenir; imleç ilk `¦` konumuna gelir.

Arama; komut metninde, kategori adında, özel komutlarda ve araç etiketlerinde
büyük/küçük harf duyarsız eşleşir (en fazla 60 sonuç).

### 4. Makrolar

Tuş dizisi kaydedip tek dokunuşla oynatır.

1. `● KAYDET` → kayıt başlar; durum çipinde `● REC` görünür.
2. İstediğin tuşlara bas (harfler, `↵`, oklar, `^C`… hepsi kaydedilir).
3. `■ DUR` → makro içeriğinden otomatik bir isim önerilir; `Tamam` ile kaydet.
4. Listede makroya **dokun** → oynat; **uzun bas** → sil.
5. Makro satırındaki `☆` → makroyu klavyenin **KEYS** sayfasına tuş olarak
   sabitler (`★` tekrar dokununca kaldırır). En fazla 6 makro sabitlenebilir;
   araç satırını `MOD → KEYS` diye çevirince tuşlar görünür. Yeni makro
   oluştururken adla tırnak/preset gerekmez; `☆` listesinden seçilir.

Makro formatı düz metindir; özel tuşlar `{TOKEN}` olarak saklanır:

```
{ENTER} {TAB} {ESC} {BACKSPACE} {DEL}
{LEFT} {RIGHT} {UP} {DOWN} {HOME} {END}
{CTRL+C} {CTRL+D} {CTRL+Z} … 
```

Örnek: `git status{ENTER}` veya `ssh sunucu{ENTER}tmux ls{ENTER}`.
İlk açılışta üç hazır makro gelir: `git durum`, `temizle`, `tarih`.
Makrolar JSON yedeğine dahil değildir.

### 5. Emoji

6 grup: **Sık, El, Kod, Doğa, Nesne, Sembol**. Bir emojiye dokunmak onu
doğrudan yazar; panel açık kalır.

### 6. Ses

- **DİNLE** ile başlar, **DUR** ile durur. Panel açılırken kendiliğinden
  dinlemez; mikrofon yalnızca açık istekle çalışır.
- Dil: **TR**, **EN-US**, **EN-GB**.
- Kısmi sonuçlar ve canlı dalga formu gösterilir.
- Tanıma sistem motorunda çalışır; motor çevrimdışı model yoksa sesi buluta
  gönderebilir. HackKeys ses kaydetmez ve `EXTRA_PREFER_OFFLINE` ister.

### 7. Tek el

Klavyeyi sola veya sağa yaslar; `KAPALI → SAĞ → SOL` sırasıyla geçer. Ayar
kalıcıdır ve klavye içi **Sistem → Tek el** ile de değiştirilir.

## Çevrimdışı araçlar

**Komutlar → ARAÇ** sekmesi, seçili metni (seçim yoksa panoyu) girdi olarak
kullanır ve sonucu imlece yazar. Hiçbir veri cihazdan çıkmaz:

| Araç | Ne yapar? |
| --- | --- |
| Base64 kodla / çöz | Metni Base64'e çevirir / çözer |
| URL kodla / çöz | `URLEncoder` / `URLDecoder` |
| SHA-256, MD5 | Küçük harfli hex özet |
| UUID üret | Rastgele v4 UUID |
| Unix zaman | Saniye cinsinden epoch |
| ISO tarih | `yyyy-MM-dd'T'HH:mm:ssXXX` |
| JSON biçimle | 2 boşluk girintili, doğrular |
| JWT çöz | Orta parçayı (payload) JSON olarak açar |

Üretim araçları (UUID, saat) girdiyi yok sayar. Hatalar `!` ile başlayan kısa
bir mesaj olarak yazılır.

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
  "version": "5.3.0",
  "prefs": { "theme": { "s": "graphite" } },
  "snippets": { "gm": "Günaydın 👋" },
  "clipboard": { "items": [], "pins": [] }
}
```

> **Not:** Öğrenilen kelimeler, bigramlar ve makrolar JSON yedeğine dahil
> değildir. Yedek dosyası şifrelenmez; pano geçmişi içerdiği için güvenli bir
> yerde saklayın.

## Sıfırlama

**Sistem → Tüm ayarları sıfırla**:

- Tüm tercihler silinir (tema, dil, düzen, ölçüler…).
- Kısayollar fabrika varsayılanlarına döner.
- Pano geçmişi ve sabitler silinir.
- Öğrenilen kelimeler ve bigramlar silinir.

Makrolar ayrı bir dosyada tutulduğu için sıfırlamadan etkilenmez; silmek için
makroya uzun basın. Bu işlem geri alınamaz.

## Sorun giderme

[SSS](SSS.md) ve [Kurulum → Sorun giderme](KURULUM.md#sorun-giderme).
