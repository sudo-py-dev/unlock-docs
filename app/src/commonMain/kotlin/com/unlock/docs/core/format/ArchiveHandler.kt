package com.unlock.docs.core.format

interface ArchiveHandler {
    /**
     * Prepares the handler for the given file.
     * Returns true if the file is valid and requires a password.
     * Must reset any cached per-thread state from a previous file.
     */
    fun initialize(filePath: String): Boolean

    /**
     * Checks a specific password. Must be thread-safe.
     */
    fun checkPassword(password: String): Boolean

    /**
     * Releases per-thread resources held for the current file.
     * Safe to call more than once.
     */
    fun close() {}
}

object HandlerRegistry {
    var zipHandler: ArchiveHandler? = null
    var officeHandler: ArchiveHandler? = null
}
