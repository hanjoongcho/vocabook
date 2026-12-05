package me.blog.korn123.vocabook.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.blog.korn123.vocabook.data.local.DeckDao
import me.blog.korn123.vocabook.data.local.DeckEntity
import me.blog.korn123.vocabook.data.local.WordDao
import me.blog.korn123.vocabook.data.local.WordEntity
import me.blog.korn123.vocabook.domain.CsvCodec
import me.blog.korn123.vocabook.model.Deck
import me.blog.korn123.vocabook.model.ImportSummary
import me.blog.korn123.vocabook.model.Word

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

    /** CSV를 읽어 단어장에 넣고, 새로 넣은 수와 건너뛴 수를 돌려줍니다. */
    suspend fun importCsv(
        deckId: Long,
        csvText: String,
    ): ImportSummary

    suspend fun exportCsv(deckId: Long): String

    suspend fun exportAllCsv(): String
}

class DefaultVocabookRepository(
    private val deckDao: DeckDao,
    private val wordDao: WordDao,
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
    )
