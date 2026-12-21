# Kısayol kartları

HackKeys'in tüm kısayolları tek sayfada. Klavye içinde aynı liste
**Komutlar → KISAYOL** sekmesinde de görünür.

## Değiştiriciler nasıl çalışır?

`Ctrl`, `Alt` ve `⇧` yapışkandır: **bir kez** dokun (çipte `⌃` belirir), sonra
harfe bas. İki kez dokunursan kilitlenir; üçüncü dokunuş kapatır. Durum çipi
araç çubuğunun solunda, açık değiştiricileri `⌃ ⌥ ⇧` olarak gösterir.

FN katmanındaki `⌃R` ve `⌥R` sağ taraflı değiştiricilerdir. Her iki taraf ayrı
meta bitiyle gönderilir (`META_CTRL_LEFT_ON` / `META_CTRL_RIGHT_ON`); durum
çipinde `⌃R` veya `⌥R` görünür. Aynı anda yalnızca bir taraf etkin olabilir.

Metin alanlarında `Ctrl` kombinasyonları uygulamanın kendi komutlarına gider.
Terminalde ise ham tuş olarak gider: `Ctrl+C` gerçekten `SIGINT`'tir.

## Metin ve terminal

| Kısayol | Ne yapar? |
| --- | --- |
| `Ctrl C` | Kopyala · terminalde kesintiyi durdur |
| `Ctrl V` | Yapıştır |
| `Ctrl X` | Kes |
| `Ctrl A` | Tümünü seç |
| `Ctrl Z` | Geri al |
| `Ctrl Y` | Yinele |
| `Ctrl R` | Kabuk geçmişinde ara |
| `Ctrl L` | Ekranı temizle |
| `Ctrl U` | Satırı sil |
| `Ctrl W` | Kelime sil |
| `Ctrl D` | Dosya sonu / çık |
| `Ctrl ←/→` | Kelime kelime atla |
| `Shift ←/→` | Seç |
| `Alt ←/→` | Kelime kelime atla (terminal) |
| `Tab` / `⇧Tab` | Girinti ekle / kaldır |
| `Esc` | İptal · vi normal modu |

## Araç satırı sayfaları

Araç satırının ilk tuşuna her dokunuşta sayfa değişir:
`SHELL → CODE → EDIT → NAV → MOD → CTRL → KEYS`.

### SHELL

`Esc` · `Tab` · `Ctrl` · `Alt` · `/` · `|` · `-` · `_` · `← ↑ ↓ →`

Kabuk işleri için gereken her şey tek satırda.

### CTRL

`^SP` · `^\` · `^]` · `^^` · `^_` · `^A` · `^E` · `^K` · `^N` · `^P` · `^T` · `^Y`

NUL (`Ctrl+Space`), `SIGQUIT`, telnet/mosh kaçışı (`Ctrl+]`), kayıt/ayırıcı
(`Ctrl+^`, `Ctrl+_`) ve readline/emacs satır düzenleme tuşları. Terminalde
gerçek kontrol karakteri, metin alanlarında normal tuş olayı olarak gider.

### CODE

`(` `)` `[` `]` `{` `}` `<` `>` `` ` `` `~` `\` `|`

Parantez ve operatörler tek dokunuşta; uzun basınca alternatifler
(`==`, `!=`, `=>` …).

### EDIT

`Home` · `End` · `PgUp` · `PgDn` · `Del` · `Ins` · `⇥` · `⇤` · `^C` · `^D` · `^Z` · `^R`

`⇥`/`⇤` seçili satırları girintiler; `^C ^D ^Z ^R` hazır kontrol tuşlarıdır.

## FN katmanı

`?123` → `FN` ile açılır; `ABC` ile dönülür.

```
F1  F2  F3  F4  F5  F6  F7  F8  F9  F10 F11 F12
Esc Tab Home End PgUp PgDn Ins Del ⇥ ⇤ ⌃R ⌥R
^C ^D ^Z ^L ^R ^A ^E ^U ^W ^X ⌫
⧉  //  `  ~  \  |  &  $  [  {
```

`Esc` ve `Tab` artık FN katmanında da vardır; araç satırı kapalıyken de
tek dokunuşla erişilir. "Basılı tut = tekrar" ayarı açıkken karakter ve Tab
tuşları basılı tutulunca tekrarlar (aksan popup'ı bu modda kapalıdır).

"Alt = ESC öneki" açıkken terminalde Alt+tuş önce `ESC` gönderir (Meta-as-Escape).
"Terminal modu" Ayarlar → Sistem'den Oto/Açık/Kapalı yapılabilir; etkin
uygulamanın paket adı tek dokunuşla terminal listesine eklenir.

- `⌃R` / `⌥R` sağ Ctrl/Alt'tır; terminalde sağ taraf ayrımı isteyen
  uygulamalar için gerçek sağ meta bitini gönderir.

- `⧉` geçerli satırı çoğaltır.
- `//` satırı/seçimi yorumlar (tekrar basınca kaldırır).
- Son satır, sembol katmanına geçmeden sık kullanılan sembolleri verir.

## Sembol katmanı

`?123` tam ASCII verir:

| Satır | Karakterler |
| --- | --- |
| 1 | `1 2 3 4 5 6 7 8 9 0` (uzun bas: `! @ # $ % ^ & * ( )`) |
| 2 | `( ) [ ] { } < > \ \|` |
| 3 | `@ # $ % & * = + - /` |
| 4 | `" ' : ; ! ? _ ~ ^` |

Böylece terminalde veya kod editöründe katman değiştirmeden her yazdırılabilir
ASCII karaktere ulaşılır.

## Kod yazma

| Davranış | Ne olur? |
| --- | --- |
| `(` `[` `{` `"` `'` | Kapanışı eklenir, imleç içine alınır |
| Kapanış karakteri | Boş çiftin üzerinden atlanır |
| Boş çiftte `⌫` | İki karakter birden silinir |
| Seçim + açılış karakteri | Seçim parantezle sarılır |
| `↵` | Önceki satırın girintisi korunur |
| `{`/`(`/`[` + `↵` | Bir seviye içeride devam edilir |
| Terminal | Eşleme kapalı; ham tuş modu |

## Makro token'ları

Makrolar düz metindir; özel tuşlar `{TOKEN}` olarak yazılır:

| Token | Tuş |
| --- | --- |
| `{ENTER}` | ↵ |
| `{TAB}` | ⇥ |
| `{ESC}` | Esc |
| `{BACKSPACE}` | ⌫ |
| `{DEL}` | Del |
| `{LEFT}` `{RIGHT}` `{UP}` `{DOWN}` | Oklar |
| `{HOME}` `{END}` | Satır başı / sonu |
| `{PGUP}` `{PGDN}` `{INS}` | Sayfa yukarı/aşağı, Insert |
| `{F1}` … `{F12}` | Fonksiyon tuşları |
| `{CTRL+SHIFT+LEFT}` `{ALT+F4}` | Değiştiricili gezinme/fonksiyon tuşları |
| `{LBRACE}` `{RBRACE}` | Gerçek `{` ve `}` karakterleri; token çalıştırmaz |
| `{CTRL+C}` `{CTRL+D}` `{CTRL+Z}` `{CTRL+L}` … | Kontrol kombinasyonları |

Örnek makrolar:

```
git status{ENTER}
clear{ENTER}
ssh kullanici@sunucu{ENTER}tmux attach{ENTER}
git add -A{ENTER}git commit -m "duzeltme"{ENTER}git push{ENTER}
```

## Paneller ve gizlilik

| Düğme | Panel | Kısa yol |
| --- | --- | --- |
| `≡` | Ayarlar | Tema, tuşlar, yazım, sistem |
| `▤` | Pano | Dokun: yapıştır · Uzun bas: sabitle |
| `❯` | Komutlar | `⌕` ara · `＋` özel komut |
| `⌘` | Makrolar | `●` kaydet · dokun: oynat |
| `😀` | Emoji | 6 grup, 200+ emoji |
| `◉` | Ses | DİNLE / DUR |
| `◧` | Tek el | KAPALI → SAĞ → SOL |

Pano ömrü **5 dk / 1 sa / 1 gün** olarak sınırlandırılabilir; **gizli mod**
öğrenmeyi, panoyu ve önerileri kapatır. Manifestte `INTERNET` izni yoktur.

Daha fazlası: [Kullanım](KULLANIM.md) · [Gizlilik](GIZLILIK.md)

## Ek çevrimdışı metin araçları (çalışma ağacı)

Komutlar → ARAÇ bölümünde büyük/küçük harf (TR düzende Türkçe dönüşüm),
`snake_case`, `camelCase`, `kebab-case`, satır boşluklarını temizleme, yinelenen
satırları kaldırma, A–Z/Z–A sıralama, POSIX shell argümanı tırnaklama, JSON
metni kaçışlama/çözme ve karakter/kelime/satır/UTF-8 bayt sayımı bulunur.
Araçlar seçimi, seçim yoksa panoyu kullanır. Hatalı dönüşüm metni değiştirmez;
100.000 karakterden büyük giriş reddedilir. Parola alanlarında kapalıdır.
Shell tırnaklama bir argümanı korur; komutun tamamını güvenli hale getirmez.
JWT çözme yalnızca yükü gösterir; imzayı doğrulamaz.

Ek geliştirici araçları: `+ - * / %` ve parantezlerle ondalık hesaplama,
UTF-8 ↔ hex, onluk ↔ onaltılık, onluk ↔ ikilik, Unix **saniye** ↔ ISO 8601.
Hesap makinesi `%` işaretini yüzde değil kalan operatörü olarak yorumlar;
değişken, fonksiyon veya betik çalıştırmaz. ISO çıktısı UTC'dir.
Hex/Base64 çözümünde geçersiz UTF-8 reddedilir; bozuk baytlar sessizce
değiştirme karakterine çevrilmez.

## Tam düzen ve ok kümesi

**Ayarlar → Yazım → Düzen → Tam düzen** üç değer alır:

- `KAPALI`: yalnızca normal satırlar.
- `TERMİNAL` (varsayılan): terminal uygulamalarında sayı satırı ve ayrı ok
  kümesi açılır.
- `AÇIK`: her uygulamada açık.

Tam düzende sayı satırı en üstte, ok kümesi (`← ↑ ↓ →`, `Home`, `End`, `PgUp`,
`PgDn`) harflerin hemen altında durur. Böylece terminalde sayı ve imleç için
araç satırında sayfa çevirmek gerekmez.

## Seçim ve doğrudan açılım (çalışma ağacı)

### Kod düzenleme: MOD

Araç döngüsü artık SHELL → CODE → EDIT → NAV → MOD → KEYS. MOD işlemleri ayrıca
Komut → DÜZENLE sekmesinde tam etiketleriyle bulunur.

**KEYS** sayfası, makro listesinde `☆` ile sabitlenen en fazla 6 makroyu tuş
olarak gösterir. Sayfa doluyken yeni sabitleme reddedilir; makro silinince veya
adı değiştirilince sabitleme de güncellenir.

- `(…`, `[…`, `{…`, tırnaklar ve ters tırnak: seçili metni sarar; seçim
  yoksa boş çift ekleyip imleci içine taşır. Kaçış veya içerik dönüşümü yapılmaz.
- Dup: seçimi aynen iki kez ekler; seçim yoksa mevcut mantıksal satırı yeni
  satırda çoğaltır. Görsel satır kaydırması mantıksal satır sınırı değildir.
- SelLn: mevcut satırın içeriğini seçer; satır sonunu seçime katmaz.
- DelLn: satırı ve varsa sonraki satır sonunu siler; son satırda önceki satır
  sonunu kaldırır. Etkin seçim varsa işlem yapmaz, önce seçimi kapatmanı ister.
- Satır işlemleri terminal/parola alanlarında kapalıdır. Satır başı/sonu 4.096
  birimlik çevrede bulunamazsa metin değiştirilmez. Sarma/çoğaltmada seçim
  32.000 UTF-16 birimini aşarsa işlem yapılmaz.

- Araç satırının ilk tuşu sayfayı değiştirir. Uzun basma ters yönde.
- NAV → SEL: seçim modunu aç/kapat. Oklar, Home/End/PgUp/PgDn ve boşluk
  üzerinde imleç sürükleme Shift'li hareket gönderir; durum satırında SEL görünür.
- Yazma/silme, panel değiştirme veya yeni editör oturumu seçim modunu kapatır.
- NAV → All/Copy/Cut/Paste/Undo/Redo: editörün yerel işlemleri. Desteklemeyen
  editör uyarı gösterir; terminal desteği uygulamaya bağlıdır.
- Ctrl/Alt+Backspace: sondaki boşluklarla önceki boşluksuz sözcüğü sil.
  En fazla 1.024 UTF-16 birimlik çevre okunur; daha uzun sözcükte parça silinir.
- Komut → AÇILIM: kayda dokunarak metnini aynen ekle (boşluk eklenmez,
  makro token'ı veya komut imleç işareti yorumlanmaz). Genel arama açılımları da
  bulur. Parola alanlarında bu ekleme kapalıdır.
- Normal metin Backspace'i yaygın birleşik emojileri ve aksan işaretlerini
  birlikte siler. Bu sınırlı uygulama tüm Unicode grafem kurallarını kapsamaz.

## Favoriler ve pano araması kullanımı

- Hazır komuta veya SON listesindeki komuta uzun bas: favoriye ekle/kaldır.
- FAVORİ sekmesinde uzun bas: favoriden kaldır. Komut kendiliğinden çalıştırılmaz.
- PANO → Ara: Türkçe karakter/aksan farklarına toleranslı metin araması.
- PANO → Sabitlenenler: yalnız sabitleri göster. Soldaki sabitleme düğmesi
  uzun basmaya gerek kalmadan sabitlemeyi değiştirir.
- Gizli modda komut geçmişi yazılmaz; pano geçmişi görüntülenmez.
- Otomatik düzeltmeden hemen sonra `⌫`: özgün kelimeyi boşluksuz geri getir.
