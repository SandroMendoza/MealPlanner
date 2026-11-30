package com.meal.domain.model

import kotlinx.datetime.LocalTime

/** A notification that fires once a day at a set time and decides when it fires whether it has anything to say. */
enum class DailyReminderKind { PANTRY_EXPIRY, PREP_AHEAD }

data class DailyReminder(
    val kind: DailyReminderKind,
    val enabled: Boolean,
    val time: LocalTime
)

/** The reminder a user gets before changing anything in Notification settings. */
fun DailyReminderKind.defaultReminder(): DailyReminder = when (this) {
    DailyReminderKind.PANTRY_EXPIRY -> DailyReminder(this, enabled = true, time = LocalTime(9, 0))
    DailyReminderKind.PREP_AHEAD -> DailyReminder(this, enabled = true, time = LocalTime(20, 0))
}
