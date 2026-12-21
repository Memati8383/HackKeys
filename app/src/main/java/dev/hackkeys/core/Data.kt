package dev.hackkeys.core

/** Static, offline-only content. Nothing in HackKeys ever leaves the device. */
object Data {

    const val TR_LETTERS_1 = "qwertyuıopğü"
    const val TR_LETTERS_2 = "asdfghjklşi"
    const val TR_LETTERS_3 = "zxcvbnmöç"
    const val EN_LETTERS_1 = "qwertyuiop"
    const val EN_LETTERS_2 = "asdfghjkl"
    const val EN_LETTERS_3 = "zxcvbnm"
    const val DVORAK_LETTERS_1 = "',.pyfgcrl"
    const val DVORAK_LETTERS_2 = "aoeuidhtns"
    const val DVORAK_LETTERS_3 = ";qjkxbmwvz"
    const val WORKMAN_LETTERS_1 = "qdrwbjfup;"
    const val WORKMAN_LETTERS_2 = "ashtgyneoi"
    const val WORKMAN_LETTERS_3 = "zxmcvkl,./"

    val accents: Map<Char, String> = mapOf(
        'a' to "áàäâãåā",
        'e' to "éèëêē",
        'i' to "íìïîī",
        'ı' to "iî",
        'o' to "óòöôõø",
        'u' to "úùüûū",
        'c' to "çćč",
        's' to "şśš",
        'g' to "ğĝ",
        'n' to "ñń",
        'y' to "ýÿ",
        'z' to "žź",
        'd' to "ďđ",
        'l' to "łľ",
        'r' to "ř",
        't' to "ťţ",
        // Turkish letters: keep a long-press popup so the key never feels dead.
        'ğ' to "ǧġ",
        'ü' to "ûùú",
        'ö' to "ôóò",
        'ş' to "śš",
        'ç' to "ćč",
    )

    val symbolAlts: Map<String, List<String>> = mapOf(
        "." to listOf(",", "…", "·"),
        "," to listOf(";", ":", "…"),
        "-" to listOf("–", "—", "_"),
        "/" to listOf("\\", "|", "÷"),
        "?" to listOf("¿", "‽"),
        "!" to listOf("¡", "‼"),
        "'" to listOf("‘", "’", "`"),
        "\"" to listOf("“", "”", "„"),
        "(" to listOf("[", "{"),
        ")" to listOf("]", "}"),
        "[" to listOf("{", "("),
        "]" to listOf("}", ")"),
        "{" to listOf("["),
        "}" to listOf("]"),
        "<" to listOf("‹", "«"),
        ">" to listOf("›", "»"),
        "\\" to listOf("|", "&"),
        "|" to listOf("¦", "&"),
        "`" to listOf("~", "'"),
        "~" to listOf("`"),
        "=" to listOf("+", "≠"),
        "+" to listOf("="),
        "*" to listOf("×", "•"),
        "@" to listOf("©"),
        "#" to listOf("№"),
        "$" to listOf("€", "£", "₺"),
        "%" to listOf("‰"),
        "&" to listOf("|"),
        ":" to listOf(";"),
        ";" to listOf(":"),
        "_" to listOf("-"),
        "^" to listOf("~"),
    )

    val trWords = """
        bir ve bu da de için çok ne daha ama gibi ile en var ben sen o biz siz onlar değil evet hayır tamam
        merhaba nasılsın iyi güzel kötü teşekkürler teşekkür ederim lütfen özür dilerim pardon rica günaydın
        akşamlar geceler hoşgeldin görüşürüz şimdi sonra önce yarın bugün dün bence belki mutlaka kesinlikle
        aslında sadece zaten hâlâ hala artık hemen biraz fazla az çünkü veya ya hem ki ise eğer fakat ancak yani
        mesela özellikle genellikle bazen her hiç hep hiçbir bütün tüm bazı birçok başka diğer herkes kimse
        birisi şey şeyler nerede nereye nereden neden niçin nasıl zaman kim kimin hangi kaç kadar sanki üzerinde
        altında içinde dışında yanında arasında karşı rağmen göre doğru beri boyunca sırasında sonunda başında
        bunu şunu onu bunlar şunlar burada şurada orada buraya oraya buradan oradan böyle şöyle öyle bunun şunun
        onun benim senin bizim sizin onların bana sana ona bize size onlara beni seni bizi sizi onları bende sende
        onda bizde sizde onlarda benden senden ondan bizden sizden onlardan olmak olan oldu olur olacak olabilir
        olmaz oluyor olmuş olsun ol yok vardı yoktu vardır yoktur etmek ediyor etti eder edecek et yapmak yapıyor
        yaptı yapar yapacak yap yapıyorum yapıyorsun gitmek gidiyor gitti gider gidecek git gelmek geliyor geldi
        gelir gelecek gel bakmak bakıyor baktı bakar bak almak alıyor aldı alır alacak al vermek veriyor verdi
        verir verecek ver görmek görüyor gördü görür görecek gör bilmek biliyor bildi bilir bilecek bil istemek
        istiyor istedi ister isteyecek iste söylemek söylüyor söyledi söyler söyle demek diyor dedi der diyecek
        düşünmek düşünüyor düşündü düşünür düşün konuşmak konuşuyor konuştu konuşur konuş anlamak anlıyor anladı
        anlar anla çalışmak çalışıyor çalıştı çalışır çalış beklemek bekliyor bekledi bekler bekle başlamak
        başlıyor başladı başlar başla bitirmek bitiriyor bitirdi bitir sevmek seviyor sevdi sever sev almak
        satmak açmak açıyor açtı açar aç kapatmak kapatıyor kapattı kapatır kapat yazmak yazıyor yazdı yazar yaz
        okumak okuyor okudu okur oku dinlemek dinliyor dinledi dinler dinle izlemek izliyor izledi izler izle
        yemek yiyor yedi yer ye içmek içiyor içti içer iç uyumak uyuyor uyudu uyur uyu kalkmak kalkıyor kalktı
        kalk oturmak oturuyor oturdu oturur otur yürümek yürüyor yürüdü yürür yürü koşmak koşuyor koştu koşar koş
        yardım etmek gerekiyor gerek lazım olabilir belki elbette tabii ki kesin olarak şimdilik sonraları
        bilgisayar telefon klavye yazılım donanım internet ağ bağlantı sunucu istemci kod program proje dosya
        klasör dizin terminal komut satırı kabuk betik hata uyarı günlük sürüm derleme test yayın dağıtım
        veri tabanı tablo kayıt alan sorgu dizin dizi değişken fonksiyon sınıf nesne arayüz düğme ekran sayfa
        renk yazı tipi boyut boşluk kenar gölge tema karanlık aydınlık ayar seçenek özellik güvenlik gizlilik
        şifre parola anahtar oturum kullanıcı hesap profil ekip proje görev plan hedef sonuç fikir öneri karar
        bugün yarın dün sabah öğlen akşam gece hafta ay yıl saat dakika saniye zaman tarih takvim randevu
        ev iş okul üniversite ofis masa kapı pencere araba otobüs tren uçak yol sokak şehir ülke dünya
        yemek su kahve çay ekmek peynir zeytin elma portakal muz domates salata çorba tatlı pasta
        anne baba kardeş abla ağabey çocuk bebek aile arkadaş dost komşu misafir insan kişi kadın erkek
        güzel harika mükemmel muhteşem berbat kötü yorgun mutlu üzgün sinirli sakin hızlı yavaş kolay zor
        büyük küçük uzun kısa yeni eski genç yaşlı sıcak soğuk açık kapalı temiz kirli doğru yanlış
        neden çünkü dolayısıyla ancak bununla birlikte ayrıca örneğin özellikle öncelikle sonuçta kısacası
    """.trimIndent()

    val enWords = """
        the be to of and a in that have i it for not on with he as you do at this but his by from they we say
        her she or an will my one all would there their what so up out if about who get which go me when make
        can like time no just him know take people into year your good some could them see other than then now
        look only come its over think also back after use two how our work first well way even new want because
        any these give day most us is are was were been has had did does done said made went came got put set
        let find tell ask seem feel try leave call keep need mean become show hear play run move live believe
        hold bring happen write provide sit stand lose pay meet include continue learn change lead understand
        watch follow stop create speak read allow add spend grow open walk win offer remember love consider
        appear buy wait serve die send expect build stay fall cut reach kill remain suggest raise pass sell
        require report decide pull thing man world life hand part child eye woman place week case point government
        company number group problem fact home water room mother area money story month lot right study book word
        business issue side kind head house service friend father power hour game line end member law car city
        community name president team minute idea kid body information school face others level office door health
        person art war history party result morning reason research girl guy moment air teacher force education
        foot boy age policy music market sense nation plan college interest death experience effect class control
        care field development role effort rate heart drug leader light voice wife police mind price decision son
        view relationship town road arm difference value building action model season society tax director position
        player record paper space ground form event official matter center couple site project activity star table
        court oil situation cost industry figure street image phone data picture practice piece land computer
        keyboard software hardware internet network server client code program project file folder directory
        terminal command shell script error warning log version build test release deploy database table row
        query array variable function class object interface button screen page color font size space border
        shadow theme dark light setting option feature security privacy password key session user account profile
        team task plan goal result idea suggestion decision today tomorrow yesterday morning evening night week
        month year hour minute second time date calendar meeting home office desk door window car bus train plane
        road city country world food water coffee tea bread cheese apple orange banana tomato salad soup cake
        mother father brother sister child baby family friend guest human woman man beautiful great perfect
        terrible bad tired happy sad angry calm fast slow easy hard big small long short new old young hot cold
        open closed clean dirty correct wrong why because therefore however also example especially first finally
        hack hacker terminal keyboard shortcut command prompt shell linux android privacy local offline speed
        swipe gesture layout theme snippet clipboard emoji dictation voice typing developer engineer build tool
    """.trimIndent()

    data class CommandCategory(val name: String, val glyph: String, val items: List<String>)

    val commands: List<CommandCategory> = listOf(
        CommandCategory("Termux", "❯", listOf(
            "pkg update && pkg upgrade -y", "pkg install ¦ -y", "pkg search ¦", "pkg list-installed",
            "termux-setup-storage", "termux-change-repo", "termux-info", "termux-wake-lock",
            "termux-battery-status", "termux-clipboard-get", "termux-clipboard-set \"¦\"",
            "termux-toast \"¦\"", "termux-vibrate -d 300", "termux-tts-speak \"¦\"",
            "termux-torch on", "termux-open-url https://¦", "termux-share ¦", "termux-location",
            "proot-distro install ubuntu", "proot-distro login ubuntu", "sshd", "whoami", "ifconfig",
        )),
        CommandCategory("Bash", "$", listOf(
            "ls -la", "ls -lh", "cd ..", "cd ~", "pwd", "clear", "mkdir -p ¦", "touch ¦",
            "cp -r ¦ ¦", "mv ¦ ¦", "rm -rf ¦", "ln -s ¦ ¦", "cat ¦", "less ¦", "head -n 20 ¦",
            "tail -f ¦", "grep -rn \"¦\" .", "find . -name \"*¦*\"", "chmod +x ¦", "du -sh *",
            "df -h", "free -h", "ps aux | grep ¦", "kill -9 ¦", "history | grep ¦", "echo \"¦\"",
            "export ¦=", "which ¦", "tar -czf ¦.tar.gz ¦", "tar -xzf ¦", "zip -r ¦.zip ¦",
            "sed -i 's/¦//g' ¦", "sort | uniq -c | sort -nr", "wc -l ¦", "diff ¦ ¦", "date",
            "uname -a", "env", "sudo ¦", "nohup ¦ &", "| grep ¦", "&& ", "|| ", "> /dev/null 2>&1",
            "\$(¦)", "#!/bin/bash", "for i in {1..10}; do ¦; done",
        )),
        CommandCategory("Git", "", listOf(
            "git status", "git add .", "git add -p", "git commit -m \"¦\"", "git commit --amend",
            "git push", "git push -u origin ¦", "git pull", "git fetch --all", "git clone ¦",
            "git checkout -b ¦", "git switch ¦", "git branch -a", "git branch -d ¦", "git merge ¦",
            "git rebase ¦", "git log --oneline --graph --all", "git diff", "git stash", "git stash pop",
            "git reset --hard HEAD", "git restore ¦", "git remote -v", "git init", "git tag ¦",
            "git cherry-pick ¦", "git clean -fd", "git revert ¦", "git reflog",
        )),
        CommandCategory("Python", "Py", listOf(
            "python3 ¦.py", "python3 -m venv venv", "source venv/bin/activate", "pip install ¦",
            "pip list", "pip uninstall ¦", "python3 -m http.server 8000", "python3 -c \"¦\"",
            "print(¦)", "def ¦():\n    ", "class ¦:\n    def __init__(self):\n        ",
            "if __name__ == \"__main__\":\n    ", "for i in range(¦):\n    ", "for x in ¦:\n    ",
            "while True:\n    ", "import os", "import sys", "import json", "import re",
            "try:\n    ¦\nexcept Exception as e:\n    print(e)", "lambda x: ¦", "[x for x in ¦]",
            "f\"{¦}\"", "len(¦)", "json.dumps(¦, indent=2)", "return ¦", "self.¦", "None", "True", "False",
        )),
        CommandCategory("JS", "JS", listOf(
            "console.log(¦);", "const ¦ = ;", "let ¦ = ;", "function ¦() {\n  \n}", "() => {¦}",
            "async function ¦() {\n  \n}", "await ¦", "import ¦ from \"¦\";", "export default ¦;",
            "require(\"¦\")", "if (¦) {\n  \n}", "for (let i = 0; i < ¦; i++) {\n  \n}",
            "arr.map(x => ¦)", "arr.filter(x => ¦)", "JSON.stringify(¦)", "JSON.parse(¦)",
            "document.querySelector(\"¦\")", "addEventListener(\"click\", () => {¦});",
            "try {\n  ¦\n} catch (e) {\n  console.error(e);\n}", "`\${¦}`", "===", "=>", "?.", "??",
        )),
        CommandCategory("SSH", "", listOf(
            "ssh ¦@¦", "ssh -p ¦ ¦@¦", "ssh-keygen -t ed25519 -C \"¦\"", "scp ¦ ¦@¦:¦",
            "rsync -avz ¦ ¦@¦:¦", "ping -c 4 ¦", "curl -I ¦", "curl -s ¦", "wget ¦", "dig ¦",
            "nmap -sV ¦", "ip a", "ss -tulpn", "lsof -i :¦", "nc -lvnp ¦", "whois ¦",
        )),
        CommandCategory("SQL", "DB", listOf(
            "SELECT * FROM ¦;", "SELECT ¦ FROM ¦ WHERE ¦;", "INSERT INTO ¦ (¦) VALUES (¦);",
            "UPDATE ¦ SET ¦ = ¦ WHERE ¦;", "DELETE FROM ¦ WHERE ¦;",
            "CREATE TABLE ¦ (\n  id INTEGER PRIMARY KEY,\n  \n);", "DROP TABLE ¦;",
            "JOIN ¦ ON ¦ = ¦", "WHERE ¦", "ORDER BY ¦ DESC", "LIMIT ¦", "COUNT(*)", "GROUP BY ¦",
            "sqlite3 ¦.db", ".tables",
        )),
        CommandCategory("Docker", "", listOf(
            "docker ps", "docker ps -a", "docker images", "docker build -t ¦ .", "docker run -it --rm ¦",
            "docker run -d -p ¦:¦ ¦", "docker exec -it ¦ sh", "docker logs -f ¦", "docker stop ¦",
            "docker rm ¦", "docker pull ¦", "docker compose up -d", "docker compose down",
            "docker system prune -a", "FROM ¦", "WORKDIR /app", "COPY . .", "RUN ¦", "CMD [\"¦\"]",
        )),
    )

    data class EmojiGroup(val name: String, val glyph: String, val items: List<String>)

    val emoji: List<EmojiGroup> = listOf(
        EmojiGroup("Sık", "★", listOf(
            "😀", "😄", "😁", "🙂", "😉", "😊", "🥰", "😍", "🤩", "😎", "🤓", "🧐",
            "🤔", "🫡", "😴", "😮", "😢", "😭", "😤", "😡", "🤬", "💀", "🤖", "👻",
            "👍", "👎", "👌", "✌️", "🤞", "🙏", "👏", "🙌", "💪", "🫶", "❤️", "💔",
            "🔥", "✨", "💯", "✅", "❌", "⚠️", "🚀", "🎯", "🧠", "👀", "💡", "⚡",
        )),
        EmojiGroup("El", "✋", listOf(
            "👋", "🤚", "✋", "🖖", "👌", "🤌", "✌️", "🤞", "🤟", "🤘", "🤙", "👈",
            "👉", "👆", "👇", "☝️", "👍", "👎", "✊", "👊", "👏", "🙌", "🤝", "🙏",
            "✍️", "💅", "💪", "🦾", "🫶", "🤳", "💁", "🙋", "🙅", "🙆", "🤷", "🤦",
        )),
        EmojiGroup("Kod", "⌘", listOf(
            "💻", "🖥️", "⌨️", "🖱️", "💾", "💿", "📀", "🧮", "📱", "📲", "🔌", "🔋",
            "🛠️", "🔧", "🔨", "⚙️", "🧰", "🧲", "🔗", "📡", "🛰️", "🤖", "🧬", "🔬",
            "📦", "📁", "📂", "🗂️", "📄", "📝", "✏️", "🖊️", "📌", "📎", "🔒", "🔑",
        )),
        EmojiGroup("Doğa", "✦", listOf(
            "🌍", "🌎", "🌏", "🌙", "☀️", "⭐", "🌟", "✨", "☁️", "🌧️", "⛈️", "❄️",
            "🔥", "💧", "🌊", "🌈", "🌸", "🌹", "🌻", "🌱", "🌲", "🌳", "🍀", "🍁",
            "🐶", "🐱", "🦊", "🐻", "🐼", "🐨", "🦁", "🐯", "🐸", "🐙", "🦋", "🐝",
        )),
        EmojiGroup("Nesne", "◆", listOf(
            "☕", "🍵", "🥤", "🍺", "🍕", "🍔", "🍟", "🌮", "🍣", "🍩", "🍪", "🎂",
            "🎁", "🎈", "🎉", "🎮", "🎧", "🎸", "🎹", "🎬", "📺", "📷", "📸", "🎥",
            "🚗", "🚕", "🚌", "🚑", "🚀", "✈️", "🚁", "🚲", "🛵", "⛵", "🏠", "🏢",
        )),
        EmojiGroup("Sembol", "§", listOf(
            "✅", "☑️", "✔️", "❌", "❎", "⛔", "🚫", "⚠️", "❗", "❓", "❔", "💬",
            "🔴", "🟠", "🟡", "🟢", "🔵", "🟣", "⚫", "⚪", "🔺", "🔻", "🔶", "🔷",
            "♻️", "🔱", "⚛️", "☮️", "✡️", "☯️", "♾️", "💠", "🔘", "🔳", "🔲", "©️",
        )),
    )

    data class Shortcut(val keys: String, val tr: String, val en: String)

    /** Reference card shown in the command panel and the docs. */
    val shortcuts: List<Shortcut> = listOf(
        Shortcut("Ctrl C", "Kopyala / kesintiyi durdur", "Copy / interrupt"),
        Shortcut("Ctrl V", "Yapıştır", "Paste"),
        Shortcut("Ctrl X", "Kes", "Cut"),
        Shortcut("Ctrl A", "Tümünü seç", "Select all"),
        Shortcut("Ctrl Z", "Geri al", "Undo"),
        Shortcut("Ctrl Y", "Yinele", "Redo"),
        Shortcut("Ctrl R", "Geçmişte ara (shell)", "Search history (shell)"),
        Shortcut("Ctrl L", "Ekranı temizle", "Clear screen"),
        Shortcut("Ctrl U", "Satırı sil", "Kill line"),
        Shortcut("Ctrl W", "Kelime sil", "Delete word"),
        Shortcut("Ctrl D", "Dosya sonu / çık", "EOF / exit"),
        Shortcut("Ctrl ←/→", "Kelime atla", "Jump by word"),
        Shortcut("Shift ←/→", "Seç", "Select"),
        Shortcut("Alt ←/→", "Kelime atla", "Jump by word"),
        Shortcut("Tab / ⇧Tab", "Girinti ekle / kaldır", "Indent / dedent"),
        Shortcut("Esc", "İptal / vi modu", "Cancel / vi mode"),
    )

    val defaultSnippets: List<String> = listOf(
        "gm=Günaydın 👋",
        "tsk=Teşekkürler!",
        "brb=Hemen dönüyorum.",
        "yol=Görüşürüz.",
        "sig=—\nHackKeys ile gönderildi",
        "todo=- [ ] ",
        "code=```\n¦\n```",
        "mail=Merhaba,\n\n¦\n\nSaygılar",
    )
}
