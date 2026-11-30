package com.meal.presentation.notifications

import com.meal.domain.model.DailyReminder
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.model.defaultReminder
import com.meal.domain.model.defaultReminderTime
import com.meal.domain.model.enums.MealType
import kotlinx.datetime.LocalTime

data class MealReminderUiState(
    val mealType: MealType,
    val enabled: Boolean,
    val time: LocalTime
)

data class NotificationSettingsUiState(
    val reminders: List<MealReminderUiState> = MealType.entries.map {
        MealReminderUiState(mealType = it, enabled = false, time = it.defaultReminderTime())
    },
    val dailyReminders: List<DailyReminder> = DailyReminderKind.entries.map { it.defaultReminder() },
    val isLoading: Boolean = true
)
