package com.arrowpuzzle.offline.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arrow_puzzle_settings"
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val SOUND = booleanPreferencesKey("sound_enabled")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val MUSIC = booleanPreferencesKey("music_enabled")
        val AUTO_LOCK_DISABLED = booleanPreferencesKey("auto_lock_disabled")
        val THEME = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val HINTS = intPreferencesKey("hints_available")
        val HIGHEST_LEVEL = intPreferencesKey("highest_unlocked_level")
        val SEEN_TUTORIAL = booleanPreferencesKey("has_seen_tutorial")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            soundEnabled = prefs[Keys.SOUND] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            musicEnabled = prefs[Keys.MUSIC] ?: false,
            autoLockDisabled = prefs[Keys.AUTO_LOCK_DISABLED] ?: false,
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            hintsAvailable = prefs[Keys.HINTS] ?: 3,
            highestUnlockedLevel = (prefs[Keys.HIGHEST_LEVEL] ?: 1).coerceAtLeast(1),
            hasSeenTutorial = prefs[Keys.SEEN_TUTORIAL] ?: false
        )
    }

    suspend fun setAutoLockDisabled(disabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_LOCK_DISABLED] = disabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.MUSIC] = enabled }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME] = mode.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setHintsAvailable(count: Int) {
        context.settingsDataStore.edit { it[Keys.HINTS] = count.coerceIn(0, 99) }
    }

    suspend fun unlockUpTo(levelNumber: Int) {
        context.settingsDataStore.edit { prefs ->
            val cur = prefs[Keys.HIGHEST_LEVEL] ?: 1
            if (levelNumber > cur) prefs[Keys.HIGHEST_LEVEL] = levelNumber
        }
    }

    suspend fun markTutorialSeen() {
        context.settingsDataStore.edit { it[Keys.SEEN_TUTORIAL] = true }
    }
}
