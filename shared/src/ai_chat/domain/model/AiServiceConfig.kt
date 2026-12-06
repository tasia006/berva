package org.example.berva.ai_chat.domain.model

import androidx.compose.runtime.Immutable
import org.example.berva.ai_chat.domain.policy.WebNavigationPolicy

@Immutable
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