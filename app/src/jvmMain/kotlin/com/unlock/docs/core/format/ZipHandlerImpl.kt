package com.unlock.docs.core.format

import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.FileHeader
import java.util.concurrent.atomic.AtomicLong

class ZipHandlerImpl : ArchiveHandler {
    // Bumped on every initialize()/close() so worker threads invalidate their
    // cached ZipFile without needing ThreadLocal.remove() on those threads.
    private val generation = AtomicLong(0)

    @Volatile
    private var filePath: String? = null

    @Volatile
    private var verifyHeader: FileHeader? = null

    private data class CachedZip(
        val generation: Long,
        val zipFile: ZipFile,
    )

    private val zipFileThreadLocal = ThreadLocal<CachedZip?>()

    override fun initialize(filePath: String): Boolean {
        clearCurrentThreadCache()
        this.verifyHeader = null
        this.filePath = filePath
        val ok =
            try {
                ZipFile(filePath).use { zipFile ->
                    if (!zipFile.isValidZipFile || !zipFile.isEncrypted) return@use false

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
        if (!ok) {
            this.filePath = null
            this.verifyHeader = null
        }
        // Invalidate every thread's cache after the new path/header are published.
        generation.incrementAndGet()
        return ok
    }

    override fun checkPassword(password: String): Boolean {
        val zipFile = zipFileForCurrentGeneration() ?: return false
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
        filePath = null
        verifyHeader = null
        generation.incrementAndGet()
        clearCurrentThreadCache()
    }

    private fun zipFileForCurrentGeneration(): ZipFile? {
        val path = filePath
        if (path == null) {
            clearCurrentThreadCache()
            return null
        }
        val gen = generation.get()
        val cached = zipFileThreadLocal.get()
        if (cached != null && cached.generation == gen) {
            return cached.zipFile
        }
        if (cached != null) {
            try {
                cached.zipFile.close()
            } catch (_: Exception) {
            }
            zipFileThreadLocal.remove()
        }
        return try {
            val zipFile = ZipFile(path)
            zipFileThreadLocal.set(CachedZip(gen, zipFile))
            zipFile
        } catch (_: Exception) {
            null
        }
    }

    private fun clearCurrentThreadCache() {
        val cached = zipFileThreadLocal.get() ?: return
        try {
            cached.zipFile.close()
        } catch (_: Exception) {
        }
        zipFileThreadLocal.remove()
    }
}
