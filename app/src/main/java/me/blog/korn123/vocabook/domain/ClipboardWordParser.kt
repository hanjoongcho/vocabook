package me.blog.korn123.vocabook.domain

import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

/** 클립보드 JSON에서 읽은 단어 초안입니다. `example`·`memo`는 없으면 빈 문자열입니다. */
data class ClipboardWord(
    val term: String,
    val meaning: String,
    val example: String = "",
    val memo: String = "",
)

/**
 * 클립보드에 복사해 둔 JSON 한 건을 단어 초안으로 바꾸는 파서입니다.
 *
 * - 앞뒤 공백을 지우고, 마크다운 코드펜스(```` ```json … ``` ````, ```` ``` … ``` ````)가 전체를 감싸면 벗겨 냅니다.
 * - JSON 객체이고 `word`·`meaning`이 비어 있지 않은 문자열일 때만 값을 돌려줍니다.
 * - `example`·`memo`는 선택이며, 없거나 문자열이 아니면 빈 문자열입니다.
 * - 그 밖(일반 텍스트·배열·다른 구조·필수 키 누락)은 `null`입니다. 붙여넣은 내용이 무엇이든 팝업은 지금과 똑같이 동작해야 하므로 조용히 무시합니다.
 *
 * Android 표준 `org.json`을 쓰므로 JVM 테스트는 Robolectric에서 실행합니다(`ClipboardWordParserTest`).
 */
object ClipboardWordParser {
    private const val FENCE = "```"
    private const val JSON_LABEL = "json"
    private const val END_OF_INPUT = '\u0000'

    private const val KEY_TERM = "word"
    private const val KEY_MEANING = "meaning"
    private const val KEY_EXAMPLE = "example"
    private const val KEY_MEMO = "memo"

    /** 클립보드 텍스트를 단어 초안으로 바꿉니다. 쓸 수 있는 JSON이 아니면 `null`입니다. */
    fun parse(raw: String?): ClipboardWord? {
        val text = stripCodeFence(raw?.trim().orEmpty())
        // `JSONObject`는 배열·문자열도 받으므로, 객체 리터럴일 때만 파싱합니다.
        if (text.length < 2 || text.first() != '{' || text.last() != '}') {
            return null
        }
        val tokener = JSONTokener(text)
        val json =
            try {
                val parsed = JSONObject(tokener)
                // `JSONObject`는 객체 뒤에 남은 글자를 보지 않으므로, 남은 내용이 있으면 읽지 않습니다.
                if (tokener.nextClean() != END_OF_INPUT) {
                    return null
                }
                parsed
            } catch (ignored: JSONException) {
                return null
            }

        val term = json.stringValue(KEY_TERM).trim()
        val meaning = json.stringValue(KEY_MEANING).trim()
        if (term.isEmpty() || meaning.isEmpty()) {
            return null
        }
        return ClipboardWord(
            term = term,
            meaning = meaning,
            example = json.stringValue(KEY_EXAMPLE).trim(),
            memo = json.stringValue(KEY_MEMO).trim(),
        )
    }

    /** 문자열이 아닌 값(숫자·`null`·객체)은 빈 문자열로 봅니다. */
    private fun JSONObject.stringValue(key: String): String = opt(key) as? String ?: ""

    /** 마크다운 코드펜스가 문자열 전체를 감싸면 벗겨 냅니다. `json` 같은 언어 표시도 함께 지웁니다. */
    private fun stripCodeFence(text: String): String {
        if (!text.startsWith(FENCE) || !text.endsWith(FENCE) || text.length < FENCE.length * 2) {
            return text
        }
        val inner = text.substring(FENCE.length, text.length - FENCE.length).trim()
        val labelled =
            inner.length > JSON_LABEL.length &&
                inner.startsWith(JSON_LABEL, ignoreCase = true) &&
                !inner[JSON_LABEL.length].isLetterOrDigit()
        return if (labelled) inner.substring(JSON_LABEL.length).trim() else inner
    }
}
