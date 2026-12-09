package me.blog.korn123.vocabook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
         * 새 설치에서 기초 단어장 4권(권당 25단어, 모두 100단어)을 넣는 콜백입니다.
         * 넣은 뒤 [StarterDeckSeeder.KEY_SEEDED]를 켜 두어, 앱을 열 때마다 다시 확인하지 않습니다.
         * 이미 DB가 있는 업데이트 설치는 이 콜백이 불리지 않으므로 [StarterDeckSeeder]가 채웁니다.
         */
        internal fun seedCallback(context: Context): Callback = SeedCallback(context.applicationContext)

        private class SeedCallback(private val context: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                insertStarterDecks(db, context)
                StarterDeckSeeder.preferences(context).edit().putBoolean(StarterDeckSeeder.KEY_SEEDED, true).commit()
            }
        }

        /**
         * 방금 만든 DB에 기초 단어장 4권을 넣습니다.
         * DB를 만드는 도중(`onCreate`)이라 DAO를 쓸 수 없어 SQL로 직접 넣습니다.
         */
        internal fun insertStarterDecks(
            db: SupportSQLiteDatabase,
            context: Context,
        ) {
            val nameProvider = ResourceStarterDeckNameProvider(context)
            val base = System.currentTimeMillis()
            var order = 0L
            val deckStatement = db.compileStatement("INSERT INTO decks (name, created_at) VALUES (?, ?)")
            val wordStatement =
                db.compileStatement(
                    "INSERT INTO words " +
                        "(deck_id, term, meaning, example, memo, is_memorized, created_at, updated_at) " +
                        "VALUES (?, ?, ?, ?, ?, 0, ?, ?)",
                )

            STARTER_DECKS.forEach { deck ->
                deckStatement.clearBindings()
                deckStatement.bindString(1, nameProvider.namesOf(deck).first())
                deckStatement.bindLong(2, base + order++)
                val deckId = deckStatement.executeInsert()

                deck.words.forEach { word ->
                    wordStatement.clearBindings()
                    wordStatement.bindLong(1, deckId)
                    wordStatement.bindString(2, word.term)
                    wordStatement.bindString(3, word.meaning)
                    wordStatement.bindString(4, word.example)
                    wordStatement.bindString(5, word.memo)
                    wordStatement.bindLong(6, base + order)
                    wordStatement.bindLong(7, base + order)
                    order += 1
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
                    .addCallback(seedCallback(context.applicationContext))
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}
