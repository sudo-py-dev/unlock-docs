package com.unlock.docs.utils

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PatternGeneratorTest {
    @Test
    fun generatesAllCombinationsForATinyCharset() =
        runBlocking {
            val passwords = PatternGenerator.generatePasswords("ab", 1, 2).toList()
            assertEquals(
                listOf("a", "b", "aa", "ab", "ba", "bb"),
                passwords,
            )
        }

    @Test
    fun countMatchesGeneratedSize() =
        runBlocking {
            val charset = "abc"
            val generated = PatternGenerator.generatePasswords(charset, 1, 3).toList()
            assertEquals(PatternGenerator.countPasswords(charset, 1, 3), generated.size.toLong())
        }

    @Test
    fun emptyCharsetYieldsNothing() =
        runBlocking {
            assertEquals(emptyList(), PatternGenerator.generatePasswords("", 1, 3).toList())
            assertEquals(0, PatternGenerator.countPasswords("", 1, 3))
        }

    @Test
    fun invalidLengthRangeYieldsNothing() =
        runBlocking {
            assertEquals(emptyList(), PatternGenerator.generatePasswords("ab", 3, 1).toList())
            assertEquals(0, PatternGenerator.countPasswords("ab", 3, 1))
            assertEquals(emptyList(), PatternGenerator.generatePasswords("ab", 0, 2).toList())
            assertEquals(0, PatternGenerator.countPasswords("ab", 0, 2))
        }

    @Test
    fun countDoesNotOverflowForHugeRanges() {
        // A huge range should saturate at Long.MAX_VALUE rather than wrap.
        val count = PatternGenerator.countPasswords("abcdefghijklmnopqrstuvwxyz0123456789", 1, 20)
        assertEquals(Long.MAX_VALUE, count)
    }

    @Test
    fun singleLengthProducesCharsetSizeResults() =
        runBlocking {
            val passwords = PatternGenerator.generatePasswords("xyz", 1, 1).toList()
            assertEquals(listOf("x", "y", "z"), passwords)
            assertEquals(3, PatternGenerator.countPasswords("xyz", 1, 1))
        }

    @Test
    fun generatedPasswordsAreUnique() =
        runBlocking {
            val passwords = PatternGenerator.generatePasswords("ab", 1, 3).toList()
            assertEquals(passwords.size, passwords.toSet().size)
            assertTrue(passwords.size > 1)
        }
}
