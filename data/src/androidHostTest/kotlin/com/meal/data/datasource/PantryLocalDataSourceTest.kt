package com.meal.data.datasource

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.inMemoryDatabase
import com.meal.domain.model.DailyReminder
import com.meal.domain.model.DailyReminderKind
import com.meal.domain.model.defaultReminder
import com.meal.domain.model.enums.IngredientCategory
import kotlinx.datetime.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class PantryLocalDataSourceTest {

    private val today = LocalDate(2026, 11, 30)

    @Test
    fun addingByNameUsesTheCatalogueAndSkipsItemsAlreadyInThePantry() = runTest {
        val dataSource = PantryLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)

        assertEquals(3, dataSource.addItems(listOf("chicken breast", "ube jam", "Grandma's Sauce"), today))
        assertEquals(0, dataSource.addItems(listOf("Chicken Breast", "Ube Halaya"), LocalDate(2026, 12, 1)))

        val items = dataSource.items.first().associateBy { it.ingredient.name }
        assertEquals(setOf("Chicken Breast", "Ube Halaya", "Grandma's Sauce"), items.keys)
        assertEquals(IngredientCategory.POULTRY, items.getValue("Chicken Breast").ingredient.category)
        assertEquals(today, items.getValue("Chicken Breast").addedOn)
        assertEquals(null, items.getValue("Grandma's Sauce").ingredient.category)
    }

    @Test
    fun removingTakesTheItemOutOfThePantryButKeepsTheIngredient() = runTest {
        val database = inMemoryDatabase()
        val dataSource = PantryLocalDataSource(database, Dispatchers.Unconfined)
        dataSource.addItems(listOf("Rice"), today)

        val ingredientId = dataSource.items.first().single().ingredient.id

        dataSource.removeItem(ingredientId)

        assertTrue(dataSource.items.first().isEmpty())
        assertTrue(database.ingredientQueries.selectAllIngredients().executeAsList().any { it.id == ingredientId.toString() })
    }

    @Test
    fun settingAndClearingTheExpiryDate() = runTest {
        val dataSource = PantryLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)
        dataSource.addItems(listOf("Milk"), today)
        val id = dataSource.items.first().single().ingredient.id

        dataSource.setExpiry(id, LocalDate(2026, 12, 3))
        assertEquals(LocalDate(2026, 12, 3), dataSource.items.first().single().expiresOn)

        dataSource.setExpiry(id, null)
        assertEquals(null, dataSource.items.first().single().expiresOn)
    }

    @Test
    fun dailyRemindersStartFromTheirDefaultsAndKeepChanges() = runTest {
        val dataSource = DailyReminderLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)
        assertEquals(DailyReminderKind.entries.map { it.defaultReminder() }, dataSource.reminders.first())

        val changed = DailyReminder(DailyReminderKind.PANTRY_EXPIRY, enabled = false, time = LocalTime(7, 15))
        dataSource.update(changed)

        assertEquals(listOf(changed, DailyReminderKind.PREP_AHEAD.defaultReminder()), dataSource.reminders.first())
    }

    @Test
    fun migration13AddsTheDailyReminderTable() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)

        MealPlannerDatabase.Schema.migrate(driver, 13, 14)

        assertTrue(MealPlannerDatabase(driver).dailyReminderQueries.selectDailyReminders().executeAsList().isEmpty())
    }

    @Test
    fun migrationAddsAnEmptyPantry() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        driver.execute(null, "CREATE TABLE IngredientEntity (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, normalizedName TEXT NOT NULL, category TEXT, imageUri TEXT, isStaple INTEGER)", 0)

        MealPlannerDatabase.Schema.migrate(driver, 12, 13)

        assertTrue(MealPlannerDatabase(driver).pantryQueries.selectAllPantryItems().executeAsList().isEmpty())
    }
}
