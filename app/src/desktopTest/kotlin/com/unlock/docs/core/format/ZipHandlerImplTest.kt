package com.unlock.docs.core.format

import net.lingala.zip4j.model.enums.EncryptionMethod
import org.junit.After
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZipHandlerImplTest {
    private val fx = Fixtures()
    private val password = "S3cret!pw"

    @After
    fun tearDown() = fx.close()

    @Test
    fun zipCryptoRejectsAllWrongPasswords() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("zipcrypto.zip", password, EncryptionMethod.ZIP_STANDARD).absolutePath)
        val falsePositives = (1..2000).map { "wrong-$it" }.filter { handler.checkPassword(it) }
        assertEquals(emptyList(), falsePositives)
        assertTrue(handler.checkPassword(password))
        handler.close()
    }

    @Test
    fun reinitializingWithAnotherFileUsesTheNewFile() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("a.zip", "passwordA").absolutePath)
        assertTrue(handler.checkPassword("passwordA"))

        handler.initialize(fx.zip("b.zip", "passwordB").absolutePath)
        assertTrue(handler.checkPassword("passwordB"))
        assertFalse(handler.checkPassword("passwordA"))
        handler.close()
    }

    @Test
    fun aesEncryptedZipAcceptsOnlyTheRightPassword() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("aes.zip", password).absolutePath)
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
        handler.close()
    }
}
