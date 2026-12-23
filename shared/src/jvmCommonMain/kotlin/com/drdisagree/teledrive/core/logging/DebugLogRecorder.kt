package com.drdisagree.teledrive.core.logging

import com.drdisagree.teledrive.core.common.LogSink
import com.drdisagree.teledrive.core.files.AppStoragePaths
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DebugLogRecorder(private val storagePaths: AppStoragePaths) : LogSink {

    private val lock = Any()
    private val timestamps = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    private val directory get() = File(storagePaths.filesDir, LOG_DIR)
    private val current get() = File(directory, CURRENT_FILE)
    private val previous get() = File(directory, PREVIOUS_FILE)

    override fun write(level: Char, tag: String, message: String, throwable: Throwable?) {
        synchronized(lock) {
            runCatching {
                val line = buildString {
                    append(timestamps.format(Date())).append(' ')
                    // Keep structured diagnostics only. Caller-supplied text and stack
                    // traces can contain personal filenames and authentication data.
                    val source = tag.takeIf { SAFE_TAG.matches(it) } ?: "App"
                    append(level).append('/').append(source)
                    throwable?.let { append(" [").append(it::class.simpleName).append(']') }
                    append('\n')
                }
                if (!current.exists()) {
                    File(directory, "teledrive.log").delete()
                    File(directory, "teledrive.1.log").delete()
                }
                directory.mkdirs()
                if (current.length() > MAX_FILE_BYTES) {
                    previous.delete()
                    current.renameTo(previous)
                }
                current.appendText(line)
            }
        }
    }

    fun export(): File? = synchronized(lock) {
        val sources = listOf(previous, current).filter { it.isFile && it.length() > 0 }
        if (sources.isEmpty()) return null
        val target = File(storagePaths.cacheDir, EXPORT_FILE)
        target.outputStream().use { output ->
            sources.forEach { source -> source.inputStream().use { it.copyTo(output) } }
        }
        target
    }

    fun clear() = synchronized(lock) {
        directory.deleteRecursively()
        File(storagePaths.cacheDir, EXPORT_FILE).delete()
    }

    private companion object {
        const val LOG_DIR = "logs"
        val SAFE_TAG = Regex("[A-Za-z][A-Za-z0-9_]{0,40}")
        // Never share logs written by older, free-form recorders.
        const val CURRENT_FILE = "events-v2.log"
        const val PREVIOUS_FILE = "events-v2.1.log"
        const val EXPORT_FILE = "teledrive-log.txt"
        const val MAX_FILE_BYTES = 1024L * 1024
    }
}
