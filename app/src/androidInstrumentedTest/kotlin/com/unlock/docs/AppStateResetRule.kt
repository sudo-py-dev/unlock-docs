package com.unlock.docs

import com.unlock.docs.core.SettingsManager
import com.unlock.docs.i18n.AppLanguage
import com.unlock.docs.ui.theme.ThemeMode
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * Puts the persisted language and theme back to System before the activity under test
 * launches, and again after the test. Language and theme are stored on disk and survive
 * across tests, so without this a test that switches to Hebrew (or Dark) would leak into
 * whichever test runs next. Must be the outer rule (order 0) so it runs before the
 * activity rule (order 1).
 */
class AppStateResetRule : TestRule {
    override fun apply(base: Statement, description: Description): Statement =
        object : Statement() {
            override fun evaluate() {
                reset()
                try {
                    base.evaluate()
                } finally {
                    reset()
                }
            }
        }

    companion object {
        fun reset() {
            SettingsManager.saveLanguage(AppLanguage.SYSTEM)
            SettingsManager.saveTheme(ThemeMode.SYSTEM)
        }
    }
}
