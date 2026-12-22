package com.typeflow.app

import android.util.Log

/** Passive local diagnostics; does not inspect or evade target-site detectors. */
object DetectionDiagnostics {
    private const val TAG = "TypeFlow-Diagnostics"
    fun record(event: String, detail: String) {
        Log.i(TAG, "event=$event detail=$detail")
    }
}
