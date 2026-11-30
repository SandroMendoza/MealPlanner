package com.meal.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.db.SelectPricedItemsInRange
import com.meal.data.db.ShoppingListItemEntity
import com.meal.domain.model.PantryStaples
import com.meal.domain.model.ShoppingListItem
import com.meal.domain.model.SpendingLineItem
import com.meal.domain.model.enums.MeasurementUnit
import com.meal.domain.model.ingredientDisplayName
import com.meal.domain.model.normalizedIngredientName
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class ShoppingListLocalDataSource(
    private val database: MealPlannerDatabase,
    private val groupLocalDataSource: ShoppingGroupLocalDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries = database.shoppingListItemQueries
    private val ingredientQueries = database.ingredientQueries

    fun items(rangeStart: LocalDate, rangeEnd: LocalDate): Flow<List<ShoppingListItem>> =
        combine(
            queries.selectActiveItems(rangeStart.toString(), rangeEnd.toString()).asFlow().mapToList(ioDispatcher),
            groupLocalDataSource.assignments(),
            ingredientQueries.selectStapleOverrides().asFlow().mapToList(ioDispatcher)
        ) { rows, assignments, stapleRows ->
            val atHomeByName = stapleRows.associate { it.normalizedName to (it.isStaple != 0L) }
            rows.map { row ->
                val atHome = atHomeByName[normalizedIngredientName(row.name)] ?: PantryStaples.isStaple(row.name)
                toDomain(row, assignments[row.itemKey], atHome)
            }
        }

    /** Marks the ingredients named [names] as pantry staples or not, adding ingredients that don't exist yet. */
    suspend fun setAtHome(names: Collection<String>, atHome: Boolean) = withContext(ioDispatcher) {
        database.transaction {
            names.forEach { name ->
                val normalized = normalizedIngredientName(name)
                if (ingredientQueries.selectIngredientByNormalizedName(normalized).executeAsOneOrNull() == null) {
                    ingredientQueries.insertIngredientDefinition(Uuid.random().toString(), ingredientDisplayName(name), normalized)
                }
                ingredientQueries.setStapleByNormalizedName(isStaple = if (atHome) 1L else 0L, normalizedName = normalized)
            }
        }
    }

    suspend fun syncGenerated(rangeStart: LocalDate, rangeEnd: LocalDate, required: List<ShoppingListItem>) =
        withContext(ioDispatcher) {
            val existingKeys = queries.selectKeysForRange(rangeStart.toString(), rangeEnd.toString()).executeAsList().toSet()
            val (present, missing) = required.partition { it.itemKey in existingKeys }
            // A generated row follows the meal plan (meals added, servings changed) until the
            // user edits its amount; after that the amount they set stays.
            if (present.isNotEmpty()) {
                database.transaction {
                    present.forEach { item ->
                        queries.updateGeneratedQuantity(
                            quantity = item.totalQuantity,
                            itemKey = item.itemKey,
                            rangeStart = rangeStart.toString(),
                            rangeEnd = rangeEnd.toString()
                        )
                    }
                }
            }
            if (missing.isNotEmpty()) {
                // A day view and a week view that cover the same calendar days generate separate rows
                // (one per distinct range). Carry over checked/price from an overlapping range so
                // switching views doesn't make an already-bought item look unchecked again.
                val overlapping = queries.selectOverlappingItems(
                    rangeEnd = rangeEnd.toString(),
                    rangeStart = rangeStart.toString()
                ).executeAsList()
                val checkedKeys = overlapping.filter { it.checked != 0L }.map { it.itemKey }.toSet()
                val priceByKey = overlapping.mapNotNull { row -> row.price?.let { row.itemKey to it } }.toMap()
                database.transaction {
                    missing.forEach { item ->
                        queries.insertItem(
                            itemKey = item.itemKey,
                            rangeStart = rangeStart.toString(),
                            rangeEnd = rangeEnd.toString(),
                            name = item.name,
                            quantity = item.totalQuantity,
                            unit = item.unit?.name,
                            checked = if (item.itemKey in checkedKeys) 1 else 0,
                            generatedQuantity = item.totalQuantity
                        )
                        priceByKey[item.itemKey]?.let { price ->
                            queries.setItemPrice(
                                price = price,
                                itemKey = item.itemKey,
                                rangeEnd = rangeEnd.toString(),
                                rangeStart = rangeStart.toString()
                            )
                        }
                    }
                }
            }
        }

    suspend fun setChecked(itemKey: String, rangeStart: LocalDate, rangeEnd: LocalDate, checked: Boolean) =
        withContext(ioDispatcher) {
            queries.setChecked(
                checked = if (checked) 1 else 0,
                itemKey = itemKey,
                rangeEnd = rangeEnd.toString(),
                rangeStart = rangeStart.toString()
            )
        }

    suspend fun addManual(item: ShoppingListItem, rangeStart: LocalDate, rangeEnd: LocalDate): String =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                val existingKey = queries.selectActiveItemByName(
                    rangeStart = rangeStart.toString(),
                    rangeEnd = rangeEnd.toString(),
                    unit = item.unit?.name,
                    normalizedName = normalizedIngredientName(item.name)
                ).executeAsOneOrNull()
                if (existingKey != null) {
                    queries.addToQuantity(
                        quantity = item.totalQuantity,
                        itemKey = existingKey,
                        rangeStart = rangeStart.toString(),
                        rangeEnd = rangeEnd.toString()
                    )
                    existingKey
                } else {
                    queries.insertItem(
                        itemKey = item.itemKey,
                        rangeStart = rangeStart.toString(),
                        rangeEnd = rangeEnd.toString(),
                        name = item.name,
                        quantity = item.totalQuantity,
                        unit = item.unit?.name,
                        checked = 0,
                        generatedQuantity = null
                    )
                    item.itemKey
                }
            }
        }

    // An edited amount no longer matches the row's generated amount, so regenerating the list
    // from the meal plan leaves it as the user set it.
    suspend fun setQuantityAndUnit(itemKey: String, rangeStart: LocalDate, rangeEnd: LocalDate, quantity: Double?, unit: MeasurementUnit?) =
        withContext(ioDispatcher) {
            queries.setQuantityAndUnit(
                quantity = quantity,
                unit = unit?.name,
                itemKey = itemKey,
                rangeStart = rangeStart.toString(),
                rangeEnd = rangeEnd.toString()
            )
        }

    suspend fun remove(itemKey: String, rangeStart: LocalDate, rangeEnd: LocalDate) =
        withContext(ioDispatcher) {
            queries.setRemoved(itemKey, rangeStart.toString(), rangeEnd.toString())
        }

    suspend fun setItemPrice(itemKey: String, rangeStart: LocalDate, rangeEnd: LocalDate, price: Double) =
        withContext(ioDispatcher) {
            queries.setItemPrice(
                price = price,
                itemKey = itemKey,
                rangeEnd = rangeEnd.toString(),
                rangeStart = rangeStart.toString()
            )
        }

    fun pricedItems(rangeStart: LocalDate, rangeEnd: LocalDate): Flow<List<SpendingLineItem>> =
        queries.selectPricedItemsInRange(rangeEnd = rangeEnd.toString(), rangeStart = rangeStart.toString())
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> rows.map { toSpendingLineItem(it) } }

    private fun toDomain(row: ShoppingListItemEntity, groupId: String?, atHome: Boolean) = ShoppingListItem(
        itemKey = row.itemKey,
        name = row.name,
        totalQuantity = row.quantity,
        unit = row.unit?.let { MeasurementUnit.valueOf(it) },
        checked = row.checked != 0L,
        price = row.price,
        groupId = groupId,
        atHome = atHome
    )

    private fun toSpendingLineItem(row: SelectPricedItemsInRange) = SpendingLineItem(
        itemKey = row.itemKey,
        name = row.name,
        totalQuantity = row.quantity,
        unit = row.unit?.let { MeasurementUnit.valueOf(it) },
        price = row.price,
        rangeStart = LocalDate.parse(row.rangeStart),
        rangeEnd = LocalDate.parse(row.rangeEnd)
    )
}
