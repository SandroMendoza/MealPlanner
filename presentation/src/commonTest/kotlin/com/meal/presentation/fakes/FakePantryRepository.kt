package com.meal.presentation.fakes

import com.meal.domain.model.Ingredient
import com.meal.domain.model.PantryItem
import com.meal.domain.repository.PantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class FakePantryRepository(initial: List<PantryItem> = emptyList()) : PantryRepository {
    val items = MutableStateFlow(initial)

    override fun getPantryItems(): Flow<List<PantryItem>> = items

    override suspend fun addItems(names: Collection<String>, addedOn: LocalDate): Int {
        val existing = items.value.map { it.ingredient.name.lowercase() }.toSet()
        val added = names.distinctBy { it.lowercase() }.filter { it.lowercase() !in existing }
        items.value = items.value + added.map { PantryItem(Ingredient(Uuid.random(), it), addedOn) }
        return added.size
    }

    override suspend fun removeItem(ingredientId: Uuid) {
        items.value = items.value.filterNot { it.ingredient.id == ingredientId }
    }

    override suspend fun setExpiry(ingredientId: Uuid, expiresOn: LocalDate?) {
        items.value = items.value.map { if (it.ingredient.id == ingredientId) it.copy(expiresOn = expiresOn) else it }
    }
}
