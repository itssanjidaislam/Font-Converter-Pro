package com.fontconverterpro

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.fontconverterpro.core.preferences.saveThemeMode
import com.fontconverterpro.core.preferences.themeMode
import com.fontconverterpro.core.theme.FontConverterTheme
import com.fontconverterpro.core.theme.ThemeMode
import com.fontconverterpro.navigation.AppNavigation
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val flow = remember { applicationContext.themeMode() }
            val theme by flow.collectAsState(initial = ThemeMode.SYSTEM)
            val scope = rememberCoroutineScope()
            val dark = theme.isDark(isSystemInDarkTheme())
            LaunchedEffect(dark) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            FontConverterTheme(theme) {
                AppNavigation(theme) { scope.launch { applicationContext.saveThemeMode(it) } }
            }
        }
    }
}
