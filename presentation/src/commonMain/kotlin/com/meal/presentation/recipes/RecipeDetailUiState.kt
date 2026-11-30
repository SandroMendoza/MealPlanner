package com.meal.presentation.recipes

import com.meal.domain.model.CookHistory
import com.meal.domain.model.CookLogEntry
import com.meal.domain.model.Recipe
import com.meal.domain.model.RecipeIngredient
import com.meal.domain.model.ServingsScaling
import kotlinx.datetime.LocalDate

data class RecipeDetailUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pendingDeleteConfirmationDates: List<LocalDate>? = null,
    val isDeleted: Boolean = false,
    val readAloudAvailable: Boolean = false,
    val ingredientsSpeaking: Boolean = false,
    val cookModeActive: Boolean = false,
    val cookModeStepIndex: Int = 0,
    val cookModeSpeaking: Boolean = false,
    /** Servings picked on this screen; null shows the recipe as written. */
    val selectedServings: Int? = null,
    val cookHistory: CookHistory = CookHistory(emptyList()),
    /** The cooked entry being added or edited; null when its dialog is closed. */
    val cookLogDraft: CookLogEntry? = null,
    /** True when [cookLogDraft] is an entry that isn't saved yet. */
    val cookLogDraftIsNew: Boolean = false,
    val pendingCookLogDelete: CookLogEntry? = null
) {
    val servings: Int
        get() = selectedServings ?: recipe?.servings ?: ServingsScaling.MIN_SERVINGS

    val isScaled: Boolean
        get() = recipe != null && servings != recipe.servings

    /** The amount of [ingredient] for the servings on screen. */
    fun scaledQuantity(ingredient: RecipeIngredient): Double {
        val recipe = recipe ?: return ingredient.quantity
        return ServingsScaling.scaleQuantity(
            ingredient.quantity,
            ingredient.unit,
            ServingsScaling.factor(recipe.servings, servings)
        )
    }

    val notFound: Boolean
        get() = !isLoading && recipe == null && errorMessage == null
}
