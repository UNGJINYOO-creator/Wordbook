package com.wordbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Challenge600Test {
    private fun word(id: Long, deck: Long, addedAt: Long = 0) = Word(id = id, deckId = deck, text = "w$id", meaning = "", addedAt = addedAt)

    // One 중학 영단어 deck: the 1800 (b…) and the 중3 도전 600 (c…), all addedAt = 0.
    private fun named(id: Long, text: String, deck: Long = 1, addedAt: Long = 0) =
        Word(id = id, deckId = deck, text = text, meaning = "", addedAt = addedAt)
    private val book = (1L..40L).map { named(it, "b$it") }
    private val challenge = (101L..130L).map { named(it, "c$it") }
    private val academy = (201L..203L).map { named(it, "a$it", deck = 3, addedAt = 5) }
    private val texts = challenge.map { it.text }.toSet()

    private val decks = listOf(
        Deck(id = 1, name = "중학 영단어", isCollection = true),
        Deck(id = 3, name = "심슨단어장"),
    )

    private fun isChallenge(p: Priority) = { w: Word -> Challenge600.isWord(w, texts, p::first) }

    @Test
    fun challengeWordsAreBuiltInNotAcademyWords() {
        val p = Priority(book + challenge + academy, decks, emptySet())
        assertFalse(p.first(challenge[0]))
        assertTrue(isChallenge(p)(challenge[0]))
        assertFalse(isChallenge(p)(book[0]))
        // A 학원 word with the same spelling stays a 학원 word.
        assertFalse(isChallenge(p)(named(300, "c101", deck = 3, addedAt = 5)))
        assertTrue(p.first(academy[0]))
    }

    @Test
    fun oneInFiveWhileTheBookHasNewWords() {
        val p = Priority(book + challenge + academy, decks, emptySet())
        val mixed = Challenge600.mix(academy + book + challenge, p::first, isChallenge(p))
        val picked = Priority.todayNew(mixed, p::first, 20, 0, true, null)
        assertEquals(academy, picked.take(3))
        assertEquals(20, picked.size)
        // 20 new: 3 학원 + 17 built-in, of which every fifth is 중3 도전 (easiest first).
        assertEquals(listOf(101L, 102L, 103L), picked.filter(isChallenge(p)).map { it.id })
    }

    @Test
    fun fullSpeedOnceTheBookIsStarted() {
        val p = Priority(book + challenge, decks, emptySet())
        val picked = Priority.todayNew(Challenge600.mix(challenge, p::first, isChallenge(p)), p::first, 20, 0, true, null)
        assertEquals(20, picked.count(isChallenge(p)))
    }

    @Test
    fun neverTheExamFocus() {
        val p = Priority(book + challenge, decks, emptySet())
        assertNull(ExamFocus.pick(book + challenge, decks, p, true, ExamFocus.AUTO, 3))
    }

    @Test
    fun sixBooksOfHundredNotInThe1800() {
        val assets = listOf("src/main/assets", "app/src/main/assets").map(::File).first { it.isDirectory }
        val rows = File(assets, "middle3_600.tsv").readLines().filter { it.isNotBlank() }.map { it.split('\t') }
        assertEquals(600, rows.size)
        assertTrue(rows.all { it.size == 5 && it.all(String::isNotBlank) })
        assertEquals((1..6).map { it.toString() to 100 }, rows.groupingBy { it[0] }.eachCount().toList().sortedBy { it.first })
        val texts = rows.map { it[1].lowercase() }
        assertEquals(600, texts.toSet().size)
        val builtIn = File(assets, "default_middle.tsv").readLines().map { it.substringBefore('\t').trim().lowercase() }.toSet()
        assertEquals(emptyList<String>(), texts.filter { it in builtIn })
        assertTrue(rows.all { it[2] in setOf("명", "동", "형", "부", "전", "접") })
    }
}
