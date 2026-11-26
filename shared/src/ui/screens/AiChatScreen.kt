package org.example.berva.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.berva.domain.model.AiModelType
import org.example.berva.viewmodel.AiChatViewModel
import org.example.berva.webview.NativeWebView

@Composable
fun AiChatScreen(
    modelType: AiModelType,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit,
//    if there's a viewmodel in memory viewModel() pulls it, if not - creates a new one
//    key allows to have one viewmodel per model
    viewModel: AiChatViewModel = viewModel(key = modelType.name) {
//        lambda "explaining" how to construct a AiChatViewModel
        AiChatViewModel(modelType.service)
    }
) {
    val script by viewModel.script.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        script?.let { js ->
//          when the key changes compose deletes old instance of ServiceWebView (calling onRelease from AndroidView)
//          and creates a new instance
            key(modelType) {
                NativeWebView(
                    service = modelType.service,
                    onBackClick = onBackClick,
                    onMessageReceived = viewModel::onMessageReceived,
                    script = js,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}