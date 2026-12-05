package org.example.berva.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.example.berva.analytics.presentation.state.AnalyticsIntent
import org.example.berva.analytics.presentation.state.AnalyticsState
import org.example.berva.core.di.AppContainer
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.nextDay
import org.example.berva.core.util.TimestampUtils.previousDay
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.TimestampUtils.timestampToString

class AnalyticsViewModel(
    private val analyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel( ){

    private val selectedDateTimestamp: MutableStateFlow<Long> = MutableStateFlow(startOfDay())
    val uiState: StateFlow<AnalyticsState> = combine(
        selectedDateTimestamp,
        analyticsRepository.getEarliestWaterRecordTimestamp()
    ){  selectedDate, earliestRecordDate ->
        val todayTimestamp = startOfDay()
        val minDateTimestamp = earliestRecordDate?.let { startOfDay(it) } ?: todayTimestamp
        AnalyticsState.Success(
            currentDate = selectedDate,
            dateToDisplay = timestampToString(selectedDate),
            isToday = selectedDate == todayTimestamp,
            isNextDateAvailable = selectedDate < todayTimestamp,
            isPreviousDateAvailable = selectedDate > minDateTimestamp,
            minDateTimestamp = minDateTimestamp
        )
//        stateIn converts Flow created by "combine" to StetFlow which is valid for composable elements
    }.stateIn(
//        scope definition is required for asynchronous tasks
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