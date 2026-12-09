package org.example.berva.settings.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.settings.presentation.state.SettingsIntent
import org.example.berva.settings.presentation.state.SettingsState

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsState(currentTheme = AppTheme.CLASSIC))
    val uiState: StateFlow<SettingsState> = _uiState.asStateFlow()

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectTheme -> {
                _uiState.value = _uiState.value.copy(currentTheme = intent.theme)
            }
        }
    }
}