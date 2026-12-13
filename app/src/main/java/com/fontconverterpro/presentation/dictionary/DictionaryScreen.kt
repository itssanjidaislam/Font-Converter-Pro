package com.fontconverterpro.presentation.dictionary

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.fontconverterpro.presentation.common.BackScaffold
import com.fontconverterpro.typing.dictionary.Dictionary

@Composable
fun DictionaryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var words by remember { mutableStateOf(Dictionary.userWords(context)) }
    var roman by rememberSaveable { mutableStateOf("") }
    var bangla by rememberSaveable { mutableStateOf("") }
    fun store(new: Map<String, String>) {
        words = new
        Dictionary.save(context, new)
    }

    BackScaffold("আমার অভিধান", onBack) { padding ->
        LazyColumn(Modifier.padding(padding).imePadding().padding(horizontal = 16.dp)) {
            item {
                Text("ইংরেজিতে যা লিখবেন আর বাংলায় যা চান, দুটো দিন।")
                OutlinedTextField(roman, { roman = it.filter { c -> c in 'a'..'z' || c in 'A'..'Z' }.lowercase() },
                    Modifier.fillMaxWidth(), label = { Text("ইংরেজিতে") }, singleLine = true)
                OutlinedTextField(bangla, { bangla = it }, Modifier.fillMaxWidth(), label = { Text("বাংলায়") }, singleLine = true)
                Button(
                    enabled = roman.isNotBlank() && bangla.isNotBlank(),
                    onClick = { store(words + (roman to bangla.trim())); roman = ""; bangla = "" },
                ) { Text("যোগ করুন") }
            }
            items(words.entries.sortedBy { it.key }.toList(), key = { it.key }) { (key, value) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("$key → $value", Modifier.weight(1f))
                    TextButton(onClick = { store(words - key) }) { Text("মুছুন") }
                }
            }
        }
    }
}
