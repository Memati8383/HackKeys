# HackKeys yeniden yazım kalite sözleşmesi

## Engelleyici koşullar

- Debug/release derlenir: `gradlew.bat :app:assembleDebug :app:assembleRelease`.
- Bütün JVM testleri geçer: `gradlew.bat :app:testDebugUnitTest`.
- Android Lint hata sayısı sıfır: `gradlew.bat :app:lintDebug`.
- Testler silinmez/atlanmaz, lint baseline veya yeni bastırma eklenmez.
- Ağ izni, telemetri ve kaynak kodda imzalama sırrı bulunmaz.
- Mevcut veriler kullanıcı onayı olmadan silinmez; eski kayıt biçimleri okunur.
- Tamamlanmayan yeniden yazım aşamaları tamamlanmış olarak sunulmaz.

## İlk aşamada uyarı / ölçüm

Kullanıcı test, güvenlik, erişilebilirlik, mimari ve performansı seçti;
erişilebilirlik/mimari/performans için kademeli zorunluluğu onayladı.

- Çekirdek algoritmalar Android sınıflarına bağımlı olmamalı.
- TalkBack, büyük yazı, yatay ekran gerçek cihaz kabul testine tabidir.
- APK başlangıç ölçümü: debug 1.140.902 bayt, release 169.917 bayt.
  Bunlar çalışma ağacındaki çıktılardır; tekrarlanabilir yeni derlemeyle karşılaştırılır.
- Yazma gecikmesi ve bellek henüz ölçülmedi; sayısal performans iddiası yapılmaz.
- Kapsama yüzdesi henüz ölçülmedi; test sayısı kapsama yerine kullanılmaz.
- Sık değişikliklerde odaklı test; aşama sonunda tam doğrulama.

## Güvenli çalışma

Yeniden yazım öncesi kaynak anlık kopyası (imzalama dosyaları hariç):
`C:\Users\USER\AppData\Local\Temp\opencode\HackKeys-before-rewrite-20261214-014202.zip`.
Bağlı cihazdaki kurulu paket için önceki raporda kimlik uyuşmazlığı bildirildi.
Doğrulanmadan o paket açılmaz, kaldırılmaz veya üzerine kurulum yapılmaz.
