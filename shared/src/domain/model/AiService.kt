package org.example.berva.domain.model

import org.example.berva.webview.NavigationPolicy

data class AiService(
    val id: String,
    val startUrl: String,
    val scriptPath: String,
    val serviceHosts: Set<String>,
    val nativeAuthHosts: Set<String>,
    val externalAuthHosts: Set<String>
) {
    val navigationPolicy = NavigationPolicy(serviceHosts, nativeAuthHosts, externalAuthHosts)

    val bridgeOrigins: Set<String> = serviceHosts.mapTo(mutableSetOf()) { host ->
        "https://${host.removePrefix("*.")}"
    }
}