package com.example.data

import kotlinx.coroutines.flow.Flow

interface CalendarDataSource {
    fun observeSettings(userId: String): Flow<CalendarSettings>
    suspend fun saveSettingsUpdate(userId: String, updates: Map<String, Any>): Result<Unit>

    fun observeReminders(userId: String): Flow<List<ReminderItem>>
    suspend fun addReminder(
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
    ): Result<String>

    suspend fun updateReminder(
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
    ): Result<Unit>

    suspend fun toggleReminderEnabled(userId: String, reminderId: String, enabled: Boolean): Result<Unit>
    suspend fun toggleReminderCompletedForDate(
        userId: String,
        reminder: ReminderItem,
        dateKey: String,
    ): Result<Unit>

    suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit>

    fun observeAllGameProgress(userId: String): Flow<Map<String, DailyGameProgress>>
    suspend fun upsertGameProgress(
        userId: String,
        dateKey: String,
        riddleSolved: Boolean,
        riddleHintsUsed: Long,
        puzzleSolved: Boolean,
        taskCompleted: Boolean,
        taskNote: String,
        pointsEarned: Long,
    ): Result<Unit>

    fun observeAllDailyNotes(userId: String): Flow<Map<String, DailyNote>>
    suspend fun saveDailyNote(
        userId: String,
        dateKey: String,
        content: String,
        mood: LeafMood,
    ): Result<Unit>

    suspend fun savePenMark(
        userId: String,
        dateKey: String,
        penMark: FountainPenMark,
        penInk: FountainInkColor,
    ): Result<Unit>

    fun observeAllDeskInk(userId: String): Flow<Map<String, String>>
    suspend fun saveDeskInk(
        userId: String,
        monthKey: String,
        inkData: String,
    ): Result<Unit>
}
