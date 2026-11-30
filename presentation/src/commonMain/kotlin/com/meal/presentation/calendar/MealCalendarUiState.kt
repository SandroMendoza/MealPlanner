package com.meal.presentation.calendar

import com.meal.domain.model.MealPlanEntry
import com.meal.domain.model.WeekTemplate
import com.meal.presentation.common.today
import kotlinx.datetime.LocalDate

enum class CalendarViewMode { DAY, WEEK }

/** Meals to plan onto the week shown, all at once. */
sealed interface WeekFill {
    data object RepeatLastWeek : WeekFill
    data class Template(val template: WeekTemplate) : WeekFill
}

/** The outcome of a week action, shown once. */
sealed interface WeekActionMessage {
    data class MealsAdded(val count: Int) : WeekActionMessage
    data class TemplateSaved(val name: String) : WeekActionMessage
}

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
    val templates: List<WeekTemplate> = emptyList(),
    /** A fill waiting for the user to agree to add to the meals already in the week. */
    val pendingWeekFill: WeekFill? = null,
    val weekActionMessage: WeekActionMessage? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    fun entriesFor(date: LocalDate): List<MealPlanEntry> =
        entries.filter { it.date == date }.sortedBy { it.mealType.ordinal }

    fun isLocked(date: LocalDate): Boolean = lockPastDates && date < today()
}
