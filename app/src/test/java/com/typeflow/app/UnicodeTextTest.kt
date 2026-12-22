package com.typeflow.app

import org.junit.Assert.assertEquals
import org.junit.Test

class UnicodeTextTest {
    @Test fun keepsSupplementaryCharactersTogether() {
        assertEquals(listOf("A", "😀", "B"), UnicodeText.splitGraphemes("A😀B"))
    }

    @Test fun keepsCombiningMarksWithBase() {
        assertEquals(listOf("e\u0301", "x"), UnicodeText.splitGraphemes("e\u0301x"))
    }

    @Test fun keepsEmojiModifierAndVariationSelectorTogether() {
        assertEquals(listOf("✌️", "👍🏽"), UnicodeText.splitGraphemes("✌️👍🏽"))
    }

    @Test fun keepsJoinedEmojiSequenceTogether() {
        assertEquals(listOf("👩‍💻", "x"), UnicodeText.splitGraphemes("👩‍💻x"))
    }

    @Test fun pairsRegionalIndicatorsIntoFlags() {
        assertEquals(listOf("🇮🇩", "🇯🇵"), UnicodeText.splitGraphemes("🇮🇩🇯🇵"))
    }

    @Test fun combiningMarkDoesNotAttachAcrossLineBreak() {
        assertEquals(listOf("\\n", "\\u0301"), UnicodeText.splitGraphemes("\\n\\u0301"))
    }

    @Test fun keepsEmojiTagCharactersTogether() {
        val flag = "\\uD83C\\uDFF4\\uDB40\\uDC67\\uDB40\\uDC62\\uDB40\\uDC65\\uDB40\\uDC6E\\uDB40\\uDC67\\uDB40\\uDC7F"
        assertEquals(listOf(flag), UnicodeText.splitGraphemes(flag))
    }

    @Test fun emptyTextHasNoClusters() {
        assertEquals(emptyList<String>(), UnicodeText.splitGraphemes(""))
    }
}
