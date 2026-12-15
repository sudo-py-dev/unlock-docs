package com.unlock.docs.core.format

import net.lingala.zip4j.model.enums.EncryptionMethod
import org.junit.After
import org.junit.Ignore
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
    fun aesEncryptedZipIsDetected() {
        val handler = ZipHandlerImpl()
        assertTrue(handler.initialize(fx.zip("aes.zip", password).absolutePath))
    }

    @Test
    fun aesEncryptedZipAcceptsOnlyTheRightPassword() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("aes.zip", password).absolutePath)
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
        assertFalse(handler.checkPassword(""))
        assertFalse(handler.checkPassword(password.uppercase()))
    }

    @Test
    fun zipCryptoEncryptedZipIsDetectedAndUnlocks() {
        val handler = ZipHandlerImpl()
        val file = fx.zip("zipcrypto.zip", password, EncryptionMethod.ZIP_STANDARD)
        assertTrue(handler.initialize(file.absolutePath))
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
    }

    // Known bug: checkPassword() only reads the first byte of the entry. ZipCrypto
    // validates a single check byte in its 12-byte header, so about 1 in 256 wrong
    // passwords pass. The CRC is only verified at the end of the stream, which is
    // never reached. The engine then reports a wrong password as "found".
    // Fix: read the whole entry (or verify its CRC) before returning true.
    @Ignore("Bug: ZipCrypto false positives in ZipHandlerImpl.checkPassword (reads only 1 byte)")
    @Test
    fun zipCryptoRejectsAllWrongPasswords() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("zipcrypto.zip", password, EncryptionMethod.ZIP_STANDARD).absolutePath)
        val falsePositives = (1..2000).map { "wrong-$it" }.filter { handler.checkPassword(it) }
        assertEquals(emptyList(), falsePositives)
    }

    @Test
    fun unencryptedZipIsRejected() {
        assertFalse(ZipHandlerImpl().initialize(fx.zip("plain.zip", null).absolutePath))
    }

    @Test
    fun emptyFileIsRejected() {
        assertFalse(ZipHandlerImpl().initialize(fx.empty("empty.zip").absolutePath))
    }

    @Test
    fun truncatedZipIsRejected() {
        val truncated = fx.truncated(fx.zip("aes.zip", password), "truncated.zip")
        assertFalse(ZipHandlerImpl().initialize(truncated.absolutePath))
    }

    @Test
    fun randomBytesAreRejected() {
        assertFalse(ZipHandlerImpl().initialize(fx.randomBytes("noise.zip").absolutePath))
    }

    @Test
    fun missingFileIsRejected() {
        assertFalse(ZipHandlerImpl().initialize(fx.missing("nope.zip").absolutePath))
    }

    @Test
    fun officeFileIsNotTreatedAsZip() {
        val office = fx.encryptedOffice("doc.xlsx", password)
        assertFalse(ZipHandlerImpl().initialize(office.absolutePath))
    }

    @Test
    fun corruptedZipNeverAcceptsAPassword() {
        val corrupted = fx.corrupted(fx.zip("aes.zip", password), "corrupt.zip")
        val handler = ZipHandlerImpl()
        // The central directory may survive, so initialize() can go either way,
        // but a damaged entry must never report a password as correct.
        handler.initialize(corrupted.absolutePath)
        assertFalse(handler.checkPassword("wrong"))
    }

    @Test
    fun checkPasswordBeforeInitializeReturnsFalse() {
        assertFalse(ZipHandlerImpl().checkPassword(password))
    }

    // Known bug: the per-thread ZipFile is created once per thread from the filePath
    // seen at that time. initialize() for a second file does not reset it, so a thread
    // that already checked file A keeps checking against file A. HandlerRegistry
    // reuses one handler for the whole app session, so the second unlock in a session
    // can run against the previous file.
    @Ignore("Bug: ZipHandlerImpl reuse — ThreadLocal ZipFile is not reset by initialize()")
    @Test
    fun reinitializingWithAnotherFileUsesTheNewFile() {
        val handler = ZipHandlerImpl()
        handler.initialize(fx.zip("a.zip", "passwordA").absolutePath)
        assertTrue(handler.checkPassword("passwordA"))

        handler.initialize(fx.zip("b.zip", "passwordB").absolutePath)
        assertTrue(handler.checkPassword("passwordB"))
        assertFalse(handler.checkPassword("passwordA"))
    }
}
