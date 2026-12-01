package org.example.berva.ai_chat.presentation.state

sealed interface AiChatIntent {
    data class MessageReceived(val json: String) : AiChatIntent
}