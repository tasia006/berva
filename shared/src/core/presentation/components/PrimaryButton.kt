package org.example.berva.core.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.berva.core.presentation.theme.LocalDimensions


@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    icon: Painter? = null,
    iconTint: Color? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    width: Dp? = null,
    height: Dp = LocalDimensions.current.button.height,
    elevation: Dp = LocalDimensions.current.elevation
) {
    val dimensions = LocalDimensions.current
    val disabledAlpha = dimensions.alpha.disabled

    // if we have width passed we leave it, otherwise calculate from container size
    val sizeModifier = if (width != null) {
        modifier.width(width).height(height)
    } else {
        modifier.defaultMinSize(minHeight = height)
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = sizeModifier.appShadow(
            shape = RoundedCornerShape(dimensions.cornerRadius.large),
            elevation = if (enabled) elevation else 0.dp
        ),
        shape = RoundedCornerShape(dimensions.cornerRadius.large),
        colors = ButtonDefaults.buttonColors(

            containerColor = containerColor,
            contentColor = contentColor,

            disabledContainerColor = containerColor.copy(alpha = disabledAlpha),
            disabledContentColor = contentColor.copy(alpha = disabledAlpha)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = if (enabled) (iconTint ?: LocalContentColor.current) else contentColor.copy(alpha = disabledAlpha),
                    modifier = Modifier
                        .size(dimensions.iconSizing.large)
                        .align(Alignment.CenterStart)
                )
            }

//            val startEndPadding = if (icon != null) dimensions.iconSizing.medium + 8.dp else 0.dp
            val startEndPadding = if (icon != null) dimensions.iconSizing.medium else 0.dp
            Text(
                text = text,
                style = textStyle,
                modifier = Modifier
                    .align(Alignment.Center)
//                    that padding allows to avoid text and icon intersection
                    .padding(horizontal = startEndPadding)
            )
        }
    }
}