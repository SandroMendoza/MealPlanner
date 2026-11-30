package com.meal.domain.usecase

import com.meal.domain.model.MealPlanEntry
import com.meal.domain.model.ShoppingListItem
import com.meal.domain.repository.ShoppingListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.datetime.LocalDate

class GenerateShoppingListUseCase(
    private val getWeeklyMealPlanUseCase: GetWeeklyMealPlanUseCase,
    private val shoppingListRepository: ShoppingListRepository
) {
    fun execute(rangeStart: LocalDate, rangeEnd: LocalDate): Flow<List<ShoppingListItem>> {
        val syncing = getWeeklyMealPlanUseCase.execute(rangeStart, rangeEnd)
            .onEach { entries -> shoppingListRepository.syncGeneratedItems(rangeStart, rangeEnd, aggregate(entries)) }
        return combine(syncing, shoppingListRepository.getItems(rangeStart, rangeEnd)) { _, items -> items }
    }

    private fun aggregate(entries: List<MealPlanEntry>): List<ShoppingListItem> {
        val aggregated = linkedMapOf<String, ShoppingListItem>()
        entries.forEach { entry ->
            val factor = entry.servingsFactor
            entry.recipe.ingredients.forEach { ingredient ->
                val quantity = ingredient.quantity * factor
                val key = "${ingredient.ingredient.name.lowercase().trim()}|${ingredient.unit.name}"
                val existing = aggregated[key]
                aggregated[key] = if (existing != null) {
                    existing.copy(totalQuantity = (existing.totalQuantity ?: 0.0) + quantity)
                } else {
                    ShoppingListItem(
                        itemKey = key,
                        name = ingredient.ingredient.name.trim(),
                        totalQuantity = quantity,
                        unit = ingredient.unit,
                        checked = false
                    )
                }
            }
        }
        return aggregated.values.toList()
    }
}
