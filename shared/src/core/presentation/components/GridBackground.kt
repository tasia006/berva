package org.example.berva.core.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.berva.core.presentation.theme.LocalDimensions

@Composable
fun GridBackground(
    modifier: Modifier = Modifier,
    cellSize: Dp = 18.dp,
    lineColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = LocalDimensions.current.alpha.divider)
) {
    Canvas(modifier = modifier) {
        val cellSizePx = cellSize.toPx()
        val strokePx = 1.dp.toPx()

        val startX = (size.width % cellSizePx) / 2f
        val startY = (size.height % cellSizePx) / 2f

        var x = startX
        while (x < size.width) {
            if (x > 0f) drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokePx)
            x += cellSizePx
        }

        var y = startY
        while (y < size.height) {
            if (y > 0f) drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokePx)
            y += cellSizePx
        }
    }
}