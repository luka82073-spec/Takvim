package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class CalendarMode(val labelTr: String) {
    TEAR_OFF("Duvar Yaprağı"),
    MONTHLY("Masa Takvimi"),
    ;
    companion object {
        fun fromRaw(raw: String?): CalendarMode =
            entries.firstOrNull { it.name == raw } ?: TEAR_OFF
    }
}

enum class PaperTheme(
    val labelTr: String,
    val subtitleTr: String,
    val isUnlockable: Boolean = false,
    val emoji: String = "",
) {
    CLASSIC_CREAM("Klasik Krem", "Sıcak pamuklu kağıt"),
    SAGE_MIST("Adaçayı", "Sakin doğa tonu"),
    DUSTY_ROSE("Gül Kurusu", "Yumuşak nostaljik ton"),
    MIDNIGHT_PAPER("Gece Kağıdı", "Koyu okuma modu"),
    WINTER_FESTIVE("Kış & Noel", "Noel özel ödülü", isUnlockable = true, emoji = "🎄"),
    EID_EMERALD("Zümrüt Bayram", "Ramazan Bayramı ödülü", isUnlockable = true, emoji = "🌙"),
    FESTIVE_AMBER("Bereket Kehribarı", "Kurban Bayramı ödülü", isUnlockable = true, emoji = "✨"),
    APRIL_SKY("23 Nisan Gökyüzü", "Çocuk Bayramı ödülü", isUnlockable = true, emoji = "🎈"),
    REPUBLIC_GOLD("Cumhuriyet Altını", "29 Ekim özel ödülü", isUnlockable = true, emoji = "🏛️"),
    SPRING_BLOSSOM("Bahar Çiçeği", "Hıdırellez özel ödülü", isUnlockable = true, emoji = "🌸"),
    ;
    companion object {
        fun fromRaw(raw: String?): PaperTheme =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_CREAM
    }
}

enum class AccentColorKey(val labelTr: String) {
    CRIMSON("Takvim Kırmızısı"),
    COBALT("Çini Mavisi"),
    EMERALD("Zümrüt"),
    AMBER("Kehribar"),
    PLUM("Mürdüm"),
    ;
    companion object {
        fun fromRaw(raw: String?): AccentColorKey =
            entries.firstOrNull { it.name == raw } ?: CRIMSON
    }
}

enum class CalendarFontStyle(val labelTr: String, val subtitleTr: String) {
    SERIF("Klasik Serif", "Maarif takvim tarzı"),
    SANS("Modern Sans", "Sade ve ferah"),
    NOSTALGIC("Daktilo", "Monospace nostalji"),
    ;
    companion object {
        fun fromRaw(raw: String?): CalendarFontStyle =
            entries.firstOrNull { it.name == raw } ?: SERIF
    }
}

enum class ReminderCategory(val labelTr: String) {
    GENERAL("Genel"),
    MORNING("Sabah Özeti"),
    GAME("Mini Oyun"),
    TASK("Günlük Görev"),
    SPECIAL("Özel Gün"),
    ;
    companion object {
        fun fromRaw(raw: String?): ReminderCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class RepeatType(val labelTr: String) {
    ONCE("Tek Seferlik"),
    DAILY("Her Gün"),
    WEEKDAYS("Hafta İçi"),
    WEEKENDS("Hafta Sonu"),
    CUSTOM("Seçili Günler"),
    ;
    companion object {
        fun fromRaw(raw: String?): RepeatType =
            entries.firstOrNull { it.name == raw } ?: DAILY
    }
}

enum class LeafMood(val labelTr: String, val emoji: String) {
    CALM("Huzurlu", "☕"),
    HAPPY("Neşeli", "☀️"),
    FOCUSED("Odaklı", "🎯"),
    TIRED("Yorgun", "🌙"),
    INSPIRED("İlham Dolu", "✨"),
    ;
    companion object {
        fun fromRaw(raw: String?): LeafMood =
            entries.firstOrNull { it.name == raw } ?: CALM
    }
}

enum class FountainPenMark(val labelTr: String, val symbol: String) {
    NONE("Sil", "✕"),
    CIRCLE("Halka", "○"),
    UNDERLINE("Çizgi", "—"),
    CHECK("Onay", "✓"),
    CROSS("Çarpı", "✗"),
    ;
    companion object {
        fun fromRaw(raw: String?): FountainPenMark =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class FountainInkColor(val labelTr: String, val hex: Long) {
    ROYAL_BLUE("Lacivert", 0xFF1D3E8A),
    CRIMSON("Bordo", 0xFF9E1F2A),
    EMERALD("Zümrüt", 0xFF186A4C),
    SEPIA("Sepya", 0xFF6B4226),
    ;
    companion object {
        fun fromRaw(raw: String?): FountainInkColor =
            entries.firstOrNull { it.name == raw } ?: ROYAL_BLUE
    }
}

@Keep
@IgnoreExtraProperties
data class CalendarSettings(
    val userId: String = "",
    val calendarMode: String = CalendarMode.TEAR_OFF.name,
    val paperTheme: String = PaperTheme.CLASSIC_CREAM.name,
    val accentKey: String = AccentColorKey.CRIMSON.name,
    val fontStyle: String = CalendarFontStyle.SERIF.name,
    val showClockSeconds: Boolean = true,
    val showDailyQuote: Boolean = true,
    val showMoonPhase: Boolean = true,
    val showWeekNumber: Boolean = true,
    val hapticEnabled: Boolean = true,
    val morningGameEnabled: Boolean = true,
    val morningGameHour: Long = 9L,
    val morningGameMinute: Long = 0L,
    val eveningTaskEnabled: Boolean = true,
    val eveningTaskHour: Long = 20L,
    val eveningTaskMinute: Long = 30L,
    val totalPoints: Long = 0L,
    val currentStreak: Long = 0L,
    val lastCompletedDateKey: String = "",
    val unlockedThemes: List<String> = emptyList(),
    val holidayCompletedIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val modeEnum: CalendarMode get() = CalendarMode.fromRaw(calendarMode)
    val themeEnum: PaperTheme get() = PaperTheme.fromRaw(paperTheme)
    val accentEnum: AccentColorKey get() = AccentColorKey.fromRaw(accentKey)
    val fontEnum: CalendarFontStyle get() = CalendarFontStyle.fromRaw(fontStyle)
    fun isThemeUnlocked(theme: PaperTheme): Boolean = !theme.isUnlockable || theme.name in unlockedThemes
}

@Keep
@IgnoreExtraProperties
data class ReminderItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val note: String = "",
    val category: String = ReminderCategory.GENERAL.name,
    val dateKey: String = "",
    val hour: Long = 9L,
    val minute: Long = 0L,
    val repeatType: String = RepeatType.DAILY.name,
    val repeatDays: List<Long> = emptyList(),
    val enabled: Boolean = true,
    val notifySound: Boolean = true,
    val completedDates: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: ReminderCategory get() = ReminderCategory.fromRaw(category)
    val repeatEnum: RepeatType get() = RepeatType.fromRaw(repeatType)
    val formattedTime: String get() = "%02d:%02d".format(hour.toInt().coerceIn(0, 23), minute.toInt().coerceIn(0, 59))
}

@Keep
@IgnoreExtraProperties
data class DailyGameProgress(
    val userId: String = "",
    val dateKey: String = "",
    val riddleSolved: Boolean = false,
    val riddleHintsUsed: Long = 0L,
    val puzzleSolved: Boolean = false,
    val taskCompleted: Boolean = false,
    val taskNote: String = "",
    val pointsEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val completedCount: Int
        get() = listOf(riddleSolved, puzzleSolved, taskCompleted).count { it }
    val allCompleted: Boolean
        get() = riddleSolved && puzzleSolved && taskCompleted
}

@Keep
@IgnoreExtraProperties
data class DailyNote(
    val userId: String = "",
    val dateKey: String = "",
    val content: String = "",
    val mood: String = LeafMood.CALM.name,
    val penMark: String = FountainPenMark.NONE.name,
    val penInk: String = FountainInkColor.ROYAL_BLUE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val moodEnum: LeafMood get() = LeafMood.fromRaw(mood)
    val penMarkEnum: FountainPenMark get() = FountainPenMark.fromRaw(penMark)
    val penInkEnum: FountainInkColor get() = FountainInkColor.fromRaw(penInk)
    val hasPenMark: Boolean get() = penMarkEnum != FountainPenMark.NONE
}
