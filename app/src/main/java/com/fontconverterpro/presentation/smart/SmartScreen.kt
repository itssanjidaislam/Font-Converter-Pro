package com.fontconverterpro.presentation.smart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.fontconverterpro.conversion.Detector
import com.fontconverterpro.conversion.Script
import com.fontconverterpro.conversion.bijoy.BijoyConverter
import com.fontconverterpro.core.preferences.Fonts
import com.fontconverterpro.export.Exporter
import com.fontconverterpro.presentation.common.BackScaffold
import com.fontconverterpro.typing.dictionary.Dictionary

@Composable
fun SmartScreen(initial: String, onEdit: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var input by rememberSaveable { mutableStateOf(initial) }
    var chosen by rememberSaveable { mutableStateOf<Script?>(null) }
    var toBijoy by rememberSaveable { mutableStateOf(false) }
    val words = remember { Dictionary.load(context) }
    val source = chosen ?: Detector.detect(input)

    val unicode = remember(input, source) {
        when (source) {
            Script.UNICODE -> input
            Script.BIJOY -> BijoyConverter.toUnicode(input).text
            Script.ROMAN -> words.convert(input)
        }
    }
    val bijoy = remember(unicode, toBijoy) { if (toBijoy) BijoyConverter.toBijoy(unicode) else null }
    val output = bijoy?.text ?: unicode
    val bijoyFont = remember {
        Fonts.list(context).firstOrNull { it.name.contains("sutonny", ignoreCase = true) }
            ?.let { FontFamily(Fonts.typeface(context, it.name)) }
    }

    BackScaffold("যেকোনো লেখা বদলান", onBack) { padding ->
        Column(
            Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                input, { input = it }, Modifier.fillMaxWidth().heightIn(min = 130.dp),
                label = { Text("লেখা পেস্ট করুন") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { input = clipboard.getText()?.text.orEmpty(); chosen = null }) { Text("পেস্ট") }
                TextButton(onClick = { input = ""; chosen = null }, enabled = input.isNotEmpty()) { Text("মুছুন") }
            }
            Text("যে ধরনের লেখা দিলেন" + if (chosen == null) " (নিজে ধরা হয়েছে)" else "")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Script.UNICODE to "ইউনিকোড", Script.BIJOY to "Bijoy", Script.ROMAN to "রোমান").forEach { (script, label) ->
                    FilterChip(selected = source == script, onClick = { chosen = script }, label = { Text(label) })
                }
            }
            Text("যে রূপে চান")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !toBijoy, onClick = { toBijoy = false }, label = { Text("ইউনিকোড") })
                FilterChip(selected = toBijoy, onClick = { toBijoy = true }, label = { Text("Bijoy") })
            }
            if (bijoy != null && bijoy.unsupported.isNotEmpty()) Text(
                "বদলানো যায়নি: ${bijoy.unsupported.joinToString(" ")}", color = MaterialTheme.colorScheme.error,
            )
            Card(Modifier.fillMaxWidth().heightIn(min = 130.dp)) {
                SelectionContainer {
                    Text(
                        output,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = if (toBijoy) bijoyFont else null),
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = input.isNotEmpty(), onClick = { clipboard.setText(AnnotatedString(output)) }) { Text("কপি") }
                OutlinedButton(enabled = input.isNotEmpty(), onClick = { Exporter.shareText(context, output) }) { Text("শেয়ার") }
                TextButton(enabled = input.isNotEmpty(), onClick = { onEdit(unicode) }) { Text("এডিটরে খুলুন") }
            }
        }
    }
}
