package org.example.berva

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.berva.ui.screens.RootScreen
import org.example.berva.ui.theme.AppTheme
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    AppTheme {
        RootScreen()

    }
}
