package org.example.berva.analytics.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import org.example.berva.analytics.model.BarModel
import org.example.berva.core.presentation.components.GridBackground
import org.example.berva.core.presentation.theme.LocalDimensions

@Composable
fun BarChart(
    modifier: Modifier = Modifier,
    title: String? = null,
    bars: List<BarModel>,
    barWidth: Dp,
    horizontalArrangement: Arrangement.Horizontal? = null,
    emptyOverlayMessage: String? = null
) {
    val dimensions = LocalDimensions.current

    BoxWithConstraints(
        modifier = modifier
    ) {
        val minItemWidth = barWidth + dimensions.spacing.small
        val fitsOnScreen = (minItemWidth * bars.size) <= (maxWidth - dimensions.padding.large * 2)

        val arrangement = horizontalArrangement
            ?: if (fitsOnScreen) Arrangement.SpaceEvenly
            else Arrangement.spacedBy(dimensions.spacing.medium, Alignment.Start)

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(dimensions.cornerRadius.large),
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensions.padding.medium,
                                end = dimensions.padding.medium,
                                top = dimensions.padding.medium,
                                bottom = dimensions.padding.small
                            )
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    GridBackground(modifier = Modifier.fillMaxSize())

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(rememberScrollState())
                            .padding(
                                horizontal = dimensions.padding.large,
                                vertical = dimensions.padding.small
                            ),
                        horizontalArrangement = arrangement,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        bars.forEach { barModel ->
                            key(barModel.label) {
                                BarItem(
                                    barModel = barModel,
                                    barWidth = barWidth,
                                    modifier = if (fitsOnScreen && horizontalArrangement == null) Modifier.weight(
                                        1f
                                    ) else Modifier.width(minItemWidth)
                                )
                            }
                        }
                    }

                    if (emptyOverlayMessage != null) {
                        Text(
                            text = emptyOverlayMessage,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = dimensions.padding.medium)
                        )
                    }
                }
            }
        }
    }
}