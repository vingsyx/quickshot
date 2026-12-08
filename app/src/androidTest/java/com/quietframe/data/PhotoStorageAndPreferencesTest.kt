package com.quietframe.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhotoStorageAndPreferencesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun preferencesSurviveCreatingANewRepositoryInstance() = runBlocking {
        val prefs = AppPreferences(context)
        prefs.setLanguage(AppLanguage.ES)
        prefs.setRetention(Retention.SIX_HOURS)
        val restarted = AppPreferences(context).settings.first()
        assertEquals(AppLanguage.ES, restarted.language)
        assertEquals(Retention.SIX_HOURS, restarted.retention)
    }

    @SdkSuppress(minSdkVersion = 29)
    @Test fun expiredPhotoIsRemovedAndMissingPhotoIsSafe() = runBlocking {
        val old = PhotoRecord.create(100L, 1_000L)
        val uri = insertGalleryEntry(old)
        val storage = MediaStorePhotoStorage(context)
        assertEquals(1, storage.deleteExpired(nowMillis = 2_000L))
        assertFalse(entryExists(uri))
        assertTrue(storage.deleteByFileName(old.fileName))
    }

    @SdkSuppress(minSdkVersion = 29)
    @Test fun deletionWorkerRemovesExpiredPhotoAndSucceedsForMissingPhoto() = runBlocking {
        val expired = PhotoRecord.create(100L, 1_000L)
        val uri = insertGalleryEntry(expired)
        val input = workDataOf(PhotoDeletionWorker.KEY_FILE_NAME to expired.fileName)
        val worker = TestListenableWorkerBuilder<PhotoDeletionWorker>(context).setInputData(input).build()
        assertTrue(worker.startWork().get() is ListenableWorker.Result.Success)
        assertFalse(entryExists(uri))

        val repeatedWorker = TestListenableWorkerBuilder<PhotoDeletionWorker>(context).setInputData(input).build()
        assertTrue(repeatedWorker.startWork().get() is ListenableWorker.Result.Success)
    }

    @Test fun retentionChoiceIsStoredForNewPhotosWithoutChangingOldMetadata() = runBlocking {
        val previous = PhotoRecord.create(1_000L, Retention.ONE_MINUTE.millis)
        AppPreferences(context).setRetention(Retention.THIRTY_DAYS)
        val current = PhotoRecord.create(2_000L, AppPreferences(context).settings.first().retention.millis)
        assertEquals(61_000L, previous.expiresAtMillis)
        assertEquals(2_000L + Retention.THIRTY_DAYS.millis, current.expiresAtMillis)
    }

    private fun insertGalleryEntry(record: PhotoRecord): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, record.fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/QuietFrame/")
        }
        return requireNotNull(context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
    }

    private fun entryExists(uri: Uri): Boolean = context.contentResolver.query(uri, arrayOf(MediaStore.Images.Media._ID), null, null, null)?.use { it.count > 0 } == true
}
