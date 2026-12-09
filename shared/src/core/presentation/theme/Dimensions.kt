package org.example.berva.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Dimensions(
    val spacing: SpacingDimensions = SpacingDimensions(),
    val padding: PaddingDimensions = PaddingDimensions(),
    val cornerRadius: CornerRadiusDimensions = CornerRadiusDimensions(),
    val chart: ChartDimensions = ChartDimensions(),
    val navBar: NavBarDimensions = NavBarDimensions(),
    val iconSizing: IconSizingDimensions = IconSizingDimensions(),
    val button: ButtonDimensions = ButtonDimensions(),
    val list: ListDimensions = ListDimensions(),
    val dropdown: DropdownDimensions = DropdownDimensions(),
    val progressBar: ProgressBarDimensions = ProgressBarDimensions(),
    val alpha: AlphaDimensions = AlphaDimensions(),
    val elevation: Dp = 8.dp,
    val maxContentWidth: Dp = 680.dp
)

@Immutable
data class ButtonDimensions(
    val height: Dp = 56.dp
)

@Immutable
data class ListDimensions(
    val itemHeight: Dp = 48.dp
)

@Immutable
data class DropdownDimensions(
    val width: Dp = 140.dp
)

@Immutable
data class ProgressBarDimensions(
    val indicatorSize: Dp = 200.dp,
    val strokeWidth: Dp = 30.dp
)

@Immutable
data class IconSizingDimensions(
    val extraSmall: Dp = 12.dp,
    val small: Dp = 20.dp,
    val medium: Dp = 24.dp,
    val large: Dp = 32.dp,
)

@Immutable
data class SpacingDimensions(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    val huge: Dp = 48.dp
)

@Immutable
data class PaddingDimensions(
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp
)

@Immutable
data class CornerRadiusDimensions(
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp
)

@Immutable
data class ChartDimensions(
    val minHeight: Dp = 180.dp,
    val maxHeight: Dp = 260.dp,
    val heightRatio: Float = 0.38f,
    val barWidthDefault: Dp = 56.dp,
    val barWidthCompact: Dp = 32.dp
)

@Immutable
data class NavBarDimensions(
    val height: Dp = 48.dp,
    val tabWidth: Dp = 68.dp,
    val bottomPadding: Dp = 32.dp,
    val clearance: Dp = height + bottomPadding + 16.dp
)


@Immutable
data class AlphaDimensions(
    val disabled: Float = 0.65f,
    val divider: Float = 0.12f,
    val track: Float = 0.5f,
    val indicator: Float = 0.7f
)

val LocalDimensions = staticCompositionLocalOf { Dimensions() }