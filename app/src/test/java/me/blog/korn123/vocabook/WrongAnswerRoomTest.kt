package me.blog.korn123.vocabook

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.DefaultVocabookRepository
import me.blog.korn123.vocabook.data.local.DeckEntity
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import me.blog.korn123.vocabook.data.local.WordEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 오답 노트 기록이 쌓이고 풀리는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WrongAnswerRoomTest {
    private lateinit var database: VocabookDatabase
    private var now: Long = 1_000L

    private val repository: DefaultVocabookRepository
        get() = DefaultVocabookRepository(database.deckDao(), database.wordDao(), database.wrongAnswerDao()) { now }

    @Before
    fun setUp() {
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
    }

    @Test
    fun recordWrongAnswer_keepsOneRowAndAccumulatesCount() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))

            repository.recordWrongAnswer(wordId, chosenAnswer = "책")
            now = 2_000L
            repository.recordWrongAnswer(wordId, chosenAnswer = "물")

            val answers = repository.wrongAnswers()
            assertEquals(1, answers.size)
            assertEquals(2, answers.single().wrongCount)
            assertEquals("물", answers.single().lastWrongAnswer)
            assertEquals(2_000L, answers.single().lastWrongAt)
            assertTrue(answers.single().isActive)
        }

    @Test
    fun recordWrongAnswer_withoutChoiceText_storesEmptyAnswerForFlashcard() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))

            repository.recordWrongAnswer(wordId, chosenAnswer = "")

            assertEquals("", repository.wrongAnswers().single().lastWrongAnswer)
        }

    @Test
    fun releaseWrongAnswer_deactivatesButKeepsHistory() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))
            repository.recordWrongAnswer(wordId, chosenAnswer = "책")
            repository.recordWrongAnswer(wordId, chosenAnswer = "책")

            now = 5_000L
            repository.releaseWrongAnswer(wordId)

            val saved = repository.wrongAnswers().single()
            assertFalse(saved.isActive)
            assertEquals(2, saved.wrongCount)
            assertEquals(5_000L, saved.updatedAt)
            assertTrue(repository.observeWrongAnswers().first().single().wrongCount == 2)
        }

    @Test
    fun recordWrongAnswer_afterRelease_reactivatesTheSameRow() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))
            repository.recordWrongAnswer(wordId, chosenAnswer = "책")
            repository.releaseWrongAnswer(wordId)

            now = 9_000L
            repository.recordWrongAnswer(wordId, chosenAnswer = "물")

            val saved = repository.wrongAnswers().single()
            assertTrue(saved.isActive)
            assertEquals(2, saved.wrongCount)
            assertEquals("물", saved.lastWrongAnswer)
        }

    @Test
    fun clearWrongAnswers_deactivatesOnlyTheRequestedDeck() =
        runBlocking {
            val deckDao = database.deckDao()
            val wordDao = database.wordDao()
            val first = deckDao.insert(DeckEntity(name = "첫 번째", createdAt = 1L))
            val second = deckDao.insert(DeckEntity(name = "두 번째", createdAt = 2L))
            val firstWord = wordDao.insert(WordEntity(deckId = first, term = "apple", meaning = "사과", createdAt = 1L))
            val secondWord = wordDao.insert(WordEntity(deckId = second, term = "book", meaning = "책", createdAt = 2L))
            repository.recordWrongAnswer(firstWord, "책")
            repository.recordWrongAnswer(secondWord, "사과")

            val cleared = repository.clearWrongAnswers(first)

            assertEquals(1, cleared)
            val answers = repository.wrongAnswers().associateBy { it.wordId }
            assertFalse(answers.getValue(firstWord).isActive)
            assertTrue(answers.getValue(secondWord).isActive)

            now = 7_000L
            assertEquals(1, repository.clearWrongAnswers(deckId = null))
            assertTrue(repository.wrongAnswers().none { it.isActive })
            assertEquals(0, repository.clearWrongAnswers(deckId = null))
        }

    @Test
    fun deletingWord_removesItsWrongAnswer() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))
            repository.recordWrongAnswer(wordId, "책")

            repository.deleteWord(wordId)

            assertNull(database.wrongAnswerDao().getByWord(wordId))
            assertTrue(repository.observeWrongAnswers().first().isEmpty())
        }

    @Test
    fun deletingDeck_removesWrongAnswersOfItsWords() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordId = database.wordDao().insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))
            repository.recordWrongAnswer(wordId, "책")

            repository.deleteDeck(deckId)

            assertTrue(repository.wrongAnswers().isEmpty())
        }

    @Test
    fun observeWrongAnswers_ordersByWrongCountDescending() =
        runBlocking {
            val deckId = database.deckDao().insert(DeckEntity(name = "토익", createdAt = 1L))
            val wordDao = database.wordDao()
            val once = wordDao.insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1L))
            val threeTimes = wordDao.insert(WordEntity(deckId = deckId, term = "book", meaning = "책", createdAt = 2L))
            repository.recordWrongAnswer(once, "책")
            repeat(3) { repository.recordWrongAnswer(threeTimes, "사과") }

            assertEquals(listOf(threeTimes, once), repository.observeWrongAnswers().first().map { it.wordId })
        }
}
