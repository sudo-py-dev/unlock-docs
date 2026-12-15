package com.unlock.docs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.core.format.HandlerRegistry
import com.unlock.docs.core.format.OfficeHandlerImpl
import com.unlock.docs.core.format.ZipHandlerImpl
import com.unlock.docs.i18n.LocalStrings
import com.unlock.docs.i18n.ProvideAppStrings
import com.unlock.docs.ui.screens.App
import com.unlock.docs.ui.theme.AppTheme
import com.unlock.docs.ui.theme.GlassDialog
import com.unlock.docs.ui.theme.GlassSpacingTokens
import com.unlock.docs.ui.theme.ThemeMode
import java.awt.Rectangle
import java.awt.Robot
import java.awt.event.InputEvent
import java.io.File
import javax.imageio.ImageIO
import kotlin.system.exitProcess
import kotlinx.coroutines.delay

/**
 * Documentation screenshot harness. Runs the real App (real strings, theme and state from
 * SettingsManager) and drives it with synthetic mouse clicks; nothing is mocked except that the
 * resume dialog is shown over the real main screen because it needs a saved session to appear.
 * Usage: UNLOCK_DOCS_SHOT=<name> UNLOCK_DOCS_SHOT_DIR=<dir> ./gradlew :app:run
 */
fun shotMain() {
    val shot = System.getenv("UNLOCK_DOCS_SHOT") ?: "main"
    val outDir = File(System.getenv("UNLOCK_DOCS_SHOT_DIR") ?: "docs/screenshots/liquid-glass")
    outDir.mkdirs()

    HandlerRegistry.zipHandler = ZipHandlerImpl()
    HandlerRegistry.officeHandler = OfficeHandlerImpl()
    SettingsManager.saveTheme(if (shot.contains("light")) ThemeMode.LIGHT else ThemeMode.DARK)

    val sizes = GlassSpacingTokens()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = SettingsManager.getLanguage().strings.appName,
            state =
                rememberWindowState(
                    width = sizes.shotWindowWidth,
                    height = sizes.shotWindowHeight,
                    position = WindowPosition(Alignment.Center),
                ),
        ) {
            Box(Modifier.fillMaxSize()) {
                App()
                if (shot == "dialog") {
                    ProvideAppStrings(language = SettingsManager.getLanguage()) {
                        AppTheme(themeMode = SettingsManager.getTheme()) {
                            val strings = LocalStrings.current
                            GlassDialog(
                                onDismissRequest = {},
                                title = strings.resumeSessionTitle,
                                text = strings.resumeSessionBody,
                                confirmLabel = strings.resume,
                                onConfirm = {},
                                dismissLabel = strings.restart,
                                onDismiss = {},
                            )
                        }
                    }
                }
            }

            LaunchedEffect(shot) {
                delay(1500)
                val win = java.awt.Window.getWindows().first { it.isShowing }
                val robot = Robot()
                val origin = win.locationOnScreen
                val ins = win.insets
                val contentWidth = win.width - ins.left - ins.right

                suspend fun click(x: Int, y: Int) {
                    robot.mouseMove(origin.x + ins.left + x, origin.y + ins.top + y)
                    delay(150)
                    robot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
                    robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
                    delay(1000)
                }
                val settingsIcon = contentWidth - 52
                val aboutIcon = contentWidth - 100
                val center = contentWidth / 2
                when (shot) {
                    "settings", "settings-light" -> click(settingsIcon, 36)
                    "about" -> click(aboutIcon, 36)
                    "dropdown" -> {
                        click(settingsIcon, 36)
                        click(center, (System.getenv("UNLOCK_DOCS_DROPDOWN_Y") ?: "276").toInt())
                    }
                    "wordlist" -> {
                        click(center + 150, (System.getenv("UNLOCK_DOCS_TAB_Y") ?: "196").toInt())
                        click(center + 248, (System.getenv("UNLOCK_DOCS_WL_Y") ?: "296").toInt())
                    }
                }
                delay(800)
                val bounds = Rectangle(origin.x, origin.y, win.width, win.height)
                val image = robot.createScreenCapture(bounds)
                val name =
                    when (shot) {
                        "dropdown" -> "after-dropdown-open.png"
                        "dialog" -> "after-dialog-open.png"
                        else -> "after-" + shot + ".png"
                    }
                ImageIO.write(image, "png", File(outDir, name))
                println("WROTE " + File(outDir, name).absolutePath)
                exitApplication()
                exitProcess(0)
            }
        }
    }
}
