package org.example.berva.ui.components.webview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun NativeWebView(
    url: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
)