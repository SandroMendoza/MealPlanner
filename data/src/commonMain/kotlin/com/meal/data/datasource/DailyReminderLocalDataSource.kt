package com.meal.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.meal.data.db.MealPlannerDatabase
import com.meal.domain.model.DailyReminder
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.model.defaultReminder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalTime

class DailyReminderLocalDataSource(
    private val database: MealPlannerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries = database.dailyReminderQueries

    val reminders: Flow<List<DailyReminder>> =
        queries.selectDailyReminders()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                val byKind = rows.associateBy { it.kind }
                DailyReminderKind.entries.map { kind ->
                    byKind[kind.name]?.let { row ->
                        DailyReminder(kind, enabled = row.enabled != 0L, time = LocalTime(row.hour.toInt(), row.minute.toInt()))
                    } ?: kind.defaultReminder()
                }
            }

    suspend fun update(reminder: DailyReminder) = withContext(ioDispatcher) {
        queries.upsertDailyReminder(
            reminder.kind.name,
            if (reminder.enabled) 1L else 0L,
            reminder.time.hour.toLong(),
            reminder.time.minute.toLong()
        )
    }
}
