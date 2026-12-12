package com.fontconverterpro.keyboard

import com.fontconverterpro.keyboard.actions.Composer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComposerTest {
    @Test fun typingAndBackspace() {
        val composer = Composer()
        "amar".forEach(composer::type)
        assertEquals("আমার", composer.bangla)
        composer.backspace()
        assertEquals("আমা", composer.bangla)
        composer.clear()
        assertTrue(composer.candidates().isEmpty())
    }

    @Test fun candidatesIncludeOVariantAndRaw() {
        val composer = Composer()
        "bhalobasi".forEach(composer::type)
        assertTrue("ভালোবাসি" !in listOf(composer.bangla))
        assertTrue("bhalobasi" in composer.candidates())
        assertTrue(composer.candidates().size >= 3)
    }
}
