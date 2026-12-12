package com.fontconverterpro

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollTo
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

    @Test fun newDocumentIsSavedAndListed() {
        app.onNodeWithText("New Document").performClick()
        app.waitUntil(5_000) {
            runCatching { app.onNodeWithText("এখানে লিখুন").assertIsEnabled() }.isSuccess
        }
        app.onNodeWithText("এখানে লিখুন").performTextInput("পরীক্ষার লেখা")
        app.onNodeWithContentDescription("পেছনে").performClick()
        app.onNodeWithText("Saved Documents").performClick()
        app.waitUntil(5_000) {
            app.onAllNodesWithText("পরীক্ষার লেখা").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun bijoyTextConvertsToUnicode() {
        app.onNodeWithText("Bijoy → Unicode").performScrollTo().performClick()
        app.onNodeWithText("Bijoy লেখা পেস্ট করুন").performTextInput("evsjv")
        app.onNodeWithText("বাংলা").assertExists()
    }

    @Test fun darkThemeCanBeChosen() {
        app.onNodeWithContentDescription("সেটিংস").performClick()
        app.onNodeWithText("ডার্ক").performClick()
        app.waitUntil(5_000) {
            runCatching { app.onNodeWithText("ডার্ক").assertIsSelected() }.isSuccess
        }
    }
}
