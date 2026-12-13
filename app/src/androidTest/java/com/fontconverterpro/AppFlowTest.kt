package com.fontconverterpro

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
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

    // Home is a lazy grid: a card below the fold does not exist until scrolled to.
    private fun openCard(title: String) {
        app.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(title))
        app.onNodeWithText(title).performClick()
    }

    @Test fun pastedBijoyIsDetected() {
        openCard("যেকোনো লেখা বদলান")
        app.onNodeWithText("লেখা পেস্ট করুন").performTextInput("†`k")
        app.onNodeWithText("দেশ").assertExists()
    }

    @Test fun typingShowsBanglaAndBackReturnsHome() {
        openCard("Phonetic")
        app.onNodeWithText("ইংরেজি অক্ষরে লিখুন").performTextInput("ami bangla likhi.")
        app.onNodeWithText("আমি বাংলা লিখি।").assertExists()
        app.onNodeWithContentDescription("পেছনে").performClick()
        app.onNodeWithText("Font Converter Pro").assertIsDisplayed()
    }

    @Test fun newDocumentIsSavedAndListed() {
        openCard("New Document")
        app.waitUntil(5_000) {
            runCatching { app.onNodeWithText("এখানে লিখুন").assertIsEnabled() }.isSuccess
        }
        app.onNodeWithText("এখানে লিখুন").performTextInput("পরীক্ষার লেখা")
        app.onNodeWithContentDescription("পেছনে").performClick()
        openCard("Saved Documents")
        app.waitUntil(5_000) {
            app.onAllNodesWithText("পরীক্ষার লেখা").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun bijoyTextConvertsToUnicode() {
        openCard("Bijoy → Unicode")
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
