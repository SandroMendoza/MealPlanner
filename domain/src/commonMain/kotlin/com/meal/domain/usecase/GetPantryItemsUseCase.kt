package com.meal.domain.usecase

import com.meal.domain.repository.PantryRepository

class GetPantryItemsUseCase(
    private val repository: PantryRepository
) {
    fun execute() = repository.getPantryItems()
}
