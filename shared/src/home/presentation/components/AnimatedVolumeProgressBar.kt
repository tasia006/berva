package org.example.berva.home.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnimatedVolumeProgressBar(
    percentage: Double,
    modifier: Modifier = Modifier,
    indicatorSize: Dp = 200.dp,
    strokeWidth: Dp = 30.dp,
    isStarted: Boolean = true
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val progressColor = MaterialTheme.colorScheme.primary

    val targetProgress = if (isStarted) (percentage / 100.0).coerceIn(0.0, 1.0).toFloat() else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        )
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