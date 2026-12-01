package org.example.berva.ai_chat.presentation.webview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readValue
import org.example.berva.ai_chat.domain.model.AiServiceConfig
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration

private const val TAG = "BERVA_LOG"

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun NativeWebView(
    service: AiServiceConfig,
    onBackClick: () -> Unit,
    onMessageReceived: (String) -> Unit,
    script: String,
    modifier: Modifier,
) {
    val webView = remember {
        val configuration = WKWebViewConfiguration()
        WKWebView(frame = CGRectZero.readValue(), configuration = configuration)
    }

    UIKitView(
        factory = {
            val nsUrl = NSURL.URLWithString(service.startUrl)
            if (nsUrl != null) {
                webView.loadRequest(NSURLRequest.requestWithURL(nsUrl))
            }
            webView
        },
        modifier = modifier
    )
}
