package org.example.berva.core.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import org.example.berva.core.domain.model.AppTheme

private val ClassicColorScheme = lightColorScheme(
    primary = Blumine,
    onPrimary = EvergreenPearl,
    secondary = Blumine,
    background = EvergreenPearl,
    onBackground = Blumine,
    surfaceVariant = Cimarron,
    onSurfaceVariant = Blumine,
    surfaceContainer = EvergreenPearl,
    surfaceContainerHigh = EvergreenPearl,
    surface = EvergreenPearl,
    onSurface = Blumine,
    scrim = Tsunami
)

//private val PinkColorScheme = lightColorScheme(
//    primary = PaleVioletRed,
//    onPrimary = EvergreenPearl,
//    secondary = PaleVioletRed,
//    background = EvergreenPearl,
//    onBackground = PaleVioletRed,
//    surfaceVariant = PastelTurquoise,
//    onSurfaceVariant = PaleVioletRed,
//    surfaceContainer = EvergreenPearl,
//    surfaceContainerHigh = EvergreenPearl,
//    surface = EvergreenPearl,
//    onSurface = PaleVioletRed,
//    scrim = PinkTsunami
//)

@Composable
fun AppTheme(
    themeMode: AppTheme = AppTheme.PINK,
    dimensions: Dimensions = Dimensions(),
    content: @Composable () -> Unit
) {
//    val colors = when (themeMode) {
//        AppTheme.CLASSIC -> ClassicColorScheme
//        AppTheme.PINK -> PinkColorScheme
//    }

    val colors = ClassicColorScheme

    CompositionLocalProvider(
        LocalDimensions provides dimensions
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = AppTypography,
            content = content,
            )
    }
}