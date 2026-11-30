package com.meal.domain.model

import kotlinx.datetime.LocalDate

/** An ingredient the user has at home. [expiresOn] is null when no expiry date is set. */
data class PantryItem(
    val ingredient: Ingredient,
    val addedOn: LocalDate,
    val expiresOn: LocalDate? = null
)
