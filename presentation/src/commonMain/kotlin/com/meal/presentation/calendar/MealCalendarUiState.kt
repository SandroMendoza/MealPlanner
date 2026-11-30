package com.meal.presentation.calendar

import com.meal.domain.model.MealPlanEntry
import com.meal.presentation.common.today
import kotlinx.datetime.LocalDate

enum class CalendarViewMode { DAY, WEEK }

data class MealCalendarUiState(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val selectedDate: LocalDate = weekStart,
    val days: List<LocalDate> = emptyList(),
    val entries: List<MealPlanEntry> = emptyList(),
    val lockPastDates: Boolean = false,
    val viewMode: CalendarViewMode = CalendarViewMode.DAY,
    val weekNote: String = "",
    val entryPendingRemoval: MealPlanEntry? = null,
    val entryEditingServings: MealPlanEntry? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    fun entriesFor(date: LocalDate): List<MealPlanEntry> =
        entries.filter { it.date == date }.sortedBy { it.mealType.ordinal }

    fun isLocked(date: LocalDate): Boolean = lockPastDates && date < today()
}
