package me.blog.korn123.vocabook.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import me.blog.korn123.vocabook.model.Word

/**
 * 단어 한 개의 복습 일정입니다. `words` 테이블의 `next_review_at`·`review_interval_days`·
 * `mastery_level`·`last_reviewed_at` 값을 그대로 옮긴 값 객체입니다.
 *
 * - `nextReviewAt`은 **복습 예정일의 자정(00:00) 시각**을 epoch millis로 저장합니다.
 *   그래서 기기 시간대가 바뀌어도 “그날이 되면 복습 대상”이라는 뜻이 유지됩니다.
 * - `nextReviewAt = 0`은 아직 한 번도 평가하지 않았거나(마이그레이션된 기존 단어) 바로 복습할 수
 *   있다는 뜻입니다.
 * - `masteryLevel`은 [ReviewScheduler.INTERVAL_STEPS_DAYS]의 단계(0 = 미학습)입니다.
 */
data class ReviewState(
    val nextReviewAt: Long = 0L,
    val intervalDays: Int = 0,
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L,
) {
    /** 아직 한 번도 평가하지 않은 단어입니다. */
    val isNew: Boolean
        get() = intervalDays == 0 && lastReviewedAt == 0L
}

/**
 * 학습 평가 결과입니다. 플래시카드와 퀴즈가 같은 값을 씁니다.
 */
enum class ReviewResult {
    /** 플래시카드 `다시 볼래요` 또는 퀴즈 오답 — 간격을 1일로 되돌리고 숙련도를 한 단계 낮춥니다. */
    Forgot,

    /**
     * 힌트를 쓰고 철자를 맞힌 스펠링 답 — 점수에 넣지 않는 답이므로 숙련도는 그대로 두고
     * 내일 다시 냅니다.
     */
    Hinted,

    /** 플래시카드 `외웠어요` 또는 퀴즈 정답 — 간격 단계를 하나 올리고 숙련도를 한 단계 높입니다. */
    Remembered,
}

/**
 * 복습 주기(SRS)를 계산하는 순수 Kotlin 규칙입니다.
 *
 * - 간격은 `1 → 3 → 7 → 14 → 30 → 60`일 단계로 늘어납니다(간단한 SM-2 변형).
 * - `다시 볼래요`/오답은 간격을 1일로 되돌리고 숙련도를 한 단계 낮춥니다(0 아래로는 내려가지 않음).
 * - 새 단어를 처음 평가하면 “다음날 복습”으로 시작합니다.
 * - 날짜 경계는 기기 시간대([ZoneId])의 **자정**입니다. 같은 날 여러 번 평가해도 다음 복습일은
 *   하루 뒤 자정으로 잡히므로, 하루에 간격이 여러 번 늘어나지 않습니다.
 *
 * 시간과 시간대를 인자로 받으므로 테스트에서는 `Asia/Seoul` 같은 고정 시간대로 검증합니다.
 */
object ReviewScheduler {
    /** 숙련도 1~6단계에 대응하는 복습 간격(일)입니다. */
    val INTERVAL_STEPS_DAYS: List<Int> = listOf(1, 3, 7, 14, 30, 60)

    /** 가장 높은 숙련도 단계입니다. 이 단계에서는 간격이 더 늘지 않습니다. */
    val MAX_MASTERY_LEVEL: Int = INTERVAL_STEPS_DAYS.size

    /** `다시 볼래요`/오답 뒤의 간격입니다. */
    const val MIN_INTERVAL_DAYS: Int = 1

    /** 새 단어의 첫 일정입니다(바로 복습 대상). */
    fun initialState(): ReviewState = ReviewState()

    /**
     * [result]에 따라 다음 복습 일정을 계산합니다.
     *
     * @param now 평가한 시각(epoch millis)
     * @param zoneId 날짜 경계를 정하는 기기 시간대
     */
    fun schedule(
        current: ReviewState,
        result: ReviewResult,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): ReviewState {
        val masteryLevel =
            when (result) {
                ReviewResult.Remembered -> (current.masteryLevel + 1).coerceAtMost(MAX_MASTERY_LEVEL)
                ReviewResult.Forgot -> (current.masteryLevel - 1).coerceAtLeast(0)
                ReviewResult.Hinted -> current.masteryLevel.coerceIn(0, MAX_MASTERY_LEVEL)
            }
        val intervalDays =
            when (result) {
                ReviewResult.Remembered -> INTERVAL_STEPS_DAYS[masteryLevel - 1]
                ReviewResult.Forgot, ReviewResult.Hinted -> MIN_INTERVAL_DAYS
            }
        val targetDate = localDate(now, zoneId).plusDays(intervalDays.toLong())
        return ReviewState(
            nextReviewAt = targetDate.atStartOfDay(zoneId).toInstant().toEpochMilli(),
            intervalDays = intervalDays,
            masteryLevel = masteryLevel,
            lastReviewedAt = now,
        )
    }

    /** [now]가 속한 날(시간대 기준)의 자정 시각을 epoch millis로 돌려줍니다. */
    fun startOfDay(
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long = localDate(now, zoneId).atStartOfDay(zoneId).toInstant().toEpochMilli()

    /** [now]가 속한 날짜(시간대 기준)입니다. */
    fun localDate(
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): LocalDate = Instant.ofEpochMilli(now).atZone(zoneId).toLocalDate()

    /**
     * [now] 기준으로 복습할 때가 되었는지 확인합니다.
     * 예정일의 자정이 지났으면(같은 날 포함) 복습 대상입니다.
     */
    fun isDue(
        state: ReviewState,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Boolean = isDueBefore(state, startOfDay(now, zoneId))

    /** 이미 계산해 둔 날짜 경계([dueBefore], 오늘 자정)로 복습 대상을 판단합니다. */
    fun isDueBefore(
        state: ReviewState,
        dueBefore: Long,
    ): Boolean = state.nextReviewAt <= dueBefore

    /**
     * 다음 복습일까지 남은 날 수입니다. 오늘이거나 이미 지났으면 `0`입니다.
     * 화면의 `오늘 복습` / `N일 뒤 복습` 안내에 씁니다.
     */
    fun daysUntilReview(
        nextReviewAt: Long,
        todayStart: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long {
        if (nextReviewAt <= todayStart) {
            return 0
        }
        val days = ChronoUnit.DAYS.between(localDate(todayStart, zoneId), localDate(nextReviewAt, zoneId))
        return days.coerceAtLeast(0)
    }

    /** [now] 기준 복습 대상 단어를 예정 시각이 이른 순서로 골라 냅니다. */
    fun dueWords(
        words: List<Word>,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<Word> {
        val dueBefore = startOfDay(now, zoneId)
        return words
            .filter { it.nextReviewAt <= dueBefore }
            .sortedWith(compareBy<Word> { it.nextReviewAt }.thenBy { it.id })
    }
}
