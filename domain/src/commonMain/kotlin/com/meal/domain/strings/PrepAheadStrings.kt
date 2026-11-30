package com.meal.domain.strings

/** Text for recipe prep notes and the evening prep reminder, kept apart so [Strings] stays within the JVM's parameter limit. */
data class PrepAheadStrings(
    val title: String,
    val fieldLabel: String,
    val fieldHint: String,
    val reminderTitle: String,
    val reminderLine: (mealType: String, recipe: String, note: String) -> String,
    val reminderSetting: String
)
