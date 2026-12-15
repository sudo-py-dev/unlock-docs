package com.unlock.docs

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** QA only (throwaway): capture the launcher / app drawer showing the app icon. */
@RunWith(AndroidJUnit4::class)
class CLauncherIconScreenshotTest {
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun dir(): File {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        return File(ctx.getExternalFilesDir(null) ?: ctx.filesDir, "screenshots").apply { mkdirs() }
    }

    private fun shot(name: String) {
        Thread.sleep(1200)
        device.takeScreenshot(File(dir(), "$name.png"))
    }

    @Test
    fun captureLauncherAndDrawer() {
        device.pressHome()
        device.wait(Until.hasObject(By.pkg(device.launcherPackageName)), 5000)
        shot("launcher-home")

        // Open the app drawer (swipe up from the lower part of the home screen).
        val w = device.displayWidth
        val h = device.displayHeight
        device.swipe(w / 2, (h * 0.8).toInt(), w / 2, (h * 0.2).toInt(), 20)
        device.wait(Until.hasObject(By.text("Unlock Docs")), 5000)
        shot("launcher-drawer")

        // Scroll the drawer if the app is not visible yet.
        if (!device.hasObject(By.text("Unlock Docs"))) {
            device.swipe(w / 2, (h * 0.8).toInt(), w / 2, (h * 0.2).toInt(), 20)
            device.wait(Until.hasObject(By.text("Unlock Docs")), 5000)
            shot("launcher-drawer-2")
        }
        device.pressHome()
    }
}
