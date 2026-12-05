package org.example.berva.analytics.presentation.state

sealed interface AnalyticsState {
    data class Success (
        val currentDate: Long,
        val dateToDisplay: String,
        val isToday: Boolean,
        val isNextDateAvailable: Boolean,
        val minDateTimestamp: Long,
        val isPreviousDateAvailable: Boolean) : AnalyticsState
    data object Loading : AnalyticsState
}