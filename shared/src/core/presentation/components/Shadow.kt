package org.example.berva.core.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import org.example.berva.core.presentation.theme.LocalDimensions

@Composable
fun Modifier.appShadow(
    shape: Shape,
    elevation: Dp = LocalDimensions.current.elevation
): Modifier {
    return this.shadow(
        elevation = elevation,
        shape = shape,
        spotColor = MaterialTheme.colorScheme.scrim,
        ambientColor = MaterialTheme.colorScheme.scrim
    )
}