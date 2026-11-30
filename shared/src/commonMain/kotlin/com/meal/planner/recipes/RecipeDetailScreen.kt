package com.meal.planner.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.meal.domain.model.Instruction
import com.meal.domain.model.Recipe
import com.meal.domain.usecase.AddRecipeToSlotUseCase
import com.meal.planner.common.KeepScreenOn
import com.meal.planner.common.LocalCompactHeight
import com.meal.planner.common.LocalWideLandscape
import com.meal.planner.common.LocalWideWidth
import com.meal.planner.common.ServingsStepper
import com.meal.planner.common.centeredMaxWidth
import com.meal.planner.common.displayName
import com.meal.planner.components.IngredientThumbnail
import com.meal.planner.components.MealTypeDialog
import com.meal.planner.components.ScrollAwayHeader
import com.meal.planner.components.recipeImageModel
import com.meal.planner.strings.LocalStrings
import com.meal.planner.theme.MealPlannerPalette
import com.meal.planner.theme.MealPlannerTokens
import com.meal.presentation.common.formatAmount
import com.meal.presentation.common.today
import com.meal.presentation.recipes.RecipeDetailUiState
import com.meal.presentation.recipes.RecipeDetailViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val HEADER_HEIGHT = 320.dp
private val COMPACT_HEADER_HEIGHT = 200.dp
private val COMPACT_IMAGE_WIDTH = 280.dp

@OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit = {},
    onAddToMealPlan: () -> Unit = {},
    viewModel: RecipeDetailViewModel = koinViewModel(
        parameters = { parametersOf(Uuid.parse(recipeId)) }
    ),
    addRecipeToSlotUseCase: AddRecipeToSlotUseCase = koinInject()
) {
    val spacing = MealPlannerTokens.spacing
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    var showMealTypeDialog by remember { mutableStateOf(false) }
    var assignDate by remember { mutableStateOf(today()) }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }

    if (uiState.cookModeActive) KeepScreenOn()

    uiState.pendingDeleteConfirmationDates?.let { dates ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDeleteConfirmation() },
            title = { Text(LocalStrings.current.recipeDetailDeleteTitle, style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    if (dates.isEmpty()) {
                        LocalStrings.current.recipeDetailDeleteUnplannedBody(uiState.recipe?.name.orEmpty())
                    } else {
                        LocalStrings.current.recipeDetailDeleteBody(dates.size, dates.joinToString { it.toString() })
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(force = true) }) {
                    Text(LocalStrings.current.recipeDetailDelete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDeleteConfirmation() }) { Text(LocalStrings.current.cancel) }
            }
        )
    }

    uiState.cookLogDraft?.let { draft ->
        CookLogDialog(
            draft = draft,
            isNew = uiState.cookLogDraftIsNew,
            onSave = viewModel::saveCookLogDraft,
            onDismiss = viewModel::dismissCookLogDraft
        )
    }

    uiState.pendingCookLogDelete?.let { entry ->
        DeleteCookLogDialog(
            entry = entry,
            onConfirm = viewModel::confirmCookLogDelete,
            onDismiss = viewModel::dismissCookLogDelete
        )
    }

    if (showMealTypeDialog) {
        uiState.recipe?.let { recipe ->
            MealTypeDialog(
                recipeName = recipe.name,
                date = assignDate,
                onDateChange = { assignDate = it },
                onSelect = { mealType ->
                    coroutineScope.launch {
                        addRecipeToSlotUseCase.execute(assignDate, mealType, recipe.id)
                        showMealTypeDialog = false
                        onAddToMealPlan()
                    }
                },
                onDismiss = { showMealTypeDialog = false }
            )
        }
    }

    val onAddToMealPlanClick = {
        assignDate = today()
        showMealTypeDialog = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            val recipe = uiState.recipe
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                uiState.errorMessage != null -> Text(
                    text = uiState.errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                uiState.notFound -> Text(
                    text = LocalStrings.current.recipeDetailNotFound,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
                recipe != null && LocalWideLandscape.current -> Row(
                    modifier = Modifier.fillMaxSize().padding(start = spacing.lg, top = spacing.lg, end = spacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xxl)
                ) {
                    RecipeDetailImage(
                        recipe = recipe,
                        modifier = Modifier
                            .weight(0.45f)
                            .padding(bottom = spacing.lg)
                            .aspectRatio(3f / 4f)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        RecipeDetailActions(
                            recipe = recipe,
                            onBack = onBack,
                            onEdit = { onEdit(recipeId) },
                            onDelete = { viewModel.requestDelete() },
                            onToggleFavorite = { viewModel.toggleFavorite() },
                            modifier = Modifier.fillMaxWidth().padding(spacing.lg)
                        )
                    }
                    Column(modifier = Modifier.weight(0.55f).fillMaxHeight()) {
                        RecipeDetailBody(
                            recipe = recipe,
                            uiState = uiState,
                            viewModel = viewModel,
                            showSummary = true,
                            onAddToMealPlanClick = onAddToMealPlanClick
                        )
                    }
                }
                recipe != null -> Column(modifier = Modifier.fillMaxSize()) {
                    val compactHeight = LocalCompactHeight.current
                    ScrollAwayHeader(
                        modifier = Modifier.weight(1f),
                        header = {
                            if (compactHeight) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = COMPACT_HEADER_HEIGHT)
                                            .padding(start = spacing.lg + COMPACT_IMAGE_WIDTH + spacing.lg, end = spacing.lg, top = spacing.lg, bottom = spacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                                    ) {
                                        RecipeDetailActions(
                                            recipe = recipe,
                                            onBack = onBack,
                                            onEdit = { onEdit(recipeId) },
                                            onDelete = { viewModel.requestDelete() },
                                            onToggleFavorite = { viewModel.toggleFavorite() },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        RecipeDetailSummary(recipe = recipe)
                                    }
                                    Box(modifier = Modifier.matchParentSize()) {
                                        RecipeDetailImage(
                                            recipe = recipe,
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .padding(start = spacing.lg, top = spacing.lg, bottom = spacing.lg)
                                                .width(COMPACT_IMAGE_WIDTH)
                                                .clip(MaterialTheme.shapes.large)
                                        )
                                    }
                                }
                            } else {
                                RecipeDetailImage(
                                    recipe = recipe,
                                    modifier = Modifier.fillMaxWidth().height(HEADER_HEIGHT)
                                ) {
                                    RecipeDetailActions(
                                        recipe = recipe,
                                        onBack = onBack,
                                        onEdit = { onEdit(recipeId) },
                                        onDelete = { viewModel.requestDelete() },
                                        onToggleFavorite = { viewModel.toggleFavorite() },
                                        modifier = Modifier.fillMaxWidth().padding(spacing.lg)
                                    )
                                }
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (compactHeight) {
                                        Modifier
                                    } else {
                                        // The rounded sheet overlaps the bottom of the full-width image.
                                        Modifier
                                            .offset(y = -spacing.lg)
                                            .clip(
                                                androidx.compose.foundation.shape.RoundedCornerShape(
                                                    topStart = MealPlannerTokens.radius.xl,
                                                    topEnd = MealPlannerTokens.radius.xl
                                                )
                                            )
                                    }
                                )
                                .background(MaterialTheme.colorScheme.background)
                                .then(if (LocalWideWidth.current) Modifier.centeredMaxWidth() else Modifier)
                                .padding(horizontal = spacing.lg)
                        ) {
                            RecipeDetailBody(
                                recipe = recipe,
                                uiState = uiState,
                                viewModel = viewModel,
                                showSummary = !compactHeight,
                                onAddToMealPlanClick = onAddToMealPlanClick
                            )
                        }
                    }

                }
            }
        }
    }
}

@OptIn(ExperimentalUuidApi::class)
@Composable
private fun ColumnScope.RecipeDetailBody(
    recipe: Recipe,
    uiState: RecipeDetailUiState,
    viewModel: RecipeDetailViewModel,
    showSummary: Boolean,
    onAddToMealPlanClick: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    LazyColumn(modifier = Modifier.weight(1f)) {
        item {
            if (showSummary) {
                RecipeDetailSummary(recipe, Modifier.padding(top = spacing.lg))
            }

            recipe.prepAhead?.takeIf { it.isNotBlank() }?.let { note ->
                PrepAheadNote(note, Modifier.padding(top = spacing.lg))
            }

            if (recipe.ingredients.isNotEmpty()) Row(
                modifier = Modifier.fillMaxWidth().padding(top = spacing.lg, bottom = spacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LocalStrings.current.ingredients,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                ServingsStepper(
                    servings = uiState.servings,
                    onDecrease = viewModel::decreaseServings,
                    onIncrease = viewModel::increaseServings
                )
                if (uiState.readAloudAvailable) {
                    IconButton(onClick = { viewModel.toggleReadIngredientsAloud() }) {
                        Icon(
                            imageVector = if (uiState.ingredientsSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (uiState.ingredientsSpeaking) {
                                LocalStrings.current.recipeDetailStopIngredientsCd
                            } else {
                                LocalStrings.current.recipeDetailReadIngredientsCd
                            }
                        )
                    }
                }
            }
        }
        if (recipe.ingredients.isNotEmpty() && uiState.isScaled) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LocalStrings.current.servings.scaledFrom(recipe.servings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::resetServings) {
                        Text(LocalStrings.current.servings.reset)
                    }
                }
            }
        }
        items(recipe.ingredients.chunked(2), key = { it.first().id }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                pair.forEach { ri ->
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IngredientThumbnail(
                            name = ri.ingredient.name,
                            size = MealPlannerTokens.iconSize.lg,
                            modifier = Modifier.padding(end = spacing.sm)
                        )
                        Column {
                            Text(
                                text = ri.ingredient.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatAmount(uiState.scaledQuantity(ri), ri.unit, LocalStrings.current),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (recipe.instructions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = spacing.lg, bottom = spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LocalStrings.current.instructions,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (uiState.readAloudAvailable && !uiState.cookModeActive) {
                        TextButton(onClick = { viewModel.startCookMode() }) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(MealPlannerTokens.iconSize.sm)
                            )
                            Text(
                                text = LocalStrings.current.recipeDetailCookMode,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(start = spacing.xxs)
                            )
                        }
                    }
                }
            }
            if (uiState.cookModeActive) {
                item {
                    CookModeStep(
                        recipeName = recipe.name,
                        instructions = recipe.instructions,
                        stepIndex = uiState.cookModeStepIndex,
                        speaking = uiState.cookModeSpeaking,
                        onPrevious = { viewModel.previousStep() },
                        onNext = { viewModel.nextStep() },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onStop = { viewModel.stopCookMode() },
                        onMarkAsCooked = {
                            viewModel.stopCookMode()
                            viewModel.markAsCooked()
                        }
                    )
                }
            } else {
                items(recipe.instructions, key = { it.stepNumber }) { instruction ->
                    Column(modifier = Modifier.padding(vertical = spacing.sm)) {
                        Text(
                            text = "${instruction.stepNumber}. ${instruction.description}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StepTimerChips(step = instruction, recipeName = recipe.name)
                    }
                }
            }
        }

        item {
            CookHistorySection(
                history = uiState.cookHistory,
                onMarkAsCooked = viewModel::markAsCooked,
                onEdit = viewModel::editCookLogEntry,
                onDelete = viewModel::requestDeleteCookLogEntry,
                modifier = Modifier.padding(top = spacing.lg)
            )
        }
    }

    CookTimersPanel(modifier = Modifier.padding(top = spacing.sm))

    Button(
        onClick = onAddToMealPlanClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing.sm, bottom = spacing.lg)
    ) {
        Text(LocalStrings.current.recipeDetailAddToMealPlan)
    }
}

@Composable
private fun RecipeDetailImage(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    Box(modifier = modifier) {
        // The icon stays underneath the photo, so it shows while a photo loads or can't be loaded.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(64.dp)
            )
        }
        if (!recipe.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = recipeImageModel(recipe.imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        overlay()
    }
}

@Composable
private fun RecipeDetailActions(
    recipe: Recipe,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = MealPlannerTokens.spacing
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecipeDetailOverlayButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = LocalStrings.current.back,
            onClick = onBack
        )

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            RecipeDetailOverlayButton(
                icon = Icons.Filled.Edit,
                contentDescription = LocalStrings.current.recipeDetailEditCd,
                onClick = onEdit
            )
            RecipeDetailOverlayButton(
                icon = Icons.Filled.Delete,
                contentDescription = LocalStrings.current.recipeDetailDeleteCd,
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete
            )
            RecipeDetailOverlayButton(
                icon = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (recipe.isFavorite) {
                    LocalStrings.current.recipeDetailRemoveFavoriteCd
                } else {
                    LocalStrings.current.recipeDetailAddFavoriteCd
                },
                tint = if (recipe.isFavorite) MealPlannerPalette.FavoriteRed else MaterialTheme.colorScheme.onSurface,
                onClick = onToggleFavorite
            )
        }
    }
}

@Composable
private fun RecipeDetailSummary(recipe: Recipe, modifier: Modifier = Modifier) {
    val spacing = MealPlannerTokens.spacing
    Column(modifier = modifier) {
        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        recipe.description?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.xxs)
            )
        }

        Row(
            modifier = Modifier.padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecipeDetailMetaItem(
                icon = Icons.Filled.AccessTime,
                text = LocalStrings.current.minutesLabel(recipe.preparationTimeMinutes)
            )
            RecipeDetailMetaItem(
                icon = Icons.Filled.People,
                text = LocalStrings.current.servingsLabel(recipe.servings)
            )
            if (recipe.categories.isNotEmpty()) {
                RecipeDetailMetaItem(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    text = recipe.categories.sortedBy { it.ordinal }.map { it.displayName() }.joinToString(" · ")
                )
            }
        }

        if (recipe.cuisines.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(top = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RecipeDetailMetaItem(
                    icon = Icons.Filled.Public,
                    text = recipe.cuisines.sortedBy { it.ordinal }.map { it.displayName() }.joinToString(" · ")
                )
            }
        }

        if (recipe.mealTypes.isNotEmpty()) {
            val strings = LocalStrings.current
            Row(
                modifier = Modifier.padding(top = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RecipeDetailMetaItem(
                    icon = Icons.Filled.Restaurant,
                    text = recipe.mealTypes.joinToString(" · ") { strings.mealTypeName(it) }
                )
            }
        }
    }
}

@Composable
private fun RecipeDetailOverlayButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            contentColor = tint
        ),
        modifier = modifier.size(40.dp)
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

@Composable
private fun CookModeStep(
    recipeName: String,
    instructions: List<Instruction>,
    stepIndex: Int,
    speaking: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onMarkAsCooked: () -> Unit
) {
    val spacing = MealPlannerTokens.spacing
    val step = instructions.getOrNull(stepIndex) ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(spacing.lg)
    ) {
        Text(
            text = "${step.stepNumber}. ${step.description}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        StepTimerChips(step = step, recipeName = recipeName, modifier = Modifier.padding(top = spacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevious, enabled = stepIndex > 0) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = LocalStrings.current.recipeDetailCookModePreviousCd)
            }
            IconButton(onClick = onTogglePlayPause) {
                Icon(
                    imageVector = if (speaking) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (speaking) {
                        LocalStrings.current.recipeDetailCookModePauseCd
                    } else {
                        LocalStrings.current.recipeDetailCookModePlayCd
                    }
                )
            }
            IconButton(onClick = onNext, enabled = stepIndex < instructions.lastIndex) {
                Icon(Icons.Filled.SkipNext, contentDescription = LocalStrings.current.recipeDetailCookModeNextCd)
            }
            IconButton(onClick = onStop) {
                Icon(Icons.Filled.Close, contentDescription = LocalStrings.current.recipeDetailCookModeStopCd)
            }
        }
        if (stepIndex == instructions.lastIndex) {
            Button(
                onClick = onMarkAsCooked,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth().padding(top = spacing.sm)
            ) {
                Text(LocalStrings.current.cookLog.markAsCooked)
            }
        }
    }
}

@Composable
private fun RecipeDetailMetaItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    val spacing = MealPlannerTokens.spacing
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(MealPlannerTokens.iconSize.sm)
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PrepAheadNote(note: String, modifier: Modifier = Modifier) {
    val spacing = MealPlannerTokens.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.medium)
            .padding(spacing.md),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Filled.AcUnit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer
        )
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Text(
                text = LocalStrings.current.prepAhead.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Text(
                text = note,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}
