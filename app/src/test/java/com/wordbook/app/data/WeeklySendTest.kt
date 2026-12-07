package com.wordbook.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WeeklySendTest {
    private fun day(y: Int, m: Int, d: Int) = Calendar.getInstance().apply { set(y, m - 1, d, 21, 0, 0) }

    @Test
    fun sentOnSundayThenCatchesUpMondayOrTuesday() {
        val sunday = day(2026, 12, 6)
        assertTrue(EveningReport.weeklyDue(null, sunday))
        assertTrue(EveningReport.weeklyDue("2026-11-29", sunday))
        assertFalse(EveningReport.weeklyDue("2026-12-06", sunday))
        // Missed Sunday: Monday and Tuesday still send, once.
        assertTrue(EveningReport.weeklyDue("2026-11-29", day(2026, 12, 7)))
        assertTrue(EveningReport.weeklyDue("2026-11-30", day(2026, 12, 8)))
        assertFalse(EveningReport.weeklyDue("2026-12-07", day(2026, 12, 8)))
        // Other days never.
        assertFalse(EveningReport.weeklyDue(null, day(2026, 12, 9)))
        assertFalse(EveningReport.weeklyDue(null, day(2026, 12, 12)))
    }
}
