package com.meal.planner.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.meal.domain.service.CookTimer
import com.meal.domain.service.CookTimerAlerts
import com.meal.domain.service.CookTimers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.UIKit.UIApplication
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

// Timers count down on iOS, but without a notification, sound or vibration until an iOS
// implementation is built and tested on a Mac.
private class NoopCookTimerAlerts : CookTimerAlerts {
    override fun showTimers(timers: List<CookTimer>) = Unit
    override fun timerFinished(timer: CookTimer) = Unit
    override fun stopAlarm() = Unit
}

@OptIn(ExperimentalTime::class)
actual val cookTimerModule: Module = module {
    single {
        CookTimers(
            alerts = NoopCookTimerAlerts(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
            now = { Clock.System.now().toEpochMilliseconds() }
        )
    }
}

@Composable
actual fun KeepScreenOn() {
    DisposableEffect(Unit) {
        UIApplication.sharedApplication.idleTimerDisabled = true
        onDispose { UIApplication.sharedApplication.idleTimerDisabled = false }
    }
}
