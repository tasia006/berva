package org.example.berva.root.presentation.state

import androidx.compose.runtime.Immutable
import org.example.berva.core.domain.model.AiService
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.AppTheme
import org.example.berva.root.presentation.NavigationTab

@Immutable
data class RootState (
    val selectedTab: NavigationTab = NavigationTab.Home,
    val selectedModel: AiService? = null,
    val currentTheme: AppTheme = AppTheme.CLASSIC,
    val currentLanguage: AppLanguage = AppLanguage.ENGLISH
)
