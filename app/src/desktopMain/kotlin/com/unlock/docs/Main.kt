package com.unlock.docs

import androidx.compose.ui.Alignment
import com.unlock.docs.ui.theme.GlassSpacingTokens
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.unlock.docs.core.format.HandlerRegistry
import com.unlock.docs.core.format.OfficeHandlerImpl
import com.unlock.docs.core.format.ZipHandlerImpl
import com.unlock.docs.ui.screens.App

import com.unlock.docs.core.SettingsManager

import org.jetbrains.compose.resources.painterResource
import unlock_docs.app.generated.resources.Res
import unlock_docs.app.generated.resources.icon

fun main() {
    if (System.getenv("UNLOCK_DOCS_SHOT") != null) {
        shotMain()
        return
    }
    normalMain()
}

private fun normalMain() =
    application {
        HandlerRegistry.zipHandler = ZipHandlerImpl()
        HandlerRegistry.officeHandler = OfficeHandlerImpl()

        val strings = SettingsManager.getLanguage().strings

        Window(
            onCloseRequest = ::exitApplication,
            title = strings.appName,
            icon = painterResource(Res.drawable.icon),
            state = rememberWindowState(
                width = GlassSpacingTokens().windowWidth,
                height = GlassSpacingTokens().windowHeight,
                position = WindowPosition(Alignment.Center)
            )
        ) {
            App()
        }
    }
