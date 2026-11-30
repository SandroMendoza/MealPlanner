package com.meal.presentation.fakes

import com.meal.domain.model.DailyReminder
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.model.defaultReminder
import com.meal.domain.repository.DailyReminderRepository
import com.meal.domain.service.DailyReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDailyReminderRepository(
    initial: List<DailyReminder> = DailyReminderKind.entries.map { it.defaultReminder() }
) : DailyReminderRepository {
    val reminders = MutableStateFlow(initial)

    override fun getReminders(): Flow<List<DailyReminder>> = reminders

    override suspend fun updateReminder(reminder: DailyReminder) {
        reminders.value = reminders.value.map { if (it.kind == reminder.kind) reminder else it }
    }
}

class FakeDailyReminderScheduler : DailyReminderScheduler {
    val scheduled = mutableListOf<DailyReminder>()

    override fun schedule(reminder: DailyReminder) {
        scheduled += reminder
    }

    override fun rescheduleAll(reminders: List<DailyReminder>) {
        scheduled += reminders
    }
}
