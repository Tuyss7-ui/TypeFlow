package com.typeflow.app

/**
 * Splits text into user-perceived character clusters for consistent IME commits.
 * Covers combining marks, variation selectors, emoji modifiers, ZWJ sequences,
 * keycaps, CRLF, and paired regional-indicator flags.
 */
object UnicodeText {
    fun splitGraphemes(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        val points = value.codePoints().toArray()
        val result = ArrayList<String>()
        var current = StringBuilder()
        var regionalCount = 0
        var previous = -1

        for (cp in points) {
            val isRegional = cp in 0x1F1E6..0x1F1FF
            val joinsPrevious = current.isNotEmpty() && (
                (previous == 0x000D && cp == 0x000A) ||
                (!isControl(previous) && (isExtend(cp) || cp == 0x200D || previous == 0x200D)) ||
                (isRegional && previous in 0x1F1E6..0x1F1FF && regionalCount % 2 == 1)
            )
            if (!joinsPrevious && current.isNotEmpty()) {
                result.add(current.toString())
                current = StringBuilder()
                regionalCount = 0
            }
            current.appendCodePoint(cp)
            if (isRegional) regionalCount++ else if (cp != 0x200D && !isExtend(cp)) regionalCount = 0
            previous = cp
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }

    private fun isControl(cp: Int): Boolean {
        val type = Character.getType(cp)
        return type == Character.CONTROL.toInt() ||
            type == Character.LINE_SEPARATOR.toInt() ||
            type == Character.PARAGRAPH_SEPARATOR.toInt()
    }

    private fun isExtend(cp: Int): Boolean {
        val type = Character.getType(cp)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            cp in 0xFE00..0xFE0F || cp in 0xE0100..0xE01EF ||
            cp in 0x1F3FB..0x1F3FF || cp == 0x20E3 ||
            cp == 0x200C || cp in 0xE0020..0xE007F
    }
}
