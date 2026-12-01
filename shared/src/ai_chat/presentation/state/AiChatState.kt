package org.example.berva.ai_chat.presentation.state

sealed interface AiChatState {
    data object Loading : AiChatState
    data class Success(val script: String) : AiChatState
    data class Error(val message: String) : AiChatState
}