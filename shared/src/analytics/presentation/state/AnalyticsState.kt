package org.example.berva.analytics.presentation.state

import androidx.compose.runtime.Immutable
import org.example.berva.analytics.model.BarModel
import org.example.berva.core.domain.model.AppLanguage
import org.jetbrains.compose.resources.StringResource

@Immutable
sealed interface AnalyticsState {

    @Immutable
    data class Success(
        val dateBarState: DateBarState,
        val dailyChartState: DailyChartState,
        val weeklyChartState: WeeklyChartState,
        val activeGoalLiters: Double,
        val language: AppLanguage
    ) : AnalyticsState

    data object Loading : AnalyticsState
    data class Error(val message: String) : AnalyticsState

}

@Immutable
data class DateBarState(
    val currentDate: Long,
    val minDateTimestamp: Long,
    val isNextAvailable: Boolean,
    val isPreviousAvailable: Boolean
)

@Immutable
data class DailyChartState(
    val titleRes: StringResource,
    val bars: List<BarModel> = emptyList(),
    val overlayMessageRes: StringResource? = null
)

@Immutable
data class WeeklyChartState(
    val bars: List<BarModel> = emptyList(),
    val overlayMessageRes: StringResource? = null,
)