package dev.hackkeys.core

/** Project-authored starter vocabulary. Weights are editorial priors, not corpus statistics. */
object PredictionLexicon {
    val turkish = """
        kitap kitaplar kitaplık defter kalem silgi ders öğrenci öğretmen eğitim öğrenmek öğreniyorum
        ankara istanbul izmir bursa antalya türkiye türkçe ingilizce dil kelime cümle anlam sözlük
        sağlık hastane doktor hemşire ilaç eczane hasta hastalık tedavi spor yürüyüş bisiklet
        alışveriş market mağaza fiyat ücret ödeme para banka kart nakit indirim sipariş teslimat
        telefonum bilgisayarım evim evde evden eve evler evlerimiz evlerimizden okulda okuldan okula
        işte işten işe bugünlerde akşamleyin sabahları arkadaşlar arkadaşım ailem annem babam
        geliyorum geliyorsun geliyor geliyoruz geliyorsunuz geliyorlar geldim geldin geldik geldiniz
        gidiyorum gidiyorsun gidiyoruz gidiyorsunuz gidiyorlar gittim gittin gittik gittiniz
        yapıyoruz yapıyorsunuz yapıyorlar yaptım yaptın yaptık yaptınız yapacağım yapacağız
        biliyorum biliyorsun biliyoruz bilmiyorum bilmiyorsun bilmiyoruz istiyorum istiyorsun istiyoruz
        istemiyorum istemiyoruz seviyorum seviyorsun seviyoruz sevmiyorum konuşuyorum konuşuyoruz
        okuyorum okuyoruz yazıyorum yazıyoruz çalışıyorum çalışıyoruz bekliyorum bekliyoruz
        teşekkür teşekkürler ederim ederiz rica ederim geçmiş olsun afiyet olsun hoş geldin hoşça kal
        görüşmek üzere kendine dikkat gün doğum doğumgünü kutlu bayram tatil hafta sonu
        gerçekten muhtemelen kesin sanırım galiba acaba mümkün müsait uygun önemli gerekli yeterli
        iletişim mesaj arama görüşme toplantı buluşma adres konum numara bağlantı fotoğraf resim video
        müzik film dizi oyun haber gazete dergi restoran lokanta otel rezervasyon bilet yolculuk
        deniz dağ orman göl nehir yağmur kar rüzgar güneş hava mevsim ilkbahar yaz sonbahar kış
        pazartesi salı çarşamba perşembe cuma cumartesi pazar ocak şubat mart nisan mayıs haziran
        temmuz ağustos eylül ekim kasım aralık dakika bekle birazdan oradayım buradayım yoldayım
        sorun sorunlar çözüm çözüldü yardımcı olabilir misin müsün nasıl neresi hangisi kaçta
    """.trimIndent()

    val english = """
        hello hi hey goodbye bye thanks thank please welcome sorry excuse congratulations
        yes okay ok sure maybe really probably definitely actually already still never always
        receive received receiving believe address separate necessary tomorrow tonight afternoon
        everyone everything someone something anyone anything nothing nobody somewhere anywhere
        don't can't won't isn't aren't wasn't weren't doesn't didn't couldn't wouldn't shouldn't
        i'm you're we're they're it's that's there's i've you've we've they've i'll you'll we'll
        happy birthday good luck take care see soon nice meet how much many where when whose
        appointment reservation restaurant hotel ticket travel trip airport station hospital doctor
        medicine pharmacy emergency exercise bicycle weather rain snow wind sunny cloudy spring
        summer autumn winter monday tuesday wednesday thursday friday saturday sunday january
        february march april may june july august september october november december
        breakfast lunch dinner hungry thirsty delicious tired busy available ready important possible
        message email contact location photo picture video music movie series news shopping order
        payment delivery price discount purchase customer support help meeting schedule tomorrow
        book books notebook pencil student lesson language sentence meaning dictionary question answer
        learning writing reading working going coming doing getting looking making taking talking
        learned wrote written read worked wanted needed asked answered called tried used found
        github kotlin java python javascript typescript rust compiler debugging application settings
        accessibility performance memory battery latency suggestion prediction correction context
    """.trimIndent()

    val weights = mapOf("bir" to 100, "bu" to 90, "ben" to 85, "ve" to 100,
        "merhaba" to 70, "teşekkürler" to 65, "the" to 100, "that" to 85,
        "hello" to 70, "thanks" to 65, "please" to 65, "you" to 90, "and" to 95)

    val bigrams = listOf("teşekkür ederim", "rica ederim", "günaydın nasılsın", "iyi geceler",
        "iyi akşamlar", "iyi günler", "görüşmek üzere", "geçmiş olsun", "afiyet olsun",
        "ben de", "nasıl gidiyor", "bir şey", "thank you", "good morning", "good night",
        "good evening", "how are", "are you", "see you", "take care", "you are")
        .associate { val words = it.split(' '); (words[0] + '\u0002' + words[1]) to 3 }
}
