package com.example.audio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.linguaDataStore: DataStore<Preferences> by preferencesDataStore(name = "linguakids_prefs")

data class LocalAudioPrefs(
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.35f,
    val musicTrack: MusicTrack = MusicTrack.HOME,
    val sfxEnabled: Boolean = true,
    val sfxVolume: Float = 0.75f,
    val speechRate: Float = 0.9f,
    val darkMode: Boolean = false,
    val largeText: Boolean = false,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
)

class AudioPrefsStore(private val context: Context) {
    private object Keys {
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val MUSIC_TRACK = stringPreferencesKey("music_track")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
    }

    val prefsFlow: Flow<LocalAudioPrefs> = context.linguaDataStore.data.map { p ->
        LocalAudioPrefs(
            musicEnabled = p[Keys.MUSIC_ENABLED] ?: true,
            musicVolume = p[Keys.MUSIC_VOLUME] ?: 0.35f,
            musicTrack = MusicTrack.fromNameSafe(p[Keys.MUSIC_TRACK]),
            sfxEnabled = p[Keys.SFX_ENABLED] ?: true,
            sfxVolume = p[Keys.SFX_VOLUME] ?: 0.75f,
            speechRate = p[Keys.SPEECH_RATE] ?: 0.9f,
            darkMode = p[Keys.DARK_MODE] ?: false,
            largeText = p[Keys.LARGE_TEXT] ?: false,
            uiLanguage = AppLanguage.fromNameSafe(p[Keys.UI_LANGUAGE]),
        )
    }

    suspend fun savePrefs(prefs: LocalAudioPrefs) {
        context.linguaDataStore.edit { p ->
            p[Keys.MUSIC_ENABLED] = prefs.musicEnabled
            p[Keys.MUSIC_VOLUME] = prefs.musicVolume
            p[Keys.MUSIC_TRACK] = prefs.musicTrack.name
            p[Keys.SFX_ENABLED] = prefs.sfxEnabled
            p[Keys.SFX_VOLUME] = prefs.sfxVolume
            p[Keys.SPEECH_RATE] = prefs.speechRate
            p[Keys.DARK_MODE] = prefs.darkMode
            p[Keys.LARGE_TEXT] = prefs.largeText
            p[Keys.UI_LANGUAGE] = prefs.uiLanguage.name
        }
    }
}
