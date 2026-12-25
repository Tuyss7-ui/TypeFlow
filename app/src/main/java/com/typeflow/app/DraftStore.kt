package com.typeflow.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Opt-in local draft persistence.
 * Stored only in this app's private preferences; disabled by default.
 */
internal class DraftStore(context: Context) {
    data class Draft(val text: String, val delayMs: Int)

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun isEnabled(): Boolean = preferences.getBoolean(KEY_ENABLED, false)

    @Synchronized
    fun setEnabled(enabled: Boolean, currentText: String = "", delayMs: Int = 50) {
        if (enabled) {
            preferences.edit().putBoolean(KEY_ENABLED, true).apply()
            save(currentText, delayMs)
        } else {
            preferences.edit()
                .putBoolean(KEY_ENABLED, false)
                .remove(KEY_TEXT)
                .remove(KEY_DELAY)
                .commit()
        }
    }

    @Synchronized
    fun save(text: String, delayMs: Int, synchronous: Boolean = false) {
        if (!isEnabled()) return
        val editor = preferences.edit()
            .putString(KEY_TEXT, text)
            .putInt(KEY_DELAY, delayMs.coerceIn(0, 1000))
        if (synchronous) editor.commit() else editor.apply()
    }

    fun restore(): Draft? {
        if (!isEnabled()) return null
        return Draft(
            preferences.getString(KEY_TEXT, "").orEmpty(),
            preferences.getInt(KEY_DELAY, 50).coerceIn(0, 1000)
        )
    }

    @Synchronized
    fun clear() {
        preferences.edit().remove(KEY_TEXT).remove(KEY_DELAY).commit()
    }

    companion object {
        private const val PREFERENCES_NAME = "typeflow_local_draft"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_TEXT = "text"
        private const val KEY_DELAY = "delay_ms"
    }
}
