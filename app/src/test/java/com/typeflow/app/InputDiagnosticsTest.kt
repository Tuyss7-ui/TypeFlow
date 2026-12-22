package com.typeflow.app

import org.junit.Assert.assertEquals
import org.junit.Test

class InputDiagnosticsTest {
    @Test fun reportsIntervalsAndLateCount() {
        val diagnostics = InputDiagnostics(50)
        diagnostics.recordAccepted(0)
        diagnostics.recordAccepted(40)
        diagnostics.recordAccepted(120)
        assertEquals(
            "Berhasil 3 • target 50 ms • aktual rata-rata 60 ms • rentang 40–80 ms • terlambat >20 ms: 1",
            diagnostics.report()
        )
    }

    @Test fun pauseBreaksIntervalMeasurement() {
        val diagnostics = InputDiagnostics(50)
        diagnostics.recordAccepted(100)
        diagnostics.breakInterval()
        diagnostics.recordAccepted(10_000)
        assertEquals("Berhasil 2 • jeda target 50 ms", diagnostics.report())
    }

    @Test fun emptySessionHasClearReport() {
        assertEquals("Diagnostik: belum ada input berhasil", InputDiagnostics(50).report())
    }
}
