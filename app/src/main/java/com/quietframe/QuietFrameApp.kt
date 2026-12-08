package com.quietframe

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.quietframe.data.PhotoDeletionManager
import kotlinx.coroutines.launch

class QuietFrameApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            PhotoDeletionManager(this@QuietFrameApp).reconcile()
        }
    }
}
