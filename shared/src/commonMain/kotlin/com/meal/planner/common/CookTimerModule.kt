package com.meal.planner.common

import androidx.compose.runtime.Composable
import org.koin.core.module.Module

/** Provides the app-wide [com.meal.domain.service.CookTimers] with this platform's alerts. */
expect val cookTimerModule: Module

/** Keeps the screen from turning off while this is in the composition. */
@Composable
expect fun KeepScreenOn()
