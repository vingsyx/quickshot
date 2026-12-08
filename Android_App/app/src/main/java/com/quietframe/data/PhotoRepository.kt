package com.quietframe.data

import android.content.Context

class PhotoRepository(context: Context) {
    val gallery = MediaStorePhotoStorage(context)
    val videos = MediaStoreVideoStorage(context)
    fun newPhotoRecord(createdAtMillis: Long, retentionMillis: Long) = PhotoRecord.create(createdAtMillis, retentionMillis)
    fun newVideoRecord(createdAtMillis: Long, retentionMillis: Long) = PhotoRecord.create(createdAtMillis, retentionMillis, video = true)
    suspend fun allMedia() = (gallery.records() + videos.records()).sortedByDescending { it.record.createdAtMillis }
    suspend fun removeExpired(nowMillis: Long = System.currentTimeMillis()) = gallery.deleteExpired(nowMillis) + videos.deleteExpired(nowMillis)
}
