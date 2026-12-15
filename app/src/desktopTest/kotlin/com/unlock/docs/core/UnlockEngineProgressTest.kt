package com.unlock.docs.core

import com.unlock.docs.core.format.ArchiveHandler
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking
import org.junit.Test
import kotlin.test.assertEquals

class UnlockEngineProgressTest {
    @Test
    fun progressIsNotDoubleCountedOnHit() =
        runBlocking {
            val handler =
                object : ArchiveHandler {
                    override fun initialize(filePath: String) = true

                    override fun checkPassword(password: String) = password == "CORRECT"
                }
            val engine = UnlockEngine(handler, "unused")
            val found = engine.unlock(listOf("a", "b", "CORRECT").asFlow(), concurrency = 1)
            assertEquals("CORRECT", found)
            assertEquals(3L, engine.progress.value)
        }
}
