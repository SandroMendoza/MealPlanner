package com.meal.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.meal.data.db.MealPlannerDatabase
import com.meal.domain.model.Ingredient
import com.meal.domain.model.IngredientCatalog
import com.meal.domain.model.PantryItem
import com.meal.domain.model.enums.IngredientCategory
import com.meal.domain.model.ingredientDisplayName
import com.meal.domain.model.normalizedIngredientName
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PantryLocalDataSource(
    private val database: MealPlannerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries = database.pantryQueries
    private val ingredientQueries = database.ingredientQueries

    val items: Flow<List<PantryItem>> =
        queries.selectAllPantryItems()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    PantryItem(
                        ingredient = Ingredient(
                            id = Uuid.parse(row.id),
                            name = row.name,
                            category = IngredientCategory.entries.firstOrNull { it.name == row.category },
                            imageUri = row.imageUri,
                            isStaple = row.isStaple?.let { it != 0L }
                        ),
                        addedOn = LocalDate.parse(row.addedOn),
                        expiresOn = row.expiresOn?.let(LocalDate::parse)
                    )
                }
            }

    suspend fun addItems(names: Collection<String>, addedOn: LocalDate): Int = withContext(ioDispatcher) {
        database.transactionWithResult {
            names.map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { normalizedIngredientName(it) }
                .count { typed ->
                    val ingredientId = resolveIngredientId(typed)
                    queries.insertPantryItem(ingredientId, addedOn.toString())
                    // INSERT OR IGNORE leaves the row alone when the item is already in the pantry.
                    queries.changes().executeAsOne() > 0
                }
        }
    }

    suspend fun removeItem(ingredientId: Uuid) {
        withContext(ioDispatcher) { queries.deletePantryItem(ingredientId.toString()) }
    }

    suspend fun setExpiry(ingredientId: Uuid, expiresOn: LocalDate?) {
        withContext(ioDispatcher) { queries.setExpiresOn(expiresOn = expiresOn?.toString(), ingredientId = ingredientId.toString()) }
    }

    /**
     * Finds the ingredient named [typed], or adds it spelled and categorised like its catalogue
     * entry when the name or one of its aliases is in the catalogue.
     */
    private fun resolveIngredientId(typed: String): String {
        val entry = IngredientCatalog.find(typed)
        val name = entry?.name ?: typed
        val normalized = normalizedIngredientName(name)
        ingredientQueries.selectIngredientByNormalizedName(normalized).executeAsOneOrNull()?.let { return it.id }
        val id = Uuid.random().toString()
        ingredientQueries.insertCatalogIngredient(id, ingredientDisplayName(name), normalized, entry?.category?.name)
        return id
    }
}
