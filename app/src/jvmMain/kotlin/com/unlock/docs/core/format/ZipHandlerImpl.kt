package com.unlock.docs.core.format

import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.FileHeader

class ZipHandlerImpl : ArchiveHandler {
    private var filePath: String? = null
    private var verifyHeader: FileHeader? = null

    // ThreadLocal avoids concurrent modification of ZipFile's password state
    // while reusing instances for maximum performance.
    private val zipFileThreadLocal =
        object : ThreadLocal<ZipFile>() {
            override fun initialValue(): ZipFile? {
                val path = filePath ?: return null
                return ZipFile(path)
            }
        }

    override fun initialize(filePath: String): Boolean {
        // Drop any ZipFile instances bound to a previous path so the next
        // checkPassword call opens the new archive.
        clearThreadLocals()
        this.filePath = filePath
        this.verifyHeader = null
        return try {
            ZipFile(filePath).use { zipFile ->
                if (!zipFile.isValidZipFile || !zipFile.isEncrypted) return false

                @Suppress("UNCHECKED_CAST")
                val headers = zipFile.fileHeaders as List<FileHeader>
                // Prefer the smallest encrypted file entry so CRC/MAC verification
                // stays cheap on large archives.
                val candidate =
                    headers
                        .filter { !it.isDirectory && it.isEncrypted }
                        .minByOrNull { it.uncompressedSize }
                        ?: headers.firstOrNull { !it.isDirectory }

                if (candidate != null) {
                    verifyHeader = candidate
                    true
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    override fun checkPassword(password: String): Boolean {
        val zipFile = zipFileThreadLocal.get() ?: return false
        val header = verifyHeader ?: return false

        val chars = password.toCharArray()
        return try {
            zipFile.setPassword(chars)
            // Fully drain the entry then close. ZipInputStream.close() verifies
            // the ZipCrypto CRC (or the AES authentication MAC), which rejects
            // the ~1/256 ZipCrypto false positives that pass a single-byte read.
            zipFile.getInputStream(header).use { stream ->
                val buffer = ByteArray(8 * 1024)
                while (stream.read(buffer) != -1) {
                    // discard
                }
            }
            true
        } catch (e: Exception) {
            false
        } finally {
            chars.fill('\u0000')
        }
    }

    override fun close() {
        clearThreadLocals()
        filePath = null
        verifyHeader = null
    }

    private fun clearThreadLocals() {
        try {
            zipFileThreadLocal.get()?.close()
        } catch (_: Exception) {
        }
        zipFileThreadLocal.remove()
    }
}
