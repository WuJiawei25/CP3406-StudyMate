package com.example.studymate

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val QUESTION_COUNT = intPreferencesKey("question_count")
        val SOUND = booleanPreferencesKey("sound")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            difficulty = prefs[Keys.DIFFICULTY] ?: "medium",
            questionCount = prefs[Keys.QUESTION_COUNT] ?: 10,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: false
        )
    }

    suspend fun setDifficulty(value: String) = context.dataStore.edit { it[Keys.DIFFICULTY] = value }
    suspend fun setQuestionCount(value: Int) = context.dataStore.edit { it[Keys.QUESTION_COUNT] = value }
    suspend fun setSound(value: Boolean) = context.dataStore.edit { it[Keys.SOUND] = value }
    suspend fun setDarkMode(value: Boolean) = context.dataStore.edit { it[Keys.DARK_MODE] = value }
}
