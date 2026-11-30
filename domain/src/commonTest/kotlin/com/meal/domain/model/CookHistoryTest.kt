package com.meal.domain.model

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CookHistoryTest {

    private val recipeId = Uuid.random()

    private fun entry(day: Int, rating: Int? = null, note: String? = null) =
        CookLogEntry(Uuid.random(), recipeId, LocalDate(2026, 11, day), rating, note)

    @Test
    fun emptyHistoryHasNoSummary() {
        val history = CookHistory(emptyList())

        assertNull(history.lastCookedOn)
        assertNull(history.averageRating)
        assertNull(history.latestNote)
    }

    @Test
    fun summarisesTheLastDateTheRatedEntriesAndTheNewestNote() {
        val history = CookHistory(
            listOf(
                entry(20, rating = 5, note = "Perfect"),
                entry(28, note = " "),
                entry(25, rating = 4, note = "Less salt"),
                entry(10)
            )
        )

        assertEquals(LocalDate(2026, 11, 28), history.lastCookedOn)
        assertEquals(4.5, history.averageRating)
        assertEquals("Less salt", history.latestNote)
    }
}
