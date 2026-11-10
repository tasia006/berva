package org.example.berva.domain.model

enum class AiModelType(val id: String, val url: String) {
    DEEPSEEK("deepseek", "https://chat.deepseek.com"),
    CHATGPT("chatgpt", "https://chatgpt.com"),
    GEMINI("gemini", "https://gemini.com")
}