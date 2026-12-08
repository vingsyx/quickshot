package com.quietframe.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "quiet_frame_settings")

enum class AppLanguage {
    RU, EN, ES;

    companion object {
        fun systemDefault(): AppLanguage = when (java.util.Locale.getDefault().language) {
            "ru" -> RU
            "es" -> ES
            else -> EN
        }
    }
}

data class UserSettings(val retention: Retention = Retention.ONE_DAY, val language: AppLanguage = AppLanguage.systemDefault())

class AppPreferences(private val context: Context) {
    private val retentionKey = stringPreferencesKey("retention")
    private val languageKey = stringPreferencesKey("language")

    val settings: Flow<UserSettings> = context.settingsStore.data.map { prefs ->
        UserSettings(
            retention = Retention.fromName(prefs[retentionKey]),
            language = runCatching { AppLanguage.valueOf(prefs[languageKey] ?: AppLanguage.systemDefault().name) }
                .getOrDefault(AppLanguage.systemDefault()),
        )
    }

    suspend fun setRetention(value: Retention) {
        context.settingsStore.edit { it[retentionKey] = value.name }
    }

    suspend fun setLanguage(value: AppLanguage) {
        context.settingsStore.edit { it[languageKey] = value.name }
    }
}
