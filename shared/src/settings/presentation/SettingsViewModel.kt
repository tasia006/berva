package org.example.berva.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.berva.core.domain.model.VolumeUnit
import org.example.berva.core.domain.repository.ConsumptionAnalyticsRepository
import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.core.util.TimestampUtils
import org.example.berva.core.util.TimestampUtils.now
import org.example.berva.core.util.VolumeFormatter
import org.example.berva.settings.presentation.state.SettingsIntent
import org.example.berva.settings.presentation.state.SettingsState

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val consumptionAnalyticsRepository: ConsumptionAnalyticsRepository
) : ViewModel() {

    private val todayEnd = TimestampUtils.endOfDay()
    private val _selectedUnit = MutableStateFlow(VolumeUnit.LITERS)

    val uiState: StateFlow<SettingsState> = combine(
        userPreferencesRepository.languageFlow,
        consumptionAnalyticsRepository.getWaterGoalForDay(todayEnd),
        _selectedUnit
    ) { language, waterLimit, unit ->
        val textValue = if (unit == VolumeUnit.MILLILITERS) {
            (waterLimit * 1000).toInt().toString()
        } else {
            waterLimit.toString()
        }

        SettingsState.Success(
            waterLimitText = textValue,
            selectedUnit = unit,
            currentLanguage = language
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsState.Loading
    )

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectLanguage -> {
                userPreferencesRepository.saveLanguage(intent.language)
            }

            is SettingsIntent.SelectVolumeUnit -> {
                _selectedUnit.value = intent.unit
            }

            is SettingsIntent.EnterWaterVolume -> {
                val rawNumber = intent.volume.replace(',', '.').toDoubleOrNull() ?: return
                val liters = if (intent.unit == VolumeUnit.MILLILITERS) rawNumber / 1000.0 else rawNumber

                if (liters in VolumeFormatter.MIN_WATER_LIMIT_LITERS..VolumeFormatter.MAX_WATER_LIMIT_LITERS) {
                    runCatching {
                        viewModelScope.launch {
                            consumptionAnalyticsRepository.setWaterGoal(
                                goalLiters = liters,
                                currentTimestamp = now()
                            )
                        }
                    }.onFailure { error ->
                        if (error is CancellationException) throw error
                        println("[AiChatViewModel] Failed to save AI output: ${error.message}")
                    }
                }
            }
        }
    }
}