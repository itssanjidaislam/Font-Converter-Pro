package com.fontconverterpro.typing.dictionary

import android.content.Context
import java.io.File

/** Built-in starter words plus the user's own, which take priority. */
object Dictionary {
    private fun file(context: Context) = File(context.filesDir, "userdict.txt")

    fun userWords(context: Context): Map<String, String> =
        file(context).let { if (it.exists()) WordList.parse(it.readLines()) else emptyMap() }

    fun load(context: Context): WordList {
        val builtIn = context.assets.open("words.txt").bufferedReader().use { it.readText() }
        return WordList(WordList.parse(builtIn.split(Regex("\\s+"))) + userWords(context))
    }

    fun save(context: Context, words: Map<String, String>) {
        file(context).writeText(words.entries.joinToString("\n") { "${it.key}=${it.value}" })
    }
}
