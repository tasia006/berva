package org.example.berva.ai_chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.berva.ai_chat.data.repository.ScriptRepositoryImpl
import org.example.berva.ai_chat.presentation.state.AiChatIntent
import org.example.berva.ai_chat.presentation.state.AiChatState
import org.example.berva.ai_chat.presentation.webview.NativeWebView
import org.example.berva.core.domain.model.AiService

@Composable
fun AiChatScreen(
    modelType: AiService,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
//    if there's a viewmodel in memory viewModel() pulls it,
//    if not - creates a new one using instructions in curly braces
//    key allows to have one viewmodel per model
    viewModel: AiChatViewModel = viewModel(key = modelType.name) {

            AiChatViewModel(
                service = modelType.service,
                scriptRepository = ScriptRepositoryImpl()
            )
    }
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

            is AiChatState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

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
                onBackClick()
            }
        }
    }
}