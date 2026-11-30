package com.meal.planner.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.CalendarMonth
import com.meal.domain.model.ExpiryStatus
import com.meal.domain.model.daysUntilExpiry
import com.meal.domain.model.expiryStatus
import com.meal.planner.common.canPostNotifications
import com.meal.planner.common.rememberNotificationPermissionRequester
import com.meal.planner.components.MealDatePickerDialog
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.meal.domain.model.IngredientCatalog
import com.meal.domain.model.PantryItem
import com.meal.domain.model.PantrySuggestion
import com.meal.domain.model.ingredientDisplayName
import com.meal.domain.model.normalizedIngredientName
import com.meal.planner.common.centeredMaxWidth
import com.meal.planner.components.IngredientThumbnail
import com.meal.planner.components.RecipeThumbnail
import com.meal.planner.strings.LocalStrings
import com.meal.planner.theme.MealPlannerTokens
import com.meal.presentation.pantry.PantrySection
import com.meal.presentation.pantry.PantryTab
import com.meal.presentation.pantry.PantryUiState
import com.meal.presentation.pantry.PantryViewModel
import com.meal.presentation.recipes.searchIngredients
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val ROW_THUMBNAIL_SIZE = 40.dp
private val RECIPE_THUMBNAIL_SIZE = 64.dp
private const val MAX_ADD_MATCHES = 6

@OptIn(ExperimentalMaterial3Api::class, ExperimentalUuidApi::class)
@Composable
fun PantryScreen(
    onBack: () -> Unit,
    onRecipeClick: (Uuid) -> Unit,
    viewModel: PantryViewModel = koinViewModel()
) {
    val strings = LocalStrings.current.pantryScreen
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<Uuid?>(null) }
    // The expiry reminder is on by default but can only post once notifications are allowed;
    // setting an expiry date is when that starts to matter.
    val canNotify = canPostNotifications()
    val requestNotificationPermission = rememberNotificationPermissionRequester { }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(strings.title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalStrings.current.back)
                    }
                },
                windowInsets = WindowInsets(0)
            )
        },
        floatingActionButton = {
            if (uiState.tab == PantryTab.ITEMS) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(strings.add) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .centeredMaxWidth()
        ) {
            TabSwitch(selected = uiState.tab, onSelect = viewModel::selectTab)
            when {
                uiState.isLoading -> Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.padding(MealPlannerTokens.spacing.xxl))
                }
                uiState.tab == PantryTab.ITEMS -> PantryItemList(
                    sections = uiState.sections,
                    today = uiState.today,
                    onClick = { selectedId = it.ingredient.id },
                    onRemove = { viewModel.removeItem(it.ingredient.id) }
                )
                else -> SuggestionList(
                    suggestions = uiState.suggestions,
                    onRecipeClick = { onRecipeClick(it.recipe.id) }
                )
            }
        }
    }

    if (showAddSheet) {
        AddToPantrySheet(
            uiState = uiState,
            onSave = { names ->
                viewModel.addItems(names)
                showAddSheet = false
            },
            onDismiss = { showAddSheet = false }
        )
    }

    uiState.items.firstOrNull { it.ingredient.id == selectedId }?.let { item ->
        ExpirySheet(
            item = item,
            today = uiState.today,
            onExpiryChange = { date ->
                viewModel.setExpiry(item.ingredient.id, date)
                if (date != null && !canNotify) requestNotificationPermission()
                selectedId = null
            },
            onDismiss = { selectedId = null }
        )
    }
}

@Composable
private fun TabSwitch(selected: PantryTab, onSelect: (PantryTab) -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current.pantryScreen
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm)
    ) {
        PantryTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = PantryTab.entries.size)
            ) {
                Text(
                    when (tab) {
                        PantryTab.ITEMS -> strings.tabItems
                        PantryTab.SUGGESTIONS -> strings.tabSuggestions
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    val spacing = MealPlannerTokens.spacing
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.xxl)
    )
}

@OptIn(ExperimentalUuidApi::class)
@Composable
private fun PantryItemList(
    sections: List<PantrySection>,
    today: LocalDate,
    onClick: (PantryItem) -> Unit,
    onRemove: (PantryItem) -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current
    if (sections.isEmpty()) {
        EmptyText(strings.pantryScreen.empty)
        return
    }
    // Bottom padding keeps the last row clear of the floating action button.
    LazyColumn(contentPadding = PaddingValues(top = spacing.sm, bottom = 88.dp)) {
        sections.forEach { section ->
            item(key = if (section.isUseSoon) "header-use-soon" else "header-${section.category}", contentType = "header") {
                Text(
                    text = when {
                        section.isUseSoon -> strings.pantryScreen.useSoonSection
                        else -> section.category?.let(strings.ingredientsScreen.categoryName) ?: strings.ingredientsScreen.mine
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = spacing.screenHorizontal,
                        end = spacing.screenHorizontal,
                        top = spacing.lg,
                        bottom = spacing.xs
                    )
                )
            }
            items(section.items, key = { it.ingredient.id.toString() }, contentType = { "item" }) { item ->
                PantryItemRow(item = item, today = today, onClick = { onClick(item) }, onRemove = { onRemove(item) })
            }
        }
    }
}

@Composable
private fun PantryItemRow(item: PantryItem, today: LocalDate, onClick: () -> Unit, onRemove: () -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val name = ingredientDisplayName(item.ingredient.name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = spacing.screenHorizontal, end = spacing.xs, top = spacing.xs, bottom = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        IngredientThumbnail(name = item.ingredient.name, size = ROW_THUMBNAIL_SIZE, imageUri = item.ingredient.imageUri)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(text = name, style = MaterialTheme.typography.bodyLarge)
            ExpiryBadge(item = item, today = today)
        }
        IconButton(onClick = onRemove) {
            Icon(
                Icons.Default.Close,
                contentDescription = LocalStrings.current.pantryScreen.removeCd(name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
@Composable
private fun SuggestionList(suggestions: List<PantrySuggestion>, onRecipeClick: (PantrySuggestion) -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current.pantryScreen
    if (suggestions.isEmpty()) {
        EmptyText(strings.noSuggestions)
        return
    }
    LazyColumn(contentPadding = PaddingValues(bottom = spacing.lg)) {
        item(key = "hint", contentType = "hint") {
            Text(
                text = strings.suggestionsHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm)
            )
        }
        items(suggestions, key = { it.recipe.id.toString() }, contentType = { "suggestion" }) { suggestion ->
            SuggestionRow(suggestion = suggestion, onClick = { onRecipeClick(suggestion) })
        }
    }
}

@Composable
private fun SuggestionRow(suggestion: PantrySuggestion, onClick: () -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current.pantryScreen
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        RecipeThumbnail(
            imageUrl = suggestion.recipe.imageUrl,
            fallbackIcon = Icons.Default.Restaurant,
            size = RECIPE_THUMBNAIL_SIZE
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(suggestion.recipe.name, style = MaterialTheme.typography.titleMedium)
            if (suggestion.useSoon.isNotEmpty()) {
                Text(
                    text = strings.usesSoon(suggestion.useSoon.joinToString(", ") { ingredientDisplayName(it.name) }),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.extraSmall)
                        .padding(horizontal = MealPlannerTokens.spacing.sm, vertical = MealPlannerTokens.spacing.xxs)
                )
            }
            if (suggestion.missing.isEmpty()) {
                Text(strings.haveEverything, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            } else {
                Text(
                    text = strings.missing(suggestion.missing.joinToString(", ") { ingredientDisplayName(it.name) }),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Collects several names before saving. Typing shows matching ingredients to tap; Enter adds the
 * typed name as it is. Names already in the pantry are refused with a message under the field.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddToPantrySheet(
    uiState: PantryUiState,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val names = remember { mutableStateListOf<String>() }
    var text by remember { mutableStateOf("") }

    val isListed = { name: String ->
        val normalized = normalizedIngredientName(IngredientCatalog.find(name)?.name ?: name)
        names.any { normalizedIngredientName(it) == normalized }
    }
    val canAdd = { name: String -> name.isNotBlank() && !uiState.contains(name) && !isListed(name) }
    val addName = { name: String ->
        if (canAdd(name)) {
            names += ingredientDisplayName(IngredientCatalog.find(name)?.name ?: name.trim())
            text = ""
        }
    }

    val trimmed = text.trim()
    val alreadyInPantry = trimmed.isNotEmpty() && uiState.contains(trimmed)
    val matches = remember(trimmed, uiState.knownNames) {
        searchIngredients(trimmed, uiState.knownNames, limit = MAX_ADD_MATCHES).matches.map { it.name }
    }.filter(canAdd)
    val toSave = names.toList()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Text(strings.pantryScreen.add, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(strings.pantryScreen.addFieldLabel) },
                supportingText = {
                    Text(if (alreadyInPantry) strings.pantryScreen.alreadyInPantry else strings.pantryScreen.addHint)
                },
                isError = alreadyInPantry,
                trailingIcon = {
                    IconButton(onClick = { addName(trimmed) }, enabled = canAdd(trimmed)) {
                        Icon(Icons.Default.Add, contentDescription = strings.add)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addName(trimmed) }),
                modifier = Modifier.fillMaxWidth()
            )
            if (matches.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    matches.forEach { match ->
                        AssistChip(onClick = { addName(match) }, label = { Text(ingredientDisplayName(match)) })
                    }
                }
            }
            if (names.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    names.forEach { name ->
                        InputChip(
                            selected = true,
                            onClick = { names.remove(name) },
                            label = { Text(name) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = strings.ingredientsScreen.removeFromListCd(name),
                                    modifier = Modifier.padding(spacing.xxs)
                                )
                            }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.End)
            ) {
                TextButton(onClick = onDismiss) { Text(strings.cancel) }
                Button(onClick = { onSave(toSave) }, enabled = toSave.isNotEmpty()) {
                    Text(if (toSave.isEmpty()) strings.pantryScreen.add else strings.pantryScreen.save(toSave.size))
                }
            }
        }
    }
}

/** When the item expires, highlighted once it is soon or past; nothing without an expiry date. */
@Composable
private fun ExpiryBadge(item: PantryItem, today: LocalDate) {
    val strings = LocalStrings.current.pantryScreen
    val days = item.daysUntilExpiry(today) ?: return
    val text = when {
        days < 0 -> strings.expiredDaysAgo(-days)
        days == 0 -> strings.expiresToday
        days == 1 -> strings.expiresTomorrow
        else -> strings.expiresInDays(days)
    }
    val colors = when (item.expiryStatus(today)) {
        ExpiryStatus.EXPIRED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        ExpiryStatus.SOON -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> null
    }
    if (colors == null) {
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.second,
            modifier = Modifier
                .background(colors.first, MaterialTheme.shapes.extraSmall)
                .padding(horizontal = MealPlannerTokens.spacing.sm, vertical = MealPlannerTokens.spacing.xxs)
        )
    }
}

/** Sets an item's expiry date from a preset, the date picker, or clears it. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ExpirySheet(
    item: PantryItem,
    today: LocalDate,
    onExpiryChange: (LocalDate?) -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current.pantryScreen
    var showDatePicker by remember { mutableStateOf(false) }
    val presets = listOf(
        strings.inDays(3) to DatePeriod(days = 3),
        strings.inWeeks(1) to DatePeriod(days = 7),
        strings.inWeeks(2) to DatePeriod(days = 14),
        strings.inOneMonth to DatePeriod(months = 1)
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                IngredientThumbnail(name = item.ingredient.name, size = ROW_THUMBNAIL_SIZE, imageUri = item.ingredient.imageUri)
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(ingredientDisplayName(item.ingredient.name), style = MaterialTheme.typography.titleLarge)
                    ExpiryBadge(item = item, today = today)
                }
            }
            Text(strings.expiryDate, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.sm), modifier = Modifier.fillMaxWidth()) {
                presets.forEach { (label, period) ->
                    AssistChip(onClick = { onExpiryChange(today.plus(period)) }, label = { Text(label) })
                }
                AssistChip(
                    onClick = { showDatePicker = true },
                    label = { Text(strings.pickDate) },
                    leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
                )
            }
            if (item.expiresOn != null) {
                TextButton(onClick = { onExpiryChange(null) }) { Text(strings.noExpiryDate) }
            }
            Spacer(Modifier.height(spacing.sm))
        }
    }

    if (showDatePicker) {
        MealDatePickerDialog(
            initialDate = item.expiresOn ?: today,
            onDateSelected = { onExpiryChange(it) },
            onDismiss = { showDatePicker = false }
        )
    }
}
