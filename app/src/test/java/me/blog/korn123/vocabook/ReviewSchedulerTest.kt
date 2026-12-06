package me.blog.korn123.vocabook

import java.time.LocalDateTime
import java.time.ZoneId
import me.blog.korn123.vocabook.domain.ReviewResult
import me.blog.korn123.vocabook.domain.ReviewScheduler
import me.blog.korn123.vocabook.domain.ReviewState
import me.blog.korn123.vocabook.model.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 순수 Kotlin 복습 주기(SRS) 규칙을 고정하는 테스트입니다.
 *
 * 날짜 경계는 기기 시간대의 자정이고, 아래 테스트는 `Asia/Seoul`을 고정 시간대로 주입해
 * “몇 시에 평가해도 다음 복습일은 그날 00:00”이라는 규칙을 확인합니다.
 */
class ReviewSchedulerTest {
    private val seoul: ZoneId = ZoneId.of("Asia/Seoul")
    private val utc: ZoneId = ZoneId.of("UTC")

    private fun seoulMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 0,
        minute: Int = 0,
    ): Long = LocalDateTime.of(year, month, day, hour, minute).atZone(seoul).toInstant().toEpochMilli()

    private fun word(
        id: Long,
        nextReviewAt: Long,
    ): Word =
        Word(
            id = id,
            deckId = 1L,
            term = "word$id",
            meaning = "뜻$id",
            nextReviewAt = nextReviewAt,
        )

    @Test
    fun newWord_isDueImmediately() {
        val state = ReviewScheduler.initialState()

        assertTrue(state.isNew)
        assertEquals(0L, state.nextReviewAt)
        assertTrue(ReviewScheduler.isDue(state, seoulMillis(2026, 12, 6, 9, 30), seoul))
    }

    @Test
    fun migratedWordWithZeroSchedule_isDueImmediately() {
        // 버전 2에서 올라온 기존 단어: next_review_at = 0, 나머지도 0
        val state = ReviewState(nextReviewAt = 0L, intervalDays = 0, masteryLevel = 0, lastReviewedAt = 0L)

        assertTrue(state.isNew)
        assertTrue(ReviewScheduler.isDue(state, seoulMillis(2026, 12, 6, 23, 59), seoul))
        assertTrue(ReviewScheduler.isDue(state, seoulMillis(2027, 1, 1, 0, 0), seoul))
    }

    @Test
    fun firstRemembered_startsReviewTomorrow() {
        val now = seoulMillis(2026, 12, 6, 9, 30)

        val next = ReviewScheduler.schedule(ReviewScheduler.initialState(), ReviewResult.Remembered, now, seoul)

        assertEquals(1, next.intervalDays)
        assertEquals(1, next.masteryLevel)
        assertEquals(now, next.lastReviewedAt)
        assertEquals(seoulMillis(2026, 12, 7), next.nextReviewAt)
        assertFalse(next.isNew)
    }

    @Test
    fun remembered_walksTheIntervalSteps() {
        val expectedIntervals = listOf(1, 3, 7, 14, 30, 60, 60)
        val expectedMastery = listOf(1, 2, 3, 4, 5, 6, 6)
        var state = ReviewScheduler.initialState()
        var now = seoulMillis(2026, 12, 6, 9, 0)

        expectedIntervals.forEachIndexed { index, interval ->
            state = ReviewScheduler.schedule(state, ReviewResult.Remembered, now, seoul)

            assertEquals(interval, state.intervalDays)
            assertEquals(expectedMastery[index], state.masteryLevel)
            assertEquals(now, state.lastReviewedAt)
            val expectedDate = ReviewScheduler.localDate(now, seoul).plusDays(interval.toLong())
            assertEquals(expectedDate.atStartOfDay(seoul).toInstant().toEpochMilli(), state.nextReviewAt)

            // 다음 복습일 오전 9시에 다시 평가합니다.
            now = state.nextReviewAt + 9 * 60 * 60 * 1000L
        }
    }

    @Test
    fun forgot_resetsIntervalToOneDayAndLowersMastery() {
        var state = ReviewScheduler.initialState()
        repeat(4) { index ->
            state = ReviewScheduler.schedule(state, ReviewResult.Remembered, seoulMillis(2026, 12, index + 1, 9), seoul)
        }
        assertEquals(14, state.intervalDays)
        assertEquals(4, state.masteryLevel)

        val now = seoulMillis(2026, 12, 10, 22, 15)
        val next = ReviewScheduler.schedule(state, ReviewResult.Forgot, now, seoul)

        assertEquals(1, next.intervalDays)
        assertEquals(3, next.masteryLevel)
        assertEquals(now, next.lastReviewedAt)
        assertEquals(seoulMillis(2026, 12, 11), next.nextReviewAt)
    }

    @Test
    fun forgotAtZeroMastery_staysAtZeroButSchedulesTomorrow() {
        val now = seoulMillis(2026, 12, 6, 7, 0)

        val next = ReviewScheduler.schedule(ReviewScheduler.initialState(), ReviewResult.Forgot, now, seoul)

        assertEquals(1, next.intervalDays)
        assertEquals(0, next.masteryLevel)
        assertEquals(now, next.lastReviewedAt)
        assertEquals(seoulMillis(2026, 12, 7), next.nextReviewAt)
    }

    @Test
    fun hinted_keepsMasteryAndSchedulesTomorrow() {
        var state = ReviewScheduler.initialState()
        repeat(3) { index ->
            state = ReviewScheduler.schedule(state, ReviewResult.Remembered, seoulMillis(2026, 12, index + 1, 9), seoul)
        }
        assertEquals(7, state.intervalDays)
        assertEquals(3, state.masteryLevel)

        val now = seoulMillis(2026, 12, 6, 9, 10)
        val next = ReviewScheduler.schedule(state, ReviewResult.Hinted, now, seoul)

        // 힌트를 쓴 답은 점수에 넣지 않으므로 숙련도를 올리지도 내리지도 않고 내일 다시 냅니다.
        assertEquals(3, next.masteryLevel)
        assertEquals(1, next.intervalDays)
        assertEquals(seoulMillis(2026, 12, 7), next.nextReviewAt)
    }

    @Test
    fun dateBoundary_isMidnightInTheGivenZone() {
        val lateEvening = seoulMillis(2026, 12, 6, 23, 59)
        val next = ReviewScheduler.schedule(ReviewScheduler.initialState(), ReviewResult.Remembered, lateEvening, seoul)

        // 23시 59분에 외웠어도 다음 복습일은 ‘내일 자정’입니다.
        assertEquals(seoulMillis(2026, 12, 7), next.nextReviewAt)
        assertFalse(ReviewScheduler.isDue(next, lateEvening, seoul))
        // 예정일 자정이 되면 바로 오늘 복습 대상입니다.
        assertTrue(ReviewScheduler.isDue(next, seoulMillis(2026, 12, 7, 0, 0), seoul))
        assertTrue(ReviewScheduler.isDue(next, seoulMillis(2026, 12, 7, 23, 59), seoul))
        // 하루 밀려도 계속 복습 대상입니다.
        assertTrue(ReviewScheduler.isDue(next, seoulMillis(2026, 12, 8, 0, 0), seoul))
    }

    @Test
    fun dateBoundary_dependsOnTheGivenZone() {
        // UTC 12월 6일 16:00 = 서울 12월 7일 01:00
        val instant = LocalDateTime.of(2026, 12, 6, 16, 0).atZone(utc).toInstant().toEpochMilli()

        val inSeoul = ReviewScheduler.schedule(ReviewScheduler.initialState(), ReviewResult.Remembered, instant, seoul)
        val inUtc = ReviewScheduler.schedule(ReviewScheduler.initialState(), ReviewResult.Remembered, instant, utc)

        assertEquals(seoulMillis(2026, 12, 8), inSeoul.nextReviewAt)
        assertEquals(
            LocalDateTime.of(2026, 12, 7, 0, 0).atZone(utc).toInstant().toEpochMilli(),
            inUtc.nextReviewAt,
        )
    }

    @Test
    fun daysUntilReview_countsCalendarDays() {
        val todayStart = seoulMillis(2026, 12, 6)

        assertEquals(0L, ReviewScheduler.daysUntilReview(0L, todayStart, seoul))
        assertEquals(0L, ReviewScheduler.daysUntilReview(todayStart, todayStart, seoul))
        assertEquals(1L, ReviewScheduler.daysUntilReview(seoulMillis(2026, 12, 7), todayStart, seoul))
        assertEquals(7L, ReviewScheduler.daysUntilReview(seoulMillis(2026, 12, 13), todayStart, seoul))
        // 예정일이 지난 단어도 0입니다.
        assertEquals(0L, ReviewScheduler.daysUntilReview(seoulMillis(2026, 12, 1), todayStart, seoul))
    }

    @Test
    fun dueWords_picksDueAndOverdueInScheduleOrder() {
        val todayStart = seoulMillis(2026, 12, 6)
        val words =
            listOf(
                word(1L, seoulMillis(2026, 12, 8)),
                word(2L, 0L),
                word(3L, seoulMillis(2026, 12, 5)),
                word(4L, todayStart),
            )

        val due = ReviewScheduler.dueWords(words, seoulMillis(2026, 12, 6, 9, 0), seoul)

        assertEquals(listOf(2L, 3L, 4L), due.map { it.id })
    }
}
