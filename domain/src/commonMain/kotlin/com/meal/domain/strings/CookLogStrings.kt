package com.meal.domain.strings

import kotlinx.datetime.LocalDate

/** Text for recording when a recipe was cooked, kept apart so [Strings] stays within the JVM's parameter limit. */
data class CookLogStrings(
    val title: String,
    val markAsCooked: String,
    val addDialogTitle: String,
    val editDialogTitle: String,
    val cookedOn: String,
    val rating: String,
    val rateCd: (stars: Int) -> String,
    val clearRating: String,
    val note: String,
    val noteHint: String,
    val date: (LocalDate) -> String,
    val lastCooked: (date: String) -> String,
    val timesCooked: (count: Int) -> String,
    val averageRating: (rating: String) -> String,
    val latestNote: String,
    val showHistory: String,
    val hideHistory: String,
    val editCd: String,
    val deleteCd: String,
    val deleteTitle: String,
    val deleteBody: (date: String) -> String,
    val delete: String
)
