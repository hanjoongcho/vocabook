package me.blog.korn123.vocabook

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import me.blog.korn123.vocabook.data.local.VocabookDatabase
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
 * 버전 3 DB를 버전 4로 올릴 때 `MIGRATION_3_4`가 `study_logs` 테이블을 만들고
 * 기존 단어장·단어·오답·복습 일정을 그대로 두는지 확인합니다.
 *
 * 버전 3 스키마는 `app/schemas/.../3.json`의 CREATE 문과 identity hash를 그대로 쓰고,
 * 마이그레이션 뒤에는 Room이 스키마를 검증하므로 컬럼·기본키가 어긋나면 여기서 실패합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudyLogMigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "migration-3-4.db"

    @Before
    fun setUp() {
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(databaseName)
    }

    @Test
    fun migration3To4_createsStudyLogsAndKeepsExistingData() =
        runBlocking {
            createVersion3Database()

            val database = openVersion4Database()
            try {
                // 기존 단어와 복습 일정은 그대로입니다.
                val deck = database.deckDao().getDecks().single()
                assertEquals("기존 단어장", deck.name)
                val word = database.wordDao().getAll().single()
                assertEquals("apple", word.term)
                assertEquals("사과", word.meaning)
                assertTrue(word.isMemorized)
                assertEquals(50_000L, word.nextReviewAt)
                assertEquals(3, word.reviewIntervalDays)
                assertEquals(2, word.masteryLevel)
                assertEquals(40_000L, word.lastReviewedAt)
                assertEquals(2, database.wrongAnswerDao().getByWord(word.id)?.wrongCount)

                // 새로 생긴 study_logs는 비어 있습니다.
                assertEquals(emptyList<String>(), database.studyLogDao().getAll().map { it.date })

                // 날짜 하나에 행 하나로 누적됩니다.
                database.studyLogDao().accumulate(
                    date = "2026-12-06",
                    questionsAnswered = 10,
                    questionsCorrect = 7,
                    flashcardsViewed = 5,
                    newlyMemorized = 2,
                    now = 1_000L,
                )
                database.studyLogDao().accumulate(
                    date = "2026-12-06",
                    questionsAnswered = 4,
                    questionsCorrect = 4,
                    flashcardsViewed = 0,
                    newlyMemorized = 0,
                    now = 2_000L,
                )
                database.studyLogDao().accumulate(
                    date = "2026-12-07",
                    questionsAnswered = 0,
                    questionsCorrect = 0,
                    flashcardsViewed = 6,
                    newlyMemorized = 1,
                    now = 3_000L,
                )

                val firstDay = database.studyLogDao().getByDate("2026-12-06")!!
                assertEquals(14, firstDay.questionsAnswered)
                assertEquals(11, firstDay.questionsCorrect)
                assertEquals(5, firstDay.flashcardsViewed)
                assertEquals(2, firstDay.newlyMemorized)
                assertEquals(2_000L, firstDay.updatedAt)
                val secondDay = database.studyLogDao().getByDate("2026-12-07")!!
                assertEquals(6, secondDay.flashcardsViewed)
                assertEquals(1, secondDay.newlyMemorized)
                assertEquals(listOf("2026-12-06", "2026-12-07"), database.studyLogDao().getAll().map { it.date })

                // 학습 기록은 단어·오답과 독립이라 단어를 지워도 남습니다.
                database.wordDao().delete(word.id)
                assertNull(database.wrongAnswerDao().getByWord(word.id))
                assertEquals(2, database.studyLogDao().getAll().size)
            } finally {
                database.close()
            }
        }

    private fun openVersion4Database(): VocabookDatabase =
        Room
            .databaseBuilder(context, VocabookDatabase::class.java, databaseName)
            .addMigrations(
                VocabookDatabase.MIGRATION_1_2,
                VocabookDatabase.MIGRATION_2_3,
                VocabookDatabase.MIGRATION_3_4,
            )
            .allowMainThreadQueries()
            .build()

    private fun createVersion3Database() {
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
                    "`next_review_at` INTEGER NOT NULL DEFAULT 0, " +
                    "`review_interval_days` INTEGER NOT NULL DEFAULT 0, " +
                    "`mastery_level` INTEGER NOT NULL DEFAULT 0, " +
                    "`last_reviewed_at` INTEGER NOT NULL DEFAULT 0, " +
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
                    "VALUES(42, '2347296a739b581b6b9a21d6a51589c2')",
            )
            database.execSQL("INSERT INTO decks (name, created_at) VALUES ('기존 단어장', 1000)")
            database.execSQL(
                "INSERT INTO words (deck_id, term, meaning, example, memo, is_memorized, created_at, updated_at, " +
                    "next_review_at, review_interval_days, mastery_level, last_reviewed_at) " +
                    "VALUES (1, 'apple', '사과', 'I eat an apple.', '복수형 apples', 1, 1000, 1000, 50000, 3, 2, 40000)",
            )
            database.execSQL(
                "INSERT INTO wrong_answers (word_id, wrong_count, is_active, last_wrong_answer, last_wrong_at, updated_at) " +
                    "VALUES (1, 2, 1, '책', 45000, 45000)",
            )
            database.version = 3
        } finally {
            database.close()
        }
    }
}
