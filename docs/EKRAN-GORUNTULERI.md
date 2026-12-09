# Ekran görüntüleri

Tüm görseller gerçek bir Android cihazdan alınmıştır. Tam ekran görüntüler
900 × 1949; klavye kırpmaları 900 × 633–773 pikseldir. Demo videosu 720 × 1560
çözünürlükte ve sessizdir.

## Demo

<img src="demo.gif" width="300" alt="HackKeys demo: yazma, öneri, katmanlar, paneller" />

- **[demo.gif](demo.gif)** — kısa döngü (480 × 1040)
- **[demo.mp4](demo.mp4)** — sessiz, kısa kayıt
- **[frame.png](frame.png)** — tek kare afiş görseli

---

## Kurulum uygulaması

<table>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/01-home.jpg" width="300" alt="Kur sekmesi" />
      <br /><b>01 · Kur</b><br />
      <sub>İki zorunlu adım, ilerleme halkası ve canlı deneme alanı.</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/02-themes.jpg" width="300" alt="Görünüm sekmesi" />
      <br /><b>02 · Görünüm</b><br />
      <sub>Canlı önizleme, 8 palet, vurgu rengi ve tuş yüksekliği cetveli.</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/03-settings.jpg" width="300" alt="Ayarlar sekmesi" />
      <br /><b>03 · Ayarlar</b><br />
      <sub>Yazma ve geri bildirim anahtarları, veri araçları, gizlilik ve sıfırlama.</sub>
    </td>
    <td align="center">
      <img src="screenshots/04-keyboard.jpg" width="300" alt="Harf katmanı" />
      <br /><b>04 · Harf katmanı</b><br />
      <sub>Türkçe Q düzeni, araç çubuğu ve öneri çubuğu.</sub>
    </td>
  </tr>
</table>

## Yazma

<table>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/05-suggestions.jpg" width="420" alt="Kelime önerileri" />
      <br /><b>05 · Öneriler</b><br />
      <sub>Önek eşleşmesi ve bigram tahmini; dokununca boşlukla yazılır.</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/06-accents.jpg" width="420" alt="Aksan popup'ı" />
      <br /><b>06 · Aksanlar</b><br />
      <sub>Uzun basışta alternatif karakterler; Türkçe harfler dahil.</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/07-glide.jpg" width="420" alt="Kaydırarak yazma" />
      <br /><b>07 · Glide</b><br />
      <sub>Parmak izi ve yol tabanlı kelime çözümü.</sub>
    </td>
    <td align="center">
      <img src="screenshots/08-symbols.jpg" width="420" alt="Sembol katmanı" />
      <br /><b>08 · Semboller</b><br />
      <sub>`?123` katmanı: sayılar, noktalama ve yaygın semboller.</sub>
    </td>
  </tr>
</table>

## Katmanlar ve paneller

<table>
  <tr>
    <td align="center" width="50%">
      <img src="screenshots/09-functions.jpg" width="420" alt="FN katmanı" />
      <br /><b>09 · FN katmanı</b><br />
      <sub>`F1–F12`, `Home/End/PgUp/PgDn`, `Ins/Del` ve `^C ^D ^Z ^L`.</sub>
    </td>
    <td align="center" width="50%">
      <img src="screenshots/10-keyboard-settings.jpg" width="420" alt="Klavye ayarları" />
      <br /><b>10 · Klavye ayarları</b><br />
      <sub>TEMA · TUŞLAR · YAZIM · SİSTEM sekmeleri.</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/11-clipboard.jpg" width="420" alt="Pano paneli" />
      <br /><b>11 · Pano</b><br />
      <sub>Son 40 kopya, sabitleme ve tek dokunuşla yapıştırma.</sub>
    </td>
    <td align="center">
      <img src="screenshots/12-commands.jpg" width="420" alt="Komut paneli" />
      <br /><b>12 · Komutlar</b><br />
      <sub>Termux, Bash, Git, Python, JS, SSH, SQL ve Docker.</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/13-emoji.jpg" width="420" alt="Emoji paneli" />
      <br /><b>13 · Emoji</b><br />
      <sub>6 grup, 200'den fazla emoji; panel açık kalır.</sub>
    </td>
    <td align="center">
      <img src="screenshots/14-voice.jpg" width="420" alt="Ses paneli" />
      <br /><b>14 · Ses</b><br />
      <sub>DİNLE/DUR, TR/EN-US/EN-GB ve canlı dalga formu.</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/15-onehand.jpg" width="420" alt="Tek el modu" />
      <br /><b>15 · Tek el</b><br />
      <sub>Klavyeyi sola veya sağa yaslar; ayar kalıcıdır.</sub>
    </td>
    <td align="center">
      <img src="screenshots/16-paper.jpg" width="420" alt="Paper teması" />
      <br /><b>16 · Paper teması</b><br />
      <sub>Açık zemin, aynı düzen ve vurgu rengi.</sub>
    </td>
  </tr>
</table>

---

## Görselleri yeniden üretme

Ekran görüntüleri depoya elle eklenir; CI üretmez. Yeni bir görsel almak için:

```bash
adb shell screencap -p /sdcard/hk.png
adb pull /sdcard/hk.png hk.png
# hk.png dosyasını JPEG'e çevirip docs/screenshots/01-home.jpg olarak kaydedin
```

> `adb exec-out screencap -p > dosya` özellikle PowerShell'de PNG baytlarını
> bozabilir; yukarıdaki iki adımlı yöntem daha güvenlidir.

Kırpma ve ölçekleme için herhangi bir görsel düzenleyici kullanılabilir. Dosya
adlarını koruyun; bu belge ve README doğrudan bu adlara bağlantı verir.

## Mağaza (Play) görselleri

Play, en-boy oranı 2:1'den büyük görselleri kabul etmez; kaynak tam ekran
görüntüler 900×1949 (2,17:1) olduğu için doğrudan yüklenemez. `docs/screenshots/play/`
altında yüklemeye hazır 7 telefon görseli, 512×512 ikon ve 1024×500 öne çıkan
görsel bulunur. Üretim adımları ve mağaza metinleri: [Mağaza](MAGAZA.md).
