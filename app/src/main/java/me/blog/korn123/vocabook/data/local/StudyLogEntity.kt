package me.blog.korn123.vocabook.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 하루 학습량 한 줄입니다. 기기 시간대 기준 날짜(`yyyy-MM-dd`) 하나에 행 하나(`date` PK)만 두고,
 * 그날 마친 판들의 요약을 누적합니다.
 *
 * - `questionsAnswered` / `questionsCorrect`: 퀴즈(4지선다·스펠링·집중 복습) 한 판에서 푼 문제와
 *   점수에 들어간 정답 수입니다. 힌트를 쓰고 맞힌 답은 `correct`에 넣지 않습니다(점수 규칙과 같음).
 * - `flashcardsViewed`: 플래시카드 한 판에서 넘긴 카드 수입니다(일반·오늘의 복습 모두).
 * - `newlyMemorized`: 그 판에서 `외웠어요`로 새로 외운 카드 수입니다(이미 외운 카드는 빼고 셉니다).
 * - `updatedAt`: 마지막으로 그날 행을 더한 시각(epoch millis).
 */
@Entity(tableName = "study_logs")
data class StudyLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String,
    @ColumnInfo(name = "questions_answered")
    val questionsAnswered: Int = 0,
    @ColumnInfo(name = "questions_correct")
    val questionsCorrect: Int = 0,
    @ColumnInfo(name = "flashcards_viewed")
    val flashcardsViewed: Int = 0,
    @ColumnInfo(name = "newly_memorized")
    val newlyMemorized: Int = 0,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L,
)
