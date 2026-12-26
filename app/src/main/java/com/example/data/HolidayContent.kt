package com.example.data

import com.example.data.PaperTheme

enum class HolidayMiniGameType {
    MEMORY_MATCH,
    QUIZ,
}

data class HolidayQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
)

data class HolidayEvent(
    val id: String,
    val title: String,
    val dateLabel: String,
    val emoji: String,
    val description: String,
    val gameTitle: String,
    val gameType: HolidayMiniGameType,
    val unlockTheme: PaperTheme,
    val rewardPoints: Long = 60L,
    val monthsAndDays: List<Pair<Int, IntRange>> = emptyList(), // 1-based month, day range
    val memorySymbols: List<String> = emptyList(),
    val quizQuestions: List<HolidayQuizQuestion> = emptyList(),
)

object HolidayContentProvider {

    val allHolidays: List<HolidayEvent> = listOf(
        HolidayEvent(
            id = "christmas_newyear",
            title = "Noel & Yılbaşı Ruhu",
            dateLabel = "25 – 31 Aralık",
            emoji = "🎄",
            description = "Kışın en ışıltılı haftası! Kart eşleştirme oyununu tamamla ve karlı çam yeşili Kış & Noel temasını kazan.",
            gameTitle = "Noel Hediye Eşleştirme",
            gameType = HolidayMiniGameType.MEMORY_MATCH,
            unlockTheme = PaperTheme.WINTER_FESTIVE,
            rewardPoints = 60L,
            monthsAndDays = listOf(12 to 20..31, 1 to 1..2),
            memorySymbols = listOf("🎄", "🎁", "⭐", "❄️", "🔔", "🕯️"),
        ),
        HolidayEvent(
            id = "ramadan_eid",
            title = "Ramazan Bayramı",
            dateLabel = "Bahar • Şeker Bayramı",
            emoji = "🌙",
            description = "Paylaşma, tatlı sohbet ve bayram neşesi! Bayram bilgisini sına ve Zümrüt Bayram temasının kilidini aç.",
            gameTitle = "Bayram Şekeri Bilgi Yarışı",
            gameType = HolidayMiniGameType.QUIZ,
            unlockTheme = PaperTheme.EID_EMERALD,
            rewardPoints = 60L,
            monthsAndDays = listOf(3 to 19..23),
            quizQuestions = listOf(
                HolidayQuizQuestion(
                    question = "Ramazan Bayramı'na halk arasında hangi tatlı isimle de hitap edilir?",
                    options = listOf("Şeker Bayramı", "Çiçek Bayramı", "Hasat Bayramı", "Kar Bayramı"),
                    correctIndex = 0,
                ),
                HolidayQuizQuestion(
                    question = "Ramazan Bayramı toplam kaç gün sürer?",
                    options = listOf("2 gün", "3 gün", "4 gün", "5 gün"),
                    correctIndex = 1,
                ),
                HolidayQuizQuestion(
                    question = "Bayram ziyaretlerinde misafirlere klasik olarak hangisi ikram edilir?",
                    options = listOf("Kolonya ve şeker", "Sadece su", "Limonata ve buz", "Turşu"),
                    correctIndex = 0,
                ),
            ),
        ),
        HolidayEvent(
            id = "sacrifice_eid",
            title = "Kurban Bayramı",
            dateLabel = "Yaz • Paylaşma Bayramı",
            emoji = "✨",
            description = "Bereket ve dayanışma günleri! Kültür sorularını yanıtlayarak sıcak Kehribar Bayram temasını kazan.",
            gameTitle = "Bayram Geleneği Oyunu",
            gameType = HolidayMiniGameType.QUIZ,
            unlockTheme = PaperTheme.FESTIVE_AMBER,
            rewardPoints = 60L,
            monthsAndDays = listOf(5 to 26..30),
            quizQuestions = listOf(
                HolidayQuizQuestion(
                    question = "Kurban Bayramı'nın en önemli değerlerinden biri aşağıdakilerden hangisidir?",
                    options = listOf("Yalnız kalmak", "Paylaşmak ve dayanışma", "Sessizce oturmak", "Acele etmek"),
                    correctIndex = 1,
                ),
                HolidayQuizQuestion(
                    question = "Kurban Bayramı toplam kaç gün olarak kutlanır?",
                    options = listOf("2 gün", "3 gün", "4 gün", "7 gün"),
                    correctIndex = 2,
                ),
                HolidayQuizQuestion(
                    question = "Bayram sabahında büyüklerin elini öptükten sonra çocuklara genellikle ne verilir?",
                    options = listOf("Bayram harçlığı", "Kışlık şapka", "Ödev kağıdı", "Takvim yaprağı"),
                    correctIndex = 0,
                ),
            ),
        ),
        HolidayEvent(
            id = "april_23",
            title = "23 Nisan Çocuk Bayramı",
            dateLabel = "23 Nisan",
            emoji = "🎈",
            description = "Ulusal Egemenlik ve Çocuk Bayramı coşkusu! Eğlenceli eşleştirme oyununu bitirip Gökyüzü temasını aç.",
            gameTitle = "23 Nisan Şenlik Eşleştirme",
            gameType = HolidayMiniGameType.MEMORY_MATCH,
            unlockTheme = PaperTheme.APRIL_SKY,
            rewardPoints = 60L,
            monthsAndDays = listOf(4 to 22..24),
            memorySymbols = listOf("🎈", "🌍", "🕊️", "🎉", "☀️", "📚"),
        ),
        HolidayEvent(
            id = "republic_29",
            title = "29 Ekim Cumhuriyet Bayramı",
            dateLabel = "29 Ekim",
            emoji = "🏛️",
            description = "Cumhuriyetimizin gurur günü! Kısa tarih yarışmasını çözerek Cumhuriyet Altını temasını kazan.",
            gameTitle = "Cumhuriyet Tarihi Testi",
            gameType = HolidayMiniGameType.QUIZ,
            unlockTheme = PaperTheme.REPUBLIC_GOLD,
            rewardPoints = 60L,
            monthsAndDays = listOf(10 to 27..30),
            quizQuestions = listOf(
                HolidayQuizQuestion(
                    question = "Türkiye Cumhuriyeti hangi yılda ilan edilmiştir?",
                    options = listOf("1919", "1920", "1923", "1928"),
                    correctIndex = 2,
                ),
                HolidayQuizQuestion(
                    question = "29 Ekim 1923'te kurulan Cumhuriyet'in başkenti neresidir?",
                    options = listOf("İstanbul", "Ankara", "İzmir", "Bursa"),
                    correctIndex = 1,
                ),
                HolidayQuizQuestion(
                    question = "Cumhuriyet Bayramı her yıl hangi ayda kutlanır?",
                    options = listOf("Ağustos", "Eylül", "Ekim", "Kasım"),
                    correctIndex = 2,
                ),
            ),
        ),
        HolidayEvent(
            id = "hidirellez_spring",
            title = "Hıdırellez & Bahar Şenliği",
            dateLabel = "5 – 6 Mayıs",
            emoji = "🌸",
            description = "Doğanın uyanışı ve dilek gecesi! Bahar kartlarını eşleştirerek Bahar Çiçeği temasını kazan.",
            gameTitle = "Bahar Çiçekleri Eşleştirme",
            gameType = HolidayMiniGameType.MEMORY_MATCH,
            unlockTheme = PaperTheme.SPRING_BLOSSOM,
            rewardPoints = 60L,
            monthsAndDays = listOf(5 to 4..7),
            memorySymbols = listOf("🌸", "🌷", "🦋", "🌿", "☀️", "🍀"),
        ),
    )

    fun holidayForDateKey(dateKey: String): HolidayEvent? {
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return allHolidays.firstOrNull { holiday ->
            holiday.monthsAndDays.any { (m, range) -> m == month && day in range }
        }
    }

    fun isHolidayDateKey(dateKey: String): Boolean = holidayForDateKey(dateKey) != null

    fun holidayForTheme(theme: PaperTheme): HolidayEvent? =
        allHolidays.firstOrNull { it.unlockTheme == theme }
}
