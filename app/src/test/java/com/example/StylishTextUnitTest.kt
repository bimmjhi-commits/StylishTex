package com.example

import com.example.domain.RepeatSeparator
import com.example.domain.UnicodeFontConverter
import com.example.domain.WordRepeaterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StylishTextUnitTest {

    @Test
    fun `unicode converter generates more than 15 distinct styles`() {
        val styles = UnicodeFontConverter.generateAllStyles("Halo Dunia 123")
        assertTrue(styles.size >= 15)
        val bold = styles.first { it.id == "bold" }.styledText
        assertTrue(bold != "Halo Dunia 123")
        val smallCaps = styles.first { it.id == "small_caps" }.styledText
        assertEquals("Hᴀʟᴏ Dᴜɴɪᴀ 123", smallCaps)
    }

    @Test
    fun `unicode converter maps BMP exceptions properly`() {
        val styles = UnicodeFontConverter.generateAllStyles("BEFHILMRZeh")
        val script = styles.first { it.id == "script" }.styledText
        assertTrue(script.contains('\u212C')) // Script B
        assertTrue(script.contains('\u212F')) // Script e
        val italic = styles.first { it.id == "italic" }.styledText
        assertTrue(italic.contains('\u210E')) // Planck constant / Italic h
    }

    @Test
    fun `word repeater handles separators and numbering`() {
        val enterResult = WordRepeaterEngine.repeat(
            word = "Hai",
            count = 3,
            separator = RepeatSeparator.ENTER,
            useNumbering = true,
        )
        assertEquals("1. Hai\n2. Hai\n3. Hai", enterResult.output)
        assertEquals(3, enterResult.actualCount)

        val spaceResult = WordRepeaterEngine.repeat(
            word = "Yo",
            count = 3,
            separator = RepeatSeparator.SPACE,
            useNumbering = false,
        )
        assertEquals("Yo Yo Yo", spaceResult.output)

        val dotResult = WordRepeaterEngine.repeat(
            word = "Tes",
            count = 2,
            separator = RepeatSeparator.DOT,
            useNumbering = false,
        )
        assertEquals("Tes. Tes", dotResult.output)
    }

    @Test
    fun `word repeater clamps excessive repeat counts`() {
        val clamped = WordRepeaterEngine.repeat(
            word = "A",
            count = 99_999,
            separator = RepeatSeparator.SPACE,
            useNumbering = false,
        )
        assertEquals(WordRepeaterEngine.MAX_REPEAT_COUNT, clamped.actualCount)
    }
}
