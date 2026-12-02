package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ApexAppId
import com.example.model.ApexSettingsState
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.apexDataStore: DataStore<Preferences> by preferencesDataStore(name = "apex_os_prefs")

class ApexPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_LIGHT_NEON = booleanPreferencesKey("is_light_neon")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val FAST_ANIMATIONS = booleanPreferencesKey("fast_animations")
        val WINDOWS_CURSOR = booleanPreferencesKey("windows_cursor")
        val NEON_MOTION = booleanPreferencesKey("neon_motion")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val BRIGHTNESS = floatPreferencesKey("brightness")
        val INSTALLED_APPS = stringSetPreferencesKey("installed_store_apps")
    }

    private val defaultInstalledOptional = setOf(
        ApexAppId.PAINT.name,
        ApexAppId.TASK_MANAGER.name
    )

    val settingsFlow: Flow<ApexSettingsState> = context.apexDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val presetName = prefs[Keys.WALLPAPER_PRESET]
            val preset = WallpaperPreset.entries.firstOrNull { it.name == presetName }
                ?: WallpaperPreset.OBSIDIAN_BLOOM
            ApexSettingsState(
                isLightNeonMode = prefs[Keys.IS_LIGHT_NEON] ?: false,
                wallpaperPreset = preset,
                glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.88f,
                fastAnimations = prefs[Keys.FAST_ANIMATIONS] ?: false,
                windowsCursorEnabled = prefs[Keys.WINDOWS_CURSOR] ?: true
            )
        }

    val installedStoreAppsFlow: Flow<Set<ApexAppId>> = context.apexDataStore.data
        .catch { if (it is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
        .map { prefs ->
            val names = prefs[Keys.INSTALLED_APPS] ?: defaultInstalledOptional
            names.mapNotNull { n -> ApexAppId.entries.firstOrNull { it.name == n } }.toSet()
        }

    val neonMotionFlow: Flow<Boolean> = context.apexDataStore.data
        .catch { if (it is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
        .map { it[Keys.NEON_MOTION] ?: true }

    val volumeFlow: Flow<Float> = context.apexDataStore.data
        .catch { if (it is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
        .map { it[Keys.SOUND_VOLUME] ?: 0.78f }

    val brightnessFlow: Flow<Float> = context.apexDataStore.data
        .catch { if (it is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
        .map { it[Keys.BRIGHTNESS] ?: 1.0f }

    suspend fun setLightNeonMode(enabled: Boolean) {
        context.apexDataStore.edit { it[Keys.IS_LIGHT_NEON] = enabled }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.apexDataStore.edit { it[Keys.WALLPAPER_PRESET] = preset.name }
    }

    suspend fun setGlowIntensity(intensity: Float) {
        context.apexDataStore.edit { it[Keys.GLOW_INTENSITY] = intensity.coerceIn(0.2f, 1.0f) }
    }

    suspend fun setFastAnimations(enabled: Boolean) {
        context.apexDataStore.edit { it[Keys.FAST_ANIMATIONS] = enabled }
    }

    suspend fun setWindowsCursorEnabled(enabled: Boolean) {
        context.apexDataStore.edit { it[Keys.WINDOWS_CURSOR] = enabled }
    }

    suspend fun setInstalledStoreApps(apps: Set<ApexAppId>) {
        context.apexDataStore.edit { it[Keys.INSTALLED_APPS] = apps.map { app -> app.name }.toSet() }
    }

    suspend fun setNeonMotion(enabled: Boolean) {
        context.apexDataStore.edit { it[Keys.NEON_MOTION] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.apexDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setBrightness(brightness: Float) {
        context.apexDataStore.edit { it[Keys.BRIGHTNESS] = brightness.coerceIn(0.35f, 1f) }
    }
}
