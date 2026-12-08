package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "academy_prefs")

class AppPreferences(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyCurrentUserId = longPreferencesKey("current_user_id")

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        if (prefs[keyLanguage] == AppLanguage.SINHALA.code) AppLanguage.SINHALA else AppLanguage.ENGLISH
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyDarkMode] ?: false
    }

    val currentUserIdFlow: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[keyCurrentUserId] ?: 1L
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs -> prefs[keyLanguage] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[keyDarkMode] = enabled }
    }

    suspend fun setCurrentUserId(userId: Long) {
        context.dataStore.edit { prefs -> prefs[keyCurrentUserId] = userId }
    }
}
