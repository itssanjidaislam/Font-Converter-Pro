package com.fontconverterpro.core.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun systemFollowsDevice() {
        assertEquals(true, ThemeMode.SYSTEM.isDark(true))
        assertEquals(false, ThemeMode.SYSTEM.isDark(false))
    }

    @Test fun manualChoiceOverridesDevice() {
        assertEquals(false, ThemeMode.LIGHT.isDark(true))
        assertEquals(true, ThemeMode.DARK.isDark(false))
    }
}
