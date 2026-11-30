package com.meal.presentation.pantry

import com.meal.domain.model.Ingredient
import com.meal.domain.model.PantryItem
import com.meal.domain.model.enums.IngredientCategory
import com.meal.domain.usecase.AddToPantryUseCase
import com.meal.domain.usecase.GetAllIngredientsUseCase
import com.meal.domain.usecase.GetPantryItemsUseCase
import com.meal.domain.usecase.RemoveFromPantryUseCase
import com.meal.domain.usecase.SetPantryExpiryUseCase
import com.meal.domain.usecase.SuggestPantryRecipesUseCase
import com.meal.presentation.fakes.FakeIngredientRepository
import com.meal.presentation.fakes.FakePantryRepository
import com.meal.presentation.fakes.FakeRecipeRepository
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
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class PantryViewModelTest {

    private val today = LocalDate(2026, 11, 30)
    private val recipes = FakeRecipeRepository()
    private val pantry = FakePantryRepository()
    private val ingredients = FakeIngredientRepository(listOf(Ingredient(Uuid.random(), "Rice")))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = PantryViewModel(
        GetPantryItemsUseCase(pantry),
        SuggestPantryRecipesUseCase(recipes, pantry),
        GetAllIngredientsUseCase(ingredients),
        AddToPantryUseCase(pantry),
        RemoveFromPantryUseCase(pantry),
        SetPantryExpiryUseCase(pantry),
        clock = { today }
    )

    @Test
    fun itemsExpiringSoonOrExpiredMoveToUseSoonAndRecipesUsingThemComeFirst() {
        val spinach = PantryItem(Ingredient(Uuid.random(), "Spinach", IngredientCategory.VEGETABLE), today)
        val milk = PantryItem(Ingredient(Uuid.random(), "Milk", IngredientCategory.DAIRY_AND_EGGS), today)
        val eggs = PantryItem(Ingredient(Uuid.random(), "Eggs", IngredientCategory.DAIRY_AND_EGGS), today, expiresOn = LocalDate(2026, 11, 28))
        pantry.items.value = listOf(spinach, milk, eggs)
        recipes.recipes.value = listOf(
            recipe(name = "Milk Tea", ingredients = listOf(ingredientLine("Milk", 1.0))),
            recipe(name = "Spinach Soup", ingredients = listOf(ingredientLine("Spinach", 1.0)))
        )
        val vm = viewModel()

        vm.setExpiry(spinach.ingredient.id, LocalDate(2026, 12, 1))

        val useSoon = vm.state.value.sections.first()
        assertTrue(useSoon.isUseSoon)
        assertEquals(listOf("Eggs", "Spinach"), useSoon.items.map { it.ingredient.name })
        assertEquals(listOf("Milk"), vm.state.value.sections.drop(1).flatMap { it.items }.map { it.ingredient.name })
        assertEquals(listOf("Spinach Soup", "Milk Tea"), vm.state.value.suggestions.map { it.recipe.name })
        assertEquals(listOf("Spinach"), vm.state.value.suggestions.first().useSoon.map { it.name })

        vm.setExpiry(spinach.ingredient.id, null)

        assertEquals(listOf("Eggs"), vm.state.value.sections.first().items.map { it.ingredient.name })
    }

    @Test
    fun groupsItemsByCategoryWithUncategorisedFirst() {
        pantry.items.value = listOf(
            PantryItem(Ingredient(Uuid.random(), "Spinach", IngredientCategory.VEGETABLE), today),
            PantryItem(Ingredient(Uuid.random(), "Chicken", IngredientCategory.POULTRY), today),
            PantryItem(Ingredient(Uuid.random(), "Ube Jam"), today)
        )

        val state = viewModel().state.value

        assertFalse(state.isLoading)
        assertEquals(listOf(null, IngredientCategory.POULTRY, IngredientCategory.VEGETABLE), state.sections.map { it.category })
        assertEquals(listOf("Rice"), state.knownNames)
    }

    @Test
    fun addingAndRemovingUpdatesItemsAndSuggestions() {
        recipes.recipes.value = listOf(recipe(name = "Fried Rice", ingredients = listOf(ingredientLine("Rice", 2.0), ingredientLine("Egg", 2.0))))
        val vm = viewModel()
        assertTrue(vm.state.value.suggestions.isEmpty())

        vm.addItems(listOf("Rice"))

        assertTrue(vm.state.value.contains("rice"))
        assertEquals(today, vm.state.value.items.single().addedOn)
        val suggestion = vm.state.value.suggestions.single()
        assertEquals("Fried Rice", suggestion.recipe.name)
        assertEquals(listOf("Egg"), suggestion.missing.map { it.name })

        vm.removeItem(vm.state.value.items.single().ingredient.id)

        assertTrue(vm.state.value.items.isEmpty())
        assertTrue(vm.state.value.suggestions.isEmpty())
    }

    @Test
    fun selectsTheSuggestionsTab() {
        val vm = viewModel()

        vm.selectTab(PantryTab.SUGGESTIONS)

        assertEquals(PantryTab.SUGGESTIONS, vm.state.value.tab)
    }
}
