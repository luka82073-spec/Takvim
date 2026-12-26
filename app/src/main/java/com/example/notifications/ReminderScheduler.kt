package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.CalendarSettings
import com.example.data.DailyContentProvider
import com.example.data.ReminderItem
import com.example.data.RepeatType
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "yaprak_takvim_reminders"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIFY_ID = "extra_notify_id"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val EXTRA_REPEAT_TYPE = "extra_repeat_type"
    const val EXTRA_REPEAT_DAYS = "extra_repeat_days"
    const val EXTRA_SOUND = "extra_sound"

    private const val MORNING_REQ_CODE = 9001
    private const val EVENING_REQ_CODE = 9002
    private const val TAG = "ReminderScheduler"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun syncRoutineAlarms(context: Context, settings: CalendarSettings) {
        ensureNotificationChannel(context)
        if (settings.morningGameEnabled) {
            scheduleAlarm(
                context = context,
                requestCode = MORNING_REQ_CODE,
                title = "Yeni Takvim Yaprağı Hazır",
                body = "Bugünün bilmecesini ve mini bulmacasını çözerek serini sürdür!",
                hour = settings.morningGameHour.toInt(),
                minute = settings.morningGameMinute.toInt(),
                repeatType = RepeatType.DAILY,
                dateKey = "",
                repeatDays = emptyList(),
                notifySound = true,
            )
        } else {
            cancelAlarm(context, MORNING_REQ_CODE)
        }

        if (settings.eveningTaskEnabled) {
            scheduleAlarm(
                context = context,
                requestCode = EVENING_REQ_CODE,
                title = "Günlük Görev Hatırlatması",
                body = "Günün küçük görevini tamamlamayı ve yaprağına not bırakmayı unutma.",
                hour = settings.eveningTaskHour.toInt(),
                minute = settings.eveningTaskMinute.toInt(),
                repeatType = RepeatType.DAILY,
                dateKey = "",
                repeatDays = emptyList(),
                notifySound = true,
            )
        } else {
            cancelAlarm(context, EVENING_REQ_CODE)
        }
    }

    fun scheduleReminder(context: Context, reminder: ReminderItem) {
        val reqCode = (reminder.id.hashCode() and 0x0FFFFFFF) + 10000
        if (!reminder.enabled) {
            cancelAlarm(context, reqCode)
            return
        }
        ensureNotificationChannel(context)
        val bodyText = reminder.note.ifBlank { "${reminder.categoryEnum.labelTr} hatırlatıcısı" }
        scheduleAlarm(
            context = context,
            requestCode = reqCode,
            title = reminder.title,
            body = bodyText,
            hour = reminder.hour.toInt(),
            minute = reminder.minute.toInt(),
            repeatType = reminder.repeatEnum,
            dateKey = reminder.dateKey,
            repeatDays = reminder.repeatDays.map { it.toInt() },
            notifySound = reminder.notifySound,
        )
    }

    fun cancelReminder(context: Context, reminderId: String) {
        val reqCode = (reminderId.hashCode() and 0x0FFFFFFF) + 10000
        cancelAlarm(context, reqCode)
    }

    fun scheduleAlarm(
        context: Context,
        requestCode: Int,
        title: String,
        body: String,
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        dateKey: String,
        repeatDays: List<Int>,
        notifySound: Boolean,
    ) {
        val triggerMillis = computeNextTriggerMillis(hour, minute, repeatType, dateKey, repeatDays) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFY_ID, requestCode)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
            putExtra(EXTRA_REPEAT_TYPE, repeatType.name)
            putExtra(EXTRA_REPEAT_DAYS, repeatDays.toIntArray())
            putExtra(EXTRA_SOUND, notifySound)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pending)
        } catch (e: SecurityException) {
            Log.w(TAG, "AlarmManager security exception: ${e.message}")
        }
    }

    private fun cancelAlarm(context: Context, requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    private fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        dateKey: String,
        repeatDays: List<Int>,
    ): Long? {
        val now = Calendar.getInstance()
        if (repeatType == RepeatType.ONCE && dateKey.isNotBlank()) {
            val target = DailyContentProvider.calendarFromDateKey(dateKey)
            target.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            target.set(Calendar.MINUTE, minute.coerceIn(0, 59))
            target.set(Calendar.SECOND, 0)
            target.set(Calendar.MILLISECOND, 0)
            return if (target.timeInMillis > now.timeInMillis) target.timeInMillis else null
        }

        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis <= now.timeInMillis) {
            candidate.add(Calendar.DAY_OF_MONTH, 1)
        }
        repeat(8) {
            val isoDow = when (candidate.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
            val matches = when (repeatType) {
                RepeatType.ONCE, RepeatType.DAILY -> true
                RepeatType.WEEKDAYS -> isoDow in 1..5
                RepeatType.WEEKENDS -> isoDow == 6 || isoDow == 7
                RepeatType.CUSTOM -> repeatDays.isEmpty() || isoDow in repeatDays
            }
            if (matches) return candidate.timeInMillis
            candidate.add(Calendar.DAY_OF_MONTH, 1)
        }
        return candidate.timeInMillis
    }

    fun sendNotificationNow(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        withSound: Boolean = true,
    ): Boolean {
        ensureNotificationChannel(context)
        if (!hasNotificationPermission(context)) return false
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .setDefaults(if (withSound) NotificationCompat.DEFAULT_ALL else NotificationCompat.DEFAULT_LIGHTS)

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "Unable to show notification: ${e.message}")
            false
        }
    }
}
