package com.quietframe.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.File

data class GalleryPhoto(val record: PhotoRecord, val uri: Uri, val isVideo: Boolean = false)

/** Stores photos in Pictures/QuietFrame so Android gallery apps can show them. */
class MediaStorePhotoStorage(context: Context) {
    private val appContext = context.applicationContext
    private val resolver: ContentResolver = appContext.contentResolver
    private val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    private val relativePath = "${Environment.DIRECTORY_PICTURES}/Quick Shot/"

    fun outputOptions(record: PhotoRecord): ImageCapture.OutputFileOptions {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, record.fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            } else {
                @Suppress("DEPRECATION")
                val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val album = File(pictures, "Quick Shot").apply { mkdirs() }
                @Suppress("DEPRECATION")
                put(MediaStore.Images.Media.DATA, File(album, record.fileName).absolutePath)
            }
        }
        return ImageCapture.OutputFileOptions.Builder(resolver, collection, values).build()
    }

    suspend fun publish(uri: Uri) = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
            if (resolver.update(uri, values, null, null) <= 0) throw IOException("Could not publish captured photo")
        }
    }

    suspend fun deleteByFileName(fileName: String): Boolean = withContext(Dispatchers.IO) {
        if (PhotoRecord.fromFileName(fileName) == null) return@withContext false
        val uri = findUriByFileName(fileName) ?: return@withContext true
        resolver.delete(uri, null, null) > 0
    }

    suspend fun delete(photo: GalleryPhoto): Boolean = withContext(Dispatchers.IO) {
        resolver.delete(photo.uri, null, null) > 0
    }

    suspend fun records(): List<GalleryPhoto> = withContext(Dispatchers.IO) { recordsInternal() }

    suspend fun deleteExpired(nowMillis: Long = System.currentTimeMillis()): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        recordsInternal().filter { it.record.expiresAtMillis <= nowMillis }.forEach { photo ->
            if (resolver.delete(photo.uri, null, null) > 0) deleted++
        }
        deleted
    }

    private fun recordsInternal(): List<GalleryPhoto> {
        val projection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.RELATIVE_PATH)
        } else {
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.DATA)
        }
        val selection: String
        val selectionArgs: Array<String>
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = "${MediaStore.Images.Media.RELATIVE_PATH} = ? AND ${MediaStore.Images.Media.IS_PENDING} = 0"
            selectionArgs = arrayOf(relativePath)
        } else {
            @Suppress("DEPRECATION")
            val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            selection = "${MediaStore.Images.Media.DATA} LIKE ?"
            selectionArgs = arrayOf(File(pictures, "Quick Shot").absolutePath + File.separator + "%")
        }
        val found = mutableListOf<GalleryPhoto>()
        resolver.query(collection, projection, selection, selectionArgs, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn) ?: continue
                val record = PhotoRecord.fromFileName(name) ?: continue
                val uri = ContentUris.withAppendedId(collection, cursor.getLong(idColumn))
                found += GalleryPhoto(record, uri)
            }
        }
        return found.sortedByDescending { it.record.createdAtMillis }
    }

    private fun findUriByFileName(fileName: String): Uri? {
        val selection: String
        val args: Array<String>
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = "${MediaStore.Images.Media.RELATIVE_PATH} = ? AND ${MediaStore.Images.Media.DISPLAY_NAME} = ?"
            args = arrayOf(relativePath, fileName)
        } else {
            @Suppress("DEPRECATION")
            val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            selection = "${MediaStore.Images.Media.DATA} LIKE ? AND ${MediaStore.Images.Media.DISPLAY_NAME} = ?"
            args = arrayOf(File(pictures, "Quick Shot").absolutePath + File.separator + "%", fileName)
        }
        resolver.query(collection, arrayOf(MediaStore.Images.Media._ID), selection, args, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return ContentUris.withAppendedId(collection, cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)))
            }
        }
        return null
    }
}
