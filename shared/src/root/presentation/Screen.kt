package org.example.berva.root.presentation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object MainTabs : Screen

    @Serializable
    data class AiChat(val modelName: String) : Screen
}

sealed interface TabScreen {
    @Serializable
    data object Home : TabScreen

    @Serializable
    data object Analytics : TabScreen

    @Serializable
    data object Settings : TabScreen
}
