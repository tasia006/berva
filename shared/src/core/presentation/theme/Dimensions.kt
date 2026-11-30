package org.example.berva.core.presentation.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class Dimensions(

    val spacingExtraSmall: Dp = 4.dp,
    val spacingSmall: Dp = 8.dp,
    val spacingMedium: Dp = 16.dp,
    val spacingLarge: Dp = 24.dp,
    val spacingExtraLarge: Dp = 32.dp,
    val spacingHuge: Dp = 48.dp,

    val paddingSmall: Dp = 8.dp,
    val paddingMedium: Dp = 16.dp,
    val paddingLarge: Dp = 24.dp,

    val iconSizeSmall: Dp = 20.dp,
    val iconSizeMedium: Dp = 24.dp,
    val iconSizeLarge: Dp = 32.dp,

    val cornerRadiusSmall: Dp = 8.dp,
    val cornerRadiusMedium: Dp = 16.dp,
    val cornerRadiusLarge: Dp = 24.dp,
    val cornerRadiusExtraLarge: Dp = 32.dp,

    val elevation: Dp = 8.dp,

    val bottomNavHeight: Dp = 48.dp,

    val bottomNavTabWidth: Dp = 68.dp,
    val bottomNavBottomPadding: Dp = 32.dp,
    val bottomNavClearance: Dp = bottomNavHeight + bottomNavBottomPadding + paddingMedium
)

val LocalDimensions = staticCompositionLocalOf { Dimensions() }