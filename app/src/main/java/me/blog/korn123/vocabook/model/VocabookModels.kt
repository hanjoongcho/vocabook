package me.blog.korn123.vocabook.model

/**
 * 단어장(덱) 한 권입니다. 단어는 [Word]에 `deckId`로 매달립니다.
 */
data class Deck(
    val id: Long,
    val name: String,
    val createdAt: Long,
)

/**
 * 단어 한 개입니다. `example`(예문)과 `memo`(메모)는 비어 있을 수 있고,
 * `isMemorized`가 `true`이면 플래시카드에서 "외웠어요"로 표시한 단어입니다.
 */
data class Word(
    val id: Long,
    val deckId: Long,
    val term: String,
    val meaning: String,
    val example: String = "",
    val memo: String = "",
    val isMemorized: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)

/** 홈 화면 카드에 쓰는 단어장 요약입니다. */
data class DeckSummary(
    val deck: Deck,
    val wordCount: Int,
    val memorizedCount: Int,
) {
    val progressFraction: Float
        get() = if (wordCount == 0) 0f else memorizedCount.toFloat() / wordCount
}

/** 다음에 열 화면입니다. */
sealed interface Screen {
    data object Home : Screen

    data class DeckDetail(val deckId: Long) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Flashcard(val deckId: Long?) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Quiz(val deckId: Long?) : Screen
}

/** 플래시카드 한 판의 진행 상태입니다. */
data class FlashcardSession(
    val deckId: Long?,
    /** `null`이면 전체 단어장을 대상으로 한 판입니다. */
    val deckName: String?,
    val words: List<Word>,
    val index: Int = 0,
    val showBack: Boolean = false,
) {
    val current: Word
        get() = words[index]

    val isLast: Boolean
        get() = index == words.lastIndex
}

/** 4지선다 퀴즈 문제 한 개입니다. `choices` 안에서 `correctIndex`가 정답입니다. */
data class QuizQuestion(
    val wordId: Long,
    val term: String,
    val choices: List<String>,
    val correctIndex: Int,
)

/** 4지선다 퀴즈 한 판의 진행 상태입니다. */
data class QuizSession(
    val deckId: Long?,
    /** `null`이면 전체 단어장을 대상으로 한 판입니다. */
    val deckName: String?,
    val questions: List<QuizQuestion>,
    val index: Int = 0,
    val selectedIndex: Int? = null,
    val correctCount: Int = 0,
) {
    val current: QuizQuestion
        get() = questions[index]

    val isAnswered: Boolean
        get() = selectedIndex != null

    val isLast: Boolean
        get() = index == questions.lastIndex

    val total: Int
        get() = questions.size

    val accuracyPercent: Int
        get() = if (questions.isEmpty()) 0 else correctCount * 100 / questions.size
}

/** 퀴즈 화면의 상태입니다. */
sealed interface QuizState {
    data object Idle : QuizState

    /** 보기를 만들 단어가 4개보다 적을 때 안내합니다. */
    data class NotEnoughWords(val available: Int) : QuizState

    data class InProgress(val session: QuizSession) : QuizState

    data class Finished(val session: QuizSession) : QuizState
}

/** CSV 가져오기 결과입니다. */
data class ImportSummary(
    val imported: Int,
    val skipped: Int,
)

/** 화면 하단 스낵바로 한 번 알려 주는 메시지입니다. */
sealed interface Notice {
    data class DeckCreated(val name: String) : Notice

    data class DeckRenamed(val name: String) : Notice

    data object DeckDeleted : Notice

    data class WordSaved(val term: String) : Notice

    data class DuplicateWord(val term: String) : Notice

    data object InvalidWord : Notice

    data class Imported(val imported: Int, val skipped: Int) : Notice

    data object ImportFailed : Notice

    data object ExportFailed : Notice

    data object Exported : Notice

    data object DeckIsEmpty : Notice

    data object FlashcardFinished : Notice
}

/** 앱 전체 화면이 참조하는 상태입니다. */
data class VocabookUiState(
    val screen: Screen = Screen.Home,
    val decks: List<DeckSummary> = emptyList(),
    val allWords: List<Word> = emptyList(),
    val flashcard: FlashcardSession? = null,
    val quiz: QuizState = QuizState.Idle,
    val notice: Notice? = null,
    val isLoading: Boolean = true,
) {
    val totalWordCount: Int
        get() = allWords.size

    val memorizedCount: Int
        get() = allWords.count { it.isMemorized }

    val allProgressFraction: Float
        get() = if (allWords.isEmpty()) 0f else memorizedCount.toFloat() / allWords.size

    fun summaryOf(deckId: Long): DeckSummary? = decks.firstOrNull { it.deck.id == deckId }

    fun wordsOf(deckId: Long): List<Word> = allWords.filter { it.deckId == deckId }

    fun wordsFor(deckId: Long?): List<Word> = if (deckId == null) allWords else wordsOf(deckId)
}
