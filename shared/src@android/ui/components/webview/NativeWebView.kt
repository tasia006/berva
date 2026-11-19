package org.example.berva.ui.components.webview

import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun NativeWebView(
    url: String,
    onBackClick: () -> Unit,
    modifier: Modifier
) {
//    declaring a link to our webview
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onBackClick()
        }
    }

    key(url) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    //                setting webview's size
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        userAgentString = userAgentString.replace("; wv", "")
                    }
                    //                keeps navigation inside the webview and gives starting point
                    webViewClient = WebViewClient()
                    //                default url to load when webview starts
                    loadUrl(url)
                    //                setting a link to the created webview in variable created before
                    webViewRef = this
                }
            },
            onRelease = { webView ->
                if (webViewRef === webView) webViewRef = null
                webView.stopLoading()
                webView.destroy()
            },
            modifier = modifier
        )
    }
}