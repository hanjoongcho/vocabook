package me.blog.korn123.vocabook

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.DefaultVocabookRepository
import me.blog.korn123.vocabook.data.local.DeckEntity
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import me.blog.korn123.vocabook.data.local.WordEntity
import me.blog.korn123.vocabook.domain.ReviewResult
import me.blog.korn123.vocabook.domain.ReviewScheduler
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 복습 일정이 저장되고 오늘 복습 대상이 걸러지는지 확인합니다.
 * 기기 시간대를 `Asia/Seoul`로 고정해 날짜 경계를 결정적으로 만듭니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReviewRoomTest {
    private lateinit var database: VocabookDatabase
    private var now: Long = seoulMillis(2026, 12, 6, 9, 0)

    private val repository: DefaultVocabookRepository
        get() = DefaultVocabookRepository(database.deckDao(), database.wordDao(), database.wrongAnswerDao()) { now }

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
    fun newWord_isDueTodayAndRememberedSchedulesTomorrow() =
        runBlocking {
            val wordId = addWord("apple", "사과")

            val todayStart = ReviewScheduler.startOfDay(now)
            assertEquals(listOf(wordId), repository.dueWords(todayStart).map { it.id })

            repository.recordReview(wordId, ReviewResult.Remembered)

            val saved = repository.wordsFor(null).single()
            assertEquals(seoulMillis(2026, 12, 7), saved.nextReviewAt)
            assertEquals(1, saved.reviewIntervalDays)
            assertEquals(1, saved.masteryLevel)
            assertEquals(now, saved.lastReviewedAt)
            // 오늘은 더 이상 복습 대상이 아니고, 내일 자정부터 대상입니다.
            assertTrue(repository.dueWords(todayStart).isEmpty())
            assertEquals(listOf(wordId), repository.dueWords(seoulMillis(2026, 12, 7)).map { it.id })
        }

    @Test
    fun forgot_dropsMasteryAndComesBackTomorrow() =
        runBlocking {
            val wordId = addWord("apple", "사과")
            repository.recordReview(wordId, ReviewResult.Remembered)
            now = seoulMillis(2026, 12, 7, 8, 0)
            repository.recordReview(wordId, ReviewResult.Remembered)
            val before = repository.wordsFor(null).single()
            assertEquals(3, before.reviewIntervalDays)
            assertEquals(2, before.masteryLevel)

            now = seoulMillis(2026, 12, 10, 21, 30)
            repository.recordReview(wordId, ReviewResult.Forgot)

            val saved = repository.wordsFor(null).single()
            assertEquals(1, saved.reviewIntervalDays)
            assertEquals(1, saved.masteryLevel)
            assertEquals(seoulMillis(2026, 12, 11), saved.nextReviewAt)
            assertEquals(now, saved.lastReviewedAt)
        }

    @Test
    fun hintedReview_keepsMasteryAndComesBackTomorrow() =
        runBlocking {
            val wordId = addWord("apple", "사과")
            repository.recordReview(wordId, ReviewResult.Remembered)
            now = seoulMillis(2026, 12, 7, 8, 0)
            repository.recordReview(wordId, ReviewResult.Remembered)

            now = seoulMillis(2026, 12, 10, 8, 0)
            repository.recordReview(wordId, ReviewResult.Hinted)

            val saved = repository.wordsFor(null).single()
            assertEquals(2, saved.masteryLevel)
            assertEquals(1, saved.reviewIntervalDays)
            assertEquals(seoulMillis(2026, 12, 11), saved.nextReviewAt)
        }

    @Test
    fun dueWords_returnsOverdueWordsInScheduleOrder() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val later = database.wordDao().insert(WordEntity(deckId = deckId, term = "book", meaning = "책", nextReviewAt = seoulMillis(2026, 12, 6)))
            val overdue = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", nextReviewAt = seoulMillis(2026, 12, 3)))
            val future = database.wordDao().insert(WordEntity(deckId = deckId, term = "water", meaning = "물", nextReviewAt = seoulMillis(2026, 12, 9)))

            val due = repository.dueWords(ReviewScheduler.startOfDay(now)).map { it.id }

            assertEquals(listOf(overdue, later), due)
            assertFalse(due.contains(future))
        }

    @Test
    fun editingWord_keepsItsReviewSchedule() =
        runBlocking {
            val wordId = addWord("apple", "사과")
            repository.recordReview(wordId, ReviewResult.Remembered)

            now = seoulMillis(2026, 12, 6, 12, 0)
            repository.updateWord(wordId, term = "apple", meaning = "사과(과일)", example = "", memo = "")

            val words = repository.observeAllWords().first()
            val saved = words.single()
            assertEquals("사과(과일)", saved.meaning)
            assertEquals(seoulMillis(2026, 12, 7), saved.nextReviewAt)
            assertEquals(1, saved.reviewIntervalDays)
            assertEquals(1, saved.masteryLevel)
        }

    @Test
    fun importedWords_areDueImmediately() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))

            val summary = repository.importCsv(deckId, "word,meaning\napple,사과\ntriage,분류")

            assertEquals(2, summary.imported)
            val due = repository.dueWords(ReviewScheduler.startOfDay(now))
            assertEquals(listOf("apple", "triage"), due.map { it.term })
            assertTrue(due.all { it.nextReviewAt == 0L && it.isReviewNew })
        }

    private suspend fun addWord(
        term: String,
        meaning: String,
    ): Long {
        val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
        return database.wordDao().insert(
            WordEntity(
                deckId = deckId,
                term = term,
                meaning = meaning,
                createdAt = now,
                updatedAt = now,
            ),
        )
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
