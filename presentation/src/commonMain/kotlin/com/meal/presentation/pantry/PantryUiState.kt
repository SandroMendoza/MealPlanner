package com.meal.presentation.pantry

import com.meal.domain.model.IngredientCatalog
import com.meal.domain.model.PantryItem
import com.meal.domain.model.PantrySuggestion
import com.meal.domain.model.enums.IngredientCategory
import com.meal.domain.model.normalizedIngredientName

enum class PantryTab { ITEMS, SUGGESTIONS }

/** Pantry items of one category. [category] is null for ingredients that are not in the catalogue. */
data class PantrySection(
    val category: IngredientCategory?,
    val items: List<PantryItem>
)

/** [knownNames] are the names of every ingredient the app knows, offered when adding to the pantry. */
data class PantryUiState(
    val tab: PantryTab = PantryTab.ITEMS,
    val items: List<PantryItem> = emptyList(),
    val sections: List<PantrySection> = emptyList(),
    val suggestions: List<PantrySuggestion> = emptyList(),
    val knownNames: List<String> = emptyList(),
    val isLoading: Boolean = true
) {
    /** Whether an ingredient with this name, or the catalogue ingredient it is an alias of, is in the pantry. */
    fun contains(name: String): Boolean {
        val candidates = setOfNotNull(normalizedIngredientName(name), IngredientCatalog.find(name)?.name?.let(::normalizedIngredientName))
        return items.any { normalizedIngredientName(it.ingredient.name) in candidates }
    }
}

/** Pantry items grouped by category in catalogue order, with uncategorised ingredients first. */
fun buildPantrySections(items: List<PantryItem>): List<PantrySection> {
    val byCategory = items.groupBy { it.ingredient.category }
    return (listOf(null) + IngredientCategory.entries).mapNotNull { category ->
        byCategory[category]?.sortedBy { it.ingredient.name.lowercase() }?.let { PantrySection(category, it) }
    }
}
