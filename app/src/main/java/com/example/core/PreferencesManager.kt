package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_smysl_prefs")

data class ReaderSettings(
    val isDarkTheme: Boolean = false,
    val arabicFontSize: Float = 26f,
    val lastSurahNumber: Int = 1,
    val localModelPath: String = "",
    val localModelName: String = "",
    val useGpuBackend: Boolean = true
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LOCAL_MODEL_PATH = stringPreferencesKey("local_model_path")
        val LOCAL_MODEL_NAME = stringPreferencesKey("local_model_name")
        val USE_GPU_BACKEND = booleanPreferencesKey("use_gpu_backend")
    }

    val settingsFlow: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        ReaderSettings(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            arabicFontSize = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            localModelPath = prefs[Keys.LOCAL_MODEL_PATH] ?: "",
            localModelName = prefs[Keys.LOCAL_MODEL_NAME] ?: "",
            useGpuBackend = prefs[Keys.USE_GPU_BACKEND] ?: true
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 38f) }
    }

    suspend fun setLastSurah(surahNumber: Int) {
        context.dataStore.edit { it[Keys.LAST_SURAH] = surahNumber }
    }

    suspend fun setLocalModel(path: String, name: String) {
        context.dataStore.edit {
            it[Keys.LOCAL_MODEL_PATH] = path
            it[Keys.LOCAL_MODEL_NAME] = name
        }
    }

    suspend fun setUseGpuBackend(useGpu: Boolean) {
        context.dataStore.edit { it[Keys.USE_GPU_BACKEND] = useGpu }
    }
}
