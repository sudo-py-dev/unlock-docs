package com.unlock.docs.core

import com.unlock.docs.core.format.Fixtures
import com.unlock.docs.core.format.OfficeHandlerImpl
import com.unlock.docs.core.format.ZipHandlerImpl
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking
import net.lingala.zip4j.model.enums.EncryptionMethod
import org.junit.After
import org.junit.Test
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Regression: initialize()/close() used to ThreadLocal.remove() only on the caller.
 * UnlockEngine checks passwords on Dispatchers.IO workers, which kept file A's cache
 * after switching to file B.
 */
class HandlerReuseAcrossWorkersTest {
    private val fx = Fixtures()

    @After
    fun tearDown() = fx.close()

    @Test
    fun sharedZipHandlerFindsSecondFilePasswordThroughEngine() =
        runBlocking {
            val handler = ZipHandlerImpl()
            val fileA = fx.zip("a-aes.zip", "passwordA")
            val fileB = fx.zip("b-aes.zip", "passwordB")

            val foundA =
                UnlockEngine(handler, fileA.absolutePath).unlock(
                    listOf("nope", "passwordA", "later").asFlow(),
                    concurrency = 8,
                )
            assertEquals("passwordA", foundA)

            val foundB =
                UnlockEngine(handler, fileB.absolutePath).unlock(
                    listOf("nope-1", "passwordA", "passwordB").asFlow(),
                    concurrency = 8,
                )
            assertEquals("passwordB", foundB)
        }

    @Test
    fun sharedZipCryptoHandlerFindsSecondFilePasswordThroughEngine() =
        runBlocking {
            val handler = ZipHandlerImpl()
            val fileA = fx.zip("a-zc.zip", "passwordA", EncryptionMethod.ZIP_STANDARD)
            val fileB = fx.zip("b-zc.zip", "passwordB", EncryptionMethod.ZIP_STANDARD)

            assertEquals(
                "passwordA",
                UnlockEngine(handler, fileA.absolutePath).unlock(
                    listOf("passwordA").asFlow(),
                    concurrency = 8,
                ),
            )
            assertEquals(
                "passwordB",
                UnlockEngine(handler, fileB.absolutePath).unlock(
                    listOf("nope", "passwordA", "passwordB").asFlow(),
                    concurrency = 8,
                ),
            )
        }

    @Test
    fun sharedOfficeHandlerFindsSecondFilePasswordThroughEngine() =
        runBlocking {
            val handler = OfficeHandlerImpl()
            val fileA = fx.encryptedOffice("a.xlsx", "passwordA")
            val fileB = fx.encryptedOffice("b.xlsx", "passwordB")

            assertEquals(
                "passwordA",
                UnlockEngine(handler, fileA.absolutePath).unlock(
                    listOf("passwordA").asFlow(),
                    concurrency = 8,
                ),
            )
            assertEquals(
                "passwordB",
                UnlockEngine(handler, fileB.absolutePath).unlock(
                    listOf("nope-1", "passwordA", "passwordB").asFlow(),
                    concurrency = 8,
                ),
            )
        }

    @Test
    fun workerThreadRejectsOldPasswordAfterReinitializeZip() {
        val handler = ZipHandlerImpl()
        val fileA = fx.zip("worker-a.zip", "passwordA")
        val fileB = fx.zip("worker-b.zip", "passwordB")
        handler.initialize(fileA.absolutePath)

        val pool = Executors.newSingleThreadExecutor()
        try {
            // Warm the worker's ThreadLocal on file A.
            val warmed =
                pool.submit<Boolean> { handler.checkPassword("passwordA") }.get(5, TimeUnit.SECONDS)
            assertTrue(warmed)

            handler.initialize(fileB.absolutePath)

            val acceptsB =
                pool.submit<Boolean> { handler.checkPassword("passwordB") }.get(5, TimeUnit.SECONDS)
            val acceptsA =
                pool.submit<Boolean> { handler.checkPassword("passwordA") }.get(5, TimeUnit.SECONDS)
            assertTrue(acceptsB, "worker should accept file B password after re-init")
            assertFalse(acceptsA, "worker must not still accept file A password")
        } finally {
            handler.close()
            pool.shutdownNow()
        }
    }

    @Test
    fun workerThreadRejectsOldPasswordAfterReinitializeOffice() {
        val handler = OfficeHandlerImpl()
        val fileA = fx.encryptedOffice("worker-a.xlsx", "passwordA")
        val fileB = fx.encryptedOffice("worker-b.xlsx", "passwordB")
        handler.initialize(fileA.absolutePath)

        val pool = Executors.newSingleThreadExecutor()
        try {
            val warmed =
                pool.submit<Boolean> { handler.checkPassword("passwordA") }.get(5, TimeUnit.SECONDS)
            assertTrue(warmed)

            handler.initialize(fileB.absolutePath)

            val acceptsB =
                pool.submit<Boolean> { handler.checkPassword("passwordB") }.get(5, TimeUnit.SECONDS)
            val acceptsA =
                pool.submit<Boolean> { handler.checkPassword("passwordA") }.get(5, TimeUnit.SECONDS)
            assertTrue(acceptsB)
            assertFalse(acceptsA)
        } finally {
            handler.close()
            pool.shutdownNow()
        }
    }
}
