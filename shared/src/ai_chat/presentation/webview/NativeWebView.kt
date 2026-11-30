package org.example.berva.ai_chat.presentation.webview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.berva.ai_chat.domain.model.AiModel

@Composable
expect fun NativeWebView(
    service: AiModel,
    onBackClick: () -> Unit,
    onMessageReceived: (String) -> Unit,
    script: String,
    modifier: Modifier = Modifier
)