package org.example.berva.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import org.example.berva.analytics.model.BarModel
import org.example.berva.analytics.presentation.state.AnalyticsIntent
import org.example.berva.analytics.presentation.state.AnalyticsState
import org.example.berva.analytics.presentation.state.DailyChartState
import org.example.berva.analytics.presentation.state.DateBarState
import org.example.berva.analytics.presentation.state.WeeklyChartState
import org.example.berva.core.di.AppContainer
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.currentDayOfWeekIndex
import org.example.berva.core.util.TimestampUtils.endOfDay
import org.example.berva.core.util.TimestampUtils.endOfWeek
import org.example.berva.core.util.TimestampUtils.isCurrentWeek
import org.example.berva.core.util.TimestampUtils.isToday
import org.example.berva.core.util.TimestampUtils.nextDay
import org.example.berva.core.util.TimestampUtils.previousDay
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.TimestampUtils.startOfWeek
import org.example.berva.core.util.TimestampUtils.timestampToString
import org.example.berva.core.util.VolumeFormatter

class AnalyticsViewModel(
    private val analyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel( ){

    private val selectedDateTimestamp: MutableStateFlow<Long> = MutableStateFlow(startOfDay())
    @OptIn(ExperimentalCoroutinesApi::class)
//  .flatMapLatest allows to immediately cancel previous objects transformation (if it's not over yet)
//    and start a new one
    val uiState: StateFlow<AnalyticsState> = selectedDateTimestamp.flatMapLatest { selectedDate ->
        val dayStart = startOfDay(selectedDate)
        val dayEnd = endOfDay(selectedDate)
        val weekStart = startOfWeek(selectedDate)
        val weekEnd = endOfWeek(selectedDate)

        combine(
            analyticsRepository.getEarliestWaterRecordTimestamp(),
            analyticsRepository.getWaterSumPerModelForPeriod(dayStart, dayEnd),
            analyticsRepository.getWaterGoalForDay(dayEnd),
            analyticsRepository.getWeeklyWaterSumPerDay(weekStart, weekEnd)
        ) { earliestRecordDate, modelWaterMap, activeGoal, weeklyWaterMap  ->
            AnalyticsState.Success(
                dateBarState = buildDateBarState(selectedDate, earliestRecordDate),
                dailyChartState = buildDailyChartState(modelWaterMap, selectedDate),
                weeklyChartState = buildWeeklyChartState(weeklyWaterMap, selectedDate),
                activeGoalLiters = activeGoal ?: 2.0
            )
        }
//        stateIn converts Flow created by "flatMapLatest" to StetFlow which is valid for composable elements
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsState.Loading
    )

    fun onIntent(intent: AnalyticsIntent) {
        when (intent) {
            is AnalyticsIntent.SelectNextDate -> {
                selectedDateTimestamp.value = nextDay(selectedDateTimestamp.value)
            }
            is AnalyticsIntent.SelectPreviousDate -> {
                selectedDateTimestamp.value = previousDay(selectedDateTimestamp.value)
            }
            is AnalyticsIntent.SelectDate -> {
                selectedDateTimestamp.value = startOfDay(intent.dateTimestamp)
            }
        }
    }

    private fun Map<String, Double>.toDailyBarModels(): List<BarModel> {
//        (values of the map)
        if (values.sum() == 0.0) return emptyList()
        return map { (modelName, volume) ->
            BarModel(
                value = volume,
                displayValue = VolumeFormatter.formatVolume(volume),
                label = modelName
            )
        }
    }

    private fun Map<Long, Double>.toWeeklyBarModels(selectedDate: Long): List<BarModel> {
        val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
        val isCurrentWeek = isCurrentWeek(selectedDate)
        val todayDayIndex = currentDayOfWeekIndex()

        return daysOfWeek.mapIndexed { index, dayLabel ->
            val volume = this[index.toLong()] ?: 0.0
            val isToday = isCurrentWeek && (index == todayDayIndex)
            BarModel(
                value = volume,
                displayValue = VolumeFormatter.formatVolume(volume),
                label = dayLabel,
                isHighlighted = isToday
            )
        }
    }

    private fun buildDateBarState(
        selectedDate: Long,
        earliestRecordDate: Long?
    ): DateBarState {
        val todayTimestamp = startOfDay()
        val minDateTimestamp = earliestRecordDate?.let { startOfDay(it) } ?: todayTimestamp
        return DateBarState(
            currentDate = selectedDate,
            formattedDate = timestampToString(selectedDate),
            minDateTimestamp = minDateTimestamp,
            isNextAvailable = selectedDate < todayTimestamp,
            isPreviousAvailable = selectedDate > minDateTimestamp
        )
    }

    private fun buildDailyChartState(
        modelWaterMap: Map<String, Double>,
        selectedDate: Long
    ): DailyChartState {
        val totalWater = modelWaterMap.values.sum()
        return DailyChartState(
            bars = modelWaterMap.toDailyBarModels(),
            overlayMessage = buildOverlayMessage(totalWater, isToday(selectedDate))
        )
    }

    private fun buildWeeklyChartState(
        weeklyWaterMap: Map<Long, Double>,
        selectedDate: Long
    ): WeeklyChartState {
        return WeeklyChartState(
            bars = weeklyWaterMap.toWeeklyBarModels(selectedDate)
        )
    }

    private fun buildOverlayMessage(totalWater: Double, isToday: Boolean): String? {
        if (totalWater > 0.0) return null
        return if (isToday) "no water was spent on ai today!!\ngood job ;)"
        else "no water was spent on ai that day!!\ngood job ;)"
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                AnalyticsViewModel(
                    analyticsRepository = container.consumptionAnalyticsRepository
                )
            }
        }
    }

}