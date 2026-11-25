package org.example.berva.domain.model

import org.example.berva.webview.AiServices

enum class AiModelType(val service: AiService) {
    CHATGPT(AiServices.ChatGPT),
    DEEPSEEK(AiServices.DeepSeek),
    GEMINI(AiServices.Gemini)
}