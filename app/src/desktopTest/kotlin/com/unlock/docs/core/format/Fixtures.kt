package com.unlock.docs.core.format

import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.EncryptionMethod
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.poifs.crypt.EncryptionInfo
import org.apache.poi.poifs.crypt.EncryptionMode
import org.apache.poi.poifs.filesystem.POIFSFileSystem
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import kotlin.random.Random

/**
 * Builds small encrypted and unencrypted fixture files in a temp directory.
 * Everything is generated at test time so no binary fixtures live in the repo.
 */
class Fixtures : AutoCloseable {
    val dir: File = Files.createTempDirectory("unlock-docs-test").toFile()

    private val payload: File =
        File(dir, "payload.txt").apply { writeText("unlock-docs test payload ".repeat(64)) }

    fun zip(
        name: String,
        password: String?,
        method: EncryptionMethod = EncryptionMethod.AES,
    ): File {
        val out = File(dir, name)
        val params =
            ZipParameters().apply {
                if (password != null) {
                    isEncryptFiles = true
                    encryptionMethod = method
                    if (method == EncryptionMethod.AES) aesKeyStrength = AesKeyStrength.KEY_STRENGTH_256
                }
            }
        val zip = if (password != null) ZipFile(out, password.toCharArray()) else ZipFile(out)
        zip.use { it.addFile(payload, params) }
        return out
    }

    private fun xlsxBytes(): ByteArray =
        XSSFWorkbook().use { wb ->
            wb.createSheet("Sheet1").createRow(0).createCell(0).setCellValue("secret")
            ByteArrayOutputStream().also { wb.write(it) }.toByteArray()
        }

    fun plainXlsx(name: String): File = File(dir, name).apply { writeBytes(xlsxBytes()) }

    fun plainXls(name: String): File =
        File(dir, name).apply {
            HSSFWorkbook().use { wb ->
                wb.createSheet("Sheet1")
                outputStream().use { wb.write(it) }
            }
        }

    fun encryptedOffice(
        name: String,
        password: String,
        mode: EncryptionMode = EncryptionMode.agile,
    ): File {
        val out = File(dir, name)
        POIFSFileSystem().use { fs ->
            val encryptor = EncryptionInfo(mode).encryptor
            encryptor.confirmPassword(password)
            encryptor.getDataStream(fs).use { it.write(xlsxBytes()) }
            out.outputStream().use { fs.writeFilesystem(it) }
        }
        return out
    }

    fun empty(name: String): File = File(dir, name).apply { writeBytes(ByteArray(0)) }

    fun randomBytes(name: String, size: Int = 4096): File =
        File(dir, name).apply { writeBytes(Random(42).nextBytes(size)) }

    /** Copy of [source] cut to [fraction] of its length. */
    fun truncated(source: File, name: String, fraction: Double = 0.5): File {
        val bytes = source.readBytes()
        return File(dir, name).apply { writeBytes(bytes.copyOf((bytes.size * fraction).toInt())) }
    }

    /** Copy of [source] with the middle of the file overwritten by garbage. */
    fun corrupted(source: File, name: String): File {
        val bytes = source.readBytes()
        val start = bytes.size / 4
        val end = bytes.size * 3 / 4
        for (i in start until end) bytes[i] = 0x5A
        return File(dir, name).apply { writeBytes(bytes) }
    }

    fun missing(name: String): File = File(dir, name)

    override fun close() {
        dir.deleteRecursively()
    }
}
