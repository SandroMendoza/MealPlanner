package com.meal.domain.strings

/** Text for repeating a week and for week templates, kept apart so [Strings] stays within the JVM's parameter limit. */
data class WeekTemplateStrings(
    val menuCd: String,
    val repeatLastWeek: String,
    val saveAsTemplate: String,
    val applyTemplate: String,
    val nameLabel: String,
    val noTemplates: String,
    val mealCount: (count: Int) -> String,
    val renameCd: String,
    val deleteCd: String,
    val renameTitle: String,
    val deleteTitle: String,
    val deleteBody: (name: String) -> String,
    val delete: String,
    val addToWeekTitle: String,
    val addToWeekBody: String,
    val add: String,
    val mealsAdded: (count: Int) -> String,
    val nothingAdded: String,
    val templateSaved: (name: String) -> String
)
