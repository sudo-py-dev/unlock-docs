package com.unlock.docs

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.unlock.docs.unlockdocs.MainActivity
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Emulator smoke checks: the app launches, the main screen is visible,
 * settings/about open, and the file-pick flow launches the system picker
 * (SAF is stubbed so the test does not depend on a real document UI).
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class MainActivitySmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUpIntents() {
        Intents.init()
    }

    @After
    fun tearDownIntents() {
        Intents.release()
    }

    @Test
    fun appLaunchesAndShowsMainScreen() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("unlock docs").assertIsDisplayed()
        composeRule.onNodeWithText("select file").assertIsDisplayed()
        // "pattern" appears on the tab and as the charset field label in pattern mode.
        composeRule.onAllNodesWithText("pattern")[0].assertIsDisplayed()
        composeRule.onNodeWithText("wordlist").assertIsDisplayed()
        composeRule.onNodeWithText("start").assertIsDisplayed()
        // Start stays disabled until a file (and wordlist, in wordlist mode) is chosen.
        composeRule.onNodeWithText("start").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("settings").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("about").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("Select File")[0].assertIsDisplayed()
    }

    @Test
    fun settingsScreenOpensFromMain() {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("theme").assertIsDisplayed()
        composeRule.onNodeWithText("language").assertIsDisplayed()
    }

    @Test
    fun aboutScreenOpensFromMain() {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("about").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("about").assertIsDisplayed()
    }

    @Test
    fun selectingFileOpensSystemPicker() {
        composeRule.waitForIdle()

        // Stub SAF so the system document UI never appears on the emulator.
        Intents.intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(
            Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null),
        )

        composeRule.onNodeWithContentDescription("Select File").performClick()
        composeRule.waitForIdle()

        // Prefer Intents.getIntents() over Intents.intended(): the latter waits on a
        // focused root and flakes when the Activity Result contract briefly steals focus.
        val launchedGetContent =
            Intents.getIntents().any { intent ->
                Intent.ACTION_GET_CONTENT == intent.action
            }
        assertTrue(
            "expected ACTION_GET_CONTENT to be launched by the file picker",
            launchedGetContent,
        )

        // Main screen is still there after the stubbed cancel.
        composeRule.onNodeWithText("unlock docs").assertIsDisplayed()
        composeRule.onNodeWithText("start").assertIsNotEnabled()
    }

    @Test
    fun wordlistTabShowsWordlistControls() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("wordlist").performClick()
        composeRule.waitForIdle()
        // File field + wordlist field both show the placeholder; at least one is visible.
        composeRule.onAllNodesWithText("no file selected")[0].assertIsDisplayed()
    }
}
