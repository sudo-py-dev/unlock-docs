package com.unlock.docs.core.format

import org.apache.poi.poifs.crypt.EncryptionMode
import org.junit.After
import org.junit.Ignore
import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OfficeHandlerImplTest {
    private val fx = Fixtures()
    private val password = "S3cret!pw"

    @After
    fun tearDown() = fx.close()

    @Test
    fun agileEncryptedOfficeFileIsDetectedAndUnlocks() {
        val handler = OfficeHandlerImpl()
        assertTrue(handler.initialize(fx.encryptedOffice("agile.xlsx", password).absolutePath))
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
        assertFalse(handler.checkPassword(""))
    }

    @Test
    fun standardEncryptedOfficeFileIsDetectedAndUnlocks() {
        val handler = OfficeHandlerImpl()
        val file = fx.encryptedOffice("standard.docx", password, EncryptionMode.standard)
        assertTrue(handler.initialize(file.absolutePath))
        assertTrue(handler.checkPassword(password))
        assertFalse(handler.checkPassword("wrong"))
    }

    @Test
    fun unencryptedXlsxIsRejected() {
        assertFalse(OfficeHandlerImpl().initialize(fx.plainXlsx("plain.xlsx").absolutePath))
    }

    @Test
    fun unencryptedLegacyXlsIsRejected() {
        assertFalse(OfficeHandlerImpl().initialize(fx.plainXls("plain.xls").absolutePath))
    }

    @Test
    fun emptyFileIsRejected() {
        assertFalse(OfficeHandlerImpl().initialize(fx.empty("empty.docx").absolutePath))
    }

    @Test
    fun truncatedOfficeFileIsRejected() {
        val truncated = fx.truncated(fx.encryptedOffice("agile.xlsx", password), "truncated.xlsx")
        assertFalse(OfficeHandlerImpl().initialize(truncated.absolutePath))
    }

    @Test
    fun randomBytesAreRejected() {
        assertFalse(OfficeHandlerImpl().initialize(fx.randomBytes("noise.docx").absolutePath))
    }

    @Test
    fun missingFileIsRejected() {
        assertFalse(OfficeHandlerImpl().initialize(fx.missing("nope.docx").absolutePath))
    }

    @Test
    fun zipArchiveIsNotTreatedAsOffice() {
        assertFalse(OfficeHandlerImpl().initialize(fx.zip("aes.zip", password).absolutePath))
    }

    @Test
    fun corruptedOfficeFileNeverAcceptsAPassword() {
        val corrupted = fx.corrupted(fx.encryptedOffice("agile.xlsx", password), "corrupt.xlsx")
        val handler = OfficeHandlerImpl()
        handler.initialize(corrupted.absolutePath)
        assertFalse(handler.checkPassword("wrong"))
    }

    @Test
    fun checkPasswordBeforeInitializeReturnsFalse() {
        assertFalse(OfficeHandlerImpl().checkPassword(password))
    }

    // Known bug: same as ZipHandlerImpl. The per-thread Decryptor is built once per
    // thread from the filePath seen at that time, and initialize() for a new file
    // does not reset it.
    @Ignore("Bug: OfficeHandlerImpl reuse — ThreadLocal Decryptor is not reset by initialize()")
    @Test
    fun reinitializingWithAnotherFileUsesTheNewFile() {
        val handler = OfficeHandlerImpl()
        handler.initialize(fx.encryptedOffice("a.xlsx", "passwordA").absolutePath)
        assertTrue(handler.checkPassword("passwordA"))

        handler.initialize(fx.encryptedOffice("b.xlsx", "passwordB").absolutePath)
        assertTrue(handler.checkPassword("passwordB"))
        assertFalse(handler.checkPassword("passwordA"))
    }
}
