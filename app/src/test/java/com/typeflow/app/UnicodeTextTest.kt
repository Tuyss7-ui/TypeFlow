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

    @Test fun emptyTextHasNoClusters() {
        assertEquals(emptyList<String>(), UnicodeText.splitGraphemes(""))
    }
}
