package com.typeflow.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TypeFlowStateTest {
    @Before
    fun resetState() {
        TypeFlowState.clear()
    }

    @Test
    fun draftCountsUnicodeCodePointsAndClampsDelay() {
        TypeFlowState.setDraft("A😀B", 5000)

        val state = TypeFlowState.snapshot()
        assertEquals(3, state.total)
        assertEquals(1000, state.delayMs)
        assertEquals("A😀B", state.text)
    }

    @Test
    fun runningDraftCannotBeReplaced() {
        TypeFlowState.setDraft("original", 50)
        TypeFlowState.begin(8)
        TypeFlowState.setDraft("replacement", 100)

        val state = TypeFlowState.snapshot()
        assertEquals("original", state.text)
        assertTrue(state.running)
    }

    @Test
    fun progressCompletesAndClearsRunningState() {
        TypeFlowState.begin(2)
        TypeFlowState.advance()
        assertTrue(TypeFlowState.snapshot().running)

        TypeFlowState.advance()
        val state = TypeFlowState.snapshot()
        assertEquals(2, state.progress)
        assertFalse(state.running)
        assertFalse(state.paused)
        assertEquals("Selesai", state.status)
    }

    @Test
    fun pauseAndStopUpdateState() {
        TypeFlowState.begin(4)
        TypeFlowState.setPaused(true)
        assertTrue(TypeFlowState.snapshot().paused)

        TypeFlowState.stop("Dihentikan")
        val state = TypeFlowState.snapshot()
        assertFalse(state.running)
        assertFalse(state.paused)
        assertEquals("Dihentikan", state.status)
    }
}
