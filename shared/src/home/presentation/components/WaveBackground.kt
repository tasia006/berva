package org.example.berva.home.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WaveBackground(
    modifier: Modifier = Modifier.fillMaxSize(),
    isVisible: Boolean = true,
    isEntered: Boolean = true
) {
    val waveColor = MaterialTheme.colorScheme.surfaceVariant

    val infiniteTransition = rememberInfiniteTransition()
    val phaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val targetYFactor = if (isVisible && isEntered) 0.52f else 1.05f
    val animatedYFactorState = animateFloatAsState(
        targetValue = targetYFactor,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
    )

    val wavePath = remember { Path() }

    Canvas(modifier = modifier) {

        val phase = phaseState.value
        val animatedYFactor = animatedYFactorState.value

        val width = size.width
        val height = size.height

        val currentWaveHeight = height * animatedYFactor
        val amplitude = 20.dp.toPx()
        val frequency = 1.6f

        wavePath.reset()
        wavePath.moveTo(0f, currentWaveHeight)

        val step = 10f
        var x = 0f
        while (x <= width) {
            val relativeX = x / width
            val y = currentWaveHeight + amplitude * sin(relativeX * frequency * 2 * PI + phase).toFloat()
            wavePath.lineTo(x, y)
            x += step
        }

        wavePath.lineTo(width, height)
        wavePath.lineTo(0f, height)
        wavePath.close()

        drawPath(
            path = wavePath,
            color = waveColor
        )
    }
}