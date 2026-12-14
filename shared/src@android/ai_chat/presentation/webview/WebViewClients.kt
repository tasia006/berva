package org.example.berva.ai_chat.presentation.webview

import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebChromeClient.FileChooserParams
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.platform.UriHandler
import androidx.core.net.toUri
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.example.berva.ai_chat.domain.model.AiServiceConfig


private const val TAG = "BERVA_LOG"

internal fun configureCookiesAndSettings() {
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
}

internal fun createCustomWebChromeClient(
    onOpenFileChooser: (ValueCallback<Array<Uri>>, FileChooserParams) -> Boolean
) = object : WebChromeClient() {
    override fun onShowFileChooser(
        webView: WebView,
        callback: ValueCallback<Array<Uri>>,
        params: FileChooserParams
    ): Boolean {return onOpenFileChooser(callback, params)
    }
}

internal fun WebView.createCustomWebViewClient(
    service: AiServiceConfig,
    isDebugMode: Boolean,
    uriHandler: UriHandler,
    onRenderGone: () -> Unit
): WebViewClient {
    //                inheriting from WebViewClient bc we are overriding some functions
    return object : WebViewClient() {
        internal var currentHost: String? = service.startUrl.toUri().host
        internal var clearHistoryAfterLoad = false

        //                  function to decide if we should open url in webview or external browser;
//                  called when there's an attempt to open new url in webview
        override fun shouldOverrideUrlLoading(
            view: WebView,
            request: WebResourceRequest
        ): Boolean {
//                        if request isn't for mainframe, processing in webview
//                        to avoid extra openings in uri handler
            if (!request.isForMainFrame) return false

//                      fetching request info
            val uri = request.url
            val scheme = uri.scheme
            val host = uri.host

            val fromHost = currentHost

//                      getting allowed domains
            val (isAllowedInWebView, isAuthOver) = service.navigationPolicy.canOpenInWebView(fromHost, host)
            if (isDebugMode) {
                Log.d(
                    TAG,
                    "[NAV] moved actually from $fromHost to $host"
                )
            }

            if (isAuthOver) clearHistoryAfterLoad = true

            if (isAllowedInWebView) {
                currentHost = host
                return false
            }

            if (scheme == "http" || scheme == "https") {
                try {
                    uriHandler.openUri(uri.toString())
                } catch (e: Exception) {
                    Log.w(TAG, "[NAV] Cannot open URI: $uri", e)
                }
            }
            return true
        }

        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
            val host = url?.toUri()?.host
            if (isDebugMode) Log.d(TAG, "[NAV] committed: $host (tracked: $currentHost)")
            currentHost = host
        }

        override fun onPageFinished(view: WebView, url: String?) {
            if (clearHistoryAfterLoad) {
                clearHistoryAfterLoad = false
                view.clearHistory()
            }
        }

        //        overriding function which is called when webview render process gets killed
        override fun onRenderProcessGone(
            view: WebView,
//            parameter is passed by system
            detail: RenderProcessGoneDetail
        ): Boolean {
            runCatching {
                (view.parent as? ViewGroup)?.removeView(view)
                view.destroy()
            }
//    calling iur own passed lambda
            onRenderGone()
//    if we return false app will close the whole app;
//    by returning true we ensure system we handled it
            return true
        }
    }
}

internal fun WebView.setupBridgeAndScripts(
    service: AiServiceConfig,
    script: String,
    isDebugMode: Boolean,
    onMessage: (String) -> Unit
) {
    runCatching {
        //              checking whether message listener is supported
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
    //                    creating a message listener
            WebViewCompat.addWebMessageListener(
    //                        passing webView instance, name of the bridge object in JS, allowed domains
                this, "WebViewBridge", service.bridgeOrigins

    //                        ---------------------------------------------------------------
    //                      the lambda below is actually the last parameter to pass to WebViewCompat.addWebMessageListener;
    //                      it is called every time JS sends a message to the bridge
    //                      according to the contract it is the "WebMessageListener listener".
    //                      since WebMessageListener interface only has one method, SAM (single abstract method) conversion is used
    //                        ---------------------------------------------------------------
            ) { _, message, _, isMainFrame, _ ->
    //                        if message is from main frame and there's data in the message we pass it to currentOnMessage
                if (isMainFrame) message.data?.let(onMessage)
            }
        }

        if (script.isNotEmpty() &&
            WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)
        ) {
    //                    addDocumentStartJavaScript injects js script before any other
            WebViewCompat.addDocumentStartJavaScript(
    //                        passing current webview
                this,
    //                        passing debug flag and interception + calculators script
                "window.__BERVA_DEBUG__ = $isDebugMode;\n$script",
    //                        allowed domains to inject script into
                service.bridgeOrigins
            )
        }
    }.onFailure { error ->
        Log.e(TAG, "[WEBVIEW] Failed to setup WebView bridge or scripts", error)
    }
}