package com.meal.domain.usecase

import com.meal.domain.model.MealSlot
import com.meal.domain.model.WeekTemplate
import com.meal.domain.model.WeekTemplateMeal
import com.meal.domain.repository.MealPlanRepository
import com.meal.domain.repository.RecipeRepository
import com.meal.domain.repository.SettingsRepository
import com.meal.domain.repository.WeekTemplateRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** The meals of the week starting [weekStart], placed by day within the week. */
@OptIn(ExperimentalUuidApi::class)
private suspend fun MealPlanRepository.mealsOfWeek(weekStart: LocalDate): List<WeekTemplateMeal> {
    val weekEnd = weekStart.plus(WeekTemplateMeal.DAYS_IN_WEEK - 1, DateTimeUnit.DAY)
    return getMealSlotsForWeek(weekStart, weekEnd).first()
        .sortedWith(compareBy({ it.date }, { it.mealType.ordinal }))
        .map { WeekTemplateMeal.from(it, weekStart) }
}

/**
 * Plans a set of week meals onto the week starting at a given day, next to the meals already
 * there. Meals whose recipe was deleted are skipped, and so are past days while past dates
 * are locked.
 */
@OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)
class PlanWeekMealsUseCase(
    private val mealPlanRepository: MealPlanRepository,
    private val recipeRepository: RecipeRepository,
    private val settingsRepository: SettingsRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
) {
    /** Returns how many meals were planned. */
    suspend fun execute(meals: List<WeekTemplateMeal>, weekStart: LocalDate): Int {
        if (meals.isEmpty()) return 0
        val activeRecipeIds = recipeRepository.getAllRecipes().first().map { it.id }.toSet()
        val earliestDate = if (settingsRepository.getSettings().first().lockPastDates) today() else null
        val slots = meals
            .filter { it.dayOffset in 0 until WeekTemplateMeal.DAYS_IN_WEEK && it.recipeId in activeRecipeIds }
            .map { MealSlot(Uuid.random(), it.dateIn(weekStart), it.mealType, it.recipeId, it.servings) }
            .filter { earliestDate == null || it.date >= earliestDate }
        if (slots.isNotEmpty()) mealPlanRepository.addMealSlots(slots)
        return slots.size
    }
}

/** Copies the meals of the previous week, with their servings, onto the same days of the given week. */
class RepeatLastWeekUseCase(
    private val mealPlanRepository: MealPlanRepository,
    private val planWeekMealsUseCase: PlanWeekMealsUseCase
) {
    /** Returns how many meals were planned. */
    suspend fun execute(weekStart: LocalDate): Int {
        val lastWeekStart = weekStart.minus(WeekTemplateMeal.DAYS_IN_WEEK, DateTimeUnit.DAY)
        return planWeekMealsUseCase.execute(mealPlanRepository.mealsOfWeek(lastWeekStart), weekStart)
    }
}

class ApplyWeekTemplateUseCase(
    private val planWeekMealsUseCase: PlanWeekMealsUseCase
) {
    /** Returns how many meals were planned. */
    suspend fun execute(template: WeekTemplate, weekStart: LocalDate): Int =
        planWeekMealsUseCase.execute(template.meals, weekStart)
}

@OptIn(ExperimentalUuidApi::class)
class SaveWeekAsTemplateUseCase(
    private val mealPlanRepository: MealPlanRepository,
    private val templateRepository: WeekTemplateRepository
) {
    /** Stores the meals of the week under [name]; false when the name is blank or the week has no meals. */
    suspend fun execute(name: String, weekStart: LocalDate): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val meals = mealPlanRepository.mealsOfWeek(weekStart)
        if (meals.isEmpty()) return false
        templateRepository.add(WeekTemplate(Uuid.random(), trimmed, meals))
        return true
    }
}

class GetWeekTemplatesUseCase(
    private val repository: WeekTemplateRepository
) {
    fun execute() = repository.templates()
}

@OptIn(ExperimentalUuidApi::class)
class RenameWeekTemplateUseCase(
    private val repository: WeekTemplateRepository
) {
    /** A blank name leaves the template as it is. */
    suspend fun execute(id: Uuid, name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) repository.rename(id, trimmed)
    }
}

@OptIn(ExperimentalUuidApi::class)
class DeleteWeekTemplateUseCase(
    private val repository: WeekTemplateRepository
) {
    suspend fun execute(id: Uuid) = repository.delete(id)
}
