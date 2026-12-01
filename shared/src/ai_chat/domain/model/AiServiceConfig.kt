package org.example.berva.ai_chat.domain.model

import org.example.berva.ai_chat.domain.policy.WebNavigationPolicy

data class AiServiceConfig(
    val id: String,
    val startUrl: String,
    val scriptPath: String,
    val serviceHosts: Set<String>,
    val nativeAuthHosts: Set<String>,
    val externalAuthHosts: Set<String>
) {
    val navigationPolicy = WebNavigationPolicy(serviceHosts, nativeAuthHosts, externalAuthHosts)

    val bridgeOrigins: Set<String> = serviceHosts.mapTo(mutableSetOf()) { host ->
        "https://${host.removePrefix("*.")}"
    }
}