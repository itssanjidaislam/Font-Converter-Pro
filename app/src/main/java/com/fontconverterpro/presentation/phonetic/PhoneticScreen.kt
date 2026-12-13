package com.fontconverterpro.presentation.phonetic

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fontconverterpro.presentation.common.BackScaffold
import com.fontconverterpro.typing.dictionary.Dictionary

@Composable
fun PhoneticScreen(onBack: () -> Unit) {
    var roman by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val words = remember { Dictionary.load(context) }
    val bangla = remember(roman) { words.convert(roman) }
    val clipboard = LocalClipboardManager.current

    BackScaffold("ফোনেটিক টাইপিং", onBack) { padding ->
        Column(
            Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = roman,
                onValueChange = { roman = it },
                label = { Text("ইংরেজি অক্ষরে লিখুন") },
                placeholder = { Text("ami bangla likhi.") },
                // Capitals change the letter (O, T, D...), so autocorrect and auto-caps stay off.
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii,
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            )
            Card(Modifier.fillMaxWidth().heightIn(min = 140.dp)) {
                SelectionContainer {
                    Text(
                        bangla.ifEmpty { "বাংলা এখানে দেখা যাবে" },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = bangla.isNotEmpty(), onClick = { clipboard.setText(AnnotatedString(bangla)) }) {
                    Text("কপি")
                }
                OutlinedButton(
                    enabled = bangla.isNotEmpty(),
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, bangla)
                        context.startActivity(Intent.createChooser(send, null))
                    },
                ) { Text("শেয়ার") }
                TextButton(enabled = roman.isNotEmpty(), onClick = { roman = "" }) { Text("মুছুন") }
            }
            Text(
                "নিয়ম: O = ো, I = ী, U = ূ, T = ট, D = ড, N = ণ, Sh = ষ, rri = ৃ, rr = রেফ।\n" +
                    "যেমন: bhalObasi → ভালোবাসি, prrithibI → পৃথিবী",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
