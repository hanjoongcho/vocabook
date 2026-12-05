package me.blog.korn123.vocabook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WrongAnswerDao {
    /** 오답이 많은 순서로 전체 기록을 관찰합니다. 화면은 활성 기록만 걸러 씁니다. */
    @Query("SELECT * FROM wrong_answers ORDER BY wrong_count DESC, last_wrong_at DESC, word_id ASC")
    fun observeAll(): Flow<List<WrongAnswerEntity>>

    @Query("SELECT * FROM wrong_answers ORDER BY wrong_count DESC, last_wrong_at DESC, word_id ASC")
    suspend fun getAll(): List<WrongAnswerEntity>

    @Query("SELECT * FROM wrong_answers WHERE word_id = :wordId LIMIT 1")
    suspend fun getByWord(wordId: Long): WrongAnswerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(answer: WrongAnswerEntity)

    /** 복습을 마쳤거나 사용자가 해제한 단어입니다. 누적 횟수는 그대로 남깁니다. */
    @Query("UPDATE wrong_answers SET is_active = 0, updated_at = :now WHERE word_id = :wordId")
    suspend fun deactivate(wordId: Long, now: Long)

    /** 전체 단어장의 활성 오답을 한 번에 해제합니다. */
    @Query("UPDATE wrong_answers SET is_active = 0, updated_at = :now WHERE is_active = 1")
    suspend fun deactivateAll(now: Long)

    /** 한 단어장에 속한 활성 오답만 해제합니다. */
    @Query(
        "UPDATE wrong_answers SET is_active = 0, updated_at = :now " +
            "WHERE is_active = 1 AND word_id IN (SELECT id FROM words WHERE deck_id = :deckId)",
    )
    suspend fun deactivateByDeck(deckId: Long, now: Long)
}
