package com.unlock.docs.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

actual object WordlistDownloader {
    /** Refuse downloads larger than 3× the curated expected size (minimum 1 MiB). */
    internal fun maxBytesFor(wordlist: CuratedWordlist): Long {
        val expected = (wordlist.expectedSizeMb * 1024f * 1024f).toLong()
        return (expected * 3).coerceAtLeast(1L * 1024L * 1024L)
    }

    private val cacheDir by lazy {
        val userHome = System.getProperty("user.home")
        val dir = File(userHome, ".unlockdocs/wordlists")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        dir
    }

    private fun getFile(wordlist: CuratedWordlist): File {
        val safeName = wordlist.name.replace(Regex("[^a-zA-Z0-9.-]"), "_") + ".txt"
        return File(cacheDir, safeName)
    }

    actual fun isDownloaded(wordlist: CuratedWordlist): Boolean {
        return getFile(wordlist).exists()
    }

    actual fun getLocalPath(wordlist: CuratedWordlist): String? {
        val file = getFile(wordlist)
        return if (file.exists()) file.absolutePath else null
    }

    actual fun downloadWordlist(wordlist: CuratedWordlist): Flow<Float> =
        flow {
            val file = getFile(wordlist)
            if (file.exists()) {
                emit(1.0f)
                return@flow
            }

            var connection: HttpURLConnection? = null
            var outputStream: FileOutputStream? = null
            try {
                val url = URL(wordlist.url)
                if (url.protocol != "https") {
                    throw Exception("Wordlist URL must use HTTPS")
                }
                connection = url.openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = true
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", "UnlockDocs/1.3 (+https://github.com/sudo-py-dev/unlock-docs)")
                connection.connect()

                val finalUrl = connection.url
                if (finalUrl == null || finalUrl.protocol != "https") {
                    throw Exception("Wordlist redirect left HTTPS")
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception("Server returned HTTP ${connection.responseCode} ${connection.responseMessage}")
                }

                val maxBytes = maxBytesFor(wordlist)
                val fileLength = connection.contentLengthLong
                if (fileLength > maxBytes) {
                    throw Exception("Wordlist Content-Length exceeds size limit")
                }

                val inputStream = connection.inputStream
                outputStream = FileOutputStream(file)

                val data = ByteArray(4096)
                var total: Long = 0
                var count: Int

                emit(0.0f)

                while (inputStream.read(data).also { count = it } != -1) {
                    total += count
                    if (total > maxBytes) {
                        throw Exception("Wordlist exceeds size limit of $maxBytes bytes")
                    }
                    outputStream.write(data, 0, count)
                    if (fileLength > 0) {
                        emit((total.toFloat() / fileLength.toFloat()).coerceAtMost(1.0f))
                    }
                }

                emit(1.0f)
            } catch (e: Exception) {
                if (file.exists()) file.delete()
                throw e
            } finally {
                outputStream?.close()
                connection?.disconnect()
            }
        }.flowOn(Dispatchers.IO)
}
