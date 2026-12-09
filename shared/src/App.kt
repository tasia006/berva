package org.example.berva

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.berva.core.di.AppContainer
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.RootScreen
import org.example.berva.root.presentation.RootViewModel
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App(container: AppContainer? = null) {
    val rootViewModel: RootViewModel = if (container != null) {
        viewModel(factory = RootViewModel.factory(container))
    } else {
        viewModel { RootViewModel() }
    }
    val rootState by rootViewModel.uiState.collectAsStateWithLifecycle()

    AppTheme(themeMode = rootState.currentTheme) {

        RootScreen(
            container = container,
            viewModel = rootViewModel
        )
    }
}
