package com.meal.domain.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A countdown started from a cooking step. */
data class CookTimer(
    val id: Long,
    /** What the timer is for, such as "Step 3 · 10 min". */
    val label: String,
    /** The recipe the step belongs to. */
    val title: String,
    val totalSeconds: Int,
    val state: State,
    /** When a running timer ends, in epoch milliseconds; null while paused or finished. */
    val endsAtMillis: Long?,
    /** Time left when the timer was paused or last ticked. */
    val remainingMillis: Long
) {
    enum class State { RUNNING, PAUSED, FINISHED }

    /** Whole seconds left, rounded up so a timer shows 0 only once it has ended. */
    val remainingSeconds: Int get() = ((remainingMillis + 999) / 1000).toInt()
}

/** Platform side of the cooking timers: the notification while they run, and the alert when one ends. */
interface CookTimerAlerts {
    /** Shows the timers that are running or paused, or removes the notification when there are none. */
    fun showTimers(timers: List<CookTimer>)

    /** Plays a sound and vibrates for a timer that has just ended. */
    fun timerFinished(timer: CookTimer)

    /** Stops the sound of finished timers once they are all dismissed. */
    fun stopAlarm()
}

/**
 * The cooking timers of the whole app. Several can run at once, and each can be paused,
 * resumed or cancelled. Timers keep running while the user moves between screens.
 */
class CookTimers(
    private val alerts: CookTimerAlerts,
    private val scope: CoroutineScope,
    private val now: () -> Long
) {
    private val _timers = MutableStateFlow<List<CookTimer>>(emptyList())
    val timers: StateFlow<List<CookTimer>> = _timers.asStateFlow()

    private var nextId = 1L
    private var ticker: Job? = null

    fun start(label: String, title: String, seconds: Int) {
        if (seconds <= 0) return
        val millis = seconds * 1000L
        val timer = CookTimer(
            id = nextId++,
            label = label,
            title = title,
            totalSeconds = seconds,
            state = CookTimer.State.RUNNING,
            endsAtMillis = now() + millis,
            remainingMillis = millis
        )
        _timers.update { it + timer }
        changed()
    }

    fun pause(id: Long) {
        val at = now()
        _timers.update { list ->
            list.map { timer ->
                if (timer.id == id && timer.state == CookTimer.State.RUNNING) {
                    timer.copy(
                        state = CookTimer.State.PAUSED,
                        endsAtMillis = null,
                        remainingMillis = ((timer.endsAtMillis ?: at) - at).coerceAtLeast(0)
                    )
                } else {
                    timer
                }
            }
        }
        changed()
    }

    fun resume(id: Long) {
        val at = now()
        _timers.update { list ->
            list.map { timer ->
                if (timer.id == id && timer.state == CookTimer.State.PAUSED) {
                    timer.copy(state = CookTimer.State.RUNNING, endsAtMillis = at + timer.remainingMillis)
                } else {
                    timer
                }
            }
        }
        changed()
    }

    /** Removes a timer, whether it is running, paused or finished. */
    fun cancel(id: Long) {
        _timers.update { list -> list.filterNot { it.id == id } }
        if (_timers.value.none { it.state == CookTimer.State.FINISHED }) alerts.stopAlarm()
        changed()
    }

    /** Brings every running timer up to date and alerts for the ones that have ended. */
    fun tick() {
        val at = now()
        val before = _timers.getAndUpdate { list ->
            list.map { timer ->
                val endsAt = timer.endsAtMillis
                when {
                    timer.state != CookTimer.State.RUNNING || endsAt == null -> timer
                    endsAt <= at -> timer.copy(state = CookTimer.State.FINISHED, endsAtMillis = null, remainingMillis = 0)
                    else -> timer.copy(remainingMillis = endsAt - at)
                }
            }
        }
        val runningBefore = before.filter { it.state == CookTimer.State.RUNNING }.map { it.id }.toSet()
        val finished = _timers.value.filter { it.state == CookTimer.State.FINISHED && it.id in runningBefore }
        if (finished.isNotEmpty()) {
            finished.forEach(alerts::timerFinished)
            alerts.showTimers(_timers.value)
        }
    }

    private fun changed() {
        alerts.showTimers(_timers.value)
        if (_timers.value.any { it.state == CookTimer.State.RUNNING } && ticker?.isActive != true) {
            ticker = scope.launch {
                while (_timers.value.any { it.state == CookTimer.State.RUNNING }) {
                    delay(TICK_MILLIS)
                    tick()
                }
            }
        }
    }

    private companion object {
        const val TICK_MILLIS = 250L
    }
}
