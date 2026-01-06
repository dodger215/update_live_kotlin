package com.ked.updates.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesRepository(private val context: Context) {
    private val IS_FIRST_TIME = booleanPreferencesKey("is_first_time")
    private val THEME_COLOR = intPreferencesKey("theme_color")
    private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")

    val isFirstTime: Flow<Boolean> = context.dataStore.data.map { it[IS_FIRST_TIME] ?: true }
    val themeColor: Flow<Int?> = context.dataStore.data.map { it[THEME_COLOR] }
    val isDarkMode: Flow<Boolean?> = context.dataStore.data.map { it[IS_DARK_MODE] }

    suspend fun setFirstTime(isFirstTime: Boolean) {
        context.dataStore.edit { it[IS_FIRST_TIME] = isFirstTime }
    }

    suspend fun setThemeColor(color: Int) {
        context.dataStore.edit { it[THEME_COLOR] = color }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { it[IS_DARK_MODE] = isDark }
    }
}
