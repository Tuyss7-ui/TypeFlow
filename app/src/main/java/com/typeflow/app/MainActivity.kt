package com.typeflow.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

class MainActivity : Activity() {
    private val blue = Color.rgb(37, 99, 235)
    private val lightBlue = Color.rgb(96, 165, 250)
    private val bg = Color.rgb(248, 250, 252)
    private val white = Color.WHITE
    private val ink = Color.rgb(23, 32, 51)
    private val muted = Color.rgb(100, 116, 139)
    private val line = Color.rgb(226, 232, 240)
    private val pale = Color.rgb(239, 246, 255)
    private lateinit var content: LinearLayout
    private lateinit var homeTab: TextView
    private lateinit var editorTab: TextView
    private lateinit var settingsTab: TextView
    private lateinit var editor: EditText
    private lateinit var delayBar: SeekBar
    private lateinit var countLabel: TextView
    private lateinit var delayLabel: TextView
    private lateinit var estimateLabel: TextView
    private lateinit var statusLabel: TextView
    private lateinit var progressLabel: TextView
    private lateinit var draftStore: DraftStore
    private var fontSize = 16
    private var pageNow = 0
    private var suppressWatcher = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = white
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        fontSize = getSharedPreferences("typeflow_preferences", Context.MODE_PRIVATE).getInt("editor_font_size", 16).coerceIn(14, 20)
        draftStore = DraftStore(this)
        draftStore.restore()?.let { TypeFlowState.setDraft(it.text, it.delayMs) }
        buildShell()
        showPage(0)
        checkForUpdates(false)
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = shape(white, 0, line)
        }
        homeTab = tab("⌂", "Beranda", 0)
        editorTab = tab("✎", "Editor", 1)
        settingsTab = tab("⚙", "Pengaturan", 2)
        nav.addView(homeTab, LinearLayout.LayoutParams(0, dp(54), 1f))
        nav.addView(editorTab, LinearLayout.LayoutParams(0, dp(54), 1f))
        nav.addView(settingsTab, LinearLayout.LayoutParams(0, dp(54), 1f))
        root.addView(nav)
        setContentView(root)
    }

    private fun tab(icon: String, title: String, page: Int) = TextView(this).apply {
        text = icon + "\n" + title
        textSize = 11f
        gravity = Gravity.CENTER
        setTextColor(muted)
        setOnClickListener { showPage(page) }
    }

    private fun showPage(page: Int) {
        pageNow = page
        content.removeAllViews()
        content.addView(when (page) {
            0 -> homePage()
            1 -> editorPage()
            else -> settingsPage()
        })
        listOf(homeTab, editorTab, settingsTab).forEachIndexed { i, tab ->
            tab.setTextColor(if (i == page) blue else muted)
            tab.typeface = if (i == page) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            tab.background = if (i == page) shape(pale, 13, line) else null
        }
    }

    private fun page(): Pair<LinearLayout, LinearLayout> {
        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false; setBackgroundColor(bg) }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(20), dp(20), dp(28)) }
        scroll.addView(body)
        val wrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(scroll, LinearLayout.LayoutParams(-1, -1)) }
        return Pair(wrapper, body)
    }

    private fun header(subtitle: String): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val logo = TextView(this).apply {
            text = "TF"; textSize = 17f; gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD; setTextColor(white); background = shape(blue, 14)
        }
        row.addView(logo, LinearLayout.LayoutParams(dp(46), dp(46)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        brand.addView(label("TypeFlow", 18f, ink, true))
        brand.addView(label(subtitle, 10f, muted, true))
        row.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label("v" + versionName(), 11f, blue, true))
        return row
    }

    private fun homePage(): android.view.View {
        val (wrap, body) = page()
        body.addView(header("PRODUCTIVITY KEYBOARD"))
        val hero = card()
        hero.addView(label("Teks, lebih teratur.", 24f, ink, true))
        hero.addView(label("Siapkan teks, atur interval, lalu jalankan melalui keyboard TypeFlow pada kolom teks pilihanmu.", 14f, muted), lp(7))
        hero.addView(action("Buka editor", true) { showPage(1) }, lp(17))
        body.addView(hero, lp(22))

        val keyboard = card()
        keyboard.addView(label("Status keyboard", 15f, ink, true))
        val enabled = isEnabled()
        val selected = isSelected()
        val message = when {
            selected -> "TypeFlow sedang dipilih sebagai keyboard aktif."
            enabled -> "TypeFlow sudah aktif. Pilih TypeFlow saat kolom teks terbuka."
            else -> "TypeFlow belum diaktifkan di pengaturan Android."
        }
        keyboard.addView(label(message, 13f, muted), lp(8))
        keyboard.addView(action(if (enabled) "Pilih keyboard" else "Aktifkan TypeFlow", false) {
            if (enabled) picker() else startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, lp(12))
        body.addView(keyboard, lp(14))

        val features = card()
        features.addView(label("Fitur utama", 15f, ink, true))
        features.addView(info("01", "Editor teks", "Tulis atau tempel teks dalam area kerja."))
        features.addView(info("02", "Interval input", "Atur jeda dari 0 sampai 1000 ms."))
        features.addView(info("03", "Kontrol proses", "Mulai, jeda, lanjutkan, dan Stop melalui panel keyboard."))
        body.addView(features, lp(14))

        val update = card()
        update.addView(label("Pembaruan aplikasi", 15f, ink, true))
        update.addView(label("Pemeriksaan versi menggunakan koneksi HTTPS.", 13f, muted), lp(8))
        update.addView(action("Periksa pembaruan", false) { checkForUpdates(true) }, lp(12))
        body.addView(update, lp(14))
        return wrap
    }

    private fun editorPage(): android.view.View {
        val (wrap, body) = page()
        body.addView(header("EDITOR TEKS"))
        body.addView(label("Siapkan teks", 23f, ink, true), lp(20))
        body.addView(label("Draft lokal opsional. Secara default teks hanya berada di memori aplikasi.", 13f, muted), lp(3))

        val draftCard = card()
        val draftSwitch = Switch(this).apply {
            text = "Simpan draft lokal di perangkat"
            textSize = 14f
            setTextColor(ink)
            isChecked = draftStore.isEnabled()
        }
        draftCard.addView(draftSwitch)
        draftCard.addView(label("Jika aktif, teks disimpan di penyimpanan privat aplikasi agar bisa dipulihkan setelah aplikasi ditutup sistem. Matikan untuk menghapus salinan draft lokal.", 11f, muted), lp(6))
        draftSwitch.setOnCheckedChangeListener { _, enabled ->
            val current = TypeFlowState.snapshot()
            draftStore.setEnabled(enabled, current.text, current.delayMs)
            Toast.makeText(this, if (enabled) "Penyimpanan draft lokal aktif" else "Penyimpanan draft lokal dimatikan dan salinan dihapus", Toast.LENGTH_SHORT).show()
        }
        body.addView(draftCard, lp(12))

        val input = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(label("Area input", 15f, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        countLabel = label("0 karakter", 11f, blue, true)
        row.addView(countLabel)
        input.addView(row)
        editor = EditText(this).apply {
            setTextColor(ink); setHintTextColor(muted); hint = "Tulis atau tempel teks di sini..."
            textSize = fontSize.toFloat(); gravity = Gravity.TOP or Gravity.START
            minLines = 7; maxLines = 12
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setPadding(dp(14), dp(14), dp(14), dp(14)); background = shape(white, 12, line)
        }
        input.addView(editor, lp(12))
        input.addView(action("Bersihkan teks", false) {
            TypeFlowState.clear()
            draftStore.clear()
            suppressWatcher = true
            editor.setText("")
            delayBar.progress = 50
            suppressWatcher = false
            refreshEditor()
        }, lp(10))
        body.addView(input, lp(14))

        val delay = card()
        delay.addView(label("Interval input", 15f, ink, true))
        val delayRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        delayRow.addView(label("Jeda antar karakter", 13f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        delayLabel = label("50 ms", 17f, blue, true)
        delayRow.addView(delayLabel)
        delay.addView(delayRow, lp(10))
        delayBar = SeekBar(this).apply {
            max = 1000; progress = 50
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
            thumbTintList = android.content.res.ColorStateList.valueOf(lightBlue)
        }
        delay.addView(delayBar, lp(4))
        val range = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(label("0 ms", 10f, muted), LinearLayout.LayoutParams(0, -2, 1f))
            addView(label("1000 ms", 10f, muted))
        }
        delay.addView(range)
        estimateLabel = label("Perkiraan durasi: 0 detik", 12f, muted)
        delay.addView(estimateLabel, lp(8))
        body.addView(delay, lp(14))

        val status = card()
        status.addView(label("Status proses", 15f, ink, true))
        statusLabel = label("Siap digunakan", 13f, blue, true)
        progressLabel = label("0 / 0 karakter", 12f, muted)
        status.addView(statusLabel, lp(8))
        status.addView(progressLabel, lp(2))
        body.addView(status, lp(14))

        val keyboard = card()
        keyboard.addView(label("Jalankan melalui keyboard", 15f, ink, true))
        keyboard.addView(label("Pilih TypeFlow sebagai keyboard. Tekan Mulai pada panel keyboard; tombol Jeda/Lanjut dan Stop tersedia di sana.", 13f, muted), lp(7))
        keyboard.addView(action("Pilih TypeFlow", true) { picker() }, lp(12))
        keyboard.addView(action("Pengaturan keyboard Android", false) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, lp(8))
        body.addView(keyboard, lp(14))

        editor.setText(TypeFlowState.snapshot().text)
        delayBar.progress = TypeFlowState.snapshot().delayMs
        editor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!suppressWatcher) {
                    val state = TypeFlowState.snapshot()
                    if (state.running || state.paused) {
                        suppressWatcher = true
                        editor.setText(state.text)
                        editor.setSelection(editor.text.length)
                        suppressWatcher = false
                        refreshEditor()
                        return
                    }
                    val value = s?.toString().orEmpty()
                    TypeFlowState.setDraft(value, delayBar.progress)
                    draftStore.save(value, delayBar.progress)
                    refreshEditor()
                }
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        delayBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                if (!suppressWatcher) {
                    val state = TypeFlowState.snapshot()
                    if (state.running || state.paused) {
                        suppressWatcher = true
                        delayBar.progress = state.delayMs
                        suppressWatcher = false
                        refreshEditor()
                        return
                    }
                    val text = editor.text?.toString().orEmpty()
                    TypeFlowState.setDraft(text, value)
                    draftStore.save(text, value)
                    refreshEditor()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        refreshEditor()
        return wrap
    }

    private fun settingsPage(): android.view.View {
        val (wrap, body) = page()
        body.addView(header("PREFERENSI APLIKASI"))
        body.addView(label("Pengaturan", 23f, ink, true), lp(20))

        val appearance = card()
        val fontLabel = label("Ukuran teks: " + fontSize + " sp", 13f, muted)
        fontLabel.tag = "fontSizeLabel"
        appearance.addView(label("Tampilan editor", 15f, ink, true))
        appearance.addView(fontLabel, lp(8))
        val fontBar = SeekBar(this).apply {
            min = 14; max = 20; progress = fontSize
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
            thumbTintList = android.content.res.ColorStateList.valueOf(lightBlue)
        }
        appearance.addView(fontBar, lp(4))
        appearance.addView(label("Preferensi ukuran teks disimpan di perangkat.", 11f, muted))
        fontBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                fontSize = value.coerceIn(14, 20)
                fontLabel.text = "Ukuran teks: " + fontSize + " sp"
                getSharedPreferences("typeflow_preferences", Context.MODE_PRIVATE).edit().putInt("editor_font_size", fontSize).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        body.addView(appearance, lp(14))

        val updates = card()
        updates.addView(label("Pembaruan & versi", 15f, ink, true))
        updates.addView(label("Versi terpasang: " + versionName(), 13f, muted), lp(8))
        updates.addView(action("Periksa pembaruan", true) { checkForUpdates(true) }, lp(12))
        updates.addView(action("Riwayat perubahan", false) { changelog() }, lp(8))
        body.addView(updates, lp(14))

        val privacy = card()
        privacy.addView(label("Privasi & keamanan", 15f, ink, true))
        privacy.addView(label("Penyimpanan draft lokal bersifat opsional dan nonaktif secara default. Jika diaktifkan, teks disimpan di penyimpanan privat aplikasi. Jangan gunakan untuk password atau informasi rahasia. Kolom password dan input sensitif tetap diblokir.", 13f, muted), lp(8))
        privacy.addView(action("Baca informasi privasi", false) { privacyDialog() }, lp(12))
        body.addView(privacy, lp(14))

        val about = card()
        about.addView(label("Tentang TypeFlow", 15f, ink, true))
        about.addView(label("TypeFlow membantu memasukkan teks yang telah disiapkan. Aplikasi tidak menyamarkan input atau melewati mekanisme keamanan Android maupun aplikasi lain.", 13f, muted), lp(8))
        body.addView(about, lp(14))
        return wrap
    }

    private fun info(number: String, title: String, detail: String): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.TOP; setPadding(0, dp(12), 0, 0) }
        row.addView(label(number, 12f, blue, true), LinearLayout.LayoutParams(dp(32), -2))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(label(title, 13f, ink, true))
        col.addView(label(detail, 12f, muted))
        row.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
        return row
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = shape(white, 18, line)
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(2), 0, dp(2))
    }

    private fun action(title: String, primary: Boolean, callback: () -> Unit) = TextView(this).apply {
        text = title; textSize = 14f; gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (primary) white else blue)
        setPadding(dp(16), dp(13), dp(16), dp(13))
        background = shape(if (primary) blue else pale, 13, if (primary) blue else line)
        isClickable = true; isFocusable = true
        setOnClickListener { callback() }
    }

    private fun shape(fill: Int, radius: Int, stroke: Int = Color.TRANSPARENT) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radius).toFloat()
        if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
    }

    private fun lp(top: Int = 0) = LinearLayout.LayoutParams(-1, -2).apply { if (top > 0) topMargin = dp(top) }

    private fun refreshEditor() {
        if (!::editor.isInitialized) return
        val state = TypeFlowState.snapshot()
        val editingLocked = state.running || state.paused
        editor.isEnabled = !editingLocked
        delayBar.isEnabled = !editingLocked
        countLabel.text = state.text.codePointCount(0, state.text.length).toString() + " karakter"
        delayLabel.text = state.delayMs.toString() + " ms"
        statusLabel.text = state.status
        progressLabel.text = state.progress.toString() + " / " + state.total + " karakter"
        estimateLabel.text = "Perkiraan durasi: " + duration(state.text.codePointCount(0, state.text.length).toLong() * state.delayMs)
    }

    private fun duration(ms: Long): String {
        val sec = (ms + 999L) / 1000L
        return when {
            sec < 60 -> sec.toString() + " detik"
            sec < 3600 -> (sec / 60).toString() + " mnt " + (sec % 60) + " dtk"
            else -> (sec / 3600).toString() + " jam " + ((sec % 3600) / 60) + " mnt"
        }
    }

    private fun versionName(): String = try {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0).versionName ?: "1.7.0"
    } catch (_: Exception) { "1.6.0" }

    private fun isEnabled(): Boolean =
        Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_INPUT_METHODS).orEmpty().contains("$packageName/.TypeFlowImeService")

    private fun isSelected(): Boolean =
        Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty().contains("$packageName/.TypeFlowImeService")

    private fun picker() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
    }

    private fun checkForUpdates(showCurrent: Boolean) {
        if (showCurrent) Toast.makeText(this, "Memeriksa pembaruan...", Toast.LENGTH_SHORT).show()
        Thread {
            var conn: HttpsURLConnection? = null
            try {
                val url = URL("https://raw.githubusercontent.com/Udin680/TypeFlow/main/version.json")
                require(url.protocol == "https" && url.host == "raw.githubusercontent.com")
                conn = url.openConnection() as HttpsURLConnection
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 6000; conn.readTimeout = 6000; conn.useCaches = false
                conn.requestMethod = "GET"
                conn.setRequestProperty("Accept", "application/json")
                conn.setRequestProperty("User-Agent", "TypeFlow-Android")
                if (conn.responseCode != HttpURLConnection.HTTP_OK) throw IllegalStateException("Server pembaruan tidak merespons.")
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                if (raw.length > 16384) throw IllegalStateException("Data pembaruan terlalu besar.")
                val data = JSONObject(raw)
                val latest = data.optInt("latestVersionCode", 1).coerceAtLeast(1)
                val minimum = data.optInt("minVersionCode", 1).coerceAtLeast(1)
                val name = data.optString("latestVersionName", "versi terbaru").take(32)
                val msg = data.optString("message", "Pembaruan TypeFlow tersedia.").take(500)
                val release = Uri.parse(data.optString("releaseUrl"))
                if (release.scheme != "https" || release.host != "github.com" ||
                    release.path?.startsWith("/Udin680/TypeFlow/releases") != true) {
                    throw IllegalStateException("Alamat pembaruan tidak valid.")
                }
                @Suppress("DEPRECATION")
                val installed = packageManager.getPackageInfo(packageName, 0).versionCode
                handler.post {
                    if (isFinishing || isDestroyed) return@post
                    when {
                        installed < minimum -> updateDialog(name, msg, release.toString(), true)
                        installed < latest -> updateDialog(name, msg, release.toString(), false)
                        showCurrent -> AlertDialog.Builder(this).setTitle("TypeFlow sudah terbaru")
                            .setMessage("Versi " + versionName() + " sudah merupakan versi terbaru.")
                            .setPositiveButton("Tutup", null).show()
                    }
                }
            } catch (e: Exception) {
                handler.post {
                    if (showCurrent && !isFinishing && !isDestroyed)
                        AlertDialog.Builder(this).setTitle("Pemeriksaan gagal")
                            .setMessage(e.message ?: "Periksa koneksi internet.")
                            .setPositiveButton("Tutup", null).show()
                }
            } finally { conn?.disconnect() }
        }.start()
    }

    private fun updateDialog(version: String, message: String, url: String, mandatory: Boolean) {
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (mandatory) "Pembaruan wajib tersedia" else "Pembaruan tersedia")
            .setMessage("TypeFlow " + version + "\n\n" + message + "\n\nHalaman rilis akan dibuka untuk mengunduh APK. Android tetap meminta konfirmasi sebelum pemasangan.")
            .setPositiveButton("Buka pembaruan") { _, _ -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        if (mandatory) dialog.setCancelable(false).setNegativeButton("Keluar") { _, _ -> finish() }
        else dialog.setNegativeButton("Nanti", null)
        dialog.show()
    }

    private fun changelog() {
        AlertDialog.Builder(this).setTitle("Riwayat perubahan")
            .setMessage("TypeFlow 1.7.0\n• Peningkatan kestabilan proses dan verifikasi build otomatis.\n• Pemeriksaan pembaruan menggunakan alamat repositori resmi terbaru.\n\nTypeFlow 1.6.0\n• Penanganan koneksi input yang ditolak atau terputus.\n• Proses dihentikan jika kolom tujuan berubah.\n• Pemeriksaan target input sebelum setiap pengiriman teks.\n\nTypeFlow 1.6.0\n• Perbaikan status proses setelah keyboard ditutup atau kehilangan fokus.\n• Penjadwalan input jeda 0 ms dibuat lebih ramah terhadap respons UI.\n• Status editor diperbarui saat kembali dari keyboard.\n\nTypeFlow 1.5.0\n• Dashboard, editor, dan pengaturan dalam navigasi bawah.\n• Identitas visual biru-putih.\n• Pengaturan ukuran teks editor.\n• Status keyboard dan pemeriksaan pembaruan.\n\nTypeFlow 1.4.0\n• Estimasi durasi input.\n• Pemeriksaan pembaruan HTTPS.\n\nTypeFlow 1.3.0\n• Editor teks dan interval input.\n• Kontrol Mulai, Jeda/Lanjut, dan Stop dari keyboard.")
            .setPositiveButton("Tutup", null).show()
    }

    private fun privacyDialog() {
        AlertDialog.Builder(this).setTitle("Privasi & keamanan")
            .setMessage("Draft lokal nonaktif secara default. Jika diaktifkan, teks disimpan di penyimpanan privat aplikasi pada perangkat ini dan dapat dihapus dengan mematikan opsi atau menekan Bersihkan teks. Jangan simpan password atau informasi rahasia. Kolom password dan input sensitif diblokir. Pemeriksaan pembaruan hanya mengambil metadata versi dari endpoint HTTPS resmi TypeFlow.")
            .setPositiveButton("Mengerti", null).show()
    }

    override fun onPause() {
        if (::draftStore.isInitialized && draftStore.isEnabled()) {
            val state = TypeFlowState.snapshot()
            // Do not overwrite the persisted draft with a stale snapshot while input is active.
            if (!state.running && !state.paused) {
                draftStore.save(state.text, state.delayMs, synchronous = true)
            }
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::content.isInitialized) {
            if (pageNow == 0 && content.childCount > 0) showPage(0)
            else if (pageNow == 1 && ::editor.isInitialized) refreshEditor()
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
