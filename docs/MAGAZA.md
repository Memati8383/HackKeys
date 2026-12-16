# Mağaza ve yayın bilgileri

Bu belge, HackKeys'i Google Play'e yüklerken gereken metinleri ve form
yanıtlarını tek yerde toplar. Play Console'a giriş ve yükleme adımları hesap
sahibinin yapması gereken manuel işlerdir; buradaki içerik doğrudan kopyalanabilir.

## 1. Hazır varlıklar

| Varlık | Durum | Yol / not |
| --- | --- | --- |
| İmzalı release APK | Hazır | `app/build/outputs/apk/release/app-release.apk` |
| AAB (Play yüklemesi) | Hazır | `app/build/outputs/bundle/release/app-release.aab` |
| Uygulama ikonu (512×512) | Hazır | `docs/screenshots/play/icon-512.png` |
| Telefon ekran görüntüleri | Hazır | `docs/screenshots/play/` (7 görsel, Play oranına uygun) |
| Öne çıkan görsel (1024×500) | Hazır | `docs/screenshots/play/feature-1024x500.png` |
| Gizlilik politikası URL'si | Hazır | `https://github.com/Memati8383/HackKeys/blob/main/docs/GIZLILIK.md` |

`docs/screenshots/play/` görselleri 900×1949 kaynaklardan üretildi: tam ekran
görüntüler 976×1949'a (oran 2:1) kenar dolgusuyla getirildi, klavye yakın
çekimleri olduğu gibi kullanıldı. Play en fazla 8 telefon görüntüsü kabul eder.

Play'in kabul ettiği biçimler: JPEG veya 24-bit PNG; kısa kenar en az 320 px,
uzun kenar en fazla 3840 px, en-boy oranı en fazla 2:1. Kaynaktaki 900×1949
görüntüler 2,17:1 olduğu için doğrudan yüklenemez.

## 2. Mağaza kaydı

| Alan | Değer |
| --- | --- |
| Uygulama adı (30 karakter) | `HackKeys — Terminal Klavyesi` |
| Kısa açıklama (80 karakter) | `Terminal, SSH ve kod için Esc, Ctrl, Tab, FN ve ok tuşları. Ağ izni yok.` |
| Kategori | Araçlar |
| Etiketler | klavye, terminal, geliştirici, gizlilik, ssh |
| İletişim e-postası | *(yayıncı dolduracak)* |
| Gizlilik politikası | `https://github.com/Memati8383/HackKeys/blob/main/docs/GIZLILIK.md` |
| Lisans | MIT (kaynak kod GitHub'da) |

### Tam açıklama (Türkçe)

```text
HackKeys, telefonunda terminal, SSH oturumu veya kod editörü kullananlar için
yazılmış, tamamen çevrimdışı bir Android klavyesidir.

NEDEN HACKKEYS?
Mobil klavyelerde Esc, Ctrl, Tab, ok tuşları ve | / - gibi karakterler ya hiç
yoktur ya da üç dokunuş uzaktadır. HackKeys bunları tek katmana toplar.

ÖNE ÇIKANLAR
• Terminal katmanı: Esc, Tab, Ctrl, Alt, | / - _, ok tuşları
• FN katmanı: F1–F12, Home/End/PgUp/PgDn, Ins/Del, hazır ^C ^D ^Z ^L
• Komut paneli: Termux, Bash, Git, Python, JS, SSH, SQL ve Docker için hazır
  komutlar; imleci istediğin yere yazdırma
• QWERTY ve Türkçe Q düzenleri, kompakt ve ayrı sayı satırı, tek el modu
• Kaydırarak yazma, kelime önerileri ve temkinli otomatik düzeltme (cihazda)
• Boşlukta kaydır → imleci gezdir; boşluğa basılı tut → düzen değiştir
• Aksan/alternatif karakter popup'ı (ğ ü ö ş ç dahil)
• Pano geçmişi (sabitleme, tek dokunuşla yapıştırma)
• 6 grupta 200'den fazla emoji
• Sesle yazma (isteğe bağlı, yalnızca cihaz içi tanıma motoru)
• 8 tema, 8 vurgu rengi, tuş yüksekliği/aralığı/yazı ölçeği
• TalkBack için sanal tuş düğümleri ve parmakla keşif desteği

GİZLİLİK
• Uygulamada INTERNET izni yoktur; klavye hiçbir veri göndermez
• Sunucu yok, reklam yok, hesap yok, analitik yok
• Öğrenilen kelimeler, pano ve kısayollar yalnızca cihazda saklanır
• Android otomatik yedeği kapalıdır
• Parola alanlarında öneri, otomatik düzeltme ve öğrenme kapalıdır
• Sesle yazma yalnızca cihaz içi tanıma motorunu kullanır; motor yoksa
  sesle yazma kapalı kalır. İzin vermeden de tüm diğer özellikler çalışır.

HackKeys açık kaynaklıdır (MIT). Piyasadaki "Hacker's Keyboard" uygulamasıyla
bağlantılı değildir.
```

### Short description (English)

```text
Offline developer keyboard: Esc, Ctrl, Tab, FN, arrows for terminal and SSH.
```

### Full description (English)

```text
HackKeys is a fully offline Android keyboard built for terminals, SSH sessions
and code editors.

• Terminal layer: Esc, Tab, Ctrl, Alt, | / - _, arrow keys
• FN layer: F1–F12, Home/End/PgUp/PgDn, Ins/Del, ready-made ^C ^D ^Z ^L
• Command panel: Termux, Bash, Git, Python, JS, SSH, SQL and Docker snippets
• QWERTY and Turkish-Q layouts, compact mode, number row, one-hand mode
• Swipe typing, word suggestions and careful autocorrect, all on-device
• Clipboard history with pinning, 200+ emoji, 8 themes, TR/EN interface
• Optional voice typing, on-device recognition only (no network fallback)

Privacy: no INTERNET permission, no server, no ads, no accounts, no analytics.
Learned words, clipboard and snippets stay on the device and are excluded from
Android backup. Suggestions, autocorrect and learning are disabled in password
fields.

Open source (MIT).
```

## 3. Data safety formu

HackKeys'in ağ izni yoktur, bu yüzden uygulama hiçbir veri toplayamaz veya
paylaşamaz. Formda verilecek yanıtlar:

| Soru | Yanıt |
| --- | --- |
| Uygulama veri topluyor veya paylaşıyor mu? | **Hayır** |
| Veriler aktarım sırasında şifreleniyor mu? | Uygulanmaz (aktarım yok) |
| Kullanıcı veri silmeyi talep edebilir mi? | Uygulanmaz (sunucu verisi yok) |
| Üçüncü taraf SDK / reklam ağı | Yok |
| Konum, kişiler, mesajlar, dosyalar, cihaz kimliği | Toplanmıyor |
| Uygulama içi geçmiş (pano, öğrenilen kelimeler) | Yalnızca cihazda; toplanmıyor |

> **Ses:** `RECORD_AUDIO` izni yalnızca isteğe bağlı sesle yazma içindir.
> HackKeys yalnızca Android'in cihaz içi tanıma motorunu kullanır
> (`createOnDeviceSpeechRecognizer`); cihazda cihaz içi motor yoksa veya
> Android 12'den eskiyse sesle yazma kapalı kalır ve ağ motoruna geçilmez.
> HackKeys kayıt tutmaz; ayrıca `INTERNET` izni olmadığı için kendisi hiçbir
> yere veri gönderemez. Ses, HackKeys sunucusuna değil, yalnızca cihazdaki
> tanıma motoruna gider.

## 4. İzin beyanı

Play, hassas izinler için gerekçe metni ister. `RECORD_AUDIO` için:

```text
HackKeys optionally offers voice typing. The microphone permission is only
requested when the user taps the voice button in the keyboard toolbar. Audio is
streamed to the on-device Android speech recognition service and is never
stored or transmitted by HackKeys, which declares no INTERNET permission.
Voice typing is entirely optional; every other feature works without it.
```

## 5. İçerik derecelendirmesi

| Soru | Yanıt |
| --- | --- |
| Şiddet, cinsellik, küfür, kumar, uyuşturucu | Yok |
| Kullanıcılar arası etkileşim / sosyal özellik | Yok |
| Kullanıcı konumu paylaşımı | Yok |
| Kişisel bilgi toplama | Yok |
| Reklam içerir mi? | Hayır |
| Uygulama içi satın alma | Yok |

Beklenen sonuç: **Herkes (3+)**.

## 6. Sürüm notları (v5.3.0)

```text
HackKeys 5.3

• Gerçek değiştirici kombinasyonları: Ctrl/Alt + ok tuşları doğru gönderiliyor.
• Geliştirici araç satırı ve komut paleti araması eklendi.
• Makrolar ham tuş kaydıyla çalışıyor (F1–F12, Ins, PgUp/PgDn dahil).
• Editör yazımını redederse kelime yeniden deneniyor; kayıp yazım algılanıyor.
• Öğrenilen kelime ve bigramlar dile göre ayrıldı; TR/EN karışması giderildi.
• Kesme işaretli bağlam (don't, Ankara'da) düzeltme ve öneriye eklendi.
• Parola alanlarında öneri, otomatik düzeltme, öğrenme ve kaydırarak yazma
  tamamen kapatıldı.
• TalkBack için sanal tuş düğümleri ve Türkçe/İngilizce etiketler.
• Release derlemesi R8 ile küçültüldü; APK yaklaşık 0,22 MB.
• 208 birim testi ve 23 gerçek IME cihaz testi yeşil, Android Lint hatasız.
```

## 7. Yayın kontrol listesi

- [x] İmzalı release APK ve AAB üretildi.
- [x] Sürüm `5.3.0` / `versionCode 530` olarak güncellendi.
- [x] `targetSdk` 36'ya çekildi (Play'in Ağustos 2026 sonrası yeni uygulama şartı).
- [x] Ekran görüntüleri Play oranına getirildi.
- [x] 512×512 ikon ve 1024×500 öne çıkan görsel üretildi.
- [x] Mağaza metinleri, Data safety ve izin gerekçesi yazıldı.
- [ ] Play Console geliştirici hesabı ve uygulama kaydı açıldı.
- [ ] AAB yüklendi, içerik derecelendirmesi dolduruldu.
- [ ] Kapalı test → üretim yayını tamamlandı.

> Anahtar dosyası `signing/hackkeys-release.jks` ve `keystore.properties`
> yalnızca bu makinede durur, depoya girmez. İkisini de yedekleyin: anahtarı
> kaybetmek, yayındaki uygulamaya güncelleme gönderememek demektir.
