package com.fontconverterpro.presentation.settings

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import com.fontconverterpro.R
import android.content.Intent
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.fontconverterpro.presentation.common.CommunityLinks

@Composable
fun SettingsScreen(theme: ThemeMode, onTheme: (ThemeMode) -> Unit, go: (String) -> Unit, onBack: () -> Unit) {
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
            val prefs = remember { context.getSharedPreferences("keyboard", Context.MODE_PRIVATE) }
            listOf("bangla" to "কিবোর্ড বাংলায় খুলবে", "vibrate" to "কী চাপলে কাঁপবে").forEach { (key, label) ->
                var on by remember { mutableStateOf(prefs.getBoolean(key, true)) }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, Modifier.weight(1f))
                    Switch(checked = on, onCheckedChange = { on = it; prefs.edit().putBoolean(key, it).apply() })
                }
            }
            OutlinedButton(onClick = { go("dictionary") }) { Text("আমার অভিধান") }
            OutlinedButton(onClick = { go("fonts") }) { Text("ফন্ট ও লেখার সাইজ") }
            Text("লেখা সবসময় নিজে থেকে সেভ হয়। অ্যাপ আনইনস্টল করলে সেগুলো মুছে যায়।")
            Text("অ্যাপ সম্পর্কে", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Image(painterResource(R.drawable.etc_logo), contentDescription = null, modifier = Modifier.size(96.dp))
            Text("Font Converter Pro: অফলাইন বাংলা টাইপিং ও ফন্ট কনভার্টার। সম্পূর্ণ ফ্রি।\nEmam Unique Tech Community")
            Text("আমাদের সাথে থাকুন", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            CommunityLinks()
            Text("প্রাইভেসি", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Text(
                "অ্যাপের ইন্টারনেট পারমিশন নেই। আপনি নিজে শেয়ার না করলে কোনো লেখা অ্যাপের বাইরে যায় না। " +
                    "কপি করা লেখা ফোনের ক্লিপবোর্ডে থাকে।",
            )
        }
    }
}
