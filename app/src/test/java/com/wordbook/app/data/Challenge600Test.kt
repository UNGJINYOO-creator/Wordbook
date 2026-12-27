package com.wordbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Challenge600Test {
    private fun word(id: Long, deck: Long, addedAt: Long = 0) = Word(id = id, deckId = deck, text = "w$id", meaning = "", addedAt = addedAt)

    private val book = (1L..40L).map { word(it, deck = 1) }          // built-in 1800
    private val challenge = (101L..130L).map { word(it, deck = 2) }   // 중3 도전 1권
    private val academy = (201L..203L).map { word(it, deck = 3, addedAt = 5) }

    private val decks = listOf(
        Deck(id = 1, name = "중학 영단어", isCollection = true),
        Deck(id = 2, name = Challenge600.deckName(1)),
        Deck(id = 3, name = "심슨단어장"),
    )

    @Test
    fun challengeWordsAreNotAcademyWords() {
        val p = Priority(book + challenge + academy, decks, emptySet())
        assertFalse(p.first(challenge[0]))
        assertTrue(p.challenge(challenge[0]))
        assertTrue(p.first(academy[0]))
        assertFalse(p.first(book[0]))
    }

    @Test
    fun oneInFiveWhileTheBookHasNewWords() {
        val p = Priority(book + challenge + academy, decks, emptySet())
        val mixed = Challenge600.mix(academy + challenge + book, p::first, p::challenge)
        val picked = Priority.todayNew(mixed, p::first, 20, 0, true, null)
        assertEquals(academy, picked.take(3))
        assertEquals(20, picked.size)
        // 20 new: 3 학원 + 17 built-in, of which every fifth is 중3 도전 (1권's first words first).
        assertEquals(listOf(101L, 102L, 103L), picked.filter { p.challenge(it) }.map { it.id })
    }

    @Test
    fun fullSpeedOnceTheBookIsStarted() {
        val p = Priority(book + challenge, decks, emptySet())
        val picked = Priority.todayNew(Challenge600.mix(challenge, p::first, p::challenge), p::first, 20, 0, true, null)
        assertEquals(20, picked.count { p.challenge(it) })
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
