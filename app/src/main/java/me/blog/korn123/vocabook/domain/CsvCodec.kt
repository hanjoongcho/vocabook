package me.blog.korn123.vocabook.domain

import me.blog.korn123.vocabook.model.Word

/** CSV 한 줄이 담는 단어 정보입니다. */
data class CsvWordRow(
    val term: String,
    val meaning: String,
    val example: String = "",
    val memo: String = "",
)

/** CSV 파싱 결과입니다. `skipped`는 단어가 비어 있어 건너뛴 줄 수입니다. */
data class CsvParseResult(
    val rows: List<CsvWordRow>,
    val skipped: Int,
)

/**
 * 단어장 CSV를 읽고 쓰는 순수 Kotlin 코덱입니다.
 *
 * - 열 순서는 `word,meaning,example,memo`이고, 첫 줄이 헤더이면 열 이름을 보고 순서를 맞춥니다.
 * - 필드를 큰따옴표로 감싸면 그 안의 쉼표·줄바꿈·큰따옴표(`""`)를 그대로 담을 수 있습니다.
 * - UTF-8 BOM, CRLF·LF·CR 줄바꿈, 빈 줄을 처리합니다.
 */
object CsvCodec {
    const val HEADER: String = "word,meaning,example,memo"

    private const val BOM: Char = '\uFEFF'

    private const val COLUMN_TERM = 0
    private const val COLUMN_MEANING = 1
    private const val COLUMN_EXAMPLE = 2
    private const val COLUMN_MEMO = 3

    /** 헤더 이름(소문자) → 표준 열 번호입니다. 한국어·영어 헤더를 모두 받습니다. */
    private val columnAliases: Map<String, Int> =
        mapOf(
            "word" to COLUMN_TERM,
            "words" to COLUMN_TERM,
            "term" to COLUMN_TERM,
            "english" to COLUMN_TERM,
            "단어" to COLUMN_TERM,
            "영단어" to COLUMN_TERM,
            "meaning" to COLUMN_MEANING,
            "definition" to COLUMN_MEANING,
            "뜻" to COLUMN_MEANING,
            "의미" to COLUMN_MEANING,
            "example" to COLUMN_EXAMPLE,
            "examples" to COLUMN_EXAMPLE,
            "sentence" to COLUMN_EXAMPLE,
            "예문" to COLUMN_EXAMPLE,
            "예시" to COLUMN_EXAMPLE,
            "memo" to COLUMN_MEMO,
            "note" to COLUMN_MEMO,
            "notes" to COLUMN_MEMO,
            "메모" to COLUMN_MEMO,
            "노트" to COLUMN_MEMO,
        )

    /**
     * CSV 문자열을 단어 목록으로 바꿉니다.
     *
     * 첫 줄이 헤더(`word`, `뜻` 등 알려진 열 이름 포함)이면 그 순서를 따르고,
     * 헤더가 없으면 `word,meaning,example,memo` 순서로 읽습니다.
     * 단어(`word`)가 비어 있는 줄은 건너뛰고 [CsvParseResult.skipped]로 셉니다.
     */
    fun parse(text: String): CsvParseResult {
        val records = parseRecords(text.removePrefix(BOM.toString()))
        if (records.isEmpty()) {
            return CsvParseResult(rows = emptyList(), skipped = 0)
        }

        val headerMapping = mappingFor(records.first())
        val dataRecords = if (headerMapping != null) records.drop(1) else records
        val columns = headerMapping ?: defaultColumns()
        var skipped = 0

        val rows =
            dataRecords.mapNotNull { record ->
                val term = cell(record, columns[COLUMN_TERM])
                val meaning = cell(record, columns[COLUMN_MEANING])
                when {
                    term.isEmpty() && meaning.isEmpty() -> null
                    term.isEmpty() -> {
                        skipped += 1
                        null
                    }
                    else ->
                        CsvWordRow(
                            term = term,
                            meaning = meaning,
                            example = cell(record, columns[COLUMN_EXAMPLE]),
                            memo = cell(record, columns[COLUMN_MEMO]),
                        )
                }
            }

        return CsvParseResult(rows = rows, skipped = skipped)
    }

    /** 단어 목록을 `word,meaning,example,memo` 헤더가 있는 CSV 문자열로 만듭니다. */
    fun formatWords(words: List<Word>): String =
        format(
            words.map { word ->
                CsvWordRow(
                    term = word.term,
                    meaning = word.meaning,
                    example = word.example,
                    memo = word.memo,
                )
            },
        )

    /** [CsvWordRow] 목록을 CSV 문자열로 만듭니다. */
    fun format(rows: List<CsvWordRow>): String =
        buildString {
            append(HEADER).append('\n')
            rows.forEach { row ->
                append(
                    listOf(row.term, row.meaning, row.example, row.memo)
                        .joinToString(",") { escape(it) },
                )
                append('\n')
            }
        }

    /** 쉼표·줄바꿈·큰따옴표·앞뒤 공백이 있으면 큰따옴표로 감싸고, 내부 큰따옴표는 두 번 씁니다. */
    fun escape(value: String): String {
        val needsQuotes =
            value.any { it == ',' || it == '"' || it == '\n' || it == '\r' } ||
                value != value.trim()
        if (!needsQuotes) {
            return value
        }
        return '"' + value.replace("\"", "\"\"") + '"'
    }

    private fun mappingFor(record: List<String>): List<Int>? {
        val indexes = IntArray(4) { -1 }
        var hits = 0
        record.forEachIndexed { position, raw ->
            val column = columnAliases[raw.trim().lowercase()] ?: return@forEachIndexed
            if (indexes[column] == -1) {
                indexes[column] = position
                hits += 1
            }
        }
        val hasTermColumn = indexes[COLUMN_TERM] >= 0
        return if (hasTermColumn && hits >= 2) indexes.toList() else null
    }

    private fun defaultColumns(): List<Int> = listOf(COLUMN_TERM, COLUMN_MEANING, COLUMN_EXAMPLE, COLUMN_MEMO)

    private fun cell(record: List<String>, column: Int): String =
        if (column < 0) "" else record.getOrNull(column)?.trim().orEmpty()

    /**
     * RFC 4180에 가까운 레코드 분리기입니다. 큰따옴표 안의 쉼표·줄바꿈·`""`를 처리합니다.
     * 빈 줄(공백만 있는 줄 포함)은 레코드로 넣지 않습니다.
     */
    private fun parseRecords(input: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        var record = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var fieldStarted = false
        var index = 0

        fun endField() {
            record.add(field.toString())
            field.clear()
            fieldStarted = false
        }

        fun endRecord() {
            endField()
            val isBlankLine = record.size == 1 && record[0].isBlank()
            if (!isBlankLine) {
                records.add(record)
            }
            record = mutableListOf()
        }

        while (index < input.length) {
            val current = input[index]
            if (inQuotes) {
                when {
                    current == '"' && index + 1 < input.length && input[index + 1] == '"' -> {
                        field.append('"')
                        index += 2
                    }
                    current == '"' -> {
                        inQuotes = false
                        index += 1
                    }
                    else -> {
                        field.append(current)
                        index += 1
                    }
                }
                continue
            }

            when (current) {
                '"' -> {
                    if (!fieldStarted && field.isEmpty()) {
                        inQuotes = true
                    } else {
                        field.append('"')
                    }
                    fieldStarted = true
                    index += 1
                }
                ',' -> {
                    endField()
                    index += 1
                }
                '\r' -> {
                    if (index + 1 < input.length && input[index + 1] == '\n') {
                        index += 1
                    }
                    endRecord()
                    index += 1
                }
                '\n' -> {
                    endRecord()
                    index += 1
                }
                else -> {
                    field.append(current)
                    fieldStarted = true
                    index += 1
                }
            }
        }

        if (field.isNotEmpty() || fieldStarted || record.isNotEmpty()) {
            endRecord()
        }
        return records
    }
}
