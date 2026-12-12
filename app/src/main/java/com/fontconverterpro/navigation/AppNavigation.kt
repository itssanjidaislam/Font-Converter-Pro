package com.fontconverterpro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.fontconverterpro.core.database.AppDatabase
import com.fontconverterpro.core.database.Document
import com.fontconverterpro.presentation.bijoy.BijoyScreen
import com.fontconverterpro.presentation.documents.DocumentsScreen
import com.fontconverterpro.presentation.editor.EditorScreen
import com.fontconverterpro.presentation.fonts.FontsScreen
import kotlinx.coroutines.launch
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
    val context = LocalContext.current
    val dao = remember { AppDatabase.get(context) }
    val scope = rememberCoroutineScope()
    val back: () -> Unit = { nav.popBackStack() }
    val go: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }
    val open: (Long) -> Unit = { go("editor/$it") }
    val create: () -> Unit = {
        scope.launch {
            val now = System.currentTimeMillis()
            open(dao.insert(Document(title = "নতুন লেখা", content = "", created = now, updated = now)))
        }
    }
    NavHost(nav, startDestination = HOME) {
        composable(HOME) { HomeScreen(go, create, open) }
        composable(PHONETIC) { PhoneticScreen(back) }
        composable(SETTINGS) { SettingsScreen(theme, onTheme, back) }
        composable("documents") { DocumentsScreen(open, back) }
        composable("fonts") { FontsScreen(back) }
        composable("toUnicode") { BijoyScreen(true, back) }
        composable("toBijoy") { BijoyScreen(false, back) }
        composable("editor/{id}") { entry -> EditorScreen(entry.arguments!!.getString("id")!!.toLong(), back) }
    }
}
