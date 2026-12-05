package org.example.berva.analytics.presentation.state

sealed interface AnalyticsIntent {
    data object SelectPreviousDate : AnalyticsIntent
    data object SelectNextDate : AnalyticsIntent
    data class SelectDate(val dateTimestamp: Long) : AnalyticsIntent
}