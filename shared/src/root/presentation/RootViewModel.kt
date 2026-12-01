package org.example.berva.root.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.example.berva.root.presentation.state.RootIntent
import org.example.berva.root.presentation.state.RootState

class RootViewModel() : ViewModel() {
//    NavigationTab.Home is default
    private val _uiState = MutableStateFlow(RootState())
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
}