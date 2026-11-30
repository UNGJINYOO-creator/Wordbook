package com.wordbook.app.data

/**
 * 🎯 시험 집중: the most recently added small deck (학교 시험대비 80 …) is studied first. Until each of its words is
 * answered right in quizzes [StudySettings.examStreak] days in a row, 오늘 학습 deals all of its unfinished words every
 * day (due or not), the new words of every other deck wait, and only a few other reviews come along. When the last
 * word is done, 오늘 학습 goes back to normal (학원 words, then the built-in 1800).
 */
object ExamFocus {
    /** Decks bigger than this (the whole 심슨단어장) are main study books, not a test's words. */
    const val MAX_WORDS = 300
    const val STREAK = 3
    /** Other decks' due reviews dealt along with the test words; the rest wait until the test words of the day are done. */
    const val OTHER_REVIEWS = 10
    /** [StudySettings.examDeck] value for 가장 최근에 추가한 단어장. */
    const val AUTO = ""

    data class Focus(val deck: Deck, val words: List<Word>, val need: Int) {
        val total: Int get() = words.size
        val done: Int get() = words.count { done(it, need) }
        val percent: Int get() = if (total == 0) 0 else done * 100 / total
        /** The words still to study today: not done, and not already counted right today. */
        fun todo(today: Int): List<Word> = words.filter { !done(it, need) && it.streakDay != today }
        val ids: Set<Long> get() = words.map { it.id }.toSet()
    }

    fun done(w: Word, need: Int): Boolean = w.graduated || w.streak >= need

    /**
     * The deck in focus, or null (off, or every test deck done). [chosen] is a deck name, or [AUTO]: the newest
     * added deck of at most [MAX_WORDS] words that still has words to finish.
     */
    fun pick(words: List<Word>, decks: List<Deck>, priority: Priority, on: Boolean, chosen: String, need: Int): Focus? {
        if (!on) return null
        val byDeck = words.filter { !it.excluded && priority.first(it) }.groupBy { it.deckId }
        val candidates = decks.filter { !it.isCollection }.mapNotNull { d ->
            val list = byDeck[d.id].orEmpty()
            if (list.isEmpty()) null else Focus(d, list, need.coerceAtLeast(1))
        }
        // A chosen deck that was since deleted falls back to 자동.
        if (chosen != AUTO) candidates.firstOrNull { it.deck.name == chosen }?.let { return it.takeIf { f -> f.done < f.total } }
        return candidates
            .filter { it.total <= MAX_WORDS && it.done < it.total }
            .maxByOrNull { f -> maxOf(f.deck.createdAt, f.words.maxOf { it.addedAt }) }
    }

    /**
     * 오늘 학습 with a focus: the test words still to do today, then up to [OTHER_REVIEWS] other due reviews
     * (학원 words first). Once today's test words are all done, the other due reviews all come back.
     */
    fun today(focus: Focus, due: List<Word>, first: (Word) -> Boolean, today: Int): List<Word> {
        val todo = focus.todo(today)
        val ids = focus.ids
        val others = due.filter { it.id !in ids }.sortedWith(compareBy<Word> { !first(it) }.thenBy { it.dueAt })
        return todo + if (todo.isEmpty()) others else others.take(OTHER_REVIEWS)
    }
}
