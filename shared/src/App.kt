package org.example.berva

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.core.domain.model.setAppLocale
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.AppNavHost
import org.example.berva.root.presentation.RootViewModel
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.koin.compose.viewmodel.koinViewModel

@Composable
@DevelopmentEntryPoint
fun App() {
    val rootViewModel: RootViewModel = koinViewModel()
    val rootState by rootViewModel.uiState.collectAsStateWithLifecycle()

    remember(rootState.currentLanguage) {
        setAppLocale(rootState.currentLanguage.code)
    }

    AppTheme(themeMode = rootState.currentTheme) {
        AppNavHost()
    }
}
