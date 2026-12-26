package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.RepeatType

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Yaprak Takvim"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Bugünkü takvim hatırlatman hazır!"
        val notifyId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIFY_ID, 1001)
        val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, 9)
        val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, 0)
        val repeatType = RepeatType.fromRaw(intent.getStringExtra(ReminderScheduler.EXTRA_REPEAT_TYPE))
        val repeatDays = intent.getIntArrayExtra(ReminderScheduler.EXTRA_REPEAT_DAYS)?.toList() ?: emptyList()
        val withSound = intent.getBooleanExtra(ReminderScheduler.EXTRA_SOUND, true)

        ReminderScheduler.sendNotificationNow(context, notifyId, title, body, withSound)

        if (repeatType != RepeatType.ONCE) {
            ReminderScheduler.scheduleAlarm(
                context = context,
                requestCode = notifyId,
                title = title,
                body = body,
                hour = hour,
                minute = minute,
                repeatType = repeatType,
                dateKey = "",
                repeatDays = repeatDays,
                notifySound = withSound,
            )
        }
    }
}
