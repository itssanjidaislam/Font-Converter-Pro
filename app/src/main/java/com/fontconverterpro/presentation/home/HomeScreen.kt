package com.fontconverterpro.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.fontconverterpro.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.fontconverterpro.core.database.AppDatabase
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class Feature(val icon: ImageVector, val title: String, val hint: String, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(go: (String) -> Unit, create: () -> Unit, open: (Long) -> Unit) {
    val features = listOf(
        Feature(HomeIcons.toUnicode, "যেকোনো লেখা বদলান", "পেস্ট করুন, নিজে ধরবে") { go("smart") },
        Feature(HomeIcons.phonetic, "Phonetic", "ami → আমি") { go("phonetic") },
        Feature(HomeIcons.newDocument, "New Document", "নতুন লেখা", create),
        Feature(HomeIcons.keyboard, "Bengali Typing", "বাংলা এডিটর", create),
        Feature(HomeIcons.folder, "Saved Documents", "সংরক্ষিত লেখা") { go("documents") },
        Feature(HomeIcons.toUnicode, "Bijoy → Unicode", "পুরনো লেখা বদলান") { go("toUnicode") },
        Feature(HomeIcons.toBijoy, "Unicode → Bijoy", "প্রেসের জন্য") { go("toBijoy") },
        Feature(HomeIcons.font, "Font Manager", "ফন্ট ও সাইজ") { go("fonts") },
        Feature(HomeIcons.keyboard, "কিবোর্ড ও সেটিংস", "চালু করুন, থিম, অভিধান") { go("settings") },
    )
    val context = LocalContext.current
    val documents by remember { AppDatabase.get(context).all() }.collectAsState(emptyList())
    val recent = documents.take(3)
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Font Converter Pro", color = MaterialTheme.colorScheme.primary) },
                actions = {
                    IconButton(onClick = { go("settings") }) { Icon(Icons.Filled.Settings, contentDescription = "সেটিংস") }
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            modifier = Modifier.padding(padding).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.etc_logo), contentDescription = null, modifier = Modifier.size(52.dp))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Emam Unique Tech Community", style = MaterialTheme.typography.titleSmall)
                        Text("বাংলা লেখা, সহজে · সংস্করণ $version", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            items(features) { FeatureCard(it) }
            if (recent.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text("Recent Documents", style = MaterialTheme.typography.titleMedium)
                    recent.forEach { document ->
                        TextButton(onClick = { open(document.id) }) { Text(document.title) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(feature: Feature) {
    Card(onClick = feature.onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 124.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(feature.icon, contentDescription = null)
            Text(feature.title, style = MaterialTheme.typography.titleSmall)
            Text(feature.hint, style = MaterialTheme.typography.bodySmall)
        }
    }
}
