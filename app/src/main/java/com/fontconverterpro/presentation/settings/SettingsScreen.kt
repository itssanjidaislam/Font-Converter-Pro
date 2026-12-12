package com.fontconverterpro.presentation.settings

import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.fontconverterpro.core.theme.ThemeMode
import com.fontconverterpro.presentation.common.BackScaffold

@Composable
fun SettingsScreen(theme: ThemeMode, onTheme: (ThemeMode) -> Unit, onBack: () -> Unit) {
    BackScaffold("সেটিংস", onBack) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("থিম", style = MaterialTheme.typography.titleMedium)
            listOf(ThemeMode.SYSTEM to "ফোনের মতো", ThemeMode.LIGHT to "লাইট", ThemeMode.DARK to "ডার্ক")
                .forEach { (mode, label) ->
                    Row(
                        Modifier.fillMaxWidth()
                            .selectable(selected = theme == mode, role = Role.RadioButton) { onTheme(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = theme == mode, onClick = null)
                        Text(label, Modifier.padding(start = 12.dp))
                    }
                }
            Text("সিস্টেম কিবোর্ড", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            val context = LocalContext.current
            OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }) {
                Text("১. কিবোর্ড চালু করুন")
            }
            OutlinedButton(onClick = { context.getSystemService(InputMethodManager::class.java).showInputMethodPicker() }) {
                Text("২. কিবোর্ড বেছে নিন")
            }
            Text("অ্যাপ সম্পর্কে", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Text("Font Converter Pro: অফলাইন বাংলা টাইপিং ও ফন্ট কনভার্টার।")
            Text("প্রাইভেসি", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Text(
                "অ্যাপের ইন্টারনেট পারমিশন নেই। আপনি নিজে শেয়ার না করলে কোনো লেখা অ্যাপের বাইরে যায় না। " +
                    "কপি করা লেখা ফোনের ক্লিপবোর্ডে থাকে।",
            )
        }
    }
}
