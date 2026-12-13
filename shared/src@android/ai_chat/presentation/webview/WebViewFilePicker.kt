package org.example.berva.ai_chat.presentation.webview

import android.app.Activity
import android.content.ClipData
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import android.webkit.WebChromeClient
import androidx.activity.result.ActivityResult
import androidx.core.content.FileProvider
import java.io.File


internal fun createCameraIntent(context: Context): Pair<Intent, Uri> {
//    delete all the files in cache/web_uploads in case they didn't clean up before (only if they were created more than 24 hr ago)
    val dir = File(context.cacheDir, "web_uploads").apply { mkdirs() }
    val dayAgo = System.currentTimeMillis() - 24L * 60 * 60 * 1000
    runCatching {
        dir.listFiles()?.filter { it.lastModified() < dayAgo }?.forEach { it.delete() }
    }

    val file = File.createTempFile("IMG_", ".jpg", dir)
//    converting regular file path into safe uri with "content://"
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
//    "ACTION_IMAGE_CAPTURE" is an official android command to open system camera
    val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
//      passing the path to save an image
        putExtra(MediaStore.EXTRA_OUTPUT, uri)
//        attaches uri to call (required since android 10 for system permission to work properly)
        clipData = ClipData.newRawUri("", uri)
//        grants permission to camera to write taken photo into the directory
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }
//    returns a pair with created intent and uri
    return intent to uri
}

// function is aimed to fix a well-known android bug by overriding allowed mime types with the ones website asks for
internal fun buildPickerIntent(
    params: WebChromeClient.FileChooserParams,
    mimeTypes: List<String>
): Intent {
//    capturing original filepicker intent
    val base = params.createIntent()
    val mode = params.mode
//    if the mode is unexpected (doesn't only define amount of files allowed to upload) just returns original one
    if (mode != WebChromeClient.FileChooserParams.MODE_OPEN &&
        mode != WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
    ) return base

    return base.apply {
//        removing default mime types
        removeExtra(Intent.EXTRA_MIME_TYPES)
        when {
//            according to official HTML 5 specification if developer didn't specify <input> file extensions
//            it allows to upload any type of file
            mimeTypes.isEmpty() -> type = "*/*"
            mimeTypes.size == 1 -> type = mimeTypes.first()
            else -> {
//                intent.setType() only accepts one string, so first we put permission to upload any type of file
                type = "*/*"
//                and then immediately apply a mask for only allowed ones
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes.toTypedArray())
            }
        }
    }
}

internal fun Array<String>.toMimeTypes(): List<String> =
//    asSequence turns Array into Sequence, which is more convenient for longer chains of collection operations
    asSequence()
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .mapNotNull { t ->
            val ext = if (t.startsWith(".")) t.drop(1) else t
            val mimeFromExt = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)

            mimeFromExt ?: if (t.contains("/")) t else null
        }
        .distinct()
        .toList()

internal fun resolveUploadUris(
    context: Context, result: ActivityResult, cameraUri: Uri?, captureOnly: Boolean
): Array<Uri>? {
//    if user canceled choice or a bug occurred returns null
    if (result.resultCode != Activity.RESULT_OK) return null

//    if user chooses items NOT from camera
    if (!captureOnly) {

//        extracting URIs of chosen items
        val picked = extractPickedUris(result.data).ifEmpty {
//            if null was returned calling Android SDK parseResult as a side-option
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
                ?.filterNotNull().orEmpty()
        }
//      filters only valid items
        if (picked.isNotEmpty()) {
            return picked
                .filter { it == cameraUri || context.isSafeUploadUri(it) }
                .toTypedArray()
                .takeIf { it.isNotEmpty() }
        }
    }
//    if only camera shot item found, wraps it into cameraUri and returns arrayOf(cameraUri)
    return cameraUri?.takeIf { context.hasContent(it) }?.let { arrayOf(it) }
}

// prevents intent redirection vulnerability (checks that returned uri belongs to an external provider, not our own app)
internal fun Context.isSafeUploadUri(uri: Uri): Boolean {
//    if uri doesn't seem to be a file return false
    if (uri.scheme != ContentResolver.SCHEME_CONTENT) return false
//    if there's no content provider authority return false
    val authority = uri.authority ?: return false
//    resolves name of the program-item owner. if it's our app's item returns false
    return packageManager.resolveContentProvider(authority, 0)?.packageName != packageName
}

internal fun Context.hasContent(uri: Uri): Boolean = runCatching {
    contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length > 0L } == true
}.getOrDefault(false)

internal fun extractPickedUris(data: Intent?): List<Uri> {
    if (data == null) return emptyList()
    val clip = data.clipData
    val fromClip = if (clip != null) {
        (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri }
    } else emptyList()
    return fromClip.ifEmpty { listOfNotNull(data.data) }
}
