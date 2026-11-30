package com.wordbook.app.data

import android.content.Context

/** How to study: one mode, or "단계별" which picks the mode from how well each word is known. */
enum class StudyMode(val label: String, val description: String) {
    LIST("단어장 보기", "단어와 뜻을 목록으로 먼저 훑어봐요"),
    STAGED("단계별 (추천)", "카드 → 4지선다 → 빈칸 → 듣고 쓰기 순서로 자동으로 어려워져요"),
    CARD("뜻 카드", "카드를 보고 뜻을 떠올리기"),
    CHOICE("4지선다 (단어 고르기)", "뜻을 보고 영단어 4개 중에서 고르기"),
    MEANING_CHOICE("4지선다 (뜻 고르기)", "영단어를 보고 뜻 4개 중에서 고르기"),
    SPELLING("빈칸 스펠링", "몇 글자가 빠진 단어 채우기"),
    DICTATION("듣고 쓰기", "발음을 듣고 스펠링 쓰기"),
    MIXED("섞기", "여러 방식을 무작위로"),
}

/** Both 4지선다 kinds: pick the word for a meaning, or the meaning for a word. */
val StudyMode.isChoice: Boolean get() = this == StudyMode.CHOICE || this == StudyMode.MEANING_CHOICE

/** Which of a deck's cards a session takes, from the 학습 시작 sheet. */
enum class StudyScope { ALL, UNKNOWN, STARRED }

/** The ways to study, from easiest to hardest. */
/** Ready-made step orders for the 묶음 buttons. */
val ModePresets = listOf(
    "처음 외울 때" to listOf(StudyMode.LIST, StudyMode.CARD, StudyMode.MEANING_CHOICE, StudyMode.CHOICE, StudyMode.SPELLING, StudyMode.DICTATION),
    "복습" to listOf(StudyMode.CHOICE, StudyMode.DICTATION),
    "빠르게" to listOf(StudyMode.CARD),
)

val QuizModes = listOf(StudyMode.LIST, StudyMode.CARD, StudyMode.MEANING_CHOICE, StudyMode.CHOICE, StudyMode.SPELLING, StudyMode.DICTATION)

/** What the 패스 button in 듣고 쓰기 does. */
enum class DictationPass(val label: String) { WORD("이번 단어만"), SESSION("이번 학습 내내") }

enum class BlankLevel(val label: String) { AUTO("자동"), EASY("쉬움"), NORMAL("보통"), HARD("전부 쓰기") }

/** App-wide study settings, kept in SharedPreferences. */
class StudySettings(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.applicationContext.getSharedPreferences("study", Context.MODE_PRIVATE)

    var mode: StudyMode
        get() = runCatching { StudyMode.valueOf(prefs.getString("mode", null)!!) }.getOrDefault(StudyMode.STAGED)
        set(v) = prefs.edit().putString("mode", v.name).apply()

    var blankLevel: BlankLevel
        get() = runCatching { BlankLevel.valueOf(prefs.getString("blank", null)!!) }.getOrDefault(BlankLevel.AUTO)
        set(v) = prefs.edit().putString("blank", v.name).apply()

    var autoSpeak: Boolean
        get() = prefs.getBoolean("autoSpeak", false)
        set(v) = prefs.edit().putBoolean("autoSpeak", v).apply()

    /** Maximum cards per session, 0 = no limit. */
    var sessionSize: Int
        get() = prefs.getInt("sessionSize", 0)
        set(v) = prefs.edit().putInt("sessionSize", v).apply()

    /** The study timer pauses after this many seconds without a touch. */
    /** 객관식 answers faster than this (tenths of a second) are guesses and don't count; 0 = off. */
    var guessTenths: Int
        get() = prefs.getInt("guessTenths", 10)
        set(v) = prefs.edit().putInt("guessTenths", v).apply()
    val guessMs: Long get() = guessTenths * 100L

    var idleSeconds: Int
        get() = prefs.getInt("idleSeconds", 20)
        set(v) = prefs.edit().putInt("idleSeconds", v).apply()

    /** Words to learn per day (right in a quiz), 0 = no goal; also the new words in 오늘 학습. */
    var dailyWords: Int
        get() = prefs.getInt("dailyWords", 30)
        set(v) = prefs.edit().putInt("dailyWords", v).apply()

    /** Hour of the evening reminder, -1 = off. */
    var reminderHour: Int
        get() = prefs.getInt("reminderHour", 20)
        set(v) = prefs.edit().putInt("reminderHour", v).apply()

    /** Telegram the parents when the child claims a coupon. */
    var alertCoupon: Boolean
        get() = prefs.getBoolean("alertCoupon", true)
        set(v) = prefs.edit().putBoolean("alertCoupon", v).apply()

    /** Telegram the parents when a study streak breaks. */
    var alertStreak: Boolean
        get() = prefs.getBoolean("alertStreak", true)
        set(v) = prefs.edit().putBoolean("alertStreak", v).apply()

    /** Hour of the parents' evening report (-1 = off). */
    var reportHour: Int
        get() = prefs.getInt("reportHour", 21)
        set(v) = prefs.edit().putInt("reportHour", v).apply()

    /** A short Telegram line the moment today's goals are met. */
    var alertGoal: Boolean
        get() = prefs.getBoolean("alertGoal", true)
        set(v) = prefs.edit().putBoolean("alertGoal", v).apply()

    /** No longer sent on its own: the evening report says what is missing. */
    var alertEvening: Boolean
        get() = prefs.getBoolean("alertEvening", true)
        set(v) = prefs.edit().putBoolean("alertEvening", v).apply()

    /** Card text size: 0.85 작게, 1.0 보통, 1.2 크게. */
    var textScale: Float
        get() = prefs.getFloat("textScale", 1f)
        set(v) = prefs.edit().putFloat("textScale", v).apply()

    /** Send a backup file to the parents' Telegram every week. */
    var telegramBackup: Boolean
        get() = prefs.getBoolean("telegramBackup", true)
        set(v) = prefs.edit().putBoolean("telegramBackup", v).apply()

    /** Combo and celebration sounds. */
    /** Which combo sound: 0 띠링, 1 딩동댕동, 2 뾰로롱. */
    var comboSound: Int
        get() = prefs.getInt("comboSound", 1)
        set(v) = prefs.edit().putInt("comboSound", v).apply()

    var soundEffects: Boolean
        get() = prefs.getBoolean("soundEffects", true)
        set(v) = prefs.edit().putBoolean("soundEffects", v).apply()

    /** Questions in 시험 모드. */
    var testSize: Int
        get() = prefs.getInt("testSize", 20)
        set(v) = prefs.edit().putInt("testSize", v).apply()

    /** 오늘의 낚시 tuning, set by the parent (stored under the old keys fishStart, fishRight, ...). */
    val dailyFish: FishTune get() = FishTune(prefs, "")

    /**
     * 대양 원정 (대왕물고기 최종전) tuning, kept apart from 오늘의 낚시 so each can be harder or easier.
     * The first time it is read it copies today's 낚시 numbers, 20m further out, which is how the final battle played before.
     */
    val giantFish: FishTune
        get() {
            val tune = FishTune(prefs, "giant_")
            if (!prefs.contains("giant_fishGoal")) dailyFish.let { d ->
                tune.goal = d.goal; tune.start = (d.start - FishTune.GIANT_FURTHER).coerceAtLeast(1)
                tune.right = d.right; tune.wrong = d.wrong; tune.rightTyping = d.rightTyping; tune.wrongTyping = d.wrongTyping
                tune.combo = d.combo; tune.drainStart = d.drainStart; tune.drainEnd = d.drainEnd
            }
            return tune
        }

    fun fishTune(giant: Boolean): FishTune = if (giant) giantFish else dailyFish

    var fishTries: Int
        get() = prefs.getInt("fishTries", 0)
        set(v) = prefs.edit().putInt("fishTries", v).apply()

    /** 대왕물고기(원정 최종전) question shares in percent: 4지선다, 빈칸 스펠링, 풀스펠링, 듣고 쓰기. */
    var giantMix: List<Int>
        get() = prefs.getString("giantMix", null)?.split(",")?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == 4 && it.sum() > 0 } ?: GIANT_MIX_DEFAULT
        set(v) = prefs.edit().putString("giantMix", v.joinToString(",")).apply()

    /** The child's name for the weekly report, "" = not set. */
    var childName: String
        get() = prefs.getString("childName", "") ?: ""
        set(v) = prefs.edit().putString("childName", v.trim()).apply()

    /** Word lists: 0 = show all, 1 = cover the meanings, 2 = cover the words (see [com.wordbook.app.ui.ListCover]). */
    var listCover: Int
        get() = prefs.getInt("listCover", 0)
        set(v) = prefs.edit().putInt("listCover", v).apply()

    /** Minimum study time per day in minutes, 0 = no goal. */
    var dailyGoalMinutes: Int
        get() = prefs.getInt("dailyGoal", 0)
        set(v) = prefs.edit().putInt("dailyGoal", v).apply()

    var telegramToken: String
        get() = prefs.getString("tgToken", "") ?: ""
        set(v) = prefs.edit().putString("tgToken", v.trim()).apply()

    var telegramChatId: String
        get() = prefs.getString("tgChat", "") ?: ""
        set(v) = prefs.edit().putString("tgChat", v.trim()).apply()

    /** The first-launch guide has been shown. */
    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(v) = prefs.edit().putBoolean("onboarded", v).apply()

    /** Cards dealt into the "hand" at once; the rest wait until a card leaves the hand. */
    var handSize: Int
        get() = prefs.getInt("handSize", 20)
        set(v) = prefs.edit().putInt("handSize", v).apply()

    /** A card leaves the hand after this many 헷갈려요 (or one 외웠어요). */
    var knownToLeave: Int
        get() = prefs.getInt("knownToLeave", 3)
        set(v) = prefs.edit().putInt("knownToLeave", v).apply()

    /** Card order: shuffle each session instead of alphabetical. */
    var shuffle: Boolean
        get() = prefs.getBoolean("shuffle", true)
        set(v) = prefs.edit().putBoolean("shuffle", v).apply()

    /** Missed cards stay in the hand until known; off = every card is shown once. */
    var repeatMissed: Boolean
        get() = prefs.getBoolean("repeatMissed", true)
        set(v) = prefs.edit().putBoolean("repeatMissed", v).apply()

    /** Show the meaning first and recall the English word. */
    var backFirst: Boolean
        get() = prefs.getBoolean("backFirst", false)
        set(v) = prefs.edit().putBoolean("backFirst", v).apply()

    /** SHA-256 of the settings password, or "" when there is none. */
    var pinHash: String
        get() = prefs.getString("pinHash", "") ?: ""
        set(v) = prefs.edit().putString("pinHash", v).apply()

    val hasPin: Boolean get() = pinHash.isNotEmpty()

    /** Whether locked actions ask for the password here: never on a phone in 테스트 모드 (see [TestMode]). */
    val askLock: Boolean get() = hasPin && !TestMode.isOn(appContext)

    fun setPin(pin: String?) {
        pinHash = pin?.let(::hash) ?: ""
    }

    fun checkPin(pin: String): Boolean = hash(pin) == pinHash

    /** SHA-256 of the settings pattern (dots 0..8 in drawing order), or "" when there is none. Needs a PIN too. */
    var patternHash: String
        get() = prefs.getString("patternHash", "") ?: ""
        set(v) = prefs.edit().putString("patternHash", v).apply()

    val hasPattern: Boolean get() = hasPin && patternHash.isNotEmpty()

    fun setPattern(dots: List<Int>?) {
        patternHash = dots?.let { hash("pattern:" + it.joinToString("-")) } ?: ""
    }

    fun checkPattern(dots: List<Int>): Boolean = hasPattern && hash("pattern:" + dots.joinToString("-")) == patternHash

    /** Fingerprint (or face) may open the settings instead of the PIN; only used where the phone has one set up. */
    var useBiometric: Boolean
        get() = hasPin && prefs.getBoolean("useBiometric", false)
        set(v) = prefs.edit().putBoolean("useBiometric", v).apply()

    /** Turning the PIN off also turns the pattern and fingerprint off, since the PIN is their fallback. */
    fun clearLock() {
        setPin(null); setPattern(null); useBiometric = false
    }

    private fun hash(pin: String): String =
        java.security.MessageDigest.getInstance("SHA-256").digest("wordbook:$pin".toByteArray())
            .joinToString("") { "%02x".format(it) }

    /** Steps that are switched on, in the order they run. */
    var modes: List<StudyMode>
        get() {
            val saved = prefs.getString("modes", null)
            if (saved != null) {
                // Kept in the order the steps should run.
                return saved.split(',').mapNotNull { n -> QuizModes.firstOrNull { it.name == n } }
                    .distinct().ifEmpty { listOf(StudyMode.CARD) }
            }
            // Before checkboxes there was one mode; 단계별 and 섞기 meant all four.
            return if (mode in QuizModes) listOf(mode) else QuizModes - StudyMode.LIST
        }
        set(v) = prefs.edit().putString("modes", v.joinToString(",") { it.name }).apply()

    /** true = steps run one after another in order; false = 단어장 보기 first, then the rest mixed. */
    var staged: Boolean
        get() = prefs.getBoolean("staged", mode != StudyMode.MIXED)
        set(v) = prefs.edit().putBoolean("staged", v).apply()

    var dictationPass: DictationPass
        get() = runCatching { DictationPass.valueOf(prefs.getString("dictPass", null)!!) }.getOrDefault(DictationPass.SESSION)
        set(v) = prefs.edit().putString("dictPass", v.name).apply()

    /** In a 종합단어장, the share of each session taken from recently added words (percent). */
    var recentShare: Int
        get() = prefs.getInt("recentShare", 90)
        set(v) = prefs.edit().putInt("recentShare", v).apply()

    /** Words added within this many days count as 최근 추가. */
    var recentDays: Int
        get() = prefs.getInt("recentDays", 7)
        set(v) = prefs.edit().putInt("recentDays", v).apply()

    // 학원 단어 우선: the decks the family adds (심슨단어장, 시험대비 …) come before the built-in 1800 words.

    /** Added decks (by name) switched off in 학원 단어 우선; their words are treated like the built-in ones. */
    var priorityOff: Set<String>
        get() = prefs.getStringSet("priorityOff", emptySet())!!.toSet()
        set(v) = prefs.edit().putStringSet("priorityOff", v).apply()

    /** 오늘의 낚시 question shares in percent: today's words, other 학원 words, built-in words. */
    var fishMix: List<Int>
        get() = prefs.getString("fishMix", null)?.split(",")?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == 3 && it.sum() > 0 } ?: FISH_MIX_DEFAULT
        set(v) = prefs.edit().putString("fishMix", v.joinToString(",")).apply()

    /** 학원 words learned (and landed with the day's catch) also hit the current 대양 원정 giant. */
    var giantAcademy: Boolean
        get() = prefs.getBoolean("giantAcademy", true)
        set(v) = prefs.edit().putBoolean("giantAcademy", v).apply()

    /** When 학원 words don't fill the day's new words, top up with built-in words. */
    var fillBuiltIn: Boolean
        get() = prefs.getBoolean("fillBuiltIn", true)
        set(v) = prefs.edit().putBoolean("fillBuiltIn", v).apply()

    /** In 오늘 학습, 학원 words (new and review) are dealt before the built-in ones. */
    var academyFirst: Boolean
        get() = prefs.getBoolean("academyFirst", true)
        set(v) = prefs.edit().putBoolean("academyFirst", v).apply()

    /** Most new 학원 words in one day's 오늘 학습, 0 = all of them. */
    var academyMax: Int
        get() = prefs.getInt("academyMax", 0)
        set(v) = prefs.edit().putInt("academyMax", v).apply()

    /** 🎯 시험 집중: the newest small added deck first, other new words wait until it is done. */
    var examOn: Boolean
        get() = prefs.getBoolean("examOn", true)
        set(v) = prefs.edit().putBoolean("examOn", v).apply()

    /** Days in a row a 시험 word must be answered right to count as 확실히 외움. */
    var examStreak: Int
        get() = prefs.getInt("examStreak", ExamFocus.STREAK).coerceAtLeast(1)
        set(v) = prefs.edit().putInt("examStreak", v.coerceAtLeast(1)).apply()

    /** The 시험 집중 deck's name, or [ExamFocus.AUTO] for the newest added deck. */
    var examDeck: String
        get() = prefs.getString("examDeck", ExamFocus.AUTO) ?: ExamFocus.AUTO
        set(v) = prefs.edit().putString("examDeck", v).apply()

    /** How the 열대 바다 fish split the 학원 words. */
    var tropicalMode: TropicalMode
        get() = runCatching { TropicalMode.valueOf(prefs.getString("tropicalMode", null)!!) }.getOrDefault(TropicalMode.BATCH)
        set(v) = prefs.edit().putString("tropicalMode", v.name).apply()

    /** Words per 열대 바다 fish (a big 묶음 is split into fish of this size). */
    var tropicalChunk: Int
        get() = prefs.getInt("tropicalChunk", Priority.CHUNK).coerceAtLeast(1)
        set(v) = prefs.edit().putInt("tropicalChunk", v.coerceAtLeast(1)).apply()

    /** 🎓 졸업 단어 on; off (e.g. before a test) treats graduated words like any other word for a while. */
    var gradOn: Boolean
        get() = prefs.getBoolean("gradOn", true)
        set(v) = prefs.edit().putBoolean("gradOn", v).apply()

    /** Days in a row a word must be answered right to graduate. */
    var gradStreak: Int
        get() = prefs.getInt("gradStreak", 10)
        set(v) = prefs.edit().putInt("gradStreak", v).apply()

    /** Full spellings needed in that run. */
    var gradSpell: Int
        get() = prefs.getInt("gradSpell", 5)
        set(v) = prefs.edit().putInt("gradSpell", v).apply()

    /** Graduated words left out completely instead of coming up rarely. */
    var gradHide: Boolean
        get() = prefs.getBoolean("gradHide", false)
        set(v) = prefs.edit().putBoolean("gradHide", v).apply()

    companion object {
        /** 1000 → "1", 1500 → "1.5". */
        fun secondsText(ms: Long): String = if (ms % 1000 == 0L) "${ms / 1000}" else "${ms / 1000}.${ms % 1000 / 100}"
    }
}

/** 오늘의 낚시: today 80 · 학원 20 · built-in 0 (형's choice, 2026-11-14). */
val FISH_MIX_DEFAULT = listOf(80, 20, 0)

/** The mix the giant battle used before it could be chosen. */
val GIANT_MIX_DEFAULT = listOf(60, 25, 0, 15)

/**
 * One fishing game's numbers. Distances are stored as the old time values: distance = goal - start,
 * and the line snaps once the fish is goal metres away. key prefix "" = 오늘의 낚시, "giant_" = 대양 원정.
 */
class FishTune(private val prefs: android.content.SharedPreferences, private val p: String) {
    val isGiant: Boolean get() = p.isNotEmpty()
    private fun int(key: String, def: Int) = prefs.getInt(p + key, def)
    private fun put(key: String, v: Int) = prefs.edit().putInt(p + key, v).apply()

    var start: Int
        get() = int("fishStart", 100)
        set(v) = put("fishStart", v)
    var goal: Int
        get() = int("fishGoal", 200)
        set(v) = put("fishGoal", v)
    var right: Int
        get() = int("fishRight", 5)
        set(v) = put("fishRight", v)
    var wrong: Int
        get() = int("fishWrong", 3)
        set(v) = put("fishWrong", v)
    /** 빈칸·듣고 쓰기 take longer to answer, so they have their own +/-; unset = 객관식 +2m / same −. */
    var rightTyping: Int
        get() = int("fishRightTyping", right + 2)
        set(v) = put("fishRightTyping", v)
    var wrongTyping: Int
        get() = int("fishWrongTyping", wrong)
        set(v) = put("fishWrongTyping", v)
    /** Extra metres on every 3rd right answer in a row ('릴 감기'). */
    var combo: Int
        get() = int("fishCombo", 3)
        set(v) = put("fishCombo", v)
    /** How many tenths of a metre the line loses each second, at the start and close to the catch. */
    var drainStart: Int
        get() = int("fishDrainStart", 5)
        set(v) = put("fishDrainStart", v)
    var drainEnd: Int
        get() = int("fishDrainEnd", 12)
        set(v) = put("fishDrainEnd", v)

    /** How far away the fish starts, in metres. */
    val startDistance: Int get() = goal - start

    companion object {
        /** The 원정 최종전 starts this much further out than 오늘의 낚시 at the same 난이도. */
        const val GIANT_FURTHER = 20
    }
}
