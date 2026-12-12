package com.fontconverterpro.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fontconverterpro.core.theme.ThemeMode
import com.fontconverterpro.presentation.home.HomeScreen
import com.fontconverterpro.presentation.phonetic.PhoneticScreen
import com.fontconverterpro.presentation.settings.SettingsScreen

private const val HOME = "home"
private const val PHONETIC = "phonetic"
private const val SETTINGS = "settings"

@Composable
fun AppNavigation(theme: ThemeMode, onTheme: (ThemeMode) -> Unit) {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack(HOME, inclusive = false) }
    NavHost(nav, startDestination = HOME) {
        composable(HOME) {
            HomeScreen(
                onPhonetic = { nav.navigate(PHONETIC) { launchSingleTop = true } },
                onSettings = { nav.navigate(SETTINGS) { launchSingleTop = true } },
            )
        }
        composable(PHONETIC) { PhoneticScreen(back) }
        composable(SETTINGS) { SettingsScreen(theme, onTheme, back) }
    }
}
