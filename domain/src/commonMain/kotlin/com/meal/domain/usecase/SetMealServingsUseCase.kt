package com.meal.domain.usecase

import com.meal.domain.model.ServingsScaling
import com.meal.domain.repository.MealPlanRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class SetMealServingsUseCase(
    private val repository: MealPlanRepository
) {
    /** Sets how many people a planned meal is for; null goes back to the recipe's own servings. */
    suspend fun execute(slotId: Uuid, servings: Int?) =
        repository.setMealSlotServings(
            slotId,
            servings?.coerceIn(ServingsScaling.MIN_SERVINGS, ServingsScaling.MAX_SERVINGS)
        )
}
