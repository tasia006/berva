package org.example.berva.ai_chat.presentation.state

import androidx.compose.runtime.Immutable

@Immutable
sealed interface AiChatState {
    data object Loading : AiChatState
    @Immutable
    data class Success(val script: String) : AiChatState
    @Immutable
    data class Error(val message: String) : AiChatState
}