package com.quietframe.ui

import android.app.Application
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.video.Recording
import androidx.camera.video.VideoRecordEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quietframe.data.AppPreferences
import com.quietframe.data.PhotoDeletionManager
import com.quietframe.data.PhotoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.Executor

sealed interface CaptureStatus {
    data object Idle : CaptureStatus
    data object SavingPhoto : CaptureStatus
    data object SavingVideo : CaptureStatus
    data object SavedPhoto : CaptureStatus
    data object SavedVideo : CaptureStatus
    data object FailedPhoto : CaptureStatus
    data object FailedVideo : CaptureStatus
}

class CameraViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository(application)
    private val deletionManager = PhotoDeletionManager(application)
    private val preferences = AppPreferences(application)
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.quietframe.data.UserSettings())
    val captureStatus = kotlinx.coroutines.flow.MutableStateFlow<CaptureStatus>(CaptureStatus.Idle)
    val isVideoRecording = MutableStateFlow(false)
    private var recording: Recording? = null
    private var stopRequested = false
    private var preparingRecording = false

    fun takePhoto(imageCapture: ImageCapture?, executor: Executor) {
        if (imageCapture == null || captureStatus.value == CaptureStatus.SavingPhoto || captureStatus.value == CaptureStatus.SavingVideo || isVideoRecording.value) return
        captureStatus.value = CaptureStatus.SavingPhoto
        viewModelScope.launch {
            val created = System.currentTimeMillis()
            val currentSettings = preferences.settings.first()
            val record = repository.newPhotoRecord(created, currentSettings.retention.millis)
            val output = repository.gallery.outputOptions(record)
            imageCapture.takePicture(output, executor, object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    val uri = result.savedUri
                    if (uri == null) {
                        captureStatus.value = CaptureStatus.FailedPhoto
                        viewModelScope.launch { repository.gallery.deleteByFileName(record.fileName) }
                    } else {
                        viewModelScope.launch {
                            runCatching { repository.gallery.publish(uri) }
                                .onSuccess {
                                    deletionManager.schedule(record)
                                    captureStatus.value = CaptureStatus.SavedPhoto
                                }
                                .onFailure {
                                    repository.gallery.deleteByFileName(record.fileName)
                                    captureStatus.value = CaptureStatus.FailedPhoto
                                }
                            kotlinx.coroutines.delay(1_600)
                            if (captureStatus.value == CaptureStatus.SavedPhoto || captureStatus.value == CaptureStatus.FailedPhoto) {
                                captureStatus.value = CaptureStatus.Idle
                            }
                        }
                    }
                }
                override fun onError(exception: ImageCaptureException) {
                    captureStatus.value = CaptureStatus.FailedPhoto
                    viewModelScope.launch {
                        repository.gallery.deleteByFileName(record.fileName)
                        kotlinx.coroutines.delay(2_000)
                        if (captureStatus.value == CaptureStatus.FailedPhoto) captureStatus.value = CaptureStatus.Idle
                    }
                }
            })
        }
    }

    fun startVideoRecording(videoCapture: VideoCapture<Recorder>?, executor: Executor) {
        if (videoCapture == null || preparingRecording || recording != null || captureStatus.value == CaptureStatus.SavingPhoto || captureStatus.value == CaptureStatus.SavingVideo) return
        preparingRecording = true
        stopRequested = false
        isVideoRecording.value = true
        captureStatus.value = CaptureStatus.Idle
        viewModelScope.launch {
            var pendingRecord: com.quietframe.data.PhotoRecord? = null
            try {
                val created = System.currentTimeMillis()
                val currentSettings = preferences.settings.first()
                val record = repository.newVideoRecord(created, currentSettings.retention.millis)
                pendingRecord = record
                val appContext = getApplication<Application>().applicationContext
                val output = repository.videos.outputOptions(record)
                val prepared = videoCapture.output.prepareRecording(appContext, output)
                val started = prepared.withAudioEnabled().start(executor) { event ->
                    if (event is VideoRecordEvent.Finalize) {
                        recording = null
                        preparingRecording = false
                        isVideoRecording.value = false
                        captureStatus.value = CaptureStatus.SavingVideo
                        viewModelScope.launch {
                            if (event.error == VideoRecordEvent.Finalize.ERROR_NONE) {
                                runCatching { repository.videos.publish(event.outputResults.outputUri) }
                                    .onSuccess {
                                        deletionManager.schedule(record)
                                        captureStatus.value = CaptureStatus.SavedVideo
                                    }
                                    .onFailure {
                                        repository.videos.deleteByFileName(record.fileName)
                                        captureStatus.value = CaptureStatus.FailedVideo
                                    }
                            } else {
                                repository.videos.deleteByFileName(record.fileName)
                                captureStatus.value = CaptureStatus.FailedVideo
                            }
                            kotlinx.coroutines.delay(1_600)
                            if (captureStatus.value == CaptureStatus.SavedVideo || captureStatus.value == CaptureStatus.FailedVideo) {
                                captureStatus.value = CaptureStatus.Idle
                            }
                        }
                    }
                }
                recording = started
                preparingRecording = false
                if (stopRequested) started.stop()
            } catch (_: Exception) {
                pendingRecord?.let { repository.videos.deleteByFileName(it.fileName) }
                preparingRecording = false
                isVideoRecording.value = false
                captureStatus.value = CaptureStatus.FailedVideo
            }
        }
    }

    fun stopVideoRecording() {
        stopRequested = true
        recording?.stop()
    }
}
