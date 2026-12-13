package com.fontconverterpro.typing.dictionary

import com.fontconverterpro.typing.phonetic.PhoneticEngine

/** Whole-word overrides on top of the rules. Keys are lower-case Roman. */
class WordList(private val words: Map<String, String>) {
    /** A word typed with capitals is deliberate spelling, so it is left to the rules. */
    fun lookup(roman: String): String? = if (roman.any { it.isUpperCase() }) null else words[roman]

    fun convert(text: String): String =
        Regex("[A-Za-z]+|[^A-Za-z]+").findAll(text).joinToString("") { match ->
            lookup(match.value) ?: match.value
        }.let { PhoneticEngine.convert(it) }

    companion object {
        fun parse(lines: List<String>): Map<String, String> = lines.mapNotNull {
            val parts = it.split('=', limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                parts[0].trim().lowercase() to parts[1].trim()
            } else null
        }.toMap()
    }
}
