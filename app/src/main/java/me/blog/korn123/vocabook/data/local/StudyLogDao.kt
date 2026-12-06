package me.blog.korn123.vocabook.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyLogDao {
    /** 날짜 오름차순으로 전체 학습 기록을 관찰합니다. 화면은 이 목록에서 최근 구간을 골라 그립니다. */
    @Query("SELECT * FROM study_logs ORDER BY date ASC")
    fun observeAll(): Flow<List<StudyLogEntity>>

    @Query("SELECT * FROM study_logs ORDER BY date ASC")
    suspend fun getAll(): List<StudyLogEntity>

    /** [fromDate] 이후(`yyyy-MM-dd` 문자열 비교) 기록만 날짜 오름차순으로 읽습니다. */
    @Query("SELECT * FROM study_logs WHERE date >= :fromDate ORDER BY date ASC")
    suspend fun getSince(fromDate: String): List<StudyLogEntity>

    @Query("SELECT * FROM study_logs WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): StudyLogEntity?

    /**
     * 그날 행이 있으면 값을 더하고, 없으면 새로 넣습니다.
     * 한 판을 마칠 때마다 호출하므로 같은 날 여러 판을 해도 행은 하나로 누적됩니다.
     */
    @Query(
        "INSERT INTO study_logs " +
            "(date, questions_answered, questions_correct, flashcards_viewed, newly_memorized, updated_at) " +
            "VALUES (:date, :questionsAnswered, :questionsCorrect, :flashcardsViewed, :newlyMemorized, :now) " +
            "ON CONFLICT(date) DO UPDATE SET " +
            "questions_answered = questions_answered + excluded.questions_answered, " +
            "questions_correct = questions_correct + excluded.questions_correct, " +
            "flashcards_viewed = flashcards_viewed + excluded.flashcards_viewed, " +
            "newly_memorized = newly_memorized + excluded.newly_memorized, " +
            "updated_at = excluded.updated_at",
    )
    suspend fun accumulate(
        date: String,
        questionsAnswered: Int,
        questionsCorrect: Int,
        flashcardsViewed: Int,
        newlyMemorized: Int,
        now: Long,
    )
}
