package com.meal.planner.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meal.domain.model.WeekTemplate
import com.meal.planner.strings.LocalStrings
import com.meal.planner.theme.MealPlannerTokens
import kotlin.uuid.ExperimentalUuidApi

private val TEMPLATE_LIST_MAX_HEIGHT = 360.dp

/** Asks for a name, used both to save a week as a template and to rename one. */
@Composable
internal fun TemplateNameDialog(
    title: String,
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(strings.weekTemplates.nameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

/** The saved templates: tapping one plans it onto the week shown; each can be renamed or deleted. */
@OptIn(ExperimentalUuidApi::class)
@Composable
internal fun WeekTemplatesDialog(
    templates: List<WeekTemplate>,
    onApply: (WeekTemplate) -> Unit,
    onRename: (WeekTemplate) -> Unit,
    onDelete: (WeekTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.weekTemplates.applyTemplate, style = MaterialTheme.typography.titleLarge) },
        text = {
            if (templates.isEmpty()) {
                Text(strings.weekTemplates.noTemplates, style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = TEMPLATE_LIST_MAX_HEIGHT)) {
                    items(templates, key = { it.id.toString() }) { template ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onApply(template) }
                                .padding(vertical = spacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(template.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    strings.weekTemplates.mealCount(template.meals.size),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRename(template) }) {
                                Icon(Icons.Filled.Edit, contentDescription = strings.weekTemplates.renameCd)
                            }
                            IconButton(onClick = { onDelete(template) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = strings.weekTemplates.deleteCd,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
internal fun DeleteTemplateDialog(template: WeekTemplate, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.weekTemplates.deleteTitle, style = MaterialTheme.typography.titleLarge) },
        text = { Text(strings.weekTemplates.deleteBody(template.name), style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(strings.weekTemplates.delete, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

/** Asks before adding meals to a week that already has some. */
@Composable
internal fun AddToWeekDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.weekTemplates.addToWeekTitle, style = MaterialTheme.typography.titleLarge) },
        text = { Text(strings.weekTemplates.addToWeekBody, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(strings.weekTemplates.add) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
