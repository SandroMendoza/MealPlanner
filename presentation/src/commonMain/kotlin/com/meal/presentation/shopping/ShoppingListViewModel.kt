package com.meal.presentation.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meal.domain.model.ShoppingGroup
import com.meal.domain.model.enums.MeasurementUnit
import com.meal.domain.model.ShoppingListItem
import com.meal.domain.strings.Strings
import com.meal.domain.strings.englishStrings
import com.meal.domain.strings.strings
import com.meal.domain.usecase.AddShoppingListItemUseCase
import com.meal.domain.usecase.AddToPantryUseCase
import com.meal.domain.usecase.AssignItemToGroupUseCase
import com.meal.domain.usecase.CreateShoppingGroupUseCase
import com.meal.domain.usecase.DeleteShoppingGroupUseCase
import com.meal.domain.usecase.GenerateShoppingListUseCase
import com.meal.domain.usecase.GetAllIngredientsUseCase
import com.meal.domain.usecase.GetCollapsedShoppingSectionsUseCase
import com.meal.domain.usecase.GetSettingsUseCase
import com.meal.domain.usecase.GetShoppingGroupsUseCase
import com.meal.domain.usecase.RecordItemPriceUseCase
import com.meal.domain.usecase.RemoveShoppingListItemUseCase
import com.meal.domain.usecase.RenameShoppingGroupUseCase
import com.meal.domain.usecase.ToggleShoppingListItemUseCase
import com.meal.domain.usecase.UpdateShoppingListItemAmountUseCase
import com.meal.domain.usecase.SetShoppingItemsAtHomeUseCase
import com.meal.domain.usecase.SetShoppingSectionCollapsedUseCase
import com.meal.domain.service.TtsSpeaker
import com.meal.presentation.common.currentWeekSunday
import com.meal.presentation.common.formatAmount
import com.meal.presentation.common.sundayOf
import com.meal.presentation.common.today
import com.meal.presentation.common.weekEndFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class ShoppingListViewModel(
    private val generateShoppingListUseCase: GenerateShoppingListUseCase,
    private val toggleShoppingListItemUseCase: ToggleShoppingListItemUseCase,
    private val addShoppingListItemUseCase: AddShoppingListItemUseCase,
    private val removeShoppingListItemUseCase: RemoveShoppingListItemUseCase,
    private val recordItemPriceUseCase: RecordItemPriceUseCase,
    private val getAllIngredientsUseCase: GetAllIngredientsUseCase,
    private val getSettingsUseCase: GetSettingsUseCase,
    private val getShoppingGroupsUseCase: GetShoppingGroupsUseCase,
    private val createShoppingGroupUseCase: CreateShoppingGroupUseCase,
    private val renameShoppingGroupUseCase: RenameShoppingGroupUseCase,
    private val deleteShoppingGroupUseCase: DeleteShoppingGroupUseCase,
    private val assignItemToGroupUseCase: AssignItemToGroupUseCase,
    private val updateShoppingListItemAmountUseCase: UpdateShoppingListItemAmountUseCase,
    private val setShoppingItemsAtHomeUseCase: SetShoppingItemsAtHomeUseCase,
    private val getCollapsedShoppingSectionsUseCase: GetCollapsedShoppingSectionsUseCase,
    private val setShoppingSectionCollapsedUseCase: SetShoppingSectionCollapsedUseCase,
    private val addToPantryUseCase: AddToPantryUseCase,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {

    private val initialWeekStart = currentWeekSunday()
    private val _uiState = MutableStateFlow(
        ShoppingListUiState(
            mode = ShoppingListRangeMode.WEEK,
            rangeStart = initialWeekStart,
            rangeEnd = weekEndFor(initialWeekStart)
        )
    )
    val state = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var strings: Strings = englishStrings

    init {
        loadList()
        viewModelScope.launch {
            getAllIngredientsUseCase.execute().collect { list ->
                _uiState.value = _uiState.value.copy(availableIngredients = list)
            }
        }
        viewModelScope.launch {
            getSettingsUseCase.execute().collect { settings ->
                strings = settings.language.strings()
                _uiState.value = _uiState.value.copy(
                    currencySymbol = settings.currency.symbol,
                    readAloudAvailable = settings.readAloudEnabled
                )
            }
        }
        viewModelScope.launch {
            getShoppingGroupsUseCase.execute().collect { groups ->
                _uiState.value = _uiState.value.copy(groups = groups)
            }
        }
        viewModelScope.launch {
            getCollapsedShoppingSectionsUseCase.execute().collect { keys ->
                _uiState.value = _uiState.value.copy(collapsedSectionKeys = keys)
            }
        }
    }

    private fun loadList() {
        loadJob?.cancel()
        val rangeStart = _uiState.value.rangeStart
        val rangeEnd = _uiState.value.rangeEnd
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                generateShoppingListUseCase.execute(rangeStart, rangeEnd).collect { items ->
                    _uiState.value = _uiState.value.copy(items = items, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load shopping list: ${e.message}"
                )
            }
        }
    }

    fun toggleItem(itemKey: String, checked: Boolean) {
        viewModelScope.launch {
            toggleShoppingListItemUseCase.execute(itemKey, _uiState.value.rangeStart, _uiState.value.rangeEnd, checked)
        }
    }

    fun removeItem(itemKey: String) {
        viewModelScope.launch {
            removeShoppingListItemUseCase.execute(itemKey, _uiState.value.rangeStart, _uiState.value.rangeEnd)
        }
    }

    fun requestDeleteItem(item: ShoppingListItem) {
        _uiState.value = _uiState.value.copy(itemPendingDeletion = item)
    }

    fun confirmDeleteItem() {
        _uiState.value.itemPendingDeletion?.let { item -> removeItem(item.itemKey) }
        _uiState.value = _uiState.value.copy(itemPendingDeletion = null)
    }

    fun dismissDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(itemPendingDeletion = null)
    }

    fun startSelection(itemKey: String) {
        _uiState.value = _uiState.value.copy(selectedItemKeys = _uiState.value.selectedItemKeys + itemKey)
    }

    fun toggleSelection(itemKey: String) {
        val selected = _uiState.value.selectedItemKeys
        _uiState.value = _uiState.value.copy(
            selectedItemKeys = if (itemKey in selected) selected - itemKey else selected + itemKey
        )
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedItemKeys = emptySet(),
            confirmingRemoveSelected = false,
            selectionPendingGroupAssignment = false
        )
    }

    fun requestRemoveSelected() {
        if (_uiState.value.isSelecting) {
            _uiState.value = _uiState.value.copy(confirmingRemoveSelected = true)
        }
    }

    fun dismissRemoveSelected() {
        _uiState.value = _uiState.value.copy(confirmingRemoveSelected = false)
    }

    fun confirmRemoveSelected() {
        val keys = _uiState.value.selectedItemKeys
        val rangeStart = _uiState.value.rangeStart
        val rangeEnd = _uiState.value.rangeEnd
        viewModelScope.launch {
            keys.forEach { removeShoppingListItemUseCase.execute(it, rangeStart, rangeEnd) }
        }
        clearSelection()
    }

    /**
     * Moves the selected items to "Pantry staples", or back among the items to buy when every selected
     * item is already at home.
     */
    fun moveSelectedAtHome() {
        val selected = _uiState.value.items.filter { it.itemKey in _uiState.value.selectedItemKeys }
        val toAtHome = !selected.all { it.atHome }
        viewModelScope.launch {
            setShoppingItemsAtHomeUseCase.execute(selected.map { it.name }, toAtHome)
        }
        clearSelection()
    }

    /**
     * Puts the checked items to buy in the pantry. Pantry staples are left out, because they
     * always count as at home.
     */
    fun putCheckedInPantry() {
        val names = _uiState.value.checkedToPutAway.map { it.name }
        if (names.isEmpty()) return
        viewModelScope.launch {
            val added = addToPantryUseCase.execute(names, today())
            _uiState.value = _uiState.value.copy(putAwayCount = added)
        }
    }

    fun dismissPutAwayMessage() {
        _uiState.value = _uiState.value.copy(putAwayCount = null)
    }

    /** Adds the item, and puts it in the group with [groupId] when one is given. */
    /** With [markAsStaple], [name] also becomes a pantry staple, so the item lands in the Pantry staples section. */
    fun addItem(name: String, quantity: Double?, unit: MeasurementUnit?, groupId: String? = null, markAsStaple: Boolean = false) {
        viewModelScope.launch {
            val itemKey = addShoppingListItemUseCase.execute(name, quantity, unit, _uiState.value.rangeStart, _uiState.value.rangeEnd)
            if (groupId != null) assignItemToGroupUseCase.execute(itemKey, groupId)
            if (markAsStaple) setShoppingItemsAtHomeUseCase.execute(listOf(name), atHome = true)
        }
    }

    fun openAddItemDialog() {
        _uiState.value = _uiState.value.copy(showAddItemDialog = true)
    }

    fun dismissAddItemDialog() {
        _uiState.value = _uiState.value.copy(showAddItemDialog = false)
    }

    fun openEditAmount(item: ShoppingListItem) {
        _uiState.value = _uiState.value.copy(itemBeingEdited = item)
    }

    fun dismissEditAmount() {
        _uiState.value = _uiState.value.copy(itemBeingEdited = null)
    }

    fun updateItemAmount(quantity: Double?, unit: MeasurementUnit?) {
        val item = _uiState.value.itemBeingEdited ?: return
        val rangeStart = _uiState.value.rangeStart
        val rangeEnd = _uiState.value.rangeEnd
        viewModelScope.launch {
            updateShoppingListItemAmountUseCase.execute(item.itemKey, quantity, unit, rangeStart, rangeEnd)
        }
        dismissEditAmount()
    }

    fun recordItemPrice(itemKey: String, price: Double) {
        viewModelScope.launch {
            recordItemPriceUseCase.execute(itemKey, _uiState.value.rangeStart, _uiState.value.rangeEnd, price)
        }
        dismissRecordPriceDialog()
    }

    fun openRecordPriceDialog(item: ShoppingListItem) {
        _uiState.value = _uiState.value.copy(itemBeingPriced = item)
    }

    fun dismissRecordPriceDialog() {
        _uiState.value = _uiState.value.copy(itemBeingPriced = null)
    }

    fun openGroupPicker(item: ShoppingListItem) {
        _uiState.value = _uiState.value.copy(itemPendingGroupAssignment = item)
    }

    /** Opens the group picker for every selected item at once. */
    fun openGroupPickerForSelection() {
        if (_uiState.value.isSelecting) {
            _uiState.value = _uiState.value.copy(selectionPendingGroupAssignment = true)
        }
    }

    fun dismissGroupPicker() {
        _uiState.value = _uiState.value.copy(itemPendingGroupAssignment = null, selectionPendingGroupAssignment = false)
    }

    fun assignGroup(groupId: String?) {
        val itemKeys = itemKeysPendingGroupAssignment() ?: return
        viewModelScope.launch {
            itemKeys.forEach { assignItemToGroupUseCase.execute(it, groupId) }
        }
        finishGroupAssignment()
    }

    fun createGroupAndAssign(name: String) {
        val itemKeys = itemKeysPendingGroupAssignment() ?: return
        viewModelScope.launch {
            val group = createShoppingGroupUseCase.execute(name)
            itemKeys.forEach { assignItemToGroupUseCase.execute(it, group.id) }
        }
        finishGroupAssignment()
    }

    /** The items the open group picker applies to, or null when it isn't open. */
    private fun itemKeysPendingGroupAssignment(): Collection<String>? {
        val state = _uiState.value
        return when {
            state.selectionPendingGroupAssignment -> state.selectedItemKeys
            else -> state.itemPendingGroupAssignment?.let { listOf(it.itemKey) }
        }
    }

    private fun finishGroupAssignment() {
        val movedSelection = _uiState.value.selectionPendingGroupAssignment
        dismissGroupPicker()
        if (movedSelection) clearSelection()
    }

    /** Hides the items of the section with [key], or shows them again when they are hidden. */
    fun toggleSection(key: String) {
        val collapse = key !in _uiState.value.collapsedSectionKeys
        viewModelScope.launch {
            setShoppingSectionCollapsedUseCase.execute(key, collapse)
        }
    }

    fun openGroupManagement() {
        _uiState.value = _uiState.value.copy(groupManagementOpen = true)
    }

    fun dismissGroupManagement() {
        _uiState.value = _uiState.value.copy(groupManagementOpen = false)
    }

    fun renameGroup(id: String, name: String) {
        viewModelScope.launch {
            renameShoppingGroupUseCase.execute(id, name)
        }
    }

    fun requestDeleteGroup(group: ShoppingGroup) {
        _uiState.value = _uiState.value.copy(groupPendingDeletion = group)
    }

    fun confirmDeleteGroup() {
        _uiState.value.groupPendingDeletion?.let { group ->
            viewModelScope.launch {
                deleteShoppingGroupUseCase.execute(group.id)
            }
        }
        _uiState.value = _uiState.value.copy(groupPendingDeletion = null)
    }

    fun dismissDeleteGroupConfirmation() {
        _uiState.value = _uiState.value.copy(groupPendingDeletion = null)
    }

    fun previousWeek() = shiftWeek(-7)

    fun nextWeek() = shiftWeek(7)

    private fun shiftWeek(deltaDays: Int) {
        val newStart = _uiState.value.rangeStart.plus(deltaDays, DateTimeUnit.DAY)
        setRange(ShoppingListRangeMode.WEEK, newStart, weekEndFor(newStart))
    }

    fun previousDay() = shiftDay(-1)

    fun nextDay() = shiftDay(1)

    private fun shiftDay(deltaDays: Int) {
        val newDate = _uiState.value.rangeStart.plus(deltaDays, DateTimeUnit.DAY)
        setRange(ShoppingListRangeMode.DAY, newDate, newDate)
    }

    fun selectMode(mode: ShoppingListRangeMode) {
        if (mode == _uiState.value.mode) return
        when (mode) {
            ShoppingListRangeMode.WEEK -> {
                val start = currentWeekSunday()
                setRange(ShoppingListRangeMode.WEEK, start, weekEndFor(start))
            }
            ShoppingListRangeMode.DAY -> {
                val date = today()
                setRange(ShoppingListRangeMode.DAY, date, date)
            }
            ShoppingListRangeMode.RANGE -> {
                val start = currentWeekSunday()
                setRange(ShoppingListRangeMode.RANGE, start, weekEndFor(start))
            }
        }
    }

    fun goToToday() {
        when (_uiState.value.mode) {
            ShoppingListRangeMode.WEEK -> {
                val start = currentWeekSunday()
                setRange(ShoppingListRangeMode.WEEK, start, weekEndFor(start))
            }
            ShoppingListRangeMode.DAY -> {
                val date = today()
                setRange(ShoppingListRangeMode.DAY, date, date)
            }
            ShoppingListRangeMode.RANGE -> Unit
        }
    }

    fun goToDate(date: LocalDate) {
        when (_uiState.value.mode) {
            ShoppingListRangeMode.WEEK -> {
                val start = sundayOf(date)
                setRange(ShoppingListRangeMode.WEEK, start, weekEndFor(start))
            }
            ShoppingListRangeMode.DAY -> setRange(ShoppingListRangeMode.DAY, date, date)
            ShoppingListRangeMode.RANGE -> Unit
        }
    }

    fun selectRange(start: LocalDate, end: LocalDate) {
        val rangeStart = if (start <= end) start else end
        val rangeEnd = if (start <= end) end else start
        setRange(ShoppingListRangeMode.RANGE, rangeStart, rangeEnd)
    }

    private fun setRange(mode: ShoppingListRangeMode, start: LocalDate, end: LocalDate) {
        _uiState.value = _uiState.value.copy(
            mode = mode,
            rangeStart = start,
            rangeEnd = end,
            selectedItemKeys = emptySet(),
            confirmingRemoveSelected = false
        )
        loadList()
    }

    fun toggleReadAloud() {
        if (_uiState.value.isSpeaking) {
            ttsSpeaker.stop()
            _uiState.value = _uiState.value.copy(isSpeaking = false)
            return
        }
        val items = _uiState.value.sections.flatMap { it.items }.filterNot { it.checked }
        if (items.isEmpty()) return
        val text = items.joinToString(". ") { "${formatAmount(it.totalQuantity, it.unit, strings)} ${it.name}".trim() }
        _uiState.value = _uiState.value.copy(isSpeaking = true)
        ttsSpeaker.speak(text) {
            _uiState.value = _uiState.value.copy(isSpeaking = false)
        }
    }

    override fun onCleared() {
        ttsSpeaker.stop()
    }
}
