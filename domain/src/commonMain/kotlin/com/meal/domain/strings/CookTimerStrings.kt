package com.meal.domain.strings

/** Text for cooking-step timers, kept apart so [Strings] stays within the JVM's parameter limit. */
data class CookTimerStrings(
    val startCd: (duration: String) -> String,
    val stepLabel: (step: Int, duration: String) -> String,
    val title: String,
    val pauseCd: String,
    val resumeCd: String,
    val cancelCd: String,
    val paused: String,
    val done: String,
    val dismiss: String,
    val channelName: String,
    val doneChannelName: String,
    val runningTitle: (count: Int) -> String,
    val doneTitle: String
)
