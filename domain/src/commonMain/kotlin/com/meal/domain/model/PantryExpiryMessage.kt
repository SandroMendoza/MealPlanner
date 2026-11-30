package com.meal.domain.model

import com.meal.domain.strings.Strings
import kotlinx.datetime.LocalDate

/**
 * The expiry reminder for [pantry] on [today]: the items that expire today or tomorrow, or null
 * when there are none and the reminder stays silent.
 */
fun pantryExpiryMessage(strings: Strings, pantry: List<PantryItem>, today: LocalDate): MealReminderMessage? {
    val expiring = itemsExpiringByTomorrow(pantry, today)
    if (expiring.isEmpty()) return null
    val names = expiring.joinToString(", ") { ingredientDisplayName(it.ingredient.name) }
    return MealReminderMessage(
        strings.pantryScreen.reminderTitle(expiring.size),
        strings.pantryScreen.reminderBody(names)
    )
}
