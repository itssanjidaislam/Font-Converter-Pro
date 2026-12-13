package com.fontconverterpro

import android.content.Intent
import android.graphics.Color
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
    private var shared by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shared = sharedText(intent)
    }

    private fun sharedText(intent: Intent): String? = when (intent.action) {
        Intent.ACTION_SEND -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
        else -> null
    }?.take(100_000)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) shared = sharedText(intent)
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
                AppNavigation(theme, { scope.launch { applicationContext.saveThemeMode(it) } }, shared) { shared = null }
            }
        }
    }
}
