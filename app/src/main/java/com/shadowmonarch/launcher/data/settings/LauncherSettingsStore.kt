package com.shadowmonarch.launcher.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "launcher_settings")

data class LauncherSettings(
    val nickname: String = "SungJinWoo",
    val ramMb: Int = 2048,
    val selectedVersion: String = "Version catalog not connected",
    val graphicsPreset: String = "Balanced",
    val resolution: String = "Native"
)

class LauncherSettingsStore(context: Context) {
    private val dataStore = context.launcherDataStore

    private val nicknameKey = stringPreferencesKey("nickname")
    private val ramKey = intPreferencesKey("ram_mb")
    private val versionKey = stringPreferencesKey("selected_version")
    private val presetKey = stringPreferencesKey("graphics_preset")
    private val resolutionKey = stringPreferencesKey("resolution")

    val settings: Flow<LauncherSettings> = dataStore.data.map { preferences ->
        LauncherSettings(
            nickname = preferences[nicknameKey] ?: "SungJinWoo",
            ramMb = preferences[ramKey] ?: 2048,
            selectedVersion = preferences[versionKey] ?: "Version catalog not connected",
            graphicsPreset = preferences[presetKey] ?: "Balanced",
            resolution = preferences[resolutionKey] ?: "Native"
        )
    }

    suspend fun setNickname(value: String) {
        dataStore.edit { it[nicknameKey] = value }
    }

    suspend fun setRam(value: Int) {
        dataStore.edit { it[ramKey] = value.coerceIn(1024, 3072) }
    }

    suspend fun setVersion(value: String) {
        dataStore.edit { it[versionKey] = value }
    }

    suspend fun setPreset(value: String) {
        dataStore.edit { it[presetKey] = value }
    }

    suspend fun setResolution(value: String) {
        dataStore.edit { it[resolutionKey] = value }
    }
}
