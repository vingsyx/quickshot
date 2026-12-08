package com.quietframe.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.camera.video.MediaStoreOutputOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Stores videos in the phone's shared Pictures/Quick Shot album. */
class MediaStoreVideoStorage(context: Context) {
    private val resolver: ContentResolver = context.applicationContext.contentResolver
    private val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    private val relativePath = "${Environment.DIRECTORY_PICTURES}/Quick Shot/"

    fun outputOptions(record: PhotoRecord): MediaStoreOutputOptions {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, record.fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Video.Media.IS_PENDING, 1)
            } else {
                @Suppress("DEPRECATION")
                val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                File(pictures, "Quick Shot").mkdirs()
                @Suppress("DEPRECATION")
                put(MediaStore.Video.Media.DATA, File(File(pictures, "Quick Shot"), record.fileName).absolutePath)
            }
        }
        return MediaStoreOutputOptions.Builder(resolver, collection).setContentValues(values).build()
    }

    suspend fun publish(uri: Uri) = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
            if (resolver.update(uri, values, null, null) <= 0) throw IOException("Could not publish recorded video")
        }
    }

    suspend fun records(): List<GalleryPhoto> = withContext(Dispatchers.IO) {
        val projection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME)
        } else {
            arrayOf(MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME, MediaStore.Video.Media.DATA)
        }
        val selection: String
        val args: Array<String>
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = "${MediaStore.Video.Media.RELATIVE_PATH} = ? AND ${MediaStore.Video.Media.IS_PENDING} = 0"
            args = arrayOf(relativePath)
        } else {
            @Suppress("DEPRECATION")
            val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            selection = "${MediaStore.Video.Media.DATA} LIKE ?"
            args = arrayOf(File(pictures, "Quick Shot").absolutePath + File.separator + "%")
        }
        val result = mutableListOf<GalleryPhoto>()
        resolver.query(collection, projection, selection, args, "${MediaStore.Video.Media.DATE_ADDED} DESC")?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val record = PhotoRecord.fromFileName(cursor.getString(nameColumn) ?: continue) ?: continue
                result += GalleryPhoto(record, ContentUris.withAppendedId(collection, cursor.getLong(idColumn)), isVideo = true)
            }
        }
        result
    }

    suspend fun deleteByFileName(fileName: String): Boolean = withContext(Dispatchers.IO) {
        val record = PhotoRecord.fromFileName(fileName) ?: return@withContext false
        if (!record.isVideo) return@withContext false
        val selection: String
        val args: Array<String>
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = "${MediaStore.Video.Media.RELATIVE_PATH} = ? AND ${MediaStore.Video.Media.DISPLAY_NAME} = ?"
            args = arrayOf(relativePath, fileName)
        } else {
            @Suppress("DEPRECATION")
            val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            selection = "${MediaStore.Video.Media.DATA} LIKE ? AND ${MediaStore.Video.Media.DISPLAY_NAME} = ?"
            args = arrayOf(File(pictures, "Quick Shot").absolutePath + File.separator + "%", fileName)
        }
        val uri = resolver.query(collection, arrayOf(MediaStore.Video.Media._ID), selection, args, null)?.use { cursor ->
            if (cursor.moveToFirst()) ContentUris.withAppendedId(collection, cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID))) else null
        } ?: return@withContext true
        resolver.delete(uri, null, null) > 0
    }

    suspend fun deleteExpired(nowMillis: Long = System.currentTimeMillis()): Int {
        var count = 0
        records().filter { it.record.expiresAtMillis <= nowMillis }.forEach { if (deleteByFileName(it.record.fileName)) count++ }
        return count
    }
}
