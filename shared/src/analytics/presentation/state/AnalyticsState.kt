package org.example.berva.analytics.presentation.state

import androidx.compose.runtime.Immutable
import org.example.berva.analytics.model.BarModel


@Immutable
sealed interface AnalyticsState {

    @Immutable
    data class Success(
        val dateBarState: DateBarState,
        val dailyChartState: DailyChartState,
        val weeklyChartState: WeeklyChartState,
        val activeGoalLiters: Double = 2.0
    ) : AnalyticsState

    data object Loading : AnalyticsState
}

@Immutable
data class DateBarState(
    val currentDate: Long,
    val formattedDate: String,
    val minDateTimestamp: Long,
    val isNextAvailable: Boolean,
    val isPreviousAvailable: Boolean
)

@Immutable
data class DailyChartState(
    val bars: List<BarModel> = emptyList(),
    val overlayMessage: String? = null
)

@Immutable
data class WeeklyChartState(
    val bars: List<BarModel> = emptyList()
)