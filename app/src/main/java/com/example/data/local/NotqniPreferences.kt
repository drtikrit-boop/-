package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "notqni_prefs")

enum class ArabicDialect(val code: String, val label: String) {
    MSA("msa", "الفصحى"),
    IRAQI("iraqi", "العراقية"),
}

data class AppPreferences(
    val activeChildId: Long = -1L,
    val speechRate: Float = 0.85f,
    val selectedVoiceName: String = "",
    val dialect: ArabicDialect = ArabicDialect.MSA,
    val soundEffectsEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
)

class NotqniPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_CHILD_ID = longPreferencesKey("active_child_id")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SELECTED_VOICE = stringPreferencesKey("selected_voice_name")
        val DIALECT = stringPreferencesKey("arabic_dialect")
        val SOUND_FX = booleanPreferencesKey("sound_effects_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val dialectCode = prefs[Keys.DIALECT] ?: ArabicDialect.MSA.code
        AppPreferences(
            activeChildId = prefs[Keys.ACTIVE_CHILD_ID] ?: -1L,
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.85f).coerceIn(0.5f, 1.4f),
            selectedVoiceName = prefs[Keys.SELECTED_VOICE] ?: "",
            dialect = if (dialectCode == ArabicDialect.IRAQI.code) ArabicDialect.IRAQI else ArabicDialect.MSA,
            soundEffectsEnabled = prefs[Keys.SOUND_FX] ?: true,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: false,
        )
    }

    suspend fun setActiveChildId(id: Long) {
        context.dataStore.edit { it[Keys.ACTIVE_CHILD_ID] = id }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.5f, 1.4f) }
    }

    suspend fun setSelectedVoiceName(name: String) {
        context.dataStore.edit { it[Keys.SELECTED_VOICE] = name }
    }

    suspend fun setDialect(dialect: ArabicDialect) {
        context.dataStore.edit { it[Keys.DIALECT] = dialect.code }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_FX] = enabled }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }
}
