package com.quietframe

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.DisposableEffect
import com.quietframe.camera.CameraController
import com.quietframe.ui.CameraScreen
import com.quietframe.ui.CameraViewModel
import com.quietframe.ui.PhotoGalleryScreen
import com.quietframe.ui.PhotoGalleryViewModel
import com.quietframe.ui.QuietFrameTheme
import com.quietframe.ui.SettingsScreen
import com.quietframe.ui.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.systemUiVisibility = 0

        setContent {
            QuietFrameTheme {
                val cameraViewModel: CameraViewModel = viewModel()
                val settingsViewModel: SettingsViewModel = viewModel()
                val galleryViewModel: PhotoGalleryViewModel = viewModel()
                val controller = remember { CameraController(this) }
                var showSettings by remember { mutableStateOf(false) }
                var showGallery by remember { mutableStateOf(false) }
                var hasPermission by remember {
                    mutableStateOf(hasRequiredPermissions())
                }
                var hasMicrophonePermission by remember { mutableStateOf(isMicrophonePermissionGranted()) }
                val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
                    hasPermission = hasRequiredPermissions()
                    hasMicrophonePermission = isMicrophonePermissionGranted()
                }
                val microphonePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    hasMicrophonePermission = granted && isMicrophonePermissionGranted()
                }
                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            hasPermission = hasRequiredPermissions()
                            hasMicrophonePermission = isMicrophonePermissionGranted()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                BackHandler(enabled = showSettings || showGallery) {
                    showSettings = false
                    showGallery = false
                }
                if (showSettings) {
                    SettingsScreen(settingsViewModel, onBack = { showSettings = false })
                } else if (showGallery) {
                    PhotoGalleryScreen(galleryViewModel, settingsViewModel, onBack = { showGallery = false })
                } else {
                    CameraScreen(
                        controller = controller,
                        viewModel = cameraViewModel,
                        hasPermission = hasPermission,
                        hasMicrophonePermission = hasMicrophonePermission,
                        onRequestPermission = {
                            val requested = buildList {
                                add(Manifest.permission.CAMERA)
                                add(Manifest.permission.RECORD_AUDIO)
                                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                                    add(Manifest.permission.READ_EXTERNAL_STORAGE)
                                    add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                }
                            }
                            permissionLauncher.launch(requested.toTypedArray())
                        },
                        onRequestMicrophonePermission = {
                            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        onOpenSystemSettings = {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
                        },
                        onOpenSettings = { showSettings = true },
                        onOpenGallery = { showGallery = true },
                    )
                }
            }
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        val cameraGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val legacyStorageGranted = Build.VERSION.SDK_INT > Build.VERSION_CODES.P || (
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
            )
        return cameraGranted && legacyStorageGranted
    }

    private fun isMicrophonePermissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
}
