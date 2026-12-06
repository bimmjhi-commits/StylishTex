package com.example.domain

data class FontStyleItem(
    val id: String,
    val name: String,
    val styledText: String,
)

object UnicodeFontConverter {

    private val scriptUpperExceptions = mapOf(
        'B' to 0x212C,
        'E' to 0x2130,
        'F' to 0x2131,
        'H' to 0x210B,
        'I' to 0x2110,
        'L' to 0x2112,
        'M' to 0x2133,
        'R' to 0x211B,
    )

    private val scriptLowerExceptions = mapOf(
        'e' to 0x212F,
        'g' to 0x210A,
        'o' to 0x2134,
    )

    private val frakturUpperExceptions = mapOf(
        'C' to 0x212D,
        'H' to 0x210C,
        'I' to 0x2111,
        'R' to 0x211C,
        'Z' to 0x2128,
    )

    private val doubleStruckUpperExceptions = mapOf(
        'C' to 0x2102,
        'H' to 0x210D,
        'N' to 0x2115,
        'P' to 0x2119,
        'Q' to 0x211A,
        'R' to 0x211D,
        'Z' to 0x2124,
    )

    private val smallCapsMap = mapOf(
        'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ',
        'f' to 'ꜰ', 'g' to 'ɢ', 'h' to 'ʜ', 'i' to 'ɪ', 'j' to 'ᴊ',
        'k' to 'ᴋ', 'l' to 'ʟ', 'm' to 'ᴍ', 'n' to 'ɴ', 'o' to 'ᴏ',
        'p' to 'ᴘ', 'q' to 'ǫ', 'r' to 'ʀ', 's' to 's', 't' to 'ᴛ',
        'u' to 'ᴜ', 'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x', 'y' to 'ʏ',
        'z' to 'ᴢ',
    )

    private val upsideDownMap: Map<Char, String> = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ",
        'f' to "ɟ", 'g' to "ƃ", 'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ",
        'k' to "ʞ", 'l' to "l", 'm' to "ɯ", 'n' to "u", 'o' to "o",
        'p' to "d", 'q' to "b", 'r' to "ɹ", 's' to "s", 't' to "ʇ",
        'u' to "n", 'v' to "ʌ", 'w' to "ʍ", 'x' to "x", 'y' to "ʎ",
        'z' to "z",
        'A' to "∀", 'B' to "𐐒", 'C' to "Ɔ", 'D' to "ᗡ", 'E' to "Ǝ",
        'F' to "Ⅎ", 'G' to "פ", 'H' to "H", 'I' to "I", 'J' to "ſ",
        'K' to "ʞ", 'L' to "˥", 'M' to "W", 'N' to "N", 'O' to "O",
        'P' to "Ԁ", 'Q' to "Q", 'R' to "ᴚ", 'S' to "S", 'T' to "⊥",
        'U' to "∩", 'V' to "Λ", 'W' to "M", 'X' to "X", 'Y' to "⅄",
        'Z' to "Z",
        '1' to "Ɩ", '2' to "ᄅ", '3' to "Ɛ", '4' to "ㄣ", '5' to "ϛ",
        '6' to "9", '7' to "ㄥ", '8' to "8", '9' to "6", '0' to "0",
        '.' to "˙", ',' to "'", '?' to "¿", '!' to "¡", '(' to ")",
        ')' to "(", '[' to "]", ']' to "[", '{' to "}", '}' to "{",
        '<' to ">", '>' to "<", '&' to "⅋", '_' to "‾",
    )

    fun generateAllStyles(input: String): List<FontStyleItem> {
        return listOf(
            FontStyleItem("bold", "Bold", toMathStyle(input, 0x1D400, 0x1D41A, 0x1D7CE)),
            FontStyleItem("bold_sans", "Bold Sans", toMathStyle(input, 0x1D5D4, 0x1D5EE, 0x1D7EC)),
            FontStyleItem("italic", "Italic", toItalic(input)),
            FontStyleItem("italic_sans", "Italic Sans", toMathStyle(input, 0x1D608, 0x1D622, null)),
            FontStyleItem("bold_italic", "Bold Italic", toMathStyle(input, 0x1D468, 0x1D482, null)),
            FontStyleItem("bold_italic_sans", "Bold Italic Sans", toMathStyle(input, 0x1D63C, 0x1D656, null)),
            FontStyleItem("monospace", "Monospace", toMathStyle(input, 0x1D670, 0x1D68A, 0x1D7F6)),
            FontStyleItem("script", "Script", toScript(input)),
            FontStyleItem("bold_script", "Bold Script", toMathStyle(input, 0x1D4D0, 0x1D4EA, null)),
            FontStyleItem("gothic", "Gothic", toFraktur(input)),
            FontStyleItem("bold_gothic", "Bold Gothic", toMathStyle(input, 0x1D56C, 0x1D586, null)),
            FontStyleItem("double_struck", "Double-Struck", toDoubleStruck(input)),
            FontStyleItem("bubble", "Bubble", toBubble(input)),
            FontStyleItem("bubble_black", "Bubble Hitam", toNegativeBubble(input)),
            FontStyleItem("box", "Box", toBox(input)),
            FontStyleItem("box_black", "Box Hitam", toNegativeBox(input)),
            FontStyleItem("strikethrough", "Coret", toCombining(input, '\u0336')),
            FontStyleItem("underline", "Garis Bawah", toCombining(input, '\u0332')),
            FontStyleItem("small_caps", "Small Caps", toSmallCaps(input)),
            FontStyleItem("fullwidth", "Aesthetic", toFullwidth(input)),
            FontStyleItem("upside_down", "Terbalik", toUpsideDown(input)),
        )
    }

    private fun toMathStyle(
        text: String,
        upperStart: Int,
        lowerStart: Int,
        digitStart: Int?,
    ): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when (ch) {
                in 'A'..'Z' -> sb.appendCodePoint(upperStart + (ch - 'A'))
                in 'a'..'z' -> sb.appendCodePoint(lowerStart + (ch - 'a'))
                in '0'..'9' -> {
                    if (digitStart != null) {
                        sb.appendCodePoint(digitStart + (ch - '0'))
                    } else {
                        sb.append(ch)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toItalic(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1D434 + (ch - 'A'))
                ch == 'h' -> sb.appendCodePoint(0x210E)
                ch in 'a'..'z' -> sb.appendCodePoint(0x1D44E + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toScript(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> {
                    val cp = scriptUpperExceptions[ch] ?: (0x1D49C + (ch - 'A'))
                    sb.appendCodePoint(cp)
                }
                ch in 'a'..'z' -> {
                    val cp = scriptLowerExceptions[ch] ?: (0x1D4B6 + (ch - 'a'))
                    sb.appendCodePoint(cp)
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toFraktur(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> {
                    val cp = frakturUpperExceptions[ch] ?: (0x1D504 + (ch - 'A'))
                    sb.appendCodePoint(cp)
                }
                ch in 'a'..'z' -> sb.appendCodePoint(0x1D51E + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toDoubleStruck(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> {
                    val cp = doubleStruckUpperExceptions[ch] ?: (0x1D538 + (ch - 'A'))
                    sb.appendCodePoint(cp)
                }
                ch in 'a'..'z' -> sb.appendCodePoint(0x1D552 + (ch - 'a'))
                ch in '0'..'9' -> sb.appendCodePoint(0x1D7D8 + (ch - '0'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toBubble(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x24B6 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x24D0 + (ch - 'a'))
                ch == '0' -> sb.appendCodePoint(0x24EA)
                ch in '1'..'9' -> sb.appendCodePoint(0x2460 + (ch - '1'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toNegativeBubble(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F150 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F150 + (ch - 'a'))
                ch == '0' -> sb.appendCodePoint(0x24FF)
                ch in '1'..'9' -> sb.appendCodePoint(0x2776 + (ch - '1'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toBox(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F130 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F130 + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toNegativeBox(text: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' -> sb.appendCodePoint(0x1F170 + (ch - 'A'))
                ch in 'a'..'z' -> sb.appendCodePoint(0x1F170 + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toCombining(text: String, combiningMark: Char): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            sb.append(ch)
            if (!ch.isWhitespace()) {
                sb.append(combiningMark)
            }
        }
        return sb.toString()
    }

    private fun toSmallCaps(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            sb.append(smallCapsMap[ch] ?: ch)
        }
        return sb.toString()
    }

    private fun toFullwidth(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch in '!'..'~' -> sb.appendCodePoint(0xFF01 + (ch - '!'))
                ch == ' ' -> sb.append("  ")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun toUpsideDown(text: String): String {
        return text.split('\n').joinToString("\n") { line ->
            val sb = StringBuilder(line.length)
            for (i in line.length - 1 downTo 0) {
                val ch = line[i]
                sb.append(upsideDownMap[ch] ?: ch.toString())
            }
            sb.toString()
        }
    }
}
