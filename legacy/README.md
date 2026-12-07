# legacy/

Bu klasör arşiv amaçlıdır, derlemeye dahil **değildir**.

`MainActivity.java`, HackKeys'in tek dosyalık ilk prototipidir. v5'te kod
`app/src/main/java/dev/hackkeys/` altında paketlere ayrıldı:

| Eski (tek dosya) | Yeni |
| --- | --- |
| `MainActivity.java` (Activity + IME + paneller) | `MainActivity.kt`, `ime/HackIme.kt`, `ui/*` |

Referans olarak saklanıyor; yeni geliştirmeler `app/` altında yapılmalıdır.
