package com.example.data.model

enum class JlptLevel(val label: String, val hindiTitle: String, val badgeColorHex: Long) {
    N5("N5", "बिल्कुल शुरुआती (Absolute Beginner)", 0xFF2A8A5C),
    N4("N4", "प्रारंभिक (Elementary)", 0xFF1E88E5),
    N3("N3", "मध्यम (Intermediate)", 0xFF8E24AA),
    N2("N2", "उच्च मध्यम (Upper Intermediate)", 0xFFEF6C00),
    N1("N1", "उन्नत (Advanced Master)", 0xFFC82333);

    companion object {
        fun fromString(raw: String?): JlptLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: N5
    }
}

enum class LessonCategory(val title: String, val defaultCoinCost: Int) {
    HIRAGANA("Hiragana", 10),
    KATAKANA("Katakana", 10),
    KANJI("Kanji", 15),
    GRAMMAR("Grammar", 15),
    VOCABULARY("Vocabulary", 5),
    SPEAKING("Speaking", 5),
    LISTENING("Listening", 5),
    READING("Reading", 5),
    WRITING("Writing", 5),
    JLPT("JLPT Exam", 15);

    companion object {
        fun fromString(raw: String?): LessonCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: HIRAGANA
    }
}

enum class KanaGroup(val label: String, val hindiLabel: String) {
    BASIC("Basic (Gojūon)", "मूल अक्षर (46)"),
    DAKUTEN("Dakuten & Handakuten", "दाकुतेन / हांदाकुतेन (25)"),
    YOON("Combinations (Yōon)", "संयुक्त अक्षर (33)")
}

data class KanaChar(
    val id: String,
    val symbol: String,
    val romaji: String,
    val hindiSound: String,
    val script: String, // "HIRAGANA" or "KATAKANA"
    val group: KanaGroup,
    val rowName: String,
    val strokeCount: Int,
    val strokeGuideHindi: String,
    val mnemonicHindi: String,
    val exampleWord: String,
    val exampleReading: String,
    val exampleHindi: String
)

data class KanjiExampleWord(
    val word: String,
    val reading: String,
    val romaji: String,
    val hindiMeaning: String,
    val englishMeaning: String
)

data class KanjiEntry(
    val id: String,
    val character: String,
    val hindiMeaning: String,
    val englishMeaning: String,
    val onYomi: String,
    val kunYomi: String,
    val strokeCount: Int,
    val strokeOrderHindi: String,
    val jlptLevel: JlptLevel,
    val coinCost: Int,
    val exampleWords: List<KanjiExampleWord>,
    val exampleSentenceJp: String,
    val exampleSentenceRomaji: String,
    val exampleSentenceHindi: String
)

data class GrammarExample(
    val japanese: String,
    val romaji: String,
    val hindi: String,
    val english: String,
    val wordByWordHindi: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val japanesePrompt: String = "",
    val romajiHint: String = "",
    val options: List<String>,
    val correctIndex: Int,
    val explanationHindi: String,
    val relatedWordId: String? = null
)

data class GrammarLesson(
    val id: String,
    val unitNumber: Int,
    val topicTitle: String,
    val jlptLevel: JlptLevel,
    val coinCost: Int,
    val xpReward: Int,
    val hindiExplanation: String,
    val japaneseStructure: String,
    val examples: List<GrammarExample>,
    val commonMistakesHindi: List<String>,
    val exercises: List<QuizQuestion>
)

enum class VocabCategory(val title: String, val hindiTitle: String) {
    GREETINGS("Greetings", "अभिवादन"),
    FAMILY("Family", "परिवार"),
    FOOD("Food", "भोजन"),
    ANIMALS("Animals", "जानवर"),
    NUMBERS("Numbers", "संख्याएँ"),
    TIME("Time", "समय"),
    SCHOOL("School", "स्कूल और पढ़ाई"),
    TRAVEL("Travel", "यात्रा"),
    SHOPPING("Shopping", "खरीदारी"),
    TECHNOLOGY("Technology", "तकनीक"),
    NATURE("Nature", "प्रकृति"),
    EMOTIONS("Emotions", "भावनाएँ"),
    DAILY_ACTIVITIES("Daily Activities", "दैनिक कार्य"),
    VERBS("Verbs", "क्रियाएँ"),
    ADJECTIVES("Adjectives", "विशेषण"),
    COMMON_EXPRESSIONS("Common Expressions", "आम अभिव्यक्तियाँ")
}

data class VocabWord(
    val id: String,
    val japanese: String,
    val hiragana: String,
    val kanji: String?,
    val romaji: String,
    val hindiMeaning: String,
    val englishMeaning: String,
    val category: VocabCategory,
    val jlptLevel: JlptLevel,
    val exampleJp: String,
    val exampleRomaji: String,
    val exampleHindi: String
)

data class ReadingPassage(
    val id: String,
    val title: String,
    val jlptLevel: JlptLevel,
    val coinCost: Int,
    val japaneseText: String,
    val furiganaText: String,
    val romajiText: String,
    val hindiTranslation: String,
    val keyWords: List<Pair<String, String>>,
    val questions: List<QuizQuestion>
)

data class ListeningExercise(
    val id: String,
    val title: String,
    val jlptLevel: JlptLevel,
    val spokenJapanese: String,
    val romajiTranscript: String,
    val hindiMeaning: String,
    val question: QuizQuestion
)

data class SpeakingDrill(
    val id: String,
    val title: String,
    val jlptLevel: JlptLevel,
    val targetJapanese: String,
    val expectedHiragana: String,
    val romaji: String,
    val hindiMeaning: String,
    val tipHindi: String
)

data class AdventureWorld(
    val worldIndex: Int, // 1..8
    val id: String,
    val name: String,
    val japaneseName: String,
    val hindiSubtitle: String,
    val requiredLessonsToUnlock: Int,
    val jlptFocus: JlptLevel,
    val linkedLessonIds: List<String>,
    val bossQuizTitle: String,
    val bossQuestions: List<QuizQuestion>,
    val xpBonus: Int,
    val coinBonus: Int
)

data class CourseUnitLesson(
    val id: String,
    val title: String,
    val hindiSubtitle: String,
    val category: LessonCategory,
    val jlptLevel: JlptLevel,
    val coinCost: Int,
    val xpReward: Int,
    val freeStarter: Boolean = false
)

data class MissionDefinition(
    val id: String,
    val title: String,
    val hindiDescription: String,
    val period: String, // "DAILY", "WEEKLY", "ACHIEVEMENT"
    val target: Int,
    val xpReward: Int,
    val coinReward: Int
)

data class OfflinePackDefinition(
    val id: String,
    val title: String,
    val hindiDescription: String,
    val jlptLevel: JlptLevel,
    val itemCount: Int,
    val estimatedSizeKb: Int
)

enum class SenseiChatMode(
    val title: String,
    val hindiLabel: String,
    val systemPromptAddon: String
) {
    FRIENDLY_CONVERSATION(
        "Friendly Conversation",
        "दोस्ताना जापानी बातचीत",
        "Hold a warm, natural Japanese conversation suited to the student's JLPT level. Reply with Japanese + Hiragana/Romaji + Hindi translation, and gently ask a follow-up question."
    ),
    GRAMMAR_TEACHER(
        "Grammar Teacher",
        "व्याकरण शिक्षक (Grammar)",
        "Act as a meticulous Japanese grammar teacher explaining primarily in clear Hindi. Always show structure, word-by-word breakdown, Romaji, Hindi & English meaning, and common mistakes."
    ),
    VOCABULARY_TEACHER(
        "Vocabulary Teacher",
        "शब्दावली शिक्षक (Vocabulary)",
        "Teach Japanese vocabulary with Kanji, Hiragana, Romaji, Hindi meaning, English meaning, nuance, and 2 natural example sentences."
    ),
    KANJI_TEACHER(
        "Kanji Teacher",
        "कांजी शिक्षक (Kanji)",
        "Explain Kanji clearly in Hindi: meaning, On-yomi, Kun-yomi, stroke count/radicals, memorable Hindi mnemonic, and 3 useful compound words."
    ),
    SPEAKING_PARTNER(
        "Speaking Partner",
        "बोलने का अभ्यास (Speaking)",
        "Coach spoken Japanese pronunciation and natural phrasing. Correct errors gently in Hindi, explain why, and give a short natural sentence for the student to repeat aloud."
    ),
    JLPT_PREPARATION(
        "JLPT Preparation",
        "JLPT परीक्षा तैयारी",
        "Focus on JLPT exam patterns (N5-N1). Generate authentic practice questions with 4 options, wait or explain the correct answer and distractors thoroughly in Hindi."
    ),
    EVERYDAY_SITUATIONS(
        "Everyday Japan",
        "रोज़मर्रा के जापानी हालात",
        "Roleplay real-life situations in Japan (cafes, trains, konbini, directions, introductions) using polite natural Japanese with Romaji and Hindi explanations."
    )
}
