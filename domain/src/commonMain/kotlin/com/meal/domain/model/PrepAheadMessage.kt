package com.meal.domain.model

import com.meal.domain.strings.Strings

/**
 * The evening prep reminder for [tomorrow]'s planned meals: one line per meal whose recipe has a
 * prep note, in meal order, or null when none has one and the reminder stays silent.
 */
fun prepAheadMessage(strings: Strings, tomorrow: List<MealPlanEntry>): MealReminderMessage? {
    val lines = tomorrow
        .filter { !it.recipe.prepAhead.isNullOrBlank() }
        .sortedBy { it.mealType.ordinal }
        .map { entry ->
            strings.prepAhead.reminderLine(strings.mealTypeName(entry.mealType), entry.recipe.name, entry.recipe.prepAhead!!.trim())
        }
    if (lines.isEmpty()) return null
    return MealReminderMessage(strings.prepAhead.reminderTitle, lines.joinToString("\n"))
}
