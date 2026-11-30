package com.meal.domain.usecase

import com.meal.domain.model.DailyReminder
import com.meal.domain.repository.DailyReminderRepository
import com.meal.domain.service.DailyReminderScheduler

class UpdateDailyReminderUseCase(
    private val repository: DailyReminderRepository,
    private val scheduler: DailyReminderScheduler
) {
    suspend fun execute(reminder: DailyReminder) {
        repository.updateReminder(reminder)
        scheduler.schedule(reminder)
    }
}
