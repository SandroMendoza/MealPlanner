package com.meal.domain.model

import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** One time a recipe was cooked, with an optional 1-5 [rating] and an optional [note]. */
@OptIn(ExperimentalUuidApi::class)
data class CookLogEntry(
    val id: Uuid,
    val recipeId: Uuid,
    val cookedOn: LocalDate,
    val rating: Int? = null,
    val note: String? = null
) {
    companion object {
        const val MIN_RATING = 1
        const val MAX_RATING = 5
    }
}

/** What recipe detail shows about the times a recipe was cooked, newest first in [entries]. */
data class CookHistory(val entries: List<CookLogEntry>) {
    val lastCookedOn: LocalDate? get() = entries.maxOfOrNull { it.cookedOn }

    /** Average of the rated entries, or null when none has a rating. */
    val averageRating: Double?
        get() = entries.mapNotNull { it.rating }.takeIf { it.isNotEmpty() }?.average()

    /** The note of the most recent entry that has one. */
    val latestNote: String?
        get() = entries.sortedByDescending { it.cookedOn }.firstNotNullOfOrNull { entry ->
            entry.note?.takeIf { it.isNotBlank() }
        }
}
