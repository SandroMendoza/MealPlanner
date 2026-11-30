package com.meal.domain.usecase

import com.meal.domain.repository.PantryRepository
import kotlinx.datetime.LocalDate

class AddToPantryUseCase(
    private val repository: PantryRepository
) {
    /** Returns how many of [names] were not in the pantry yet. */
    suspend fun execute(names: Collection<String>, today: LocalDate): Int {
        if (names.isEmpty()) return 0
        return repository.addItems(names, today)
    }
}
