# Kısayol kartları

HackKeys'in tüm kısayolları tek sayfada. Klavye içinde aynı liste
**Komutlar → KISAYOL** sekmesinde de görünür.

## Değiştiriciler nasıl çalışır?

`Ctrl`, `Alt` ve `⇧` yapışkandır: **bir kez** dokun (çipte `⌃` belirir), sonra
harfe bas. İki kez dokunursan kilitlenir; üçüncü dokunuş kapatır. Durum çipi
araç çubuğunun solunda, açık değiştiricileri `⌃ ⌥ ⇧` olarak gösterir.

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

Araç satırının ilk tuşuna her dokunuşta sayfa değişir: `SHELL → CODE → EDIT`.

### SHELL

`Esc` · `Tab` · `Ctrl` · `Alt` · `/` · `|` · `-` · `_` · `← ↑ ↓ →`

Kabuk işleri için gereken her şey tek satırda.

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
Home End PgUp PgDn Ins Del ⇥ ⇤
^C ^D ^Z ^L ^R ^A ^E ^U ^W ^X ⌫
⧉  //  `  ~  \  |  &  $  [  {
```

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
