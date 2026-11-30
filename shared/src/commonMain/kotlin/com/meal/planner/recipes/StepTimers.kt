package com.meal.planner.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meal.domain.model.Instruction
import com.meal.domain.model.StepTimes
import com.meal.domain.service.CookTimer
import com.meal.domain.service.CookTimers
import com.meal.planner.strings.LocalStrings
import com.meal.planner.theme.MealPlannerTokens
import org.koin.compose.koinInject

/** A chip per cooking time written in [step]; tapping one starts a countdown for it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StepTimerChips(
    step: Instruction,
    recipeName: String,
    modifier: Modifier = Modifier,
    cookTimers: CookTimers = koinInject()
) {
    val times = remember(step.description) { StepTimes.find(step.description) }
    if (times.isEmpty()) return
    val strings = LocalStrings.current.cookTimers
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(MealPlannerTokens.spacing.sm)) {
        times.forEach { time ->
            val duration = StepTimes.formatDuration(time.seconds)
            AssistChip(
                onClick = { cookTimers.start(strings.stepLabel(step.stepNumber, duration), recipeName, time.seconds) },
                label = { Text(duration) },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = strings.startCd(duration),
                        modifier = Modifier.size(MealPlannerTokens.iconSize.sm)
                    )
                }
            )
        }
    }
}

/** Every running, paused and finished timer, each with its own controls. Shows nothing without timers. */
@Composable
internal fun CookTimersPanel(
    modifier: Modifier = Modifier,
    cookTimers: CookTimers = koinInject()
) {
    val timers by cookTimers.timers.collectAsStateWithLifecycle()
    if (timers.isEmpty()) return
    val spacing = MealPlannerTokens.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
            .padding(horizontal = spacing.md, vertical = spacing.xs)
    ) {
        timers.forEach { timer ->
            CookTimerRow(
                timer = timer,
                onPause = { cookTimers.pause(timer.id) },
                onResume = { cookTimers.resume(timer.id) },
                onCancel = { cookTimers.cancel(timer.id) }
            )
        }
    }
}

@Composable
private fun CookTimerRow(timer: CookTimer, onPause: () -> Unit, onResume: () -> Unit, onCancel: () -> Unit) {
    val strings = LocalStrings.current.cookTimers
    val finished = timer.state == CookTimer.State.FINISHED
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = timer.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = timer.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = when (timer.state) {
                CookTimer.State.FINISHED -> strings.done
                CookTimer.State.PAUSED -> "${StepTimes.formatClock(timer.remainingSeconds)} · ${strings.paused}"
                CookTimer.State.RUNNING -> StepTimes.formatClock(timer.remainingSeconds)
            },
            style = MaterialTheme.typography.titleMedium,
            color = if (finished) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer
        )
        if (finished) {
            TextButton(onClick = onCancel) { Text(strings.dismiss) }
        } else {
            if (timer.state == CookTimer.State.RUNNING) {
                IconButton(onClick = onPause) { Icon(Icons.Filled.Pause, contentDescription = strings.pauseCd) }
            } else {
                IconButton(onClick = onResume) { Icon(Icons.Filled.PlayArrow, contentDescription = strings.resumeCd) }
            }
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = strings.cancelCd) }
        }
    }
}
