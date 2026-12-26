package com.drdisagree.teledrive.presentation

/**
 * A fresh process always checks on its first foreground entry, regardless of
 * the persisted background-worker timestamp. Rate-limit only repeated entry
 * events within the same process. Use a monotonic clock for elapsed time.
 */
internal class ForegroundUpdateCheckGate(
    private val nowNanos: () -> Long = System::nanoTime
) {
    private var lastAttempt: Long? = null

    fun tryBegin(force: Boolean = false): Boolean {
        val now = nowNanos()
        if (!force && lastAttempt?.let { now - it < COOLDOWN_NANOS } == true) {
            return false
        }
        lastAttempt = now
        return true
    }

    private companion object {
        const val COOLDOWN_NANOS = 60L * 1_000_000_000L
    }
}
