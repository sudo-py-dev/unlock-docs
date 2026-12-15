package com.unlock.docs.core.format

import org.junit.After
import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OfficeHandlerImplTest {
    private val fx = Fixtures()
    private val password = "S3cret!pw"

    @After
    fun tearDown() = fx.close()

    @Test
    fun reinitializingWithAnotherFileUsesTheNewFile() {
        val handler = OfficeHandlerImpl()
        handler.initialize(fx.encryptedOffice("a.xlsx", "passwordA").absolutePath)
        assertTrue(handler.checkPassword("passwordA"))

        handler.initialize(fx.encryptedOffice("b.xlsx", "passwordB").absolutePath)
        assertTrue(handler.checkPassword("passwordB"))
        assertFalse(handler.checkPassword("passwordA"))
        handler.close()
    }

    @Test
    fun agileEncryptedOfficeFileIsDetectedAndUnlocks() {
        val handler = OfficeHandlerImpl()
        assertTrue(handler.initialize(fx.encryptedOffice("agile.xlsx", password).absolutePath))
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
        handler.close()
    }
}
