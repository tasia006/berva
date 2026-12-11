package org.example.berva

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.core.domain.model.setAppLocale
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.RootScreen
import org.example.berva.root.presentation.RootViewModel
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    val rootViewModel: RootViewModel = koinViewModel()
    val rootState by rootViewModel.uiState.collectAsStateWithLifecycle()

    setAppLocale(rootState.currentLanguage.code)

//    AppTheme(themeMode = rootState.currentTheme) {
    AppTheme {
        RootScreen(
            viewModel = rootViewModel
        )
    }
}