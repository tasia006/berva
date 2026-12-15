package org.example.berva.ai_chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.berva.ai_chat.domain.model.AiService
import org.example.berva.ai_chat.presentation.state.AiChatIntent
import org.example.berva.ai_chat.presentation.state.AiChatState
import org.example.berva.ai_chat.presentation.webview.NativeWebView
import org.example.berva.core.presentation.components.ErrorDialog
import org.example.berva.core.presentation.components.ScreenLoadingIndicator

@Composable
fun AiChatScreen(
    modelType: AiService,
    viewModel: AiChatViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
//    collectAsStateWithLifecycle allows to subscribe on a StateFlow
//    and pauses the subscription when ui runs background.
//    after ui is on unpauses the subscription
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        when (val state = uiState) {

            is AiChatState.Loading -> { ScreenLoadingIndicator() }

            is AiChatState.Success -> {
//          when the key changes compose deletes old instance of NativeWebView (calling onRelease from AndroidView)
//          and creates a new instance
                key(modelType) {
                    NativeWebView(
                        service = modelType.service,
                        onBackClick = onBackClick,
                        onMessageReceived = { json ->
                            viewModel.onIntent(AiChatIntent.MessageReceived(json))
                        },
                        script = state.script,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            is AiChatState.Error -> {
                var showDialog by rememberSaveable { mutableStateOf(true) }
                if (showDialog) {
                    ErrorDialog(
                        message = state.message,
                        onDismiss = { showDialog = false }
                    )
                }
            }
        }
    }
}