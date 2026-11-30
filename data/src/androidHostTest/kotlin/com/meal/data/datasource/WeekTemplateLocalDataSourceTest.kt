package com.meal.data.datasource

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.inMemoryDatabase
import com.meal.domain.model.MealSlot
import com.meal.domain.model.WeekTemplate
import com.meal.domain.model.WeekTemplateMeal
import com.meal.domain.model.enums.MealType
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
class WeekTemplateLocalDataSourceTest {

    @Test
    fun savesRenamesAndDeletesTemplatesWithTheirMeals() = runTest {
        val dataSource = WeekTemplateLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)
        val busy = WeekTemplate(
            Uuid.random(),
            "Busy week",
            listOf(
                WeekTemplateMeal(1, MealType.DINNER, Uuid.random(), servings = 6),
                WeekTemplateMeal(4, MealType.LUNCH, Uuid.random())
            )
        )
        val empty = WeekTemplate(Uuid.random(), "an empty one", emptyList())

        dataSource.add(busy)
        dataSource.add(empty)
        assertEquals(listOf(empty, busy), dataSource.templates.first())

        dataSource.rename(busy.id, "Usual week")
        assertEquals("Usual week", dataSource.templates.first().last().name)

        dataSource.delete(busy.id)
        assertEquals(listOf(empty), dataSource.templates.first())
    }

    @Test
    fun addingSlotsKeepsTheirServings() = runTest {
        val dataSource = MealSlotLocalDataSource(inMemoryDatabase(), Dispatchers.Unconfined)
        val date = LocalDate(2026, 12, 2)
        val slot = MealSlot(Uuid.random(), date, MealType.DINNER, Uuid.random(), servings = 3)

        dataSource.addSlots(listOf(slot, slot.copy(id = Uuid.random(), servings = null)))

        assertEquals(setOf(3, null), dataSource.slotsForWeek(date, date).first().map { it.servings }.toSet())
    }

    @Test
    fun migration17AddsEmptyTemplateTables() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)

        MealPlannerDatabase.Schema.migrate(driver, 17, 18)

        assertTrue(MealPlannerDatabase(driver).weekTemplateQueries.selectTemplatesWithMeals().executeAsList().isEmpty())
    }
}
