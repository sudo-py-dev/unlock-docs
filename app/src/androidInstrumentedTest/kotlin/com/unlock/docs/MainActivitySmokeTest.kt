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
import org.junit.rules.RuleChain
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
    private val composeRule = createAndroidComposeRule<MainActivity>()

    // Reset the saved language/theme before the activity launches, so these checks do
    // not depend on what an earlier test (or an earlier run) left behind.
    @get:Rule
    val rules: RuleChain =
        RuleChain.outerRule(AppStateResetRule()).around(composeRule)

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
        composeRule.onNodeWithText("Unlock Docs").assertIsDisplayed()
        composeRule.onNodeWithText("Select file").assertIsDisplayed()
        // "Pattern" appears on the tab and as the charset field label in pattern mode.
        composeRule.onAllNodesWithText("Pattern")[0].assertIsDisplayed()
        composeRule.onNodeWithText("Wordlist").assertIsDisplayed()
        composeRule.onNodeWithText("Start").assertIsDisplayed()
        // Start stays disabled until a file (and wordlist, in wordlist mode) is chosen.
        composeRule.onNodeWithText("Start").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("About").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("Select file")[0].assertIsDisplayed()
    }

    @Test
    fun settingsScreenOpensFromMain() {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Theme").assertIsDisplayed()
        composeRule.onNodeWithText("Language").assertIsDisplayed()
    }

    @Test
    fun aboutScreenOpensFromMain() {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("About").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }

    @Test
    fun selectingFileOpensSystemPicker() {
        composeRule.waitForIdle()

        // Stub SAF so the system document UI never appears on the emulator.
        Intents.intending(hasAction(Intent.ACTION_GET_CONTENT)).respondWith(
            Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null),
        )

        composeRule.onNodeWithContentDescription("Select file").performClick()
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
        composeRule.onNodeWithText("Unlock Docs").assertIsDisplayed()
        composeRule.onNodeWithText("Start").assertIsNotEnabled()
    }

    @Test
    fun wordlistTabShowsWordlistControls() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wordlist").performClick()
        composeRule.waitForIdle()
        // File field + wordlist field both show the placeholder; at least one is visible.
        composeRule.onAllNodesWithText("No file selected")[0].assertIsDisplayed()
    }
}
