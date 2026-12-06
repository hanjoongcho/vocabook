package me.blog.korn123.vocabook

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import me.blog.korn123.vocabook.domain.StudyStats
import me.blog.korn123.vocabook.model.StudyLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 학습 통계 계산 규칙을 순수 JVM에서 고정합니다.
 * 날짜 경계는 `Asia/Seoul`로 고정하고 `now`를 직접 넘겨 결정적으로 검증합니다.
 */
class StudyStatsTest {
    private val seoul: ZoneId = ZoneId.of("Asia/Seoul")
    private val now: Long = seoulMillis(2026, 12, 6, 10, 0)

    @Test
    fun build_fillsSevenDaysEndingTodayWithZeros() {
        val logs =
            listOf(
                log("2026-12-03", answered = 10, correct = 7, flashcards = 5, memorized = 2),
                log("2026-12-06", answered = 4, correct = 4),
            )

        val summary = StudyStats.build(logs, now, seoul)

        assertEquals(7, summary.rangeDays)
        assertEquals(
            listOf(
                "2026-11-30",
                "2026-12-01",
                "2026-12-02",
                "2026-12-03",
                "2026-12-04",
                "2026-12-05",
                "2026-12-06",
            ),
            summary.days.map { it.date.toString() },
        )
        val third = summary.days.single { it.date == LocalDate.of(2026, 12, 3) }
        assertEquals(10, third.questionsAnswered)
        assertEquals(7, third.questionsCorrect)
        assertEquals(5, third.flashcardsViewed)
        assertEquals(2, third.newlyMemorized)
        assertEquals(15, third.studyAmount)
        // 기록이 없는 날은 0입니다.
        assertEquals(0, summary.days.single { it.date == LocalDate.of(2026, 12, 4) }.studyAmount)
        assertEquals(4, summary.days.last().studyAmount)
        assertTrue(summary.hasStudyData)
        assertEquals(15, summary.maxDailyAmount)
    }

    @Test
    fun build_monthWindowHasThirtyDaysAndEndsToday() {
        val summary = StudyStats.build(listOf(log("2026-11-07", answered = 3, correct = 1)), now, seoul, StudyStats.RANGE_MONTH_DAYS)

        assertEquals(30, summary.rangeDays)
        assertEquals(30, summary.days.size)
        assertEquals(LocalDate.of(2026, 11, 7), summary.days.first().date)
        assertEquals(LocalDate.of(2026, 12, 6), summary.days.last().date)
        // 30일 구간에서도 최근 7일 정답률은 최근 7일만 셉니다(11월 7일 기록은 빠짐).
        assertEquals(0, summary.recentAnswered)
        assertEquals(3, summary.overallAnswered)
    }

    @Test
    fun build_groupsSameDateLogsTogether() {
        val summary =
            StudyStats.build(
                listOf(
                    log("2026-12-06", answered = 5, correct = 3, flashcards = 4, memorized = 1),
                    log("2026-12-06", answered = 5, correct = 5, flashcards = 6, memorized = 2),
                ),
                now,
                seoul,
            )

        val today = summary.days.last()
        assertEquals(10, today.questionsAnswered)
        assertEquals(8, today.questionsCorrect)
        assertEquals(10, today.flashcardsViewed)
        assertEquals(3, today.newlyMemorized)
        assertEquals(1, summary.totalStudyDays)
    }

    @Test
    fun accuracy_separatesOverallFromRecentSevenDays() {
        val logs =
            listOf(
                // 7일 구간(11월 30일~12월 6일) 밖 기록입니다.
                log("2026-11-20", answered = 10, correct = 10),
                log("2026-12-04", answered = 4, correct = 2),
                log("2026-12-05", answered = 6, correct = 6),
            )

        val summary = StudyStats.build(logs, now, seoul)

        assertEquals(20, summary.overallAnswered)
        assertEquals(18, summary.overallCorrect)
        assertEquals(90, summary.overallAccuracyPercent)
        assertEquals(10, summary.recentAnswered)
        assertEquals(8, summary.recentCorrect)
        assertEquals(80, summary.recentAccuracyPercent)
    }

    @Test
    fun accuracy_isZeroWithoutQuestionsAndFloorsPercent() {
        assertEquals(0, StudyStats.accuracyPercent(correct = 0, answered = 0))
        assertEquals(66, StudyStats.accuracyPercent(correct = 2, answered = 3))
        assertEquals(100, StudyStats.accuracyPercent(correct = 5, answered = 5))
        val summary = StudyStats.build(listOf(log("2026-12-06", flashcards = 8, memorized = 3)), now, seoul)
        assertEquals(0, summary.overallAccuracyPercent)
        assertEquals(0, summary.recentAccuracyPercent)
    }

    @Test
    fun streak_countsTodayAndPreviousConsecutiveDays() {
        val logs =
            listOf(
                log("2026-12-03", answered = 1, correct = 1),
                log("2026-12-04", answered = 1, correct = 1),
                log("2026-12-05", answered = 1, correct = 1),
                log("2026-12-06", answered = 1, correct = 1),
            )

        assertEquals(4, StudyStats.build(logs, now, seoul).streakDays)
    }

    @Test
    fun streak_keepsYesterdayWhenTodayHasNoRecord() {
        // 오늘(12/6) 아직 학습하지 않았어도 어제까지 이어졌으면 끊지 않습니다.
        val logs =
            listOf(
                log("2026-12-04", answered = 1, correct = 1),
                log("2026-12-05", answered = 1, correct = 1),
            )

        assertEquals(2, StudyStats.build(logs, now, seoul).streakDays)
    }

    @Test
    fun streak_isZeroWhenNeitherTodayNorYesterdayHasRecord() {
        val logs = listOf(log("2026-12-04", answered = 1, correct = 1))

        assertEquals(0, StudyStats.build(logs, now, seoul).streakDays)
    }

    @Test
    fun streak_stopsAtTheFirstMissingDay() {
        val logs =
            listOf(
                log("2026-12-01", answered = 1, correct = 1),
                log("2026-12-02", answered = 1, correct = 1),
                log("2026-12-04", answered = 1, correct = 1),
                log("2026-12-05", answered = 1, correct = 1),
                log("2026-12-06", answered = 1, correct = 1),
            )

        assertEquals(3, StudyStats.build(logs, now, seoul).streakDays)
        assertEquals(5, StudyStats.build(logs, now, seoul).totalStudyDays)
    }

    @Test
    fun totalStudyDays_ignoresDaysWithoutActivity() {
        val logs =
            listOf(
                log("2026-12-04"),
                log("2026-12-05", answered = 2, correct = 1),
            )

        val summary = StudyStats.build(logs, now, seoul)

        assertEquals(1, summary.totalStudyDays)
        assertTrue(summary.hasStudyData)
    }

    @Test
    fun build_emptyLogsGivesEmptySummary() {
        val summary = StudyStats.build(emptyList(), now, seoul)

        assertFalse(summary.hasStudyData)
        assertEquals(0, summary.streakDays)
        assertEquals(0, summary.totalStudyDays)
        assertEquals(7, summary.days.size)
        assertTrue(summary.days.all { it.studyAmount == 0 })
        assertEquals(0, summary.overallAccuracyPercent)
    }

    @Test
    fun localDate_usesGivenZoneId() {
        // 2026-12-06 00:30 KST는 UTC로는 아직 12월 5일입니다.
        val justAfterMidnight = seoulMillis(2026, 12, 6, 0, 30)

        assertEquals(LocalDate.of(2026, 12, 6), StudyStats.localDate(justAfterMidnight, seoul))
        assertEquals(LocalDate.of(2026, 12, 5), StudyStats.localDate(justAfterMidnight, ZoneId.of("UTC")))
        assertEquals(
            LocalDate.of(2026, 12, 5),
            StudyStats.build(listOf(log("2026-12-05", answered = 1, correct = 1)), justAfterMidnight, ZoneId.of("UTC")).days.last().date,
        )
    }

    @Test
    fun parseDate_rejectsBrokenValues() {
        assertEquals(LocalDate.of(2026, 12, 6), StudyStats.parseDate("2026-12-06"))
        assertEquals(null, StudyStats.parseDate("2026-13-01"))
        assertEquals(null, StudyStats.parseDate("오늘"))
        assertEquals("2026-12-06", StudyStats.storageDate(LocalDate.of(2026, 12, 6)))
    }

    private fun log(
        date: String,
        answered: Int = 0,
        correct: Int = 0,
        flashcards: Int = 0,
        memorized: Int = 0,
    ): StudyLog =
        StudyLog(
            date = LocalDate.parse(date),
            questionsAnswered = answered,
            questionsCorrect = correct,
            flashcardsViewed = flashcards,
            newlyMemorized = memorized,
        )

    private fun seoulMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 0,
        minute: Int = 0,
    ): Long = LocalDateTime.of(year, month, day, hour, minute).atZone(seoul).toInstant().toEpochMilli()
}
