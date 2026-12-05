package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.domain.WrongAnswerRules
import me.blog.korn123.vocabook.model.Word
import me.blog.korn123.vocabook.model.WrongAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 오답 기록·누적·해제·정렬 규칙을 Android 없이 확인합니다. */
class WrongAnswerRulesTest {
    @Test
    fun record_firstWrongAnswerStartsAtOneAndActivates() {
        val recorded = WrongAnswerRules.record(existing = null, wordId = 7L, chosenAnswer = " 물 ", now = 1_000L)

        assertEquals(7L, recorded.wordId)
        assertEquals(1, recorded.wrongCount)
        assertTrue(recorded.isActive)
        assertEquals("물", recorded.lastWrongAnswer)
        assertEquals(1_000L, recorded.lastWrongAt)
        assertEquals(1_000L, recorded.updatedAt)
    }

    @Test
    fun record_sameWordAgainIncrementsOneRowAndUpdatesLastAnswer() {
        val first = WrongAnswerRules.record(existing = null, wordId = 7L, chosenAnswer = "물", now = 1_000L)

        val second = WrongAnswerRules.record(existing = first, wordId = 7L, chosenAnswer = "책", now = 2_000L)

        assertEquals(1, first.wrongCount)
        assertEquals(2, second.wrongCount)
        assertEquals("책", second.lastWrongAnswer)
        assertEquals(2_000L, second.lastWrongAt)
        assertEquals(2_000L, second.updatedAt)
    }

    @Test
    fun record_releasedWordBecomesActiveAgainAndKeepsCount() {
        val first = WrongAnswerRules.record(existing = null, wordId = 7L, chosenAnswer = "물", now = 1_000L)
        val released = WrongAnswerRules.release(first, now = 1_500L)!!

        val again = WrongAnswerRules.record(existing = released, wordId = 7L, chosenAnswer = "책", now = 2_000L)

        assertTrue(again.isActive)
        assertEquals(2, again.wrongCount)
        assertEquals(2_000L, again.lastWrongAt)
    }

    @Test
    fun release_keepsAccumulatedHistory() {
        val first = WrongAnswerRules.record(existing = null, wordId = 7L, chosenAnswer = "물", now = 1_000L)
        val second = WrongAnswerRules.record(existing = first, wordId = 7L, chosenAnswer = "물", now = 2_000L)

        val released = WrongAnswerRules.release(second, now = 3_000L)!!

        assertFalse(released.isActive)
        assertEquals(2, released.wrongCount)
        assertEquals(2_000L, released.lastWrongAt)
        assertEquals(3_000L, released.updatedAt)
        assertNull(WrongAnswerRules.release(existing = null, now = 3_000L))
    }

    @Test
    fun order_putsMostWrongFirstThenMostRecent() {
        val ordered =
            WrongAnswerRules.order(
                listOf(
                    answer(wordId = 1L, wrongCount = 1, lastWrongAt = 9_000L),
                    answer(wordId = 2L, wrongCount = 4, lastWrongAt = 1_000L),
                    answer(wordId = 3L, wrongCount = 4, lastWrongAt = 5_000L),
                ),
            )

        assertEquals(listOf(3L, 2L, 1L), ordered.map { it.wordId })
    }

    @Test
    fun reviewWords_usesActiveAnswersOnlyOnceAndLimitsQuestions() {
        val words = (1L..15L).map { word(it) }
        val answers =
            buildList {
                add(answer(wordId = 1L, wrongCount = 5))
                add(answer(wordId = 2L, wrongCount = 3, isActive = false))
                add(answer(wordId = 2L, wrongCount = 3))
                // 단어가 지워진 기록은 건너뜁니다.
                add(answer(wordId = 99L, wrongCount = 9))
                (3L..15L).forEach { add(answer(wordId = it, wrongCount = 1)) }
            }

        val picked = WrongAnswerRules.reviewWords(answers, words)

        assertEquals(10, picked.size)
        assertEquals(1L, picked.first().id)
        // 해제된 기록과 활성 기록이 함께 있어도 단어는 한 번만 넣습니다.
        assertEquals(1, picked.count { it.id == 2L })
        assertEquals(picked.size, picked.map { it.id }.distinct().size)
        assertFalse(picked.any { it.id == 99L })
    }

    @Test
    fun reviewWords_respectsSmallerQuestionLimit() {
        val words = (1L..5L).map { word(it) }
        val answers = (1L..5L).map { answer(wordId = it, wrongCount = 2) }

        val picked = WrongAnswerRules.reviewWords(answers, words, maxQuestions = 3)

        assertEquals(3, picked.size)
    }

    private fun word(id: Long): Word = Word(id = id, deckId = 1L, term = "word$id", meaning = "뜻$id")

    private fun answer(
        wordId: Long,
        wrongCount: Int,
        isActive: Boolean = true,
        lastWrongAt: Long = 1_000L,
    ): WrongAnswer =
        WrongAnswer(
            wordId = wordId,
            wrongCount = wrongCount,
            isActive = isActive,
            lastWrongAnswer = "오답",
            lastWrongAt = lastWrongAt,
            updatedAt = lastWrongAt,
        )
}
