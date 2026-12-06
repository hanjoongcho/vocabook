package me.blog.korn123.vocabook.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.vocabook.data.local.DeckDao
import me.blog.korn123.vocabook.data.local.DeckEntity
import me.blog.korn123.vocabook.data.local.WordDao
import me.blog.korn123.vocabook.data.local.WordEntity
import me.blog.korn123.vocabook.data.local.WrongAnswerDao
import me.blog.korn123.vocabook.data.local.WrongAnswerEntity
import me.blog.korn123.vocabook.domain.CsvCodec
import me.blog.korn123.vocabook.domain.ReviewResult
import me.blog.korn123.vocabook.domain.ReviewScheduler
import me.blog.korn123.vocabook.domain.ReviewState
import me.blog.korn123.vocabook.domain.WrongAnswerRules
import me.blog.korn123.vocabook.model.Deck
import me.blog.korn123.vocabook.model.ImportSummary
import me.blog.korn123.vocabook.model.Word
import me.blog.korn123.vocabook.model.WrongAnswer

/**
 * 단어장과 단어를 읽고 쓰는 저장소입니다.
 * 화면(ViewModel)은 Room을 직접 알지 못하고 이 인터페이스만 사용합니다.
 */
interface VocabookRepository {
    fun observeDecks(): Flow<List<Deck>>

    fun observeAllWords(): Flow<List<Word>>

    suspend fun createDeck(name: String): Long

    suspend fun renameDeck(
        deckId: Long,
        name: String,
    )

    suspend fun deleteDeck(deckId: Long)

    /** 같은 단어장에 같은 철자의 단어가 이미 있으면 `null`을 돌려줍니다. */
    suspend fun addWord(
        deckId: Long,
        term: String,
        meaning: String,
        example: String,
        memo: String,
    ): Word?

    /** 다른 단어와 철자가 겹쳐 저장하지 못하면 `false`를 돌려줍니다. */
    suspend fun updateWord(
        wordId: Long,
        term: String,
        meaning: String,
        example: String,
        memo: String,
    ): Boolean

    suspend fun deleteWord(wordId: Long)

    suspend fun setMemorized(
        wordId: Long,
        memorized: Boolean,
    )

    suspend fun wordsFor(deckId: Long?): List<Word>

    // --------------------------------------------------------------- 복습 주기

    /** 예정일이 [dueBefore](오늘 자정)보다 이르거나 같은 단어를 예정 순서로 돌려줍니다. */
    suspend fun dueWords(dueBefore: Long): List<Word>

    /**
     * 평가 결과([result])로 다음 복습 일정을 계산해 저장합니다.
     * `wordId` 단어가 없으면 아무것도 바꾸지 않습니다.
     */
    suspend fun recordReview(
        wordId: Long,
        result: ReviewResult,
    )

    /** CSV를 읽어 단어장에 넣고, 새로 넣은 수와 건너뛴 수를 돌려줍니다. */
    suspend fun importCsv(
        deckId: Long,
        csvText: String,
    ): ImportSummary

    suspend fun exportCsv(deckId: Long): String

    suspend fun exportAllCsv(): String

    // -------------------------------------------------------------- 오답 노트

    /** 오답 노트 기록 전체를 누적 횟수가 많은 순서로 관찰합니다. */
    fun observeWrongAnswers(): Flow<List<WrongAnswer>>

    suspend fun wrongAnswers(): List<WrongAnswer>

    /** 단어를 틀렸을 때 기록합니다. 이미 있는 단어는 누적 횟수를 올리고 다시 활성화합니다. */
    suspend fun recordWrongAnswer(
        wordId: Long,
        chosenAnswer: String,
    )

    /** 복습을 마쳤거나 사용자가 해제한 단어입니다. 누적 횟수는 이력으로 남깁니다. */
    suspend fun releaseWrongAnswer(wordId: Long)

    /**
     * 범위 안의 활성 오답을 모두 해제합니다. `deckId`가 `null`이면 모든 단어장이 대상입니다.
     * 실제로 해제한 개수를 돌려줍니다.
     */
    suspend fun clearWrongAnswers(deckId: Long?): Int
}

class DefaultVocabookRepository(
    private val deckDao: DeckDao,
    private val wordDao: WordDao,
    private val wrongAnswerDao: WrongAnswerDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : VocabookRepository {
    override fun observeDecks(): Flow<List<Deck>> = deckDao.observeDecks().map { decks -> decks.map(DeckEntity::toModel) }

    override fun observeAllWords(): Flow<List<Word>> = wordDao.observeAll().map { words -> words.map(WordEntity::toModel) }

    override suspend fun createDeck(name: String): Long {
        val now = clock()
        return deckDao.insert(
            DeckEntity(
                name = name.trim(),
                createdAt = now,
            ),
        )
    }

    override suspend fun renameDeck(
        deckId: Long,
        name: String,
    ) {
        deckDao.rename(deckId, name.trim())
    }

    override suspend fun deleteDeck(deckId: Long) {
        deckDao.delete(deckId)
    }

    override suspend fun addWord(
        deckId: Long,
        term: String,
        meaning: String,
        example: String,
        memo: String,
    ): Word? {
        val now = clock()
        val entity =
            WordEntity(
                deckId = deckId,
                term = term.trim(),
                meaning = meaning.trim(),
                example = example.trim(),
                memo = memo.trim(),
                createdAt = now,
                updatedAt = now,
            )
        val id = wordDao.insert(entity)
        return if (id <= 0L) null else entity.copy(id = id).toModel()
    }

    override suspend fun updateWord(
        wordId: Long,
        term: String,
        meaning: String,
        example: String,
        memo: String,
    ): Boolean {
        val existing = wordDao.getById(wordId) ?: return false
        val updated =
            existing.copy(
                term = term.trim(),
                meaning = meaning.trim(),
                example = example.trim(),
                memo = memo.trim(),
                updatedAt = clock(),
            )
        return runCatching { wordDao.update(updated) }.isSuccess
    }

    override suspend fun deleteWord(wordId: Long) {
        wordDao.delete(wordId)
    }

    override suspend fun setMemorized(
        wordId: Long,
        memorized: Boolean,
    ) {
        wordDao.setMemorized(wordId, memorized, clock())
    }

    override suspend fun wordsFor(deckId: Long?): List<Word> {
        val entities = if (deckId == null) wordDao.getAll() else wordDao.getByDeck(deckId)
        return entities.map(WordEntity::toModel)
    }

    // --------------------------------------------------------------- 복습 주기

    override suspend fun dueWords(dueBefore: Long): List<Word> = wordDao.getDue(dueBefore).map(WordEntity::toModel)

    override suspend fun recordReview(
        wordId: Long,
        result: ReviewResult,
    ) {
        val existing = wordDao.getById(wordId) ?: return
        val now = clock()
        val scheduled =
            ReviewScheduler.schedule(
                current =
                    ReviewState(
                        nextReviewAt = existing.nextReviewAt,
                        intervalDays = existing.reviewIntervalDays,
                        masteryLevel = existing.masteryLevel,
                        lastReviewedAt = existing.lastReviewedAt,
                    ),
                result = result,
                now = now,
            )
        wordDao.update(
            existing.copy(
                nextReviewAt = scheduled.nextReviewAt,
                reviewIntervalDays = scheduled.intervalDays,
                masteryLevel = scheduled.masteryLevel,
                lastReviewedAt = scheduled.lastReviewedAt,
                updatedAt = now,
            ),
        )
    }

    override suspend fun importCsv(
        deckId: Long,
        csvText: String,
    ): ImportSummary {
        val parsed = CsvCodec.parse(csvText)
        val existingTerms =
            wordDao
                .getByDeck(deckId)
                .mapTo(mutableSetOf()) { it.term.trim().lowercase() }
        val now = clock()
        var duplicateRows = 0

        val entities =
            parsed.rows.mapNotNull { row ->
                val key = row.term.trim().lowercase()
                if (!existingTerms.add(key)) {
                    duplicateRows += 1
                    null
                } else {
                    WordEntity(
                        deckId = deckId,
                        term = row.term.trim(),
                        meaning = row.meaning.trim(),
                        example = row.example.trim(),
                        memo = row.memo.trim(),
                        createdAt = now,
                        updatedAt = now,
                    )
                }
            }

        val insertedIds = if (entities.isEmpty()) emptyList() else wordDao.insertAll(entities)
        val inserted = insertedIds.count { it > 0L }
        val skippedByIndex = entities.size - inserted
        return ImportSummary(
            imported = inserted,
            skipped = parsed.skipped + duplicateRows + skippedByIndex,
        )
    }

    override suspend fun exportCsv(deckId: Long): String = CsvCodec.formatWords(wordDao.getByDeck(deckId).map(WordEntity::toModel))

    override suspend fun exportAllCsv(): String = CsvCodec.formatWords(wordDao.getAll().map(WordEntity::toModel))

    // -------------------------------------------------------------- 오답 노트

    override fun observeWrongAnswers(): Flow<List<WrongAnswer>> =
        wrongAnswerDao.observeAll().map { answers -> answers.map(WrongAnswerEntity::toModel) }

    override suspend fun wrongAnswers(): List<WrongAnswer> = wrongAnswerDao.getAll().map(WrongAnswerEntity::toModel)

    override suspend fun recordWrongAnswer(
        wordId: Long,
        chosenAnswer: String,
    ) {
        val now = clock()
        val existing = wrongAnswerDao.getByWord(wordId)?.toModel()
        wrongAnswerDao.upsert(WrongAnswerRules.record(existing, wordId, chosenAnswer, now).toEntity())
    }

    override suspend fun releaseWrongAnswer(wordId: Long) {
        val now = clock()
        val existing = wrongAnswerDao.getByWord(wordId)?.toModel() ?: return
        WrongAnswerRules.release(existing, now)?.let { wrongAnswerDao.upsert(it.toEntity()) }
    }

    override suspend fun clearWrongAnswers(deckId: Long?): Int {
        val now = clock()
        val wordsById = wordDao.getAll().associateBy { it.id }
        val targets =
            wrongAnswerDao
                .getAll()
                .filter { it.isActive && (deckId == null || wordsById[it.wordId]?.deckId == deckId) }
        if (targets.isEmpty()) {
            return 0
        }
        if (deckId == null) wrongAnswerDao.deactivateAll(now) else wrongAnswerDao.deactivateByDeck(deckId, now)
        return targets.size
    }
}

private fun DeckEntity.toModel(): Deck =
    Deck(
        id = id,
        name = name,
        createdAt = createdAt,
    )

private fun WordEntity.toModel(): Word =
    Word(
        id = id,
        deckId = deckId,
        term = term,
        meaning = meaning,
        example = example,
        memo = memo,
        isMemorized = isMemorized,
        createdAt = createdAt,
        updatedAt = updatedAt,
        nextReviewAt = nextReviewAt,
        reviewIntervalDays = reviewIntervalDays,
        masteryLevel = masteryLevel,
        lastReviewedAt = lastReviewedAt,
    )

private fun WrongAnswerEntity.toModel(): WrongAnswer =
    WrongAnswer(
        wordId = wordId,
        wrongCount = wrongCount,
        isActive = isActive,
        lastWrongAnswer = lastWrongAnswer,
        lastWrongAt = lastWrongAt,
        updatedAt = updatedAt,
    )

private fun WrongAnswer.toEntity(): WrongAnswerEntity =
    WrongAnswerEntity(
        wordId = wordId,
        wrongCount = wrongCount,
        isActive = isActive,
        lastWrongAnswer = lastWrongAnswer,
        lastWrongAt = lastWrongAt,
        updatedAt = updatedAt,
    )
