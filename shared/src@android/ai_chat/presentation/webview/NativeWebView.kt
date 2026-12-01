package org.example.berva.ai_chat.presentation.webview

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.example.berva.ai_chat.domain.model.AiServiceConfig
import org.example.berva.core.domain.config.isDebug
import java.io.File

private const val TAG = "BERVA_LOG"


@Composable
actual fun NativeWebView(
    service: AiServiceConfig,
    onBackClick: () -> Unit,
    onMessageReceived: (String) -> Unit,
    script: String,
    modifier: Modifier
) {
//    reads current Android Context from CompositionLocal
    val context = LocalContext.current

//    remembers isDebug(context) between recompositions and only changes
//    the variable when context changes
    val isDebugMode = remember(context) { isDebug(context) }

//    instance of Compose abstraction for opening external URI
    val uriHandler = LocalUriHandler.current

    //    declaring a link to our webview
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

//    in case different onMessageReceived was passed during recomposition, currentOnMessage updates correctly
//    mainly we use it here because of having to refer to currentOnMessage in webview factory
    val currentOnMessage by rememberUpdatedState(onMessageReceived)

//    when user taps on "add file" webview creates valueCallback;
//    we save a link to it to later pass the array of files' URIs it expects
    var fileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    var cameraUriString by rememberSaveable { mutableStateOf<String?>(null) }
    val cameraUri = cameraUriString?.toUri()

//    an object represents filepicker open/close processor;
//    in order to open native apps android uses Activity Result API.
//    rememberLauncherForActivityResult function registers processor in Jetpack Compose and passes it back to val filePicker
    val filePicker = rememberLauncherForActivityResult(
//        passing universal contract; it doesn't create intent itself, just accepts the existing one (in our case the one made by webchromeclient)
//        and returns raw result (resultCode (RESULT_OK/RESULT_CANCELLED) + data)
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
//        webchromeclient method already knows how to parse result correctly
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
//            filters only "content://" schema just in case
            ?.filter { it.scheme == "content" }
//            converting to array bc that's what method expects
            ?.toTypedArray()
            ?: cameraUri?.takeIf { result.resultCode == Activity.RESULT_OK }?.let { arrayOf(it) }

        if (uris?.contains(cameraUri) != true) {
            cameraUri?.let { uri ->
                runCatching { context.contentResolver.delete(uri, null, null) }
            }
        }
        cameraUriString = null
//        passing uris we just fetched to the processor through the link we created before
        fileCallback?.onReceiveValue(uris)
//        setting filecallback to null to avoid data leaks
        fileCallback = null
    }

    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onBackClick()
        }
    }

    var renderGeneration by remember(service) { mutableStateOf(0) }
    var crashCount by remember(service) { mutableStateOf(0) }

    key(service, renderGeneration) {
//    standard way to create any view on Android
        AndroidView(
            //        necessary (function-)parameter which takes context as a parameter and produces the view
            factory = { context ->
                WebView.setWebContentsDebuggingEnabled(isDebugMode)
                //            creating WebView specifically
                WebView(context).apply {
                    //                setting webview's size
                    layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)

                    //              allows access to webview system cookie manager
                    configureCookiesAndSettings()

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        userAgentString = userAgentString.replace("; wv", "")
                    }

                    setupBridgeAndScripts(service, script, isDebugMode) { currentOnMessage(it) }

                    webViewClient = createCustomWebViewClient(service, isDebugMode, uriHandler)
                    {
                        crashCount++
                        if (crashCount <= 3) {
                            Log.w(TAG, "[WEBVIEW] webview render process gone! recreating WebView (attempt $crashCount)...")
                            renderGeneration++
                        } else {
                            Log.e(TAG, "[WEBVIEW] webview render process crashed too many times (>$crashCount). stopping retries.")
                        }
                    }

                    webChromeClient = createCustomWebChromeClient(
                        onOpenFileChooser = { callback, params ->
                            fileCallback?.onReceiveValue(null)
                            fileCallback = callback
                            try {
                                val (camera, uri) = createCameraIntent(context)
                                cameraUriString = uri.toString()
                                filePicker.launch(
                                    if (params.isCaptureEnabled) camera
                                    else Intent.createChooser(params.createIntent(), null)
                                        .putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(camera))
                                )
                                true
                            } catch (e: Exception) {
                                fileCallback = null
                                false
                            }
                        }
                    )

                    //                default url to load when webview starts
                    loadUrl(service.startUrl)
                    //                setting a link to the created webview in variable created before
                    webViewRef = this
                }
            },
            //        cleaning up resources
            onRelease = { webView ->
                //            checking if webViewRef is still pointing at the closing webview
                if (webViewRef === webView) webViewRef = null
                //            stoping currently loading page/resources
                webView.stopLoading()
                //            releases inner native webview resources
                webView.destroy()
            },
            modifier = modifier
        )
    }
}

private fun configureCookiesAndSettings() {
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
//    cookieManager.setAcceptThirdPartyCookies(this, true)
}

private fun createCustomWebChromeClient(
    onOpenFileChooser: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams) -> Boolean
) = object : WebChromeClient() {
        override fun onShowFileChooser(
            webView: WebView,
            callback: ValueCallback<Array<Uri>>,
            params: FileChooserParams
        ): Boolean {return onOpenFileChooser(callback, params)
            }
}

private fun WebView.createCustomWebViewClient(
    service: AiServiceConfig,
    isDebugMode: Boolean,
    uriHandler: UriHandler,
    onRenderGone: () -> Unit
): WebViewClient {
    //                inheriting from WebViewClient bc we are overriding some functions
    return object : WebViewClient() {
        private var currentHost: String? = service.startUrl.toUri().host
        private var clearHistoryAfterLoad = false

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

private fun WebView.setupBridgeAndScripts(
    service: AiServiceConfig,
    script: String,
    isDebugMode: Boolean,
    onMessage: (String) -> Unit
) {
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
}
private fun createCameraIntent(context: Context): Pair<Intent, Uri> {
    val file = File.createTempFile("IMG_", ".jpg", context.cacheDir)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
        putExtra(MediaStore.EXTRA_OUTPUT, uri)
        clipData = ClipData.newRawUri("", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }
    return intent to uri
}
