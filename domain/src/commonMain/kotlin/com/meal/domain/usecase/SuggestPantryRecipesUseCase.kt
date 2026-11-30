package com.meal.domain.usecase

import com.meal.domain.model.PantrySuggestion
import com.meal.domain.model.pantrySuggestions
import com.meal.domain.repository.PantryRepository
import com.meal.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.LocalDate

class SuggestPantryRecipesUseCase(
    private val recipeRepository: RecipeRepository,
    private val pantryRepository: PantryRepository
) {
    fun execute(today: LocalDate): Flow<List<PantrySuggestion>> =
        combine(recipeRepository.getAllRecipes(), pantryRepository.getPantryItems()) { recipes, pantry ->
            pantrySuggestions(recipes, pantry, today)
        }
}
