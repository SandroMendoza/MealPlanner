package com.meal.presentation.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meal.domain.usecase.AddToPantryUseCase
import com.meal.domain.usecase.GetAllIngredientsUseCase
import com.meal.domain.usecase.GetPantryItemsUseCase
import com.meal.domain.usecase.RemoveFromPantryUseCase
import com.meal.domain.usecase.SetPantryExpiryUseCase
import com.meal.domain.usecase.SuggestPantryRecipesUseCase
import com.meal.presentation.common.today
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PantryViewModel(
    getPantryItemsUseCase: GetPantryItemsUseCase,
    suggestPantryRecipesUseCase: SuggestPantryRecipesUseCase,
    getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val addToPantryUseCase: AddToPantryUseCase,
    private val removeFromPantryUseCase: RemoveFromPantryUseCase,
    private val setPantryExpiryUseCase: SetPantryExpiryUseCase,
    private val clock: () -> LocalDate = ::today
) : ViewModel() {

    private val _uiState = MutableStateFlow(PantryUiState(today = clock()))
    val state = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getPantryItemsUseCase.execute().collect { items ->
                _uiState.update {
                    it.copy(items = items, sections = buildPantrySections(items, it.today), isLoading = false)
                }
            }
        }
        viewModelScope.launch {
            suggestPantryRecipesUseCase.execute(_uiState.value.today).collect { suggestions ->
                _uiState.update { it.copy(suggestions = suggestions) }
            }
        }
        viewModelScope.launch {
            getAllIngredientsUseCase.execute().collect { ingredients ->
                _uiState.update { it.copy(knownNames = ingredients.map { ingredient -> ingredient.name }) }
            }
        }
    }

    fun selectTab(tab: PantryTab) {
        _uiState.update { it.copy(tab = tab) }
    }

    fun addItems(names: List<String>) {
        viewModelScope.launch { addToPantryUseCase.execute(names, _uiState.value.today) }
    }

    fun removeItem(ingredientId: Uuid) {
        viewModelScope.launch { removeFromPantryUseCase.execute(ingredientId) }
    }

    /** Sets when the item expires; null clears the date. */
    fun setExpiry(ingredientId: Uuid, expiresOn: LocalDate?) {
        viewModelScope.launch { setPantryExpiryUseCase.execute(ingredientId, expiresOn) }
    }
}
