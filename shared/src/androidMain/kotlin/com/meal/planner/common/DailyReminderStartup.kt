package com.meal.planner.common

import com.meal.domain.repository.DailyReminderRepository
import com.meal.domain.service.DailyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/**
 * Schedules every daily reminder's next run. Some are on by default, so nothing else would
 * schedule them before the user opens Notification settings; scheduling again only moves the
 * single pending alarm.
 */
suspend fun scheduleDailyReminders() {
    val koin = GlobalContext.get()
    val reminders = koin.get<DailyReminderRepository>().getReminders().first()
    koin.get<DailyReminderScheduler>().rescheduleAll(reminders)
}

fun scheduleDailyRemindersInBackground() {
    CoroutineScope(Dispatchers.Default).launch { scheduleDailyReminders() }
}
