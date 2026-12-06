package com.wordbook.app.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramSplitTest {
    @Test
    fun shortTextStaysWhole() {
        assertEquals(listOf("a\nb"), Telegram.split("a\nb"))
    }

    @Test
    fun longTextIsCutBetweenLines() {
        val text = (1..400).joinToString("\n") { "line $it 단어 리포트" }
        val parts = Telegram.split(text, max = 1000)
        assertTrue(parts.size > 1)
        assertTrue(parts.all { it.length <= 1000 })
        assertEquals(text, parts.joinToString("\n"))
    }
}
