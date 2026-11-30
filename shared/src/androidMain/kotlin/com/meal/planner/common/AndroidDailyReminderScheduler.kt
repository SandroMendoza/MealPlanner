package com.meal.planner.common

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.meal.domain.model.DailyReminder
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.service.DailyReminderScheduler
import java.util.Calendar

class AndroidDailyReminderScheduler(private val context: Context) : DailyReminderScheduler {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(reminder: DailyReminder) {
        val pendingIntent = pendingIntentFor(reminder.kind)
        if (!reminder.enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.time.hour)
            set(Calendar.MINUTE, reminder.time.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.timeInMillis, pendingIntent)
    }

    override fun rescheduleAll(reminders: List<DailyReminder>) {
        reminders.forEach { schedule(it) }
    }

    private fun pendingIntentFor(kind: DailyReminderKind): PendingIntent {
        val intent = Intent(context, DailyReminderReceiver::class.java)
            .putExtra(DailyReminderReceiver.EXTRA_KIND, kind.name)
        return PendingIntent.getBroadcast(
            context,
            DailyReminderReceiver.requestCode(kind),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
