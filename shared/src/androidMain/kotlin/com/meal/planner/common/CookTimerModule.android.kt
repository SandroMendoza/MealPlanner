package com.meal.planner.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import com.meal.domain.repository.SettingsRepository
import com.meal.domain.service.CookTimers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val cookTimerModule: Module = module {
    single {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        CookTimers(
            alerts = AndroidCookTimerAlerts(androidContext(), get<SettingsRepository>(), scope),
            scope = scope,
            now = System::currentTimeMillis
        )
    }
}

@Composable
actual fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
