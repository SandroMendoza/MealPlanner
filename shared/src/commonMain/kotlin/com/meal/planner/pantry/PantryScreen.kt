package com.meal.planner.pantry

import androidx.compose.foundation.clickable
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
private fun PantryItemList(sections: List<PantrySection>, onRemove: (PantryItem) -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val strings = LocalStrings.current
    if (sections.isEmpty()) {
        EmptyText(strings.pantryScreen.empty)
        return
    }
    // Bottom padding keeps the last row clear of the floating action button.
    LazyColumn(contentPadding = PaddingValues(top = spacing.sm, bottom = 88.dp)) {
        sections.forEach { section ->
            item(key = "header-${section.category}", contentType = "header") {
                Text(
                    text = section.category?.let(strings.ingredientsScreen.categoryName) ?: strings.ingredientsScreen.mine,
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
                PantryItemRow(item = item, onRemove = { onRemove(item) })
            }
        }
    }
}

@Composable
private fun PantryItemRow(item: PantryItem, onRemove: () -> Unit) {
    val spacing = MealPlannerTokens.spacing
    val name = ingredientDisplayName(item.ingredient.name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = spacing.screenHorizontal, end = spacing.xs, top = spacing.xs, bottom = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        IngredientThumbnail(name = item.ingredient.name, size = ROW_THUMBNAIL_SIZE, imageUri = item.ingredient.imageUri)
        Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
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
