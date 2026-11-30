package com.meal.domain.service

import com.meal.domain.model.DailyReminder

interface DailyReminderScheduler {
    /** Schedules the reminder's next run, or cancels it when [DailyReminder.enabled] is false. */
    fun schedule(reminder: DailyReminder)
    fun rescheduleAll(reminders: List<DailyReminder>)
}
