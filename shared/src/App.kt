package org.example.berva

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.berva.core.di.AppContainer
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.root.presentation.RootScreen
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App(container: AppContainer? = null) {
    AppTheme {
        RootScreen(container = container)

    }
}
