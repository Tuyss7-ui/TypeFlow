package com.typeflow.app

/**
 * Session-only performance counters. Records timestamps and counts, never text content.
 * This is for diagnosing TypeFlow's own delivery reliability, not changing input patterns.
 */
internal class InputDiagnostics(private val configuredDelayMs: Int) {
    private var lastCommitAt: Long? = null
    private var accepted = 0
    private var intervals = 0
    private var intervalSum = 0L
    private var intervalMin = Long.MAX_VALUE
    private var intervalMax = 0L
    private var lateIntervals = 0

    @Synchronized
    fun recordAccepted(nowMs: Long) {
        accepted++
        lastCommitAt?.let { previous ->
            val gap = (nowMs - previous).coerceAtLeast(0L)
            intervals++
            intervalSum += gap
            intervalMin = minOf(intervalMin, gap)
            intervalMax = maxOf(intervalMax, gap)
            if (gap > configuredDelayMs + 20L) lateIntervals++
        }
        lastCommitAt = nowMs
    }

    /** Exclude time spent paused from the session interval statistics. */
    @Synchronized
    fun breakInterval() { lastCommitAt = null }

    @Synchronized
    fun report(): String {
        if (accepted == 0) return "Diagnostik: belum ada input berhasil"
        if (intervals == 0) return "Berhasil $accepted • jeda target $configuredDelayMs ms"
        val average = intervalSum.toDouble() / intervals
        return "Berhasil $accepted • target $configuredDelayMs ms • " +
            "aktual rata-rata ${average.toLong()} ms • rentang $intervalMin–$intervalMax ms • " +
            "terlambat >20 ms: $lateIntervals"
    }
}
