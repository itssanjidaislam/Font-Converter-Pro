package com.fontconverterpro.presentation.documents

import android.text.format.DateUtils
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fontconverterpro.core.database.AppDatabase
import com.fontconverterpro.core.database.Document
import com.fontconverterpro.export.Exporter
import com.fontconverterpro.presentation.common.BackScaffold
import kotlinx.coroutines.launch

@Composable
fun DocumentsScreen(onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.get(context) }
    val all by remember { dao.all() }.collectAsState(null)
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    var byTitle by rememberSaveable { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Document?>(null) }
    var deleting by remember { mutableStateOf<Document?>(null) }

    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val now = System.currentTimeMillis()
                dao.insert(Document(title = "ইমপোর্ট করা লেখা", content = Exporter.read(context, uri), created = now, updated = now))
            }.onSuccess(onOpen).onFailure {
                Toast.makeText(context, "খোলা যায়নি: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val shown = all.orEmpty()
        .filter { it.title.contains(query, true) || it.content.contains(query, true) }
        .let { list -> if (byTitle) list.sortedBy { it.title.lowercase() } else list }

    BackScaffold("সংরক্ষিত লেখা", onBack) { padding ->
        LazyColumn(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            item {
                OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("খুঁজুন") })
                Row {
                    TextButton(onClick = { byTitle = !byTitle }) { Text(if (byTitle) "সাজানো: নাম" else "সাজানো: নতুন আগে") }
                    TextButton(onClick = { import.launch(arrayOf("text/plain", com.fontconverterpro.export.Format.DOCX.mime)) }) {
                        Text("TXT/DOCX ইমপোর্ট")
                    }
                }
                Text(
                    "অ্যাপ মুছলে বা ডেটা ক্লিয়ার করলে এসব লেখা হারাবে। দরকারি লেখা এক্সপোর্ট করে রাখুন।",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (all != null && shown.isEmpty()) Text("কোনো লেখা পাওয়া যায়নি।", Modifier.padding(24.dp))
            }
            items(shown, key = { it.id }) { document ->
                Card(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpen(document.id) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(document.title, style = MaterialTheme.typography.titleMedium)
                        Text(document.content.take(200), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            DateUtils.getRelativeTimeSpanString(document.updated).toString(),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row {
                            TextButton(onClick = { renaming = document }) { Text("নাম বদল") }
                            TextButton(onClick = {
                                scope.launch {
                                    val now = System.currentTimeMillis()
                                    dao.insert(document.copy(id = 0, title = "${document.title} (কপি)", created = now, updated = now))
                                }
                            }) { Text("কপি") }
                            TextButton(onClick = { deleting = document }) { Text("মুছুন") }
                        }
                    }
                }
            }
        }
    }

    renaming?.let { document ->
        var title by remember(document.id) { mutableStateOf(document.title) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            title = { Text("নাম বদল") },
            text = { OutlinedTextField(title, { title = it }, singleLine = true) },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    scope.launch { dao.rename(document.id, title.trim(), System.currentTimeMillis()) }
                    renaming = null
                }) { Text("রাখুন") }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("থাক") } },
        )
    }
    deleting?.let { document ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("মুছে ফেলবেন?") },
            text = { Text("\"${document.title}\" আর ফেরত আনা যাবে না।") },
            confirmButton = {
                TextButton(onClick = { scope.launch { dao.delete(document.id) }; deleting = null }) { Text("মুছুন") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("থাক") } },
        )
    }
}
