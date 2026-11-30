package com.meal.planner.common

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.model.MealReminderMessage
import com.meal.domain.model.pantryExpiryMessage
import com.meal.domain.model.prepAheadMessage
import com.meal.domain.usecase.GetWeeklyMealPlanUseCase
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import com.meal.domain.repository.DailyReminderRepository
import com.meal.domain.repository.PantryRepository
import com.meal.domain.repository.SettingsRepository
import com.meal.domain.service.DailyReminderScheduler
import com.meal.domain.strings.strings
import com.meal.planner.navigation.Routes
import com.meal.planner.shared.R
import com.meal.presentation.common.today
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/** Posts a daily reminder when it has something to say, then schedules the next day's run. */
class DailyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)
            ?.let { name -> DailyReminderKind.entries.firstOrNull { it.name == name } }
            ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val koin = GlobalContext.get()
                val strings = koin.get<SettingsRepository>().getSettings().first().language.strings()
                val message = when (kind) {
                    DailyReminderKind.PANTRY_EXPIRY ->
                        pantryExpiryMessage(strings, koin.get<PantryRepository>().getPantryItems().first(), today())
                    DailyReminderKind.PREP_AHEAD -> {
                        val tomorrow = today().plus(1, DateTimeUnit.DAY)
                        prepAheadMessage(strings, koin.get<GetWeeklyMealPlanUseCase>().execute(tomorrow, tomorrow).first())
                    }
                }
                message?.let { showNotification(context, kind, it) }

                val reminder = koin.get<DailyReminderRepository>().getReminders().first().first { it.kind == kind }
                koin.get<DailyReminderScheduler>().schedule(reminder)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, kind: DailyReminderKind, message: MealReminderMessage) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val notification = NotificationCompat.Builder(context, FoodReminderNotifications.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_meal_reminder)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(message.title).bigText(message.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openIntent(context, kind))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(requestCode(kind), notification)
    }

    private fun openIntent(context: Context, kind: DailyReminderKind): PendingIntent {
        val route = when (kind) {
            DailyReminderKind.PANTRY_EXPIRY -> Routes.PANTRY
            DailyReminderKind.PREP_AHEAD -> Routes.CALENDAR
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mealplanner://open/$route"))
            .setPackage(context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(
            context,
            requestCode(kind),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val EXTRA_KIND = "daily_reminder_kind"

        // Meal reminders use MealType ordinals (0-3) as alarm and notification ids, so daily
        // reminders start at 100 to stay clear of them.
        fun requestCode(kind: DailyReminderKind): Int = 100 + kind.ordinal
    }
}
