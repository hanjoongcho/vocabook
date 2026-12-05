package me.blog.korn123.vocabook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DeckEntity::class,
        WordEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class VocabookDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao

    abstract fun wordDao(): WordDao

    companion object {
        const val DATABASE_NAME: String = "vocabook.db"

        /** 처음 실행할 때 자동으로 만들어 주는 샘플 단어장 이름입니다. */
        const val SAMPLE_DECK_NAME: String = "기초 필수 영단어"

        /**
         * 첫 실행 시 바로 써 볼 수 있도록 넣어 두는 샘플 단어입니다.
         * 앱을 지웠다 다시 설치하지 않는 한 다시 넣지 않습니다.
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
        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                val deckStatement = db.compileStatement("INSERT INTO decks (name, created_at) VALUES (?, ?)")
                deckStatement.bindString(1, SAMPLE_DECK_NAME)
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
                    .addCallback(SeedCallback())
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
