package com.meal.domain.model

import com.meal.domain.fakes.ingredient
import com.meal.domain.fakes.recipe
import com.meal.domain.model.enums.MeasurementUnit
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PantrySuggestionTest {

    private val today = LocalDate(2026, 11, 30)

    private fun pantry(vararg names: String) = names.map { PantryItem(Ingredient(Uuid.random(), it), today) }

    @Test
    fun staplesAndToTasteLinesCountAsAtHome() {
        val adobo = recipe(
            "Chicken Adobo",
            listOf(
                ingredient("Chicken", 1.0, MeasurementUnit.KILOGRAMS),
                ingredient("Soy Sauce", 3.0, MeasurementUnit.TABLESPOON),
                ingredient("Black Pepper", 0.0, MeasurementUnit.TO_TASTE)
            )
        )

        val suggestion = pantrySuggestions(listOf(adobo), pantry("chicken"), today).single()

        assertEquals(listOf("Chicken"), suggestion.used.map { it.name })
        assertTrue(suggestion.missing.isEmpty())
    }

    @Test
    fun recipesMissingMoreThanTwoIngredientsAreLeftOut() {
        val soup = recipe(
            "Soup",
            listOf("Carrot", "Onion", "Celery", "Potato").map { ingredient(it, 1.0, MeasurementUnit.PIECE) }
        )

        assertEquals(listOf("Soup"), pantrySuggestions(listOf(soup), pantry("Carrot", "Onion"), today).map { it.recipe.name })
        assertTrue(pantrySuggestions(listOf(soup), pantry("Carrot"), today).isEmpty())
    }

    @Test
    fun recipesThatUseNothingFromThePantryAreLeftOut() {
        val rice = recipe("Plain Rice", listOf(ingredient("Rice", 1.0, MeasurementUnit.CUP), ingredient("Salt", 1.0, MeasurementUnit.TEASPOON)))

        assertTrue(pantrySuggestions(listOf(rice), pantry("Chicken"), today).isEmpty())
    }

    @Test
    fun fewestMissingComeFirstThenTheLargestShareAtHome() {
        val pieces = { names: List<String> -> names.map { ingredient(it, 1.0, MeasurementUnit.PIECE) } }
        val oneMissing = recipe("A", pieces(listOf("Egg", "Tomato")))
        val noneMissingSmallShare = recipe("B", pieces(listOf("Egg")) + ingredient("Salt", 1.0, MeasurementUnit.TEASPOON))
        val noneMissingFullShare = recipe("C", pieces(listOf("Egg", "Onion")))

        val names = pantrySuggestions(listOf(oneMissing, noneMissingSmallShare, noneMissingFullShare), pantry("Egg", "Onion"), today)
            .map { it.recipe.name }

        assertEquals(listOf("C", "B", "A"), names)
    }
}
