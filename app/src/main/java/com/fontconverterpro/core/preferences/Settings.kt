package com.fontconverterpro.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fontconverterpro.core.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")
private val THEME = stringPreferencesKey("theme")

fun Context.themeMode(): Flow<ThemeMode> = dataStore.data.map { prefs ->
    ThemeMode.entries.firstOrNull { it.name == prefs[THEME] } ?: ThemeMode.SYSTEM
}

suspend fun Context.saveThemeMode(mode: ThemeMode) {
    dataStore.edit { it[THEME] = mode.name }
}
