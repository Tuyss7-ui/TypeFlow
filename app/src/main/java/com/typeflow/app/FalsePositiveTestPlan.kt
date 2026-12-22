package com.typeflow.app

/** Authorized false-positive evaluation cases; no concealment procedures. */
object FalsePositiveTestPlan {
    val cases = listOf(
        "Manual typing in a normal text field should not be labelled automated.",
        "TypeFlow IME use should be classified according to the target's published policy.",
        "A target should distinguish IME commitText input from browser script injection.",
        "Repeat tests across supported Android and target application versions.",
        "Record versions, input method, expected result, and observed result."
    )
}
