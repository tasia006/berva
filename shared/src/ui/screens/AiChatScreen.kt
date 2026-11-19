package org.example.berva.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.berva.domain.model.AiModelType
import org.example.berva.ui.components.webview.NativeWebView

@Composable
fun AiChatScreen(
    modelType: AiModelType,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        NativeWebView(
            url = modelType.url,
            onBackClick = onBackClick,
            modifier = Modifier.fillMaxSize()
        )
    }
}