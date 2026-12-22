package com.typeflow.app

import org.junit.Assert.assertEquals
import org.junit.Test

class InputCommitterTest {
    @Test
    fun returnsSuccessWhenEditorAcceptsText() {
        assertEquals(InputCommitter.Result.SUCCESS) {
            InputCommitter.commit { true }
        }
    }

    @Test
    fun returnsRejectedWhenEditorDeclinesText() {
        assertEquals(InputCommitter.Result.REJECTED) {
            InputCommitter.commit { false }
        }
    }

    @Test
    fun returnsConnectionErrorWhenEditorThrows() {
        assertEquals(InputCommitter.Result.CONNECTION_ERROR) {
            InputCommitter.commit { throw IllegalStateException("disconnected") }
        }
    }
}
