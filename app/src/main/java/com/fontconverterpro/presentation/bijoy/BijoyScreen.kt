package com.fontconverterpro.presentation.bijoy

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
import com.fontconverterpro.conversion.bijoy.BijoyConverter
import com.fontconverterpro.core.preferences.Fonts
import com.fontconverterpro.export.Exporter
import com.fontconverterpro.presentation.common.BackScaffold

@Composable
fun BijoyScreen(toUnicode: Boolean, onBack: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val result = remember(input) {
        if (toUnicode) BijoyConverter.toUnicode(input) else BijoyConverter.toBijoy(input)
    }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    // Bijoy output is only readable with a Bijoy font the user imported.
    val bijoyFont = remember {
        Fonts.list(context).firstOrNull { it.name.contains("sutonny", ignoreCase = true) }
            ?.let { FontFamily(Fonts.typeface(context, it.name)) }
    }
    val inputFont = if (toUnicode) bijoyFont else null
    val outputFont = if (toUnicode) null else bijoyFont

    BackScaffold(if (toUnicode) "Bijoy → Unicode" else "Unicode → Bijoy", onBack) { padding ->
        Column(
            Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                input, { input = it }, Modifier.fillMaxWidth().heightIn(min = 140.dp),
                label = { Text(if (toUnicode) "Bijoy লেখা পেস্ট করুন" else "ইউনিকোড বাংলা লিখুন") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = inputFont),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { input += clipboard.getText()?.text.orEmpty() }) { Text("পেস্ট") }
                Button(enabled = input.isNotEmpty(), onClick = { clipboard.setText(AnnotatedString(result.text)) }) {
                    Text("ফল কপি")
                }
                TextButton(enabled = input.isNotEmpty(), onClick = { Exporter.shareText(context, result.text) }) { Text("শেয়ার") }
                TextButton(enabled = input.isNotEmpty(), onClick = { input = "" }) { Text("মুছুন") }
            }
            if (result.unsupported.isNotEmpty()) Text(
                "এই অক্ষরগুলো বদলানো যায়নি, আগের মতোই আছে: ${result.unsupported.joinToString(" ")}",
                color = MaterialTheme.colorScheme.error,
            )
            Card(Modifier.fillMaxWidth().heightIn(min = 140.dp)) {
                SelectionContainer {
                    Text(
                        result.text,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = outputFont),
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            Text(
                "শুধু বাংলা অংশ দিন; ইংরেজি অক্ষরও Bijoy কোড হিসেবে ধরা হয়। দরকারি কাজে ফল মিলিয়ে নিন। " +
                    "Bijoy লেখা ঠিকভাবে দেখতে Font Manager-এ নিজের SutonnyMJ ফন্ট যোগ করুন।",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
