package com.example.launcher

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "iphone_launcher_prefs")

class LauncherPreferences(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val settingsAdapter = moshi.adapter(LauncherSettings::class.java)
    private val keySettingsJson = stringPreferencesKey("launcher_settings_json")

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[keySettingsJson]
            if (raw.isNullOrBlank()) {
                LauncherSettings()
            } else {
                val parsed = runCatching { settingsAdapter.fromJson(raw) }.getOrNull() ?: LauncherSettings()
                if (parsed.themeVersion < 2) {
                    parsed.copy(
                        themeVersion = 2,
                        iconAppearance = IconAppearanceStyle.DEFAULT,
                        actionButtonEnabled = false,
                        cameraControlEnabled = false,
                        animationSpeed = AnimationSpeed.CRISP
                    )
                } else {
                    parsed
                }
            }
        }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[keySettingsJson]?.let { raw ->
                runCatching { settingsAdapter.fromJson(raw) }.getOrNull()
            } ?: LauncherSettings()
            val updated = transform(current)
            prefs[keySettingsJson] = settingsAdapter.toJson(updated)
        }
    }
}
