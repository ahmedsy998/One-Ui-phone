package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.util.LocaleHelper
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-420dpi")
class MainActivityStartupTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity launches on android 14 in Arabic default and navigates all screens`() {
        // Confirm real Activity locale defaults to Arabic
        assertEquals("الهاتف", composeRule.activity.getString(R.string.app_name))
        assertEquals("ar", LocaleHelper.getSavedLanguage(composeRule.activity))

        composeRule.waitForIdle()
        // Advance past splash delay (550ms) and async Room seeding on IO dispatcher
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.mainClock.advanceTimeBy(250L)
            Thread.sleep(20L)
            composeRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Onboarding screen renders cleanly
        composeRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("nav_contacts").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Navigate across all primary tabs
        composeRule.onNodeWithTag("nav_contacts").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_dialpad").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dial_key_1").performClick()
        composeRule.onNodeWithTag("dial_key_2").performClick()
        composeRule.onNodeWithTag("dial_key_3").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_favorites").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()

        // Open animated caller background gallery
        composeRule.onNodeWithTag("settings_backgrounds_row").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("header_back_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("header_back_button").performClick()
        composeRule.waitForIdle()

        // Open incoming call preview screen
        composeRule.onNodeWithTag("nav_recents").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("recents_preview_incoming_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("recents_preview_incoming_button").performClick()
        composeRule.waitForIdle()
    }
}
