package me.blog.korn123.vocabook.data

import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.vocabook.data.local.StudyLogDao
import me.blog.korn123.vocabook.data.local.StudyLogEntity
import me.blog.korn123.vocabook.domain.StudyStats
import me.blog.korn123.vocabook.model.StudyLog

/**
 * 일별 학습 기록(`study_logs`)을 읽고 쓰는 저장소입니다.
 *
 * 화면은 이 인터페이스만 쓰고, 날짜(로컬 `yyyy-MM-dd`)를 정하는 일은 저장소가 맡습니다.
 * 저장 시각은 `clock`으로 주입해 테스트에서 날짜를 고정할 수 있습니다.
 */
interface StudyStatsRepository {
    /** 날짜 오름차순 전체 학습 기록을 관찰합니다. */
    fun observeLogs(): Flow<List<StudyLog>>

    /** 퀴즈·집중 복습 한 판을 마쳤을 때 푼 문제 수와 점수에 들어간 정답 수를 그날에 더합니다. */
    suspend fun recordQuizSession(
        answered: Int,
        correct: Int,
    )

    /** 플래시카드(일반·오늘의 복습) 한 판을 마쳤을 때 넘긴 카드 수와 새로 외운 수를 그날에 더합니다. */
    suspend fun recordFlashcardSession(
        viewed: Int,
        newlyMemorized: Int,
    )
}

class DefaultStudyStatsRepository(
    private val studyLogDao: StudyLogDao,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) : StudyStatsRepository {
    override fun observeLogs(): Flow<List<StudyLog>> =
        studyLogDao.observeAll().map { rows -> rows.mapNotNull(StudyLogEntity::toModel) }

    override suspend fun recordQuizSession(
        answered: Int,
        correct: Int,
    ) {
        val answeredCount = answered.coerceAtLeast(0)
        if (answeredCount == 0) {
            return
        }
        accumulate(
            questionsAnswered = answeredCount,
            questionsCorrect = correct.coerceIn(0, answeredCount),
        )
    }

    override suspend fun recordFlashcardSession(
        viewed: Int,
        newlyMemorized: Int,
    ) {
        val viewedCount = viewed.coerceAtLeast(0)
        val memorizedCount = newlyMemorized.coerceIn(0, viewedCount)
        if (viewedCount == 0 && memorizedCount == 0) {
            return
        }
        accumulate(
            flashcardsViewed = viewedCount,
            newlyMemorized = memorizedCount,
        )
    }

    private suspend fun accumulate(
        questionsAnswered: Int = 0,
        questionsCorrect: Int = 0,
        flashcardsViewed: Int = 0,
        newlyMemorized: Int = 0,
    ) {
        val now = clock()
        studyLogDao.accumulate(
            date = StudyStats.storageDate(StudyStats.localDate(now, zoneId)),
            questionsAnswered = questionsAnswered,
            questionsCorrect = questionsCorrect,
            flashcardsViewed = flashcardsViewed,
            newlyMemorized = newlyMemorized,
            now = now,
        )
    }
}

private fun StudyLogEntity.toModel(): StudyLog? {
    val localDate = StudyStats.parseDate(date) ?: return null
    return StudyLog(
        date = localDate,
        questionsAnswered = questionsAnswered,
        questionsCorrect = questionsCorrect,
        flashcardsViewed = flashcardsViewed,
        newlyMemorized = newlyMemorized,
    )
}
