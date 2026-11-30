package com.meal.domain.model

import com.meal.domain.fakes.ingredient
import com.meal.domain.fakes.recipe
import com.meal.domain.model.enums.MeasurementUnit
import com.meal.domain.strings.englishStrings
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PantryExpiryTest {

    private val today = LocalDate(2026, 11, 30)

    private fun item(name: String, expiresOn: LocalDate?) = PantryItem(Ingredient(Uuid.random(), name), today, expiresOn)

    @Test
    fun statusFollowsTheDaysLeft() {
        assertEquals(ExpiryStatus.NONE, item("Rice", null).expiryStatus(today))
        assertEquals(ExpiryStatus.EXPIRED, item("Milk", LocalDate(2026, 11, 29)).expiryStatus(today))
        assertEquals(ExpiryStatus.SOON, item("Milk", today).expiryStatus(today))
        assertEquals(ExpiryStatus.SOON, item("Milk", LocalDate(2026, 12, 3)).expiryStatus(today))
        assertEquals(ExpiryStatus.LATER, item("Milk", LocalDate(2026, 12, 4)).expiryStatus(today))
    }

    @Test
    fun theReminderListsOnlyItemsExpiringTodayOrTomorrowSoonestFirst() {
        val pantry = listOf(
            item("Yogurt", LocalDate(2026, 12, 1)),
            item("Old Bread", LocalDate(2026, 11, 29)),
            item("Spinach", today),
            item("Cheese", LocalDate(2026, 12, 2)),
            item("Rice", null)
        )

        val message = pantryExpiryMessage(englishStrings, pantry, today)

        assertEquals("2 pantry items expire soon", message?.title)
        assertEquals("Use Spinach, Yogurt by tomorrow.", message?.body)
    }

    @Test
    fun theReminderStaysSilentWhenNothingExpiresByTomorrow() {
        assertNull(pantryExpiryMessage(englishStrings, listOf(item("Cheese", LocalDate(2026, 12, 2))), today))
    }

    @Test
    fun recipesUsingItemsThatExpireSoonComeFirst() {
        val soup = recipe("Spinach Soup", listOf(ingredient("Spinach", 1.0, MeasurementUnit.PIECE), ingredient("Onion", 1.0, MeasurementUnit.PIECE)))
        val rice = recipe("Rice Bowl", listOf(ingredient("Rice", 1.0, MeasurementUnit.CUP)))
        val pantry = listOf(item("Spinach", LocalDate(2026, 12, 1)), item("Rice", null))

        val suggestions = pantrySuggestions(listOf(rice, soup), pantry, today)

        assertEquals(listOf("Spinach Soup", "Rice Bowl"), suggestions.map { it.recipe.name })
        assertEquals(listOf("Spinach"), suggestions.first().useSoon.map { it.name })
    }
}
