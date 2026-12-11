package org.example.berva.settings.presentation.state

import org.example.berva.core.domain.model.AppLanguage

data class SettingsState(
    val currentLanguage: AppLanguage = AppLanguage.ENGLISH
)
