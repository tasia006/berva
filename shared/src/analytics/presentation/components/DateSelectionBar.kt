package org.example.berva.analytics.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.resources.Res
import org.example.berva.resources.ic_arrow_left
import org.jetbrains.compose.resources.painterResource

@Composable
fun DateSelectionBar (
    formattedDate: String,
    onPreviousDayClick: () -> Unit,
    onNextDayClick: () -> Unit,
    onDateClick: () -> Unit,
    isNextDayEnabled: Boolean = true,
    isPreviousDayEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(
            onClick = onPreviousDayClick,
            enabled = isPreviousDayEnabled) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_left),
                contentDescription = "previous day",
                tint = if (isPreviousDayEnabled) MaterialTheme.colorScheme.onBackground else
                    MaterialTheme.colorScheme.onBackground.copy(alpha = dimensions.alpha.disabled),
            )
        }

        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = dimensions.spacing.large)
                .clip(RoundedCornerShape(dimensions.cornerRadius.medium))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDateClick
                )
                .padding(horizontal = dimensions.padding.small, vertical = dimensions.padding.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small)
        ) {
            Text(
                text = formattedDate,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        IconButton(
            onClick = onNextDayClick,
            enabled = isNextDayEnabled
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_left),
                contentDescription = "next day",
                tint = if (isNextDayEnabled) MaterialTheme.colorScheme.onBackground else
                    MaterialTheme.colorScheme.onBackground.copy(alpha = dimensions.alpha.disabled),
                modifier = Modifier.graphicsLayer { scaleX = -1f }
            )
        }
    }
}