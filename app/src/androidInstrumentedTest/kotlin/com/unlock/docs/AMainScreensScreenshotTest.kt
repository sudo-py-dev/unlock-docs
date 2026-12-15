package com.unlock.docs

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.i18n.AppLanguage
import com.unlock.docs.unlockdocs.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.io.File

/**
 * Captures the main, settings and about screens in light and dark, plus the main screen
 * in Hebrew (RTL), for visual review. Assertions are kept light on purpose: the smoke
 * tests cover behaviour. The class name sorts before MainActivitySmokeTest so it runs first and leaves the app in Hebrew if teardown failed; the saved language and theme are reset before and after by
 * [AppStateResetRule], so this test cannot leave the app in Hebrew or Dark.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class AMainScreensScreenshotTest {
    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain =
        RuleChain.outerRule(AppStateResetRule()).around(composeRule)

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun screenshotsDir(): File {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        return File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "screenshots").apply { mkdirs() }
    }

    private fun capture(name: String) {
        composeRule.waitForIdle()
        Thread.sleep(600)
        val out = File(screenshotsDir(), "$name.png")
        check(device.takeScreenshot(out)) { "UiDevice.takeScreenshot failed for $name" }
    }

    private fun openSettings() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
    }

    private fun back() {
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()
    }

    private fun setTheme(label: String) {
        openSettings()
        composeRule.onNodeWithText(label).performClick()
        composeRule.waitForIdle()
        back()
    }

    private fun captureScreens(suffix: String) {
        capture("main-$suffix")
        openSettings()
        capture("settings-$suffix")
        composeRule.onAllNodesWithText("About")[0].performClick()
        composeRule.waitForIdle()
        capture("about-$suffix")
        back()
        back()
    }

    @Test
    fun captureLightDarkAndHebrewScreens() {
        setTheme("Light")
        captureScreens("light")

        setTheme("Dark")
        captureScreens("dark")

        // Hebrew RTL. SettingsManager is the same persisted store the UI reads on launch;
        // recreate the activity so it picks the new language up.
        SettingsManager.saveLanguage(AppLanguage.IW)
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
        capture("main-rtl-hebrew-dark")
    }
}
