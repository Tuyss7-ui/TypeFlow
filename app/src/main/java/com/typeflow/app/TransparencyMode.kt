package com.typeflow.app

import android.content.Context
import android.util.Log

/** Explicit disclosure preference for TypeFlow IME sessions; enabled by default. */
object TransparencyMode {
    const val PREFERENCE_KEY = "typeflow_transparency_enabled"
    private const val TAG = "TypeFlow-Automation"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences("typeflow_preferences", Context.MODE_PRIVATE)
            .getBoolean(PREFERENCE_KEY, true)

    fun logSessionStart(context: Context, targetPackage: String?) {
        if (!isEnabled(context)) return
        Log.i(TAG, "automated=true session=start target=${targetPackage ?: "unknown"}")
    }

    fun logSessionStop(context: Context, reason: String) {
        if (!isEnabled(context)) return
        Log.i(TAG, "automated=true session=stop reason=$reason")
    }
}
