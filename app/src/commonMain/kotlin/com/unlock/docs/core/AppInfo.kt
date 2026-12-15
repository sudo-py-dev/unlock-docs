package com.unlock.docs.core

object AppInfo {
    /** Single source of truth for the user-facing version string. Keep in sync with gradle.properties. */
    const val VERSION = "1.3.0"

    val LIBRARIES = listOf(
        "Compose Multiplatform" to "JetBrains",
        "Kotlinx Coroutines" to "JetBrains",
        "Zip4j" to "2.11.5",
        "Apache POI" to "5.2.5",
    )
}
