package com.meal.planner.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import com.meal.domain.model.CookHistory
import com.meal.domain.model.CookLogEntry
import com.meal.planner.components.MealDatePickerDialog
import com.meal.planner.strings.LocalStrings
import com.meal.planner.theme.MealPlannerTokens
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt
import kotlin.uuid.ExperimentalUuidApi

/**
 * The times a recipe was cooked: last date, average rating and latest note, with the full
 * history behind a toggle. Shows only the "Mark as cooked" button while the history is empty.
 */
@OptIn(ExperimentalUuidApi::class)
@Composable
internal fun CookHistorySection(
    history: CookHistory,
    onMarkAsCooked: () -> Unit,
    onEdit: (CookLogEntry) -> Unit,
    onDelete: (CookLogEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current.cookLog
    var showHistory by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onMarkAsCooked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(MealPlannerTokens.iconSize.sm)
                )
                Text(
                    text = strings.markAsCooked,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = spacing.xxs)
                )
            }
        }

        val lastCookedOn = history.lastCookedOn ?: return@Column
        val summary = buildList {
            add(strings.lastCooked(strings.date(lastCookedOn)))
            add(strings.timesCooked(history.entries.size))
            history.averageRating?.let { add(strings.averageRating(formatRating(it))) }
        }
        Text(
            text = summary.joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        history.latestNote?.let { note ->
            Text(
                text = "${strings.latestNote}: $note",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        TextButton(onClick = { showHistory = !showHistory }) {
            Text(if (showHistory) strings.hideHistory else strings.showHistory)
        }
        if (showHistory) {
            history.entries.forEach { entry ->
                CookLogRow(entry = entry, onEdit = { onEdit(entry) }, onDelete = { onDelete(entry) })
            }
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
@Composable
private fun CookLogRow(entry: CookLogEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    val strings = LocalStrings.current.cookLog
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strings.date(entry.cookedOn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                entry.rating?.let { RatingStars(rating = it, modifier = Modifier.padding(start = MealPlannerTokens.spacing.sm)) }
            }
            entry.note?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Filled.Edit, contentDescription = strings.editCd)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = strings.deleteCd, tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun RatingStars(rating: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        repeat(CookLogEntry.MAX_RATING) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(MealPlannerTokens.iconSize.sm)
            )
        }
    }
}

/** Adds or edits a cooked entry: the date, an optional 1-5 rating and an optional note. */
@OptIn(ExperimentalUuidApi::class)
@Composable
internal fun CookLogDialog(
    draft: CookLogEntry,
    isNew: Boolean,
    onSave: (cookedOn: LocalDate, rating: Int?, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current
    var cookedOn by remember(draft.id) { mutableStateOf(draft.cookedOn) }
    var rating by remember(draft.id) { mutableStateOf(draft.rating) }
    var note by remember(draft.id) { mutableStateOf(draft.note.orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isNew) strings.cookLog.addDialogTitle else strings.cookLog.editDialogTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(strings.cookLog.cookedOn, style = MaterialTheme.typography.titleSmall)
                AssistChip(
                    onClick = { showDatePicker = true },
                    label = { Text(strings.cookLog.date(cookedOn)) },
                    leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) }
                )
                Text(strings.cookLog.rating, style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (stars in CookLogEntry.MIN_RATING..CookLogEntry.MAX_RATING) {
                        val current = rating
                        val selected = current != null && stars <= current
                        IconButton(onClick = { rating = if (rating == stars) null else stars }) {
                            Icon(
                                imageVector = if (selected) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = strings.cookLog.rateCd(stars),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                if (rating != null) {
                    TextButton(onClick = { rating = null }) { Text(strings.cookLog.clearRating) }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.cookLog.note) },
                    placeholder = { Text(strings.cookLog.noteHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(cookedOn, rating, note) }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )

    if (showDatePicker) {
        MealDatePickerDialog(
            initialDate = cookedOn,
            onDateSelected = { cookedOn = it },
            onDismiss = { showDatePicker = false }
        )
    }
}

/** Confirms deleting one cooked entry. */
@OptIn(ExperimentalUuidApi::class)
@Composable
internal fun DeleteCookLogDialog(entry: CookLogEntry, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.cookLog.deleteTitle, style = MaterialTheme.typography.titleLarge) },
        text = { Text(strings.cookLog.deleteBody(strings.cookLog.date(entry.cookedOn)), style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(strings.cookLog.delete, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

/** One decimal place, without a trailing ".0" (4.5, 4). */
private fun formatRating(rating: Double): String {
    val tenths = (rating * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}
