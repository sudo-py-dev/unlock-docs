package com.unlock.docs.core

import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Test
import kotlin.test.assertEquals

/**
 * Documents the contract for M6: session offsets are counted in base-password
 * space, then rules expand each remaining base word.
 */
class SessionResumeRulesTest {
    @Test
    fun resumeSkipsBaseWordsBeforeRuleExpansion() =
        runBlocking {
            val base = listOf("alpha", "bravo", "charlie", "delta")
            val offset = 2L
            var skipped = 0L
            val remaining =
                base
                    .asFlow()
                    .toList()
                    .filter {
                        if (skipped < offset) {
                            skipped++
                            false
                        } else {
                            true
                        }
                    }
            assertEquals(listOf("charlie", "delta"), remaining)

            val expanded = remaining.flatMap { RuleEngine.applyRules(it) }
            // Original words are always first in the rule expansion.
            assertEquals("charlie", expanded.first())
            assertEquals(true, expanded.contains("charlie123"))
            assertEquals(false, expanded.contains("alpha"))
            assertEquals(false, expanded.contains("bravo"))
        }
}
