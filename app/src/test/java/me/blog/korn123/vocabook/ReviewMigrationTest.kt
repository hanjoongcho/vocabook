package me.blog.korn123.vocabook

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import me.blog.korn123.vocabook.data.local.WordEntity
import me.blog.korn123.vocabook.data.local.WrongAnswerEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 버전 2 DB를 버전 3으로 올릴 때 `MIGRATION_2_3`이 `words`에 복습 일정 컬럼을 더하고
 * 기존 단어를 `next_review_at = 0`(바로 복습 가능)으로 채우는지 확인합니다.
 *
 * 버전 2 스키마는 `app/schemas/.../2.json`의 CREATE 문을 그대로 쓰고, identity hash도 2.json 값을
 * 넣어 Room이 마이그레이션을 수행하게 합니다. 마이그레이션 뒤에는 Room이 스키마를 검증하므로
 * 컬럼·인덱스·기본값이 어긋나면 여기서 실패합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReviewMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "migration-2-3.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migration2To3_addsReviewColumnsAndKeepsExistingWords() =
        runBlocking {
            createVersion2Database()

            val database = openVersion3Database()
            try {
                val word = database.wordDao().getAll().single()
                assertEquals("apple", word.term)
                assertEquals("사과", word.meaning)
                // 기존 단어는 바로 복습할 수 있도록 채워집니다.
                assertEquals(0L, word.nextReviewAt)
                assertEquals(0, word.reviewIntervalDays)
                assertEquals(0, word.masteryLevel)
                assertEquals(0L, word.lastReviewedAt)

                // 예정일이 오늘 자정(1000)보다 이르거나 같으면 오늘 복습 대상입니다.
                assertEquals(listOf(word.id), database.wordDao().getDue(dueBefore = 1_000L).map { it.id })

                // 평가를 저장하면 예정일이 미래로 밀려 오늘 복습 대상에서 빠집니다.
                database.wordDao().update(
                    word.copy(
                        nextReviewAt = 50_000L,
                        reviewIntervalDays = 1,
                        masteryLevel = 1,
                        lastReviewedAt = 40_000L,
                    ),
                )
                val scheduled = database.wordDao().getById(word.id)!!
                assertEquals(50_000L, scheduled.nextReviewAt)
                assertEquals(1, scheduled.reviewIntervalDays)
                assertEquals(1, scheduled.masteryLevel)
                assertEquals(40_000L, scheduled.lastReviewedAt)
                assertTrue(database.wordDao().getDue(dueBefore = 1_000L).isEmpty())
                assertEquals(listOf(word.id), database.wordDao().getDue(dueBefore = 50_000L).map { it.id })

                // 새로 넣는 단어도 기본값(바로 복습 가능)으로 들어갑니다.
                val deckId = database.deckDao().getDecks().single().id
                val newId =
                    database.wordDao().insert(
                        WordEntity(deckId = deckId, term = "book", meaning = "책", createdAt = 2_000L),
                    )
                val newWord = database.wordDao().getById(newId)!!
                assertEquals(0L, newWord.nextReviewAt)
                assertEquals(0, newWord.reviewIntervalDays)
                assertEquals(0, newWord.masteryLevel)

                // 버전 2에서 만들어진 wrong_answers 테이블과 CASCADE도 그대로 동작합니다.
                database.wrongAnswerDao().upsert(
                    WrongAnswerEntity(
                        wordId = word.id,
                        wrongCount = 1,
                        lastWrongAnswer = "책",
                        lastWrongAt = 3_000L,
                        updatedAt = 3_000L,
                    ),
                )
                database.wordDao().delete(word.id)
                assertNull(database.wrongAnswerDao().getByWord(word.id))
            } finally {
                database.close()
            }
        }

    private fun openVersion3Database(): VocabookDatabase =
        Room
            .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
            .addMigrations(VocabookDatabase.MIGRATION_1_2, VocabookDatabase.MIGRATION_2_3, VocabookDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()

    private fun createVersion2Database() {
        val file = context.getDatabasePath(databaseName)
        file.parentFile?.mkdirs()
        val database = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `decks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, `created_at` INTEGER NOT NULL)",
            )
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `words` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`deck_id` INTEGER NOT NULL, `term` TEXT NOT NULL, `meaning` TEXT NOT NULL, " +
                    "`example` TEXT NOT NULL, `memo` TEXT NOT NULL, `is_memorized` INTEGER NOT NULL, " +
                    "`created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`deck_id`) REFERENCES `decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_words_deck_id` ON `words` (`deck_id`)")
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_words_deck_id_term` ON `words` (`deck_id`, `term`)")
            database.execSQL(
                "CREATE TABLE IF NOT EXISTS `wrong_answers` (`word_id` INTEGER NOT NULL, " +
                    "`wrong_count` INTEGER NOT NULL, `is_active` INTEGER NOT NULL, " +
                    "`last_wrong_answer` TEXT NOT NULL, `last_wrong_at` INTEGER NOT NULL, " +
                    "`updated_at` INTEGER NOT NULL, PRIMARY KEY(`word_id`), " +
                    "FOREIGN KEY(`word_id`) REFERENCES `words`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_wrong_answers_is_active` ON `wrong_answers` (`is_active`)")
            database.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
            database.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id,identity_hash) " +
                    "VALUES(42, 'b82ebb41746d5b6b75b8d326707d9a72')",
            )
            database.execSQL("INSERT INTO decks (name, created_at) VALUES ('기존 단어장', 1000)")
            database.execSQL(
                "INSERT INTO words (deck_id, term, meaning, example, memo, is_memorized, created_at, updated_at) " +
                    "VALUES (1, 'apple', '사과', 'I eat an apple.', '복수형 apples', 1, 1000, 1000)",
            )
            database.version = 2
        } finally {
            database.close()
        }
    }
}
