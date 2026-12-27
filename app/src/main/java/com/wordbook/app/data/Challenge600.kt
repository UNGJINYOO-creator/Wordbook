package com.wordbook.app.data

import android.content.Context

/**
 * 중3 도전 600: 600 words for 중3 ~ 고1 that are not in the built-in 1800 (assets/middle3_600.tsv: book, word,
 * part of speech, meaning, example). They live in the built-in 중학 영단어 deck, after the 1800 (2,400 in all).
 *
 * They are built-in words, not 학원 words: they never take the 🎯 시험 집중 spot or the 학원 share of 오늘 학습.
 * While the 1800 still has new words, about one in [MIX_EVERY] of the day's built-in new words is a 중3 도전 word
 * (easiest first); once the 1800 is all started, they come at the full daily number.
 */
object Challenge600 {
    const val BOOKS = 6
    const val MIX_EVERY = 5
    private const val PREFIX = "중3 도전 "
    private const val KEY_SEEDED = "seededChallenge600"
    /** Set once the words are in the 중학 영단어 deck (build 176 had them in 6 decks of their own). */
    private const val KEY_MERGED = "mergedChallenge600"

    /** The 6 separate decks of build 176, moved into 중학 영단어 since. */
    fun deckName(book: Int) = "$PREFIX${book}권"
    fun isDeck(d: Deck): Boolean = !d.isCollection && d.name.startsWith(PREFIX) && d.name.endsWith("권")

    private data class Row(val book: Int, val text: String, val pos: String, val meaning: String, val example: String)

    private fun rows(context: Context): List<Row> = context.assets.open("middle3_600.tsv").bufferedReader().readLines()
        .mapNotNull { line ->
            val p = line.split('\t')
            val book = p.getOrNull(0)?.toIntOrNull()
            if (p.size < 4 || book == null || p[1].isBlank()) null
            else Row(book, p[1].trim(), p[2].trim(), p[3].trim(), p.getOrElse(4) { "" }.trim())
        }

    /** The 600 words (lowercase), easiest first. */
    fun wordOrder(context: Context): List<String> = rows(context).map { it.text.lowercase() }

    @Volatile private var textCache: Set<String>? = null
    fun texts(context: Context): Set<String> = textCache ?: wordOrder(context).toSet().also { textCache = it }

    /** A 중3 도전 word in the built-in deck (not a 학원 word with the same spelling). */
    fun isWord(w: Word, texts: Set<String>, first: (Word) -> Boolean): Boolean =
        w.addedAt == 0L && w.text.trim().lowercase() in texts && !first(w)

    /**
     * Puts the 600 words into the 중학 영단어 deck once, with addedAt = 0 so they count as built-in words. Phones
     * that had the 6 separate decks (build 176) get those words moved over with their study progress, and the
     * decks removed.
     */
    suspend fun seed(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences("defaults", Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_MERGED, false)) return
        val dao = AppDatabase.get(context).wordDao()
        val decks = dao.getAllDecks()
        val old = decks.filter { isDeck(it) }
        val oldIds = old.map { it.id }.toSet()
        // The built-in deck: the one holding the most addedAt = 0 words (as in Priority), not one of the 6.
        val home = dao.getAllWords().filter { it.addedAt == 0L && it.deckId !in oldIds }
            .groupingBy { it.deckId }.eachCount().maxByOrNull { it.value }?.key
            ?: decks.firstOrNull { it.name == "중학 영단어" }?.id
            ?: return
        val have = dao.getOwnWords(home).map { it.text.trim().lowercase() }.toMutableSet()
        old.forEach { d ->
            val words = dao.getOwnWords(d.id)
            val move = words.filter { have.add(it.text.trim().lowercase()) }.map { it.copy(deckId = home, addedAt = 0) }
            if (move.isNotEmpty()) dao.updateWords(move)
            dao.deleteDeck(d.id) // a second copy of a word already in 중학 영단어 goes with it
        }
        val missing = rows(context).filter { have.add(it.text.lowercase()) }
        if (missing.isNotEmpty()) {
            dao.insertWords(missing.map {
                Word(deckId = home, text = it.text, pos = it.pos, meaning = it.meaning, example = it.example, addedAt = 0)
            })
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).putBoolean(KEY_MERGED, true).apply()
    }

    /**
     * Orders the new words for [Priority.todayNew]: the 학원 words as they are, then the built-in 1800 words with a
     * 중3 도전 word after every [MIX_EVERY] - 1 of them, then the 중3 도전 words left over. [fresh] is already in
     * order (book order, the 600 after the 1800).
     */
    fun mix(fresh: List<Word>, first: (Word) -> Boolean, challenge: (Word) -> Boolean): List<Word> {
        val (mine, others) = fresh.partition(first)
        val (extra, book) = others.partition(challenge)
        if (extra.isEmpty() || book.isEmpty()) return mine + book + extra
        val out = ArrayList<Word>(fresh.size)
        out += mine
        var next = 0
        book.forEachIndexed { i, w ->
            out += w
            if ((i + 1) % (MIX_EVERY - 1) == 0 && next < extra.size) out += extra[next++]
        }
        out += extra.drop(next)
        return out
    }
}
