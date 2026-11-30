package com.meal.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** Items that expire today or within this many days count as "use soon". */
const val USE_SOON_DAYS = 3

enum class ExpiryStatus { NONE, LATER, SOON, EXPIRED }

/** Days from [today] until the item expires: 0 today, negative once expired, null without a date. */
fun PantryItem.daysUntilExpiry(today: LocalDate): Int? = expiresOn?.let { today.daysUntil(it) }

fun PantryItem.expiryStatus(today: LocalDate): ExpiryStatus {
    val days = daysUntilExpiry(today) ?: return ExpiryStatus.NONE
    return when {
        days < 0 -> ExpiryStatus.EXPIRED
        days <= USE_SOON_DAYS -> ExpiryStatus.SOON
        else -> ExpiryStatus.LATER
    }
}

/** Items that expire today or tomorrow, soonest first: what the daily expiry reminder lists. */
fun itemsExpiringByTomorrow(items: List<PantryItem>, today: LocalDate): List<PantryItem> =
    items.filter { item -> item.daysUntilExpiry(today)?.let { it in 0..1 } == true }
        .sortedWith(compareBy<PantryItem> { it.expiresOn }.thenBy { it.ingredient.name.lowercase() })
