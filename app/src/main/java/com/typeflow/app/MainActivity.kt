package com.typeflow.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 16, 24)
    private val card = Color.rgb(29, 29, 43)
    private val purple = Color.rgb(155, 135, 245)
    private val white = Color.WHITE
    private val muted = Color.rgb(190, 188, 210)

    private lateinit var editor: EditText
    private lateinit var delayLabel: TextView
    private lateinit var countLabel: TextView
    private lateinit var statusLabel: TextView
    private lateinit var progressLabel: TextView
    private lateinit var delayBar: SeekBar
    private var updating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        val state = TypeFlowState.snapshot()
        editor.setText(state.text)
        delayBar.progress = state.delayMs
        updateLabels()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
        }
        scroll.addView(page)

        val title = TextView(this).apply {
            text = "TypeFlow"
            textSize = 28f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }
        page.addView(title)
        page.addView(label("Keyboard teks manual • Android IME", 14f, muted))

        page.addView(sectionTitle("Teks yang akan dimasukkan"))
        editor = EditText(this).apply {
            isSaveEnabled = false
            setTextColor(white)
            setHintTextColor(Color.rgb(125, 124, 145))
            hint = "Tulis atau tempel teks di sini..."
            textSize = 16f
            gravity = Gravity.TOP or Gravity.START
            minLines = 7
            maxLines = 14
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(card)
        }
        page.addView(editor, matchWrap())
        countLabel = label("0 karakter", 12f, muted)
        page.addView(countLabel)

        page.addView(sectionTitle("Jeda antar karakter"))
        delayLabel = label("50 ms", 16f, purple)
        page.addView(delayLabel)
        delayBar = SeekBar(this).apply {
            max = 1000
            progress = 50
            progressTintList = android.content.res.ColorStateList.valueOf(purple)
            thumbTintList = android.content.res.ColorStateList.valueOf(purple)
        }
        page.addView(delayBar, matchWrap())
        page.addView(actionButton("Gunakan teks di keyboard TypeFlow") {
            updateStateFromEditor()
            Toast.makeText(
                this,
                "Teks siap. Pilih kolom tujuan di aplikasi lain, lalu pilih keyboard TypeFlow.",
                Toast.LENGTH_LONG
            ).show()
        })

        page.addView(sectionTitle("Penggunaan keyboard"))
        page.addView(actionButton("Aktifkan / atur keyboard TypeFlow") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        page.addView(actionButton("Pilih keyboard TypeFlow") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        page.addView(sectionTitle("Status"))
        statusLabel = label("Siap", 14f, white)
        progressLabel = label("0 / 0 karakter", 13f, muted)
        page.addView(statusLabel)
        page.addView(progressLabel)

        page.addView(actionButton("Bersihkan teks") {
            TypeFlowState.clear()
            updating = true
            editor.setText("")
            delayBar.progress = 50
            updating = false
            updateLabels()
        })
        page.addView(label(
            "Cara pakai: isi teks, aktifkan TypeFlow di pengaturan keyboard, pilih kolom tujuan di aplikasi lain, pilih keyboard TypeFlow, lalu tekan Mulai sendiri.",
            12f, muted
        ))
        page.addView(label(
            "Catatan: teks hanya disimpan dalam memori proses. Jika aplikasi ditutup paksa atau proses Android dihentikan, teks akan hilang. Beberapa kolom dapat membatasi input.",
            12f, muted
        ))

        editor.addTextChangedListener(SimpleTextWatcher { updateStateFromEditor() })
        delayBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                updateStateFromEditor()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        setContentView(scroll)
    }

    private fun updateStateFromEditor() {
        if (updating) return
        TypeFlowState.setDraft(editor.text?.toString().orEmpty(), delayBar.progress)
        updateLabels()
    }

    private fun updateLabels() {
        val state = TypeFlowState.snapshot()
        countLabel.text = "${state.text.codePointCount(0, state.text.length)} karakter"
        delayLabel.text = "${state.delayMs} ms"
        statusLabel.text = state.status
        progressLabel.text = "${state.progress} / ${state.total} karakter"
    }

    override fun onResume() {
        super.onResume()
        if (::statusLabel.isInitialized) updateLabels()
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setTextColor(white)
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(22), 0, dp(8))
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        setPadding(0, dp(5), 0, dp(5))
    }

    private fun actionButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        setTextColor(white)
        backgroundTintList = android.content.res.ColorStateList.valueOf(card)
        isAllCaps = false
        setOnClickListener { action() }
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
