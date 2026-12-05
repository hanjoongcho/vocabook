package me.blog.korn123.vocabook.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.blog.korn123.vocabook.VocabookApplication
import me.blog.korn123.vocabook.data.VocabookRepository
import me.blog.korn123.vocabook.domain.QuizEngine
import me.blog.korn123.vocabook.model.DeckSummary
import me.blog.korn123.vocabook.model.FlashcardSession
import me.blog.korn123.vocabook.model.Notice
import me.blog.korn123.vocabook.model.QuizSession
import me.blog.korn123.vocabook.model.QuizState
import me.blog.korn123.vocabook.model.Screen
import me.blog.korn123.vocabook.model.VocabookUiState
import me.blog.korn123.vocabook.model.Word
import kotlin.random.Random

class VocabookViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: VocabookRepository = (application as VocabookApplication).vocabookRepository,
    private val random: Random = Random.Default,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(VocabookUiState())
    val uiState: StateFlow<VocabookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.observeDecks(), repository.observeAllWords()) { decks, words ->
                val summaries =
                    decks.map { deck ->
                        val deckWords = words.filter { it.deckId == deck.id }
                        DeckSummary(
                            deck = deck,
                            wordCount = deckWords.size,
                            memorizedCount = deckWords.count { it.isMemorized },
                        )
                    }
                summaries to words
            }.collect { (summaries, words) ->
                _uiState.update { state ->
                    state.copy(
                        decks = summaries,
                        allWords = words,
                        isLoading = false,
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
        _uiState.update { it.copy(screen = Screen.Home, flashcard = null, quiz = QuizState.Idle) }
    }

    fun goBack() {
        _uiState.update { state ->
            val target =
                when (val screen = state.screen) {
                    Screen.Home -> Screen.Home
                    is Screen.DeckDetail -> Screen.Home
                    is Screen.Flashcard -> screen.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                    is Screen.Quiz -> screen.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home
                }
            state.copy(
                screen = target,
                flashcard = if (target is Screen.Flashcard) state.flashcard else null,
                quiz = if (target is Screen.Quiz) state.quiz else QuizState.Idle,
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
     * 지금 카드의 암기 상태를 저장하고 다음 카드로 넘어갑니다.
     * 마지막 카드였다면 원래 화면(단어장 또는 홈)으로 돌아가며 끝났다고 알려 줍니다.
     */
    fun markFlashcard(memorized: Boolean) {
        val session = _uiState.value.flashcard ?: return
        val word = session.current
        viewModelScope.launch { repository.setMemorized(word.id, memorized) }

        val updatedWords =
            session.words.map { candidate ->
                if (candidate.id == word.id) candidate.copy(isMemorized = memorized) else candidate
            }

        if (session.isLast) {
            _uiState.update { state ->
                state.copy(
                    screen = session.deckId?.let { Screen.DeckDetail(it) } ?: Screen.Home,
                    flashcard = null,
                    notice = Notice.FlashcardFinished,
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
                        ),
                )
            }
        }
    }

    // -------------------------------------------------------------------- 퀴즈

    fun startQuiz(deckId: Long?) {
        viewModelScope.launch {
            val words = repository.wordsFor(deckId)
            val state = _uiState.value
            val deckName = deckId?.let { state.summaryOf(it)?.deck?.name }
            when (val result = QuizEngine.buildQuiz(words, random = random)) {
                is QuizEngine.BuildResult.Ready ->
                    _uiState.update {
                        it.copy(
                            screen = Screen.Quiz(deckId),
                            flashcard = null,
                            quiz = QuizState.InProgress(QuizSession(deckId = deckId, deckName = deckName, questions = result.questions)),
                        )
                    }
                is QuizEngine.BuildResult.NotEnoughWords ->
                    _uiState.update {
                        it.copy(
                            screen = Screen.Quiz(deckId),
                            flashcard = null,
                            quiz = QuizState.NotEnoughWords(result.available),
                        )
                    }
            }
        }
    }

    fun selectQuizChoice(index: Int) {
        _uiState.update { state ->
            val current = state.quiz as? QuizState.InProgress ?: return@update state
            state.copy(quiz = QuizState.InProgress(QuizEngine.answer(current.session, index)))
        }
    }

    fun advanceQuiz() {
        _uiState.update { state ->
            val current = state.quiz as? QuizState.InProgress ?: return@update state
            if (current.session.isLast) {
                state.copy(quiz = QuizState.Finished(current.session))
            } else {
                state.copy(quiz = QuizState.InProgress(QuizEngine.advance(current.session)))
            }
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
