package com.wordbook.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyGoalTest {
    private fun min(m: Int) = m * 60_000L

    @Test fun timeAloneIsNotEnoughWhenWordsAreSet() {
        val g = DailyGoal.Status(goalMinutes = 20, studyMs = min(25), goalWords = 20, words = 12, cardOnly = 18)
        assertTrue(g.timeOk)
        assertFalse(g.wordsOk)
        assertFalse(g.done)
        assertEquals("단어 8개", g.missing)
        assertEquals("❌ 오늘 미완료: 시간 25/20분 ✅ · 단어 12/20개 ❌", g.headline())
        assertTrue(g.shortReason().contains("뜻 카드로만 본 단어 18개"))
        assertEquals(0.8f, g.progress, 0.001f)
    }

    @Test fun bothMet() {
        val g = DailyGoal.Status(20, min(20), 20, 20)
        assertTrue(g.done)
        assertNull(g.missing)
        assertTrue(g.reasons().isEmpty())
        assertEquals(1f, g.progress, 0.001f)
    }

    @Test fun onlyOneGoalOn() {
        assertTrue(DailyGoal.Status(0, 0, 10, 10).done)
        assertFalse(DailyGoal.Status(30, min(29), 0, 0).done)
        assertEquals("1분", DailyGoal.Status(30, min(29), 0, 0).missing)
        assertNull(DailyGoal.met(0, min(50), 0, 50))
        assertEquals(false, DailyGoal.met(20, min(30), 20, 5))
        assertEquals(true, DailyGoal.met(20, min(30), 20, 25))
    }

    @Test fun pausedTimeIsExplained() {
        val g = DailyGoal.Status(20, min(13), 0, 0, pausedMs = min(7))
        assertTrue(g.reasons().any { it.contains("약 7분") })
        assertEquals("화면만 켜 두고 멈춘 7분은 안 셌어요.", g.shortReason())
    }

    @Test fun goalText() {
        assertEquals("20분 · 20단어", DailyGoal.goalText(20, 20))
        assertEquals("30분", DailyGoal.goalText(30, 0))
    }
}
