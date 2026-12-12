package com.fontconverterpro.typing.phonetic

/** Rule-based Roman -> Bengali parser (Avro-style). Longest match wins. No Android dependency. */
object PhoneticEngine {
    private const val HASANTA = "্"

    private val consonants = mapOf(
        "k" to "ক", "kh" to "খ", "g" to "গ", "gh" to "ঘ", "Ng" to "ঙ",
        "c" to "চ", "ch" to "ছ", "j" to "জ", "jh" to "ঝ", "J" to "জ", "NG" to "ঞ",
        "T" to "ট", "Th" to "ঠ", "D" to "ড", "Dh" to "ঢ", "N" to "ণ",
        "t" to "ত", "th" to "থ", "d" to "দ", "dh" to "ধ", "n" to "ন",
        "p" to "প", "ph" to "ফ", "f" to "ফ", "b" to "ব", "bh" to "ভ", "v" to "ভ", "m" to "ম",
        "z" to "য", "r" to "র", "l" to "ল", "sh" to "শ", "S" to "শ", "Sh" to "ষ", "s" to "স", "h" to "হ",
        "R" to "ড়", "Rh" to "ঢ়", "q" to "ক",
        "kkh" to "ক্ষ", "gg" to "জ্ঞ", "x" to "ক্স",
    )

    /** independent form to dependent sign */
    private val vowels = mapOf(
        "a" to ("আ" to "া"), "i" to ("ই" to "ি"), "I" to ("ঈ" to "ী"), "ee" to ("ঈ" to "ী"),
        "u" to ("উ" to "ু"), "oo" to ("উ" to "ু"), "U" to ("ঊ" to "ূ"), "rri" to ("ঋ" to "ৃ"),
        "e" to ("এ" to "ে"), "OI" to ("ঐ" to "ৈ"), "O" to ("ও" to "ো"), "OU" to ("ঔ" to "ৌ"),
    )

    private val marks = mapOf("ng" to "ং", ":" to "ঃ", "^" to "ঁ", "t``" to "ৎ", ",," to HASANTA, "$" to "৳")

    /** Consonant pairs that join into a conjunct; other pairs stay separate (amra -> আমরা). */
    private val conjuncts = ("কক কট কত কব কম কর কল কস গধ গন গব গম গর গল ঘন ঘর ঙক ঙখ ঙগ ঙঘ চচ চছ জজ জঝ জঞ জব জর " +
        "ঞচ ঞছ ঞজ ঞঝ টট টব টর ডড ডর ণট ণঠ ণড ণঢ ণণ ণব ণম তত তথ তন তব তম তর থব থর দগ দঘ দদ দধ দব দভ দম দর " +
        "ধন ধব ধর নট নঠ নড নত নথ নদ নধ নন নব নম নস পট পত পন পপ পর পল পস ফর ফল বজ বদ বধ বব বর বল ভর ভল " +
        "মন মপ মফ মব মভ মম মল লক লগ লট লড লপ লব লম লল শচ শছ শন শব শম শর শল ষক ষট ষঠ ষণ ষপ ষফ ষম " +
        "সক সখ সট সত সথ সন সপ সফ সব সম সর সল হণ হন হব হম হর হল").split(" ").toSet()

    private const val CASE_SENSITIVE = "OIUNTDRSZJ"
    private val maxToken = 3

    private enum class Last { OTHER, CONSONANT, VOWEL }

    fun convert(input: String): String {
        val text = input.map { if (it in 'A'..'Z' && it !in CASE_SENSITIVE) it.lowercaseChar() else it }.joinToString("")
        val out = StringBuilder()
        var last = Last.OTHER
        var i = 0

        fun known(t: String) = t in consonants || t in vowels || t in marks ||
            t == "o" || t == "y" || t == "w" || t == "Z" || t == "rr"

        while (i < text.length) {
            val token = (minOf(maxToken, text.length - i) downTo 1)
                .map { text.substring(i, i + it) }
                .firstOrNull(::known)
            val c = text[i]
            when {
                token == null -> {
                    val decimal = c == '.' && text.getOrNull(i - 1)?.isAsciiDigit() == true &&
                        text.getOrNull(i + 1)?.isAsciiDigit() == true
                    when {
                        c.isAsciiDigit() -> out.append('০' + (c - '0'))
                        c == '.' && text.getOrNull(i + 1) == '.' -> { out.append('.'); i++ }
                        c == '.' && !decimal -> out.append('।')
                        c == '`' -> Unit // separator: stops two letters from combining
                        else -> out.append(c)
                    }
                    last = Last.OTHER
                }
                token == "o" -> {
                    // After a consonant 'o' is the unwritten inherent vowel.
                    if (last == Last.VOWEL) out.append('ও') else if (last == Last.OTHER) out.append('অ')
                    last = Last.VOWEL
                }
                token == "rr" -> {
                    val next = text.getOrNull(i + 2)?.toString()
                    if (last != Last.CONSONANT && next != null && next in consonants) {
                        out.append("র").append(HASANTA) // reph
                        last = Last.OTHER
                    } else {
                        out.append("রর")
                        last = Last.CONSONANT
                    }
                }
                token == "y" || token == "Z" -> {
                    if (last == Last.CONSONANT) out.append(HASANTA).append('য') else out.append("য়")
                    last = Last.CONSONANT
                }
                token == "w" -> {
                    if (last == Last.CONSONANT) {
                        out.append(HASANTA).append('ব')
                        last = Last.CONSONANT
                    } else {
                        out.append('ও')
                        last = Last.VOWEL
                    }
                }
                token in vowels -> {
                    val (independent, sign) = vowels.getValue(token)
                    out.append(if (last == Last.CONSONANT) sign else independent)
                    last = Last.VOWEL
                }
                token in marks -> {
                    out.append(marks.getValue(token))
                    last = Last.OTHER
                }
                else -> {
                    val letter = consonants.getValue(token)
                    if (last == Last.CONSONANT && "${out.last()}${letter.first()}" in conjuncts) out.append(HASANTA)
                    out.append(letter)
                    last = Last.CONSONANT
                }
            }
            i += token?.length ?: 1
        }
        return out.toString()
    }

    private fun Char.isAsciiDigit() = this in '0'..'9'
}
