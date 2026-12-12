package org.example.berva.home.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.berva.core.presentation.theme.AppAnimation
import org.example.berva.core.presentation.theme.LocalDimensions

private val DefaultIndicatorSize = 200.dp
private val DefaultStrokeWidth = 30.dp

@Composable
fun AnimatedVolumeProgressBar(
    percentage: Double,
    modifier: Modifier = Modifier,
    indicatorSize: Dp = DefaultIndicatorSize,
    strokeWidth: Dp = DefaultStrokeWidth,
    isStarted: Boolean = true
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = LocalDimensions.current.alpha.track)
    val progressColor = MaterialTheme.colorScheme.primary

    var target by rememberSaveable { mutableFloatStateOf(0f) }

    LaunchedEffect(percentage) {
        target = if (isStarted) (percentage / 100.0).toFloat() else 0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = AppAnimation.DiagramProgress
    )

    val currentSweepAngle = animatedProgress * 360f
    val dynamicFontSize = (indicatorSize.value * 0.25f).sp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(indicatorSize)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()
            val inset = strokeWidthPx / 2

            val arcSize = Size(
                width = size.width - strokeWidthPx,
                height = size.height - strokeWidthPx
            )
            val topLeft = Offset(x = inset, y = inset)

            drawArc(
                color = backgroundColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx)
            )

//            back ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx)
            )

//            front ring
            if (currentSweepAngle > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = currentSweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }
        }

        val animatedValue = animatedProgress * 100.0
        val formattedText = if (percentage < 10.0) {
            val rounded = (animatedValue * 10).toInt() / 10.0
            "$rounded%"
        } else {
            "${animatedValue.toInt()}%"
        }
        Text(
            text = formattedText,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = dynamicFontSize
            )
        )
    }
}