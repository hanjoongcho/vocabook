package me.blog.korn123.vocabook.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 단어장에 담긴 단어 한 개입니다.
 *
 * 단어장을 지우면 `ON DELETE CASCADE`로 그 안의 단어도 함께 지워집니다.
 * 같은 단어장 안에서 같은 철자의 단어는 한 번만 저장합니다.
 */
@Entity(
    tableName = "words",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deck_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["deck_id"]),
        Index(value = ["deck_id", "term"], unique = true),
    ],
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "deck_id")
    val deckId: Long,
    @ColumnInfo(name = "term")
    val term: String,
    @ColumnInfo(name = "meaning")
    val meaning: String,
    @ColumnInfo(name = "example")
    val example: String = "",
    @ColumnInfo(name = "memo")
    val memo: String = "",
    @ColumnInfo(name = "is_memorized")
    val isMemorized: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = 0L,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L,
    @ColumnInfo(name = "next_review_at", defaultValue = "0")
    val nextReviewAt: Long = 0L,
    @ColumnInfo(name = "review_interval_days", defaultValue = "0")
    val reviewIntervalDays: Int = 0,
    @ColumnInfo(name = "mastery_level", defaultValue = "0")
    val masteryLevel: Int = 0,
    @ColumnInfo(name = "last_reviewed_at", defaultValue = "0")
    val lastReviewedAt: Long = 0L,
)
