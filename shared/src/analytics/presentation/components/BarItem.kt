package org.example.berva.analytics.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import org.example.berva.analytics.model.BarModel
import org.example.berva.core.domain.model.WaterLimits
import org.example.berva.core.presentation.theme.AppAnimation
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.core.util.formatVolume

@Composable
fun BarItem(
    barModel: BarModel,
    barWidth: Dp = LocalDimensions.current.chart.barWidthDefault,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current

    val goal = if (barModel.maxVal > 0) barModel.maxVal else WaterLimits.DEFAULT_LITERS
    val ratio = (barModel.value / goal).toFloat().coerceIn(0.04f, 1.0f)

    val activeColor = when {
        barModel.isHighlighted -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    var target by rememberSaveable { mutableFloatStateOf(0f) }

    LaunchedEffect(ratio) {
        target = ratio
    }

    val animatedRatio by animateFloatAsState(
        targetValue = target,
        animationSpec = AppAnimation.DiagramProgress
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .widthIn(min = barWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = dimensions.spacing.extraSmall,
            alignment = Alignment.Bottom
        )
    ) {
        Text(
            text = formatVolume(barModel.value),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .width(barWidth),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(animatedRatio)
                    .clip(RoundedCornerShape(dimensions.cornerRadius.small))
                    .background(activeColor)
            )
        }

        Text(
            text = barModel.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}