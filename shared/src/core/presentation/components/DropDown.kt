package org.example.berva.core.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.berva.core.presentation.theme.AppAnimation
import org.example.berva.core.presentation.theme.LocalDimensions
import org.example.berva.resources.Res
import org.example.berva.resources.ic_arrow_left
import org.jetbrains.compose.resources.painterResource

@Composable
fun <T> DropDown(
    selectedOption: T,
    options: List<T>,
    optionToText: @Composable (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier.width(LocalDimensions.current.dropdown.width),
    shape: Shape = RoundedCornerShape(LocalDimensions.current.cornerRadius.large),
    collapsedElevation: Dp = LocalDimensions.current.elevation
) {
    val dimensions = LocalDimensions.current
    var expanded by remember { mutableStateOf(false) }

    val availableOptions = remember(options, selectedOption) {
        options.filter { it != selectedOption }
    }

    val elevation by animateDpAsState(
        targetValue = if (expanded) dimensions.elevation else collapsedElevation,
        animationSpec = AppAnimation.DropDownElevation
    )

    Surface(
        modifier = modifier.appShadow(
            shape = shape,
            elevation = elevation
        ),
        shape = shape,
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            DropDownRow(
                text = optionToText(selectedOption),
                onClick = { expanded = !expanded },
                trailing = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_left),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .size(dimensions.iconSizing.extraSmall)
                            .graphicsLayer { rotationZ = if (expanded) 90f else -90f }
                    )
                }
            )

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = AppAnimation.DropDownExpand) + fadeIn(animationSpec = AppAnimation.DropDownFade),
                exit = shrinkVertically(animationSpec = AppAnimation.DropDownExpand) + fadeOut(animationSpec = AppAnimation.DropDownFade)
            ) {
                Column {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = dimensions.padding.small),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = dimensions.alpha.divider)
                    )

                    availableOptions.forEach { option ->
                        DropDownRow(
                            text = optionToText(option),
                            onClick = {
                                onOptionSelected(option)
                                expanded = false
                            },
                            trailing = {
                                Spacer(modifier = Modifier.size(dimensions.iconSizing.extraSmall))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DropDownRow(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit
) {
    val dimensions = LocalDimensions.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensions.list.itemHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = dimensions.padding.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensions.spacing.extraSmall)
        )
        trailing()
    }
}