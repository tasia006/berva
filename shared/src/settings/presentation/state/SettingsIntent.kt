package org.example.berva.settings.presentation.state

import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.VolumeUnit

sealed interface SettingsIntent {
    data class SelectLanguage(val language: AppLanguage) : SettingsIntent
    data class EnterWaterVolume(val volume: String, val unit: VolumeUnit) : SettingsIntent
    data class SelectVolumeUnit(val unit: VolumeUnit) : SettingsIntent
}