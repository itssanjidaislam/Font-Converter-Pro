package com.fontconverterpro.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fontconverterpro.R
import com.fontconverterpro.core.database.AppDatabase

private data class Feature(val icon: ImageVector, val title: String, val hint: String, val onClick: () -> Unit)

private val Gold = Color(0xFFF4A900)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(go: (String) -> Unit, create: () -> Unit, open: (Long) -> Unit) {
    val context = LocalContext.current
    val documents by remember { AppDatabase.get(context).all() }.collectAsState(emptyList())
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName

    val convert = listOf(
        Feature(HomeIcons.toUnicode, "Bijoy → Unicode", "পুরনো লেখা ঠিক করুন") { go("toUnicode") },
        Feature(HomeIcons.toBijoy, "Unicode → Bijoy", "ছাপার কাজের জন্য") { go("toBijoy") },
    )
    val write = listOf(
        Feature(HomeIcons.newDocument, "নতুন লেখা", "বাংলা এডিটর", create),
        Feature(HomeIcons.phonetic, "ফোনেটিক টাইপিং", "ami → আমি") { go("phonetic") },
        Feature(HomeIcons.folder, "আমার লেখা", "সেভ করা সব লেখা") { go("documents") },
        Feature(HomeIcons.keyboard, "কিবোর্ড চালু করুন", "সব অ্যাপে বাংলা লিখুন") { go("settings") },
        Feature(HomeIcons.font, "ফন্ট", "ফন্ট ও লেখার সাইজ") { go("fonts") },
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Font Converter Pro", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { go("settings") }) { Icon(Icons.Filled.Settings, contentDescription = "সেটিংস") }
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            wide {
                Row(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF0B0B0C), Color(0xFF3A2A05))), RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(painterResource(R.drawable.etc_logo), contentDescription = null, modifier = Modifier.size(64.dp))
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Emam Unique Tech Community", color = Gold, style = MaterialTheme.typography.titleMedium)
                        Text("ফ্রি · ইন্টারনেট ছাড়াই · $version", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            wide {
                Card(onClick = { go("smart") }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.background(Gold).fillMaxWidth().padding(18.dp)) {
                        Text("যেকোনো লেখা বদলান", color = Color(0xFF141000), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("পেস্ট করুন, অ্যাপ নিজেই ধরন চিনবে", color = Color(0xFF141000))
                    }
                }
            }
            heading("রূপান্তর")
            items(convert) { FeatureCard(it) }
            heading("লেখালেখি")
            items(write) { FeatureCard(it) }
            if (documents.isNotEmpty()) {
                heading("সাম্প্রতিক লেখা")
                wide {
                    Column {
                        documents.take(3).forEach { TextButton(onClick = { open(it.id) }) { Text(it.title) } }
                    }
                }
            }
        }
    }
}

private fun LazyGridScope.wide(content: @Composable () -> Unit) = item(span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.heading(text: String) = wide {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun FeatureCard(feature: Feature) {
    Card(onClick = feature.onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 128.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), Alignment.Center) {
                Icon(feature.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(feature.title, style = MaterialTheme.typography.titleSmall)
            Text(feature.hint, style = MaterialTheme.typography.bodySmall)
        }
    }
}
