package org.example.berva.settings.presentation

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import org.example.berva.core.domain.model.AppLanguage
import org.example.berva.core.domain.model.AppTheme
import org.example.berva.core.presentation.components.DropDown
import org.example.berva.core.presentation.components.ScreenLoadingIndicator
import org.example.berva.core.presentation.components.SettingItem
import org.example.berva.core.presentation.components.VolumeInputPill
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.isExpandedWidth
import org.example.berva.resources.Res
import org.example.berva.resources.settings_language_title
import org.example.berva.resources.settings_section_appearance
import org.example.berva.resources.settings_section_general
import org.example.berva.resources.settings_section_water_limit
import org.example.berva.resources.settings_theme_classic
import org.example.berva.resources.settings_theme_pink
import org.example.berva.resources.settings_theme_title
import org.example.berva.settings.presentation.components.SettingTitle
import org.example.berva.settings.presentation.state.SettingsIntent
import org.example.berva.settings.presentation.state.SettingsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current
    val focusManager = LocalFocusManager.current

    when (state) {
        is SettingsState.Loading -> {
            ScreenLoadingIndicator(modifier = modifier)
        }

        is SettingsState.Success -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { focusManager.clearFocus() })
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (isExpandedWidth) dimensions.spacing.huge else dimensions.padding.large,
                        vertical = dimensions.padding.medium
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = dimensions.maxContentWidth)
                ) {
                    SettingTitle(stringResource(Res.string.settings_section_general))

                    SettingItem(
                        title = stringResource(Res.string.settings_section_water_limit),
                        trailingContent = {
                            var volumeInput by remember(state.waterLimitText) {
                                mutableStateOf(state.waterLimitText)
                            }

                            VolumeInputPill(
                                inputText = volumeInput,
                                onValueEntered = { newText ->
                                    volumeInput = newText
                                },
                                onValueCommitted = { confirmedText ->
                                    onIntent(SettingsIntent.EnterWaterVolume(confirmedText, state.selectedUnit))
                                },
                                selectedUnit = state.selectedUnit,
                                onUnitSelected = { unit ->
                                    onIntent(SettingsIntent.SelectVolumeUnit(unit))
                                }
                            )
                        }
                    )

                    SettingTitle(stringResource(Res.string.settings_section_appearance))

                    SettingItem(
                        title = stringResource(Res.string.settings_theme_title),
                        trailingContent = {
                            DropDown(
                                selectedOption = state.currentTheme,
                                options = AppTheme.entries,
                                optionToText = { theme ->
                                    when (theme) {
                                        AppTheme.CLASSIC -> stringResource(Res.string.settings_theme_classic)
                                        AppTheme.PINK -> stringResource(Res.string.settings_theme_pink)
                                    }
                                },
                                onOptionSelected = { theme ->
                                    onIntent(SettingsIntent.SelectTheme(theme))
                                }
                            )
                        }
                    )

                    SettingItem(
                        title = stringResource(Res.string.settings_language_title),
                        trailingContent = {
                            DropDown(
                                selectedOption = state.currentLanguage,
                                options = AppLanguage.entries,
                                optionToText = { it.displayName },
                                onOptionSelected = { language ->
                                    onIntent(SettingsIntent.SelectLanguage(language))
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}
