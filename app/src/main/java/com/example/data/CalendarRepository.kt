package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CalendarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) : CalendarDataSource {
    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore erişimi için Google girişi gereklidir.")
        if (expectedUid != null && uid != expectedUid) {
            throw IllegalStateException("Kullanıcı oturumu değişti; işlem iptal edildi.")
        }
        return uid
    }

    // --- Settings ---
    override fun observeSettings(userId: String): Flow<CalendarSettings> = flow {
        val path = "users/$userId/settings/$SETTINGS_DOC_ID"
        emitAll(
            db.collection("users").document(userId)
                .collection("settings").document(SETTINGS_DOC_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CalendarSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ) ?: CalendarSettings(userId = userId)
                }
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun saveSettingsUpdate(userId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "users/$userId/settings/$SETTINGS_DOC_ID"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("settings").document(SETTINGS_DOC_ID)
            val exists = docRef.get().await().exists()
            if (exists) {
                val safeUpdates = updates.toMutableMap()
                safeUpdates.remove("userId")
                safeUpdates.remove("createdAt")
                safeUpdates["updatedAt"] = FieldValue.serverTimestamp()
                docRef.update(safeUpdates).await()
            } else {
                val defaults = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "calendarMode" to CalendarMode.TEAR_OFF.name,
                    "paperTheme" to PaperTheme.CLASSIC_CREAM.name,
                    "accentKey" to AccentColorKey.CRIMSON.name,
                    "fontStyle" to CalendarFontStyle.SERIF.name,
                    "showClockSeconds" to true,
                    "showDailyQuote" to true,
                    "showMoonPhase" to true,
                    "showWeekNumber" to true,
                    "hapticEnabled" to true,
                    "morningGameEnabled" to true,
                    "morningGameHour" to 9L,
                    "morningGameMinute" to 0L,
                    "eveningTaskEnabled" to true,
                    "eveningTaskHour" to 20L,
                    "eveningTaskMinute" to 30L,
                    "totalPoints" to 0L,
                    "currentStreak" to 0L,
                    "lastCompletedDateKey" to "",
                    "unlockedThemes" to emptyList<String>(),
                    "holidayCompletedIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                updates.forEach { (k, v) ->
                    if (k != "userId" && k != "createdAt") defaults[k] = v
                }
                docRef.set(defaults).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Reminders ---
    override fun observeReminders(userId: String): Flow<List<ReminderItem>> = flow {
        val path = "users/$userId/reminders"
        emitAll(
            db.collection("users").document(userId)
                .collection("reminders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ReminderItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(compareBy<ReminderItem> { it.hour }.thenBy { it.minute }.thenBy { it.title })
                }
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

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
        var path = "users/$userId/reminders"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Hatırlatıcı başlığı boş olamaz." }
            val cleanNote = note.trim().take(500)
            val docRef = db.collection("users").document(uid).collection("reminders").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "note" to cleanNote,
                "category" to category.name,
                "dateKey" to dateKey.take(16),
                "hour" to hour.coerceIn(0, 23).toLong(),
                "minute" to minute.coerceIn(0, 59).toLong(),
                "repeatType" to repeatType.name,
                "repeatDays" to repeatDays.distinct().filter { it in 1..7 }.take(7).map { it.toLong() },
                "enabled" to enabled,
                "notifySound" to notifySound,
                "completedDates" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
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
        val path = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId(userId)
            require(reminderId.isNotBlank()) { "Geçersiz hatırlatıcı kimliği." }
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Hatırlatıcı başlığı boş olamaz." }
            val docRef = db.collection("users").document(uid)
                .collection("reminders").document(reminderId)
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "note" to note.trim().take(500),
                    "category" to category.name,
                    "dateKey" to dateKey.take(16),
                    "hour" to hour.coerceIn(0, 23).toLong(),
                    "minute" to minute.coerceIn(0, 59).toLong(),
                    "repeatType" to repeatType.name,
                    "repeatDays" to repeatDays.distinct().filter { it in 1..7 }.take(7).map { it.toLong() },
                    "enabled" to enabled,
                    "notifySound" to notifySound,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleReminderEnabled(userId: String, reminderId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("reminders").document(reminderId)
                .update(
                    mapOf(
                        "enabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleReminderCompletedForDate(
        userId: String,
        reminder: ReminderItem,
        dateKey: String,
    ): Result<Unit> {
        val path = "users/$userId/reminders/${reminder.id}"
        return try {
            val uid = requireUserId(userId)
            val updated = if (dateKey in reminder.completedDates) {
                reminder.completedDates.filterNot { it == dateKey }
            } else {
                (reminder.completedDates + dateKey).distinct().takeLast(366)
            }
            db.collection("users").document(uid)
                .collection("reminders").document(reminder.id)
                .update(
                    mapOf(
                        "completedDates" to updated,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val path = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("reminders").document(reminderId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Game Progress ---
    override fun observeAllGameProgress(userId: String): Flow<Map<String, DailyGameProgress>> = flow {
        val path = "users/$userId/gameProgress"
        emitAll(
            db.collection("users").document(userId)
                .collection("gameProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyGameProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.dateKey }
                }
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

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
        val path = "users/$userId/gameProgress/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("gameProgress").document(dateKey)
            val exists = docRef.get().await().exists()
            val clampedHints = riddleHintsUsed.coerceIn(0L, 10L)
            val clampedPoints = pointsEarned.coerceIn(0L, 1000L)
            val cleanNote = taskNote.trim().take(400)
            if (exists) {
                docRef.update(
                    mapOf(
                        "riddleSolved" to riddleSolved,
                        "riddleHintsUsed" to clampedHints,
                        "puzzleSolved" to puzzleSolved,
                        "taskCompleted" to taskCompleted,
                        "taskNote" to cleanNote,
                        "pointsEarned" to clampedPoints,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "riddleSolved" to riddleSolved,
                        "riddleHintsUsed" to clampedHints,
                        "puzzleSolved" to puzzleSolved,
                        "taskCompleted" to taskCompleted,
                        "taskNote" to cleanNote,
                        "pointsEarned" to clampedPoints,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Daily Notes ---
    override fun observeAllDailyNotes(userId: String): Flow<Map<String, DailyNote>> = flow {
        val path = "users/$userId/dailyNotes"
        emitAll(
            db.collection("users").document(userId)
                .collection("dailyNotes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DailyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.dateKey }
                }
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun saveDailyNote(
        userId: String,
        dateKey: String,
        content: String,
        mood: LeafMood,
    ): Result<Unit> {
        val path = "users/$userId/dailyNotes/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("dailyNotes").document(dateKey)
            val exists = docRef.get().await().exists()
            val cleanContent = content.trim().take(800)
            if (exists) {
                docRef.update(
                    mapOf(
                        "content" to cleanContent,
                        "mood" to mood.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "content" to cleanContent,
                        "mood" to mood.name,
                        "penMark" to FountainPenMark.NONE.name,
                        "penInk" to FountainInkColor.ROYAL_BLUE.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun savePenMark(
        userId: String,
        dateKey: String,
        penMark: FountainPenMark,
        penInk: FountainInkColor,
    ): Result<Unit> {
        val path = "users/$userId/dailyNotes/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("dailyNotes").document(dateKey)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "penMark" to penMark.name,
                        "penInk" to penInk.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "content" to "",
                        "mood" to LeafMood.CALM.name,
                        "penMark" to penMark.name,
                        "penInk" to penInk.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Freehand Desk Ink Layer ---
    override fun observeAllDeskInk(userId: String): Flow<Map<String, String>> = flow {
        val path = "users/$userId/deskInk"
        emitAll(
            db.collection("users").document(userId)
                .collection("deskInk")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DeskInkDocument::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associate { it.monthKey to it.inkData }
                }
                .catch { error ->
                    val fsErr = error.unwrapFirestoreException()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun saveDeskInk(
        userId: String,
        monthKey: String,
        inkData: String,
    ): Result<Unit> {
        val path = "users/$userId/deskInk/$monthKey"
        return try {
            val uid = requireUserId(userId)
            val safeData = inkData.take(19_500)
            val docRef = db.collection("users").document(uid)
                .collection("deskInk").document(monthKey)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "inkData" to safeData,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "monthKey" to monthKey,
                        "inkData" to safeData,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val SETTINGS_DOC_ID = "preferences"
    }
}

internal fun Throwable.unwrapFirestoreException(): FirebaseFirestoreException? =
    generateSequence(this) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
