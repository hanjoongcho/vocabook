package me.blog.korn123.vocabook.domain

import me.blog.korn123.vocabook.model.Word
import me.blog.korn123.vocabook.model.WrongAnswer

/**
 * 오답 노트 기록을 다루는 순수 Kotlin 규칙입니다.
 *
 * - 같은 단어를 또 틀리면 행을 새로 만들지 않고 누적 횟수와 최근 오답만 갱신합니다.
 * - 해제(`isActive = false`)해도 누적 횟수·최근 오답 시각은 이력으로 남깁니다.
 */
object WrongAnswerRules {
    /**
     * [wordId] 단어를 [chosenAnswer] 보기로 틀렸을 때의 기록을 돌려줍니다.
     * 기존 기록이 있으면 누적 횟수를 1 올리고 다시 활성화합니다.
     */
    fun record(
        existing: WrongAnswer?,
        wordId: Long,
        chosenAnswer: String,
        now: Long,
    ): WrongAnswer {
        val answer = chosenAnswer.trim()
        if (existing == null) {
            return WrongAnswer(
                wordId = wordId,
                wrongCount = 1,
                isActive = true,
                lastWrongAnswer = answer,
                lastWrongAt = now,
                updatedAt = now,
            )
        }
        return existing.copy(
            wrongCount = existing.wrongCount + 1,
            isActive = true,
            lastWrongAnswer = answer,
            lastWrongAt = now,
            updatedAt = now,
        )
    }

    /**
     * 복습을 마쳤거나 사용자가 해제한 기록입니다. 기록이 없으면 `null`을 돌려줍니다.
     * 누적 횟수와 최근 오답 시각은 그대로 둡니다.
     */
    fun release(
        existing: WrongAnswer?,
        now: Long,
    ): WrongAnswer? = existing?.copy(isActive = false, updatedAt = now)

    /** 오답이 많은 순서, 같으면 최근에 틀린 순서로 정렬합니다. */
    fun order(answers: List<WrongAnswer>): List<WrongAnswer> =
        answers.sortedWith(
            compareByDescending<WrongAnswer> { it.wrongCount }
                .thenByDescending { it.lastWrongAt }
                .thenBy { it.wordId },
        )

    /** 활성 오답 중에서 이번 판에 낼 단어를 고릅니다. 같은 단어는 한 번만 냅니다. */
    fun reviewWords(
        activeAnswers: List<WrongAnswer>,
        words: List<Word>,
        maxQuestions: Int = QuizEngine.MAX_QUESTIONS,
    ): List<Word> {
        val wordsById = words.associateBy { it.id }
        return order(activeAnswers)
            .asSequence()
            .filter { it.isActive }
            .mapNotNull { wordsById[it.wordId] }
            .distinctBy { it.id }
            .take(maxQuestions.coerceAtLeast(1))
            .toList()
    }
}
