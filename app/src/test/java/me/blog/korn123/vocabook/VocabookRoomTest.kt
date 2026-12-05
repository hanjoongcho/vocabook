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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 실제 Room/SQLite 위에서 단어장·단어 저장이 동작하는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VocabookRoomTest {
    private lateinit var database: VocabookDatabase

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
    fun insertDeckAndWords_areObserved() =
        runBlocking {
            val deckDao = database.deckDao()
            val wordDao = database.wordDao()
            val deckId = deckDao.insert(DeckEntity(name = "토익", createdAt = 1_000L))
            wordDao.insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", createdAt = 1_000L))
            wordDao.insert(WordEntity(deckId = deckId, term = "book", meaning = "책", createdAt = 1_001L))

            assertEquals(listOf("토익"), deckDao.observeDecks().first().map { it.name })
            assertEquals(listOf("apple", "book"), wordDao.observeByDeck(deckId).first().map { it.term })
            assertEquals(2, wordDao.observeAll().first().size)
        }

    @Test
    fun deleteDeck_cascadesItsWords() =
        runBlocking {
            val deckDao = database.deckDao()
            val wordDao = database.wordDao()
            val deckId = deckDao.insert(DeckEntity(name = "토익", createdAt = 1_000L))
            wordDao.insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과"))
            wordDao.insert(WordEntity(deckId = deckId, term = "book", meaning = "책"))

            deckDao.delete(deckId)

            assertTrue(deckDao.getDecks().isEmpty())
            assertTrue(wordDao.getAll().isEmpty())
        }

    @Test
    fun sameTermInSameDeck_isIgnoredButOtherDecksCanRepeatIt() =
        runBlocking {
            val deckDao = database.deckDao()
            val wordDao = database.wordDao()
            val first = deckDao.insert(DeckEntity(name = "첫 번째", createdAt = 1_000L))
            val second = deckDao.insert(DeckEntity(name = "두 번째", createdAt = 2_000L))

            val inserted = wordDao.insert(WordEntity(deckId = first, term = "apple", meaning = "사과"))
            val duplicate = wordDao.insert(WordEntity(deckId = first, term = "apple", meaning = "사과2"))
            val otherDeck = wordDao.insert(WordEntity(deckId = second, term = "apple", meaning = "사과"))

            assertTrue(inserted > 0L)
            assertEquals(-1L, duplicate)
            assertTrue(otherDeck > 0L)
            assertEquals("사과", wordDao.getByDeck(first).single().meaning)
        }

    @Test
    fun setMemorized_updatesFlagAndTimestamp() =
        runBlocking {
            val deckDao = database.deckDao()
            val wordDao = database.wordDao()
            val deckId = deckDao.insert(DeckEntity(name = "토익", createdAt = 1_000L))
            val wordId = wordDao.insert(WordEntity(deckId = deckId, term = "apple", meaning = "사과", updatedAt = 1_000L))

            wordDao.setMemorized(wordId, true, now = 5_000L)

            val saved = wordDao.getById(wordId)
            assertTrue(saved?.isMemorized == true)
            assertEquals(5_000L, saved?.updatedAt)

            wordDao.setMemorized(wordId, false, now = 6_000L)
            assertFalse(wordDao.getById(wordId)?.isMemorized == true)
        }

    @Test
    fun importCsv_addsNewWordsAndSkipsExistingAndBlankRows() =
        runBlocking {
            val repository = DefaultVocabookRepository(database.deckDao(), database.wordDao(), database.wrongAnswerDao())
            val deckId = repository.createDeck("가져오기")
            repository.addWord(deckId, term = "apple", meaning = "사과", example = "", memo = "")

            val summary =
                repository.importCsv(
                    deckId,
                    """
                    word,meaning,example,memo
                    apple,사과,Already here,
                    book,책,A good book,
                    ,빈 단어,
                    water,물,I drink water.,메모
                    book,책,중복,
                    """.trimIndent(),
                )

            assertEquals(2, summary.imported)
            // 빈 단어 1줄 + 이미 있던 apple + 파일 안에서 겹친 book 1줄
            assertEquals(3, summary.skipped)
            assertEquals(listOf("apple", "book", "water"), repository.wordsFor(deckId).map { it.term })
        }

    @Test
    fun exportCsv_writesAllWordsOfDeck() =
        runBlocking {
            val repository = DefaultVocabookRepository(database.deckDao(), database.wordDao(), database.wrongAnswerDao())
            val deckId = repository.createDeck("내보내기")
            repository.addWord(deckId, term = "apple", meaning = "사과", example = "An apple.", memo = "")
            repository.addWord(deckId, term = "book", meaning = "책", example = "", memo = "read a book")

            val csv = repository.exportCsv(deckId)

            assertEquals("word,meaning,example,memo", csv.lines().first())
            assertTrue(csv.contains("apple,사과,An apple.,"))
            assertTrue(csv.contains("book,책,,read a book"))
        }
}
