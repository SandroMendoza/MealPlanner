package com.meal.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class StepTimeTest {

    @Test
    fun findsTimesRangesAndWordNumbers() {
        assertEquals(
            listOf(StepTime("20 minutes", 1200), StepTime("5 mins", 300)),
            StepTimes.find("Simmer for 20 minutes, then rest 5 mins.")
        )
        assertEquals(listOf(StepTime("6 to 8 minutes", 360)), StepTimes.find("Cook 6 to 8 minutes"))
        assertEquals(listOf(StepTime("15-20 min", 900)), StepTimes.find("Boil 15-20 min"))
        assertEquals(listOf(StepTime("an hour", 3600)), StepTimes.find("Roast for an hour"))
        assertEquals(listOf(StepTime("half an hour", 1800)), StepTimes.find("Rest half an hour"))
        assertEquals(listOf(StepTime("30 seconds", 30)), StepTimes.find("Sear 30 seconds per side"))
    }

    @Test
    fun readsFractionsAndJoinsHoursWithMinutes() {
        assertEquals(listOf(StepTime("2 1/2 hours", 9000)), StepTimes.find("Cook for 2 1/2 hours"))
        assertEquals(listOf(StepTime("1½ hours", 5400)), StepTimes.find("Marinate 1½ hours"))
        assertEquals(listOf(StepTime("1 hour 30 minutes", 5400)), StepTimes.find("Bake 1 hour 30 minutes"))
        assertEquals(listOf(StepTime("1 hour and 15 minutes", 4500)), StepTimes.find("Braise 1 hour and 15 minutes"))
    }

    @Test
    fun ignoresTextWithoutATime() {
        assertEquals(emptyList(), StepTimes.find("Preheat the oven to 350F and add 2 cups of water"))
    }

    @Test
    fun formatsDurationsAndClocks() {
        assertEquals("10 min", StepTimes.formatDuration(600))
        assertEquals("1 h 30 min", StepTimes.formatDuration(5400))
        assertEquals("45 s", StepTimes.formatDuration(45))
        assertEquals("7:05", StepTimes.formatClock(425))
        assertEquals("1:02:03", StepTimes.formatClock(3723))
    }
}
