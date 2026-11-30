package com.meal.domain.usecase

import com.meal.domain.repository.PantryRepository
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class SetPantryExpiryUseCase(
    private val repository: PantryRepository
) {
    suspend fun execute(ingredientId: Uuid, expiresOn: LocalDate?) = repository.setExpiry(ingredientId, expiresOn)
}
