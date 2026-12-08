package com.quietframe.ui

import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.quietframe.camera.CameraController
import com.quietframe.data.AppLanguage
import com.quietframe.ui.CaptureStatus

@Composable
fun CameraScreen(
    controller: CameraController,
    viewModel: CameraViewModel,
    hasPermission: Boolean,
    hasMicrophonePermission: Boolean,
    onRequestPermission: () -> Unit,
    onRequestMicrophonePermission: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGallery: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val settings by viewModel.settings.collectAsState()
    val status by viewModel.captureStatus.collectAsState()
    val isVideoRecording by viewModel.isVideoRecording.collectAsState()
    val strings = textFor(settings.language)
    var frontCamera by remember { mutableStateOf(false) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    DisposableEffect(lifecycleOwner) {
        onDispose { viewModel.stopVideoRecording(); controller.unbind() }
    }
    LaunchedEffect(hasPermission, frontCamera, previewView, lifecycleOwner) {
        val view = previewView
        if (hasPermission && view != null) {
            controller.bind(lifecycleOwner, view, frontCamera)
        } else {
            controller.unbind()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPermission) {
            AndroidView(
                factory = { ctx -> PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }.also { previewView = it } },
                modifier = Modifier.fillMaxSize(),
                update = { previewView = it },
            )
            Box(Modifier.fillMaxWidth().height(132.dp).align(Alignment.TopCenter).background(Color.Black.copy(alpha = 0.28f)))
            Box(Modifier.fillMaxWidth().height(224.dp).align(Alignment.BottomCenter).background(Color.Black.copy(alpha = 0.4f)))

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp, end = 12.dp).size(52.dp)
                    .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                    .semantics { contentDescription = strings.settings },
            ) { Icon(Icons.Default.Settings, contentDescription = null, tint = Color.White) }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val statusMessage = when (status) {
                    CaptureStatus.SavedPhoto -> strings.saved
                    CaptureStatus.SavedVideo -> strings.videoSaved
                    CaptureStatus.FailedPhoto -> strings.saveFailed
                    CaptureStatus.FailedVideo -> strings.saveFailedVideo
                    else -> null
                }
                AnimatedVisibility(statusMessage != null) {
                    Surface(color = Color.Black.copy(alpha = 0.72f), shape = CircleShape) {
                        Text(
                            statusMessage.orEmpty(),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 38.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { frontCamera = !frontCamera },
                        enabled = !isVideoRecording,
                        modifier = Modifier.size(52.dp).background(Color.Black.copy(alpha = 0.35f), CircleShape)
                            .semantics { contentDescription = strings.switchCamera },
                    ) { Icon(Icons.Default.FlipCameraAndroid, null, tint = Color.White) }

                    ShutterButton(
                        enabled = status != CaptureStatus.SavingPhoto && status != CaptureStatus.SavingVideo,
                        label = "${strings.takePhoto}. ${if (hasMicrophonePermission) strings.holdHint else strings.holdHintMuted}",
                        saving = status == CaptureStatus.SavingPhoto || status == CaptureStatus.SavingVideo,
                        recording = isVideoRecording,
                        onClick = { viewModel.takePhoto(controller.imageCapture, ContextCompat.getMainExecutor(context)) },
                        onLongPress = {
                            if (hasMicrophonePermission) viewModel.startVideoRecording(controller.videoCapture, ContextCompat.getMainExecutor(context))
                            else onRequestMicrophonePermission()
                        },
                        onReleaseVideo = viewModel::stopVideoRecording,
                    )

                    IconButton(
                        onClick = onOpenGallery,
                        enabled = !isVideoRecording,
                        modifier = Modifier.size(52.dp).background(Color.Black.copy(alpha = 0.35f), CircleShape)
                            .semantics { contentDescription = strings.galleryButton },
                    ) { Icon(Icons.Default.PhotoLibrary, null, tint = Color.White) }
                }
                Spacer(Modifier.height(13.dp))
                Text(
                    when {
                        isVideoRecording -> strings.recording
                        status == CaptureStatus.SavingPhoto -> strings.savingPhoto
                        status == CaptureStatus.SavingVideo -> strings.savingVideo
                        !hasMicrophonePermission -> strings.holdHintMuted
                        else -> strings.holdHint
                    },
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            PermissionMessage(
                title = strings.permissionTitle,
                body = strings.permissionBody,
                action = strings.allowCamera,
                settingsAction = strings.openAppSettings,
                onRequest = onRequestPermission,
                onSettings = onOpenSystemSettings,
            )
        }
    }
}

@Composable
private fun ShutterButton(
    enabled: Boolean,
    label: String,
    saving: Boolean,
    recording: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onReleaseVideo: () -> Unit,
) {
    val scale by animateFloatAsState(if (enabled) 1f else 0.9f, label = "shutter-scale")
    var longPressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.size(82.dp).scale(scale)
            .background(if (recording) Color.Red else Color.White, CircleShape).padding(6.dp)
            .background(Color.White, CircleShape)
            .semantics { contentDescription = label }
            .pointerInput(enabled) {
                detectTapGestures(
                    onLongPress = { if (enabled) { longPressed = true; onLongPress() } },
                    onTap = { if (enabled && !longPressed) onClick() },
                    onPress = {
                        longPressed = false
                        tryAwaitRelease()
                        if (longPressed) onReleaseVideo()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (saving) CircularProgressIndicator(modifier = Modifier.size(28.dp), color = Color.DarkGray, strokeWidth = 2.dp)
        else Box(Modifier.size(if (recording) 26.dp else 58.dp).background(if (recording) Color.Red else Color.White, CircleShape).graphicsLayer { alpha = 1f })
    }
}

@Composable
private fun BoxScope.PermissionMessage(title: String, body: String, action: String, settingsAction: String, onRequest: () -> Unit, onSettings: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 34.dp).align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(body, color = Color(0xFFE2E2E6), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        TextButton(onClick = onRequest) { Text(action) }
        TextButton(onClick = onSettings) { Text(settingsAction) }
    }
}
