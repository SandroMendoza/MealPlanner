package com.meal.domain.repository

import com.meal.domain.model.DailyReminder
import kotlinx.coroutines.flow.Flow

interface DailyReminderRepository {
    /** One reminder per [com.meal.domain.model.DailyReminderKind], with its default until the user changes it. */
    fun getReminders(): Flow<List<DailyReminder>>
    suspend fun updateReminder(reminder: DailyReminder)
}
