package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentColorKey
import com.example.data.CalendarDataSource
import com.example.data.CalendarFontStyle
import com.example.data.CalendarMode
import com.example.data.CalendarSettings
import com.example.data.DailyContentProvider
import com.example.data.DailyGameProgress
import com.example.data.DailyNote
import com.example.data.FountainInkColor
import com.example.data.FountainPenMark
import com.example.data.HolidayEvent
import com.example.data.InkCodec
import com.example.data.InkStroke
import com.example.data.LeafMood
import com.example.data.PaperTheme
import com.example.data.ReminderCategory
import com.example.data.ReminderItem
import com.example.data.RepeatType
import com.example.data.UiState
import com.example.data.unwrapFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val labelTr: String) {
    CALENDAR("Takvim"),
    GAMES("Oyunlar"),
    REMINDERS("Hatırlatıcı"),
    CUSTOMIZE("Özelleştir"),
}

enum class GameSheetKind(val labelTr: String) {
    RIDDLE("Bilmece"),
    PUZZLE("Bulmaca"),
    TASK("Günlük Görev"),
}

sealed interface AlarmSyncEvent {
    data class SyncRoutines(val settings: CalendarSettings) : AlarmSyncEvent
    data class ScheduleReminder(val reminder: ReminderItem) : AlarmSyncEvent
    data class CancelReminder(val reminderId: String) : AlarmSyncEvent
    data class ShowMessage(val message: String) : AlarmSyncEvent
}

class CalendarViewModel(
    private val repository: CalendarDataSource,
    val currentUserId: String,
) : ViewModel() {

    private val _selectedDateKey = MutableStateFlow(DailyContentProvider.todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val initialInfo = DailyContentProvider.getDateInfo(_selectedDateKey.value)
    private val _visibleMonth = MutableStateFlow(initialInfo.year to initialInfo.month)
    val visibleMonth: StateFlow<Pair<Int, Int>> = _visibleMonth.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.CALENDAR)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _alarmEvents = MutableSharedFlow<AlarmSyncEvent>(extraBufferCapacity = 16)
    val alarmEvents: SharedFlow<AlarmSyncEvent> = _alarmEvents.asSharedFlow()

    val settingsState: StateFlow<UiState<CalendarSettings>> = repository.observeSettings(currentUserId)
        .map<CalendarSettings, UiState<CalendarSettings>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = error.unwrapFirestoreException()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing settings", fsErr ?: error)
            emit(UiState.Error((fsErr ?: error).localizedMessage ?: "Ayarlar yüklenemedi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val remindersState: StateFlow<UiState<List<ReminderItem>>> = repository.observeReminders(currentUserId)
        .map<List<ReminderItem>, UiState<List<ReminderItem>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = error.unwrapFirestoreException()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing reminders", fsErr ?: error)
            emit(UiState.Error((fsErr ?: error).localizedMessage ?: "Hatırlatıcılar yüklenemedi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val gameProgressState: StateFlow<UiState<Map<String, DailyGameProgress>>> =
        repository.observeAllGameProgress(currentUserId)
            .map<Map<String, DailyGameProgress>, UiState<Map<String, DailyGameProgress>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = error.unwrapFirestoreException()
                if (fsErr == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing game progress", fsErr ?: error)
                emit(UiState.Error((fsErr ?: error).localizedMessage ?: "Oyun ilerlemesi yüklenemedi"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    val dailyNotesState: StateFlow<UiState<Map<String, DailyNote>>> =
        repository.observeAllDailyNotes(currentUserId)
            .map<Map<String, DailyNote>, UiState<Map<String, DailyNote>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = error.unwrapFirestoreException()
                if (fsErr == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing daily notes", fsErr ?: error)
                emit(UiState.Error((fsErr ?: error).localizedMessage ?: "Notlar yüklenemedi"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private val _deskInk = MutableStateFlow<Map<String, String>>(emptyMap())
    val deskInkState: StateFlow<Map<String, String>> = _deskInk.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAllDeskInk(currentUserId)
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing desk ink", fsErr ?: error)
                }
                .collect { remoteMap ->
                    _deskInk.value = remoteMap
                }
        }
    }

    private fun currentSettings(): CalendarSettings =
        (settingsState.value as? UiState.Success)?.data ?: CalendarSettings(userId = currentUserId)

    private fun currentProgressMap(): Map<String, DailyGameProgress> =
        (gameProgressState.value as? UiState.Success)?.data ?: emptyMap()

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
        val info = DailyContentProvider.getDateInfo(dateKey)
        _visibleMonth.value = info.year to info.month
    }

    fun stepDay(delta: Int) {
        selectDate(DailyContentProvider.shiftDateKey(_selectedDateKey.value, delta))
    }

    fun jumpToToday() {
        selectDate(DailyContentProvider.todayDateKey())
    }

    fun shiftVisibleMonth(delta: Int) {
        val (y, m) = _visibleMonth.value
        _visibleMonth.value = DailyContentProvider.shiftMonth(y, m, delta)
    }

    fun setCalendarMode(mode: CalendarMode) {
        updateSettings(mapOf("calendarMode" to mode.name))
    }

    fun setPaperTheme(theme: PaperTheme) {
        if (!currentSettings().isThemeUnlocked(theme)) {
            _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Bu tema kilitli! Açmak için ilgili bayram oyununu oyna."))
            return
        }
        updateSettings(mapOf("paperTheme" to theme.name))
    }

    fun completeHolidayGame(holiday: HolidayEvent) {
        viewModelScope.launch {
            val settings = currentSettings()
            val alreadyDone = holiday.id in settings.holidayCompletedIds
            val newUnlocked = (settings.unlockedThemes + holiday.unlockTheme.name).distinct()
            val newCompleted = (settings.holidayCompletedIds + holiday.id).distinct()
            val newPoints = if (alreadyDone) settings.totalPoints else settings.totalPoints + holiday.rewardPoints
            val updates = mapOf(
                "unlockedThemes" to newUnlocked,
                "holidayCompletedIds" to newCompleted,
                "totalPoints" to newPoints,
            )
            val result = repository.saveSettingsUpdate(currentUserId, updates)
            if (result.isSuccess) {
                val msg = if (alreadyDone) {
                    "${holiday.title} yeniden tamamlandı!"
                } else {
                    "🎉 ${holiday.unlockTheme.labelTr} teması kazanıldı! (+${holiday.rewardPoints} puan)"
                }
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage(msg))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Ödül kaydedilemedi."))
            }
        }
    }

    fun applyUnlockedTheme(theme: PaperTheme) {
        updateSettings(mapOf("paperTheme" to theme.name))
        _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("${theme.labelTr} teması uygulandı!"))
    }

    fun setAccentColor(accent: AccentColorKey) {
        updateSettings(mapOf("accentKey" to accent.name))
    }

    fun setFontStyle(font: CalendarFontStyle) {
        updateSettings(mapOf("fontStyle" to font.name))
    }

    fun toggleSettingFlag(key: String, value: Boolean) {
        updateSettings(mapOf(key to value))
    }

    fun updateMorningRoutine(enabled: Boolean, hour: Int, minute: Int) {
        val updates = mapOf(
            "morningGameEnabled" to enabled,
            "morningGameHour" to hour.coerceIn(0, 23).toLong(),
            "morningGameMinute" to minute.coerceIn(0, 59).toLong(),
        )
        viewModelScope.launch {
            val result = repository.saveSettingsUpdate(currentUserId, updates)
            if (result.isSuccess) {
                val updated = currentSettings().copy(
                    morningGameEnabled = enabled,
                    morningGameHour = hour.toLong(),
                    morningGameMinute = minute.toLong(),
                )
                _alarmEvents.tryEmit(AlarmSyncEvent.SyncRoutines(updated))
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Sabah hatırlatması güncellendi"))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Ayar kaydedilemedi."))
            }
        }
    }

    fun updateEveningRoutine(enabled: Boolean, hour: Int, minute: Int) {
        val updates = mapOf(
            "eveningTaskEnabled" to enabled,
            "eveningTaskHour" to hour.coerceIn(0, 23).toLong(),
            "eveningTaskMinute" to minute.coerceIn(0, 59).toLong(),
        )
        viewModelScope.launch {
            val result = repository.saveSettingsUpdate(currentUserId, updates)
            if (result.isSuccess) {
                val updated = currentSettings().copy(
                    eveningTaskEnabled = enabled,
                    eveningTaskHour = hour.toLong(),
                    eveningTaskMinute = minute.toLong(),
                )
                _alarmEvents.tryEmit(AlarmSyncEvent.SyncRoutines(updated))
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Akşam hatırlatması güncellendi"))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Ayar kaydedilemedi."))
            }
        }
    }

    private fun updateSettings(updates: Map<String, Any>) {
        viewModelScope.launch {
            val result = repository.saveSettingsUpdate(currentUserId, updates)
            if (result.isFailure) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Değişiklik kaydedilemedi."))
            }
        }
    }

    fun saveReminder(
        editingId: String?,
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
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Lütfen bir başlık yazın."))
            return
        }
        viewModelScope.launch {
            if (editingId.isNullOrBlank()) {
                val result = repository.addReminder(
                    userId = currentUserId,
                    title = cleanTitle,
                    note = note,
                    category = category,
                    dateKey = dateKey,
                    hour = hour,
                    minute = minute,
                    repeatType = repeatType,
                    repeatDays = repeatDays,
                    enabled = enabled,
                    notifySound = notifySound,
                )
                result.onSuccess { newId ->
                    val createdItem = ReminderItem(
                        id = newId,
                        userId = currentUserId,
                        title = cleanTitle,
                        note = note.trim(),
                        category = category.name,
                        dateKey = dateKey,
                        hour = hour.toLong(),
                        minute = minute.toLong(),
                        repeatType = repeatType.name,
                        repeatDays = repeatDays.map { it.toLong() },
                        enabled = enabled,
                        notifySound = notifySound,
                    )
                    _alarmEvents.tryEmit(AlarmSyncEvent.ScheduleReminder(createdItem))
                    _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı eklendi"))
                }.onFailure {
                    _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı eklenemedi."))
                }
            } else {
                val result = repository.updateReminder(
                    userId = currentUserId,
                    reminderId = editingId,
                    title = cleanTitle,
                    note = note,
                    category = category,
                    dateKey = dateKey,
                    hour = hour,
                    minute = minute,
                    repeatType = repeatType,
                    repeatDays = repeatDays,
                    enabled = enabled,
                    notifySound = notifySound,
                )
                result.onSuccess {
                    val updatedItem = ReminderItem(
                        id = editingId,
                        userId = currentUserId,
                        title = cleanTitle,
                        note = note.trim(),
                        category = category.name,
                        dateKey = dateKey,
                        hour = hour.toLong(),
                        minute = minute.toLong(),
                        repeatType = repeatType.name,
                        repeatDays = repeatDays.map { it.toLong() },
                        enabled = enabled,
                        notifySound = notifySound,
                    )
                    _alarmEvents.tryEmit(AlarmSyncEvent.ScheduleReminder(updatedItem))
                    _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı güncellendi"))
                }.onFailure {
                    _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı güncellenemedi."))
                }
            }
        }
    }

    fun toggleReminderEnabled(reminder: ReminderItem, enabled: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleReminderEnabled(currentUserId, reminder.id, enabled)
            if (result.isSuccess) {
                val updated = reminder.copy(enabled = enabled)
                _alarmEvents.tryEmit(AlarmSyncEvent.ScheduleReminder(updated))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Durum güncellenemedi."))
            }
        }
    }

    fun toggleReminderDoneForDate(reminder: ReminderItem, dateKey: String) {
        viewModelScope.launch {
            val result = repository.toggleReminderCompletedForDate(currentUserId, reminder, dateKey)
            if (result.isFailure) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("İşaret kaydedilemedi."))
            }
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            val result = repository.deleteReminder(currentUserId, reminderId)
            if (result.isSuccess) {
                _alarmEvents.tryEmit(AlarmSyncEvent.CancelReminder(reminderId))
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı silindi"))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Hatırlatıcı silinemedi."))
            }
        }
    }

    fun markRiddleSolved(dateKey: String, hintsUsed: Int) {
        val current = currentProgressMap()[dateKey] ?: DailyGameProgress(userId = currentUserId, dateKey = dateKey)
        if (current.riddleSolved) return
        val reward = (30 - hintsUsed * 5).coerceAtLeast(15).toLong()
        saveGameOutcome(
            dateKey = dateKey,
            current = current,
            riddleSolved = true,
            riddleHintsUsed = maxOf(current.riddleHintsUsed, hintsUsed.toLong()),
            puzzleSolved = current.puzzleSolved,
            taskCompleted = current.taskCompleted,
            taskNote = current.taskNote,
            pointsDelta = reward,
            toast = "Tebrikler! Bilmece çözüldü (+$reward puan)",
        )
    }

    fun markPuzzleSolved(dateKey: String) {
        val current = currentProgressMap()[dateKey] ?: DailyGameProgress(userId = currentUserId, dateKey = dateKey)
        if (current.puzzleSolved) return
        val reward = 35L
        saveGameOutcome(
            dateKey = dateKey,
            current = current,
            riddleSolved = current.riddleSolved,
            riddleHintsUsed = current.riddleHintsUsed,
            puzzleSolved = true,
            taskCompleted = current.taskCompleted,
            taskNote = current.taskNote,
            pointsDelta = reward,
            toast = "Harika! Bulmaca çözüldü (+$reward puan)",
        )
    }

    fun saveDailyTaskCompletion(dateKey: String, completed: Boolean, note: String) {
        val current = currentProgressMap()[dateKey] ?: DailyGameProgress(userId = currentUserId, dateKey = dateKey)
        val delta = if (completed && !current.taskCompleted) 25L else 0L
        saveGameOutcome(
            dateKey = dateKey,
            current = current,
            riddleSolved = current.riddleSolved,
            riddleHintsUsed = current.riddleHintsUsed,
            puzzleSolved = current.puzzleSolved,
            taskCompleted = completed,
            taskNote = note,
            pointsDelta = delta,
            toast = if (delta > 0) "Günlük görev tamamlandı (+$delta puan)" else "Görev notu kaydedildi",
        )
    }

    private fun saveGameOutcome(
        dateKey: String,
        current: DailyGameProgress,
        riddleSolved: Boolean,
        riddleHintsUsed: Long,
        puzzleSolved: Boolean,
        taskCompleted: Boolean,
        taskNote: String,
        pointsDelta: Long,
        toast: String,
    ) {
        viewModelScope.launch {
            val newPointsForDay = (current.pointsEarned + pointsDelta).coerceIn(0L, 1000L)
            val result = repository.upsertGameProgress(
                userId = currentUserId,
                dateKey = dateKey,
                riddleSolved = riddleSolved,
                riddleHintsUsed = riddleHintsUsed,
                puzzleSolved = puzzleSolved,
                taskCompleted = taskCompleted,
                taskNote = taskNote,
                pointsEarned = newPointsForDay,
            )
            if (result.isSuccess) {
                if (pointsDelta > 0L) {
                    val settings = currentSettings()
                    val newTotalPoints = settings.totalPoints + pointsDelta
                    val todayKey = DailyContentProvider.todayDateKey()
                    val yesterdayKey = DailyContentProvider.shiftDateKey(todayKey, -1)
                    val newStreak = if (dateKey == todayKey || settings.lastCompletedDateKey.isEmpty()) {
                        when (settings.lastCompletedDateKey) {
                            dateKey -> settings.currentStreak.coerceAtLeast(1L)
                            yesterdayKey -> settings.currentStreak + 1L
                            else -> if (settings.currentStreak == 0L) 1L else if (dateKey == todayKey) 1L else settings.currentStreak
                        }
                    } else {
                        settings.currentStreak
                    }
                    val lastKey = if (dateKey >= settings.lastCompletedDateKey) dateKey else settings.lastCompletedDateKey
                    repository.saveSettingsUpdate(
                        currentUserId,
                        mapOf(
                            "totalPoints" to newTotalPoints,
                            "currentStreak" to newStreak,
                            "lastCompletedDateKey" to lastKey,
                        ),
                    )
                }
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage(toast))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Oyun ilerlemesi kaydedilemedi."))
            }
        }
    }

    fun saveDailyNote(dateKey: String, content: String, mood: LeafMood) {
        viewModelScope.launch {
            val result = repository.saveDailyNote(currentUserId, dateKey, content, mood)
            if (result.isSuccess) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Not kaydedildi"))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Not kaydedilemedi."))
            }
        }
    }

    fun applyPenMark(dateKey: String, mark: FountainPenMark, ink: FountainInkColor) {
        val existing = (dailyNotesState.value as? UiState.Success)?.data?.get(dateKey)
        // If user taps an already-marked day with the exact same mark & color, toggle it cleanly off
        val targetMark = if (
            mark != FountainPenMark.NONE &&
            existing?.penMarkEnum == mark &&
            existing.penInkEnum == ink
        ) {
            FountainPenMark.NONE
        } else {
            mark
        }
        viewModelScope.launch {
            val result = repository.savePenMark(currentUserId, dateKey, targetMark, ink)
            if (result.isFailure) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Kalem işareti kaydedilemedi."))
            }
        }
    }

    fun saveDeskInkStrokes(monthKey: String, strokes: List<InkStroke>) {
        val encoded = InkCodec.encode(strokes)
        _deskInk.value = _deskInk.value.toMutableMap().apply { put(monthKey, encoded) }
        viewModelScope.launch {
            val result = repository.saveDeskInk(currentUserId, monthKey, encoded)
            if (result.isFailure) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Yazı kaydedilemedi."))
            }
        }
    }

    fun clearDeskInk(monthKey: String) {
        _deskInk.value = _deskInk.value.toMutableMap().apply { remove(monthKey) }
        viewModelScope.launch {
            val result = repository.saveDeskInk(currentUserId, monthKey, "")
            if (result.isSuccess) {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Bu ayın mürekkebi temizlendi."))
            } else {
                _alarmEvents.tryEmit(AlarmSyncEvent.ShowMessage("Temizlenemedi."))
            }
        }
    }

    private companion object {
        const val TAG = "CalendarVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
