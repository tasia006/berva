package org.example.berva.core.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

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

@Composable
fun AppTheme(
    dimensions: Dimensions = Dimensions(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalDimensions provides dimensions
    ) {
        MaterialTheme(
            colorScheme = ClassicColorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
