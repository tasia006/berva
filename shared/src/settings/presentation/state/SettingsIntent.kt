package org.example.berva.settings.presentation.state

import org.example.berva.core.presentation.theme.AppTheme

sealed interface SettingsIntent {
    data class SelectTheme(val theme: AppTheme) : SettingsIntent
}