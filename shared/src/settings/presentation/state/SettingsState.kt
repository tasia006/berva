package org.example.berva.settings.presentation.state

import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.VolumeUnit

sealed interface SettingsState {
    data object Loading : SettingsState

    data class Success(
        val waterLimitText: String,
        val selectedUnit: VolumeUnit = VolumeUnit.LITERS,
        val currentLanguage: AppLanguage = AppLanguage.ENGLISH
    ) : SettingsState
}
