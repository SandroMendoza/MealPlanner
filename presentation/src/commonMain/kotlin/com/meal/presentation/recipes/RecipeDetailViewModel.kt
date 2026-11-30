package com.meal.presentation.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meal.domain.model.CookLogEntry
import com.meal.domain.model.ServingsScaling
import com.meal.domain.service.TtsSpeaker
import com.meal.domain.strings.Strings
import com.meal.domain.strings.englishStrings
import com.meal.domain.strings.strings
import com.meal.domain.usecase.DeleteRecipeResult
import com.meal.domain.usecase.DeleteCookLogEntryUseCase
import com.meal.domain.usecase.DeleteRecipeUseCase
import com.meal.domain.usecase.GetCookHistoryUseCase
import com.meal.domain.usecase.GetRecipeByIdUseCase
import com.meal.domain.usecase.GetSettingsUseCase
import com.meal.domain.usecase.SaveCookLogEntryUseCase
import com.meal.domain.usecase.ToggleFavoriteUseCase
import com.meal.presentation.common.formatAmount
import com.meal.presentation.common.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RecipeDetailViewModel(
    private val recipeId: Uuid,
    private val getRecipeByIdUseCase: GetRecipeByIdUseCase,
    private val deleteRecipeUseCase: DeleteRecipeUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getSettingsUseCase: GetSettingsUseCase,
    private val ttsSpeaker: TtsSpeaker,
    private val getCookHistoryUseCase: GetCookHistoryUseCase,
    private val saveCookLogEntryUseCase: SaveCookLogEntryUseCase,
    private val deleteCookLogEntryUseCase: DeleteCookLogEntryUseCase,
    private val currentDate: () -> LocalDate = ::today
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeDetailUiState())
    val state = _uiState.asStateFlow()

    private var strings: Strings = englishStrings

    init {
        loadRecipe()
        viewModelScope.launch {
            getSettingsUseCase.execute().collect { settings ->
                strings = settings.language.strings()
                _uiState.value = _uiState.value.copy(readAloudAvailable = settings.readAloudEnabled)
            }
        }
        viewModelScope.launch {
            getCookHistoryUseCase.execute(recipeId).collect { history ->
                _uiState.value = _uiState.value.copy(cookHistory = history)
            }
        }
    }

    private fun loadRecipe() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                getRecipeByIdUseCase.execute(recipeId).collect { recipe ->
                    _uiState.value = _uiState.value.copy(
                        recipe = recipe,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load recipe: ${e.message}"
                )
            }
        }
    }

    /**
     * Opens the delete confirmation. It lists the future dates the recipe is planned on, which
     * deleting clears; an empty list means the recipe isn't planned.
     */
    fun requestDelete() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                pendingDeleteConfirmationDates = deleteRecipeUseCase.plannedDates(recipeId)
            )
        }
    }

    fun delete(force: Boolean = false) {
        viewModelScope.launch {
            when (val result = deleteRecipeUseCase.execute(recipeId, force)) {
                is DeleteRecipeResult.Deleted -> _uiState.value = _uiState.value.copy(
                    pendingDeleteConfirmationDates = null,
                    isDeleted = true
                )
                is DeleteRecipeResult.RequiresConfirmation -> _uiState.value = _uiState.value.copy(
                    pendingDeleteConfirmationDates = result.affectedDates
                )
            }
        }
    }

    fun dismissDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(pendingDeleteConfirmationDates = null)
    }

    fun toggleFavorite() {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            toggleFavoriteUseCase.execute(recipeId, !recipe.isFavorite)
        }
    }

    fun toggleReadIngredientsAloud() {
        if (_uiState.value.ingredientsSpeaking) {
            ttsSpeaker.stop()
            _uiState.value = _uiState.value.copy(ingredientsSpeaking = false)
            return
        }
        val recipe = _uiState.value.recipe ?: return
        val state = _uiState.value
        val text = recipe.ingredients.joinToString(". ") {
            "${formatAmount(state.scaledQuantity(it), it.unit, strings)} ${it.ingredient.name}"
        }
        _uiState.value = _uiState.value.copy(ingredientsSpeaking = true)
        ttsSpeaker.speak(text) {
            _uiState.value = _uiState.value.copy(ingredientsSpeaking = false)
        }
    }

    fun increaseServings() = changeServings(1)

    fun decreaseServings() = changeServings(-1)

    private fun changeServings(delta: Int) {
        val state = _uiState.value
        if (state.recipe == null) return
        val servings = (state.servings + delta).coerceIn(ServingsScaling.MIN_SERVINGS, ServingsScaling.MAX_SERVINGS)
        _uiState.value = state.copy(selectedServings = servings)
    }

    fun resetServings() {
        _uiState.value = _uiState.value.copy(selectedServings = null)
    }

    fun startCookMode() {
        _uiState.value = _uiState.value.copy(cookModeActive = true, cookModeStepIndex = 0)
        speakCurrentStep()
    }

    fun stopCookMode() {
        ttsSpeaker.stop()
        _uiState.value = _uiState.value.copy(cookModeActive = false, cookModeSpeaking = false)
    }

    fun togglePlayPause() {
        if (_uiState.value.cookModeSpeaking) {
            ttsSpeaker.stop()
            _uiState.value = _uiState.value.copy(cookModeSpeaking = false)
        } else {
            speakCurrentStep()
        }
    }

    fun nextStep() = moveStep(1)

    fun previousStep() = moveStep(-1)

    private fun moveStep(delta: Int) {
        val steps = _uiState.value.recipe?.instructions ?: return
        val newIndex = (_uiState.value.cookModeStepIndex + delta).coerceIn(0, steps.lastIndex)
        _uiState.value = _uiState.value.copy(cookModeStepIndex = newIndex)
        speakCurrentStep()
    }

    private fun speakCurrentStep() {
        val steps = _uiState.value.recipe?.instructions ?: return
        val index = _uiState.value.cookModeStepIndex
        val step = steps.getOrNull(index) ?: return
        _uiState.value = _uiState.value.copy(cookModeSpeaking = true)
        ttsSpeaker.speak("Step ${step.stepNumber}. ${step.description}") { completedNormally ->
            if (!completedNormally) {
                _uiState.value = _uiState.value.copy(cookModeSpeaking = false)
            } else if (index >= steps.lastIndex) {
                stopCookMode()
                markAsCooked()
            } else {
                nextStep()
            }
        }
    }

    /** Opens the dialog for recording that the recipe was cooked today. */
    fun markAsCooked() {
        if (_uiState.value.recipe == null) return
        _uiState.value = _uiState.value.copy(
            cookLogDraft = CookLogEntry(id = Uuid.random(), recipeId = recipeId, cookedOn = currentDate()),
            cookLogDraftIsNew = true
        )
    }

    fun editCookLogEntry(entry: CookLogEntry) {
        _uiState.value = _uiState.value.copy(cookLogDraft = entry, cookLogDraftIsNew = false)
    }

    fun dismissCookLogDraft() {
        _uiState.value = _uiState.value.copy(cookLogDraft = null, cookLogDraftIsNew = false)
    }

    fun saveCookLogDraft(cookedOn: LocalDate, rating: Int?, note: String) {
        val draft = _uiState.value.cookLogDraft ?: return
        dismissCookLogDraft()
        viewModelScope.launch {
            saveCookLogEntryUseCase.execute(draft.copy(cookedOn = cookedOn, rating = rating, note = note))
        }
    }

    fun requestDeleteCookLogEntry(entry: CookLogEntry) {
        _uiState.value = _uiState.value.copy(pendingCookLogDelete = entry)
    }

    fun dismissCookLogDelete() {
        _uiState.value = _uiState.value.copy(pendingCookLogDelete = null)
    }

    fun confirmCookLogDelete() {
        val entry = _uiState.value.pendingCookLogDelete ?: return
        dismissCookLogDelete()
        viewModelScope.launch { deleteCookLogEntryUseCase.execute(entry.id) }
    }

    override fun onCleared() {
        ttsSpeaker.stop()
    }
}
