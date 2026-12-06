package me.blog.korn123.vocabook

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.local.VocabookDatabase
import me.blog.korn123.vocabook.data.local.WrongAnswerEntity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 버전 1 DB를 올릴 때 `MIGRATION_1_2`가 `wrong_answers` 테이블을 만들고
 * 기존 단어장·단어를 그대로 두는지 확인합니다.
 *
 * 지금 DB 버전은 4이므로 `MIGRATION_2_3`·`MIGRATION_3_4`도 함께 넘겨 1 → 2 → 3 → 4 경로를 엽니다.
 * 버전 1 스키마는 `app/schemas/.../1.json`의 CREATE 문을 그대로 씁니다.
 * 마이그레이션 뒤에는 Room이 스키마를 검증하므로, 컬럼이나 인덱스가 어긋나면 여기서 실패합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WrongAnswerMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "migration-1-2.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migration1To2_createsWrongAnswersAndKeepsExistingData() =
        runBlocking {
            createVersion1Database()

            val database =
                Room
                    .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
                    .addMigrations(
                        VocabookDatabase.MIGRATION_1_2,
                        VocabookDatabase.MIGRATION_2_3,
                        VocabookDatabase.MIGRATION_3_4,
                    )
                    .allowMainThreadQueries()
                    .build()
            try {
                val deck = database.deckDao().getDecks().single()
                assertEquals("기존 단어장", deck.name)
                val word = database.wordDao().getAll().single()
                assertEquals("apple", word.term)
                assertEquals("사과", word.meaning)
                // 버전 3에서 더해진 복습 일정도 기본값(바로 복습 가능)으로 채워집니다.
                assertEquals(0L, word.nextReviewAt)
                assertEquals(0, word.reviewIntervalDays)
                assertEquals(0, word.masteryLevel)

                // 새로 생긴 wrong_answers 테이블에 기록할 수 있습니다.
                database.wrongAnswerDao().upsert(
                    WrongAnswerEntity(
                        wordId = word.id,
                        wrongCount = 2,
                        lastWrongAnswer = "책",
                        lastWrongAt = 5_000L,
                        updatedAt = 5_000L,
                    ),
                )
                assertEquals(2, database.wrongAnswerDao().getByWord(word.id)?.wrongCount)

                // 단어를 지우면 오답 기록도 함께 지워집니다(FK ON DELETE CASCADE).
                database.wordDao().delete(word.id)
                assertNull(database.wrongAnswerDao().getByWord(word.id))
            } finally {
                database.close()
            }
        }

    private fun createVersion1Database() {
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
            database.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
            database.execSQL(
                "INSERT OR REPLACE INTO room_master_table (id,identity_hash) " +
                    "VALUES(42, 'de513c0fdab2b25103b4abdc47828801')",
            )
            database.execSQL("INSERT INTO decks (name, created_at) VALUES ('기존 단어장', 1000)")
            database.execSQL(
                "INSERT INTO words (deck_id, term, meaning, example, memo, is_memorized, created_at, updated_at) " +
                    "VALUES (1, 'apple', '사과', 'I eat an apple.', '복수형 apples', 1, 1000, 1000)",
            )
            database.version = 1
        } finally {
            database.close()
        }
    }
}
