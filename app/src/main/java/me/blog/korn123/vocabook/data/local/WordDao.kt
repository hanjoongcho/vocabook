package me.blog.korn123.vocabook.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE deck_id = :deckId ORDER BY created_at ASC, id ASC")
    fun observeByDeck(deckId: Long): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY created_at ASC, id ASC")
    fun observeAll(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE deck_id = :deckId ORDER BY created_at ASC, id ASC")
    suspend fun getByDeck(deckId: Long): List<WordEntity>

    @Query("SELECT * FROM words ORDER BY created_at ASC, id ASC")
    suspend fun getAll(): List<WordEntity>

    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WordEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: WordEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>): List<Long>

    @Update
    suspend fun update(word: WordEntity)

    @Query("UPDATE words SET is_memorized = :memorized, updated_at = :now WHERE id = :id")
    suspend fun setMemorized(id: Long, memorized: Boolean, now: Long)

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM words WHERE deck_id = :deckId")
    suspend fun deleteByDeck(deckId: Long)
}
