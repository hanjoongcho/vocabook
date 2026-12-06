package me.blog.korn123.vocabook.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import me.blog.korn123.vocabook.model.StudyLog
import me.blog.korn123.vocabook.model.StudySummary

/**
 * 학습 기록([StudyLog])에서 대시보드에 그릴 값을 계산하는 순수 Kotlin 규칙입니다.
 *
 * - 날짜는 기기 시간대([ZoneId])의 로컬 날짜(`yyyy-MM-dd`) 기준이고, 같은 날짜의 기록은 더합니다.
 * - 최근 7일·30일 그래프는 **오늘을 포함**한 구간이며, 기록이 없는 날은 0으로 채웁니다.
 *   오늘 아직 학습하지 않았으면 오늘 칸이 0으로 보입니다.
 * - `streak`(연속 학습일)는 오늘부터 하루씩 거슬러 올라가며 기록이 있는 날을 셉니다.
 *   **오늘 기록이 없어도 어제까지 이어졌다면 끊지 않고** 어제부터 셉니다(자정 전에 학습하면 이어짐).
 *   오늘도 어제도 기록이 없으면 0입니다.
 * - 정답률은 `정답 수 * 100 / 푼 문제 수`의 내림 정수입니다(퀴즈 결과 화면과 같은 계산).
 *
 * 시각(`now`)과 시간대(`zoneId`)를 인자로 받으므로 테스트에서 `Asia/Seoul` 같은 고정 값으로 검증합니다.
 */
object StudyStats {
    /** 그래프 구간: 최근 7일(최근 정답률도 이 구간으로 셉니다). */
    const val RANGE_WEEK_DAYS: Int = 7

    /** 그래프 구간: 최근 30일. */
    const val RANGE_MONTH_DAYS: Int = 30

    /** 화면에서 고를 수 있는 그래프 구간입니다. */
    val RANGE_OPTIONS: List<Int> = listOf(RANGE_WEEK_DAYS, RANGE_MONTH_DAYS)

    /** 최근 정답률을 세는 구간(일)입니다. */
    const val RECENT_DAYS: Int = RANGE_WEEK_DAYS

    /** [now]가 속한 날(시간대 기준)입니다. */
    fun localDate(
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): LocalDate = Instant.ofEpochMilli(now).atZone(zoneId).toLocalDate()

    /** DB에 저장하는 날짜 문자열(`yyyy-MM-dd`)입니다. */
    fun storageDate(date: LocalDate): String = date.toString()

    /** DB에 저장된 날짜 문자열을 읽습니다. 형식이 깨진 값은 `null`입니다. */
    fun parseDate(value: String): LocalDate? = runCatching { LocalDate.parse(value) }.getOrNull()

    /**
     * 학습 기록으로 대시보드 값을 만듭니다.
     *
     * @param logs 날짜별 기록(중복 날짜가 있으면 더합니다)
     * @param now 오늘을 정하는 현재 시각(epoch millis)
     * @param rangeDays 그래프 구간(7 또는 30). 범위를 벗어난 값은 1 이상으로 맞춥니다.
     */
    fun build(
        logs: List<StudyLog>,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
        rangeDays: Int = RANGE_WEEK_DAYS,
    ): StudySummary {
        val days = rangeDays.coerceAtLeast(1)
        val today = localDate(now, zoneId)
        val merged = mergeByDate(logs)
        val byDate = merged.associateBy { it.date }
        val window = fillWindow(byDate, today, days)
        val recent =
            window
                .takeLast(RECENT_DAYS.coerceAtMost(days))
                .fold(StudyLog(date = today)) { acc, day -> acc.mergedWith(day) }
        val activeDates = merged.filter { it.hasActivity }.mapTo(mutableSetOf()) { it.date }

        return StudySummary(
            rangeDays = days,
            days = window,
            overallAnswered = merged.sumOf { it.questionsAnswered },
            overallCorrect = merged.sumOf { it.questionsCorrect },
            recentAnswered = recent.questionsAnswered,
            recentCorrect = recent.questionsCorrect,
            streakDays = streakDays(activeDates, today),
            totalStudyDays = activeDates.size,
            hasStudyData = activeDates.isNotEmpty(),
        )
    }

    /** 같은 날짜의 기록을 하나로 더합니다. 결과는 날짜 오름차순입니다. */
    fun mergeByDate(logs: List<StudyLog>): List<StudyLog> =
        logs
            .groupBy { it.date }
            .map { (_, sameDay) -> sameDay.reduce { acc, log -> acc.mergedWith(log) } }
            .sortedBy { it.date }

    /** [today]를 마지막 칸으로 하는 [days]일 구간을 기록이 없는 날 0으로 채워 만듭니다. */
    fun fillWindow(
        byDate: Map<LocalDate, StudyLog>,
        today: LocalDate,
        days: Int,
    ): List<StudyLog> =
        (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            byDate[date] ?: StudyLog(date = date)
        }

    /**
     * 연속 학습일입니다. 오늘 기록이 있으면 오늘부터, 없으면 어제부터 거슬러 올라가며 셉니다.
     * 오늘도 어제도 기록이 없으면 0입니다.
     */
    fun streakDays(
        activeDates: Set<LocalDate>,
        today: LocalDate,
    ): Int {
        var cursor = if (today in activeDates) today else today.minusDays(1)
        var count = 0
        while (cursor in activeDates) {
            count += 1
            cursor = cursor.minusDays(1)
        }
        return count
    }

    /** `정답 수 * 100 / 푼 문제 수`의 내림 정수입니다. 문제가 없으면 0입니다. */
    fun accuracyPercent(
        correct: Int,
        answered: Int,
    ): Int = if (answered <= 0) 0 else (correct * 100 / answered).coerceIn(0, 100)
}

/** 두 날짜 기록을 더합니다(같은 날짜일 때만 쓰는 내부 도우미). */
private fun StudyLog.mergedWith(other: StudyLog): StudyLog =
    copy(
        questionsAnswered = questionsAnswered + other.questionsAnswered,
        questionsCorrect = questionsCorrect + other.questionsCorrect,
        flashcardsViewed = flashcardsViewed + other.flashcardsViewed,
        newlyMemorized = newlyMemorized + other.newlyMemorized,
    )
