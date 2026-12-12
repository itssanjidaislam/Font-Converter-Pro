package com.fontconverterpro.presentation.home

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class Feature(val icon: ImageVector, val title: String, val hint: String, val onClick: (() -> Unit)? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onPhonetic: () -> Unit, onSettings: () -> Unit) {
    val features = listOf(
        Feature(HomeIcons.phonetic, "Phonetic", "ami → আমি", onPhonetic),
        Feature(HomeIcons.newDocument, "New Document", "নতুন লেখা"),
        Feature(HomeIcons.keyboard, "Bengali Typing", "বাংলা এডিটর"),
        Feature(HomeIcons.folder, "Saved Documents", "সংরক্ষিত লেখা"),
        Feature(HomeIcons.toUnicode, "Bijoy → Unicode", "পুরনো লেখা বদলান"),
        Feature(HomeIcons.toBijoy, "Unicode → Bijoy", "প্রেসের জন্য"),
        Feature(HomeIcons.font, "Font Manager", "ফন্ট ও সাইজ"),
    )
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Font Converter Pro", color = MaterialTheme.colorScheme.primary) },
                actions = {
                    IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, contentDescription = "সেটিংস") }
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
                Text("বাংলা লেখা, সহজে · সংস্করণ $version", style = MaterialTheme.typography.bodyLarge)
            }
            items(features) { FeatureCard(it) }
        }
    }
}

@Composable
private fun FeatureCard(feature: Feature) {
    val enabled = feature.onClick != null
    Card(
        onClick = { feature.onClick?.invoke() },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 124.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(feature.icon, contentDescription = null)
            Text(feature.title, style = MaterialTheme.typography.titleSmall)
            Text(if (enabled) feature.hint else "শীঘ্রই আসছে", style = MaterialTheme.typography.bodySmall)
        }
    }
}
