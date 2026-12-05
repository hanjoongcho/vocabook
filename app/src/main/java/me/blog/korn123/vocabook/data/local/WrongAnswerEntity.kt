package me.blog.korn123.vocabook.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 오답 노트 한 줄입니다. 단어 하나에 행 하나(`word_id` PK)만 두고,
 * 같은 단어를 또 틀리면 `wrongCount`만 올립니다.
 *
 * 단어를 지우면 `ON DELETE CASCADE`로 그 기록도 함께 지워집니다.
 * `isActive`가 0이면 복습을 마쳤거나 사용자가 해제한 상태이며, 누적 이력은 남습니다.
 */
@Entity(
    tableName = "wrong_answers",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["word_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["is_active"]),
    ],
)
data class WrongAnswerEntity(
    @PrimaryKey
    @ColumnInfo(name = "word_id")
    val wordId: Long,
    @ColumnInfo(name = "wrong_count")
    val wrongCount: Int,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "last_wrong_answer")
    val lastWrongAnswer: String = "",
    @ColumnInfo(name = "last_wrong_at")
    val lastWrongAt: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L,
)
