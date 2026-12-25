package com.typeflow.app

/**
 * Process-local state shared by the editor Activity and the IME service.
 * No preferences, database, files, or account storage are used.
 */
object TypeFlowState {
    data class Snapshot(
        val text: String,
        val delayMs: Int,
        val progress: Int,
        val total: Int,
        val running: Boolean,
        val paused: Boolean,
        val status: String
    )

    private var text: String = ""
    private var delayMs: Int = 50
    private var progress: Int = 0
    private var total: Int = 0
    private var running: Boolean = false
    private var paused: Boolean = false
    private var status: String = "Siap"

    @Synchronized
    fun setDraft(value: String, delay: Int) {
        if (running || paused) return
        text = value
        delayMs = delay.coerceIn(0, 1000)
        progress = 0
        total = value.codePointCount(0, value.length)
        status = if (value.isBlank()) "Belum ada teks" else "Teks siap digunakan"
    }

    @Synchronized
    fun snapshot(): Snapshot = Snapshot(
        text, delayMs, progress, total, running, paused, status
    )

    @Synchronized
    fun begin(characterCount: Int) {
        progress = 0
        total = characterCount
        running = characterCount > 0
        paused = false
        status = if (characterCount == 0) "Tidak ada teks" else "Sedang memasukkan teks"
    }

    @Synchronized
    fun advance() {
        progress = (progress + 1).coerceAtMost(total)
        if (progress >= total) {
            running = false
            paused = false
            status = "Selesai"
        }
    }

    @Synchronized
    fun setPaused(value: Boolean) {
        if (!running) return
        paused = value
        status = if (value) "Dijeda" else "Dilanjutkan"
    }

    @Synchronized
    fun stop(message: String = "Dihentikan") {
        running = false
        paused = false
        status = message
    }

    @Synchronized
    fun clear() {
        text = ""
        delayMs = 50
        progress = 0
        total = 0
        running = false
        paused = false
        status = "Teks dibersihkan"
    }
}
