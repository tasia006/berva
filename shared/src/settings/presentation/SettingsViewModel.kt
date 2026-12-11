package org.example.berva.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.example.berva.settings.domain.repository.UserPreferencesRepository
import org.example.berva.settings.presentation.state.SettingsIntent
import org.example.berva.settings.presentation.state.SettingsState

class SettingsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsState(
//            currentTheme = userPreferencesRepository.getTheme(),
            currentLanguage = userPreferencesRepository.getLanguage()
        )
    )
    val uiState: StateFlow<SettingsState> = _uiState.asStateFlow()

    init {
//        userPreferencesRepository.themeFlow
//            .onEach { theme ->
//                _uiState.update { it.copy(currentTheme = theme) }
//            }
//            .launchIn(viewModelScope)

        userPreferencesRepository.languageFlow
            .onEach { language ->
                _uiState.update { it.copy(currentLanguage = language) }
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
//            is SettingsIntent.SelectTheme -> {
//                userPreferencesRepository.saveTheme(intent.theme)
//            }
            is SettingsIntent.SelectLanguage -> {
                userPreferencesRepository.saveLanguage(intent.language)
            }
        }
    }
}