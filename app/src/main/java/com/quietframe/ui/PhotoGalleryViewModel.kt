package com.quietframe.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quietframe.data.GalleryPhoto
import com.quietframe.data.PhotoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PhotoGalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository(application)
    private val mutablePhotos = MutableStateFlow<List<GalleryPhoto>>(emptyList())
    private val mutableNow = MutableStateFlow(System.currentTimeMillis())
    val photos = mutablePhotos.asStateFlow()
    val nowMillis = mutableNow.asStateFlow()

    init {
        viewModelScope.launch {
            var elapsedSeconds = 0
            while (isActive) {
                mutableNow.value = System.currentTimeMillis()
                if (elapsedSeconds % 5 == 0) {
                    runCatching { repository.allMedia() }.onSuccess { mutablePhotos.value = it }
                }
                elapsedSeconds++
                delay(1_000)
            }
        }
    }
}
