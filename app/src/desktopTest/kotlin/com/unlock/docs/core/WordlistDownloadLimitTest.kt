package com.unlock.docs.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WordlistDownloadLimitTest {
    @Test
    fun maxBytesIsAtLeastOneMebibyte() {
        val tiny =
            CuratedWordlist(
                name = "tiny",
                description = "t",
                url = "https://example.com/t.txt",
                expectedSizeMb = 0.01f,
            )
        assertEquals(1L * 1024L * 1024L, WordlistDownloader.maxBytesFor(tiny))
    }

    @Test
    fun maxBytesIsThreeTimesExpectedForLargeLists() {
        val big =
            CuratedWordlist(
                name = "big",
                description = "b",
                url = "https://example.com/b.txt",
                expectedSizeMb = 8.5f,
            )
        val expected = (8.5f * 1024f * 1024f).toLong() * 3
        assertEquals(expected, WordlistDownloader.maxBytesFor(big))
        assertTrue(WordlistDownloader.maxBytesFor(big) > 20L * 1024L * 1024L)
    }
}
