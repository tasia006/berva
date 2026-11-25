package org.example.berva.webview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.berva.domain.model.AiService

@Composable
expect fun NativeWebView(
    service: AiService,
    onBackClick: () -> Unit,
    onMessageReceived: (String) -> Unit,
    script: String,
    modifier: Modifier = Modifier
)