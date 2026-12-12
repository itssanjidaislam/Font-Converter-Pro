package com.fontconverterpro.core.utilities

import java.text.BreakIterator

object TextStats {
    /** User-visible characters: a consonant with its vowel sign counts once. */
    fun characters(text: String): Int {
        val it = BreakIterator.getCharacterInstance()
        it.setText(text)
        var n = 0
        while (it.next() != BreakIterator.DONE) n++
        return n
    }

    fun words(text: String): Int = text.split(Regex("[\\s।,;:!?]+")).count { it.isNotEmpty() }

    fun lines(text: String): Int = if (text.isEmpty()) 0 else text.count { it == '\n' } + 1
}
