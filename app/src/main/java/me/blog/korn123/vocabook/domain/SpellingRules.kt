package me.blog.korn123.vocabook.domain

import java.util.Locale

/**
 * 스펠링 입력 퀴즈의 채점·힌트·예문 가리기 규칙입니다. Android에 의존하지 않는 순수 Kotlin입니다.
 *
 * ## 채점(정규화) 정책
 * - **대소문자를 무시합니다.** `Apple`과 `apple`은 같은 답입니다.
 * - **앞뒤 공백을 무시합니다.** `" apple "`은 `apple`과 같은 답입니다.
 * - **단어 사이의 연속 공백(탭 포함)은 공백 하나로 줄입니다.** `ice   cream`은 `ice cream`과 같은 답입니다.
 * - **하이픈·아포스트로피는 철자의 일부입니다.** `ice cream`과 `icecream`, `well known`과 `well-known`,
 *   `dont`와 `don't`는 서로 다른 답이므로 오답입니다.
 * - **글자 사이에 공백을 끼워 넣은 답은 오답입니다.** `v o c a b`는 `vocab`과 다른 답입니다.
 *   공백은 낱말 경계에서만 허용하고, 그 경계의 공백 개수만 유연하게 봅니다.
 *
 * ## 힌트 정책
 * - 힌트는 **첫 글자와 글자 수**만 보여 줍니다. `vocabulary` → `v _ _ _ _ _ _ _ _ _`.
 * - 힌트를 본 문제는 **정답으로 인정하지 않습니다.** 철자를 맞혀도 점수(`correctCount`)에 들어가지 않으며,
 *   오답 노트에도 기록하지 않습니다(철자는 알고 있었으므로). 힌트를 쓰고 틀리면 오답이므로 오답 노트에 기록합니다.
 *   정책은 [QuizEngine.submitSpelling]과 `SpellingRulesTest`에서 확인합니다.
 */
object SpellingRules {
    /** 예문 속 정답 단어를 가릴 때 쓰는 문자열입니다. */
    const val MASK: String = "___"

    /** 공백 문자(스페이스·탭·줄바꿈·비분리 공백 등)가 이어지는 구간입니다. */
    private val whitespaceRun = Regex("[\\s\\u00A0]+")

    /** 답 비교용으로 정규화한 문자열입니다. 대소문자·앞뒤 공백·연속 내부 공백을 정리합니다. */
    fun normalize(text: String): String = text.trim().replace(whitespaceRun, " ").lowercase(Locale.ROOT)

    /** [input]이 [answer]와 같은 철자인지 확인합니다. 빈 입력은 항상 오답입니다. */
    fun isCorrect(
        input: String,
        answer: String,
    ): Boolean {
        val normalizedInput = normalize(input)
        return normalizedInput.isNotEmpty() && normalizedInput == normalize(answer)
    }

    /** 정답 철자의 글자 수입니다. 공백·하이픈·아포스트로피는 세지 않습니다. */
    fun letterCount(answer: String): Int = answer.count { it.isLetterOrDigit() }

    /**
     * 첫 글자와 글자 수만 보여 주는 힌트 문자열을 만듭니다.
     *
     * - 글자·숫자는 첫 글자만 남기고 `_`로 가립니다.
     * - 공백은 낱말 경계로 남겨 두고, 하이픈·아포스트로피는 그대로 보여 줍니다.
     * - 빈 답이면 빈 문자열을 돌려줍니다.
     */
    fun hint(answer: String): String {
        val normalized = normalize(answer)
        if (normalized.isEmpty()) {
            return ""
        }
        var revealed = false
        // 공백은 빈 토큰으로 두어 joinToString이 만드는 구분자와 겹쳐 낱말 경계를 넓게 보여 줍니다.
        return normalized
            .map { character ->
                when {
                    character.isWhitespace() -> ""
                    !character.isLetterOrDigit() -> character.toString()
                    !revealed -> {
                        revealed = true
                        character.toString()
                    }
                    else -> "_"
                }
            }.joinToString(" ")
    }

    /**
     * 예문에서 정답 단어를 [MASK]로 가립니다. 대소문자를 무시하고 낱말 단위로만 바꿉니다.
     *
     * `vocabulary`처럼 활용형이 달라진 경우(`vocabularies`)는 가리지 않습니다. 예문 전체를 숨기는 것보다
     * 문맥을 남기는 편이 학습에 도움이 되고, 정답 철자는 힌트·채점에서만 다루기 때문입니다.
     */
    fun maskTermInExample(
        example: String,
        term: String,
    ): String {
        val trimmedExample = example.trim()
        val trimmedTerm = term.trim()
        if (trimmedExample.isEmpty() || trimmedTerm.isEmpty()) {
            return trimmedExample
        }
        val pattern =
            Regex(
                "(?<![\\p{L}\\p{N}])" + Regex.escape(trimmedTerm) + "(?![\\p{L}\\p{N}])",
                RegexOption.IGNORE_CASE,
            )
        return pattern.replace(trimmedExample, MASK)
    }
}
