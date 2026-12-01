package org.example.berva.ai_chat.presentation.webview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.berva.ai_chat.domain.model.AiServiceConfig

@Composable
expect fun NativeWebView(
    service: AiServiceConfig,
    onBackClick: () -> Unit,
    onMessageReceived: (String) -> Unit,
    script: String,
    modifier: Modifier = Modifier
)