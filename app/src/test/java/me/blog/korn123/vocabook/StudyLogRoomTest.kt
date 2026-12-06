package me.blog.korn123.vocabook

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.DefaultStudyStatsRepository
import me.blog.korn123.vocabook.data.local.StudyLogEntity
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 학습 기록이 날짜별로 누적되는지 확인합니다.
 * 기기 시간대를 `Asia/Seoul`로 고정해 날짜 경계를 결정적으로 만듭니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudyLogRoomTest {
    private lateinit var database: VocabookDatabase
    private var now: Long = seoulMillis(2026, 12, 6, 10, 0)

    private val repository: DefaultStudyStatsRepository
        get() = DefaultStudyStatsRepository(database.studyLogDao(), clock = { now }, zoneId = seoul)

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"))
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, VocabookDatabase::class.java)
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun tearDown() {
        database.close()
        TimeZone.setDefault(null)
    }

    @Test
    fun quizSessionsOnSameDay_accumulateIntoOneRow() =
        runBlocking {
            repository.recordQuizSession(answered = 10, correct = 6)
            repository.recordQuizSession(answered = 4, correct = 4)

            val row = database.studyLogDao().getByDate("2026-12-06")!!
            assertEquals(14, row.questionsAnswered)
            assertEquals(10, row.questionsCorrect)
            assertEquals(0, row.flashcardsViewed)
            assertEquals(now, row.updatedAt)
            assertEquals(1, database.studyLogDao().getAll().size)
        }

    @Test
    fun flashcardSession_addsViewedAndNewlyMemorized() =
        runBlocking {
            repository.recordFlashcardSession(viewed = 8, newlyMemorized = 3)
            repository.recordFlashcardSession(viewed = 2, newlyMemorized = 1)

            val row = database.studyLogDao().getByDate("2026-12-06")!!
            assertEquals(0, row.questionsAnswered)
            assertEquals(10, row.flashcardsViewed)
            assertEquals(4, row.newlyMemorized)
        }

    @Test
    fun mixedSessionsOnDifferentDays_makeSeparateRows() =
        runBlocking {
            repository.recordQuizSession(answered = 5, correct = 2)
            now = seoulMillis(2026, 12, 7, 8, 30)
            repository.recordFlashcardSession(viewed = 6, newlyMemorized = 2)
            now = seoulMillis(2026, 12, 7, 22, 0)
            repository.recordQuizSession(answered = 3, correct = 3)

            val monday = database.studyLogDao().getByDate("2026-12-06")!!
            val tuesday = database.studyLogDao().getByDate("2026-12-07")!!
            assertEquals(5, monday.questionsAnswered)
            assertEquals(0, monday.flashcardsViewed)
            assertEquals(3, tuesday.questionsAnswered)
            assertEquals(6, tuesday.flashcardsViewed)
            assertEquals(2, tuesday.newlyMemorized)
            assertEquals(listOf("2026-12-06", "2026-12-07"), database.studyLogDao().getAll().map { it.date })
        }

    @Test
    fun logs_areObservedInDateOrderAndParsedToLocalDates() =
        runBlocking {
            now = seoulMillis(2026, 12, 7, 9, 0)
            repository.recordQuizSession(answered = 1, correct = 1)
            now = seoulMillis(2026, 12, 5, 9, 0)
            repository.recordQuizSession(answered = 2, correct = 0)

            val logs = repository.observeLogs().first()

            assertEquals(
                listOf(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 7)),
                logs.map { it.date },
            )
            assertEquals(2, logs.first().questionsAnswered)
        }

    @Test
    fun emptySessions_doNotCreateRows() =
        runBlocking {
            repository.recordQuizSession(answered = 0, correct = 0)
            repository.recordFlashcardSession(viewed = 0, newlyMemorized = 0)

            assertNull(database.studyLogDao().getByDate("2026-12-06"))
            assertEquals(0, database.studyLogDao().getAll().size)
        }

    @Test
    fun correctCount_isClampedToAnsweredCount() =
        runBlocking {
            repository.recordQuizSession(answered = 3, correct = 5)

            val row = database.studyLogDao().getByDate("2026-12-06")!!
            assertEquals(3, row.questionsAnswered)
            assertEquals(3, row.questionsCorrect)
        }

    @Test
    fun brokenStoredDates_areIgnoredWhenReadingLogs() =
        runBlocking {
            database.studyLogDao().accumulate(
                date = "2026-13-01",
                questionsAnswered = 5,
                questionsCorrect = 1,
                flashcardsViewed = 0,
                newlyMemorized = 0,
                now = 1_000L,
            )
            database.studyLogDao().accumulate(
                date = "2026-12-06",
                questionsAnswered = 2,
                questionsCorrect = 2,
                flashcardsViewed = 0,
                newlyMemorized = 0,
                now = 2_000L,
            )

            val logs = repository.observeLogs().first()

            assertEquals(listOf(LocalDate.of(2026, 12, 6)), logs.map { it.date })
        }

    @Test
    fun getSince_readsOnlyRecentDates() =
        runBlocking {
            database.studyLogDao().accumulate("2026-11-30", 1, 1, 0, 0, 1L)
            database.studyLogDao().accumulate("2026-12-05", 1, 1, 0, 0, 1L)
            database.studyLogDao().accumulate("2026-12-06", 1, 1, 0, 0, 1L)

            val recent = database.studyLogDao().getSince("2026-12-05")

            assertEquals(listOf("2026-12-05", "2026-12-06"), recent.map { it.date })
        }

    @Test
    fun studyLogEntity_defaultsToZeroCounts() {
        val entity = StudyLogEntity(date = "2026-12-06")

        assertEquals(0, entity.questionsAnswered)
        assertEquals(0, entity.questionsCorrect)
        assertEquals(0, entity.flashcardsViewed)
        assertEquals(0, entity.newlyMemorized)
        assertEquals(0L, entity.updatedAt)
    }

    private companion object {
        private val seoul: ZoneId = ZoneId.of("Asia/Seoul")

        fun seoulMillis(
            year: Int,
            month: Int,
            day: Int,
            hour: Int = 0,
            minute: Int = 0,
        ): Long = LocalDateTime.of(year, month, day, hour, minute).atZone(seoul).toInstant().toEpochMilli()
    }
}
