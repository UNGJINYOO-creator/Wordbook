package com.wordbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IrregularVerbsTest {
    @Test fun hundredVerbsOnce() {
        assertEquals(100, IrregularVerbs.all.size)
        assertEquals(100, IrregularVerbs.all.map { it.base }.toSet().size)
    }

    @Test fun cardsShowOneForm() {
        assertEquals("burn – burned – burned", IrregularVerbs.find("burn")!!.line)
        assertEquals("fit – fit – fit", IrregularVerbs.find("fit")!!.line)
        assertEquals("be – was/were – been", IrregularVerbs.find("be")!!.line)
    }

    @Test fun commonMistakesAreWrong() {
        assertFalse(IrregularVerbs.matches("maden", IrregularVerbs.find("make")!!.pp))
        assertFalse(IrregularVerbs.matches("letten", IrregularVerbs.find("let")!!.pp))
        assertFalse(IrregularVerbs.matches("sang", IrregularVerbs.find("sing")!!.pp))
        assertFalse(IrregularVerbs.matches("swam", IrregularVerbs.find("swim")!!.pp))
        assertTrue(IrregularVerbs.matches("sung", IrregularVerbs.find("sing")!!.pp))
        assertTrue(IrregularVerbs.matches(" Left ", IrregularVerbs.find("leave")!!.pp))
    }

    @Test fun eitherSpellingIsRight() {
        val get = IrregularVerbs.find("get")!!
        assertTrue(IrregularVerbs.matches("got", get.pp))
        assertTrue(IrregularVerbs.matches("gotten", get.pp))
        assertTrue(IrregularVerbs.matches("was", IrregularVerbs.find("be")!!.past))
        assertTrue(IrregularVerbs.matches("was/were", IrregularVerbs.find("be")!!.past))
        assertFalse(IrregularVerbs.matches("", get.pp))
    }

    @Test fun groupOrderStartsAtFirstUnstudiedGroup() {
        val words = listOf("cut", "make", "sing", "take").mapIndexed { i, t ->
            Word(id = i.toLong(), deckId = 1, text = t, meaning = "", box = if (t == "cut") 3 else 0)
        }
        // cut (A-A-A) is studied, so A-B-B (make) comes first and A-A-A goes last.
        assertEquals(listOf("make", "sing", "take", "cut"), IrregularVerbs.groupOrder(words, shuffle = false).map { it.text })
    }
}
