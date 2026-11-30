package com.wordbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExamFocusTest {
    private val builtIn = Deck(id = 1, name = "종합", createdAt = 0)
    private val simpson = Deck(id = 2, name = "심슨", createdAt = 100)
    private val exam = Deck(id = 3, name = "시험대비", createdAt = 200)
    private val decks = listOf(builtIn, simpson, exam)

    private fun w(id: Long, deck: Long, addedAt: Long, streak: Int = 0, box: Int = 0, dueAt: Long = 0, streakDay: Int = 0) =
        Word(id = id, deckId = deck, text = "w$id", meaning = "m", addedAt = addedAt, streak = streak, box = box, dueAt = dueAt, streakDay = streakDay)

    private val words = (1L..5).map { w(it, 1, 0, box = 1, dueAt = 0) } +
        (10L..14).map { w(it, 2, 100) } +
        (20L..23).map { w(it, 3, 200, streak = if (it == 20L) 3 else 0) }

    private fun pick(all: List<Word> = words, chosen: String = ExamFocus.AUTO) =
        ExamFocus.pick(all, decks, Priority(all, decks, emptySet()), true, chosen, 3)

    @Test fun newestAddedDeckIsFocus() {
        val f = pick()!!
        assertEquals("시험대비", f.deck.name)
        assertEquals(1, f.done)
        assertEquals(4, f.total)
    }

    @Test fun doneDeckHandsOverToNextNewest() {
        val all = words.map { if (it.deckId == 3L) it.copy(streak = 3) else it }
        assertEquals("심슨", pick(all)!!.deck.name)
    }

    @Test fun offOrAllDoneIsNull() {
        assertNull(ExamFocus.pick(words, decks, Priority(words, decks, emptySet()), false, ExamFocus.AUTO, 3))
        val all = words.map { if (it.deckId != 1L) it.copy(streak = 5) else it }
        assertNull(pick(all))
    }

    @Test fun todayHasUnfinishedTestWordsAndFewOtherReviews() {
        val f = pick()!!
        val due = (100L..120).map { w(it, 1, 0, box = 1, dueAt = it) }
        val today = 50
        val list = ExamFocus.today(f, due, { false }, today)
        assertEquals(listOf(21L, 22L, 23L), list.take(3).map { it.id })
        assertEquals(3 + ExamFocus.OTHER_REVIEWS, list.size)
        // Already right today: not dealt again; with no test words left, all reviews come back.
        val doneToday = f.copy(words = f.words.map { it.copy(streakDay = today) })
        assertEquals(due.size, ExamFocus.today(doneToday, due, { false }, today).size)
    }
}
