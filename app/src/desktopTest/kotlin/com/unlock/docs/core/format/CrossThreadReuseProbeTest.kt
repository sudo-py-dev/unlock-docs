package com.unlock.docs.core.format

import com.unlock.docs.core.UnlockEngine
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking
import net.lingala.zip4j.model.enums.EncryptionMethod
import org.junit.After
import org.junit.Test
import java.util.concurrent.Executors
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * QA probe (throwaway): the engine checks passwords on Dispatchers.IO worker threads,
 * while initialize() and close() run on the caller's thread. ThreadLocal.remove() only
 * clears the calling thread, so a worker that already cached file A may keep it.
 */
class CrossThreadReuseProbeTest {
    private val fx = Fixtures()

    @After
    fun tearDown() = fx.close()

    private fun <T> onWorker(pool: java.util.concurrent.ExecutorService, block: () -> T): T =
        pool.submit<T> { block() }.get()

    @Test
    fun zipWorkerThreadSeesTheNewFileAfterReinitialize() {
        val pool = Executors.newSingleThreadExecutor()
        try {
            val handler = ZipHandlerImpl()
            handler.initialize(fx.zip("a.zip", "passwordA").absolutePath)
            assertTrue(onWorker(pool) { handler.checkPassword("passwordA") })

            handler.initialize(fx.zip("b.zip", "passwordB").absolutePath)
            val acceptsB = onWorker(pool) { handler.checkPassword("passwordB") }
            val acceptsA = onWorker(pool) { handler.checkPassword("passwordA") }
            println("PROBE zip worker after reinit: acceptsB=$acceptsB acceptsA=$acceptsA")
            assertTrue(acceptsB, "worker thread rejected passwordB for the new file")
            assertFalse(acceptsA, "worker thread accepted passwordA from the previous file")
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun zipWorkerThreadSeesTheNewFileAfterCloseAndReinitialize() {
        val pool = Executors.newSingleThreadExecutor()
        try {
            val handler = ZipHandlerImpl()
            handler.initialize(fx.zip("a.zip", "passwordA", EncryptionMethod.ZIP_STANDARD).absolutePath)
            assertTrue(onWorker(pool) { handler.checkPassword("passwordA") })
            handler.close()

            handler.initialize(fx.zip("b.zip", "passwordB", EncryptionMethod.ZIP_STANDARD).absolutePath)
            val acceptsB = onWorker(pool) { handler.checkPassword("passwordB") }
            val acceptsA = onWorker(pool) { handler.checkPassword("passwordA") }
            println("PROBE zipcrypto worker after close+reinit: acceptsB=$acceptsB acceptsA=$acceptsA")
            assertTrue(acceptsB, "worker thread rejected passwordB for the new file")
            assertFalse(acceptsA, "worker thread accepted passwordA from the previous file")
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun officeWorkerThreadSeesTheNewFileAfterReinitialize() {
        val pool = Executors.newSingleThreadExecutor()
        try {
            val handler = OfficeHandlerImpl()
            handler.initialize(fx.encryptedOffice("a.xlsx", "passwordA").absolutePath)
            assertTrue(onWorker(pool) { handler.checkPassword("passwordA") })

            handler.initialize(fx.encryptedOffice("b.xlsx", "passwordB").absolutePath)
            val acceptsB = onWorker(pool) { handler.checkPassword("passwordB") }
            val acceptsA = onWorker(pool) { handler.checkPassword("passwordA") }
            println("PROBE office worker after reinit: acceptsB=$acceptsB acceptsA=$acceptsA")
            assertTrue(acceptsB, "worker thread rejected passwordB for the new file")
            assertFalse(acceptsA, "worker thread accepted passwordA from the previous file")
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun engineSecondZipUnlockInSameProcessFindsTheNewFilesPassword() =
        runBlocking {
            // One shared handler, as HandlerRegistry does for the whole app session.
            val handler = ZipHandlerImpl()
            val a = fx.zip("ea.zip", "passwordA").absolutePath
            val b = fx.zip("eb.zip", "passwordB").absolutePath
            val candidates = listOf("nope-1", "passwordA", "passwordB")

            val first = UnlockEngine(handler, a).unlock(candidates.asFlow(), concurrency = 2)
            println("PROBE engine zip first unlock (file A): $first")
            assertEquals("passwordA", first)

            val second = UnlockEngine(handler, b).unlock(candidates.asFlow(), concurrency = 2)
            println("PROBE engine zip second unlock (file B): $second")
            assertEquals("passwordB", second, "second unlock of file B reported: $second")
        }

    @Test
    fun engineSecondOfficeUnlockInSameProcessFindsTheNewFilesPassword() =
        runBlocking {
            val handler = OfficeHandlerImpl()
            val a = fx.encryptedOffice("ea.xlsx", "passwordA").absolutePath
            val b = fx.encryptedOffice("eb.xlsx", "passwordB").absolutePath
            val candidates = listOf("nope-1", "passwordA", "passwordB")

            val first = UnlockEngine(handler, a).unlock(candidates.asFlow(), concurrency = 2)
            println("PROBE engine office first unlock (file A): $first")
            assertEquals("passwordA", first)

            val second = UnlockEngine(handler, b).unlock(candidates.asFlow(), concurrency = 2)
            println("PROBE engine office second unlock (file B): $second")
            assertEquals("passwordB", second, "second unlock of file B reported: $second")
        }

    @Test
    fun engineFreshHandlerFindsSecondFilesPassword() =
        runBlocking {
            // Control: a brand-new handler per file must find passwordB.
            val b = fx.zip("eb.zip", "passwordB").absolutePath
            val found = UnlockEngine(ZipHandlerImpl(), b).unlock(listOf("nope-1", "passwordA", "passwordB").asFlow(), concurrency = 2)
            assertEquals("passwordB", found)
            assertNull(UnlockEngine(ZipHandlerImpl(), b).unlock(listOf("nope-1", "passwordA").asFlow(), concurrency = 2))
        }
}
