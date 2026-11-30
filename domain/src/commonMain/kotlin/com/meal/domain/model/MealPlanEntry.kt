package com.meal.domain.model

import com.meal.domain.model.enums.MealType
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class MealPlanEntry(
    val id: Uuid,
    val date: LocalDate,
    val mealType: MealType,
    val recipe: Recipe,
    /** People this meal is cooked for; null means the recipe's own servings. */
    val servings: Int? = null
) {
    val effectiveServings: Int get() = servings ?: recipe.servings

    /** How much each ingredient amount is multiplied by for this meal. */
    val servingsFactor: Double get() = ServingsScaling.factor(recipe.servings, effectiveServings)
}
