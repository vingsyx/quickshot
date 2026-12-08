package com.quietframe.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quietframe.data.AppLanguage
import com.quietframe.data.AppPreferences
import com.quietframe.data.Retention
import com.quietframe.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application)
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())
    fun setRetention(value: Retention) { viewModelScope.launch { preferences.setRetention(value) } }
    fun setLanguage(value: AppLanguage) { viewModelScope.launch { preferences.setLanguage(value) } }
}
