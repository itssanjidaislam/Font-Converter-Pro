package com.fontconverterpro.keyboard.actions

import com.fontconverterpro.typing.phonetic.PhoneticEngine

/** Roman letters of the word being typed. Pure logic, no Android. */
class Composer(var lookup: (String) -> String? = { null }) {
    private val roman = StringBuilder()

    val isEmpty get() = roman.isEmpty()
    val raw get() = roman.toString()
    val bangla get() = lookup(raw) ?: PhoneticEngine.convert(raw)

    fun type(c: Char) { roman.append(c) }

    fun backspace() { if (roman.isNotEmpty()) roman.setLength(roman.length - 1) }

    fun clear() = roman.setLength(0)

    /** Alternatives for the current word: long vowels, ো, and the Roman text itself. */
    fun candidates(): List<String> {
        if (isEmpty) return emptyList()
        val variants = listOf(raw.replace('o', 'O'), raw.replace('i', 'I'), raw.replace('u', 'U'))
        return (listOf(bangla, PhoneticEngine.convert(raw)) + variants.map(PhoneticEngine::convert) + raw).distinct()
    }

    /** True for keys that belong to a phonetic word; anything else ends the word. */
    fun accepts(c: Char) = c in 'a'..'z' || c in 'A'..'Z' || c == ':' || c == '^' || c == '`'
}
