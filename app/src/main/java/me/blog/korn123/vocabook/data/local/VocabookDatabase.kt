package me.blog.korn123.vocabook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import me.blog.korn123.vocabook.R

@Database(
    entities = [
        DeckEntity::class,
        WordEntity::class,
        WrongAnswerEntity::class,
        StudyLogEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class VocabookDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao

    abstract fun wordDao(): WordDao

    abstract fun wrongAnswerDao(): WrongAnswerDao

    abstract fun studyLogDao(): StudyLogDao

    companion object {
        const val DATABASE_NAME: String = "vocabook.db"

        /**
         * 버전 1(`decks`·`words`만 있던 스키마)에 오답 노트 테이블을 더합니다.
         * 기존 단어·단어장 데이터는 그대로 두고 `wrong_answers`만 새로 만듭니다.
         */
        val MIGRATION_1_2: Migration =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `wrong_answers` (" +
                            "`word_id` INTEGER NOT NULL, " +
                            "`wrong_count` INTEGER NOT NULL, " +
                            "`is_active` INTEGER NOT NULL, " +
                            "`last_wrong_answer` TEXT NOT NULL, " +
                            "`last_wrong_at` INTEGER NOT NULL, " +
                            "`updated_at` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`word_id`), " +
                            "FOREIGN KEY(`word_id`) REFERENCES `words`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_wrong_answers_is_active` " +
                            "ON `wrong_answers` (`is_active`)",
                    )
                }
            }

        /**
         * 버전 2에 복습 주기(SRS) 일정을 더합니다.
         * `words`에 복습 예정일·간격·숙련도·마지막 복습 시각을 추가하고, 기존 단어는
         * `next_review_at = 0`(바로 복습 가능)으로 채웁니다.
         */
        val MIGRATION_2_3: Migration =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE `words` ADD COLUMN `next_review_at` INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE `words` ADD COLUMN `review_interval_days` INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE `words` ADD COLUMN `mastery_level` INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE `words` ADD COLUMN `last_reviewed_at` INTEGER NOT NULL DEFAULT 0")
                }
            }

        /**
         * 버전 3에 학습 통계용 일별 학습 기록 테이블을 더합니다.
         * 날짜(`yyyy-MM-dd`) 하나에 행 하나이고, 퀴즈·플래시카드 판을 마칠 때 값이 누적됩니다.
         * 기존 단어장·단어·오답·복습 일정은 그대로 둡니다.
         */
        val MIGRATION_3_4: Migration =
            object : Migration(3, 4) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `study_logs` (" +
                            "`date` TEXT NOT NULL, " +
                            "`questions_answered` INTEGER NOT NULL, " +
                            "`questions_correct` INTEGER NOT NULL, " +
                            "`flashcards_viewed` INTEGER NOT NULL, " +
                            "`newly_memorized` INTEGER NOT NULL, " +
                            "`updated_at` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`date`))",
                    )
                }
            }

        /**
         * 첫 실행 시 바로 써 볼 수 있도록 넣어 두는 샘플 단어입니다.
         * 앱을 지웠다 다시 설치하지 않는 한 다시 넣지 않습니다.
         * 단어장 이름은 기기 언어를 따르는 `sample_deck_name` 리소스를 쓰고,
         * 단어 뜻·메모는 학습 콘텐츠라 한국어 그대로 둡니다.
         */
        internal val SAMPLE_WORDS: List<SampleWord> =
            listOf(
                SampleWord("apple", "사과", "I eat an apple every morning.", "복수형 apples"),
                SampleWord("book", "책", "This book is really interesting.", "read a book / book a flight"),
                SampleWord("water", "물", "Please drink more water.", "셀 수 없는 명사(불가산)"),
                SampleWord("friend", "친구", "My best friend lives next door.", "make friends with ~"),
                SampleWord("school", "학교", "The school opens at eight.", "go to school (관사 없이)"),
                SampleWord("happy", "행복한", "She looks happy today.", "happy with / happy to + 동사"),
                SampleWord("travel", "여행하다", "We want to travel around the world.", "명사로도 쓰임(travel)"),
                SampleWord("morning", "아침", "I go for a walk every morning.", "in the morning"),
                SampleWord("music", "음악", "Music helps me relax.", "listen to music"),
                SampleWord("family", "가족", "My family has dinner together.", "복수 취급하는 경우에 주의"),
            )

        /** 첫 실행 시 샘플 단어장을 한 번 넣는 콜백입니다. */
        private class SeedCallback(private val context: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                val deckStatement = db.compileStatement("INSERT INTO decks (name, created_at) VALUES (?, ?)")
                deckStatement.bindString(1, context.getString(R.string.sample_deck_name))
                deckStatement.bindLong(2, now)
                val deckId = deckStatement.executeInsert()

                val wordStatement =
                    db.compileStatement(
                        "INSERT INTO words " +
                            "(deck_id, term, meaning, example, memo, is_memorized, created_at, updated_at) " +
                            "VALUES (?, ?, ?, ?, ?, 0, ?, ?)",
                    )
                SAMPLE_WORDS.forEachIndexed { index, word ->
                    wordStatement.clearBindings()
                    wordStatement.bindLong(1, deckId)
                    wordStatement.bindString(2, word.term)
                    wordStatement.bindString(3, word.meaning)
                    wordStatement.bindString(4, word.example)
                    wordStatement.bindString(5, word.memo)
                    wordStatement.bindLong(6, now + index)
                    wordStatement.bindLong(7, now + index)
                    wordStatement.executeInsert()
                }
            }
        }

        @Volatile
        private var instance: VocabookDatabase? = null

        fun getInstance(context: Context): VocabookDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        VocabookDatabase::class.java,
                        DATABASE_NAME,
                    )
                    .addCallback(SeedCallback(context.applicationContext))
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}

/** 샘플 단어장에 넣는 단어 한 개입니다. */
internal data class SampleWord(
    val term: String,
    val meaning: String,
    val example: String,
    val memo: String,
)
