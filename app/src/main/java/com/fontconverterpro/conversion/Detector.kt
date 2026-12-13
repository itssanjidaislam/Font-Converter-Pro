package com.fontconverterpro.conversion

enum class Script { UNICODE, BIJOY, ROMAN }

/** A guess about pasted text. The screen lets the user override it. */
object Detector {
    private const val BIJOY_SIGNS = "†‡ˆ‰©¨ª«¬®¯°±²³´µ¶·¸»¼½¾ÁÂÃÄÆÈÉËÌÎÏ×ØÙÛÜÝÞßàãäåéíïðòóôõ÷ùûüýþÿš›œ„…|"

    fun detect(text: String): Script = when {
        text.any { it in 'ঀ'..'৿' } -> Script.UNICODE
        text.any { it in BIJOY_SIGNS } -> Script.BIJOY
        // Bijoy writes া as v, so ordinary Bijoy text has many words with v after a capital or mid-word.
        Regex("\\b(Avwg|evsjv|Avgvi|Kiv|Kwi)").containsMatchIn(text) -> Script.BIJOY
        else -> Script.ROMAN
    }
}
