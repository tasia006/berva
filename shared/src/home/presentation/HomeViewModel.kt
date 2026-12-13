package org.example.berva.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.endOfDay
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.home.presentation.state.HomeState
import kotlin.math.round

class HomeViewModel (
    analyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeState> = combine(
        analyticsRepository.getWaterSumForPeriod(startOfDay(), endOfDay()),
        analyticsRepository.getWaterGoalForDay(endOfDay())
    ) { consumed, goal ->

        val consumedVolume = consumed ?: 0.0
        val percentage = if (goal > 0.0) (consumedVolume / goal) * 100.0 else 0.0

        HomeState.Success(
            consumedVolume = consumedVolume,
            displayPercentage = if (percentage < 10.0) (round(percentage * 10.0) / 10.0) else round(percentage)
        ) as HomeState
    }.catch <HomeState> { throwable ->
        emit(HomeState.Error(throwable.message ?: "Unknown error occurred"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeState.Loading
    )
}