package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.domain.CsvCodec
import me.blog.korn123.vocabook.domain.CsvWordRow
import me.blog.korn123.vocabook.model.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvCodecTest {
    @Test
    fun parse_readsHeaderAndRows() {
        val csv =
            """
            word,meaning,example,memo
            apple,사과,I eat an apple every morning.,복수형 apples
            book,책,This book is interesting.,
            """.trimIndent()

        val result = CsvCodec.parse(csv)

        assertEquals(2, result.rows.size)
        assertEquals(0, result.skipped)
        assertEquals(
            CsvWordRow("apple", "사과", "I eat an apple every morning.", "복수형 apples"),
            result.rows[0],
        )
        assertEquals(CsvWordRow("book", "책", "This book is interesting.", ""), result.rows[1])
    }

    @Test
    fun parse_removesBomAndSkipsBlankLines() {
        val csv = "\uFEFFword,meaning\r\n\r\napple,사과\r\n\r\nbook,책\r\n"

        val result = CsvCodec.parse(csv)

        assertEquals(listOf("apple", "book"), result.rows.map { it.term })
    }

    @Test
    fun parse_handlesQuotedCommasNewlinesAndEscapedQuotes() {
        val csv =
            """
            word,meaning,example,memo
            triage,"우선순위 분류, 중증도 선별","Nurses triage patients.
            It is called ""triage"" in the ER.","1. 발음
            2. 뜻"
            """.trimIndent()

        val result = CsvCodec.parse(csv)

        assertEquals(1, result.rows.size)
        val row = result.rows.single()
        assertEquals("triage", row.term)
        assertEquals("우선순위 분류, 중증도 선별", row.meaning)
        assertTrue(row.example.contains("\n"))
        assertTrue(row.example.contains("\"triage\""))
        assertTrue(row.memo.contains("\n"))
    }

    @Test
    fun parse_usesHeaderColumnOrderAndKoreanAliases() {
        val csv =
            """
            뜻,단어,메모
            사과,apple,과일
            책,book,읽다
            """.trimIndent()

        val result = CsvCodec.parse(csv)

        assertEquals(2, result.rows.size)
        assertEquals(CsvWordRow("apple", "사과", "", "과일"), result.rows[0])
        assertEquals(CsvWordRow("book", "책", "", "읽다"), result.rows[1])
    }

    @Test
    fun parse_withoutHeaderUsesDefaultColumnOrder() {
        val result = CsvCodec.parse("apple,사과,I like apples.,메모")

        assertEquals(1, result.rows.size)
        assertEquals(CsvWordRow("apple", "사과", "I like apples.", "메모"), result.rows.single())
    }

    @Test
    fun parse_countsRowsWithoutWordAsSkipped() {
        val csv =
            """
            word,meaning
            ,뜻만 있음
            apple,사과
            """.trimIndent()

        val result = CsvCodec.parse(csv)

        assertEquals(1, result.rows.size)
        assertEquals(1, result.skipped)
        assertEquals("apple", result.rows.single().term)
    }

    @Test
    fun parse_returnsEmptyForBlankInput() {
        val result = CsvCodec.parse("\uFEFF \n\r\n")

        assertTrue(result.rows.isEmpty())
        assertEquals(0, result.skipped)
    }

    @Test
    fun format_writesHeaderAndEscapesFieldsThatNeedQuotes() {
        val words =
            listOf(
                Word(
                    id = 1,
                    deckId = 1,
                    term = "triage",
                    meaning = "우선순위 분류, 중증도 선별",
                    example = "She said \"triage\"\nright away.",
                    memo = "plain",
                ),
            )

        val csv = CsvCodec.formatWords(words)
        val lines = csv.trimEnd().lines()

        assertEquals("word,meaning,example,memo", lines.first())
        assertTrue(csv.contains("\"우선순위 분류, 중증도 선별\""))
        assertTrue(csv.contains("\"She said \"\"triage\"\"\nright away.\""))
        assertTrue(csv.contains(",plain"))
    }

    @Test
    fun formatThenParse_roundTripsComplexValues() {
        val rows =
            listOf(
                CsvWordRow("apple", "사과", "An apple a day, keeps the doctor away.", "1. 과일\n2. 복수형 apples"),
                CsvWordRow("quote", "\"따옴표\"라는 뜻", "", "앞뒤 공백  "),
            )

        val parsed = CsvCodec.parse(CsvCodec.format(rows))

        assertEquals(2, parsed.rows.size)
        assertEquals("An apple a day, keeps the doctor away.", parsed.rows[0].example)
        assertEquals("1. 과일\n2. 복수형 apples", parsed.rows[0].memo)
        assertEquals("\"따옴표\"라는 뜻", parsed.rows[1].meaning)
        assertEquals("앞뒤 공백", parsed.rows[1].memo)
    }
}
