package com.meal.planner.common

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.meal.domain.repository.SettingsRepository
import com.meal.domain.service.CookTimer
import com.meal.domain.service.CookTimerAlerts
import com.meal.domain.strings.Strings
import com.meal.domain.strings.englishStrings
import com.meal.domain.strings.strings
import com.meal.planner.shared.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Shows running cooking timers in one ongoing notification, whose countdown the system draws
 * itself, and rings and vibrates when a timer ends. The timers live in the app process, so
 * they stop if the system closes the app.
 */
class AndroidCookTimerAlerts(
    private val context: Context,
    settingsRepository: SettingsRepository,
    scope: CoroutineScope
) : CookTimerAlerts {

    private var strings: Strings = englishStrings
    private var ringtone: Ringtone? = null

    init {
        scope.launch {
            settingsRepository.getSettings().collect { strings = it.language.strings() }
        }
    }

    override fun showTimers(timers: List<CookTimer>) {
        val active = timers.filter { it.state != CookTimer.State.FINISHED }
        if (active.isEmpty()) {
            NotificationManagerCompat.from(context).cancel(RUNNING_ID)
            return
        }
        if (!canNotify()) return
        createChannels()
        val text = strings.cookTimers
        val next = active.filter { it.state == CookTimer.State.RUNNING }.minByOrNull { it.endsAtMillis ?: Long.MAX_VALUE }
        val lines = active.map { timer ->
            val status = if (timer.state == CookTimer.State.PAUSED) " (${text.paused})" else ""
            "${timer.title} · ${timer.label}$status"
        }
        val builder = NotificationCompat.Builder(context, RUNNING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_meal_reminder)
            .setContentTitle(text.runningTitle(active.size))
            .setContentText(lines.first())
            .setStyle(NotificationCompat.InboxStyle().also { style -> lines.forEach(style::addLine) })
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openAppIntent())
        val endsAt = next?.endsAtMillis
        if (endsAt != null) {
            builder.setWhen(endsAt).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        }
        NotificationManagerCompat.from(context).notify(RUNNING_ID, builder.build())
    }

    override fun timerFinished(timer: CookTimer) {
        ring()
        vibrate()
        if (!canNotify()) return
        createChannels()
        val notification = NotificationCompat.Builder(context, DONE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_meal_reminder)
            .setContentTitle(strings.cookTimers.doneTitle)
            .setContentText("${timer.title} · ${timer.label}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        NotificationManagerCompat.from(context).notify(DONE_ID_BASE + (timer.id % DONE_ID_RANGE).toInt(), notification)
    }

    override fun stopAlarm() {
        ringtone?.stop()
        ringtone = null
    }

    private fun ring() {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        ringtone?.stop()
        ringtone = RingtoneManager.getRingtone(context, uri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            play()
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val vibrator = ContextCompat.getSystemService(context, Vibrator::class.java) ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(VIBRATION_PATTERN, -1))
        } else {
            vibrator.vibrate(VIBRATION_PATTERN, -1)
        }
    }

    private fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val running = NotificationChannel(RUNNING_CHANNEL_ID, strings.cookTimers.channelName, NotificationManager.IMPORTANCE_LOW)
        // The app rings and vibrates itself when a timer ends, so the channel stays quiet.
        val done = NotificationChannel(DONE_CHANNEL_ID, strings.cookTimers.doneChannelName, NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannels(listOf(running, done))
    }

    private fun openAppIntent(): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            ?: return null
        return PendingIntent.getActivity(
            context,
            RUNNING_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private companion object {
        const val RUNNING_CHANNEL_ID = "cook_timers"
        const val DONE_CHANNEL_ID = "cook_timers_done"

        // Meal reminders use 0-3 and daily reminders 100 and up, so timers start at 200.
        const val RUNNING_ID = 200
        const val DONE_ID_BASE = 201
        const val DONE_ID_RANGE = 50L

        val VIBRATION_PATTERN = longArrayOf(0, 500, 250, 500, 250, 500)
    }
}
