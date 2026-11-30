package com.meal.domain.model

import com.meal.domain.model.enums.Cuisine
import com.meal.domain.model.enums.FoodCategory
import com.meal.domain.model.enums.MealType
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Recipe(
    val id: Uuid,
    val name: String,
    val description: String?,
    val categories: Set<FoodCategory> = emptySet(),
    val preparationTimeMinutes: Int,
    val servings: Int,
    val imageUrl: String?,
    val ingredients: List<RecipeIngredient>,
    val instructions: List<Instruction>,
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = true,
    val cuisines: Set<Cuisine> = emptySet(),
    val mealTypes: Set<MealType> = emptySet(),
    /** Work to do the day before cooking, such as thawing meat or soaking beans; null when there is none. */
    val prepAhead: String? = null
)
