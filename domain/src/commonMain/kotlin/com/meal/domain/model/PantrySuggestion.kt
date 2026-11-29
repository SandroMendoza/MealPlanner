package com.meal.domain.model

import com.meal.domain.model.enums.MeasurementUnit

/** A recipe that can be cooked mostly from the pantry. [missing] lists what still has to be bought. */
data class PantrySuggestion(
    val recipe: Recipe,
    val used: List<Ingredient>,
    val missing: List<Ingredient>
)

const val MAX_MISSING_PANTRY_INGREDIENTS = 2

/**
 * Recipes that use at least one pantry item and miss at most [maxMissing] ingredients, fewest
 * missing first, then the largest share of ingredients at home. Pantry staples and "to taste"
 * lines count as at home but don't make a recipe a suggestion on their own.
 */
fun pantrySuggestions(
    recipes: List<Recipe>,
    pantry: List<PantryItem>,
    maxMissing: Int = MAX_MISSING_PANTRY_INGREDIENTS
): List<PantrySuggestion> {
    val inPantry = pantry.map { normalizedIngredientName(it.ingredient.name) }.toSet()
    return recipes.mapNotNull { recipe ->
        val lines = recipe.ingredients.distinctBy { normalizedIngredientName(it.ingredient.name) }
        val used = lines.filter { normalizedIngredientName(it.ingredient.name) in inPantry }.map { it.ingredient }
        if (used.isEmpty()) return@mapNotNull null
        val missing = lines.filter { line ->
            normalizedIngredientName(line.ingredient.name) !in inPantry &&
                !line.ingredient.staple &&
                line.unit != MeasurementUnit.TO_TASTE
        }.map { it.ingredient }
        if (missing.size > maxMissing) return@mapNotNull null
        PantrySuggestion(recipe, used, missing)
    }.sortedWith(
        compareBy<PantrySuggestion> { it.missing.size }
            .thenByDescending { it.used.size.toDouble() / it.recipe.ingredients.size }
            .thenBy { it.recipe.name.lowercase() }
    )
}
