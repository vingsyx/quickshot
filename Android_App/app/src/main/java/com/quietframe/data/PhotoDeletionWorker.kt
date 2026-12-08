package com.quietframe.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class PhotoDeletionWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val name = inputData.getString(KEY_FILE_NAME) ?: return Result.failure()
        val record = PhotoRecord.fromFileName(name) ?: return Result.success()
        if (System.currentTimeMillis() < record.expiresAtMillis) return Result.retry()
        val deleted = if (record.isVideo) MediaStoreVideoStorage(applicationContext).deleteByFileName(name)
        else MediaStorePhotoStorage(applicationContext).deleteByFileName(name)
        return if (deleted) Result.success() else Result.retry()
    }

    companion object { const val KEY_FILE_NAME = "file_name" }
}
