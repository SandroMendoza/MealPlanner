package com.meal.data.repository

import com.meal.data.datasource.DailyReminderLocalDataSource
import com.meal.domain.model.DailyReminder
import com.meal.domain.repository.DailyReminderRepository
import kotlinx.coroutines.flow.Flow

class DailyReminderRepositoryImpl(
    private val localDataSource: DailyReminderLocalDataSource
) : DailyReminderRepository {

    override fun getReminders(): Flow<List<DailyReminder>> = localDataSource.reminders

    override suspend fun updateReminder(reminder: DailyReminder) {
        localDataSource.update(reminder)
    }
}
