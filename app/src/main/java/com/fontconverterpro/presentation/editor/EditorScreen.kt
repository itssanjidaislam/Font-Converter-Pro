package com.fontconverterpro.presentation.editor

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fontconverterpro.core.preferences.FontChoice
import com.fontconverterpro.core.preferences.Fonts
import com.fontconverterpro.core.preferences.fontChoice
import com.fontconverterpro.core.utilities.TextStats
import com.fontconverterpro.export.Exporter
import com.fontconverterpro.export.Format
import com.fontconverterpro.presentation.common.BackScaffold
import com.fontconverterpro.typing.phonetic.PhoneticEngine

@Composable
fun EditorScreen(documentId: Long, onBack: () -> Unit) {
    val model: EditorViewModel = viewModel()
    LaunchedEffect(documentId) { model.load(documentId) }

    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) model.saveNow()
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            model.saveNow()
            owner.lifecycle.removeObserver(observer)
        }
    }

    val choiceFlow = remember { context.applicationContext.fontChoice() }
    val choice by choiceFlow.collectAsState(FontChoice())
    val typeface = remember(choice.name) { Fonts.typeface(context, choice.name) }
    var phonetic by rememberSaveable { mutableStateOf("") }
    var find by rememberSaveable { mutableStateOf("") }
    var replacement by rememberSaveable { mutableStateOf("") }
    var panel by rememberSaveable { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    var pendingFormat by rememberSaveable { mutableStateOf(Format.TXT) }

    fun report(result: Result<Unit>, done: String) = Toast.makeText(
        context, if (result.isSuccess) done else "ব্যর্থ: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT,
    ).show()

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null) report(runCatching {
            context.contentResolver.openOutputStream(uri, "wt")!!.use {
                Exporter.write(pendingFormat, model.value.text, typeface, it)
            }
        }, "সংরক্ষণ হয়েছে")
    }

    BackScaffold(model.title, onBack) { padding ->
        Column(Modifier.padding(padding).imePadding().fillMaxSize().padding(horizontal = 12.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                TextButton(onClick = model::undo, enabled = model.canUndo) { Text("Undo") }
                TextButton(onClick = model::redo, enabled = model.canRedo) { Text("Redo") }
                TextButton(onClick = { panel = if (panel == "phonetic") "" else "phonetic" }) { Text("ফোনেটিক") }
                TextButton(onClick = { panel = if (panel == "find") "" else "find" }) { Text("খুঁজুন") }
                TextButton(onClick = model::selectAll) { Text("সব বাছুন") }
                TextButton(onClick = { panel = if (panel == "export") "" else "export" }) { Text("এক্সপোর্ট") }
                TextButton(onClick = { confirmClear = true }, enabled = model.value.text.isNotEmpty()) { Text("মুছুন") }
            }
            when (panel) {
                "phonetic" -> {
                    OutlinedTextField(
                        phonetic, { phonetic = it }, Modifier.fillMaxWidth(),
                        label = { Text("ইংরেজি অক্ষরে: ${PhoneticEngine.convert(phonetic)}") },
                    )
                    TextButton(
                        onClick = { model.insert(PhoneticEngine.convert(phonetic) + " "); phonetic = "" },
                        enabled = phonetic.isNotEmpty(),
                    ) { Text("লেখায় বসান") }
                }
                "find" -> {
                    val count = if (find.isEmpty()) 0 else model.value.text.split(find).size - 1
                    OutlinedTextField(find, { find = it }, Modifier.fillMaxWidth(), label = { Text("খুঁজুন ($count)") })
                    OutlinedTextField(replacement, { replacement = it }, Modifier.fillMaxWidth(), label = { Text("বদলে দিন") })
                    TextButton(
                        onClick = { model.replaceText(model.value.text.replace(find, replacement)) },
                        enabled = count > 0,
                    ) { Text("সব বদলান") }
                }
                "export" -> {
                    Format.entries.forEach { format ->
                        Row {
                            TextButton(onClick = {
                                pendingFormat = format
                                export.launch("${Exporter.safeName(model.title)}.${format.extension}")
                            }) { Text("${format.name} সেভ") }
                            TextButton(onClick = {
                                report(runCatching {
                                    Exporter.shareFile(context, model.title, format, model.value.text, typeface)
                                }, "শেয়ার")
                            }) { Text("${format.name} শেয়ার") }
                        }
                    }
                    TextButton(onClick = { Exporter.shareText(context, model.value.text) }) { Text("লেখা শেয়ার") }
                }
            }
            OutlinedTextField(
                value = model.value,
                onValueChange = model::edit,
                enabled = model.loaded,
                textStyle = TextStyle(
                    fontSize = choice.size.sp,
                    fontFamily = FontFamily(typeface),
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                placeholder = { Text("এখানে লিখুন") },
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
            val text = model.value.text
            Text(
                "অক্ষর ${TextStats.characters(text)} · শব্দ ${TextStats.words(text)} · লাইন ${TextStats.lines(text)} · অটো-সেভ চালু",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
    }

    if (confirmClear) AlertDialog(
        onDismissRequest = { confirmClear = false },
        title = { Text("সব লেখা মুছবেন?") },
        text = { Text("Undo দিয়ে ফেরত আনা যাবে।") },
        confirmButton = { TextButton(onClick = { model.replaceText(""); confirmClear = false }) { Text("মুছুন") } },
        dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("থাক") } },
    )
}
