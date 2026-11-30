package com.meal.domain.model

/**
 * A cooking time written in a step's text, such as "10 minutes", "1 hour", "6 to 8 minutes"
 * or "1 hour 30 minutes". [text] is the matched part of the step; [seconds] is the time a
 * timer counts down, taking the lower end of a range so the cook can check early.
 */
data class StepTime(val text: String, val seconds: Int)

object StepTimes {
    private const val MAX_SECONDS = 24 * 60 * 60

    private val wordNumbers = mapOf(
        "a" to 1.0, "an" to 1.0, "one" to 1.0, "two" to 2.0, "three" to 3.0, "four" to 4.0,
        "five" to 5.0, "six" to 6.0, "seven" to 7.0, "eight" to 8.0, "nine" to 9.0, "ten" to 10.0,
        "fifteen" to 15.0, "twenty" to 20.0, "thirty" to 30.0, "forty" to 40.0, "forty-five" to 45.0,
        "half an" to 0.5, "half a" to 0.5
    )

    private val vulgarFractions = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3)

    private const val NUMBER =
        """(?:\d+\s+\d+/\d+|\d+/\d+|\d+(?:[.,]\d+)?\s*[½¼¾⅓⅔]?|[½¼¾⅓⅔]|half an|half a|forty-five|an|a|one|two|three|four|five|six|seven|eight|nine|ten|fifteen|twenty|thirty|forty)"""
    private const val UNIT = """(hours?|hrs?|minutes?|mins?|seconds?|secs?)"""

    // A number, an optional range ("6 to 8", "6-8", "6 or 7"), then a unit.
    private val pattern = Regex(
        """(?<![\w-])($NUMBER)(?:\s*(?:-|–|to|or)\s*($NUMBER))?\s*$UNIT\b""",
        RegexOption.IGNORE_CASE
    )

    // What may sit between an hours part and a minutes part of one time: "1 hour 30 minutes", "1 hour and 30 minutes".
    private val joiner = Regex("""^\s*(?:,\s*)?(?:and\s+)?$""", RegexOption.IGNORE_CASE)

    /** Every cooking time in [text], in the order they appear. */
    fun find(text: String): List<StepTime> {
        val matches = pattern.findAll(text).mapNotNull { match ->
            val amount = parseNumber(match.groupValues[1]) ?: return@mapNotNull null
            val unitSeconds = unitSeconds(match.groupValues[3])
            Found(match.range, (amount * unitSeconds).toInt(), unitSeconds)
        }.toList()

        val merged = mutableListOf<Found>()
        for (found in matches) {
            val previous = merged.lastOrNull()
            val between = previous?.let { text.substring(it.range.last + 1, found.range.first) }
            if (previous != null && between != null && previous.unitSeconds > found.unitSeconds && joiner.matches(between)) {
                merged[merged.lastIndex] = Found(
                    previous.range.first..found.range.last,
                    previous.seconds + found.seconds,
                    found.unitSeconds
                )
            } else {
                merged += found
            }
        }
        return merged
            .filter { it.seconds in 1..MAX_SECONDS }
            .map { StepTime(text.substring(it.range), it.seconds) }
    }

    /** A countdown length written the short way: "45 s", "10 min", "1 h 30 min". */
    fun formatDuration(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return buildList {
            if (hours > 0) add("$hours h")
            if (minutes > 0) add("$minutes min")
            if (secs > 0 || (hours == 0 && minutes == 0)) add("$secs s")
        }.joinToString(" ")
    }

    /** Time left on a running clock: "7:05", "1:02:03". */
    fun formatClock(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        val ss = secs.toString().padStart(2, '0')
        return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$ss" else "$minutes:$ss"
    }

    private class Found(val range: IntRange, val seconds: Int, val unitSeconds: Int)

    private fun unitSeconds(unit: String): Int = when {
        unit.startsWith("h", ignoreCase = true) -> 3600
        unit.startsWith("m", ignoreCase = true) -> 60
        else -> 1
    }

    private fun parseNumber(raw: String): Double? {
        val value = raw.trim().lowercase()
        wordNumbers[value]?.let { return it }
        value.singleOrNull()?.let { vulgarFractions[it] }?.let { return it }
        val mixed = Regex("""(\d+)\s+(\d+)/(\d+)""").matchEntire(value)
        if (mixed != null) {
            val (whole, numerator, denominator) = mixed.destructured
            return whole.toDouble() + fraction(numerator, denominator)
        }
        val simpleFraction = Regex("""(\d+)/(\d+)""").matchEntire(value)
        if (simpleFraction != null) {
            val (numerator, denominator) = simpleFraction.destructured
            return fraction(numerator, denominator)
        }
        val trailing = value.lastOrNull()?.let { vulgarFractions[it] }
        val number = (if (trailing != null) value.dropLast(1) else value).trim().replace(',', '.').toDoubleOrNull()
            ?: return null
        return number + (trailing ?: 0.0)
    }

    private fun fraction(numerator: String, denominator: String): Double {
        val d = denominator.toDouble()
        return if (d == 0.0) 0.0 else numerator.toDouble() / d
    }
}
