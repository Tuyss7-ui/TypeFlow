package com.typeflow.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection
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
    private val bg = Color.rgb(247, 250, 255)
    private val surface = Color.rgb(255, 255, 255)
    private val surfaceAlt = Color.rgb(239, 245, 255)
    private val purple = Color.rgb(42, 112, 218)
    private val cyan = Color.rgb(42, 112, 218)
    private val white = Color.rgb(29, 45, 70)
    private val muted = Color.rgb(105, 123, 148)

    private lateinit var editor: EditText
    private lateinit var delayLabel: TextView
    private lateinit var countLabel: TextView
    private lateinit var statusLabel: TextView
    private lateinit var progressLabel: TextView
    private lateinit var estimateLabel: TextView
    private lateinit var delayBar: SeekBar
    private var updating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        buildScreen()
        val state = TypeFlowState.snapshot()
        editor.setText(state.text)
        delayBar.progress = state.delayMs
        updateLabels()
        checkMandatoryUpdate()
    }

    private fun checkMandatoryUpdate() {
        Thread {
            var connection: HttpsURLConnection? = null
            try {
                val endpoint = URL("https://raw.githubusercontent.com/Tuyss7-ui/TypeFlow/main/version.json")
                require(endpoint.protocol == "https" && endpoint.host == "raw.githubusercontent.com")
                connection = endpoint.openConnection() as HttpsURLConnection
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.useCaches = false
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "TypeFlow-Android")

                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@Thread
                val payload = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (payload.length > 16_384) return@Thread

                val remote = JSONObject(payload)
                val latestCode = remote.optInt("latestVersionCode", 1).coerceAtLeast(1)
                val minimumVersion = remote.optInt("minVersionCode", 1).coerceAtLeast(1)
                val latestName = remote.optString("latestVersionName", "versi terbaru")
                val releaseUri = Uri.parse(remote.optString(
                    "releaseUrl",
                    "https://github.com/Tuyss7-ui/TypeFlow/releases/latest"
                ))
                if (releaseUri.scheme != "https" || releaseUri.host != "github.com") return@Thread
                val message = remote.optString(
                    "message",
                    "Pembaruan wajib tersedia untuk TypeFlow."
                ).take(500)

                @Suppress("DEPRECATION")
                val installedVersion = packageManager.getPackageInfo(packageName, 0).versionCode
                if (installedVersion < minimumVersion || installedVersion < latestCode) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            if (installedVersion < minimumVersion) {
                                showMandatoryUpdate(latestName, releaseUri.toString(), message)
                            } else {
                                showAvailableUpdate(latestName, releaseUri.toString(), message)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // If the trusted update endpoint is unavailable, keep the editor usable.
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun showAvailableUpdate(version: String, releaseUrl: String, message: String) {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("TypeFlow $version tersedia")
            .setMessage("$message\n\nVersi baru sudah tersedia. Perbarui untuk mendapatkan perbaikan keamanan dan fitur terbaru.")
            .setCancelable(true)
            .setPositiveButton("Lihat pembaruan") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)))
                } catch (_: Exception) {
                    Toast.makeText(this, "Tidak dapat membuka halaman pembaruan.", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Nanti", null)
            .show()
    }

    private fun showMandatoryUpdate(version: String, releaseUrl: String, message: String) {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("Pembaruan TypeFlow diperlukan")
            .setMessage("Versi terbaru: $version\n\n$message\n\nPerbarui aplikasi untuk melanjutkan.")
            .setCancelable(false)
            .setPositiveButton("Perbarui sekarang") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)))
                } catch (_: Exception) {
                    Toast.makeText(this, "Tidak dapat membuka halaman pembaruan.", Toast.LENGTH_LONG).show()
                    showMandatoryUpdate(version, releaseUrl, message)
                }
            }
            .setNegativeButton("Keluar") { _, _ -> finish() }
            .show()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
            clipToPadding = false
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(28))
        }
        scroll.addView(page)

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val mark = TextView(this).apply {
            text = "TF"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(purple, 16)
        }
        topRow.addView(mark, LinearLayout.LayoutParams(dp(48), dp(48)))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        brand.addView(label("TypeFlow", 19f, white, true))
        brand.addView(label("TEXT INPUT TOOL", 10f, muted, true))
        topRow.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        topRow.addView(pill("KEYBOARD", cyan))
        page.addView(topRow)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface, 20)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        hero.addView(label("Siapkan teks dengan mudah.", 21f, white, true))
        hero.addView(label(
            "Tulis atau tempel teks, atur jeda, lalu gunakan TypeFlow dari kolom teks pilihanmu.",
            13f, muted
        ))
        page.addView(hero, spacedParams(top = 20, bottom = 2))

        val editorCard = card()
        editorCard.addView(sectionTitle("Teks", "01"))
        editor = EditText(this).apply {
            isSaveEnabled = false
            setTextColor(white)
            setHintTextColor(Color.rgb(112, 120, 151))
            hint = "Mulai tulis atau tempel teks di sini"
            textSize = 15f
            gravity = Gravity.TOP or Gravity.START
            minLines = 6
            maxLines = 10
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = rounded(surfaceAlt, 14)
        }
        editorCard.addView(editor, spacedParams(top = 12))
        val editorMeta = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        editorMeta.addView(label("DRAFT TEXT", 10f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
        countLabel = label("0 karakter", 12f, cyan, true)
        editorMeta.addView(countLabel)
        editorCard.addView(editorMeta, spacedParams(top = 10))
        page.addView(editorCard, spacedParams(top = 16))

        val delayCard = card()
        delayCard.addView(sectionTitle("Pengaturan jeda", "02"))
        val delayHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        delayHeader.addView(label("Interval antar karakter", 13f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        delayLabel = label("50 ms", 18f, cyan, true)
        delayHeader.addView(delayLabel)
        delayCard.addView(delayHeader, spacedParams(top = 12))
        delayBar = SeekBar(this).apply {
            max = 1000
            progress = 50
            progressTintList = android.content.res.ColorStateList.valueOf(purple)
            thumbTintList = android.content.res.ColorStateList.valueOf(cyan)
        }
        delayCard.addView(delayBar, spacedParams(top = 4))
        val scale = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(label("0 ms", 10f, muted), LinearLayout.LayoutParams(0, -2, 1f))
            addView(label("1000 ms", 10f, muted))
        }
        delayCard.addView(scale)
        val estimateRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        estimateRow.addView(label("Perkiraan durasi", 12f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        estimateLabel = label("0 detik", 13f, cyan, true)
        estimateRow.addView(estimateLabel)
        delayCard.addView(estimateRow)
        page.addView(delayCard, spacedParams(top = 14))

        val keyboardCard = card()
        keyboardCard.addView(sectionTitle("Keyboard", "03"))
        keyboardCard.addView(label(
            "Aktifkan TypeFlow di pengaturan Android, lalu pilih sebagai keyboard saat kolom teks sudah terbuka.",
            13f, muted
        ), spacedParams(top = 10))
        keyboardCard.addView(primaryButton("Aktifkan TypeFlow") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, spacedParams(top = 14))
        keyboardCard.addView(secondaryButton("Pilih keyboard aktif") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }, spacedParams(top = 8))
        page.addView(keyboardCard, spacedParams(top = 14))

        val statusCard = card()
        statusCard.addView(sectionTitle("Status proses", "04"))
        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        statusRow.addView(label("Status", 13f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        statusLabel = pill("SIAP", cyan)
        statusRow.addView(statusLabel)
        statusCard.addView(statusRow, spacedParams(top = 12))
        progressLabel = label("0 / 0 karakter", 12f, muted)
        statusCard.addView(progressLabel, spacedParams(top = 8))
        page.addView(statusCard, spacedParams(top = 14))

        page.addView(secondaryButton("Bersihkan draft") {
            TypeFlowState.clear()
            updating = true
            editor.setText("")
            delayBar.progress = 50
            updating = false
            updateLabels()
        }, spacedParams(top = 14))

        val footer = label(
            "PRIVASI  •  Teks hanya berada di memori proses. Hindari memasukkan password atau informasi rahasia. TypeFlow tidak menyamarkan input otomatis.",
            11f, muted
        )
        footer.setPadding(dp(4), dp(18), dp(4), 0)
        page.addView(footer)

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

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(surface, 18)
        setPadding(dp(16), dp(15), dp(16), dp(15))
    }

    private fun sectionTitle(value: String, number: String): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(label(value, 12f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label(number, 11f, purple, true))
        return row
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun pill(value: String, color: Int) = TextView(this).apply {
        text = value
        textSize = 10f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(color)
        setPadding(dp(10), dp(6), dp(10), dp(6))
        background = rounded(Color.rgb(230, 240, 255), 30)
    }

    private fun primaryButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(purple)
        isAllCaps = false
        minHeight = dp(48)
        setOnClickListener { action() }
    }

    private fun secondaryButton(value: String, action: () -> Unit) = Button(this).apply {
        text = value
        textSize = 13f
        setTextColor(white)
        backgroundTintList = android.content.res.ColorStateList.valueOf(surfaceAlt)
        isAllCaps = false
        minHeight = dp(48)
        setOnClickListener { action() }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun spacedParams(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(-1, -2).apply {
            if (top > 0) topMargin = dp(top)
            if (bottom > 0) bottomMargin = dp(bottom)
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
        statusLabel.text = state.status.uppercase()
        progressLabel.text = "${state.progress} / ${state.total} karakter"
        val remainingMs = state.text.codePointCount(0, state.text.length).toLong() * state.delayMs
        estimateLabel.text = formatDuration(remainingMs)
    }

    override fun onResume() {
        super.onResume()
        if (::statusLabel.isInitialized) updateLabels()
    }

    private fun formatDuration(milliseconds: Long): String {
        val seconds = (milliseconds + 999L) / 1000L
        return when {
            seconds < 60 -> "$seconds detik"
            seconds < 3600 -> "${seconds / 60} mnt ${seconds % 60} dtk"
            else -> "${seconds / 3600} jam ${(seconds % 3600) / 60} mnt"
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
