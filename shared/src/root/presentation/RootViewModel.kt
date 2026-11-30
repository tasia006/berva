package org.example.berva.root.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.example.berva.core.domain.model.AiModelType

class RootViewModel : ViewModel() {
//    NavigationTab.Home is default
    private val _selectedTab: MutableStateFlow<NavigationTab> = MutableStateFlow(NavigationTab.Home)
    val selectedTab: StateFlow<NavigationTab> = _selectedTab.asStateFlow()

    private val _activeAiModel = MutableStateFlow<AiModelType?>(null)
    val activeAiModel: StateFlow<AiModelType?> = _activeAiModel.asStateFlow()

    fun onTabSelected(tab: NavigationTab) {
        _selectedTab.value = tab
    }

    fun onModelSelected(model: AiModelType) {
        _activeAiModel.value = model
    }

    fun onChatClosed() {
        _activeAiModel.value = null
        _selectedTab.value = NavigationTab.Home
    }
}