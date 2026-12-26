package com.wordbook.app.data

import android.content.Context

/**
 * The one rule for "오늘 목표 달성": every goal that is switched on (하루 최소 학습 시간, 하루 단어 목표) is met.
 * Home, 오늘의 낚시, the parents' messages and the 주간 리포트 all ask here, so they can never disagree.
 */
object DailyGoal {
    data class Status(
        val goalMinutes: Int,
        val studyMs: Long,
        val goalWords: Int,
        /** Different words answered right in a quiz today (what the word goal counts). */
        val words: Int,
        /** Words only swiped 외웠어요/헷갈려요 on a 뜻 카드 today, never answered right in a quiz. */
        val cardOnly: Int = 0,
        /** 객관식 answers picked faster than the 찍기 limit today (not counted). */
        val guessed: Int = 0,
        /** Words answered only wrong today. */
        val wrongOnly: Int = 0,
        /** Time the study screen was open but not touched (the timer was stopped). */
        val pausedMs: Long = 0,
        val idleSeconds: Int = 20,
    ) {
        private val goalMs get() = goalMinutes * 60_000L
        val anyGoal: Boolean get() = goalMinutes > 0 || goalWords > 0
        val timeOn: Boolean get() = goalMinutes > 0
        val wordsOn: Boolean get() = goalWords > 0
        val timeOk: Boolean get() = !timeOn || studyMs >= goalMs
        val wordsOk: Boolean get() = !wordsOn || words >= goalWords
        val done: Boolean get() = anyGoal && timeOk && wordsOk
        val minutes: Long get() = studyMs / 60_000
        val minutesLeft: Long get() = if (timeOk) 0 else (goalMs - studyMs + 59_999) / 60_000
        val wordsLeft: Int get() = if (wordsOk) 0 else goalWords - words

        /** Both goals together, 0..1: each switched-on goal counts half (or all, when it is the only one). */
        val progress: Float
            get() {
                val parts = listOfNotNull(
                    if (timeOn) (studyMs / goalMs.toFloat()).coerceIn(0f, 1f) else null,
                    if (wordsOn) (words / goalWords.toFloat()).coerceIn(0f, 1f) else null,
                )
                return if (parts.isEmpty()) 0f else parts.average().toFloat()
            }

        /** "단어 8개 · 5분", or null when the goals are met (or none is set). */
        val missing: String?
            get() = listOfNotNull(
                if (!wordsOk) "단어 ${wordsLeft}개" else null,
                if (!timeOk) "${minutesLeft}분" else null,
            ).takeIf { it.isNotEmpty() }?.joinToString(" · ")

        fun timeLine() = "⏱ 공부 시간 ${minutes}분 / ${goalMinutes}분 " + if (timeOk) "✅" else "❌ ${minutesLeft}분 더"
        fun wordLine() = "📝 외운 단어 ${words}개 / ${goalWords}개 " + if (wordsOk) "✅" else "❌ ${wordsLeft}개 더"

        /** One short line for the parents: "❌ 오늘 미완료: 시간 25/20분 ✅ · 단어 12/20개 ❌". */
        fun headline(): String? {
            if (!anyGoal) return null
            val parts = listOfNotNull(
                if (timeOn) "시간 ${minutes}/${goalMinutes}분 " + if (timeOk) "✅" else "❌" else null,
                if (wordsOn) "단어 ${words}/${goalWords}개 " + if (wordsOk) "✅" else "❌" else null,
            )
            return (if (done) "✅ 오늘 목표 달성: " else "❌ 오늘 미완료: ") + parts.joinToString(" · ")
        }

        /** The one most useful reason, for the small line under the checklist. */
        fun shortReason(): String = when {
            !wordsOk && cardOnly > 0 -> "뜻 카드로만 본 단어 ${cardOnly}개는 안 셌어요. 문제로 맞혀야 세요."
            !wordsOk && guessed > 0 -> "너무 빨리 찍은 객관식 ${guessed}개는 안 셌어요."
            !wordsOk && wrongOnly > 0 -> "틀린 단어 ${wrongOnly}개는 다시 맞혀야 세요."
            !wordsOk -> "단어는 문제에서 맞혀야 세요. 뜻 카드 넘기기는 안 세요."
            !timeOk && pausedMs >= 60_000 -> "화면만 켜 두고 멈춘 ${pausedMs / 60_000}분은 안 셌어요."
            !timeOk -> "${idleSeconds}초 동안 안 건드리면 시간이 멈춰요."
            else -> ""
        }

        /** Why a goal is not met yet, in plain words (empty when it is met). */
        fun reasons(): List<String> = buildList {
            if (!wordsOk) {
                add("외운 단어는 객관식·뜻 고르기·빈칸·듣고 쓰기에서 맞힌 단어만 세요. 뜻 카드를 넘기기만 한 건 안 세요.")
                if (cardOnly > 0) add("뜻 카드로만 본 단어 ${cardOnly}개는 아직 안 셌어요. 문제로 맞히면 세요.")
                if (guessed > 0) add("너무 빨리 찍은 객관식 ${guessed}개는 안 셌어요.")
                if (wrongOnly > 0) add("틀리기만 한 단어 ${wrongOnly}개는 다시 맞혀야 세요.")
            }
            if (!timeOk) {
                add("공부 시간은 화면을 건드리며 공부한 시간만 세요. ${idleSeconds}초 동안 안 건드리면 멈춰요.")
                val paused = pausedMs / 60_000
                if (paused > 0) add("오늘 화면만 켜 두고 멈춘 시간은 약 ${paused}분이에요. 이 시간은 안 셌어요.")
            }
        }
    }

    /** A past day against today's goals (the 주간 리포트); null when no goal is set. */
    fun met(goalMinutes: Int, ms: Long, goalWords: Int, words: Int): Boolean? =
        Status(goalMinutes, ms, goalWords, words).let { if (it.anyGoal) it.done else null }

    /** Today's goal text: "20분 · 20단어". */
    fun goalText(goalMinutes: Int, goalWords: Int): String = listOfNotNull(
        if (goalMinutes > 0) "${goalMinutes}분" else null,
        if (goalWords > 0) "${goalWords}단어" else null,
    ).joinToString(" · ")

    /** Today's numbers, cheap: no answer log (use [detailed] where the reasons are shown). */
    fun today(context: Context): Status {
        val settings = StudySettings(context)
        val stats = DailyStats(context)
        return Status(settings.dailyGoalMinutes, stats.studyMs, settings.dailyWords, stats.learnedCount, idleSeconds = settings.idleSeconds)
    }

    /** Today's numbers with the reasons (reads today's answer log). */
    fun detailed(context: Context): Status {
        val settings = StudySettings(context)
        val stats = DailyStats(context)
        val learned = stats.learnedToday
        val answers = AnswerLog(context).read()
        val guessMs = settings.guessMs
        val guessed = if (guessMs <= 0) 0 else answers.count { it.correct && it.mode.isChoice && it.ms in 1 until guessMs }
        val wrongOnly = answers.groupBy { it.wordId }.count { (id, l) -> id !in learned && l.none { it.correct } }
        return Status(
            goalMinutes = settings.dailyGoalMinutes,
            studyMs = stats.studyMs,
            goalWords = settings.dailyWords,
            words = learned.size,
            cardOnly = (stats.cardToday - learned).size,
            guessed = guessed,
            wrongOnly = wrongOnly,
            pausedMs = stats.pausedMs,
            idleSeconds = settings.idleSeconds,
        )
    }
}
