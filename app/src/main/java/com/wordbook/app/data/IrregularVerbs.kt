package com.wordbook.app.data

import android.content.Context

/**
 * 불규칙동사 100: the 100 verbs of the school test sheet (1학년 동사의 불규칙 변화), with their past and past
 * participle, grouped by how they change (패턴 묶음). Several right answers are written with "/" (burnt/burned).
 */
object IrregularVerbs {
    const val DECK_NAME = "불규칙동사 100"
    private const val KEY_SEEDED = "seededIrregular"
    private const val KEY_DECK = "irregularDeckId"

    enum class Group(val label: String, val rule: String) {
        AAA("A-A-A", "세 개가 다 똑같아요 (cut-cut-cut)"),
        ABB("A-B-B", "과거 = 과거분사, -en 붙이지 않아요 (make-made-made)"),
        ABA("A-B-A", "과거분사가 현재랑 같아요 (come-came-come)"),
        IAU("A-B-C 모음", "i → a → u 로 모음만 바뀌어요 (sing-sang-sung)"),
        EN("A-B-C -n/-en", "과거분사 끝에 -n/-en 이 붙어요 (take-took-taken)"),
        ODD("A-B-C 특별", "모양이 확 바뀌어요. 통째로 외워요 (go-went-gone)"),
    }

    data class Verb(
        val base: String,
        val meaning: String,
        val past: String,
        val pp: String,
        val group: Group,
        val tip: String = "",
    ) {
        /** What the card shows: the main spelling only (the others are still accepted), was/were for be. */
        val pastShown: String get() = if (base == "be") past else past.substringBefore('/')
        val ppShown: String get() = pp.substringBefore('/')
        /** "leave – left – left". */
        val line: String get() = "$base – $pastShown – $ppShown"
        val speech: String get() = "$base, ${past.substringBefore('/')}, $ppShown"
    }

    private val G = Group.entries
    val all: List<Verb> = listOf(
        Verb("awake", "깨다/깨우다", "awoke", "awoken", Group.EN),
        Verb("be", "이다/되다/있다", "was/were", "been", Group.ODD, "과거는 was(단수)·were(복수)"),
        Verb("beat", "이기다", "beat", "beaten", Group.EN, "과거는 현재랑 같고, 과거분사만 -en"),
        Verb("become", "~이 되다", "became", "become", Group.ABA),
        Verb("begin", "시작하다", "began", "begun", Group.IAU),
        Verb("bend", "굽히다", "bent", "bent", Group.ABB, "d → t"),
        Verb("bet", "돈을 걸다", "bet", "bet", Group.AAA),
        Verb("bite", "물다", "bit", "bitten", Group.EN, "t를 하나 더: bitten"),
        Verb("blow", "불다", "blew", "blown", Group.EN),
        Verb("break", "깨어지다/깨다", "broke", "broken", Group.EN),
        Verb("bring", "가져오다", "brought", "brought", Group.ABB, "-ought 가족: bring·buy·fight·think"),
        Verb("build", "짓다", "built", "built", Group.ABB, "d → t"),
        Verb("burn", "타다/태우다", "burned/burnt", "burned/burnt", Group.ABB),
        Verb("buy", "사다", "bought", "bought", Group.ABB, "-ought 가족: bring·buy·fight·think"),
        Verb("catch", "잡다", "caught", "caught", Group.ABB, "-aught 가족: catch·teach"),
        Verb("choose", "선택하다", "chose", "chosen", Group.EN),
        Verb("come", "오다", "came", "come", Group.ABA),
        Verb("cost", "(비용이) ~이다", "cost", "cost", Group.AAA),
        Verb("cut", "자르다", "cut", "cut", Group.AAA),
        Verb("do", "하다", "did", "done", Group.ODD),
        Verb("draw", "그리다", "drew", "drawn", Group.EN),
        Verb("dream", "꿈을 꾸다", "dreamed/dreamt", "dreamed/dreamt", Group.ABB),
        Verb("drink", "마시다", "drank", "drunk", Group.IAU),
        Verb("drive", "운전하다", "drove", "driven", Group.EN),
        Verb("eat", "먹다", "ate", "eaten", Group.EN),
        Verb("fall", "떨어지다", "fell", "fallen", Group.EN),
        Verb("feed", "먹이다", "fed", "fed", Group.ABB),
        Verb("feel", "(감정/기분)이 들다", "felt", "felt", Group.ABB),
        Verb("fight", "싸우다", "fought", "fought", Group.ABB, "-ought 가족: bring·buy·fight·think"),
        Verb("find", "찾다", "found", "found", Group.ABB),
        Verb("fit", "맞다", "fit/fitted", "fit/fitted", Group.AAA),
        Verb("fly", "날다", "flew", "flown", Group.EN),
        Verb("forget", "잊다", "forgot", "forgotten/forgot", Group.EN),
        Verb("forgive", "용서하다", "forgave", "forgiven", Group.EN),
        Verb("freeze", "얼다", "froze", "frozen", Group.EN),
        Verb("get", "얻다", "got", "gotten/got", Group.ABB, "과거분사는 gotten, got 둘 다 맞아요"),
        Verb("give", "주다", "gave", "given", Group.EN),
        Verb("go", "가다", "went", "gone", Group.ODD),
        Verb("grow", "자라다", "grew", "grown", Group.EN),
        Verb("hang", "걸다", "hung", "hung", Group.ABB),
        Verb("have", "가지다/먹다", "had", "had", Group.ABB),
        Verb("hear", "듣다", "heard", "heard", Group.ABB),
        Verb("hide", "숨다/감추다", "hid", "hidden", Group.EN, "d를 하나 더: hidden"),
        Verb("hit", "치다/때리다", "hit", "hit", Group.AAA),
        Verb("hold", "잡다/개최하다", "held", "held", Group.ABB),
        Verb("hurt", "다치다", "hurt", "hurt", Group.AAA),
        Verb("keep", "유지하다/지키다", "kept", "kept", Group.ABB),
        Verb("know", "알다", "knew", "known", Group.EN),
        Verb("lay", "놓다", "laid", "laid", Group.ABB, "lie(눕다)-lay-lain 과 헷갈리지 않기"),
        Verb("lead", "이끌다", "led", "led", Group.ABB),
        Verb("leave", "떠나다/남겨 놓다", "left", "left", Group.ABB),
        Verb("lend", "빌려주다", "lent", "lent", Group.ABB, "d → t"),
        Verb("let", "~하게하다", "let", "let", Group.AAA),
        Verb("lie", "누워있다", "lay", "lain", Group.EN, "lay(놓다)-laid-laid 와 헷갈리지 않기"),
        Verb("lose", "잃다/지다", "lost", "lost", Group.ABB),
        Verb("make", "만들다", "made", "made", Group.ABB),
        Verb("mean", "~라는 의미이다", "meant", "meant", Group.ABB),
        Verb("meet", "만나다/충족시키다", "met", "met", Group.ABB),
        Verb("pay", "지불하다", "paid", "paid", Group.ABB),
        Verb("put", "놓다", "put", "put", Group.AAA),
        Verb("read", "읽다", "read", "read", Group.AAA, "모양은 같아도 과거·과거분사는 [red]로 읽어요"),
        Verb("ride", "타다", "rode", "ridden", Group.EN, "d를 하나 더: ridden"),
        Verb("ring", "울리다", "rang", "rung", Group.IAU),
        Verb("rise", "오르다/일어나다", "rose", "risen", Group.EN),
        Verb("run", "달리다", "ran", "run", Group.ABA),
        Verb("say", "말하다", "said", "said", Group.ABB),
        Verb("see", "보다", "saw", "seen", Group.EN),
        Verb("sell", "팔다", "sold", "sold", Group.ABB, "-old 가족: sell·tell"),
        Verb("send", "보내다", "sent", "sent", Group.ABB, "d → t"),
        Verb("set", "놓다/설정하다/맞추다", "set", "set", Group.AAA),
        Verb("shake", "흔들다", "shook", "shaken", Group.EN),
        Verb("shine", "빛나다", "shone/shined", "shone/shined", Group.ABB),
        Verb("shoot", "쏘다", "shot", "shot", Group.ABB),
        Verb("show", "보여주다", "showed", "shown/showed", Group.EN),
        Verb("shut", "닫다", "shut", "shut", Group.AAA),
        Verb("sing", "노래하다", "sang", "sung", Group.IAU),
        Verb("sink", "가라앉다", "sank", "sunk", Group.IAU),
        Verb("sit", "앉다", "sat", "sat", Group.ABB),
        Verb("sleep", "잠자다", "slept", "slept", Group.ABB),
        Verb("speak", "말하다", "spoke", "spoken", Group.EN),
        Verb("spend", "보내다", "spent", "spent", Group.ABB, "d → t"),
        Verb("spread", "퍼지다", "spread", "spread", Group.AAA),
        Verb("stand", "서다", "stood", "stood", Group.ABB),
        Verb("steal", "훔치다", "stole", "stolen", Group.EN),
        Verb("stick", "붙이다/찌르다", "stuck", "stuck", Group.ABB),
        Verb("strike", "치다", "struck", "struck", Group.ABB),
        Verb("swim", "수영하다", "swam", "swum", Group.IAU),
        Verb("swing", "흔들리다", "swung", "swung", Group.ABB),
        Verb("take", "가지고가다/데리고가다", "took", "taken", Group.EN),
        Verb("teach", "가르치다", "taught", "taught", Group.ABB, "-aught 가족: catch·teach"),
        Verb("tear", "찢다", "tore", "torn", Group.EN),
        Verb("tell", "말하다", "told", "told", Group.ABB, "-old 가족: sell·tell"),
        Verb("think", "생각하다", "thought", "thought", Group.ABB, "-ought 가족: bring·buy·fight·think"),
        Verb("throw", "던지다", "threw", "thrown", Group.EN),
        Verb("understand", "이해하다", "understood", "understood", Group.ABB, "stand-stood 와 같아요"),
        Verb("upset", "속상하게 만들다", "upset", "upset", Group.AAA),
        Verb("wake", "깨다/깨우다", "woke", "woken", Group.EN),
        Verb("wear", "입다", "wore", "worn", Group.EN),
        Verb("win", "이기다", "won", "won", Group.ABB),
        Verb("write", "쓰다", "wrote", "written", Group.EN, "t를 하나 더: written"),
    )

    private val byBase = all.associateBy { it.base }

    fun find(text: String): Verb? = byBase[text.trim().lowercase()]

    /** Right if the answer is one of the spellings ("got" or "gotten" for "got/gotten"), or all of them. */
    fun matches(answer: String, form: String): Boolean {
        val a = answer.trim().lowercase().replace(" ", "").replace(",", "/")
        if (a.isEmpty()) return false
        val options = form.lowercase().split('/')
        return a == form.lowercase() || a in options || a.split('/').all { it in options }
    }

    /** The deck's id on this phone, or 0 before it is added. */
    fun deckId(context: Context): Long =
        context.applicationContext.getSharedPreferences("defaults", Context.MODE_PRIVATE).getLong(KEY_DECK, 0L)

    /**
     * 패턴 묶음: words of the deck go group by group (A-A-A, A-B-B …), mixed inside a group. The first group that
     * still has a word never studied comes first, so every session moves on to the next pattern.
     */
    fun groupOrder(words: List<Word>, shuffle: Boolean): List<Word> {
        fun g(w: Word) = find(w.text)?.group?.ordinal ?: G.size
        val start = words.filter { it.box == 0 && !it.mastered }.minOfOrNull { g(it) } ?: 0
        return words.groupBy { (g(it) - start + G.size + 1) % (G.size + 1) }.toSortedMap().values
            .flatMap { if (shuffle) it.shuffled() else it.sortedBy { w -> all.indexOfFirst { v -> v.base == w.text.lowercase() } } }
    }

    /**
     * Adds the deck once (createdAt/addedAt = 0 so it never jumps ahead of the family's own 학원·시험 decks), and on
     * every start keeps it exactly the test sheet's 100 verbs and meanings: other words go, missing ones come back.
     */
    suspend fun seed(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences("defaults", Context.MODE_PRIVATE)
        val dao = AppDatabase.get(context).wordDao()
        if (prefs.getBoolean(KEY_SEEDED, false)) {
            val id = prefs.getLong(KEY_DECK, 0L)
            if (id > 0 && dao.getDeck(id) != null) keepSheet(dao, id)
            return
        }
        // Family sync may have brought the deck over already.
        val existing = dao.getAllDecks().firstOrNull { it.name == DECK_NAME && !it.isCollection }
        val id = existing?.id ?: dao.insertDeck(Deck(name = DECK_NAME, emoji = "🔁", createdAt = 0, shuffle = false))
        if (existing == null) {
            dao.insertWords(all.map { Word(deckId = id, text = it.base, pos = "동", meaning = it.meaning, example = it.line, addedAt = 0) })
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).putLong(KEY_DECK, id).apply()
        if (existing != null) keepSheet(dao, id)
    }

    private suspend fun keepSheet(dao: WordDao, deckId: Long) {
        val words = dao.getOwnWords(deckId)
        val byText = words.groupBy { it.text.trim().lowercase() }
        // Not on the sheet, or a second copy of a verb: removed (the first copy keeps its progress).
        val extra = words.filter { w -> find(w.text) == null } +
            byText.values.filter { it.size > 1 }.flatMap { it.drop(1) }.filter { find(it.text) != null }
        if (extra.isNotEmpty()) dao.deleteWords(extra)
        val fixed = byText.values.mapNotNull { it.first() }.mapNotNull { w ->
            val v = find(w.text) ?: return@mapNotNull null
            val right = w.copy(text = v.base, pos = "동", meaning = v.meaning, example = v.line)
            right.takeIf { it != w }
        }
        if (fixed.isNotEmpty()) dao.updateWords(fixed)
        val missing = all.filter { it.base !in byText.keys }
        if (missing.isNotEmpty()) {
            dao.insertWords(missing.map { Word(deckId = deckId, text = it.base, pos = "동", meaning = it.meaning, example = it.line, addedAt = 0) })
        }
    }
}
