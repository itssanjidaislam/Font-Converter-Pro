package com.fontconverterpro.core.utilities

import org.junit.Assert.assertEquals
import org.junit.Test

class TextStatsTest {
    @Test fun counts() {
        assertEquals(3, TextStats.words("আমি বাংলা, লিখি।"))
        assertEquals(2, TextStats.lines("ক\nখ"))
        assertEquals(0, TextStats.lines(""))
        assertEquals(2, TextStats.characters("কিকা"))
    }
}
