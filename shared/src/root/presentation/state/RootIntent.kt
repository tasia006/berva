package org.example.berva.root.presentation.state

import org.example.berva.core.domain.model.AiService
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.NavigationTab

sealed interface RootIntent {
    data class SelectTab(val tab: NavigationTab) : RootIntent
    data class SelectModel(val model: AiService) : RootIntent
    data object CloseChat: RootIntent
    data class SelectTheme(val theme: AppTheme) : RootIntent
}