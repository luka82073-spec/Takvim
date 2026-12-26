package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Local on-device repository used strictly when the user chooses Guest Mode ("Misafir Olarak Devam Et").
 * Never calls Firebase Auth anonymous login or accesses Firestore while unauthenticated.
 */
class LocalGuestRepository(context: Context) : CalendarDataSource {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    private val _reminders = MutableStateFlow(loadReminders())
    private val _progress = MutableStateFlow(loadGameProgress())
    private val _notes = MutableStateFlow(loadDailyNotes())
    private val _deskInk = MutableStateFlow(loadDeskInk())

    override fun observeSettings(userId: String): Flow<CalendarSettings> = _settings.asStateFlow()

    override suspend fun saveSettingsUpdate(userId: String, updates: Map<String, Any>): Result<Unit> {
        val current = _settings.value
        var updated = current.copy(userId = GUEST_USER_ID)
        updates.forEach { (key, value) ->
            updated = when (key) {
                "calendarMode" -> updated.copy(calendarMode = value as? String ?: updated.calendarMode)
                "paperTheme" -> updated.copy(paperTheme = value as? String ?: updated.paperTheme)
                "accentKey" -> updated.copy(accentKey = value as? String ?: updated.accentKey)
                "fontStyle" -> updated.copy(fontStyle = value as? String ?: updated.fontStyle)
                "showClockSeconds" -> updated.copy(showClockSeconds = value as? Boolean ?: updated.showClockSeconds)
                "showDailyQuote" -> updated.copy(showDailyQuote = value as? Boolean ?: updated.showDailyQuote)
                "showMoonPhase" -> updated.copy(showMoonPhase = value as? Boolean ?: updated.showMoonPhase)
                "showWeekNumber" -> updated.copy(showWeekNumber = value as? Boolean ?: updated.showWeekNumber)
                "hapticEnabled" -> updated.copy(hapticEnabled = value as? Boolean ?: updated.hapticEnabled)
                "morningGameEnabled" -> updated.copy(morningGameEnabled = value as? Boolean ?: updated.morningGameEnabled)
                "morningGameHour" -> updated.copy(morningGameHour = (value as? Number)?.toLong() ?: updated.morningGameHour)
                "morningGameMinute" -> updated.copy(morningGameMinute = (value as? Number)?.toLong() ?: updated.morningGameMinute)
                "eveningTaskEnabled" -> updated.copy(eveningTaskEnabled = value as? Boolean ?: updated.eveningTaskEnabled)
                "eveningTaskHour" -> updated.copy(eveningTaskHour = (value as? Number)?.toLong() ?: updated.eveningTaskHour)
                "eveningTaskMinute" -> updated.copy(eveningTaskMinute = (value as? Number)?.toLong() ?: updated.eveningTaskMinute)
                "totalPoints" -> updated.copy(totalPoints = (value as? Number)?.toLong() ?: updated.totalPoints)
                "currentStreak" -> updated.copy(currentStreak = (value as? Number)?.toLong() ?: updated.currentStreak)
                "lastCompletedDateKey" -> updated.copy(lastCompletedDateKey = value as? String ?: updated.lastCompletedDateKey)
                "unlockedThemes" -> {
                    val list = (value as? List<*>)?.mapNotNull { it as? String } ?: updated.unlockedThemes
                    updated.copy(unlockedThemes = list.distinct())
                }
                "holidayCompletedIds" -> {
                    val list = (value as? List<*>)?.mapNotNull { it as? String } ?: updated.holidayCompletedIds
                    updated.copy(holidayCompletedIds = list.distinct())
                }
                else -> updated
            }
        }
        persistSettings(updated)
        _settings.value = updated
        return Result.success(Unit)
    }

    override fun observeReminders(userId: String): Flow<List<ReminderItem>> = _reminders.asStateFlow()

    override suspend fun addReminder(
        userId: String,
        title: String,
        note: String,
        category: ReminderCategory,
        dateKey: String,
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        repeatDays: List<Int>,
        enabled: Boolean,
        notifySound: Boolean,
    ): Result<String> {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Başlık boş olamaz."))
        val newId = "guest_${UUID.randomUUID().toString().take(8)}"
        val item = ReminderItem(
            id = newId,
            userId = GUEST_USER_ID,
            title = cleanTitle,
            note = note.trim().take(500),
            category = category.name,
            dateKey = dateKey.take(16),
            hour = hour.coerceIn(0, 23).toLong(),
            minute = minute.coerceIn(0, 59).toLong(),
            repeatType = repeatType.name,
            repeatDays = repeatDays.distinct().filter { it in 1..7 }.map { it.toLong() },
            enabled = enabled,
            notifySound = notifySound,
            completedDates = emptyList(),
        )
        val sorted = (_reminders.value + item).sortedWith(compareBy({ it.hour }, { it.minute }, { it.title }))
        persistReminders(sorted)
        _reminders.value = sorted
        return Result.success(newId)
    }

    override suspend fun updateReminder(
        userId: String,
        reminderId: String,
        title: String,
        note: String,
        category: ReminderCategory,
        dateKey: String,
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        repeatDays: List<Int>,
        enabled: Boolean,
        notifySound: Boolean,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Başlık boş olamaz."))
        val updated = _reminders.value.map { existing ->
            if (existing.id == reminderId) {
                existing.copy(
                    title = cleanTitle,
                    note = note.trim().take(500),
                    category = category.name,
                    dateKey = dateKey.take(16),
                    hour = hour.coerceIn(0, 23).toLong(),
                    minute = minute.coerceIn(0, 59).toLong(),
                    repeatType = repeatType.name,
                    repeatDays = repeatDays.distinct().filter { it in 1..7 }.map { it.toLong() },
                    enabled = enabled,
                    notifySound = notifySound,
                )
            } else existing
        }.sortedWith(compareBy({ it.hour }, { it.minute }, { it.title }))
        persistReminders(updated)
        _reminders.value = updated
        return Result.success(Unit)
    }

    override suspend fun toggleReminderEnabled(userId: String, reminderId: String, enabled: Boolean): Result<Unit> {
        val updated = _reminders.value.map {
            if (it.id == reminderId) it.copy(enabled = enabled) else it
        }
        persistReminders(updated)
        _reminders.value = updated
        return Result.success(Unit)
    }

    override suspend fun toggleReminderCompletedForDate(
        userId: String,
        reminder: ReminderItem,
        dateKey: String,
    ): Result<Unit> {
        val updatedDates = if (dateKey in reminder.completedDates) {
            reminder.completedDates.filterNot { it == dateKey }
        } else {
            (reminder.completedDates + dateKey).distinct().takeLast(366)
        }
        val updated = _reminders.value.map {
            if (it.id == reminder.id) it.copy(completedDates = updatedDates) else it
        }
        persistReminders(updated)
        _reminders.value = updated
        return Result.success(Unit)
    }

    override suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val updated = _reminders.value.filterNot { it.id == reminderId }
        persistReminders(updated)
        _reminders.value = updated
        return Result.success(Unit)
    }

    override fun observeAllGameProgress(userId: String): Flow<Map<String, DailyGameProgress>> =
        _progress.asStateFlow()

    override suspend fun upsertGameProgress(
        userId: String,
        dateKey: String,
        riddleSolved: Boolean,
        riddleHintsUsed: Long,
        puzzleSolved: Boolean,
        taskCompleted: Boolean,
        taskNote: String,
        pointsEarned: Long,
    ): Result<Unit> {
        val item = DailyGameProgress(
            userId = GUEST_USER_ID,
            dateKey = dateKey,
            riddleSolved = riddleSolved,
            riddleHintsUsed = riddleHintsUsed.coerceIn(0L, 10L),
            puzzleSolved = puzzleSolved,
            taskCompleted = taskCompleted,
            taskNote = taskNote.trim().take(400),
            pointsEarned = pointsEarned.coerceIn(0L, 1000L),
        )
        val updated = _progress.value.toMutableMap()
        updated[dateKey] = item
        persistGameProgress(updated)
        _progress.value = updated
        return Result.success(Unit)
    }

    override fun observeAllDailyNotes(userId: String): Flow<Map<String, DailyNote>> = _notes.asStateFlow()

    override suspend fun saveDailyNote(
        userId: String,
        dateKey: String,
        content: String,
        mood: LeafMood,
    ): Result<Unit> {
        val existing = _notes.value[dateKey]
        val item = DailyNote(
            userId = GUEST_USER_ID,
            dateKey = dateKey,
            content = content.trim().take(800),
            mood = mood.name,
            penMark = existing?.penMark ?: FountainPenMark.NONE.name,
            penInk = existing?.penInk ?: FountainInkColor.ROYAL_BLUE.name,
        )
        val updated = _notes.value.toMutableMap()
        updated[dateKey] = item
        persistDailyNotes(updated)
        _notes.value = updated
        return Result.success(Unit)
    }

    override suspend fun savePenMark(
        userId: String,
        dateKey: String,
        penMark: FountainPenMark,
        penInk: FountainInkColor,
    ): Result<Unit> {
        val existing = _notes.value[dateKey]
        val item = DailyNote(
            userId = GUEST_USER_ID,
            dateKey = dateKey,
            content = existing?.content ?: "",
            mood = existing?.mood ?: LeafMood.CALM.name,
            penMark = penMark.name,
            penInk = penInk.name,
        )
        val updated = _notes.value.toMutableMap()
        updated[dateKey] = item
        persistDailyNotes(updated)
        _notes.value = updated
        return Result.success(Unit)
    }

    override fun observeAllDeskInk(userId: String): Flow<Map<String, String>> = _deskInk.asStateFlow()

    override suspend fun saveDeskInk(
        userId: String,
        monthKey: String,
        inkData: String,
    ): Result<Unit> {
        val updated = _deskInk.value.toMutableMap()
        if (inkData.isBlank()) {
            updated.remove(monthKey)
        } else {
            updated[monthKey] = inkData.take(19_500)
        }
        persistDeskInk(updated)
        _deskInk.value = updated
        return Result.success(Unit)
    }

    private fun loadSettings(): CalendarSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return CalendarSettings(userId = GUEST_USER_ID)
        return try {
            val json = JSONObject(raw)
            CalendarSettings(
                userId = GUEST_USER_ID,
                calendarMode = json.optString("calendarMode", CalendarMode.TEAR_OFF.name),
                paperTheme = json.optString("paperTheme", PaperTheme.CLASSIC_CREAM.name),
                accentKey = json.optString("accentKey", AccentColorKey.CRIMSON.name),
                fontStyle = json.optString("fontStyle", CalendarFontStyle.SERIF.name),
                showClockSeconds = json.optBoolean("showClockSeconds", true),
                showDailyQuote = json.optBoolean("showDailyQuote", true),
                showMoonPhase = json.optBoolean("showMoonPhase", true),
                showWeekNumber = json.optBoolean("showWeekNumber", true),
                hapticEnabled = json.optBoolean("hapticEnabled", true),
                morningGameEnabled = json.optBoolean("morningGameEnabled", true),
                morningGameHour = json.optLong("morningGameHour", 9L),
                morningGameMinute = json.optLong("morningGameMinute", 0L),
                eveningTaskEnabled = json.optBoolean("eveningTaskEnabled", true),
                eveningTaskHour = json.optLong("eveningTaskHour", 20L),
                eveningTaskMinute = json.optLong("eveningTaskMinute", 30L),
                totalPoints = json.optLong("totalPoints", 0L),
                currentStreak = json.optLong("currentStreak", 0L),
                lastCompletedDateKey = json.optString("lastCompletedDateKey", ""),
                unlockedThemes = json.optJSONArray("unlockedThemes").toStringList(),
                holidayCompletedIds = json.optJSONArray("holidayCompletedIds").toStringList(),
            )
        } catch (_: Exception) {
            CalendarSettings(userId = GUEST_USER_ID)
        }
    }

    private fun persistSettings(s: CalendarSettings) {
        val json = JSONObject().apply {
            put("calendarMode", s.calendarMode)
            put("paperTheme", s.paperTheme)
            put("accentKey", s.accentKey)
            put("fontStyle", s.fontStyle)
            put("showClockSeconds", s.showClockSeconds)
            put("showDailyQuote", s.showDailyQuote)
            put("showMoonPhase", s.showMoonPhase)
            put("showWeekNumber", s.showWeekNumber)
            put("hapticEnabled", s.hapticEnabled)
            put("morningGameEnabled", s.morningGameEnabled)
            put("morningGameHour", s.morningGameHour)
            put("morningGameMinute", s.morningGameMinute)
            put("eveningTaskEnabled", s.eveningTaskEnabled)
            put("eveningTaskHour", s.eveningTaskHour)
            put("eveningTaskMinute", s.eveningTaskMinute)
            put("totalPoints", s.totalPoints)
            put("currentStreak", s.currentStreak)
            put("lastCompletedDateKey", s.lastCompletedDateKey)
            put("unlockedThemes", JSONArray(s.unlockedThemes))
            put("holidayCompletedIds", JSONArray(s.holidayCompletedIds))
        }
        prefs.edit().putString(KEY_SETTINGS, json.toString()).apply()
    }

    private fun loadReminders(): List<ReminderItem> {
        val raw = prefs.getString(KEY_REMINDERS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                ReminderItem(
                    id = obj.optString("id", "guest_$i"),
                    userId = GUEST_USER_ID,
                    title = obj.optString("title"),
                    note = obj.optString("note"),
                    category = obj.optString("category", ReminderCategory.GENERAL.name),
                    dateKey = obj.optString("dateKey"),
                    hour = obj.optLong("hour", 9L),
                    minute = obj.optLong("minute", 0L),
                    repeatType = obj.optString("repeatType", RepeatType.DAILY.name),
                    repeatDays = obj.optJSONArray("repeatDays").toLongList(),
                    enabled = obj.optBoolean("enabled", true),
                    notifySound = obj.optBoolean("notifySound", true),
                    completedDates = obj.optJSONArray("completedDates").toStringList(),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistReminders(list: List<ReminderItem>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("title", r.title)
                put("note", r.note)
                put("category", r.category)
                put("dateKey", r.dateKey)
                put("hour", r.hour)
                put("minute", r.minute)
                put("repeatType", r.repeatType)
                put("repeatDays", JSONArray(r.repeatDays))
                put("enabled", r.enabled)
                put("notifySound", r.notifySound)
                put("completedDates", JSONArray(r.completedDates))
            })
        }
        prefs.edit().putString(KEY_REMINDERS, arr.toString()).apply()
    }

    private fun loadGameProgress(): Map<String, DailyGameProgress> {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, DailyGameProgress>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val dk = keys.next()
                val item = obj.optJSONObject(dk) ?: continue
                map[dk] = DailyGameProgress(
                    userId = GUEST_USER_ID,
                    dateKey = dk,
                    riddleSolved = item.optBoolean("riddleSolved", false),
                    riddleHintsUsed = item.optLong("riddleHintsUsed", 0L),
                    puzzleSolved = item.optBoolean("puzzleSolved", false),
                    taskCompleted = item.optBoolean("taskCompleted", false),
                    taskNote = item.optString("taskNote", ""),
                    pointsEarned = item.optLong("pointsEarned", 0L),
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistGameProgress(map: Map<String, DailyGameProgress>) {
        val obj = JSONObject()
        map.forEach { (dk, gp) ->
            obj.put(dk, JSONObject().apply {
                put("riddleSolved", gp.riddleSolved)
                put("riddleHintsUsed", gp.riddleHintsUsed)
                put("puzzleSolved", gp.puzzleSolved)
                put("taskCompleted", gp.taskCompleted)
                put("taskNote", gp.taskNote)
                put("pointsEarned", gp.pointsEarned)
            })
        }
        prefs.edit().putString(KEY_PROGRESS, obj.toString()).apply()
    }

    private fun loadDailyNotes(): Map<String, DailyNote> {
        val raw = prefs.getString(KEY_NOTES, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, DailyNote>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val dk = keys.next()
                val item = obj.optJSONObject(dk) ?: continue
                map[dk] = DailyNote(
                    userId = GUEST_USER_ID,
                    dateKey = dk,
                    content = item.optString("content", ""),
                    mood = item.optString("mood", LeafMood.CALM.name),
                    penMark = item.optString("penMark", FountainPenMark.NONE.name),
                    penInk = item.optString("penInk", FountainInkColor.ROYAL_BLUE.name),
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistDailyNotes(map: Map<String, DailyNote>) {
        val obj = JSONObject()
        map.forEach { (dk, n) ->
            obj.put(dk, JSONObject().apply {
                put("content", n.content)
                put("mood", n.mood)
                put("penMark", n.penMark)
                put("penInk", n.penInk)
            })
        }
        prefs.edit().putString(KEY_NOTES, obj.toString()).apply()
    }

    private fun loadDeskInk(): Map<String, String> {
        val raw = prefs.getString(KEY_DESK_INK, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val mk = keys.next()
                map[mk] = obj.optString(mk, "")
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun persistDeskInk(map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (mk, data) -> obj.put(mk, data) }
        prefs.edit().putString(KEY_DESK_INK, obj.toString()).apply()
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).takeIf(String::isNotEmpty) }
    }

    private fun JSONArray?.toLongList(): List<Long> {
        if (this == null) return emptyList()
        return (0 until length()).map { optLong(it) }
    }

    companion object {
        const val GUEST_USER_ID = "guest_local_user"
        private const val PREFS_NAME = "yaprak_takvim_guest_store"
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_REMINDERS = "reminders_json"
        private const val KEY_PROGRESS = "progress_json"
        private const val KEY_NOTES = "notes_json"
        private const val KEY_DESK_INK = "desk_ink_json"

        fun isGuestModeEnabled(context: Context): Boolean =
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean("guest_mode_active", false)

        fun setGuestModeEnabled(context: Context, enabled: Boolean) {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean("guest_mode_active", enabled).apply()
        }
    }
}
