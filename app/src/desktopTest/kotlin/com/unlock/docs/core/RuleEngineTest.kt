package com.unlock.docs.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RuleEngineTest {
    @Test
    fun alwaysIncludesTheOriginalWord() {
        assertTrue(RuleEngine.applyRules("secret").contains("secret"))
    }

    @Test
    fun capitalizesFirstLetter() {
        assertTrue(RuleEngine.applyRules("secret").contains("Secret"))
    }

    @Test
    fun addsAllCapsWhenAnyLetterIsLowercase() {
        assertTrue(RuleEngine.applyRules("secret").contains("SECRET"))
    }

    @Test
    fun appends123() {
        assertTrue(RuleEngine.applyRules("secret").contains("secret123"))
    }

    @Test
    fun appliesBasicLeetspeak() {
        val results = RuleEngine.applyRules("password")
        assertTrue(results.contains("p4ssw0rd"), results.toString())
    }

    @Test
    fun resultsAreDistinct() {
        val results = RuleEngine.applyRules("aaa")
        assertEquals(results.size, results.distinct().size)
    }

    @Test
    fun emptyWordOnlyProducesEmptyAnd123() {
        assertEquals(listOf("", "123"), RuleEngine.applyRules(""))
    }

    @Test
    fun alreadyCapitalizedWordDoesNotDuplicateCapitalizeRule() {
        val results = RuleEngine.applyRules("Secret")
        // Original + ALL CAPS + append 123 + leet. Capitalize-first is skipped.
        assertTrue(results.contains("Secret"))
        assertTrue(results.contains("SECRET"))
        assertTrue(results.contains("Secret123"))
        assertEquals(1, results.count { it == "Secret" })
    }
}
