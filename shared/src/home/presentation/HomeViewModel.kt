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
import org.example.berva.core.util.TimestampUtils.endOfDay
import org.example.berva.core.util.TimestampUtils.now
import org.example.berva.core.util.TimestampUtils.startOfDay
import org.example.berva.core.util.VolumeFormatter.formatVolume
import org.example.berva.home.presentation.state.HomeState
import kotlin.math.round

class HomeViewModel (
    private val analyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel() {

    val now = now()
    val todayStart = startOfDay(now)
    val todayEnd = endOfDay(now)

    val uiState: StateFlow<HomeState> = combine(
        analyticsRepository.getWaterSumForPeriod(todayStart, todayEnd),
        analyticsRepository.getWaterGoalForDay(todayEnd)
    ) { consumedVolume, goalVolume ->

        if (consumedVolume == null || goalVolume == null){
            HomeState.Loading
        } else {
            val percentage = if (goalVolume > 0.0) {
                ((consumedVolume / goalVolume) * 100)
            } else 0.0
            HomeState.Success(
                displayWaterVolume = formatVolume(consumedVolume),

                displayPercentage = if (percentage < 10.0) (round(percentage * 10.0) / 10.0)
                                    else (round(percentage)),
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