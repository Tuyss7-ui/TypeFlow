package com.typeflow.app

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class TypeFlowImeService : InputMethodService() {
    private val handler = Handler(Looper.getMainLooper())
    private var characters: List<String> = emptyList()
    private var index = 0
    private var delayMs = 50
    private lateinit var statusView: TextView
    private lateinit var progressView: TextView
    private lateinit var progressBar: ProgressBar

    private val ticker = object : Runnable {
        override fun run() {
            val state = TypeFlowState.snapshot()
            if (!state.running || state.paused) {
                refreshStatus()
                return
            }
            if (isSensitiveField(currentInputEditorInfo)) {
                stopTyping("Diblokir: kolom password/sensitif")
                return
            }
            val connection = currentInputConnection
            if (connection == null) {
                stopTyping("Kolom input tidak tersedia")
                return
            }
            if (index >= characters.size) {
                stopTyping("Selesai")
                return
            }

            val accepted = connection.commitText(characters[index], 1)
            if (!accepted) {
                stopTyping("Input ditolak oleh aplikasi tujuan")
                return
            }
            index++
            TypeFlowState.advance()
            refreshStatus()

            if (index >= characters.size) {
                stopTyping("Selesai")
            } else {
                handler.postDelayed(this, delayMs.toLong())
            }
        }
    }

    override fun onCreateInputView(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(0xFF171725.toInt())
        }
        val heading = TextView(this).apply {
            text = "TypeFlow Keyboard"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
        }
        statusView = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFD0CBEA.toInt())
            setPadding(0, dp(6), 0, dp(4))
        }
        progressView = TextView(this).apply {
            textSize = 12f
            setTextColor(0xFFB8B4D0.toInt())
        }
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
        }

        panel.addView(heading)
        panel.addView(statusView)
        panel.addView(progressView)
        panel.addView(progressBar)
        panel.addView(makeButton("Mulai") { startTyping() })
        panel.addView(makeButton("Jeda / Lanjut") { togglePause() })
        panel.addView(makeButton("Stop") { stopTyping("Dihentikan pengguna") })
        panel.addView(makeButton("Tutup keyboard") {
            stopTyping("Dihentikan")
            requestHideSelf(0)
        })
        refreshStatus()
        return panel
    }

    private fun makeButton(textValue: String, action: () -> Unit) =
        Button(this).apply {
            text = textValue
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun startTyping() {
        handler.removeCallbacks(ticker)
        val draft = TypeFlowState.snapshot()
        if (draft.text.isEmpty()) {
            stopTyping("Belum ada teks. Isi di aplikasi TypeFlow.")
            return
        }
        if (isSensitiveField(currentInputEditorInfo)) {
            stopTyping("Diblokir: TypeFlow tidak berjalan di kolom password/sensitif")
            return
        }
        if (currentInputConnection == null) {
            stopTyping("Pilih kolom teks terlebih dahulu")
            return
        }

        characters = splitCodePoints(draft.text)
        index = 0
        delayMs = draft.delayMs.coerceIn(0, 1000)
        TypeFlowState.begin(characters.size)
        refreshStatus()
        handler.post(ticker)
    }

    private fun isSensitiveField(info: EditorInfo?): Boolean {
        val inputType = info?.inputType ?: return false
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT ->
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD

            InputType.TYPE_CLASS_NUMBER ->
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

            else -> false
        }
    }

    private fun togglePause() {
        val state = TypeFlowState.snapshot()
        if (!state.running && !state.paused) return
        if (state.paused) {
            TypeFlowState.setPaused(false)
            handler.removeCallbacks(ticker)
            handler.post(ticker)
        } else {
            TypeFlowState.setPaused(true)
            handler.removeCallbacks(ticker)
        }
        refreshStatus()
    }

    private fun stopTyping(message: String) {
        handler.removeCallbacks(ticker)
        TypeFlowState.stop(message)
        refreshStatus()
    }

    private fun splitCodePoints(value: String): List<String> {
        val result = ArrayList<String>()
        var offset = 0
        while (offset < value.length) {
            val codePoint = value.codePointAt(offset)
            result.add(String(Character.toChars(codePoint)))
            offset += Character.charCount(codePoint)
        }
        return result
    }

    private fun refreshStatus() {
        if (!::statusView.isInitialized) return
        val state = TypeFlowState.snapshot()
        statusView.text = state.status
        progressView.text = "${state.progress} / ${state.total} karakter"
        progressBar.progress = if (state.total == 0) 0
            else (state.progress * 100 / state.total).coerceIn(0, 100)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        stopTyping("Pilih kolom. Tekan Mulai untuk menjalankan.")
        super.onStartInput(attribute, restarting)
        if (isSensitiveField(attribute)) {
            TypeFlowState.stop("Diblokir: kolom password/sensitif")
            refreshStatus()
        }
    }

    override fun onFinishInput() {
        stopTyping("Dihentikan: kolom input kehilangan fokus")
        super.onFinishInput()
    }

    override fun onWindowHidden() {
        stopTyping("Dihentikan: keyboard ditutup")
        super.onWindowHidden()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        TypeFlowState.stop("Keyboard ditutup")
        super.onDestroy()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
