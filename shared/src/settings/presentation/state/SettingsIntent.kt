package org.example.berva.settings.presentation.state

import org.example.berva.core.domain.model.AppLanguage

sealed interface SettingsIntent {
//    data class SelectTheme(val theme: AppTheme) : SettingsIntent
    data class SelectLanguage(val language: AppLanguage) : SettingsIntent
}