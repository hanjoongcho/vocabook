package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.domain.ClipboardWord
import me.blog.korn123.vocabook.domain.ClipboardWordParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 단어 추가 팝업이 클립보드 JSON에서 값을 채우는 규칙을 고정합니다.
 *
 * 파서는 Android 표준 `org.json.JSONObject`를 쓰므로, 실제 구현이 들어 있는 Robolectric에서 실행합니다.
 * 클립보드에 무엇이 들어 있든 팝업은 지금처럼 동작해야 하므로 "무시하는 경우"를 특히 촘촘히 봅니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ClipboardWordParserTest {
    @Test
    fun parse_requiredFieldsOnly_leavesOptionalEmpty() {
        val word = ClipboardWordParser.parse("""{"word": "resilient", "meaning": "회복력 있는"}""")

        assertEquals(ClipboardWord(term = "resilient", meaning = "회복력 있는"), word)
    }

    @Test
    fun parse_allFields_keepsExampleAndMemoAndIgnoresUnknownKeys() {
        val word =
            ClipboardWordParser.parse(
                """
                {"word": "resilient", "meaning": "회복력 있는", "example": "She is resilient.", "memo": "형용사", "level": 3}
                """.trimIndent(),
            )

        assertEquals(
            ClipboardWord(
                term = "resilient",
                meaning = "회복력 있는",
                example = "She is resilient.",
                memo = "형용사",
            ),
            word,
        )
    }

    @Test
    fun parse_surroundingWhitespace_isTrimmed() {
        val word = ClipboardWordParser.parse("\n\n  {\"word\": \"apple\", \"meaning\": \"사과\"}  \n")

        assertEquals(ClipboardWord(term = "apple", meaning = "사과"), word)
    }

    @Test
    fun parse_fieldValues_areTrimmed() {
        val word = ClipboardWordParser.parse("""{"word": "  apple ", "meaning": "\t사과\n", "example": " ", "memo": "  "}""")

        assertEquals(ClipboardWord(term = "apple", meaning = "사과"), word)
    }

    @Test
    fun parse_jsonCodeFence_isStripped() {
        val word =
            ClipboardWordParser.parse(
                """
                ```json
                {"word": "apple", "meaning": "사과", "example": "I ate an apple."}
                ```
                """.trimIndent(),
            )

        assertEquals(
            ClipboardWord(term = "apple", meaning = "사과", example = "I ate an apple."),
            word,
        )
    }

    @Test
    fun parse_plainCodeFence_isStripped() {
        val word =
            ClipboardWordParser.parse(
                """
                ```
                {"word": "apple", "meaning": "사과"}
                ```
                """.trimIndent(),
            )

        assertEquals(ClipboardWord(term = "apple", meaning = "사과"), word)
    }

    @Test
    fun parse_uppercaseFenceLabel_isStripped() {
        val word = ClipboardWordParser.parse("```JSON {\"word\": \"apple\", \"meaning\": \"사과\"} ```")

        assertEquals(ClipboardWord(term = "apple", meaning = "사과"), word)
    }

    @Test
    fun parse_plainText_isIgnored() {
        assertNull(ClipboardWordParser.parse("apple 사과"))
    }

    @Test
    fun parse_jsonArray_isIgnored() {
        assertNull(ClipboardWordParser.parse("""[{"word": "apple", "meaning": "사과"}]"""))
    }

    @Test
    fun parse_missingOrBlankMeaning_isIgnored() {
        assertNull(ClipboardWordParser.parse("""{"word": "apple"}"""))
        assertNull(ClipboardWordParser.parse("""{"word": "apple", "meaning": "   "}"""))
    }

    @Test
    fun parse_blankWord_isIgnored() {
        assertNull(ClipboardWordParser.parse("""{"word": "", "meaning": "사과"}"""))
    }

    @Test
    fun parse_nonStringValues_areIgnored() {
        assertNull(ClipboardWordParser.parse("""{"word": 123, "meaning": "사과"}"""))
        assertNull(ClipboardWordParser.parse("""{"word": null, "meaning": "사과"}"""))
        assertNull(ClipboardWordParser.parse("""{"word": {"text": "apple"}, "meaning": "사과"}"""))
    }

    @Test
    fun parse_textAroundJsonObject_isIgnored() {
        assertNull(ClipboardWordParser.parse("""{"word": "apple", "meaning": "사과"} 를 저장해 주세요"""))
        assertNull(ClipboardWordParser.parse("""{"word": "apple", "meaning": "사과"}{"word": "pear"}"""))
        assertNull(ClipboardWordParser.parse("""{"word": "apple", "meaning": "사과",}"""))
    }

    @Test
    fun parse_emptyInput_isIgnored() {
        assertNull(ClipboardWordParser.parse(null))
        assertNull(ClipboardWordParser.parse(""))
        assertNull(ClipboardWordParser.parse("   \n\t "))
        assertNull(ClipboardWordParser.parse("{}"))
    }
}
