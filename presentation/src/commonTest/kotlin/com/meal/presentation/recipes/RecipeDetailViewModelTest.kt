package com.meal.presentation.recipes

import com.meal.domain.model.AppSettings
import com.meal.domain.model.Instruction
import com.meal.domain.model.enums.MeasurementUnit
import com.meal.domain.model.CookLogEntry
import com.meal.domain.usecase.DeleteCookLogEntryUseCase
import com.meal.domain.usecase.DeleteRecipeUseCase
import com.meal.domain.usecase.GetCookHistoryUseCase
import com.meal.domain.usecase.GetRecipeByIdUseCase
import com.meal.domain.usecase.GetSettingsUseCase
import com.meal.domain.usecase.SaveCookLogEntryUseCase
import com.meal.domain.usecase.ToggleFavoriteUseCase
import com.meal.presentation.fakes.FakeCookLogRepository
import com.meal.presentation.fakes.FakeMealPlanRepository
import com.meal.presentation.fakes.FakeRecipeRepository
import com.meal.presentation.fakes.FakeSettingsRepository
import com.meal.presentation.fakes.FakeTtsSpeaker
import com.meal.presentation.fakes.ingredientLine
import com.meal.presentation.fakes.recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class RecipeDetailViewModelTest {

    private val dish = recipe(
        name = "Sinigang",
        ingredients = listOf(
            ingredientLine("Pork", 0.5, MeasurementUnit.KILOGRAMS),
            ingredientLine("Tamarind", 2.0, MeasurementUnit.PIECE)
        ),
        instructions = listOf(
            Instruction(1, "Boil the pork"),
            Instruction(2, "Add tamarind"),
            Instruction(3, "Season")
        )
    )
    private val recipes = FakeRecipeRepository(listOf(dish))
    private val mealPlan = FakeMealPlanRepository()
    private val settings = FakeSettingsRepository()
    private val tts = FakeTtsSpeaker()
    private val cookLog = FakeCookLogRepository()
    private val today = LocalDate(2026, 12, 1)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(id: Uuid = dish.id) = RecipeDetailViewModel(
        id,
        GetRecipeByIdUseCase(recipes),
        DeleteRecipeUseCase(recipes, mealPlan),
        ToggleFavoriteUseCase(recipes),
        GetSettingsUseCase(settings),
        tts,
        GetCookHistoryUseCase(cookLog),
        SaveCookLogEntryUseCase(cookLog),
        DeleteCookLogEntryUseCase(cookLog),
        currentDate = { today }
    )

    @Test
    fun loadsTheRecipe() {
        val state = viewModel().state.value

        assertEquals(dish, state.recipe)
        assertFalse(state.isLoading)
        assertFalse(state.notFound)
    }

    @Test
    fun unknownIdIsNotFound() {
        assertTrue(viewModel(Uuid.random()).state.value.notFound)
    }

    @Test
    fun loadFailureShowsAnError() {
        recipes.loadFailure = IllegalStateException("corrupt row")

        val state = viewModel().state.value

        assertTrue(state.errorMessage!!.contains("corrupt row"))
        assertFalse(state.notFound)
    }

    @Test
    fun followsTheReadAloudSetting() {
        val vm = viewModel()
        assertFalse(vm.state.value.readAloudAvailable)

        settings.settings.value = AppSettings(readAloudEnabled = true)

        assertTrue(vm.state.value.readAloudAvailable)
    }

    @Test
    fun deletingAnUnplannedRecipeAsksForConfirmationFirst() {
        val vm = viewModel()

        vm.requestDelete()

        assertEquals(emptyList(), vm.state.value.pendingDeleteConfirmationDates)
        assertFalse(vm.state.value.isDeleted)
        assertTrue(recipes.softDeleted.isEmpty())

        vm.delete(force = true)

        assertTrue(vm.state.value.isDeleted)
        assertTrue(mealPlan.slotsRemovedForRecipe.isEmpty())
        assertEquals(listOf(dish.id), recipes.softDeleted)
    }

    @Test
    fun deletingAPlannedRecipeAsksForConfirmationFirst() {
        val dates = listOf(LocalDate(2030, 1, 5), LocalDate(2030, 1, 6))
        mealPlan.futureDatesByRecipe[dish.id] = dates
        val vm = viewModel()

        vm.requestDelete()

        assertEquals(dates, vm.state.value.pendingDeleteConfirmationDates)
        assertFalse(vm.state.value.isDeleted)
        assertTrue(recipes.softDeleted.isEmpty())

        vm.delete(force = true)

        assertTrue(vm.state.value.isDeleted)
        assertNull(vm.state.value.pendingDeleteConfirmationDates)
        assertEquals(listOf(dish.id), mealPlan.slotsRemovedForRecipe)
        assertEquals(listOf(dish.id), recipes.softDeleted)
    }

    @Test
    fun dismissingTheConfirmationKeepsTheRecipe() {
        mealPlan.futureDatesByRecipe[dish.id] = listOf(LocalDate(2030, 1, 5))
        val vm = viewModel()
        vm.requestDelete()

        vm.dismissDeleteConfirmation()

        assertNull(vm.state.value.pendingDeleteConfirmationDates)
        assertFalse(vm.state.value.isDeleted)
        assertTrue(recipes.softDeleted.isEmpty())
    }

    @Test
    fun toggleFavoriteFlipsTheCurrentValue() {
        val vm = viewModel()

        vm.toggleFavorite()
        assertEquals(dish.id to true, recipes.favoriteCalls.last())
        assertTrue(vm.state.value.recipe!!.isFavorite)

        vm.toggleFavorite()
        assertEquals(dish.id to false, recipes.favoriteCalls.last())
    }

    @Test
    fun readsIngredientsAloudWithFormattedQuantities() {
        val vm = viewModel()

        vm.toggleReadIngredientsAloud()

        assertEquals("0.5 kg Pork. 2 pieces Tamarind", tts.spoken.single())
        assertTrue(vm.state.value.ingredientsSpeaking)

        tts.finishCurrent()
        assertFalse(vm.state.value.ingredientsSpeaking)
    }

    @Test
    fun secondTapStopsReadingIngredients() {
        val vm = viewModel()
        vm.toggleReadIngredientsAloud()

        vm.toggleReadIngredientsAloud()

        assertEquals(1, tts.stopCount)
        assertFalse(vm.state.value.ingredientsSpeaking)
    }

    @Test
    fun cookModeReadsEachStepAndAdvancesWhenOneFinishes() {
        val vm = viewModel()

        vm.startCookMode()
        assertTrue(vm.state.value.cookModeActive)
        assertEquals("Step 1. Boil the pork", tts.spoken.last())

        tts.finishCurrent()
        assertEquals(1, vm.state.value.cookModeStepIndex)
        assertEquals("Step 2. Add tamarind", tts.spoken.last())

        tts.finishCurrent()
        tts.finishCurrent()
        assertFalse(vm.state.value.cookModeActive)
        assertFalse(vm.state.value.cookModeSpeaking)
        assertEquals(today, vm.state.value.cookLogDraft?.cookedOn)
        assertTrue(vm.state.value.cookLogDraftIsNew)
    }

    @Test
    fun markingAsCookedRecordsTheDateRatingAndNote() {
        val vm = viewModel()

        vm.markAsCooked()
        assertEquals(today, vm.state.value.cookLogDraft?.cookedOn)
        vm.saveCookLogDraft(LocalDate(2026, 11, 30), 4, "  Less salt  ")

        assertNull(vm.state.value.cookLogDraft)
        val entry = vm.state.value.cookHistory.entries.single()
        assertEquals(dish.id, entry.recipeId)
        assertEquals(LocalDate(2026, 11, 30), entry.cookedOn)
        assertEquals(4, entry.rating)
        assertEquals("Less salt", entry.note)
        assertEquals(LocalDate(2026, 11, 30), vm.state.value.cookHistory.lastCookedOn)
    }

    @Test
    fun editingAnEntryKeepsItsIdAndDeletingAsksFirst() {
        val vm = viewModel()
        vm.markAsCooked()
        vm.saveCookLogDraft(today, null, "")
        val saved = vm.state.value.cookHistory.entries.single()

        vm.editCookLogEntry(saved)
        assertFalse(vm.state.value.cookLogDraftIsNew)
        vm.saveCookLogDraft(today, 5, "Great")
        val edited = vm.state.value.cookHistory.entries.single()
        assertEquals(CookLogEntry(saved.id, dish.id, today, 5, "Great"), edited)

        vm.requestDeleteCookLogEntry(edited)
        assertEquals(edited, vm.state.value.pendingCookLogDelete)
        vm.dismissCookLogDelete()
        assertEquals(1, vm.state.value.cookHistory.entries.size)

        vm.requestDeleteCookLogEntry(edited)
        vm.confirmCookLogDelete()
        assertTrue(vm.state.value.cookHistory.entries.isEmpty())
        assertNull(vm.state.value.pendingCookLogDelete)
    }

    @Test
    fun interruptedStepStopsSpeakingWithoutAdvancing() {
        val vm = viewModel()
        vm.startCookMode()

        tts.finishCurrent(completedNormally = false)

        assertEquals(0, vm.state.value.cookModeStepIndex)
        assertFalse(vm.state.value.cookModeSpeaking)
        assertTrue(vm.state.value.cookModeActive)
    }

    @Test
    fun manualStepNavigationStaysWithinTheSteps() {
        val vm = viewModel()
        vm.startCookMode()

        vm.previousStep()
        assertEquals(0, vm.state.value.cookModeStepIndex)

        vm.nextStep()
        vm.nextStep()
        vm.nextStep()
        assertEquals(2, vm.state.value.cookModeStepIndex)
        assertEquals("Step 3. Season", tts.spoken.last())
    }

    @Test
    fun playPauseStopsAndResumesTheCurrentStep() {
        val vm = viewModel()
        vm.startCookMode()

        vm.togglePlayPause()
        assertFalse(vm.state.value.cookModeSpeaking)

        vm.togglePlayPause()
        assertTrue(vm.state.value.cookModeSpeaking)
        assertEquals("Step 1. Boil the pork", tts.spoken.last())
    }

    @Test
    fun stoppingCookModeStopsSpeech() {
        val vm = viewModel()
        vm.startCookMode()

        vm.stopCookMode()

        assertFalse(vm.state.value.cookModeActive)
        assertFalse(vm.state.value.cookModeSpeaking)
        assertTrue(tts.stopCount >= 1)
    }

    @Test
    fun changingTheServingsScalesTheIngredientsAndTheReadAloudText() {
        val vm = viewModel()

        repeat(4) { vm.increaseServings() }

        val state = vm.state.value
        assertEquals(8, state.servings)
        assertTrue(state.isScaled)
        assertEquals(1.0, state.scaledQuantity(dish.ingredients[0]))
        assertEquals(4.0, state.scaledQuantity(dish.ingredients[1]))

        vm.toggleReadIngredientsAloud()
        assertEquals("1 kg Pork. 4 pieces Tamarind", tts.spoken.single())
    }

    @Test
    fun servingsStayAtLeastOneAndResetToTheRecipe() {
        val vm = viewModel()

        repeat(10) { vm.decreaseServings() }
        assertEquals(1, vm.state.value.servings)

        vm.resetServings()
        assertEquals(dish.servings, vm.state.value.servings)
        assertFalse(vm.state.value.isScaled)
    }
}
