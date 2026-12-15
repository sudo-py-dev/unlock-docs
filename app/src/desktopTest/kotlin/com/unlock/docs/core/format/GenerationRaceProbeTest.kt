package com.unlock.docs.core.format

import org.junit.After
import org.junit.Test
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals

/**
 * QA probe (throwaway): zipFileForCurrentGeneration()/decryptorForCurrentGeneration()
 * read filePath first and the generation second, then tag the opened resource with
 * that generation. If initialize() publishes the new path and bumps the generation
 * between those two reads, the worker can open file A but label it with file B's
 * generation, so later checks on that worker use file A while B is current.
 */
class GenerationRaceProbeTest {
    private val fx = Fixtures()

    @After
    fun tearDown() = fx.close()

    private fun spinUntil(flag: AtomicBoolean) {
        val end = System.nanoTime() + 2_000_000_000L
        while (!flag.get() && System.nanoTime() < end) Thread.onSpinWait()
    }

    @Test
    fun zipWorkerRacingInitializeNeverUsesTheOldFile() {
        val a = fx.zip("race-a.zip", "passwordA").absolutePath
        val b = fx.zip("race-b.zip", "passwordB").absolutePath
        val pool = Executors.newSingleThreadExecutor()
        var stale = 0
        var missedB = 0
        val iterations = 400
        try {
            for (i in 1..iterations) {
                val handler = ZipHandlerImpl()
                handler.initialize(a)
                val started = AtomicBoolean(false)
                val f = pool.submit {
                    started.set(true)
                    handler.checkPassword("warmup")
                }
                spinUntil(started)
                handler.initialize(b)
                f.get()
                val acceptsA = pool.submit<Boolean> { handler.checkPassword("passwordA") }.get()
                val acceptsB = pool.submit<Boolean> { handler.checkPassword("passwordB") }.get()
                if (acceptsA) stale++
                if (!acceptsB) missedB++
                handler.close()
            }
        } finally {
            pool.shutdownNow()
        }
        println("RACE zip: iterations=$iterations acceptedOldPasswordA=$stale missedPasswordB=$missedB")
        assertEquals(0, stale, "worker accepted passwordA of file A while file B was current")
        assertEquals(0, missedB, "worker rejected passwordB of file B")
    }

    @Test
    fun officeWorkerRacingInitializeNeverUsesTheOldFile() {
        val a = fx.encryptedOffice("race-a.xlsx", "passwordA").absolutePath
        val b = fx.encryptedOffice("race-b.xlsx", "passwordB").absolutePath
        val pool = Executors.newSingleThreadExecutor()
        var stale = 0
        var missedB = 0
        val iterations = 400
        try {
            for (i in 1..iterations) {
                val handler = OfficeHandlerImpl()
                handler.initialize(a)
                val started = AtomicBoolean(false)
                val f = pool.submit {
                    started.set(true)
                    handler.checkPassword("warmup")
                }
                spinUntil(started)
                handler.initialize(b)
                f.get()
                val acceptsA = pool.submit<Boolean> { handler.checkPassword("passwordA") }.get()
                val acceptsB = pool.submit<Boolean> { handler.checkPassword("passwordB") }.get()
                if (acceptsA) stale++
                if (!acceptsB) missedB++
                handler.close()
            }
        } finally {
            pool.shutdownNow()
        }
        println("RACE office: iterations=$iterations acceptedOldPasswordA=$stale missedPasswordB=$missedB")
        assertEquals(0, stale, "worker accepted passwordA of file A while file B was current")
        assertEquals(0, missedB, "worker rejected passwordB of file B")
    }

    /**
     * Workers loop calling checkPassword while the main thread switches A -> B once.
     * Only checks that both start and finish after initialize(B) returned are judged:
     * at that point file B is current, so passwordA must never be accepted and
     * passwordB must be accepted. Repeated over many rounds.
     */
    private fun switchOnce(
        rounds: Int,
        newHandler: () -> ArchiveHandler,
        a: String,
        b: String,
    ): Pair<Int, Int> {
        var staleA = 0
        var missedB = 0
        repeat(rounds) {
            val handler = newHandler()
            handler.initialize(a)
            val stop = AtomicBoolean(false)
            val published = java.util.concurrent.atomic.AtomicLong(Long.MAX_VALUE)
            val localStale = AtomicInteger(0)
            val localMissed = AtomicInteger(0)
            val pool = Executors.newFixedThreadPool(4)
            val workers =
                (1..4).map { w ->
                    pool.submit {
                        var i = 0
                        while (!stop.get()) {
                            val pw = if ((i++ + w) % 2 == 0) "passwordA" else "passwordB"
                            val start = System.nanoTime()
                            val ok = handler.checkPassword(pw)
                            val end = System.nanoTime()
                            val pub = published.get()
                            if (start > pub && end > pub) {
                                if (pw == "passwordA" && ok) localStale.incrementAndGet()
                                if (pw == "passwordB" && !ok) localMissed.incrementAndGet()
                            }
                        }
                    }
                }
            Thread.sleep(1)
            handler.initialize(b)
            published.set(System.nanoTime())
            Thread.sleep(15)
            stop.set(true)
            workers.forEach { it.get() }
            pool.shutdownNow()
            handler.close()
            staleA += localStale.get()
            missedB += localMissed.get()
        }
        return staleA to missedB
    }

    @Test
    fun zipChecksStartedAfterSwitchNeverUseTheOldFile() {
        val a = fx.zip("sw-a.zip", "passwordA").absolutePath
        val b = fx.zip("sw-b.zip", "passwordB").absolutePath
        val (stale, missed) = switchOnce(200, { ZipHandlerImpl() }, a, b)
        println("RACE zip switch-once: rounds=200 acceptedOldPasswordA=$stale missedPasswordB=$missed")
        assertEquals(0, stale, "checks started after initialize(B) accepted passwordA")
        assertEquals(0, missed, "checks started after initialize(B) rejected passwordB")
    }

    @Test
    fun officeChecksStartedAfterSwitchNeverUseTheOldFile() {
        val a = fx.encryptedOffice("sw-a.xlsx", "passwordA").absolutePath
        val b = fx.encryptedOffice("sw-b.xlsx", "passwordB").absolutePath
        val (stale, missed) = switchOnce(200, { OfficeHandlerImpl() }, a, b)
        println("RACE office switch-once: rounds=200 acceptedOldPasswordA=$stale missedPasswordB=$missed")
        assertEquals(0, stale, "checks started after initialize(B) accepted passwordA")
        assertEquals(0, missed, "checks started after initialize(B) rejected passwordB")
    }
}
