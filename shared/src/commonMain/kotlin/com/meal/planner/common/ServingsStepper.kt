package com.meal.planner.common

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.meal.domain.model.ServingsScaling
import com.meal.planner.strings.LocalStrings

/** "−  4 servings  +" control for how many people a recipe or a planned meal is for. */
@Composable
fun ServingsStepper(
    servings: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onDecrease, enabled = servings > ServingsScaling.MIN_SERVINGS) {
            Icon(Icons.Default.Remove, contentDescription = strings.servings.fewerCd)
        }
        Text(
            text = strings.servingsLabel(servings),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onIncrease, enabled = servings < ServingsScaling.MAX_SERVINGS) {
            Icon(Icons.Default.Add, contentDescription = strings.servings.moreCd)
        }
    }
}
