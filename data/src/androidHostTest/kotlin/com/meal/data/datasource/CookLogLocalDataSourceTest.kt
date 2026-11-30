package com.meal.data.datasource

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.inMemoryDatabase
import com.meal.domain.model.CookLogEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CookLogLocalDataSourceTest {

    private val recipeId = Uuid.random()

    @Test
    fun savesEditsAndDeletesEntriesNewestFirst() = runTest {
        val dataSource = CookLogLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)
        val older = CookLogEntry(Uuid.random(), recipeId, LocalDate(2026, 11, 20), rating = 3, note = "Too salty")
        val newer = CookLogEntry(Uuid.random(), recipeId, LocalDate(2026, 11, 28))
        val otherRecipe = CookLogEntry(Uuid.random(), Uuid.random(), LocalDate(2026, 11, 29))

        dataSource.save(older)
        dataSource.save(newer)
        dataSource.save(otherRecipe)
        assertEquals(listOf(newer, older), dataSource.entries(recipeId).first())

        val edited = older.copy(rating = 5, note = null)
        dataSource.save(edited)
        assertEquals(listOf(newer, edited), dataSource.entries(recipeId).first())

        dataSource.delete(newer.id)
        assertEquals(listOf(edited), dataSource.entries(recipeId).first())
    }

    @Test
    fun migration16AddsAnEmptyCookLog() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)

        MealPlannerDatabase.Schema.migrate(driver, 16, 17)

        assertTrue(MealPlannerDatabase(driver).cookLogQueries.selectCookLogForRecipe(recipeId.toString()).executeAsList().isEmpty())
    }
}
