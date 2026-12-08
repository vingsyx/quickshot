package com.quietframe.ui

import android.graphics.Bitmap
import android.os.Build
import android.util.Size
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quietframe.data.GalleryPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PhotoGalleryScreen(
    galleryViewModel: PhotoGalleryViewModel,
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsState()
    val photos by galleryViewModel.photos.collectAsState()
    val now by galleryViewModel.nowMillis.collectAsState()
    val strings = textFor(settings.language)
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.gallery) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = strings.backToCamera }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { insets ->
        if (photos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(insets).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(strings.noPhotos, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
                Text(strings.aboutAutoDelete, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(insets),
            ) {
                items(photos, key = { it.record.fileName }) { photo ->
                    GalleryPhotoTile(photo, now, strings)
                }
            }
        }
    }
}

@Composable
private fun GalleryPhotoTile(photo: GalleryPhoto, now: Long, strings: UiText) {
    val context = LocalContext.current
    val image by produceState<Bitmap?>(initialValue = null, photo.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    context.contentResolver.loadThumbnail(photo.uri, Size(640, 640), null)
                } else {
                    @Suppress("DEPRECATION")
                    if (photo.isVideo) {
                        @Suppress("DEPRECATION")
                        MediaStore.Video.Thumbnails.getThumbnail(context.contentResolver, android.content.ContentUris.parseId(photo.uri), MediaStore.Video.Thumbnails.MINI_KIND, null)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Thumbnails.getThumbnail(context.contentResolver, android.content.ContentUris.parseId(photo.uri), MediaStore.Images.Thumbnails.MINI_KIND, null)
                    }
                }
            }.getOrNull()
        }
    }
    val timeLeft = timerText(photo.record.expiresAtMillis, now)

    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(0.82f)
            .semantics { contentDescription = "${strings.deletingIn} $timeLeft" },
    ) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)) {
            if (image != null) {
                Image(
                    bitmap = image!!.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.Center))
            }
            if (photo.isVideo) {
                Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.68f), shape = androidx.compose.foundation.shape.CircleShape, modifier = Modifier.align(Alignment.Center)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = strings.video, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(8.dp))
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.78f),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                    Text(strings.deletingIn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(timeLeft, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

private fun timerText(expiresAtMillis: Long, nowMillis: Long): String {
    val totalSeconds = ((expiresAtMillis - nowMillis).coerceAtLeast(0L) + 999L) / 1_000L
    val days = totalSeconds / 86_400
    val hours = (totalSeconds % 86_400) / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        totalSeconds >= 3_600 -> "%d:%02d:%02d".format(hours, minutes, seconds)
        else -> "%d:%02d".format(minutes, seconds)
    }
}
