package org.example.berva.ai_chat.domain.policy
class WebNavigationPolicy(
    private val serviceHosts: Set<String>,
    private val nativeAuthHosts: Set<String>,
    private val externalAuthHosts: Set<String>,
) {
    fun canOpenInWebView(fromHost: String?, toHost: String?): Pair<Boolean, Boolean> {

        val isFromAuth = fromHost in nativeAuthHosts || fromHost in externalAuthHosts

        val isToService = toHost in serviceHosts
        val isToNativeAuth = toHost in nativeAuthHosts
        val isToExternalAuth = toHost in externalAuthHosts

        val isAuthOver = isFromAuth && isToService

        val isAllowed = isToService || isToNativeAuth || isToExternalAuth

        return isAllowed to isAuthOver
    }
}