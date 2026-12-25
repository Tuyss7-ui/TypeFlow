package com.typeflow.app

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DraftStoreTest {
    private lateinit var context: Context
    private lateinit var store: DraftStore

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("typeflow_local_draft", Context.MODE_PRIVATE)
            .edit().clear().commit()
        store = DraftStore(context)
    }

    @Test
    fun draftStorageIsDisabledByDefault() {
        assertFalse(store.isEnabled())
        assertNull(store.restore())
    }

    @Test
    fun enablingStoragePersistsTextAndClampsDelay() {
        store.setEnabled(true, "Draft TypeFlow", 1500)

        assertTrue(store.isEnabled())
        val restored = store.restore()
        assertEquals("Draft TypeFlow", restored?.text)
        assertEquals(1000, restored?.delayMs)
    }

    @Test
    fun clearRemovesSavedTextAndRestoresDefaultDelay() {
        store.setEnabled(true, "Teks sementara", 250)
        store.clear()

        val restored = store.restore()
        assertEquals("", restored?.text)
        assertEquals(50, restored?.delayMs)
    }

    @Test
    fun disablingStorageDeletesSavedDraft() {
        store.setEnabled(true, "Jangan disimpan", 300)
        store.setEnabled(false)

        assertFalse(store.isEnabled())
        assertNull(store.restore())
    }

    @Test
    fun saveDoesNothingWhileStorageIsDisabled() {
        store.save("Tidak boleh tersimpan", 400)

        assertNull(store.restore())
    }
}
