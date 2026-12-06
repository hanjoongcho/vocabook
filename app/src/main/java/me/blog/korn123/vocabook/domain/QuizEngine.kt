package me.blog.korn123.vocabook.domain

import me.blog.korn123.vocabook.model.QuizAnswerOutcome
import me.blog.korn123.vocabook.model.QuizInputMode
import me.blog.korn123.vocabook.model.QuizQuestion
import me.blog.korn123.vocabook.model.QuizSession
import me.blog.korn123.vocabook.model.Word
import kotlin.random.Random

/**
 * 4지선다·스펠링 퀴즈를 만들고 채점하는 순수 Kotlin 엔진입니다.
 *
 * - 4지선다는 같은 뜻을 가진 단어가 섞여도 보기가 겹치지 않도록 뜻 기준으로 중복을 제거합니다.
 * - 4지선다 보기를 만들려면 서로 다른 단어 4개와 서로 다른 뜻 4개가 필요합니다.
 * - 스펠링은 뜻이 있는 단어가 1개만 있어도 출제할 수 있고, 채점 규칙은 [SpellingRules]에 있습니다.
 */
object QuizEngine {
    /** 4지선다 보기를 만들 수 있는 최소 단어 수입니다. */
    const val MIN_WORDS: Int = 4

    /** 스펠링 퀴즈를 출제할 수 있는 최소 단어 수입니다. */
    const val MIN_SPELLING_WORDS: Int = 1

    /** 한 판에 내는 최대 문제 수입니다. */
    const val MAX_QUESTIONS: Int = 10

    /** 퀴즈 생성 결과입니다. */
    sealed interface BuildResult {
        data class Ready(val questions: List<QuizQuestion>) : BuildResult

        data class NotEnoughWords(val available: Int) : BuildResult
    }

    /**
     * [words]에서 중복 단어·중복 뜻을 정리한 뒤 최대 [maxQuestions]문제를 만듭니다.
     * 보기는 [words] 안에서 채웁니다. 같은 `random` 시드를 주면 항상 같은 결과가 나옵니다.
     */
    fun buildQuiz(
        words: List<Word>,
        maxQuestions: Int = MAX_QUESTIONS,
        random: Random = Random.Default,
    ): BuildResult = buildQuiz(words, choicePool = words, maxQuestions = maxQuestions, random = random)

    /**
     * 문제로 낼 단어와 보기를 채울 단어 풀을 따로 받습니다.
     * 오답 노트의 집중 복습처럼 문제는 오답 단어에서만 내되 보기는 전체 단어에서 채울 때 씁니다.
     */
    fun buildQuiz(
        questionWords: List<Word>,
        choicePool: List<Word>,
        maxQuestions: Int = MAX_QUESTIONS,
        random: Random = Random.Default,
    ): BuildResult {
        val uniqueWords =
            questionWords
                .filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
                .distinctBy { it.term.trim().lowercase() }
        val pool =
            choicePool
                .filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
                .distinctBy { it.term.trim().lowercase() }

        if (pool.size < MIN_WORDS) {
            return BuildResult.NotEnoughWords(available = pool.size)
        }
        if (uniqueWords.isEmpty()) {
            return BuildResult.NotEnoughWords(available = pool.size)
        }

        val questionWordsInOrder = uniqueWords.shuffled(random).take(maxQuestions.coerceAtLeast(1))
        val questions =
            questionWordsInOrder.mapNotNull { word ->
                val answer = word.meaning.trim()
                val distractors =
                    pool
                        .asSequence()
                        .filter { it.id != word.id }
                        .map { it.meaning.trim() }
                        .filter { it.isNotEmpty() && !it.equals(answer, ignoreCase = true) }
                        .distinctBy { it.lowercase() }
                        .shuffled(random)
                        .take(3)
                        .toList()

                if (distractors.size < 3) {
                    return@mapNotNull null
                }

                val choices = (distractors + answer).shuffled(random)
                QuizQuestion(
                    wordId = word.id,
                    term = word.term.trim(),
                    meaning = answer,
                    example = word.example.trim(),
                    choices = choices,
                    correctIndex = choices.indexOf(answer),
                )
            }

        return if (questions.isEmpty()) {
            BuildResult.NotEnoughWords(available = pool.size)
        } else {
            BuildResult.Ready(questions)
        }
    }

    /**
     * 스펠링 퀴즈를 만듭니다. 문제마다 뜻과 예문(정답 단어는 [SpellingRules.MASK]로 가림)을 담고,
     * 정답 철자는 [QuizQuestion.term]으로 돌려줍니다. 보기([QuizQuestion.choices])는 비어 있습니다.
     *
     * 뜻이 비어 있으면 문제로 보여 줄 것이 없으므로 제외합니다. 같은 철자의 단어는 한 번만 냅니다.
     */
    fun buildSpellingQuiz(
        words: List<Word>,
        maxQuestions: Int = MAX_QUESTIONS,
        random: Random = Random.Default,
    ): BuildResult {
        val uniqueWords =
            words
                .filter { it.term.isNotBlank() && it.meaning.isNotBlank() }
                .distinctBy { it.term.trim().lowercase() }

        if (uniqueWords.size < MIN_SPELLING_WORDS) {
            return BuildResult.NotEnoughWords(available = uniqueWords.size)
        }

        val questions =
            uniqueWords.shuffled(random).take(maxQuestions.coerceAtLeast(1)).map { word ->
                QuizQuestion(
                    wordId = word.id,
                    term = word.term.trim(),
                    meaning = word.meaning.trim(),
                    example = SpellingRules.maskTermInExample(word.example, word.term),
                )
            }
        return BuildResult.Ready(questions)
    }

    /** [input]의 철자가 [question]의 정답과 같은지 확인합니다. 대소문자·공백 규칙은 [SpellingRules]를 따릅니다. */
    fun isSpellingCorrect(
        question: QuizQuestion,
        input: String,
    ): Boolean = SpellingRules.isCorrect(input, question.term)

    /**
     * 스펠링 문제에서 힌트를 보여 줍니다. 답을 제출한 뒤에는 아무것도 바꾸지 않습니다.
     * 힌트를 본 문제는 [QuizSession.hinted]가 `true`가 되어 정답으로 인정되지 않습니다.
     */
    fun useHint(session: QuizSession): QuizSession {
        if (session.inputMode != QuizInputMode.Spelling || session.isAnswered || session.hinted) {
            return session
        }
        return session.copy(hinted = true, hintedCount = session.hintedCount + 1)
    }

    /**
     * 스펠링 문제에 [input]을 제출합니다. 이미 답했거나 빈 입력이면 세션을 그대로 돌려줍니다.
     * 힌트를 보지 않고 철자를 맞히면 점수에 넣고, 힌트를 봤으면 점수에 넣지 않습니다(오답도 아님).
     */
    fun submitSpelling(
        session: QuizSession,
        input: String,
    ): QuizSession {
        if (session.inputMode != QuizInputMode.Spelling || session.isAnswered) {
            return session
        }
        val answer = input.trim()
        if (answer.isEmpty()) {
            return session
        }
        val correct = isSpellingCorrect(session.current, answer)
        val counts = correct && !session.hinted
        return session.copy(
            typedAnswer = answer,
            correctCount = session.correctCount + if (counts) 1 else 0,
        )
    }

    /**
     * 지금 문제에 제출한 답의 결과를 돌려줍니다. 아직 답하지 않았으면 `null`입니다.
     * 힌트를 쓰고 맞힌 답은 [QuizAnswerOutcome.HintedCorrect]로 따로 알려 줍니다.
     */
    fun outcome(
        session: QuizSession,
        question: QuizQuestion = session.current,
    ): QuizAnswerOutcome? =
        when (session.inputMode) {
            QuizInputMode.MultipleChoice ->
                session.selectedIndex?.let { selected ->
                    if (selected == question.correctIndex) QuizAnswerOutcome.Correct else QuizAnswerOutcome.Wrong
                }
            QuizInputMode.Spelling ->
                session.typedAnswer?.let { typed ->
                    when {
                        !isSpellingCorrect(question, typed) -> QuizAnswerOutcome.Wrong
                        session.hinted -> QuizAnswerOutcome.HintedCorrect
                        else -> QuizAnswerOutcome.Correct
                    }
                }
        }

    /** [selectedIndex]번 보기가 정답인지 확인합니다. */
    fun isCorrect(
        question: QuizQuestion,
        selectedIndex: Int,
    ): Boolean = selectedIndex == question.correctIndex

    /**
     * 답을 하나 골랐을 때의 다음 세션을 돌려줍니다. 이미 답한 문제는 그대로 둡니다.
     */
    fun answer(
        session: QuizSession,
        selectedIndex: Int,
        question: QuizQuestion = session.current,
    ): QuizSession {
        if (session.inputMode != QuizInputMode.MultipleChoice || session.isAnswered || selectedIndex !in question.choices.indices) {
            return session
        }
        val correct = isCorrect(question, selectedIndex)
        return session.copy(
            selectedIndex = selectedIndex,
            correctCount = session.correctCount + if (correct) 1 else 0,
        )
    }

    /** 다음 문제로 넘어갑니다. 마지막 문제였다면 세션을 그대로 돌려주고, 화면이 결과를 판단합니다. */
    fun advance(session: QuizSession): QuizSession {
        if (!session.isAnswered || session.isLast) {
            return session
        }
        return session.copy(
            index = session.index + 1,
            selectedIndex = null,
            typedAnswer = null,
            hinted = false,
        )
    }
}
