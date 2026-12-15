package com.unlock.docs.utils

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FileNameSanitizerTest {
    @Test
    fun stripsPathTraversalAndSeparators() {
        assertEquals("secret.docx", sanitizeCacheFileName("../../etc/secret.docx"))
        assertEquals("evil.xlsx", sanitizeCacheFileName("foo\\bar\\evil.xlsx"))
        assertEquals("b.zip", sanitizeCacheFileName("a/b.zip"))
    }

    @Test
    fun replacesUnsafeCharacters() {
        assertEquals("my_file_name.txt", sanitizeCacheFileName("my file name.txt"))
        assertFalse(sanitizeCacheFileName("../x").contains(".."))
    }

    @Test
    fun blankBecomesFallback() {
        assertEquals("target_file", sanitizeCacheFileName("   "))
        assertEquals("target_file", sanitizeCacheFileName(null))
        assertEquals("target_file", sanitizeCacheFileName("..."))
    }
}
