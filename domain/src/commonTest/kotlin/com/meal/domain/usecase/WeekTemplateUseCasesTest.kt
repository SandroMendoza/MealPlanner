package com.meal.domain.usecase

import com.meal.domain.fakes.FakeMealPlanRepository
import com.meal.domain.fakes.FakeRecipeRepository
import com.meal.domain.fakes.FakeSettingsRepository
import com.meal.domain.fakes.recipe
import com.meal.domain.model.AppSettings
import com.meal.domain.model.MealSlot
import com.meal.domain.model.WeekTemplate
import com.meal.domain.model.enums.MealType
import com.meal.domain.repository.WeekTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class WeekTemplateUseCasesTest {

    private class FakeWeekTemplateRepository : WeekTemplateRepository {
        val saved = MutableStateFlow<List<WeekTemplate>>(emptyList())
        override fun templates(): Flow<List<WeekTemplate>> = saved
        override suspend fun add(template: WeekTemplate) { saved.value = saved.value + template }
        override suspend fun rename(id: Uuid, name: String) {
            saved.value = saved.value.map { if (it.id == id) it.copy(name = name) else it }
        }
        override suspend fun delete(id: Uuid) { saved.value = saved.value.filterNot { it.id == id } }
    }

    private val adobo = recipe("Adobo")
    private val sinigang = recipe("Sinigang")
    private val deleted = recipe("Deleted dish")
    private val recipes = FakeRecipeRepository(listOf(adobo, sinigang))
    private val settings = FakeSettingsRepository()
    private val templates = FakeWeekTemplateRepository()

    // Weeks start on Sunday: Nov 22 and Nov 29, 2026.
    private val lastWeek = LocalDate(2026, 11, 22)
    private val thisWeek = LocalDate(2026, 11, 29)
    private val today = LocalDate(2026, 12, 1)

    private fun slot(date: LocalDate, mealType: MealType, recipeId: Uuid, servings: Int? = null) =
        MealSlot(Uuid.random(), date, mealType, recipeId, servings)

    private fun planner(mealPlan: FakeMealPlanRepository) =
        PlanWeekMealsUseCase(mealPlan, recipes, settings, today = { today })

    @Test
    fun repeatingLastWeekCopiesMealsAndServingsOntoTheSameDaysSkippingDeletedRecipes() = runTest {
        val mealPlan = FakeMealPlanRepository(
            listOf(
                slot(LocalDate(2026, 11, 23), MealType.DINNER, adobo.id, servings = 6),
                slot(LocalDate(2026, 11, 28), MealType.LUNCH, sinigang.id),
                slot(LocalDate(2026, 11, 24), MealType.LUNCH, deleted.id)
            )
        )

        val added = RepeatLastWeekUseCase(mealPlan, planner(mealPlan)).execute(thisWeek)

        assertEquals(2, added)
        val copied = mealPlan.slots.value.filter { it.date >= thisWeek }.sortedBy { it.date }
        assertEquals(
            listOf(
                Triple(LocalDate(2026, 11, 30), adobo.id, 6),
                Triple(LocalDate(2026, 12, 5), sinigang.id, null)
            ),
            copied.map { Triple(it.date, it.recipeId, it.servings) }
        )
    }

    @Test
    fun lockedPastDaysAreSkipped() = runTest {
        settings.settings.value = AppSettings(lockPastDates = true)
        val mealPlan = FakeMealPlanRepository(
            listOf(
                slot(LocalDate(2026, 11, 22), MealType.LUNCH, adobo.id),
                slot(LocalDate(2026, 11, 25), MealType.LUNCH, sinigang.id)
            )
        )

        val added = RepeatLastWeekUseCase(mealPlan, planner(mealPlan)).execute(thisWeek)

        assertEquals(1, added)
        assertEquals(LocalDate(2026, 12, 2), mealPlan.slots.value.single { it.date >= thisWeek }.date)
    }

    @Test
    fun aSavedWeekCanBeAppliedToAnotherWeek() = runTest {
        val mealPlan = FakeMealPlanRepository(
            listOf(slot(LocalDate(2026, 11, 26), MealType.BREAKFAST, adobo.id, servings = 2))
        )
        val save = SaveWeekAsTemplateUseCase(mealPlan, templates)

        assertFalse(save.execute("  ", lastWeek))
        assertFalse(save.execute("Empty", thisWeek))
        assertTrue(save.execute(" Busy week ", lastWeek))

        val template = templates.templates().first().single()
        assertEquals("Busy week", template.name)
        assertEquals(4, template.meals.single().dayOffset)

        val added = ApplyWeekTemplateUseCase(planner(mealPlan)).execute(template, thisWeek)

        assertEquals(1, added)
        val applied = mealPlan.slots.value.single { it.date >= thisWeek }
        assertEquals(LocalDate(2026, 12, 3), applied.date)
        assertEquals(MealType.BREAKFAST, applied.mealType)
        assertEquals(2, applied.servings)
    }

    @Test
    fun renamingIgnoresBlankNames() = runTest {
        val template = WeekTemplate(Uuid.random(), "Week A", emptyList())
        templates.add(template)
        val rename = RenameWeekTemplateUseCase(templates)

        rename.execute(template.id, " ")
        assertEquals("Week A", templates.saved.value.single().name)

        rename.execute(template.id, "Week B ")
        assertEquals("Week B", templates.saved.value.single().name)

        DeleteWeekTemplateUseCase(templates).execute(template.id)
        assertTrue(templates.saved.value.isEmpty())
    }
}
