package org.example.berva.settings.presentation.state

import org.example.berva.core.domain.model.AppLanguage

data class SettingsState(
//    val currentTheme: AppTheme = AppTheme.CLASSIC,
    val currentLanguage: AppLanguage = AppLanguage.ENGLISH
)