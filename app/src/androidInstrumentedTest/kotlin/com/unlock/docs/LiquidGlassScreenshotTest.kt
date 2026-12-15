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
import com.unlock.docs.unlockdocs.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
@LargeTest
class LiquidGlassScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun screenshotsDir(): File {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val base = ctx.getExternalFilesDir(null) ?: ctx.filesDir
        val dir = File(base, "screenshots")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }


    /** Dismiss a system "isn't responding" dialog if the emulator shows one. */
    private fun dismissSystemDialog() {
        try {
            val wait = device.findObject(androidx.test.uiautomator.By.text("Wait"))
            if (wait != null && device.hasObject(androidx.test.uiautomator.By.textContains("responding"))) {
                wait.click()
                Thread.sleep(500)
            }
        } catch (_: Throwable) {
        }
    }

    private fun capture(name: String) {
        dismissSystemDialog()
        composeRule.waitForIdle()
        Thread.sleep(500)
        composeRule.waitForIdle()
        val out = File(screenshotsDir(), "${name}.png")
        check(device.takeScreenshot(out)) { "UiDevice.takeScreenshot failed for ${name}" }
        // Keep a shell-visible copy for adb pull (best-effort).
        device.executeShellCommand("mkdir -p /data/local/tmp/unlock-docs-screenshots")
        device.executeShellCommand(
            "run-as com.unlock.docs.unlockdocs cat files/screenshots/${name}.png > /data/local/tmp/unlock-docs-screenshots/${name}.png",
        )
        device.executeShellCommand("chmod 644 /data/local/tmp/unlock-docs-screenshots/${name}.png")
    }

    private fun openSettings() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.waitForIdle()
    }

    private fun goBack() {
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.waitForIdle()
    }

    private fun setThemeFromSettings(label: String) {
        openSettings()
        composeRule.onNodeWithText(label).performClick()
        composeRule.waitForIdle()
        Thread.sleep(300)
        goBack()
    }

    @Test
    fun captureLightAndDarkMainScreens() {
        composeRule.waitForIdle()
        setThemeFromSettings("Light")
        capture("main-light")

        openSettings()
        capture("settings-light")
        // The "Language" label is not clickable; the field shows the current value ("System").
        // Theme segmented control also has "System", so click the last match (language field).
        val systemNodes = composeRule.onAllNodesWithText("System")
        val systemCount = systemNodes.fetchSemanticsNodes().size
        systemNodes[systemCount - 1].performClick()
        composeRule.waitForIdle()
        Thread.sleep(500)
        capture("settings-light-language-dropdown")
        // Record whether the menu opened (English appears only in the popup).
        val opened = composeRule.onAllNodesWithText("English").fetchSemanticsNodes().isNotEmpty()
        File(screenshotsDir(), "DROPDOWN.txt").writeText("opened=$opened systemCount=$systemCount")
        try {
            composeRule.onAllNodesWithText("System")[0].performClick()
            composeRule.waitForIdle()
        } catch (_: Throwable) {
            device.pressBack()
            composeRule.waitForIdle()
        }
        goBack()

        openSettings()
        composeRule.onAllNodesWithText("About")[0].performClick()
        composeRule.waitForIdle()
        capture("about-light")
        goBack()
        goBack()

        setThemeFromSettings("Dark")
        capture("main-dark")

        openSettings()
        capture("settings-dark")
        goBack()

        openSettings()
        composeRule.onAllNodesWithText("About")[0].performClick()
        composeRule.waitForIdle()
        capture("about-dark")
        goBack()
        goBack()

        try {
            composeRule.onNodeWithText("Wordlist").performClick()
            composeRule.waitForIdle()
            composeRule.onAllNodesWithText("No file selected")[0].performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Download").performClick()
            composeRule.waitForIdle()
            Thread.sleep(500)
            capture("dialog-wordlist-manager-dark")
        } catch (_: Throwable) {
            // Optional.
        }

        // Hebrew RTL: switch language, capture main/settings/about in dark, then restore System.
        try {
            openSettings()
            val sys = composeRule.onAllNodesWithText("System")
            sys[sys.fetchSemanticsNodes().size - 1].performClick()
            composeRule.waitForIdle()
            Thread.sleep(400)
            composeRule.onNodeWithText("עברית").performClick()
            composeRule.waitForIdle()
            Thread.sleep(500)
            capture("rtl-settings-dark")
            composeRule.onNodeWithContentDescription("חזרה").performClick()
            composeRule.waitForIdle()
            capture("rtl-main-dark")
            composeRule.onNodeWithContentDescription("אודות").performClick()
            composeRule.waitForIdle()
            capture("rtl-about-dark")
            composeRule.onNodeWithContentDescription("חזרה").performClick()
            composeRule.waitForIdle()
        } catch (t: Throwable) {
            File(screenshotsDir(), "RTL.txt").writeText("rtl capture failed: $t")
        }
        try {
            openSettings()
            val heb = composeRule.onAllNodesWithText("עברית")
            heb[heb.fetchSemanticsNodes().size - 1].performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("מערכת").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithContentDescription("Back").performClick()
            composeRule.waitForIdle()
        } catch (_: Throwable) {
        }

        val names = screenshotsDir().list()?.sorted()?.joinToString(separator = ",") ?: ""
        File(screenshotsDir(), "READY.txt").writeText(names)
    }
}
