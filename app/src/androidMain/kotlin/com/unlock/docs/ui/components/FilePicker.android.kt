package com.unlock.docs.ui.components

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.unlock.docs.utils.sanitizeCacheFileName
import java.io.File

private fun getDisplayName(context: android.content.Context, uri: Uri): String? {
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    return cursor.getString(index)
                }
            }
        } catch (_: Exception) {
        } finally {
            cursor?.close()
        }
    }
    return uri.lastPathSegment
}

private fun getMimeType(extensions: List<String>): String {
    if (extensions.size == 1) {
        return when (extensions[0].lowercase()) {
            "zip" -> "application/zip"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "txt" -> "text/plain"
            "csv" -> "text/csv"
            else -> "*/*"
        }
    }
    return "*/*"
}

@Composable
actual fun FilePicker(
    show: Boolean,
    allowedExtensions: List<String>,
    onFileSelected: (String?) -> Unit,
) {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                try {
                    val safeName = sanitizeCacheFileName(getDisplayName(context, uri))
                    val file = File(context.cacheDir, safeName)
                    // Ensure the resolved path stays inside the cache directory.
                    val cacheRoot = context.cacheDir.canonicalFile
                    if (!file.canonicalFile.path.startsWith(cacheRoot.path + File.separator) &&
                        file.canonicalFile != cacheRoot
                    ) {
                        onFileSelected(null)
                        return@rememberLauncherForActivityResult
                    }
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    onFileSelected(file.absolutePath)
                } catch (e: Exception) {
                    onFileSelected(null)
                }
            } else {
                onFileSelected(null)
            }
        }

    if (show) {
        LaunchedEffect(Unit) {
            launcher.launch(getMimeType(allowedExtensions))
        }
    }
}
