package com.meal.domain.strings

/** The heading and instruction shown under one screenshot of the first-launch walkthrough. */
data class WalkthroughText(
    val title: String,
    val body: String
)

/** Buttons and page text of the first-launch walkthrough. */
data class WalkthroughStrings(
    val skip: String,
    val next: String,
    val getStarted: String,
    val pageOf: (page: Int, total: Int) -> String,
    val addMeal: WalkthroughText,
    val pickMeal: WalkthroughText,
    val removeMeal: WalkthroughText,
    val createRecipe: WalkthroughText,
    val filterRecipes: WalkthroughText,
    val checkItem: WalkthroughText,
    val removeItem: WalkthroughText,
    val groupItem: WalkthroughText,
    val recordPrice: WalkthroughText,
    val pantryStaples: WalkthroughText,
    val selectItems: WalkthroughText,
    val ingredients: WalkthroughText,
    val reminders: WalkthroughText
)
