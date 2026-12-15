package com.unlock.docs.utils

/** Returns a single path segment safe to use under an app cache directory. */
fun sanitizeCacheFileName(displayName: String?): String {
    val raw = displayName?.trim().orEmpty()
    val backslash = '\u005c'
    val leaf = raw
        .substringAfterLast('/')
        .substringAfterLast(backslash)
        .replace("..", "_")
    val cleaned = leaf
        .map { ch ->
            if (ch.isLetterOrDigit() || ch == '.' || ch == '_' || ch == '-') ch else '_'
        }
        .joinToString("")
        .trim('.')
        .take(120)
    return if (cleaned.isBlank() || cleaned.all { it == '_' || it == '-' || it == '.' }) {
        "target_file"
    } else {
        cleaned
    }
}
