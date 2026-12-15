package com.unlock.docs.core.format

import org.apache.poi.poifs.crypt.Decryptor
import org.apache.poi.poifs.crypt.EncryptionInfo
import org.apache.poi.poifs.filesystem.POIFSFileSystem
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class OfficeHandlerImpl : ArchiveHandler {
    // Bumped on every initialize()/close() so worker threads invalidate their
    // cached Decryptor without needing ThreadLocal.remove() on those threads.
    private val generation = AtomicLong(0)

    @Volatile
    private var filePath: String? = null

    private data class CachedDecryptor(
        val generation: Long,
        val fileSystem: POIFSFileSystem,
        val decryptor: Decryptor,
    )

    private val decryptorThreadLocal = ThreadLocal<CachedDecryptor?>()

    override fun initialize(filePath: String): Boolean {
        clearCurrentThreadCache()
        this.filePath = filePath
        val ok =
            try {
                POIFSFileSystem(File(filePath), true).use { fs ->
                    val info = EncryptionInfo(fs)
                    Decryptor.getInstance(info)
                    true
                }
            } catch (e: Exception) {
                false
            }
        if (!ok) {
            this.filePath = null
        }
        // Invalidate every thread's cache after the new path is published.
        generation.incrementAndGet()
        return ok
    }

    override fun checkPassword(password: String): Boolean {
        val cached = decryptorForCurrentGeneration() ?: return false
        return try {
            cached.decryptor.verifyPassword(password)
        } catch (e: Exception) {
            false
        }
    }

    override fun close() {
        filePath = null
        generation.incrementAndGet()
        clearCurrentThreadCache()
    }

    private fun decryptorForCurrentGeneration(): CachedDecryptor? {
        val path = filePath
        if (path == null) {
            clearCurrentThreadCache()
            return null
        }
        val gen = generation.get()
        val cached = decryptorThreadLocal.get()
        if (cached != null && cached.generation == gen) {
            return cached
        }
        if (cached != null) {
            try {
                cached.fileSystem.close()
            } catch (_: Exception) {
            }
            decryptorThreadLocal.remove()
        }
        return try {
            val fs = POIFSFileSystem(File(path), true)
            val decryptor = Decryptor.getInstance(EncryptionInfo(fs))
            val fresh = CachedDecryptor(gen, fs, decryptor)
            decryptorThreadLocal.set(fresh)
            fresh
        } catch (_: Exception) {
            null
        }
    }

    private fun clearCurrentThreadCache() {
        val cached = decryptorThreadLocal.get() ?: return
        try {
            cached.fileSystem.close()
        } catch (_: Exception) {
        }
        decryptorThreadLocal.remove()
    }
}
