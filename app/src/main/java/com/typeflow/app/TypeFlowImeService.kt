package com.typeflow.app

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class TypeFlowImeService : InputMethodService() {
    private val handler = Handler(Looper.getMainLooper())
    private val blue = Color.rgb(37, 99, 235)
    private val pale = Color.rgb(239, 246, 255)
    private val ink = Color.rgb(23, 32, 51)
    private val muted = Color.rgb(100, 116, 139)
    private var characters: List<String> = emptyList()
    private var index = 0
    private var delayMs = 50
    private var targetPackageName: String? = null
    private var targetFieldId: Int = 0
    private var diagnostics: InputDiagnostics? = null
    private lateinit var diagnosticsView: TextView
    private lateinit var statusView: TextView
    private lateinit var progressView: TextView
    private lateinit var progressBar: ProgressBar

    private val ticker = object : Runnable {
        override fun run() {
            val state = TypeFlowState.snapshot()
            if (!state.running || state.paused) { refreshStatus(); return }
            val activeEditor = currentInputEditorInfo
            if (activeEditor == null || activeEditor.packageName != targetPackageName ||
                activeEditor.fieldId != targetFieldId) {
                stopTyping("Dihentikan: kolom tujuan berubah")
                return
            }
            if (isSensitiveField(activeEditor)) { stopTyping("Diblokir: kolom password/sensitif"); return }
            val connection = currentInputConnection
            if (connection == null) { stopTyping("Kolom input tidak tersedia"); return }
            if (index >= characters.size) { stopTyping("Selesai"); return }
            when (InputCommitter.commit { connection.commitText(characters[index], 1) }) {
                InputCommitter.Result.SUCCESS -> Unit
                InputCommitter.Result.REJECTED -> {
                    DetectionDiagnostics.record("input_rejected", "target=" + (targetPackageName ?: "unknown"))
                    stopTyping("Input ditolak oleh aplikasi tujuan")
                    return
                }
                InputCommitter.Result.CONNECTION_ERROR -> {
                    DetectionDiagnostics.record("connection_error", "target=" + (targetPackageName ?: "unknown"))
                    stopTyping("Koneksi kolom input terputus")
                    return
                }
            }
            diagnostics?.recordAccepted(SystemClock.uptimeMillis())
            index++
            TypeFlowState.advance()
            refreshStatus()
            if (index >= characters.size) stopTyping("Selesai") else handler.postDelayed(this, delayMs.coerceAtLeast(1).toLong())
        }
    }

    override fun onCreateInputView(): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = shape(Color.WHITE, 18, Color.rgb(226, 232, 240))
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "TF"; textSize = 15f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setTextColor(Color.WHITE); background = shape(blue, 12, blue)
        }
        top.addView(mark, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        brand.addView(text("TypeFlow", 16f, ink, true))
        brand.addView(text("TEXT INPUT PANEL", 9f, muted, true))
        if (TransparencyMode.isEnabled(this)) {
            brand.addView(text("AUTOMATED INPUT • TRANSPARENCY ON", 9f, blue, true))
        }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        panel.addView(top)
        statusView = text("Siap", 13f, blue, true)
        panel.addView(statusView, spaced(12))
        progressView = text("0 / 0 karakter", 11f, muted)
        panel.addView(progressView, spaced(2))
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progress = 0
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
        }
        panel.addView(progressBar, spaced(6))
        diagnosticsView = text("Diagnostik sesi belum dimulai", 10f, muted)
        panel.addView(diagnosticsView, spaced(4))
        panel.addView(button("Mulai", true) { startTyping() }, spaced(10))
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(button("Jeda / Lanjut", false) { togglePause() },
            LinearLayout.LayoutParams(0, dp(46), 1f).apply { rightMargin = dp(5) })
        controls.addView(button("Stop", false) { stopTyping("Dihentikan pengguna") },
            LinearLayout.LayoutParams(0, dp(46), 1f).apply { leftMargin = dp(5) })
        panel.addView(controls, spaced(7))
        panel.addView(button("Tutup keyboard", false) {
            stopTyping("Dihentikan"); requestHideSelf(0)
        }, spaced(7))
        refreshStatus()
        return panel
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(2), 0, dp(2))
    }

    private fun button(value: String, primary: Boolean, action: () -> Unit) = Button(this).apply {
        text = value; textSize = 12f; isAllCaps = false
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (primary) Color.WHITE else blue)
        minHeight = dp(46)
        backgroundTintList = android.content.res.ColorStateList.valueOf(if (primary) blue else pale)
        setOnClickListener { action() }
    }

    private fun shape(fill: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), stroke)
    }

    private fun spaced(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }

    private fun startTyping() {
        handler.removeCallbacks(ticker)
        val draft = TypeFlowState.snapshot()
        if (draft.text.isEmpty()) { stopTyping("Belum ada teks. Isi di aplikasi TypeFlow."); return }
        if (isSensitiveField(currentInputEditorInfo)) { stopTyping("Diblokir: kolom password/sensitif"); return }
        if (currentInputConnection == null) { stopTyping("Pilih kolom teks terlebih dahulu"); return }
        val editorInfo = currentInputEditorInfo
        if (editorInfo == null) { stopTyping("Info kolom input tidak tersedia"); return }
        targetPackageName = editorInfo.packageName
        targetFieldId = editorInfo.fieldId
        characters = UnicodeText.splitGraphemes(draft.text)
        index = 0
        delayMs = draft.delayMs.coerceIn(0, 1000)
        diagnostics = InputDiagnostics(delayMs)
        TypeFlowState.begin(characters.size)
        TransparencyMode.logSessionStart(this, targetPackageName)
        DetectionDiagnostics.record("session_start", "target=" + (targetPackageName ?: "unknown") + " characters=" + characters.size)
        refreshStatus()
        handler.post(ticker)
    }

    private fun isSensitiveField(info: EditorInfo?): Boolean {
        val inputType = info?.inputType ?: return false
        val cls = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (cls) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    private fun togglePause() {
        val state = TypeFlowState.snapshot()
        if (!state.running && !state.paused) return
        if (state.paused) {
            TypeFlowState.setPaused(false)
            diagnostics?.breakInterval()
            handler.removeCallbacks(ticker)
            handler.post(ticker)
        } else {
            TypeFlowState.setPaused(true)
            diagnostics?.breakInterval()
            handler.removeCallbacks(ticker)
        }
        refreshStatus()
    }

    private fun stopTyping(message: String) {
        handler.removeCallbacks(ticker)
        val previous = TypeFlowState.snapshot()
        if (previous.running || previous.paused || message == "Selesai") {
            TransparencyMode.logSessionStop(this, message)
            DetectionDiagnostics.record("session_stop", message)
        }
        TypeFlowState.stop(message)
        refreshStatus()
    }


    private fun refreshStatus() {
        if (!::statusView.isInitialized) return
        val state = TypeFlowState.snapshot()
        statusView.text = state.status
        if (::diagnosticsView.isInitialized) {
            diagnosticsView.text = diagnostics?.report() ?: "Diagnostik sesi belum dimulai"
        }
        progressView.text = state.progress.toString() + " / " + state.total + " karakter"
        progressBar.progress = if (state.total == 0) 0 else (state.progress * 100 / state.total).coerceIn(0, 100)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        stopTyping("Pilih kolom. Tekan Mulai untuk menjalankan.")
        super.onStartInput(attribute, restarting)
        if (isSensitiveField(attribute)) {
            TypeFlowState.stop("Diblokir: kolom password/sensitif")
            refreshStatus()
        }
    }

    private fun stopIfActive(message: String) {
        handler.removeCallbacks(ticker)
        val state = TypeFlowState.snapshot()
        if (state.running || state.paused) TypeFlowState.stop(message)
        refreshStatus()
    }

    override fun onFinishInput() {
        stopIfActive("Dihentikan: kolom input kehilangan fokus")
        super.onFinishInput()
    }

    override fun onWindowHidden() {
        stopIfActive("Dihentikan: keyboard ditutup")
        super.onWindowHidden()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        val state = TypeFlowState.snapshot()
        if (state.running || state.paused) TypeFlowState.stop("Keyboard ditutup")
        super.onDestroy()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
