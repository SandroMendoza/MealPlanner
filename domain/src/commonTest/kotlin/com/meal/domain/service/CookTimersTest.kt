package com.meal.domain.service

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CookTimersTest {

    private class RecordingAlerts : CookTimerAlerts {
        val shown = mutableListOf<List<CookTimer>>()
        val finished = mutableListOf<CookTimer>()
        var alarmStops = 0
        override fun showTimers(timers: List<CookTimer>) { shown += timers }
        override fun timerFinished(timer: CookTimer) { finished += timer }
        override fun stopAlarm() { alarmStops++ }
    }

    private val alerts = RecordingAlerts()

    private fun TestScope.timers() = CookTimers(alerts, backgroundScope) { testScheduler.currentTime }

    @Test
    fun aTimerCountsDownAndAlertsOnceWhenItEnds() = runTest {
        val timers = timers()

        timers.start("Step 1 · 1 min", "Adobo", 60)
        advanceTimeBy(30_000)
        runCurrent()
        assertEquals(30, timers.timers.value.single().remainingSeconds)
        assertTrue(alerts.finished.isEmpty())

        advanceTimeBy(31_000)
        runCurrent()
        val timer = timers.timers.value.single()
        assertEquals(CookTimer.State.FINISHED, timer.state)
        assertEquals(0, timer.remainingSeconds)
        assertEquals(listOf(timer.id), alerts.finished.map { it.id })

        advanceTimeBy(10_000)
        runCurrent()
        assertEquals(1, alerts.finished.size)

        timers.cancel(timer.id)
        assertTrue(timers.timers.value.isEmpty())
        assertEquals(1, alerts.alarmStops)
        assertTrue(alerts.shown.last().isEmpty())
    }

    @Test
    fun pausedTimersKeepTheirTimeWhileOthersRun() = runTest {
        val timers = timers()
        timers.start("Rice", "Adobo", 120)
        timers.start("Sauce", "Adobo", 60)
        val (rice, sauce) = timers.timers.value

        advanceTimeBy(20_000)
        runCurrent()
        timers.pause(rice.id)
        advanceTimeBy(50_000)
        runCurrent()

        val paused = timers.timers.value.first { it.id == rice.id }
        assertEquals(CookTimer.State.PAUSED, paused.state)
        assertEquals(100, paused.remainingSeconds)
        assertEquals(CookTimer.State.FINISHED, timers.timers.value.first { it.id == sauce.id }.state)

        timers.resume(rice.id)
        advanceTimeBy(100_001)
        runCurrent()
        assertEquals(CookTimer.State.FINISHED, timers.timers.value.first { it.id == rice.id }.state)
        assertEquals(listOf(sauce.id, rice.id), alerts.finished.map { it.id })
    }
}
