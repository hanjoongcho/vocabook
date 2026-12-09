package me.blog.korn123.vocabook.model

import java.time.LocalDate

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
 *
 * `nextReviewAt`부터 `lastReviewedAt`까지는 복습 주기(SRS) 일정입니다.
 * `nextReviewAt`은 복습 예정일의 자정(epoch millis)이고, `0`이면 바로 복습할 수 있는 단어입니다.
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
    val nextReviewAt: Long = 0L,
    val reviewIntervalDays: Int = 0,
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L,
) {
    /** 아직 한 번도 평가하지 않은 단어입니다(새 단어·마이그레이션된 기존 단어). */
    val isReviewNew: Boolean
        get() = reviewIntervalDays == 0 && lastReviewedAt == 0L
}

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

/**
 * 하루 학습량 요약입니다. `date`는 기기 시간대 기준 로컬 날짜입니다.
 * `study_logs` 테이블의 한 행과 같은 값이며, 화면에서는 최근 7일·30일 구간의 빈 날을
 * 0으로 채운 목록으로 그립니다.
 */
data class StudyLog(
    val date: LocalDate,
    val questionsAnswered: Int = 0,
    val questionsCorrect: Int = 0,
    val flashcardsViewed: Int = 0,
    val newlyMemorized: Int = 0,
) {
    /** 그날 그래프에 그릴 학습량(푼 문제 + 본 플래시카드)입니다. */
    val studyAmount: Int
        get() = questionsAnswered + flashcardsViewed

    /** 그날 퀴즈·플래시카드 기록이 하나라도 있는지 입니다. */
    val hasActivity: Boolean
        get() = studyAmount > 0
}

/**
 * 학습 통계 대시보드에 그릴 값 묶음입니다.
 *
 * `days`는 항상 `rangeDays`개이고 오래된 날부터 오늘까지 이어지며, 기록이 없는 날은 0으로 채워 둡니다.
 */
data class StudySummary(
    /** 그래프 구간(일)입니다. 7 또는 30입니다. */
    val rangeDays: Int = 7,
    val days: List<StudyLog> = emptyList(),
    val overallAnswered: Int = 0,
    val overallCorrect: Int = 0,
    /** 최근 7일 구간의 푼 문제 수·정답 수입니다. 그래프 구간이 7일이면 `overall`과 같습니다. */
    val recentAnswered: Int = 0,
    val recentCorrect: Int = 0,
    val streakDays: Int = 0,
    val totalStudyDays: Int = 0,
    /** 한 번이라도 학습 기록이 있었는지 입니다. `false`면 대시보드가 빈 상태를 보여 줍니다. */
    val hasStudyData: Boolean = false,
) {
    val overallAccuracyPercent: Int
        get() = percentOf(overallCorrect, overallAnswered)

    val recentAccuracyPercent: Int
        get() = percentOf(recentCorrect, recentAnswered)

    /** 그래프 막대 높이를 잡는 기준값입니다. */
    val maxDailyAmount: Int
        get() = days.maxOfOrNull { it.studyAmount } ?: 0

    private fun percentOf(
        part: Int,
        whole: Int,
    ): Int = if (whole <= 0) 0 else (part * 100 / whole).coerceIn(0, 100)
}

/** 다음에 열 화면입니다. */
sealed interface Screen {
    data object Home : Screen

    data class DeckDetail(val deckId: Long) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Flashcard(val deckId: Long?) : Screen

    /** `deckId`가 `null`이면 전체 단어장을 대상으로 합니다. */
    data class Quiz(val deckId: Long?) : Screen

    /** 예정 시각이 지난 단어로 시작하는 오늘의 복습입니다. */
    data object DailyReview : Screen

    /**
     * 오답 노트입니다. `deckId`가 `null`이면 모든 단어장의 오답을,
     * 값이 있으면 그 단어장 단어의 오답만 모아 보여 줍니다.
     */
    data class WrongNotes(val deckId: Long?) : Screen

    /** 학습 통계 대시보드입니다. 홈에서 엽니다. */
    data object Stats : Screen

    /** 플래시카드 한 판을 마친 뒤 보여 주는 완료 화면입니다. 끝난 판은 `uiState.flashcard`에 남아 있습니다. */
    data object FlashcardResult : Screen
}

/** 플래시카드 한 판의 진행 상태입니다. */
data class FlashcardSession(
    val deckId: Long?,
    /** `null`이면 전체 단어장을 대상으로 한 판입니다. */
    val deckName: String?,
    val words: List<Word>,
    val index: Int = 0,
    val showBack: Boolean = false,
    /** 오늘의 복습으로 시작한 판이면 `true`입니다. 끝나면 홈으로 돌아갑니다. */
    val reviewMode: Boolean = false,
    /** 이번 판에서 `외웠어요`로 새로 외운 카드 수입니다(이미 외운 카드는 빼고 셉니다). */
    val newlyMemorizedCount: Int = 0,
) {
    val current: Word
        get() = words[index]

    val isLast: Boolean
        get() = index == words.lastIndex
}

/**
 * 퀴즈에서 답을 입력하는 방식입니다.
 *
 * 사용자가 고른 값은 기기(`SharedPreferences`)에 저장해 다음 판에도 그대로 씁니다.
 */
enum class QuizInputMode(
    val storageValue: String,
) {
    /** 뜻을 보고 보기 4개 중 하나를 고릅니다. 보기를 만들려면 단어가 4개 이상 필요합니다. */
    MultipleChoice("multiple_choice"),

    /** 뜻(과 예문)을 보고 영단어 철자를 직접 입력합니다. 단어가 1개만 있어도 출제할 수 있습니다. */
    Spelling("spelling"),
    ;

    companion object {
        /** 저장된 선택이 없거나 알 수 없는 값일 때 쓰는 기본 방식입니다. */
        val DEFAULT: QuizInputMode = MultipleChoice

        /** `SharedPreferences`에 저장한 문자열을 읽습니다. 모르는 값은 [DEFAULT]로 돌려줍니다. */
        fun fromStored(value: String?): QuizInputMode = entries.firstOrNull { it.storageValue == value } ?: DEFAULT
    }
}

/**
 * 퀴즈 문제 한 개입니다.
 *
 * 4지선다 문제는 `choices` 안에서 `correctIndex`가 정답이고,
 * 스펠링 문제는 비어 있는 `choices` 대신 `meaning`·`example`을 문제로 보여 주고 `term`을 정답으로 채점합니다.
 */
data class QuizQuestion(
    val wordId: Long,
    val term: String,
    /** 스펠링 모드에서 문제로 보여 주는 뜻입니다. 4지선다에서는 정답 보기와 같은 값입니다. */
    val meaning: String = "",
    /** 스펠링 모드에서 뜻 아래에 보여 주는 예문입니다. 정답 단어는 가려 둡니다. */
    val example: String = "",
    /** 4지선다 보기입니다. 스펠링 문제에서는 비어 있습니다. */
    val choices: List<String> = emptyList(),
    val correctIndex: Int = -1,
)

/** 제출한 답의 채점 결과입니다. 힌트를 쓰고 맞힌 답은 점수에 들어가지 않도록 따로 표시합니다. */
enum class QuizAnswerOutcome {
    /** 힌트 없이 맞혔습니다. 점수에 들어갑니다. */
    Correct,

    /** 철자는 맞았지만 힌트를 썼습니다. 점수에 들어가지 않습니다. */
    HintedCorrect,

    /** 틀렸습니다. */
    Wrong,
}

/** 퀴즈 한 판의 진행 상태입니다. 4지선다와 스펠링이 같은 세션·결과 화면을 씁니다. */
data class QuizSession(
    val deckId: Long?,
    /** `null`이면 전체 단어장을 대상으로 한 판입니다. */
    val deckName: String?,
    val questions: List<QuizQuestion>,
    val inputMode: QuizInputMode = QuizInputMode.MultipleChoice,
    val index: Int = 0,
    val selectedIndex: Int? = null,
    /** 스펠링 모드에서 제출한 답입니다. 제출 전에는 `null`입니다. */
    val typedAnswer: String? = null,
    /** 지금 문제에서 힌트를 봤는지 여부입니다. 다음 문제로 넘어가면 `false`로 돌아갑니다. */
    val hinted: Boolean = false,
    /** 이번 판에서 힌트를 본 문제 수입니다. 결과 화면 안내에 씁니다. */
    val hintedCount: Int = 0,
    /** 힌트 없이 맞힌 문제 수입니다. 힌트를 쓰고 맞힌 문제는 들어가지 않습니다. */
    val correctCount: Int = 0,
) {
    val current: QuizQuestion
        get() = questions[index]

    val isAnswered: Boolean
        get() = selectedIndex != null || typedAnswer != null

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

    /** 출제에 필요한 단어가 모자랄 때 안내합니다. `inputMode`에 따라 필요한 개수가 다릅니다. */
    data class NotEnoughWords(
        val available: Int,
        val inputMode: QuizInputMode = QuizInputMode.MultipleChoice,
    ) : QuizState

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

    data class WrongNotesCleared(val count: Int) : Notice

    data object WrongAnswerReleased : Notice

    /** 학습자 프로필(이름·사진)을 저장했습니다. */
    data object ProfileSaved : Notice

    /** 고른 사진을 읽지 못해 사진은 그대로 두었습니다. */
    data object ProfilePhotoFailed : Notice

    data object DailyReviewEmpty : Notice
}

/** 앱 전체 화면이 참조하는 상태입니다. */
data class VocabookUiState(
    val screen: Screen = Screen.Home,
    val decks: List<DeckSummary> = emptyList(),
    val allWords: List<Word> = emptyList(),
    val flashcard: FlashcardSession? = null,
    /** 다음에 시작할 퀴즈의 답 입력 방식입니다. 기기에 저장한 값을 그대로 이어받습니다. */
    val quizInputMode: QuizInputMode = QuizInputMode.DEFAULT,
    val quiz: QuizState = QuizState.Idle,
    val wrongReview: WrongReviewState = WrongReviewState.Idle,
    /**
     * 학습자 프로필 이름입니다. 비어 있으면 아직 등록하지 않은 상태입니다.
     * 사진은 화면에서 그릴 수 있게 `VocabookViewModel.learnerPhoto`로 따로 넘깁니다.
     */
    val learnerName: String = "",
    /** 복습 대기 중인 오답을 누적 횟수가 많은 순서로 정리한 목록입니다. */
    val wrongNotes: List<WrongNote> = emptyList(),
    val notice: Notice? = null,
    val isLoading: Boolean = true,
    /** 오늘 날짜(기기 시간대)의 자정 시각입니다. `nextReviewAt`이 이 값 이하면 오늘 복습 대상입니다. */
    val reviewDueBefore: Long = 0L,
    /** 학습 통계 그래프가 보여 줄 구간(일)입니다. 7 또는 30입니다. */
    val statsRangeDays: Int = 7,
    /** 대시보드 계산에 쓰는 원본 일별 학습 기록입니다. 구간을 바꾸면 여기서 다시 계산합니다. */
    val studyLogs: List<StudyLog> = emptyList(),
    val stats: StudySummary = StudySummary(),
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

    /** 오늘 복습 대상 단어를 예정 시각이 이른 순서로 정리한 목록입니다. */
    val dueReviewWords: List<Word>
        get() =
            allWords
                .filter { it.nextReviewAt <= reviewDueBefore }
                .sortedWith(compareBy<Word> { it.nextReviewAt }.thenBy { it.id })

    /** 오늘 복습할 단어 수입니다. 홈의 오늘의 복습 카드에 씁니다. */
    val dueReviewCount: Int
        get() = dueReviewWords.size

    /** [word]가 오늘 복습 대상인지 확인합니다. */
    fun isDueToday(word: Word): Boolean = word.nextReviewAt <= reviewDueBefore

    /** 단어장(또는 전체) 범위의 복습 대기 오답 목록입니다. 정렬은 그대로 유지합니다. */
    fun wrongNotesFor(deckId: Long?): List<WrongNote> = if (deckId == null) wrongNotes else wrongNotes.filter { it.word.deckId == deckId }
}
