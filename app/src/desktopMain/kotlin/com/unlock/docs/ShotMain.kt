package com.unlock.docs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.unlock.docs.ui.theme.GlassSpacingTokens
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.unlock.docs.core.SettingsManager
import com.unlock.docs.core.format.HandlerRegistry
import com.unlock.docs.core.format.OfficeHandlerImpl
import com.unlock.docs.core.format.ZipHandlerImpl
import com.unlock.docs.i18n.AppLanguage
import com.unlock.docs.i18n.ProvideAppStrings
import com.unlock.docs.ui.components.WordlistManagerDialog
import com.unlock.docs.ui.screens.AboutScreen
import com.unlock.docs.ui.screens.MainScreen
import com.unlock.docs.ui.screens.SettingsScreen
import com.unlock.docs.ui.theme.AppTheme
import com.unlock.docs.ui.theme.GlassBackdrop
import com.unlock.docs.ui.theme.GlassDialog
import com.unlock.docs.ui.theme.GlassDropdown
import com.unlock.docs.ui.theme.GlassSectionCard
import com.unlock.docs.ui.theme.LocalGlassTokens
import com.unlock.docs.ui.theme.ThemeMode
import com.unlock.docs.ui.theme.glassContentColumn
import java.awt.Rectangle
import java.awt.Robot
import java.io.File
import javax.imageio.ImageIO
import kotlinx.coroutines.delay
import kotlin.system.exitProcess

fun shotMain() {
    val shot = System.getenv("UNLOCK_DOCS_SHOT") ?: "main"
    val outDir = File(System.getenv("UNLOCK_DOCS_SHOT_DIR") ?: "docs/screenshots/liquid-glass")
    outDir.mkdirs()

    HandlerRegistry.zipHandler = ZipHandlerImpl()
    HandlerRegistry.officeHandler = OfficeHandlerImpl()

    when {
        shot.contains("light") -> SettingsManager.saveTheme(ThemeMode.LIGHT)
        else -> SettingsManager.saveTheme(ThemeMode.DARK)
    }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Unlock Docs shot:" + shot,
            state =
                rememberWindowState(
                    width = GlassSpacingTokens().shotWindowSize,
                    height = GlassSpacingTokens().shotWindowSize,
                    position = WindowPosition(Alignment.Center),
                ),
        ) {
            val theme = if (shot.contains("light")) ThemeMode.LIGHT else ThemeMode.DARK
            ProvideAppStrings(language = SettingsManager.getLanguage()) {
                AppTheme(themeMode = theme) {
                    Box(Modifier.fillMaxSize()) {
                        GlassBackdrop()
                        when {
                            shot.startsWith("settings") ->
                                SettingsScreen(
                                    currentTheme = theme,
                                    onThemeChange = {},
                                    currentLanguage = SettingsManager.getLanguage(),
                                    onLanguageChange = {},
                                    onBack = {},
                                    onNavigateToAbout = {},
                                )
                            shot == "about" -> AboutScreen(onBack = {})
                            shot == "dropdown" -> OpenDropdownShot()
                            shot == "dialog" -> OpenDialogShot()
                            shot == "wordlist" -> {
                                MainScreen(onNavigateToSettings = {}, onNavigateToAbout = {})
                                WordlistManagerDialog(onDismiss = {}, onWordlistSelected = {})
                            }
                            else -> MainScreen(onNavigateToSettings = {}, onNavigateToAbout = {})
                        }
                    }
                }
            }

            LaunchedEffect(shot) {
                delay(1400)
                try {
                    val win = java.awt.Window.getWindows().firstOrNull { it.isShowing }
                    val bounds =
                        if (win != null) {
                            val loc = win.locationOnScreen
                            Rectangle(loc.x, loc.y, win.width, win.height)
                        } else {
                            Rectangle(100, 100, 900, 700)
                        }
                    val image = Robot().createScreenCapture(bounds)
                    val name =
                        when (shot) {
                            "main" -> "after-main.png"
                            "main-light" -> "after-main-light.png"
                            "settings" -> "after-settings.png"
                            "settings-light" -> "after-settings-light.png"
                            "wordlist" -> "after-wordlist.png"
                            "about" -> "after-about.png"
                            "dropdown" -> "after-dropdown-open.png"
                            "dialog" -> "after-dialog-open.png"
                            else -> "after-" + shot + ".png"
                        }
                    val file = File(outDir, name)
                    ImageIO.write(image, "png", file)
                    println("WROTE " + file.absolutePath)
                } catch (t: Throwable) {
                    t.printStackTrace()
                }
                exitApplication()
                exitProcess(0)
            }
        }
    }
}

@Composable
private fun OpenDropdownShot() {
    val tokens = LocalGlassTokens.current
    val space = tokens.spacing
    var value by remember { mutableStateOf(AppLanguage.EN) }
    Box(Modifier.fillMaxSize().padding(space.screenDesktop), contentAlignment = Alignment.TopCenter) {
        GlassSectionCard(title = "Appearance", modifier = Modifier.glassContentColumn(space)) {
            GlassDropdown(
                value = value,
                options = AppLanguage.entries.toList(),
                onValueChange = { value = it },
                label = "Language",
                optionLabel = { it.displayName },
                forceExpanded = true,
            )
        }
    }
}

@Composable
private fun OpenDialogShot() {
    MainScreen(onNavigateToSettings = {}, onNavigateToAbout = {})
    GlassDialog(
        onDismissRequest = {},
        title = "Resume Session?",
        text = "A previous session was found for this file. Would you like to resume from 128?",
        confirmLabel = "Resume",
        onConfirm = {},
        dismissLabel = "Restart",
        onDismiss = {},
    )
}

