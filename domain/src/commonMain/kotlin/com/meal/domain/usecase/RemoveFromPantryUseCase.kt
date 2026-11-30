package com.meal.domain.usecase

import com.meal.domain.repository.PantryRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RemoveFromPantryUseCase(
    private val repository: PantryRepository
) {
    suspend fun execute(ingredientId: Uuid) = repository.removeItem(ingredientId)
}
