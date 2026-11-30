package com.meal.domain.usecase

import com.meal.domain.repository.DailyReminderRepository

class GetDailyRemindersUseCase(
    private val repository: DailyReminderRepository
) {
    fun execute() = repository.getReminders()
}
