package com.meal.domain.strings

/** Text for changing how many people a recipe or a planned meal is for, kept apart so [Strings] stays within the JVM's parameter limit. */
data class ServingsStrings(
    val fewerCd: String,
    val moreCd: String,
    val scaledFrom: (recipeServings: Int) -> String,
    val reset: String,
    val mealMenuItem: String,
    val mealDialogTitle: String,
    val mealDialogBody: (recipeServings: Int) -> String
)
