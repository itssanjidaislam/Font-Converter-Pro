package com.fontconverterpro.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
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

private val FONT = stringPreferencesKey("font")
private val FONT_SIZE = intPreferencesKey("fontSize")

data class FontChoice(val name: String = "", val size: Int = 18)

fun Context.fontChoice(): Flow<FontChoice> = dataStore.data.map {
    FontChoice(it[FONT] ?: "", it[FONT_SIZE] ?: 18)
}

suspend fun Context.saveFontChoice(choice: FontChoice) {
    dataStore.edit { it[FONT] = choice.name; it[FONT_SIZE] = choice.size }
}
