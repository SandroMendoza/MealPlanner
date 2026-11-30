package com.meal.domain.model

import com.meal.domain.model.enums.MealType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** A named week of meals that can be planned onto any week. */
@OptIn(ExperimentalUuidApi::class)
data class WeekTemplate(
    val id: Uuid,
    val name: String,
    val meals: List<WeekTemplateMeal>
)

/**
 * One meal of a week, placed by [dayOffset] from the week's first day (0-6) rather than by
 * date, so it can be planned onto any week.
 */
@OptIn(ExperimentalUuidApi::class)
data class WeekTemplateMeal(
    val dayOffset: Int,
    val mealType: MealType,
    val recipeId: Uuid,
    /** Null means the recipe's own servings. */
    val servings: Int? = null
) {
    fun dateIn(weekStart: LocalDate): LocalDate = weekStart.plus(dayOffset, DateTimeUnit.DAY)

    companion object {
        const val DAYS_IN_WEEK = 7

        fun from(slot: MealSlot, weekStart: LocalDate) = WeekTemplateMeal(
            dayOffset = weekStart.daysUntil(slot.date),
            mealType = slot.mealType,
            recipeId = slot.recipeId,
            servings = slot.servings
        )
    }
}
