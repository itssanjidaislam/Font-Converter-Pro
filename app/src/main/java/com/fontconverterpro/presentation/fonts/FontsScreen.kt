package com.fontconverterpro.presentation.fonts

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fontconverterpro.core.preferences.FontChoice
import com.fontconverterpro.core.preferences.Fonts
import com.fontconverterpro.core.preferences.fontChoice
import com.fontconverterpro.core.preferences.saveFontChoice
import com.fontconverterpro.presentation.common.BackScaffold
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val SAMPLE = "আমি বাংলা লিখতে ভালোবাসি। ক্ষ জ্ঞ ত্র শ্র র্ক"

@Composable
fun FontsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val flow = remember { context.applicationContext.fontChoice() }
    val choice by flow.collectAsState(FontChoice())
    var fonts by remember { mutableStateOf(Fonts.list(context).map { it.name }) }
    fun save(new: FontChoice) = scope.launch { context.applicationContext.saveFontChoice(new) }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching { Fonts.import(context, uri) }
            .onSuccess { fonts = Fonts.list(context).map { it.name } }
            .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_LONG).show() }
    }

    BackScaffold("ফন্ট ম্যানেজার", onBack) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("লেখার সাইজ: ${choice.size}")
            Slider(
                value = choice.size.toFloat(),
                onValueChange = { save(choice.copy(size = it.roundToInt())) },
                valueRange = 12f..36f,
            )
            Button(onClick = { pick.launch(arrayOf("*/*")) }) { Text("ফন্ট যোগ করুন (TTF/OTF)") }
            (listOf("") + fonts).forEach { name ->
                val family = remember(name, fonts) { FontFamily(Fonts.typeface(context, name)) }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = choice.name == name, onClick = { save(choice.copy(name = name)) })
                            Text(name.ifEmpty { "ফোনের ডিফল্ট" }, Modifier.weight(1f))
                            if (name.isNotEmpty()) TextButton(onClick = {
                                Fonts.delete(context, name)
                                fonts = Fonts.list(context).map { it.name }
                                if (choice.name == name) save(choice.copy(name = ""))
                            }) { Text("মুছুন") }
                        }
                        Text(SAMPLE, fontFamily = family, fontSize = choice.size.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }
            Text(
                "নিজের ব্যবহারের অনুমতি আছে এমন ফন্টই যোগ করুন। এগুলো শুধু এই অ্যাপে কাজ করবে, ফোনের সিস্টেম ফন্ট হবে না।",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
