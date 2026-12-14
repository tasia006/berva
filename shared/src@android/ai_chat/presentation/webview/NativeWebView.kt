package org.example.berva.ai_chat.presentation.webview

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.ValueCallback
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import org.example.berva.ai_chat.domain.model.AiServiceConfig
import org.example.berva.core.domain.config.isDebug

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

//    keeps the path to the photo user is about to take while choosing to upload
//    a picture from camera
    var cameraPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var isCameraShot by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            fileCallback?.onReceiveValue(null)
            fileCallback = null
        }
    }

//    "rememberLauncherForActivityResult" registers and remembers launcher for external activity
    val filePicker = rememberLauncherForActivityResult(
//        a contract, which specifies data types launcher receives and returns
//        ( this one accepts Intent object, returns ActivityResult into lambda)
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
//        capturing values from original variables
        val cameraUri = cameraPhotoUri?.toUri()
        val wasCaptureOnly = isCameraShot
        val callback = fileCallback

//        resetting original variables to null
        cameraPhotoUri = null
        isCameraShot = false
        fileCallback = null

//        calling resolveUploadUris to extract array of uris user chose
        val uris = callback?.let { resolveUploadUris(context, result, cameraUri, wasCaptureOnly) }

//        if temp camera photo file was created, but NOT selected by user (picked file from storage or canceled), delete the unused file
        if (cameraUri != null && uris?.contains(cameraUri) != true) {
            runCatching { context.contentResolver.delete(cameraUri, null, null) }
        }
//        pass fetched items into valueCallback (which expects files to be passed)
        callback?.onReceiveValue(uris)
    }

    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onBackClick()
        }
    }

    var crashCount by remember(service) { mutableIntStateOf(0) }

    key(service, crashCount) {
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
                        if (crashCount < 3) {
                            crashCount++
                            Log.w(TAG, "[WEBVIEW] webview render process gone! recreating WebView (attempt $crashCount)...")
                        } else {
                            Log.e(TAG, "[WEBVIEW] webview render process crashed too many times ($crashCount). stopping retries.")
                        }
                    }

                    webChromeClient = createCustomWebChromeClient(
//                        "callback" is a chromium object used to deliver picked URIs back to the browser engine
//                        "params" is a chromium variable containing all the <input> attributes
//                              (acceptable file formats, isCaptureEnabled, one/multiple files allowed etc)
                        onOpenFileChooser = { callback, params ->
                            fileCallback?.onReceiveValue(null)
                            fileCallback = callback

                            val types = params.acceptTypes.toMimeTypes()
                            val wantsPhotoFromCamera = types.isEmpty() || types.any { it == "*/*" || it.startsWith("image/") }

                            val cameraIntentAndUri = if (wantsPhotoFromCamera) {
                                runCatching { createCameraIntent(context) }
                                    .onFailure { Log.w(TAG, "[FILE] camera intent unavailable", it) }
                                    .getOrNull()
                            } else null
                            val captureOnly = params.isCaptureEnabled && cameraIntentAndUri != null

//                          overriding picker intent with correct file types
                            val overriddenPickerIntent = buildPickerIntent(params, types)
                            if (isDebugMode) Log.d(TAG, "[FILE] overriddenPickerIntent action=${overriddenPickerIntent.action} type=${overriddenPickerIntent.type} mimes=${overriddenPickerIntent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)?.joinToString()}")
                            val intent = when {
                                cameraIntentAndUri == null -> overriddenPickerIntent
                                captureOnly -> cameraIntentAndUri.first
                                else -> Intent.createChooser(overriddenPickerIntent, null)
                                    .putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntentAndUri.first))
                            }
//                          saving uri so that filePicker launcher knows where to look for the photo
                            cameraPhotoUri = cameraIntentAndUri?.second?.toString()
//                            saving the flag that we took a photo on camera, not just picked from storage
                            isCameraShot = captureOnly
                            try {
//                                launching intent
                                filePicker.launch(intent)
//                                returning the signal to webview that we are handling file selection
                                true
                            } catch (e: Exception) {
                                cameraIntentAndUri?.second?.let { runCatching { context.contentResolver.delete(it, null, null) } }
                                cameraPhotoUri = null
                                isCameraShot = false
                                fileCallback = null
                                callback.onReceiveValue(null)
                                true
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
                fileCallback?.onReceiveValue(null)
                fileCallback = null
                if (webViewRef === webView) webViewRef = null
                runCatching {
                    webView.stopLoading()
                    webView.webChromeClient = null
                    webView.webViewClient = android.webkit.WebViewClient()
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView.removeAllViews()
                    webView.destroy()
                }
            },
            modifier = modifier
        )
    }
}
