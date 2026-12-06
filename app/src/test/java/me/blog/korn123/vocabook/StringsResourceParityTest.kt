package me.blog.korn123.vocabook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * `values/strings.xml`(한국어)와 `values-en/strings.xml`(영어)가 1:1로 유지되는지 검사합니다.
 *
 * - 키 집합이 같은지(빠짐·추가 없음)
 * - 포맷 인자(`%1$d`, `%2$s`, `%%`)가 같은지
 * - 비어 있는 번역이 없는지, 영어 문자열에 한글이 섞이지 않았는지
 * - Android 13+ 앱별 언어 설정(`locales_config.xml` + 매니페스트 연결)이 있는지
 *
 * 문자열을 추가할 때 두 파일을 함께 고치지 않으면 이 테스트가 실패합니다.
 */
class StringsResourceParityTest {
    private val valuesStrings: File = resourceFile("values/strings.xml")
    private val englishStrings: File = resourceFile("values-en/strings.xml")

    @Test
    fun englishStringsHaveExactlyTheSameKeys() {
        val korean = readStrings(valuesStrings)
        val english = readStrings(englishStrings)

        assertEquals(
            "values-en/strings.xml에 빠진 키: ${korean.keys - english.keys}",
            emptySet<String>(),
            korean.keys - english.keys,
        )
        assertEquals(
            "values/strings.xml에 없는 키가 values-en에 있음: ${english.keys - korean.keys}",
            emptySet<String>(),
            english.keys - korean.keys,
        )
        assertEquals(korean.keys, english.keys)
    }

    @Test
    fun englishStringsKeepTheSameFormatArguments() {
        val korean = readStrings(valuesStrings)
        val english = readStrings(englishStrings)

        korean.forEach { (key, koreanValue) ->
            val englishValue = english.getValue(key)
            assertEquals(
                "‘$key’의 포맷 인자가 다릅니다. ko=‘$koreanValue’, en=‘$englishValue’",
                formatSpecifiers(koreanValue),
                formatSpecifiers(englishValue),
            )
        }
    }

    @Test
    fun formatArgumentsAreAlwaysPositional() {
        val all = readStrings(valuesStrings) + readStrings(englishStrings)

        all.forEach { (key, value) ->
            formatSpecifiers(value).forEach { specifier ->
                assertTrue(
                    "‘$key’의 포맷 인자 ‘$specifier’는 %1\$d처럼 위치를 지정해야 합니다.",
                    specifier == "%%" || specifier.matches(Regex("""%\d+\$.*""")),
                )
            }
        }
    }

    @Test
    fun translationsAreFilledAndEnglishHasNoKoreanText() {
        val english = readStrings(englishStrings)

        english.forEach { (key, value) ->
            assertTrue("‘$key’의 영어 문자열이 비어 있습니다.", value.isNotBlank())
            assertTrue(
                "‘$key’의 영어 문자열에 한글이 남아 있습니다: ‘$value’",
                value.none { it in '\uAC00'..'\uD7A3' },
            )
        }
        readStrings(valuesStrings).forEach { (key, value) ->
            assertTrue("‘$key’의 한국어 문자열이 비어 있습니다.", value.isNotBlank())
        }
    }

    @Test
    fun localesConfigDeclaresKoreanAndEnglish() {
        val localesConfig = resourceFile("xml/locales_config.xml")
        assertTrue("res/xml/locales_config.xml이 없습니다.", localesConfig.isFile)
        val locales = localesConfig.readText()
        assertTrue("locales_config.xml에 ko가 없습니다.", locales.contains("android:name=\"ko\""))
        assertTrue("locales_config.xml에 en이 없습니다.", locales.contains("android:name=\"en\""))

        val manifest = projectFile("app/src/main/AndroidManifest.xml").readText()
        assertTrue(
            "AndroidManifest의 <application>에 android:localeConfig가 연결되어 있지 않습니다.",
            manifest.contains("android:localeConfig=\"@xml/locales_config\""),
        )
    }

    @Test
    fun flashcardActionsUseNaturalEnglish() {
        val english = readStrings(englishStrings)

        assertEquals("Got it", english.getValue("flashcard_memorized"))
        assertEquals("Review again", english.getValue("flashcard_need_review"))
    }

    /** 문자열 리소스의 `name` → 값(포맷 인자 확인용 원문) 맵을 읽습니다. */
    private fun readStrings(file: File): Map<String, String> {
        assertTrue("문자열 리소스를 찾지 못했습니다: ${file.absolutePath}", file.isFile)
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        val result = LinkedHashMap<String, String>()
        for (index in 0 until nodes.length) {
            val element = nodes.item(index) as Element
            result[element.getAttribute("name")] = element.textContent.trim()
        }
        return result
    }

    private fun formatSpecifiers(value: String): List<String> = FORMAT_SPECIFIER.findAll(value).map { it.value }.sorted().toList()

    /** 테스트 실행 위치가 모듈(app/)이든 저장소 루트이든 `app/src/main/res`를 찾습니다. */
    private fun resourceFile(relativePath: String): File = projectFile("app/src/main/res/$relativePath")

    private fun projectFile(relativePath: String): File {
        var directory: File? = File("").absoluteFile
        while (directory != null) {
            val candidate = File(directory, relativePath)
            if (candidate.isFile) return candidate
            directory = directory.parentFile
        }
        return File(relativePath)
    }

    private companion object {
        val FORMAT_SPECIFIER = Regex("""%%|%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z]""")
    }
}
