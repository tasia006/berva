package org.example.berva.core.domain.model

import org.example.berva.ai_chat.domain.model.AiModel
import org.example.berva.ai_chat.domain.model.AuthProviders

enum class AiModelType(val service: AiModel) {
    CHATGPT(
        AiModel(
            id = "chatgpt",
            startUrl = "https://chatgpt.com",
            scriptPath = "files/chatgpt.bundle.js",
            serviceHosts = setOf("chatgpt.com", "openai.com"),
            nativeAuthHosts = setOf("auth.openai.com", "auth0.openai.com"),
            externalAuthHosts = AuthProviders.Google + AuthProviders.Apple + AuthProviders.Microsoft
        )
    ),
    DEEPSEEK(
        AiModel(
            id = "deepseek",
            startUrl = "https://chat.deepseek.com",
            scriptPath = "files/deepseek.bundle.js",
            serviceHosts = setOf("chat.deepseek.com", "deepseek.com"),
            nativeAuthHosts = emptySet(),
            externalAuthHosts = AuthProviders.Google + AuthProviders.Apple
        )
    ),
    GEMINI(
        AiModel(
            id = "gemini",
            startUrl = "https://gemini.google.com",
            scriptPath = "files/gemini.bundle.js",
            serviceHosts = setOf("gemini.google.com"),
            nativeAuthHosts = emptySet(),
            externalAuthHosts = AuthProviders.Google + AuthProviders.Microsoft
        )
    )
}