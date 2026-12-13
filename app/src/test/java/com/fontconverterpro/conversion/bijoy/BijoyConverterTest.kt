package com.fontconverterpro.conversion.bijoy

import org.junit.Assert.assertEquals
import org.junit.Test

class BijoyConverterTest {
    private val pairs = listOf(
        "আমি" to "Avwg", "বাংলা" to "evsjv", "আমার" to "Avgvi", "দেশ" to "†`k", "কর্ম" to "Kg©",
        "আনন্দ" to "Avb›`", "প্রথম" to "cÖ_g", "ভালোবাসি" to "fv‡jvevwm", "ক্ষ" to "¶",
    )

    @Test fun knownWords() = pairs.forEach { (unicode, bijoy) ->
        assertEquals(unicode, bijoy, BijoyConverter.toBijoy(unicode).text)
        assertEquals(bijoy, unicode, BijoyConverter.toUnicode(bijoy).text)
    }

    @Test fun roundTrip() = listOf(
        "আমি বাংলা লিখতে ভালোবাসি।", "বাংলাদেশ একটি স্বাধীন দেশ।", "ক্ষ, জ্ঞ, ত্র, শ্র, ক্র, গ্র, প্র, স্ত, ন্দ, র্ক।",
        "কীভাবে, বাংলা, পৃথিবী, স্বাধীনতা, বিশ্ববিদ্যালয়।", "সর্বোচ্চ কর্তৃপক্ষ ২০২৬", "গুরু চাঁদ বৌমা শৈশব",
    ).forEach { assertEquals(it, BijoyConverter.toUnicode(BijoyConverter.toBijoy(it).text).text) }

    @Test fun nuktaLettersTakePreBaseVowels() {
        assertEquals("cwo", BijoyConverter.toBijoy("পড়ি").text)
        assertEquals("cwo", BijoyConverter.toBijoy("পড\u09BCি").text)
        assertEquals("†q", BijoyConverter.toBijoy("য়ে").text)
    }

    @Test fun unsupportedIsKeptAndReported() {
        val result = BijoyConverter.toBijoy("ৰ ক")
        assertEquals("ৰ K", result.text)
        assertEquals(setOf('ৰ'), result.unsupported)
    }
}
