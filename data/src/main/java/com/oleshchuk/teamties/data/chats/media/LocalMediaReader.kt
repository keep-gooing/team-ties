package com.oleshchuk.teamties.data.chats.media

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

internal class LocalMedia(
    val name: String,
    val mimeType: String,
    val bytes: ByteArray,
    val width: Int?,
    val height: Int?,
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
}

@Singleton
internal class LocalMediaReader @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    private val mediaDir: File get() = File(context.cacheDir, MEDIA_DIR).apply { mkdirs() }

    suspend fun read(contentUri: String): LocalMedia = withContext(Dispatchers.IO) {
        val uri = Uri.parse(contentUri)
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
            ?: MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(contentUri))
            ?: DEFAULT_MIME_TYPE
        val name = queryDisplayName(uri) ?: defaultName(mimeType)
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Cannot read $contentUri")
        val bounds = if (mimeType.startsWith("image/")) {
            BitmapFactory.Options().apply { inJustDecodeBounds = true }
                .also { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, it) }
                .takeIf { it.outWidth > 0 && it.outHeight > 0 }
        } else {
            null
        }
        LocalMedia(
            name = name,
            mimeType = mimeType,
            bytes = bytes,
            width = bounds?.outWidth,
            height = bounds?.outHeight,
        )
    }

    fun cachedFile(mxcUri: String, name: String): File {
        val mediaId = mxcUri.substringAfterLast('/')
        val safeName = name.replace(UNSAFE_FILE_CHARS, "_").takeLast(MAX_NAME_LENGTH)
        return File(mediaDir, "${mediaId}_$safeName")
    }

    suspend fun save(body: ResponseBody, target: File): File = withContext(Dispatchers.IO) {
        val temp = File(target.parentFile, "${target.name}.part")
        body.use { response ->
            temp.outputStream().use { output -> response.byteStream().copyTo(output) }
        }
        if (!temp.renameTo(target)) {
            temp.delete()
            throw IllegalStateException("Cannot store ${target.name}")
        }
        target
    }

    private fun queryDisplayName(uri: Uri): String? {
        return context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
            ?.takeIf { it.isNotBlank() }
    }

    private fun defaultName(mimeType: String): String {
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
        val prefix = if (mimeType.startsWith("image/")) "image" else "file"
        return if (extension != null) "$prefix.$extension" else prefix
    }

    private companion object {
        const val MEDIA_DIR = "chat-media"
        const val DEFAULT_MIME_TYPE = "application/octet-stream"
        const val MAX_NAME_LENGTH = 80
        val UNSAFE_FILE_CHARS = Regex("[^A-Za-z0-9._-]")
    }

}
