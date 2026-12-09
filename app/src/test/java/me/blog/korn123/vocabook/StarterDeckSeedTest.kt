package me.blog.korn123.vocabook

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.local.DeckDao
import me.blog.korn123.vocabook.data.local.DeckEntity
import me.blog.korn123.vocabook.data.local.ResourceStarterDeckNameProvider
import me.blog.korn123.vocabook.data.local.STARTER_DECKS
import me.blog.korn123.vocabook.data.local.StarterDeckNameProvider
import me.blog.korn123.vocabook.data.local.StarterDeckSeeder
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import me.blog.korn123.vocabook.data.local.WordDao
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
 * 기초 단어장 4권(100단어)이 새 설치와 업데이트 설치에서 어떻게 채워지는지 확인합니다.
 * 실제 Room/SQLite와 SharedPreferences를 Robolectric으로 씁니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class StarterDeckSeedTest {
    private lateinit var context: Context
    private lateinit var database: VocabookDatabase
    private lateinit var deckDao: DeckDao
    private lateinit var wordDao: WordDao

    /** 코드로 만든 단어장 이름을 쓰는 이름 제공자입니다(로캘과 무관하게 확인). */
    private val stubNames = StarterDeckNameProvider { deck -> listOf("${deck.id}-deck") }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        StarterDeckSeeder.preferences(context).edit().clear().commit()
        database =
            Room
                .inMemoryDatabaseBuilder(context, VocabookDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        deckDao = database.deckDao()
        wordDao = database.wordDao()
    }

    @After
    fun tearDown() {
        database.close()
        StarterDeckSeeder.preferences(context).edit().clear().commit()
    }

    private fun seeder(nameProvider: StarterDeckNameProvider = stubNames) =
        StarterDeckSeeder(
            deckDao = deckDao,
            wordDao = wordDao,
            preferences = StarterDeckSeeder.preferences(context),
            nameProvider = nameProvider,
            clock = { 1_000L },
        )

    @Test
    fun freshInstall_seedsFourDecksWithTwentyFiveWordsEach() =
        runBlocking {
            val didSeed = seeder().seedIfNeeded()

            assertTrue(didSeed)
            val decks = deckDao.getDecks()
            assertEquals(4, decks.size)
            assertEquals(
                listOf("animals-nature-deck", "school-family-deck", "food-home-deck", "actions-colors-feelings-deck"),
                decks.map { it.name },
            )
            decks.forEach { deck ->
                assertEquals("‘${deck.name}’ 단어 수", 25, wordDao.getByDeck(deck.id).size)
            }
            assertEquals(100, wordDao.getAll().size)
            assertTrue(StarterDeckSeeder.preferences(context).getBoolean(StarterDeckSeeder.KEY_SEEDED, false))
        }

    @Test
    fun seededWordsKeepTheCuratedContentAndOrder() =
        runBlocking {
            seeder().seedIfNeeded()

            val firstDeck = deckDao.getDecks().first()
            val saved = wordDao.getByDeck(firstDeck.id)
            val curated = STARTER_DECKS.first().words

            assertEquals(curated.map { it.term }, saved.map { it.term })
            assertEquals(curated.first().meaning, saved.first().meaning)
            assertEquals(curated.first().example, saved.first().example)
            assertEquals(curated.first().memo, saved.first().memo)
            assertFalse(saved.any { it.isMemorized })
            assertEquals(0L, saved.first().nextReviewAt)
        }

    @Test
    fun updateInstall_addsOnlyTheMissingStarterDecks() =
        runBlocking {
            // 이미 있던 권 하나(사용자가 단어를 지웠다 다시 넣은 상태)와 사용자가 만든 단어장
            val existingStarterDeck = deckDao.insert(DeckEntity(name = "animals-nature-deck", createdAt = 1L))
            wordDao.insert(WordEntity(deckId = existingStarterDeck, term = "cat", meaning = "고양이"))
            deckDao.insert(DeckEntity(name = "내 단어장", createdAt = 2L))

            val didSeed = seeder().seedIfNeeded()

            assertTrue(didSeed)
            val names = deckDao.getDecks().map { it.name }
            assertEquals(
                listOf("animals-nature-deck", "내 단어장", "school-family-deck", "food-home-deck", "actions-colors-feelings-deck"),
                names,
            )
            // 이미 있던 권은 건드리지 않고, 나머지 3권만 25단어씩 더합니다.
            assertEquals(1, wordDao.getByDeck(existingStarterDeck).size)
            assertEquals(76, wordDao.getAll().size)
        }

    @Test
    fun updateInstallFromTenWordSampleDeck_keepsItAndAddsFourDecks() =
        runBlocking {
            // 이전 버전이 넣어 두었던 샘플 단어장(10단어)
            val sampleDeck = deckDao.insert(DeckEntity(name = "기초 필수 영단어", createdAt = 1L))
            repeat(10) { index ->
                wordDao.insert(WordEntity(deckId = sampleDeck, term = "old$index", meaning = "옛 단어"))
            }

            seeder().seedIfNeeded()

            val decks = deckDao.getDecks()
            assertEquals(5, decks.size)
            assertEquals("기초 필수 영단어", decks.first().name)
            assertEquals(10, wordDao.getByDeck(sampleDeck).size)
            assertEquals(110, wordDao.getAll().size)
        }

    @Test
    @Config(qualifiers = "ko")
    fun englishStarterDeckNamesAreRecognisedOnAKoreanDevice() =
        runBlocking {
            // 영어 로캘에서 만들어진 기초 단어장이 이미 있는 경우
            deckDao.insert(DeckEntity(name = "Animals & Nature", createdAt = 1L))
            deckDao.insert(DeckEntity(name = "Food & Home", createdAt = 2L))

            val inserted = seeder(ResourceStarterDeckNameProvider(context)).insertMissingDecks()

            assertEquals(2, inserted)
            assertEquals(4, deckDao.getDecks().size)
        }

    @Test
    fun seededFlag_stopsTheCheckSoDeletedDecksDoNotComeBack() =
        runBlocking {
            seeder().seedIfNeeded()
            val starterDeck = deckDao.getDecks().first()
            deckDao.delete(starterDeck.id)

            val didSeed = seeder().seedIfNeeded()

            assertFalse("이미 확인한 뒤에는 다시 채우지 않아야 합니다.", didSeed)
            assertEquals(3, deckDao.getDecks().size)
            assertEquals(75, wordDao.getAll().size)
            assertFalse(deckDao.getDecks().any { it.name == starterDeck.name })
        }

    @Test
    fun interruptedRun_retriesWithoutDuplicatingDecksOrWords() =
        runBlocking {
            seeder().insertMissingDecks()
            // 깃발을 켜기 전에 앱이 꺼진 상태를 흉내 냅니다.
            StarterDeckSeeder.preferences(context).edit().remove(StarterDeckSeeder.KEY_SEEDED).commit()

            val didSeed = seeder().seedIfNeeded()

            assertTrue(didSeed)
            assertEquals(4, deckDao.getDecks().size)
            assertEquals(100, wordDao.getAll().size)
            assertTrue(StarterDeckSeeder.preferences(context).getBoolean(StarterDeckSeeder.KEY_SEEDED, false))
        }

    @Test
    @Config(qualifiers = "ko")
    fun koreanDevice_createsDecksWithKoreanNames() =
        runBlocking {
            seeder(ResourceStarterDeckNameProvider(context)).seedIfNeeded()

            assertEquals(
                listOf("동물과 자연", "학교와 가족", "음식과 집", "동작 · 색 · 마음"),
                deckDao.getDecks().map { it.name },
            )
        }

    @Test
    @Config(qualifiers = "en")
    fun englishDevice_createsDecksWithEnglishNames() =
        runBlocking {
            seeder(ResourceStarterDeckNameProvider(context)).seedIfNeeded()

            assertEquals(
                listOf("Animals & Nature", "School & Family", "Food & Home", "Actions, Colors & Feelings"),
                deckDao.getDecks().map { it.name },
            )
        }
}

/**
 * 새 설치에서 DB를 만들 때(`SeedCallback.onCreate`)가 4권 100단어를 넣고 깃발을 켜는지 확인합니다.
 * 콜백은 파일 DB를 처음 열 때만 불리므로 in-memory가 아니라 임시 파일 DB를 씁니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ko", application = Application::class)
class StarterDeckSeedCallbackTest {
    private val databaseName = "starter_seed_callback_test.db"

    @After
    fun tearDown() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase(databaseName)
        StarterDeckSeeder.preferences(context).edit().clear().commit()
    }

    @Test
    fun freshDatabase_getsFourDecksAndTheSeededFlag() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            StarterDeckSeeder.preferences(context).edit().clear().commit()
            val database =
                Room
                    .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
                    .addCallback(VocabookDatabase.seedCallback(context))
                    .addMigrations(VocabookDatabase.MIGRATION_1_2, VocabookDatabase.MIGRATION_2_3, VocabookDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()
            try {
                val decks = database.deckDao().getDecks()

                assertEquals(4, decks.size)
                assertEquals(listOf("동물과 자연", "학교와 가족", "음식과 집", "동작 · 색 · 마음"), decks.map { it.name })
                decks.forEach { deck ->
                    assertEquals("‘${deck.name}’ 단어 수", 25, database.wordDao().getByDeck(deck.id).size)
                }
                assertEquals(100, database.wordDao().getAll().size)
                assertTrue(
                    "새 설치 뒤에는 앱 시작 때 다시 확인하지 않도록 깃발을 켜 두어야 합니다.",
                    StarterDeckSeeder.preferences(context).getBoolean(StarterDeckSeeder.KEY_SEEDED, false),
                )
            } finally {
                database.close()
            }
        }

    @Test
    fun openingTheSameDatabaseAgain_doesNotSeedTwice() =
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val first =
                Room
                    .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
                    .addCallback(VocabookDatabase.seedCallback(context))
                    .addMigrations(VocabookDatabase.MIGRATION_1_2, VocabookDatabase.MIGRATION_2_3, VocabookDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()
            first.close()

            val second =
                Room
                    .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
                    .addCallback(VocabookDatabase.seedCallback(context))
                    .addMigrations(VocabookDatabase.MIGRATION_1_2, VocabookDatabase.MIGRATION_2_3, VocabookDatabase.MIGRATION_3_4)
                    .allowMainThreadQueries()
                    .build()
            try {
                assertEquals(4, second.deckDao().getDecks().size)
                assertEquals(100, second.wordDao().getAll().size)
            } finally {
                second.close()
            }
        }
}
