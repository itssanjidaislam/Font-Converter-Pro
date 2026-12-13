package com.fontconverterpro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.fontconverterpro.presentation.dictionary.DictionaryScreen
import com.fontconverterpro.presentation.smart.SmartScreen
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.fontconverterpro.core.database.AppDatabase
import com.fontconverterpro.core.database.Document
import com.fontconverterpro.presentation.bijoy.BijoyScreen
import com.fontconverterpro.presentation.documents.DocumentsScreen
import com.fontconverterpro.presentation.editor.EditorScreen
import com.fontconverterpro.presentation.fonts.FontsScreen
import kotlinx.coroutines.Dispatchers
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
fun AppNavigation(theme: ThemeMode, onTheme: (ThemeMode) -> Unit, shared: String?, onSharedUsed: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val dao = remember { AppDatabase.get(context) }
    val scope = rememberCoroutineScope()
    val back: () -> Unit = { nav.popBackStack() }
    val go: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }
    // Navigation must run on the main thread, also when called after a database suspend.
    val open: (Long) -> Unit = { id -> scope.launch(Dispatchers.Main.immediate) { nav.navigate("editor/$id") } }
    var incoming by rememberSaveable { mutableStateOf("") }
    fun newDocument(content: String) {
        scope.launch {
            val now = System.currentTimeMillis()
            val title = content.lineSequence().firstOrNull()?.trim()?.take(30).orEmpty().ifEmpty { "নতুন লেখা" }
            open(dao.insert(Document(title = title, content = content, created = now, updated = now)))
        }
    }
    val create: () -> Unit = { newDocument("") }
    // Text shared from another app (ChatGPT, a browser, ...) opens the converter.
    LaunchedEffect(shared) {
        if (shared != null) {
            incoming = shared
            nav.popBackStack(HOME, inclusive = false)
            nav.navigate("smart")
            onSharedUsed()
        }
    }
    NavHost(nav, startDestination = HOME) {
        composable(HOME) { HomeScreen({ route -> if (route == "smart") incoming = ""; go(route) }, create, open) }
        composable(PHONETIC) { PhoneticScreen(back) }
        composable(SETTINGS) { SettingsScreen(theme, onTheme, go, back) }
        composable("dictionary") { DictionaryScreen(back) }
        composable("smart") { SmartScreen(incoming, ::newDocument, back) }
        composable("documents") { DocumentsScreen(open, back) }
        composable("fonts") { FontsScreen(back) }
        composable("toUnicode") { BijoyScreen(true, back) }
        composable("toBijoy") { BijoyScreen(false, back) }
        composable("editor/{id}") { entry -> EditorScreen(entry.arguments!!.getString("id")!!.toLong(), back) }
    }
}
