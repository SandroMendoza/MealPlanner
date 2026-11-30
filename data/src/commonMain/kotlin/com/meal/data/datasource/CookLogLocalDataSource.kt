package com.meal.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.meal.data.db.MealPlannerDatabase
import com.meal.domain.model.CookLogEntry
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CookLogLocalDataSource(
    database: MealPlannerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries = database.cookLogQueries

    fun entries(recipeId: Uuid): Flow<List<CookLogEntry>> =
        queries.selectCookLogForRecipe(recipeId.toString())
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.map { row ->
                    CookLogEntry(
                        id = Uuid.parse(row.id),
                        recipeId = Uuid.parse(row.recipeId),
                        cookedOn = LocalDate.parse(row.cookedOn),
                        rating = row.rating?.toInt(),
                        note = row.note
                    )
                }
            }

    suspend fun save(entry: CookLogEntry) = withContext(ioDispatcher) {
        queries.upsertCookLogEntry(
            entry.id.toString(),
            entry.recipeId.toString(),
            entry.cookedOn.toString(),
            entry.rating?.toLong(),
            entry.note
        )
    }

    suspend fun delete(id: Uuid) = withContext(ioDispatcher) {
        queries.deleteCookLogEntry(id.toString())
    }
}
