package org.example.berva.settings.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import org.example.berva.core.presentation.theme.LocalDimensions

@Composable
fun SettingTitle(title: String, modifier: Modifier = Modifier) {
    val dimensions = LocalDimensions.current
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = dimensions.padding.large, bottom = dimensions.padding.small),
    )
}