package com.wordbook.app.data

import android.content.Context

/**
 * 중3 도전 600: 600 words for 중3 ~ 고1 that are not in the built-in 1800, in 6 decks of 100 (1권 easiest).
 * From assets/middle3_600.tsv (book, word, part of speech, meaning, example).
 *
 * They are built-in words, not 학원 words: they never take the 🎯 시험 집중 spot or the 학원 share of 오늘 학습.
 * While the 1800 still has new words, about one in [MIX_EVERY] of the day's built-in new words is a 중3 도전 word
 * (1권 first); once the 1800 is all started, they come at the full daily number.
 */
object Challenge600 {
    const val BOOKS = 6
    const val MIX_EVERY = 5
    private const val PREFIX = "중3 도전 "
    private const val KEY_SEEDED = "seededChallenge600"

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

    /**
     * Adds the 6 decks once. createdAt is tiny (1권 the newest of them) so they sit after the family's own decks
     * until studied, and addedAt = 0 so they count as built-in words. Decks family sync already brought over are
     * filled in, not added twice.
     */
    suspend fun seed(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences("defaults", Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED, false)) return
        val dao = AppDatabase.get(context).wordDao()
        val decks = dao.getAllDecks()
        rows(context).groupBy { it.book }.toSortedMap().forEach { (book, list) ->
            val name = deckName(book)
            val existing = decks.firstOrNull { it.name == name && !it.isCollection }
            val id = existing?.id ?: dao.insertDeck(
                Deck(name = name, emoji = "🚀", createdAt = (BOOKS + 1 - book).toLong(), shuffle = true),
            )
            val have = if (existing == null) emptySet() else dao.getOwnWords(id).map { it.text.trim().lowercase() }.toSet()
            val missing = list.filter { it.text.lowercase() !in have }
            if (missing.isNotEmpty()) {
                dao.insertWords(missing.map {
                    Word(deckId = id, text = it.text, pos = it.pos, meaning = it.meaning, example = it.example, addedAt = 0)
                })
            }
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    /**
     * Orders the new words for [Priority.todayNew]: the 학원 words as they are, then the built-in 1800 words with a
     * 중3 도전 word after every [MIX_EVERY] - 1 of them, then the 중3 도전 words left over. [fresh] is already in
     * order (중3 도전 words by id, so 1권 first).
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
