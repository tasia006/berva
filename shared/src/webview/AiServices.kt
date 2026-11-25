package org.example.berva.webview

import org.example.berva.domain.model.AiService

object AiServices {
    val ChatGPT = AiService(
        id = "chatgpt",
        startUrl = "https://chatgpt.com",
        scriptPath = "files/chatgpt.bundle.js",
        serviceHosts = setOf("chatgpt.com", "openai.com"),
        nativeAuthHosts = setOf(
            "auth.openai.com",
            "auth0.openai.com"
        ),
        externalAuthHosts = AuthProviders.Google + AuthProviders.Apple + AuthProviders.Microsoft
    )

    val DeepSeek = AiService(
        id = "deepseek",
        startUrl = "https://chat.deepseek.com",
        scriptPath = "files/deepseek.bundle.js",
        serviceHosts = setOf("chat.deepseek.com", "deepseek.com"),
        nativeAuthHosts = setOf(
            "auth.openai.com",
            "auth0.openai.com"
        ),
        externalAuthHosts = AuthProviders.Google
    )

    val Gemini = AiService(
        id = "gemini",
        startUrl = "https://gemini.google.com",
        scriptPath = "files/gemini.bundle.js",
        serviceHosts = setOf("gemini.google.com"),
        nativeAuthHosts = setOf(
            "auth.openai.com",
            "auth0.openai.com"
        ),
        externalAuthHosts = AuthProviders.Google + AuthProviders.Microsoft
    )
}