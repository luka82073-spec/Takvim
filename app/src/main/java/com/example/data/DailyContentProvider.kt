package com.example.data

import java.util.Calendar
import kotlin.math.abs
import kotlin.math.floor

data class CalendarDateInfo(
    val year: Int,
    val month: Int, // 0..11 (Calendar.MONTH)
    val dayOfMonth: Int,
    val dayOfWeek: Int, // 1=Sunday .. 7=Saturday (Calendar.DAY_OF_WEEK)
    val dayOfYear: Int,
    val weekOfYear: Int,
    val daysInMonth: Int,
    val dateKey: String,
    val monthNameTr: String,
    val dayNameTr: String,
    val dayShortTr: String,
    val moonPhaseName: String,
    val moonPhaseSymbol: String,
    val quote: String,
    val quoteAuthor: String,
)

data class RiddleData(
    val question: String,
    val answer: String,
    val hint: String,
    val options: List<String>,
    val acceptedKeywords: List<String>,
)

enum class PuzzleKind(val labelTr: String) {
    WORD_SCRAMBLE("Kelime Bulmaca"),
    NUMBER_SEQUENCE("Sayı Dizisi"),
    LOGIC_MATH("Mantık Sorusu"),
}

data class PuzzleData(
    val kind: PuzzleKind,
    val title: String,
    val prompt: String,
    val answer: String,
    val hint: String,
    val options: List<String> = emptyList(),
    val scrambledLetters: List<Char> = emptyList(),
)

data class DailyTaskData(
    val title: String,
    val description: String,
    val categoryLabel: String,
    val durationLabel: String,
)

data class DailyActivityBundle(
    val dateKey: String,
    val riddle: RiddleData,
    val puzzle: PuzzleData,
    val task: DailyTaskData,
)

object DailyContentProvider {

    val monthNamesTr = listOf(
        "OCAK", "ŞUBAT", "MART", "NİSAN", "MAYIS", "HAZİRAN",
        "TEMMUZ", "AĞUSTOS", "EYLÜL", "EKİM", "KASIM", "ARALIK",
    )

    val monthNamesTitleTr = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık",
    )

    val weekdayHeadersShortTr = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    private val dayNamesByCalendarDow = mapOf(
        Calendar.MONDAY to ("PAZARTESİ" to "Pzt"),
        Calendar.TUESDAY to ("SALI" to "Sal"),
        Calendar.WEDNESDAY to ("ÇARŞAMBA" to "Çar"),
        Calendar.THURSDAY to ("PERŞEMBE" to "Per"),
        Calendar.FRIDAY to ("CUMA" to "Cum"),
        Calendar.SATURDAY to ("CUMARTESİ" to "Cmt"),
        Calendar.SUNDAY to ("PAZAR" to "Paz"),
    )

    fun todayDateKey(): String {
        val cal = Calendar.getInstance()
        return dateKeyFromCalendar(cal)
    }

    fun dateKeyFromCalendar(cal: Calendar): String =
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )

    fun calendarFromDateKey(dateKey: String): Calendar {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                cal.set(Calendar.YEAR, y)
                cal.set(Calendar.MONTH, (m - 1).coerceIn(0, 11))
                cal.set(Calendar.DAY_OF_MONTH, d.coerceIn(1, cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                cal.set(Calendar.HOUR_OF_DAY, 12)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
        }
        return cal
    }

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val cal = calendarFromDateKey(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return dateKeyFromCalendar(cal)
    }

    fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, deltaMonths)
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    /** Returns ISO-style weekday index: 1=Monday .. 7=Sunday */
    fun isoWeekday(dateKey: String): Int {
        val cal = calendarFromDateKey(dateKey)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun reminderAppliesToDate(reminder: ReminderItem, dateKey: String): Boolean {
        val dow = isoWeekday(dateKey)
        return when (reminder.repeatEnum) {
            RepeatType.ONCE -> reminder.dateKey == dateKey
            RepeatType.DAILY -> true
            RepeatType.WEEKDAYS -> dow in 1..5
            RepeatType.WEEKENDS -> dow == 6 || dow == 7
            RepeatType.CUSTOM -> reminder.repeatDays.any { it.toInt() == dow }
        }
    }

    fun formatReadableDateTr(dateKey: String): String {
        val info = getDateInfo(dateKey)
        val titleMonth = monthNamesTitleTr.getOrElse(info.month) { "Ocak" }
        val titleDay = info.dayNameTr.lowercase().replaceFirstChar { it.uppercase() }
        return "${info.dayOfMonth} $titleMonth ${info.year}, $titleDay"
    }

    fun getDateInfo(dateKey: String): CalendarDateInfo {
        val cal = calendarFromDateKey(dateKey)
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val doy = cal.get(Calendar.DAY_OF_YEAR)
        val woy = cal.get(Calendar.WEEK_OF_YEAR)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val (dayFull, dayShort) = dayNamesByCalendarDow[dow] ?: ("PAZARTESİ" to "Pzt")
        val (moonName, moonSym) = calculateMoonPhase(year, month + 1, day)
        val quotePair = quotes[abs(seedForDate(dateKey)) % quotes.size]

        return CalendarDateInfo(
            year = year,
            month = month,
            dayOfMonth = day,
            dayOfWeek = dow,
            dayOfYear = doy,
            weekOfYear = woy,
            daysInMonth = maxDays,
            dateKey = dateKeyFromCalendar(cal),
            monthNameTr = monthNamesTr.getOrElse(month) { "OCAK" },
            dayNameTr = dayFull,
            dayShortTr = dayShort,
            moonPhaseName = moonName,
            moonPhaseSymbol = moonSym,
            quote = quotePair.first,
            quoteAuthor = quotePair.second,
        )
    }

    private fun seedForDate(dateKey: String): Int {
        val cal = calendarFromDateKey(dateKey)
        return cal.get(Calendar.YEAR) * 372 + cal.get(Calendar.DAY_OF_YEAR) * 13
    }

    private fun calculateMoonPhase(year: Int, month: Int, day: Int): Pair<String, String> {
        var y = year
        var m = month
        if (m < 3) {
            y--
            m += 12
        }
        val c = 365.25 * y
        val e = 30.6 * (m + 1)
        val jd = c + e + day - 694039.09
        var b = jd / 29.5305882
        b -= floor(b)
        val phase = (b * 8 + 0.5).toInt() and 7
        return when (phase) {
            0 -> "Yeni Ay" to "🌑"
            1 -> "Hilal" to "🌒"
            2 -> "İlk Dördün" to "🌓"
            3 -> "Şişkin Ay" to "🌔"
            4 -> "Dolunay" to "🌕"
            5 -> "Küçülen Ay" to "🌖"
            6 -> "Son Dördün" to "🌗"
            else -> "Eski Hilal" to "🌘"
        }
    }

    fun normalizeTurkish(text: String): String = text.trim()
        .lowercase()
        .replace('ç', 'c')
        .replace('ğ', 'g')
        .replace('ı', 'i')
        .replace('İ', 'i')
        .replace('i', 'i')
        .replace('ö', 'o')
        .replace('ş', 's')
        .replace('ü', 'u')
        .replace(Regex("[^a-z0-9]"), "")

    fun getActivitiesForDate(dateKey: String): DailyActivityBundle {
        val seed = abs(seedForDate(dateKey))
        val riddle = riddles[seed % riddles.size]
        val puzzle = puzzles[(seed / 3 + seed) % puzzles.size]
        val task = dailyTasks[(seed / 2 + 7) % dailyTasks.size]
        return DailyActivityBundle(
            dateKey = dateKey,
            riddle = riddle,
            puzzle = puzzle,
            task = task,
        )
    }

    fun daysInMonthGrid(year: Int, month: Int): List<String?> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDow = cal.get(Calendar.DAY_OF_WEEK)
        // Offset so Monday = 0, Tuesday = 1, ..., Sunday = 6
        val leadingEmpty = when (firstDow) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = MutableList<String?>(leadingEmpty) { null }
        for (d in 1..maxDay) {
            cells.add("%04d-%02d-%02d".format(year, month + 1, d))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    private val quotes = listOf(
        "Her gün yeni bir yaprak; bugünü güzelleştirmek senin elinde." to "Atasözü",
        "Azıcık aşım, kaygısız başım; huzur sade olanda gizlidir." to "Anadolu Sözü",
        "Sabır, acı meyvesi tatlı olan bir ağaçtır." to "Mevlana",
        "Dün geçti gitti, yarın henüz gelmedi; yalnızca bugün var." to "Türk Atasözü",
        "İyilik yap, denize at; balık bilmezse Halik bilir." to "Atasözü",
        "Bilgi paylaştıkça çoğalan, taşıması en hafif hazinedir." to "Özdeyiş",
        "Gülümsemek, iki insan arasındaki en kısa mesafedir." to "Özdeyiş",
        "Küçük adımlar, büyük yolculukların ilk sessiz notalarıdır." to "Günün Notu",
        "Güneşi görmek istiyorsan gölgede oturmayı bırak." to "Anadolu Bilgeliği",
        "Zamanını iyi yöneten, ömrüne yeni mevsimler ekler." to "Takvim Notu",
        "Bir fincan çay, bir güzel sohbet ve sakin bir akşam." to "Günün Sözü",
        "Doğada acele yoktur ama her şey tam vaktinde çiçek açar." to "Özdeyiş",
        "Ne kadar az eşya, o kadar çok ferahlık." to "Günün Notu",
        "Merak, zihnin en genç ve en parlak penceresidir." to "Takvim Notu",
        "Teşekkür etmek, eldekini çoğaltmanın en zarif yoludur." to "Özdeyiş",
        "Her kışın kalbinde uyanmayı bekleyen bir bahar saklıdır." to "Özdeyiş",
        "Okumak, başka yüreklerin mevsimlerine misafir olmaktır." to "Günün Notu",
        "Sessizce çalış, bırak başarıların konuşsun." to "Özdeyiş",
        "Gözlerin güzeli, kalbin iyiye meylettiği yerde parlar." to "Anadolu Sözü",
        "Bugün ektiğin küçük bir nezaket tohumu yarın gölge olur." to "Takvim Notu",
    )

    private val riddles = listOf(
        RiddleData(
            question = "Çarşıdan aldım bir tane, eve geldim bin tane.",
            answer = "Nar",
            hint = "Kırmızı kabuklu, içi inci gibi taneli bir kış meyvesi.",
            options = listOf("Nar", "Üzüm", "Karpuz", "İncir"),
            acceptedKeywords = listOf("nar"),
        ),
        RiddleData(
            question = "Ben giderim o gider, üstümde gölge eder.",
            answer = "Şemsiye",
            hint = "Yağmurlu ve güneşli günlerde başımızın üstünde açılır.",
            options = listOf("Şapka", "Şemsiye", "Bulut", "Ağaç"),
            acceptedKeywords = listOf("semsiye"),
        ),
        RiddleData(
            question = "Ağzı var dili yok, her gün bilgi taşır; yaprağı koparılır ama küsmez.",
            answer = "Takvim",
            hint = "Şu an elinde tuttuğun klasik duvar dostu!",
            options = listOf("Defter", "Gazete", "Takvim", "Kitap"),
            acceptedKeywords = listOf("takvim", "yapraktakvim"),
        ),
        RiddleData(
            question = "Kuyruğu var at değil, kanadı var kuş değil.",
            answer = "Balık",
            hint = "Denizlerde sessizce yüzen pullu canlı.",
            options = listOf("Uçurtma", "Balık", "Yarasa", "Kelebek"),
            acceptedKeywords = listOf("balik"),
        ),
        RiddleData(
            question = "Geceleri yıldız gibi parlar, sabah olunca kaybolur.",
            answer = "Ay",
            hint = "Takvim yapraklarında evreleri gösterilen gök cismi.",
            options = listOf("Ay", "Lamba", "Ateşböceği", "Çiy"),
            acceptedKeywords = listOf("ay", "dolunay"),
        ),
        RiddleData(
            question = "Dişi var ağzı yok, her şeyi düzeltir ama yemek yemez.",
            answer = "Tarak",
            hint = "Saçlarımızı şekillendirirken kullandığımız eşya.",
            options = listOf("Testere", "Tarak", "Çatal", "Fermuar"),
            acceptedKeywords = listOf("tarak"),
        ),
        RiddleData(
            question = "Sıra sıra odalar, birbirini kovalar.",
            answer = "Tren",
            hint = "Raylar üzerinde uzun yolculuklara çıkar.",
            options = listOf("Tren", "Otobüs", "Ev", "Kütüphane"),
            acceptedKeywords = listOf("tren", "vagon"),
        ),
        RiddleData(
            question = "Ne kanı var ne canı, beş tanedir parmağı.",
            answer = "Eldiven",
            hint = "Soğuk kış günlerinde ellerimizi ısıtır.",
            options = listOf("Yüzük", "Eldiven", "Kukla", "Çorap"),
            acceptedKeywords = listOf("eldiven"),
        ),
        RiddleData(
            question = "Bilgi verir herkese, en güzel dosttur bize.",
            answer = "Kitap",
            hint = "Sayfaları çevrildikçe yeni dünyalar açılır.",
            options = listOf("Televizyon", "Radyo", "Kitap", "Harita"),
            acceptedKeywords = listOf("kitap"),
        ),
        RiddleData(
            question = "Ağız yok, kulak yok; yine de her fısıltıyı sana geri söyler.",
            answer = "Yankı",
            hint = "Boş bir odada veya dağ yamacında seslenirsen duyarsın.",
            options = listOf("Ayna", "Yankı", "Rüzgar", "Telefon"),
            acceptedKeywords = listOf("yanki", "eko"),
        ),
        RiddleData(
            question = "Gökte açık pencere, kalaylı bir tencere.",
            answer = "Ay",
            hint = "Geceyi aydınlatan gümüş tepsi.",
            options = listOf("Güneş", "Ay", "Bulut", "Yıldız"),
            acceptedKeywords = listOf("ay"),
        ),
        RiddleData(
            question = "Her gün geçer ama hiç geri dönmez; kimse onu tutamaz.",
            answer = "Zaman",
            hint = "Saatler ve takvimler onu ölçer.",
            options = listOf("Rüzgar", "Nehir", "Zaman", "Gölge"),
            acceptedKeywords = listOf("zaman", "vakit", "gun"),
        ),
        RiddleData(
            question = "Bir küçük fıçıcık, içi dolu turşucuk.",
            answer = "Limon",
            hint = "Çaya veya salataya sıkılan ekşi sarı meyve.",
            options = listOf("Portakal", "Limon", "Zeytin", "Biber"),
            acceptedKeywords = listOf("limon"),
        ),
        RiddleData(
            question = "Üstü çayır biçilir, altı çeşme içilir.",
            answer = "Koyun",
            hint = "Yünü kırkılır, sütünden peynir yapılır.",
            options = listOf("Koyun", "Tarla", "Köprü", "Değirmen"),
            acceptedKeywords = listOf("koyun", "kuzu"),
        ),
        RiddleData(
            question = "İki eli var, hiç yürüyemez; gece gündüz durmadan döner.",
            answer = "Saat",
            hint = "Akrep ve yelkovanı vardır.",
            options = listOf("Saat", "Pusula", "Pervane", "Değirmen"),
            acceptedKeywords = listOf("saat"),
        ),
    )

    private val puzzles = listOf(
        PuzzleData(
            kind = PuzzleKind.WORD_SCRAMBLE,
            title = "Karışık Kelime",
            prompt = "Aşağıdaki harfleri düzenleyerek klasik takvimle ilgili kelimeyi bul:",
            answer = "YAPRAK",
            hint = "Her sabah koparılan kağıt parçası.",
            scrambledLetters = listOf('K', 'A', 'P', 'R', 'Y', 'A'),
        ),
        PuzzleData(
            kind = PuzzleKind.NUMBER_SEQUENCE,
            title = "Sayı Dizisi",
            prompt = "Dizinin kuralını bul ve soru işareti yerine gelecek sayıyı seç:\n2,  6,  12,  20,  30,  ?",
            answer = "42",
            hint = "Artış miktarları sırasıyla +4, +6, +8, +10...",
            options = listOf("38", "40", "42", "44"),
        ),
        PuzzleData(
            kind = PuzzleKind.LOGIC_MATH,
            title = "Mantık Sorusu",
            prompt = "Bir takvimde ocak ayı 31 gün sürüyor. Ayın 1'i Salı ise 29'u hangi gündür?",
            answer = "Salı",
            hint = "Her 7 günde bir aynı haftanın gününe dönülür (29 - 1 = 28 = 4×7).",
            options = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe"),
        ),
        PuzzleData(
            kind = PuzzleKind.WORD_SCRAMBLE,
            title = "Karışık Kelime",
            prompt = "Harfleri doğru sıraya koyarak sabahların vazgeçilmezini bul:",
            answer = "KAHVE",
            hint = "Kırk yıl hatırı vardır.",
            scrambledLetters = listOf('V', 'E', 'K', 'H', 'A'),
        ),
        PuzzleData(
            kind = PuzzleKind.NUMBER_SEQUENCE,
            title = "Sayı Dizisi",
            prompt = "Fibonacci tarzı artış: sıradaki sayı hangisidir?\n1,  1,  2,  3,  5,  8,  13,  ?",
            answer = "21",
            hint = "Her sayı, kendisinden önceki iki sayının toplamıdır.",
            options = listOf("18", "20", "21", "24"),
        ),
        PuzzleData(
            kind = PuzzleKind.WORD_SCRAMBLE,
            title = "Karışık Kelime",
            prompt = "Geceleri gökyüzünde yol gösteren kelimeyi çöz:",
            answer = "YILDIZ",
            hint = "Gece karanlığında parıldar.",
            scrambledLetters = listOf('Z', 'I', 'L', 'Y', 'I', 'D'),
        ),
        PuzzleData(
            kind = PuzzleKind.LOGIC_MATH,
            title = "Hızlı Zeka Sorusu",
            prompt = "Bir sepette 5 elma var. 5 arkadaş birer elma alıyor ama sepette 1 elma kalıyor. Nasıl olabilir?",
            answer = "Son kişi sepetle aldı",
            hint = "Elmalardan biri sepetin içindeyken verilebilir.",
            options = listOf("Biri ikiye bölündü", "Son kişi sepetle aldı", "Biri geri koydu", "Elmalar sihirliydi"),
        ),
        PuzzleData(
            kind = PuzzleKind.WORD_SCRAMBLE,
            title = "Karışık Kelime",
            prompt = "Zamanın en zarif mevsimini bul:",
            answer = "BAHAR",
            hint = "Çiçeklerin açtığı, havaların ısındığı dönem.",
            scrambledLetters = listOf('R', 'A', 'H', 'B', 'A'),
        ),
        PuzzleData(
            kind = PuzzleKind.NUMBER_SEQUENCE,
            title = "Sayı Dizisi",
            prompt = "Kuralı yakala ve eksik sayıyı bul:\n3,  9,  27,  81,  ?",
            answer = "243",
            hint = "Her adım önceki sayının 3 katıdır.",
            options = listOf("162", "216", "243", "270"),
        ),
        PuzzleData(
            kind = PuzzleKind.WORD_SCRAMBLE,
            title = "Karışık Kelime",
            prompt = "Karışık harflerden huzurlu bir kelime oluştur:",
            answer = "HUZUR",
            hint = "Sakin ve dingin bir kalbin hali.",
            scrambledLetters = listOf('R', 'Z', 'U', 'H', 'U'),
        ),
    )

    private val dailyTasks = listOf(
        DailyTaskData(
            title = "5 Dakikalık Sessiz Çay/Kahve Molası",
            description = "Telefonu kenara bırakıp sıcak içeceğini içerken pencereden dışarıyı izle ve 3 derin nefes al.",
            categoryLabel = "Zihin Dinlendirme",
            durationLabel = "5 dk",
        ),
        DailyTaskData(
            title = "Bir Teşekkür Mesajı Gönder",
            description = "Uzun zamandır konuşmadığın ama değer verdiğin birine kısa ve içten bir mesaj yaz.",
            categoryLabel = "Bağlantı",
            durationLabel = "2 dk",
        ),
        DailyTaskData(
            title = "Çalışma Masanı Yenile",
            description = "Bulunduğun masadaki gereksiz 5 eşyayı kaldırıp çalışma alanına ferahlık kazandır.",
            categoryLabel = "Düzen",
            durationLabel = "5 dk",
        ),
        DailyTaskData(
            title = "Günün 3 Küçük Şükrünü Yaz",
            description = "Bugün seni hafifçe bile olsa gülümseten üç küçük anı aşağıdaki not alanına kaydet.",
            categoryLabel = "Farkındalık",
            durationLabel = "3 dk",
        ),
        DailyTaskData(
            title = "10 Sayfa Okuma Saati",
            description = "Akşam yatmadan önce ekrana bakmak yerine elindeki bir kitaptan en az 10 sayfa oku.",
            categoryLabel = "Kültür",
            durationLabel = "15 dk",
        ),
        DailyTaskData(
            title = "Güneş ve Temiz Hava",
            description = "Bugün en az 10 dakika tempolu bir yürüyüş yap ya da balkonda temiz hava al.",
            categoryLabel = "Sağlık",
            durationLabel = "10 dk",
        ),
        DailyTaskData(
            title = "Su Alışkanlığını Tazele",
            description = "Yanına büyük bir bardak su al ve bir sonraki işine başlamadan önce yavaşça iç.",
            categoryLabel = "Sağlık",
            durationLabel = "1 dk",
        ),
        DailyTaskData(
            title = "Yarın İçin Tek Bir Öncelik Seç",
            description = "Yarın tamamlarsan kendini iyi hissedeceğin tek bir önemli işi belirleyip hatırlatıcı ekle.",
            categoryLabel = "Planlama",
            durationLabel = "3 dk",
        ),
        DailyTaskData(
            title = "Kısa Bir Esneme Molası",
            description = "Omuzlarını, boynunu ve belini nazikçe 3 dakika esnet; duruşunu yenile.",
            categoryLabel = "Sağlık",
            durationLabel = "3 dk",
        ),
        DailyTaskData(
            title = "Sevdiğin Bir Şarkıyı Gözlerin Kapalı Dinle",
            description = "Sadece müziğe odaklanıp başka hiçbir şey yapmadan 4 dakika kendine hediye et.",
            categoryLabel = "Keyif",
            durationLabel = "4 dk",
        ),
    )
}
