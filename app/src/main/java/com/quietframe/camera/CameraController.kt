package com.quietframe.camera

import android.content.Context
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner

class CameraController(context: Context) {
    private val appContext = context.applicationContext
    private var provider: ProcessCameraProvider? = null
    var imageCapture: ImageCapture? = null
        private set
    var camera: Camera? = null
        private set
    var videoCapture: VideoCapture<Recorder>? = null
        private set

    fun bind(owner: LifecycleOwner, previewView: PreviewView, front: Boolean) {
        val future = ProcessCameraProvider.getInstance(appContext)
        future.addListener({
            try {
                val cameraProvider = future.get()
                provider = cameraProvider
                cameraProvider.unbindAll()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                val recorder = Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.SD)).build()
                val video = VideoCapture.withOutput(recorder)
                val selector = if (front) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                camera = cameraProvider.bindToLifecycle(owner, selector, preview, capture, video)
                imageCapture = capture
                videoCapture = video
            } catch (_: Exception) { imageCapture = null; videoCapture = null; camera = null }
        }, appContext.mainExecutor)
    }

    fun unbind() { provider?.unbindAll(); camera = null; imageCapture = null; videoCapture = null }
}
