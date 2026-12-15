package org.example.berva.root.presentation.state

import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.root.presentation.NavigationTab

sealed interface RootIntent {
    data class SelectTab(val tab: NavigationTab) : RootIntent
    data class SelectModel(val model: AiService) : RootIntent
    data object CloseChat: RootIntent
}