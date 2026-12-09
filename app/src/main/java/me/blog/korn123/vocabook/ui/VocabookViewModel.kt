package me.blog.korn123.vocabook.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.blog.korn123.vocabook.VocabookApplication
import me.blog.korn123.vocabook.data.LearnerProfile
import me.blog.korn123.vocabook.data.LearnerProfileStore
import me.blog.korn123.vocabook.data.QuizInputModeStore
import me.blog.korn123.vocabook.data.StudyStatsRepository
import me.blog.korn123.vocabook.data.VocabookRepository
import me.blog.korn123.vocabook.domain.QuizEngine
import me.blog.korn123.vocabook.domain.ReviewResult
import me.blog.korn123.vocabook.domain.ReviewScheduler
import me.blog.korn123.vocabook.domain.StudyStats
import me.blog.korn123.vocabook.domain.WrongAnswerRules
import me.blog.korn123.vocabook.model.Deck
import me.blog.korn123.vocabook.model.DeckSummary
import me.blog.korn123.vocabook.model.FlashcardSession
import me.blog.korn123.vocabook.model.Notice
import me.blog.korn123.vocabook.model.QuizAnswerOutcome
import me.blog.korn123.vocabook.model.QuizInputMode
import me.blog.korn123.vocabook.model.QuizSession
import me.blog.korn123.vocabook.model.QuizState
import me.blog.korn123.vocabook.model.Screen
import me.blog.korn123.vocabook.model.StudyLog
import me.blog.korn123.vocabook.model.VocabookUiState
import me.blog.korn123.vocabook.model.Word
import me.blog.korn123.vocabook.model.WrongAnswer
import me.blog.korn123.vocabook.model.WrongNote
import me.blog.korn123.vocabook.model.WrongReviewState
import java.time.ZoneId
import kotlin.random.Random

/** 학습자 프로필 저장 흐름을 Logcat에서 한 태그로 모아 보기 위한 태그입니다. */
private const val TAG = "VocabookProfile"

class VocabookViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: VocabookRepository = (application as VocabookApplication).vocabookRepository,
    private val quizInputModeStore: QuizInputModeStore = (application as VocabookApplication).quizInputModeStore,
    private val studyStatsRepository: StudyStatsRepository = (application as VocabookApplication).studyStatsRepository,
    private val learnerProfileStore: LearnerProfileStore = (application as VocabookApplication).learnerProfileStore,
    private val random: Random = Random.Default,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(
        VocabookUiState(
            quizInputMode = quizInputModeStore.load(),
            // 이름은 화면을 그리는 첫 순간부터 있어야 해서 생성 시점에 바로 읽습니다(SharedPreferences 문자열 한 개).
            learnerName = learnerProfileStore.load().name,
        ),
    )
    val uiState: StateFlow<VocabookUiState> = _uiState.asStateFlow()

    private val _learnerPhoto = MutableStateFlow<ImageBitmap?>(null)

    /** 홈·결과 화면의 둥근 아바타에 그릴 학습자 사진입니다. 사진을 등록하지 않았으면 `null`입니다. */
    val learnerPhoto: StateFlow<ImageBitmap?> = _learnerPhoto.asStateFlow()

    init {
        // 사진은 파일에서 읽어 디코드하므로 화면을 그리지 않고 백그라운드에서 한 번만 읽습니다.
        viewModelScope.launch {
            val path = learnerProfileStore.load().photoPath ?: return@launch
            val photo = withContext(Dispatchers.IO) { learnerProfileStore.loadPhotoBitmap(path) }?.asImageBitmap()
            _learnerPhoto.value = photo
        }

        viewModelScope.launch {
            combine(
                repository.observeDecks(),
                repository.observeAllWords(),
                repository.observeWrongAnswers(),
                studyStatsRepository.observeLogs(),
            ) { decks, words, wrongAnswers, studyLogs ->
                StudyData(decks = decks, words = words, wrongAnswers = wrongAnswers, studyLogs = studyLogs)
            }
                .collect { data ->
                    val summaries =
                        data.decks.map { deck ->
                            val deckWords = data.words.filter { it.deckId == deck.id }
                            DeckSummary(
                                deck = deck,
                                wordCount = deckWords.size,
                                memorizedCount = deckWords.count { it.isMemorized },
                            )
                        }
                    val wordsById = data.words.associateBy { it.id }
                    val wrongNotes =
                        WrongAnswerRules
                            .order(data.wrongAnswers)
                            .filter { it.isActive }
                            .mapNotNull { answer -> wordsById[answer.wordId]?.let { WrongNote(word = it, wrongAnswer = answer) } }
                    val now = clock()
                    _uiState.update { state ->
                        state.copy(
                            decks = summaries,
                            allWords = data.words,
                            wrongNotes = wrongNotes,
                            studyLogs = data.studyLogs,
                            stats = StudyStats.build(data.studyLogs, now, zoneId, state.statsRangeDays),
                            isLoading = false,
                            reviewDueBefore = ReviewScheduler.startOfDay(now, zoneId),
                            screen = state.screen.withoutDeletedDeck(summaries),
                        )
                    }
                }
        }
    }

    // ---------------------------------------------------------------- 화면 이동

    fun openDeck(deckId: Long) {
        _uiState.update { it.copy(screen = Screen.DeckDetail(deckId)) }
    }

    fun goHome() {
        _uiState.update {
            it.copy(
                screen = Screen.Home,
                flashcard = null,
                quiz = QuizState.Idle,
                wrongReview = WrongReviewState.Idle,
            )
        }
    }

    /** 학습 통계 대시보드를 엽니다. */
    fun openStats() {
        _uiState.update { state ->
            state.copy(
                screen = Screen.Stats,
                flashcard = null,
                quiz = QuizState.Idle,
                wrongReview = WrongReviewState.Idle,
            )
        }
    }

    /** 대시보드 그래프 구간을 7일 / 30일로 바꿉니다. 원본 기록에서 바로 다시 계산합니다. */
    fun setStatsRange(days: Int) {
        if (days !in StudyStats.RANGE_OPTIONS) {
            return
        }
        _uiState.update { state ->
            if (state.statsRangeDays == days) {
                state
            } else {
                state.copy(
                    statsRangeDays = days,
                    stats = StudyStats.build(state.studyLogs, clock(), zoneId, days),
                )
            }
        }
    }

    /** `deckId`가 `null`이면 모든 단어장의 오답을 모은 오답 노트를 엽니다. */
    fun openWrongNotes(deckId: Long?) {
        _uiState.update { state ->
            state.copy(
                screen = Screen.WrongNotes(deckId),
                flashcard = null,
                quiz = QuizState.Idle,
                wrongReview = WrongReviewState.Idle,
            )
        }
    }

    fun goBack() {
        _uiState.update { state ->
            val screen = state.screen
            // 복습 중에는 뒤로 가기가 오답 노트 목록으로 돌아옵니다.
            if (screen is Screen.WrongNotes && state.wrongReview !is WrongReviewState.Idle) {
                return@update state.copy(wrongReview = WrongReviewState.Idle)
            }
            val target =
                when (screen) {
                    Screen.Home -> Screen.Home
                    is Screen.DeckDetail -> Screen.Home
                    is Screen.Flashcard -> screen.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                    is Screen.Quiz -> screen.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                    is Screen.WrongNotes -> screen.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                    Screen.DailyReview -> Screen.Home
                    Screen.Stats -> Screen.Home
                    Screen.FlashcardResult -> state.flashcard?.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                }
            state.copy(
                screen = target,
                flashcard = if (target is Screen.Flashcard) state.flashcard else null,
                quiz = if (target is Screen.Quiz) state.quiz else QuizState.Idle,
                wrongReview = WrongReviewState.Idle,
            )
        }
    }

    // ------------------------------------------------------------------ 단어장

    fun createDeck(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return
        }
        viewModelScope.launch {
            repository.createDeck(trimmed)
            _uiState.update { it.copy(notice = Notice.DeckCreated(trimmed)) }
        }
    }

    fun renameDeck(
        deckId: Long,
        name: String,
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return
        }
        viewModelScope.launch {
            repository.renameDeck(deckId, trimmed)
            _uiState.update { it.copy(notice = Notice.DeckRenamed(trimmed)) }
        }
    }

    fun deleteDeck(deckId: Long) {
        viewModelScope.launch {
            repository.deleteDeck(deckId)
            _uiState.update { state ->
                state.copy(
                    screen = if (state.screen is Screen.DeckDetail) Screen.Home else state.screen,
                    flashcard = null,
                    quiz = QuizState.Idle,
                    wrongReview = WrongReviewState.Idle,
                    notice = Notice.DeckDeleted,
                )
            }
        }
    }

    // -------------------------------------------------------------------- 단어

    fun saveWord(
        deckId: Long,
        wordId: Long?,
        term: String,
        meaning: String,
        example: String,
        memo: String,
    ) {
        val trimmedTerm = term.trim()
        if (trimmedTerm.isEmpty() || meaning.isBlank()) {
            _uiState.update { it.copy(notice = Notice.InvalidWord) }
            return
        }
        viewModelScope.launch {
            val saved =
                if (wordId == null) {
                    repository.addWord(deckId, trimmedTerm, meaning, example, memo) != null
                } else {
                    repository.updateWord(wordId, trimmedTerm, meaning, example, memo)
                }
            _uiState.update {
                it.copy(notice = if (saved) Notice.WordSaved(trimmedTerm) else Notice.DuplicateWord(trimmedTerm))
            }
        }
    }

    fun deleteWord(wordId: Long) {
        viewModelScope.launch { repository.deleteWord(wordId) }
    }

    fun toggleMemorized(word: Word) {
        viewModelScope.launch { repository.setMemorized(word.id, !word.isMemorized) }
    }

    // --------------------------------------------------------------- 플래시카드

    fun startFlashcard(deckId: Long?) {
        viewModelScope.launch {
            val words = repository.wordsFor(deckId).shuffled(random)
            if (words.isEmpty()) {
                _uiState.update { it.copy(notice = Notice.DeckIsEmpty) }
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    screen = Screen.Flashcard(deckId),
                    flashcard =
                        FlashcardSession(
                            deckId = deckId,
                            deckName = deckId?.let { state.summaryOf(it)?.deck?.name },
                            words = words,
                        ),
                    quiz = QuizState.Idle,
                )
            }
        }
    }

    fun flipCard() {
        _uiState.update { state ->
            val session = state.flashcard ?: return@update state
            state.copy(flashcard = session.copy(showBack = !session.showBack))
        }
    }

    /**
     * 홈의 `오늘의 복습`을 시작합니다. 오늘 자정까지 예정일이 지난 단어를 예정 순서대로 플래시카드로 냅니다.
     */
    fun startDailyReview() {
        viewModelScope.launch {
            val todayStart = ReviewScheduler.startOfDay(clock(), zoneId)
            val due = repository.dueWords(todayStart)
            if (due.isEmpty()) {
                _uiState.update { it.copy(reviewDueBefore = todayStart, notice = Notice.DailyReviewEmpty) }
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    screen = Screen.DailyReview,
                    flashcard =
                        FlashcardSession(
                            deckId = null,
                            deckName = null,
                            words = due,
                            reviewMode = true,
                        ),
                    quiz = QuizState.Idle,
                    wrongReview = WrongReviewState.Idle,
                    reviewDueBefore = todayStart,
                )
            }
        }
    }

    /** 기기 날짜가 바뀌었을 때 오늘의 복습 기준일을 다시 잡습니다. */
    fun refreshReviewWindow() {
        val todayStart = ReviewScheduler.startOfDay(clock(), zoneId)
        if (_uiState.value.reviewDueBefore == todayStart) {
            return
        }
        _uiState.update { it.copy(reviewDueBefore = todayStart) }
    }

    /**
     * 지금 카드의 암기 상태를 저장하고 다음 카드로 넘어갑니다.
     * 마지막 카드였다면 원래 화면(단어장 또는 홈)으로 돌아가며 끝났다고 알려 줍니다.
     * `다시 볼래요`로 표시한 단어는 오답 노트에도 함께 넣습니다.
     * 두 답 모두 복습 주기(SRS) 일정을 갱신합니다.
     */
    fun markFlashcard(memorized: Boolean) {
        val session = _uiState.value.flashcard ?: return
        val word = session.current
        viewModelScope.launch {
            repository.setMemorized(word.id, memorized)
            if (!memorized) {
                repository.recordWrongAnswer(word.id, chosenAnswer = "")
            }
            repository.recordReview(
                word.id,
                if (memorized) ReviewResult.Remembered else ReviewResult.Forgot,
            )
        }

        val updatedWords =
            session.words.map { candidate ->
                if (candidate.id == word.id) candidate.copy(isMemorized = memorized) else candidate
            }
        val newlyMemorizedCount = session.newlyMemorizedCount + if (memorized && !word.isMemorized) 1 else 0

        if (session.isLast) {
            // 판을 마쳤으니 그날 학습 기록에 "본 카드 수"와 "새로 외운 수"를 더합니다.
            viewModelScope.launch {
                studyStatsRepository.recordFlashcardSession(
                    viewed = session.words.size,
                    newlyMemorized = newlyMemorizedCount,
                )
            }
            // 끝난 판을 그대로 두고 완료 화면에서 학습자 이름으로 한마디 보여 줍니다.
            val finished =
                session.copy(
                    words = updatedWords,
                    showBack = false,
                    newlyMemorizedCount = newlyMemorizedCount,
                )
            _uiState.update { state ->
                state.copy(
                    screen = Screen.FlashcardResult,
                    flashcard = finished,
                    notice = null,
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    flashcard =
                        session.copy(
                            words = updatedWords,
                            index = session.index + 1,
                            showBack = false,
                            newlyMemorizedCount = newlyMemorizedCount,
                        ),
                )
            }
        }
    }

    // -------------------------------------------------------------------- 퀴즈

    /**
     * 다음 퀴즈의 답 입력 방식을 바꾸고 기기에 저장합니다. 다음 판에도 그 선택이 유지됩니다.
     */
    fun setQuizInputMode(mode: QuizInputMode) {
        if (_uiState.value.quizInputMode == mode) {
            return
        }
        quizInputModeStore.save(mode)
        _uiState.update { it.copy(quizInputMode = mode) }
    }

    fun startQuiz(deckId: Long?) {
        viewModelScope.launch {
            val words = repository.wordsFor(deckId)
            val state = _uiState.value
            val mode = state.quizInputMode
            val deckName = deckId?.let { state.summaryOf(it)?.deck?.name }
            val result =
                when (mode) {
                    QuizInputMode.MultipleChoice -> QuizEngine.buildQuiz(words, random = random)
                    QuizInputMode.Spelling -> QuizEngine.buildSpellingQuiz(words, random = random)
                }
            when (result) {
                is QuizEngine.BuildResult.Ready ->
                    _uiState.update {
                        it.copy(
                            screen = Screen.Quiz(deckId),
                            flashcard = null,
                            quiz =
                                QuizState.InProgress(
                                    QuizSession(
                                        deckId = deckId,
                                        deckName = deckName,
                                        questions = result.questions,
                                        inputMode = mode,
                                    ),
                                ),
                        )
                    }
                is QuizEngine.BuildResult.NotEnoughWords ->
                    _uiState.update {
                        it.copy(
                            screen = Screen.Quiz(deckId),
                            flashcard = null,
                            quiz = QuizState.NotEnoughWords(available = result.available, inputMode = mode),
                        )
                    }
            }
        }
    }

    fun selectQuizChoice(index: Int) {
        val snapshot = _uiState.value
        val current = snapshot.quiz as? QuizState.InProgress ?: return
        val session = current.session
        if (session.inputMode != QuizInputMode.MultipleChoice || session.isAnswered) {
            return
        }
        val question = session.current
        val answered = QuizEngine.answer(session, index)
        if (answered == session) {
            return
        }
        _uiState.update { it.copy(quiz = QuizState.InProgress(answered)) }
        val correct = QuizEngine.isCorrect(question, index)
        viewModelScope.launch {
            if (!correct) {
                val chosen = question.choices.getOrNull(index).orEmpty()
                repository.recordWrongAnswer(question.wordId, chosen)
            }
            repository.recordReview(
                question.wordId,
                if (correct) ReviewResult.Remembered else ReviewResult.Forgot,
            )
        }
    }

    /**
     * 스펠링 문제에 답을 제출합니다. 틀리면 오답 노트에 기록하고,
     * 힌트를 쓰고 맞힌 답은 점수에 넣지 않으며 오답으로도 보지 않습니다.
     * 숙련도는 정답만 올리고, 힌트를 쓰고 맞힌 답은 내일 다시 내도록 일정만 잡습니다.
     */
    fun submitQuizSpelling(input: String) {
        val snapshot = _uiState.value
        val current = snapshot.quiz as? QuizState.InProgress ?: return
        val session = current.session
        if (session.inputMode != QuizInputMode.Spelling || session.isAnswered) {
            return
        }
        val answered = QuizEngine.submitSpelling(session, input)
        if (answered == session) {
            return
        }
        _uiState.update { it.copy(quiz = QuizState.InProgress(answered)) }
        val question = session.current
        val outcome = QuizEngine.outcome(answered, question) ?: return
        val result =
            when (outcome) {
                QuizAnswerOutcome.Correct -> ReviewResult.Remembered
                QuizAnswerOutcome.HintedCorrect -> ReviewResult.Hinted
                QuizAnswerOutcome.Wrong -> ReviewResult.Forgot
            }
        viewModelScope.launch {
            if (outcome == QuizAnswerOutcome.Wrong) {
                repository.recordWrongAnswer(question.wordId, input.trim())
            }
            repository.recordReview(question.wordId, result)
        }
    }

    /** 지금 스펠링 문제의 힌트(첫 글자와 글자 수)를 보여 줍니다. */
    fun useQuizHint() {
        _uiState.update { state ->
            val current = state.quiz as? QuizState.InProgress ?: return@update state
            val hinted = QuizEngine.useHint(current.session)
            if (hinted == current.session) state else state.copy(quiz = QuizState.InProgress(hinted))
        }
    }

    fun advanceQuiz() {
        val current = _uiState.value.quiz as? QuizState.InProgress ?: return
        val session = current.session
        val isFinished = session.isLast
        if (isFinished) {
            // 한 판을 마쳤으니 그날 학습 기록에 푼 문제 수와 정답 수를 더합니다.
            viewModelScope.launch {
                studyStatsRepository.recordQuizSession(answered = session.total, correct = session.correctCount)
            }
        }
        _uiState.update { state ->
            state.copy(
                quiz =
                    if (isFinished) {
                        QuizState.Finished(session)
                    } else {
                        QuizState.InProgress(QuizEngine.advance(session))
                    },
            )
        }
    }

    fun retryQuiz() {
        val deckId =
            when (val quiz = _uiState.value.quiz) {
                is QuizState.InProgress -> quiz.session.deckId
                is QuizState.Finished -> quiz.session.deckId
                else -> (_uiState.value.screen as? Screen.Quiz)?.deckId
            }
        startQuiz(deckId)
    }

    // ------------------------------------------------------------------ 오답 노트

    /** 오답 노트에서 활성 오답만 모아 집중 복습을 시작합니다. */
    fun startWrongReview() {
        val state = _uiState.value
        val screen = state.screen as? Screen.WrongNotes ?: return
        val targets = WrongAnswerRules.reviewWords(state.wrongNotesFor(screen.deckId).map { it.wrongAnswer }, state.allWords)
        val deckName = screen.deckId?.let { state.summaryOf(it)?.deck?.name }
        when (val result = QuizEngine.buildQuiz(targets, choicePool = state.allWords, random = random)) {
            is QuizEngine.BuildResult.Ready ->
                _uiState.update {
                    it.copy(
                        wrongReview =
                            WrongReviewState.InProgress(
                                QuizSession(deckId = screen.deckId, deckName = deckName, questions = result.questions),
                            ),
                    )
                }
            is QuizEngine.BuildResult.NotEnoughWords ->
                _uiState.update { it.copy(wrongReview = WrongReviewState.NotEnoughWords(result.available)) }
        }
    }

    /** 집중 복습에서 답을 골랐습니다. 맞히면 오답 노트에서 해제하고, 틀리면 누적합니다. 복습 일정도 같이 갱신합니다. */
    fun selectWrongReviewChoice(index: Int) {
        val snapshot = _uiState.value
        val current = snapshot.wrongReview as? WrongReviewState.InProgress ?: return
        val session = current.session
        if (session.isAnswered) {
            return
        }
        val question = session.current
        val answered = QuizEngine.answer(session, index)
        if (answered == session) {
            return
        }
        _uiState.update { it.copy(wrongReview = WrongReviewState.InProgress(answered)) }
        val correct = QuizEngine.isCorrect(question, index)
        val chosen = question.choices.getOrNull(index).orEmpty()
        viewModelScope.launch {
            if (correct) {
                repository.releaseWrongAnswer(question.wordId)
            } else {
                repository.recordWrongAnswer(question.wordId, chosen)
            }
            repository.recordReview(
                question.wordId,
                if (correct) ReviewResult.Remembered else ReviewResult.Forgot,
            )
        }
    }

    fun advanceWrongReview() {
        val current = _uiState.value.wrongReview as? WrongReviewState.InProgress ?: return
        val session = current.session
        val isFinished = session.isLast
        if (isFinished) {
            viewModelScope.launch {
                studyStatsRepository.recordQuizSession(answered = session.total, correct = session.correctCount)
            }
        }
        _uiState.update { state ->
            state.copy(
                wrongReview =
                    if (isFinished) {
                        WrongReviewState.Finished(session)
                    } else {
                        WrongReviewState.InProgress(QuizEngine.advance(session))
                    },
            )
        }
    }

    /** 복습을 마친 단어를 오답 노트에서 해제합니다. 누적 횟수는 이력으로 남습니다. */
    fun releaseWrongAnswer(wordId: Long) {
        viewModelScope.launch {
            repository.releaseWrongAnswer(wordId)
            _uiState.update { it.copy(notice = Notice.WrongAnswerReleased) }
        }
    }

    /** 오답 노트를 비웁니다. `deckId`가 `null`이면 모든 단어장이 대상입니다. */
    fun clearWrongAnswers(deckId: Long?) {
        viewModelScope.launch {
            val cleared = repository.clearWrongAnswers(deckId)
            _uiState.update { it.copy(notice = if (cleared > 0) Notice.WrongNotesCleared(cleared) else null) }
        }
    }

    // --------------------------------------------------------------- 학습자 프로필

    /**
     * 학습자 프로필(이름·사진)을 저장합니다.
     *
     * [pickedPhoto]가 있으면 그 사진을 앱 내부 저장소로 복사해 쓰고, [removePhoto]이면 저장된 사진을 지웁니다.
     * 이름은 앞뒤 공백을 지워 저장하고, 사진 파일을 읽지 못하면 이름만 저장하고 실패를 알립니다.
     */
    fun saveLearnerProfile(
        name: String,
        pickedPhoto: Uri?,
        removePhoto: Boolean,
    ) {
        Log.d(TAG, "saveLearnerProfile: nameLen=${name.length}, pickedPhoto=$pickedPhoto, removePhoto=$removePhoto")
        viewModelScope.launch {
            val saved =
                withContext(Dispatchers.IO) {
                    if (removePhoto) {
                        learnerProfileStore.clearPhoto()
                    }
                    val photoSaved = pickedPhoto == null || learnerProfileStore.savePhoto(pickedPhoto) != null
                    ProfileSaveResult(profile = learnerProfileStore.saveName(name), photoSaved = photoSaved)
                }
            val bitmap =
                saved.profile.photoPath?.let { path ->
                    withContext(Dispatchers.IO) { learnerProfileStore.loadPhotoBitmap(path) }
                }
            Log.d(
                TAG,
                "saveLearnerProfile: 저장 결과 photoSaved=${saved.photoSaved}, " +
                    "photoPath=${saved.profile.photoPath}, loadedBitmap=${bitmap != null}, " +
                    "nameLen=${saved.profile.name.length}",
            )
            if (!saved.photoSaved) {
                Log.w(TAG, "saveLearnerProfile: 사진을 저장하지 못했습니다 pickedPhoto=$pickedPhoto")
            }
            _learnerPhoto.value = bitmap?.asImageBitmap()
            _uiState.update {
                it.copy(
                    learnerName = saved.profile.name,
                    notice = if (saved.photoSaved) Notice.ProfileSaved else Notice.ProfilePhotoFailed,
                )
            }
        }
    }

    // --------------------------------------------------------------- CSV 파일

    fun importCsv(
        deckId: Long,
        csvText: String,
    ) {
        viewModelScope.launch {
            val summary = runCatching { repository.importCsv(deckId, csvText) }.getOrNull()
            _uiState.update {
                it.copy(
                    notice =
                        if (summary == null) {
                            Notice.ImportFailed
                        } else {
                            Notice.Imported(imported = summary.imported, skipped = summary.skipped)
                        },
                )
            }
        }
    }

    /** 내보내기 파일을 쓰기 전에 ViewModel에서 CSV 문자열을 준비합니다. */
    suspend fun buildCsv(deckId: Long?): String =
        if (deckId == null) repository.exportAllCsv() else repository.exportCsv(deckId)

    fun notifyExported() {
        _uiState.update { it.copy(notice = Notice.Exported) }
    }

    fun notifyExportFailed() {
        _uiState.update { it.copy(notice = Notice.ExportFailed) }
    }

    fun notifyImportFailed() {
        _uiState.update { it.copy(notice = Notice.ImportFailed) }
    }

    fun consumeNotice() {
        _uiState.update { it.copy(notice = null) }
    }
}

/** 지워진 단어장의 상세 화면에 남아 있으면 홈으로 돌려보냅니다. */
private fun Screen.withoutDeletedDeck(decks: List<DeckSummary>): Screen =
    if (this is Screen.DeckDetail && decks.none { it.deck.id == deckId }) Screen.Home else this

/** 프로필 저장 결과입니다. 사진을 고쳐 넣지 못했는지까지 같이 돌려줍니다. */
private data class ProfileSaveResult(
    val profile: LearnerProfile,
    val photoSaved: Boolean,
)

/** 단어장·단어·오답·학습 기록을 한 번에 받아 상태를 만드는 데 쓰는 묶음입니다. */
private data class StudyData(
    val decks: List<Deck>,
    val words: List<Word>,
    val wrongAnswers: List<WrongAnswer>,
    val studyLogs: List<StudyLog>,
)
