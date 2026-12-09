package org.example.berva.root.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.example.berva.core.di.AppContainer
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.state.RootIntent
import org.example.berva.root.presentation.state.RootState
import org.example.berva.settings.domain.repository.UserPreferencesRepository

class RootViewModel(
    private val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {
//    NavigationTab.Home is default
    private val _uiState = MutableStateFlow(RootState(currentTheme = userPreferencesRepository?.getTheme() ?: AppTheme.CLASSIC))
    val uiState: StateFlow<RootState> = _uiState.asStateFlow()
    fun onIntent(intent: RootIntent) {
        when (intent) {
            is RootIntent.SelectTab -> {
//               updates rootstate by copying its previous state
//               initializing it with new values being passed
                _uiState.update { it.copy(selectedTab = intent.tab) }
            }

            is RootIntent.SelectModel -> {
                _uiState.update { it.copy(selectedModel = intent.model) }
            }

            is RootIntent.SelectTheme -> {
                _uiState.update { it.copy(currentTheme = intent.theme) }
                userPreferencesRepository?.saveTheme(intent.theme)
            }

//            doesn't require "is" since CloseChat is data object
            RootIntent.CloseChat -> {
                _uiState.update {
                    it.copy(
                        selectedModel = null,
                        selectedTab = NavigationTab.Home
                    )
                }
            }
        }
    }
    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                RootViewModel(container.userPreferencesRepository)
            }
        }
    }
}