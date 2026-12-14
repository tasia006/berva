package org.example.berva.root.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.example.berva.core.domain.repository.UserPreferencesRepository
import org.example.berva.root.presentation.state.RootState

class RootViewModel(
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        RootState(
            currentTheme = userPreferencesRepository.getTheme(),
            currentLanguage = userPreferencesRepository.getLanguage()
        )
    )
    val uiState: StateFlow<RootState> = _uiState.asStateFlow()

    init {
        userPreferencesRepository.themeFlow
            .onEach { theme ->
                _uiState.update { it.copy(currentTheme = theme) }
            }
            .launchIn(viewModelScope)

        userPreferencesRepository.languageFlow
            .onEach { language ->
                _uiState.update { it.copy(currentLanguage = language) }
            }
            .launchIn(viewModelScope)
    }
}
