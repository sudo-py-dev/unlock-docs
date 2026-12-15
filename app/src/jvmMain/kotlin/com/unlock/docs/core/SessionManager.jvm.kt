package com.unlock.docs.core

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Properties

actual object SessionManager {
    private fun sessionFile(): File {
        val dir = File(System.getProperty("user.home"), ".unlockdocs/sessions")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "resumption.properties")
    }

    private fun loadProps(): Properties {
        val props = Properties()
        val file = sessionFile()
        if (file.exists()) {
            try {
                FileInputStream(file).use { props.load(it) }
            } catch (e: Exception) {
            }
        }
        return props
    }

    private fun saveProps(props: Properties) {
        try {
            FileOutputStream(sessionFile()).use { props.store(it, "UnlockDocs Sessions") }
        } catch (e: Exception) {
        }
    }

    /**
     * Stable, collision-resistant session key from canonical path + size + mtime.
     * Old String.hashCode() keys are ignored (cannot be migrated without the path).
     */
    internal fun sessionKey(filePath: String): String {
        val file = File(filePath)
        val canonical =
            try {
                file.canonicalPath
            } catch (_: Exception) {
                file.absolutePath
            }
        val size = if (file.isFile) file.length() else -1L
        val mtime = if (file.isFile) file.lastModified() else 0L
        val material = "$canonical|$size|$mtime"
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { b -> "%02x".format(b) }
    }

    actual fun saveSession(
        filePath: String,
        mode: String,
        offset: Long,
    ) {
        val props = loadProps()
        props.setProperty(sessionKey(filePath), offset.toString())
        saveProps(props)
    }

    actual fun getSession(filePath: String): Long? {
        val props = loadProps()
        return props.getProperty(sessionKey(filePath))?.toLongOrNull()
    }

    actual fun clearSession(filePath: String) {
        val props = loadProps()
        props.remove(sessionKey(filePath))
        saveProps(props)
    }
}
