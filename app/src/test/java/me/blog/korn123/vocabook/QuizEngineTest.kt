package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.domain.QuizEngine
import me.blog.korn123.vocabook.model.QuizSession
import me.blog.korn123.vocabook.model.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizEngineTest {
    @Test
    fun buildQuiz_requiresAtLeastFourWords() {
        val result = QuizEngine.buildQuiz(wordsOf("apple", "book", "water"))

        assertTrue(result is QuizEngine.BuildResult.NotEnoughWords)
        assertEquals(3, (result as QuizEngine.BuildResult.NotEnoughWords).available)
    }

    @Test
    fun buildQuiz_makesOneQuestionPerWordWithFourUniqueChoices() {
        val words = wordsOf("apple", "book", "water", "friend", "school")

        val result = QuizEngine.buildQuiz(words, random = Random(7))

        val questions = (result as QuizEngine.BuildResult.Ready).questions
        assertEquals(5, questions.size)
        assertEquals(5, questions.map { it.wordId }.distinct().size)
        questions.forEach { question ->
            assertEquals(4, question.choices.size)
            assertEquals(4, question.choices.distinctBy { it.lowercase() }.size)
            assertTrue(question.correctIndex in question.choices.indices)
            val word = words.first { it.id == question.wordId }
            assertEquals(word.meaning, question.choices[question.correctIndex])
        }
    }

    @Test
    fun buildQuiz_limitsToTenQuestions() {
        val words = wordsOf(*Array(25) { "word$it" })

        val result = QuizEngine.buildQuiz(words, random = Random(1))

        assertEquals(10, (result as QuizEngine.BuildResult.Ready).questions.size)
    }

    @Test
    fun buildQuiz_ignoresDuplicateTermsAndBlankMeanings() {
        val words =
            listOf(
                word(1, "apple", "사과"),
                word(2, "Apple", "사과"),
                word(3, "book", "책"),
                word(4, "water", "물"),
                word(5, "friend", " "),
                word(6, "school", "학교"),
            )

        val result = QuizEngine.buildQuiz(words, random = Random(2))

        // apple(중복), friend(뜻 없음)를 빼면 4개로 4지선다가 가능합니다.
        val questions = (result as QuizEngine.BuildResult.Ready).questions
        assertEquals(4, questions.size)
        assertFalse(questions.any { it.term.equals("friend", ignoreCase = true) })
        assertEquals(1, questions.count { it.term.equals("apple", ignoreCase = true) })
    }

    @Test
    fun buildQuiz_isDeterministicForSameSeed() {
        val words = wordsOf("apple", "book", "water", "friend", "school", "music")

        val first = QuizEngine.buildQuiz(words, random = Random(42)) as QuizEngine.BuildResult.Ready
        val second = QuizEngine.buildQuiz(words, random = Random(42)) as QuizEngine.BuildResult.Ready

        assertEquals(first.questions, second.questions)
    }

    @Test
    fun answer_marksChoiceAndCountsOnlyFirstAnswer() {
        val question =
            QuizEngine
                .buildQuiz(wordsOf("apple", "book", "water", "friend"), random = Random(3))
                .let { it as QuizEngine.BuildResult.Ready }
                .questions
                .first()
        val wrongIndex = question.choices.indices.first { it != question.correctIndex }
        val session = QuizSession(deckId = 1, deckName = "테스트", questions = listOf(question))

        val wrongAnswer = QuizEngine.answer(session, wrongIndex)
        assertEquals(wrongIndex, wrongAnswer.selectedIndex)
        assertEquals(0, wrongAnswer.correctCount)
        assertTrue(wrongAnswer.isAnswered)

        val attemptToChange = QuizEngine.answer(wrongAnswer, question.correctIndex)
        assertEquals(wrongIndex, attemptToChange.selectedIndex)
        assertEquals(0, attemptToChange.correctCount)

        val correctAnswer = QuizEngine.answer(session, question.correctIndex)
        assertEquals(1, correctAnswer.correctCount)
    }

    @Test
    fun advance_movesToNextQuestionAndKeepsScore() {
        val questions =
            (QuizEngine
                .buildQuiz(wordsOf("apple", "book", "water", "friend", "school"), random = Random(4))
                as QuizEngine.BuildResult.Ready)
                .questions
        val session = QuizSession(deckId = null, deckName = null, questions = questions)
        val answered = QuizEngine.answer(session, questions.first().correctIndex)
        assertEquals(1, answered.correctCount)

        val advanced = QuizEngine.advance(answered)

        assertEquals(1, advanced.index)
        assertEquals(null, advanced.selectedIndex)
        assertEquals(1, advanced.correctCount)
        assertFalse(advanced.isAnswered)

        // 마지막 문제에서는 더 넘어가지 않습니다.
        val last = answered.copy(index = questions.lastIndex)
        assertEquals(questions.lastIndex, QuizEngine.advance(last).index)
    }

    @Test
    fun buildQuiz_withChoicePool_makesQuestionsOnlyFromQuestionWords() {
        val allWords = wordsOf("apple", "book", "water", "friend", "school", "music")
        val wrongWords = listOf(allWords[0], allWords[3])

        val result = QuizEngine.buildQuiz(wrongWords, choicePool = allWords, random = Random(11))

        val questions = (result as QuizEngine.BuildResult.Ready).questions
        assertEquals(2, questions.size)
        assertEquals(wrongWords.map { it.id }.toSet(), questions.map { it.wordId }.toSet())
        questions.forEach { question ->
            assertEquals(4, question.choices.size)
            val word = allWords.first { it.id == question.wordId }
            assertEquals(word.meaning, question.choices[question.correctIndex])
        }
    }

    @Test
    fun buildQuiz_withChoicePool_needsFourWordsInThePool() {
        val allWords = wordsOf("apple", "book", "water")

        val result = QuizEngine.buildQuiz(listOf(allWords.first()), choicePool = allWords)

        assertEquals(3, (result as QuizEngine.BuildResult.NotEnoughWords).available)
    }

    @Test
    fun buildQuiz_withChoicePool_limitsQuestionsToTen() {
        val allWords = wordsOf(*Array(14) { "word$it" })

        val result = QuizEngine.buildQuiz(allWords, choicePool = allWords, random = Random(5))

        assertEquals(10, (result as QuizEngine.BuildResult.Ready).questions.size)
    }

    private fun wordsOf(vararg terms: String): List<Word> = terms.mapIndexed { index, term -> word(index + 1L, term, "$term-뜻") }

    private fun word(
        id: Long,
        term: String,
        meaning: String,
    ): Word = Word(id = id, deckId = 1L, term = term, meaning = meaning)
}
