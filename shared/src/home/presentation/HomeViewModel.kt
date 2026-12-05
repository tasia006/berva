package org.example.berva.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.example.berva.core.di.AppContainer
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.home.presentation.state.HomeState
import kotlin.math.round

class HomeViewModel (
    private val analyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel() {

    val now = startOfDay()

    val uiState: StateFlow<HomeState> = combine(
        analyticsRepository.getWaterSumForDay(now),
        analyticsRepository.getWaterGoalForToday()
    ) { consumedVolume, goalVolume ->

        if (consumedVolume == null || goalVolume == null){
            HomeState.Loading
        } else {
            val percentage = if (goalVolume > 0.0) {
                ((consumedVolume / goalVolume) * 100)
            } else 0.0
            HomeState.Success(
                displayVolumeUnit = if (consumedVolume < 0.1) "mL" else "L",

                displayPercentage = if (percentage < 10.0) (round(percentage * 10.0) / 10.0)
                                    else (round(percentage)),

                displayVolume = if (consumedVolume < 0.1) (round(consumedVolume * 1000.0 * 10.0) / 10.0) else (round(consumedVolume * 100.0) / 100.0)
            )
        }

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeState.Loading
        )

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                HomeViewModel(
                    analyticsRepository = container.consumptionAnalyticsRepository
                )
            }
        }
    }
}