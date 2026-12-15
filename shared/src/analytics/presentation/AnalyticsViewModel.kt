package org.example.berva.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DayOfWeek
import org.example.berva.analytics.model.BarModel
import org.example.berva.analytics.presentation.state.AnalyticsIntent
import org.example.berva.analytics.presentation.state.AnalyticsState
import org.example.berva.analytics.presentation.state.DailyChartState
import org.example.berva.analytics.presentation.state.DateBarState
import org.example.berva.analytics.presentation.state.WeeklyChartState
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.core.util.TimestampUtils.currentDayOfWeekIndex
import org.example.berva.core.util.TimestampUtils.endOfDay
import org.example.berva.core.util.TimestampUtils.endOfWeek
import org.example.berva.core.util.TimestampUtils.isCurrentWeek
import org.example.berva.core.util.TimestampUtils.isToday
import org.example.berva.core.util.TimestampUtils.nextDay
import org.example.berva.core.util.TimestampUtils.previousDay
import org.example.berva.core.util.TimestampUtils.shortDayOfWeekNames
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.TimestampUtils.startOfWeek
import org.example.berva.resources.Res
import org.example.berva.resources.analytics_daily_chart_title
import org.example.berva.resources.analytics_daily_chart_title_today
import org.example.berva.resources.analytics_no_water_that_day
import org.example.berva.resources.analytics_no_water_today
import org.example.berva.resources.analytics_no_water_weekly
import org.jetbrains.compose.resources.StringResource

class AnalyticsViewModel(
    private val analyticsRepository: ConsumptionAnalyticsRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val selectedDateTimestamp: MutableStateFlow<Long> = MutableStateFlow(startOfDay())

    private val earliestRecordFlow: StateFlow<Long?> = analyticsRepository
        .getEarliestWaterRecordTimestamp()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AnalyticsState> = selectedDateTimestamp.flatMapLatest { selectedDate ->
        val dayStart = startOfDay(selectedDate)
        val dayEnd = endOfDay(selectedDate)
        val weekStart = startOfWeek(selectedDate)
        val weekEnd = endOfWeek(selectedDate)

        combine(
            earliestRecordFlow,
            analyticsRepository.getWaterSumPerModelForPeriod(dayStart, dayEnd),
            analyticsRepository.getWaterGoalForDay(dayEnd),
            analyticsRepository.getWeeklyWaterSumPerDay(weekStart, weekEnd),
            userPreferencesRepository.languageFlow
        ) { earliestRecordDate, modelWaterMap, activeGoal, weeklyWaterMap, language ->
            AnalyticsState.Success(
                dateBarState = buildDateBarState(selectedDate, earliestRecordDate),
                dailyChartState = buildDailyChartState(modelWaterMap, selectedDate, activeGoal),
                weeklyChartState = buildWeeklyChartState(weeklyWaterMap, selectedDate, activeGoal, language),
                activeGoalLiters = activeGoal,
                language = language
            ) as AnalyticsState
        }
    }.catch { throwable ->
        emit(AnalyticsState.Error(throwable.message ?: "Unknown error occurred"))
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

    private fun Map<String, Double>.toDailyBarModels(goal: Double): List<BarModel> {
        if (values.sum() == 0.0) return emptyList()
        return map { (modelName, volume) ->
            BarModel(
                value = volume,
                maxVal = goal,
                label = modelName
            )
        }
    }

    private fun Map<DayOfWeek, Double>.toWeeklyBarModels(
        selectedDate: Long,
        goal: Double,
        language: AppLanguage
    ): List<BarModel> {
        if (values.sum() == 0.0) return emptyList()

        val daysOfWeek = shortDayOfWeekNames(language)
        val isCurrentWeek = isCurrentWeek(selectedDate)
        val todayDayIndex = currentDayOfWeekIndex()

        return daysOfWeek.mapIndexed { index, dayLabel ->
            val volume = this[DayOfWeek.entries[index]] ?: 0.0
            val isToday = isCurrentWeek && (index == todayDayIndex)
            BarModel(
                value = volume,
                maxVal = goal,
                label = dayLabel,
                isHighlighted = isToday,
                id = "day_$index"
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
            minDateTimestamp = minDateTimestamp,
            isNextAvailable = selectedDate < todayTimestamp,
            isPreviousAvailable = selectedDate > minDateTimestamp
        )
    }

    private fun buildDailyChartState(
        modelWaterMap: Map<String, Double>,
        selectedDate: Long,
        goal: Double
    ): DailyChartState {
        val totalWater = modelWaterMap.values.sum()
        val isTodayDate = isToday(selectedDate)
        val titleRes = if (isTodayDate) Res.string.analytics_daily_chart_title_today
                       else Res.string.analytics_daily_chart_title

        return DailyChartState(
            titleRes = titleRes,
            bars = modelWaterMap.toDailyBarModels(goal),
            overlayMessageRes = buildOverlayMessage(totalWater, isTodayDate)
        )
    }

    private fun buildWeeklyChartState(
        weeklyWaterMap: Map< DayOfWeek, Double >,
        selectedDate: Long,
        goal: Double,
        language: AppLanguage
    ): WeeklyChartState {
        val totalWeeklyWater = weeklyWaterMap.values.sum()
        val overlayMessageRes = if (totalWeeklyWater == 0.0) Res.string.analytics_no_water_weekly else null

        return WeeklyChartState(
            bars = weeklyWaterMap.toWeeklyBarModels(selectedDate, goal, language),
            overlayMessageRes = overlayMessageRes
        )
    }

    private fun buildOverlayMessage(totalWater: Double, isToday: Boolean): StringResource? {
        if (totalWater > 0.0) return null
        return if (isToday) Res.string.analytics_no_water_today
        else Res.string.analytics_no_water_that_day
    }

}