package com.crossfit.timer.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.crossfit.timer.data.model.CustomInterval
import com.crossfit.timer.util.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Serializable
data class CustomPreset(
    val name: String,
    val rounds: Int,
    val intervals: List<CustomInterval>
)

class SettingsDataStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val BEEP_LAST_SECONDS = intPreferencesKey("beep_last_seconds")
        val CUSTOM_PRESETS = stringPreferencesKey("custom_presets")
        val COUNTDOWN_SECONDS = intPreferencesKey("countdown_seconds")
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SOUND_ENABLED] ?: true
    }

    val vibrationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.VIBRATION_ENABLED] ?: true
    }

    val keepScreenOn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.KEEP_SCREEN_ON] ?: true
    }

    val beepLastSeconds: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.BEEP_LAST_SECONDS] ?: Constants.DEFAULT_BEEP_LAST_SECONDS
    }

    val countdownSeconds: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.COUNTDOWN_SECONDS] ?: Constants.DEFAULT_COUNTDOWN_SECONDS
    }

    val customPresets: Flow<List<CustomPreset>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_PRESETS] ?: "[]"
        try {
            json.decodeFromString<List<CustomPreset>>(raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun setBeepLastSeconds(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BEEP_LAST_SECONDS] = seconds
        }
    }

    suspend fun setCountdownSeconds(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COUNTDOWN_SECONDS] = seconds
        }
    }

    suspend fun saveCustomPreset(preset: CustomPreset) {
        context.dataStore.edit { prefs ->
            val current = try {
                json.decodeFromString<List<CustomPreset>>(prefs[Keys.CUSTOM_PRESETS] ?: "[]")
            } catch (e: Exception) {
                emptyList()
            }
            val updated = current.filter { it.name != preset.name } + preset
            prefs[Keys.CUSTOM_PRESETS] = json.encodeToString(updated)
        }
    }

    suspend fun deleteCustomPreset(name: String) {
        context.dataStore.edit { prefs ->
            val current = try {
                json.decodeFromString<List<CustomPreset>>(prefs[Keys.CUSTOM_PRESETS] ?: "[]")
            } catch (e: Exception) {
                emptyList()
            }
            prefs[Keys.CUSTOM_PRESETS] = json.encodeToString(current.filter { it.name != name })
        }
    }
}
