package com.fontconverterpro.conversion

import com.fontconverterpro.typing.dictionary.WordList
import org.junit.Assert.assertEquals
import org.junit.Test

class DetectorTest {
    @Test fun detects() {
        assertEquals(Script.UNICODE, Detector.detect("আমি ChatGPT থেকে"))
        assertEquals(Script.BIJOY, Detector.detect("†`k"))
        assertEquals(Script.BIJOY, Detector.detect("Avwg evsjv"))
        assertEquals(Script.ROMAN, Detector.detect("ami bangla likhi"))
    }

    @Test fun dictionaryOverridesRules() {
        val list = WordList(WordList.parse(listOf("bhalobashi=ভালোবাসি")))
        assertEquals("আমি ভালোবাসি।", list.convert("ami bhalobashi."))
    }
}
