package com.fabulouslife.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "fabulous_settings")

class UserPreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val remindersKey = booleanPreferencesKey("reminders_enabled")

    val themeMode: Flow<String> = context.settingsStore.data.map { it[themeKey] ?: "system" }
    val remindersEnabled: Flow<Boolean> = context.settingsStore.data.map { it[remindersKey] ?: false }

    suspend fun setThemeMode(value: String) {
        context.settingsStore.edit { it[themeKey] = value }
    }

    suspend fun setRemindersEnabled(value: Boolean) {
        context.settingsStore.edit { it[remindersKey] = value }
    }
}
