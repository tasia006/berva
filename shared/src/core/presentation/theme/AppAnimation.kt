package org.example.berva.core.presentation.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

object AppAnimation {
    val DiagramProgress = tween<Float>(durationMillis = 1000, easing = FastOutSlowInEasing)
    val Navigation = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
    val BackgroundWave = tween<Float>(durationMillis = 3000, easing = LinearEasing)
    val DropDownExpand = tween<IntSize>(durationMillis = 200, easing = FastOutSlowInEasing)
    val DropDownFade = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
    val DropDownElevation = tween<Dp>(durationMillis = 200, easing = FastOutSlowInEasing)
    val WaveEnter = tween<Float>(durationMillis = 1000, easing = FastOutSlowInEasing)

    // Navigation Animations
    val TabSlide = tween<IntOffset>(durationMillis = 300, easing = FastOutSlowInEasing)
    val ChatModal = tween<IntOffset>(durationMillis = 400, easing = FastOutSlowInEasing)
}