package com.unlock.docs.core

import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionManagerTest {
    private lateinit var home: File
    private var previousHome: String? = null

    @Before
    fun setUp() {
        previousHome = System.getProperty("user.home")
        home = File(System.getProperty("java.io.tmpdir"), "unlock-docs-session-test-${System.nanoTime()}")
        home.mkdirs()
        System.setProperty("user.home", home.absolutePath)
    }

    @After
    fun tearDown() {
        if (previousHome != null) System.setProperty("user.home", previousHome!!)
        home.deleteRecursively()
    }

    @Test
    fun sessionKeyIsStableForSameFileMetadata() {
        val file = File(home, "target.zip").apply { writeText("payload") }
        val a = SessionManager.sessionKey(file.absolutePath)
        val b = SessionManager.sessionKey(file.absolutePath)
        assertEquals(a, b)
        assertEquals(64, a.length) // sha-256 hex
    }

    @Test
    fun differentFilesGetDifferentKeys() {
        val a = File(home, "a.zip").apply { writeText("aaa") }
        val b = File(home, "b.zip").apply { writeText("bbb") }
        assertNotEquals(
            SessionManager.sessionKey(a.absolutePath),
            SessionManager.sessionKey(b.absolutePath),
        )
    }

    @Test
    fun saveGetClearRoundTrip() {
        val file = File(home, "doc.xlsx").apply { writeText("x") }
        SessionManager.saveSession(file.absolutePath, "WORDLIST", 42L)
        assertEquals(42L, SessionManager.getSession(file.absolutePath))
        SessionManager.clearSession(file.absolutePath)
        assertNull(SessionManager.getSession(file.absolutePath))
    }

    @Test
    fun oldHashCodeKeysAreIgnored() {
        val file = File(home, "legacy.zip").apply { writeText("legacy") }
        // Simulate a pre-1.3.0 session entry keyed by String.hashCode().
        val dir = File(home, ".unlockdocs/sessions").apply { mkdirs() }
        val props = File(dir, "resumption.properties")
        props.writeText("${file.absolutePath.hashCode()}=99\n")
        assertNull(SessionManager.getSession(file.absolutePath))
    }

    @Test
    fun sessionKeyIsNotPlainHashCode() {
        val file = File(home, "x.zip").apply { writeText("x") }
        val key = SessionManager.sessionKey(file.absolutePath)
        assertTrue(key != file.absolutePath.hashCode().toString())
    }
}
