package com.fontconverterpro

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class AppFlowTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun typingShowsBanglaAndBackReturnsHome() {
        app.onNodeWithText("Phonetic").performClick()
        app.onNodeWithText("ইংরেজি অক্ষরে লিখুন").performTextInput("ami bangla likhi.")
        app.onNodeWithText("আমি বাংলা লিখি।").assertExists()
        app.onNodeWithContentDescription("পেছনে").performClick()
        app.onNodeWithText("Font Converter Pro").assertIsDisplayed()
    }

    @Test fun darkThemeCanBeChosen() {
        app.onNodeWithContentDescription("সেটিংস").performClick()
        app.onNodeWithText("ডার্ক").performClick()
        app.waitUntil(5_000) {
            runCatching { app.onNodeWithText("ডার্ক").assertIsSelected() }.isSuccess
        }
    }
}
