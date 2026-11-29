package com.meal.domain.strings

/** Text for the Pantry screen, kept apart so [Strings] stays within the JVM's parameter limit. */
data class PantryStrings(
    val title: String,
    val tabItems: String,
    val tabSuggestions: String,
    val empty: String,
    val add: String,
    val addFieldLabel: String,
    val addHint: String,
    val alreadyInPantry: String,
    val save: (count: Int) -> String,
    val removeCd: (name: String) -> String,
    val suggestionsHint: String,
    val noSuggestions: String,
    val missing: (names: String) -> String,
    val haveEverything: String,
    val putAwayCd: String,
    val putAwayDone: (count: Int) -> String
)
