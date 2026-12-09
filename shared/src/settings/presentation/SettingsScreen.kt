package org.example.berva.settings.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.berva.core.presentation.components.DropDown
import org.example.berva.core.presentation.components.SettingItem
import org.example.berva.core.presentation.theme.AppTheme
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.settings.presentation.components.SettingTitle
import org.example.berva.settings.presentation.state.SettingsIntent
import org.example.berva.settings.presentation.state.SettingsState

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit
) {
    val dimensions = LocalDimensions.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.padding.large, vertical = dimensions.padding.medium)
    ) {
        SettingTitle("Appearance")

        SettingItem(
            title = "App Theme",
            trailingContent = {
                DropDown(
                    selectedOption = state.currentTheme,
                    options = AppTheme.entries,
                    optionToText = { theme ->
                        when (theme) {
                            AppTheme.CLASSIC -> "Classic"
                            AppTheme.PINK -> "Pink"
                        }
                    },
                    onOptionSelected = { theme ->
                        onIntent(SettingsIntent.SelectTheme(theme))
                    }
                )
            }
        )
    }
}