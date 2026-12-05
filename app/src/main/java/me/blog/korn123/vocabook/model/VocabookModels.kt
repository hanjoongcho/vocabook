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

/**
 * 오답 노트에 쌓인 단어 한 개의 기록입니다.
 *
 * 같은 단어를 여러 번 틀려도 행은 하나이고 `wrongCount`만 올라갑니다.
 * `isActive`가 `false`가 되면 복습을 마쳤거나 사용자가 해제한 상태이며,
 * `wrongCount`·`lastWrongAt` 이력은 그대로 남습니다.
 */
data class WrongAnswer(
    val wordId: Long,
    val wrongCount: Int,
    val isActive: Boolean,
    /** 마지막에 사용자가 고른 보기입니다. 플래시카드 ‘다시 볼래요’는 빈 문자열입니다. */
    val lastWrongAnswer: String,
    val lastWrongAt: Long,
    val updatedAt: Long,
)

/** 오답 노트 화면에 보여 줄 한 줄입니다. 삭제된 단어의 기록은 단어와 함께 사라집니다. */
data class WrongNote(
    val word: Word,
    val wrongAnswer: WrongAnswer,
)

/** 다음에 열 화면입니다. */
sealed interface Screen {
    data object Home : Screen

    data class DeckDetail(val deckId: Long) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Flashcard(val deckId: Long?) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Quiz(val deckId: Long?) : Screen

    /**
     * 오답 노트입니다. `deckId`가 `null`이면 모든 단어장의 오답을,
     * 값이 있으면 그 단어장 단어의 오답만 모아 보여 줍니다.
     */
    data class WrongNotes(val deckId: Long?) : Screen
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

/** 오답 노트에서 시작하는 집중 복습의 상태입니다. */
sealed interface WrongReviewState {
    data object Idle : WrongReviewState

    /** 4지선다 보기를 만들 전체 단어가 4개보다 적을 때 안내합니다. */
    data class NotEnoughWords(val available: Int) : WrongReviewState

    data class InProgress(val session: QuizSession) : WrongReviewState

    data class Finished(val session: QuizSession) : WrongReviewState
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

    data object WrongAnswerReleased : Notice

    data class WrongNotesCleared(val count: Int) : Notice
}

/** 앱 전체 화면이 참조하는 상태입니다. */
data class VocabookUiState(
    val screen: Screen = Screen.Home,
    val decks: List<DeckSummary> = emptyList(),
    val allWords: List<Word> = emptyList(),
    val flashcard: FlashcardSession? = null,
    val quiz: QuizState = QuizState.Idle,
    val wrongReview: WrongReviewState = WrongReviewState.Idle,
    /** 복습 대기 중인 오답을 누적 횟수가 많은 순서로 정리한 목록입니다. */
    val wrongNotes: List<WrongNote> = emptyList(),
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

    /** 복습 대기 중인 오답 수입니다. */
    val activeWrongCount: Int
        get() = wrongNotes.size

    /** 단어장(또는 전체) 범위의 복습 대기 오답 목록입니다. 정렬은 그대로 유지합니다. */
    fun wrongNotesFor(deckId: Long?): List<WrongNote> = if (deckId == null) wrongNotes else wrongNotes.filter { it.word.deckId == deckId }
}
