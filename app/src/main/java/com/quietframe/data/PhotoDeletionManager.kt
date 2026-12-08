package com.quietframe.data

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class PhotoDeletionManager(context: Context) {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)

    fun schedule(record: PhotoRecord) {
        val delay = (record.expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<PhotoDeletionWorker>()
            .setInputData(workDataOf(PhotoDeletionWorker.KEY_FILE_NAME to record.fileName))
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(workName(record), ExistingWorkPolicy.REPLACE, request)
    }

    suspend fun reconcile() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P && (
                ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(appContext, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                )
        ) return
        val gallery = MediaStorePhotoStorage(appContext)
        val videos = MediaStoreVideoStorage(appContext)
        gallery.deleteExpired()
        videos.deleteExpired()
        gallery.records().forEach { schedule(it.record) }
        videos.records().forEach { schedule(it.record) }
    }

    private fun workName(record: PhotoRecord) = "delete-${record.fileName}"
}
