package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.data.local.STARTER_DECKS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 기초 단어장 콘텐츠(4권 × 25단어 = 100단어)가 규칙을 지키는지 확인합니다.
 * Android 없이 도는 순수 JVM 테스트입니다.
 */
class StarterDeckContentTest {
    private val words = STARTER_DECKS.flatMap { deck -> deck.words }

    @Test
    fun fourThemedDecksHoldTwentyFiveWordsEach() {
        assertEquals(4, STARTER_DECKS.size)
        STARTER_DECKS.forEach { deck ->
            assertEquals("‘${deck.id}’ 단어장의 단어 수", 25, deck.words.size)
        }
        assertEquals(100, words.size)
    }

    @Test
    fun termsAreUniqueAcrossAllDecks() {
        val terms = words.map { it.term.lowercase() }

        assertEquals("철자가 겹치는 단어: ${terms.groupBy { it }.filterValues { it.size > 1 }.keys}", terms.size, terms.toSet().size)
        terms.forEach { term ->
            assertTrue("철자에 공백이 들어간 단어: ‘$term’", !term.trim().contains(" "))
        }
    }

    @Test
    fun deckIdentifiersAndNamesAreDistinct() {
        assertEquals(4, STARTER_DECKS.map { it.id }.toSet().size)
        assertEquals(4, STARTER_DECKS.map { it.nameRes }.toSet().size)
    }

    @Test
    fun everyWordHasMeaningExampleAndMemo() {
        words.forEach { word ->
            assertTrue("‘${word.term}’의 철자가 비었습니다.", word.term.isNotBlank())
            assertTrue("‘${word.term}’의 철자는 소문자로 시작해야 합니다.", word.term.first().isLowerCase())
            assertTrue("‘${word.term}’의 뜻이 비었습니다.", word.meaning.isNotBlank())
            assertTrue(
                "‘${word.term}’의 뜻은 한국어여야 합니다: ‘${word.meaning}’",
                word.meaning.any { it in '가'..'힣' },
            )
            assertTrue("‘${word.term}’의 예문이 비었습니다.", word.example.isNotBlank())
            assertTrue("‘${word.term}’의 메모가 비었습니다.", word.memo.isNotBlank())
        }
    }

    @Test
    fun exampleIsAShortSentenceWithTheWordInside() {
        words.forEach { word ->
            assertTrue(
                "‘${word.term}’의 예문이 단어를 담고 있지 않습니다: ‘${word.example}’",
                word.example.lowercase().contains(word.term.lowercase()),
            )
            assertTrue(
                "‘${word.term}’의 예문은 마침표·물음표·느낌표로 끝나야 합니다: ‘${word.example}’",
                word.example.trim().last() in setOf('.', '?', '!'),
            )
            assertTrue(
                "‘${word.term}’의 예문이 초등 저학년에게 너무 깁니다(${word.example.length}자): ‘${word.example}’",
                word.example.length <= 60,
            )
        }
    }

    @Test
    fun memoIsOneShortTip() {
        words.forEach { word ->
            assertTrue(
                "‘${word.term}’의 메모가 너무 깁니다: ‘${word.memo}’",
                word.memo.length <= 30,
            )
            assertTrue(
                "‘${word.term}’의 메모는 한 줄이어야 합니다: ‘${word.memo}’",
                !word.memo.contains("\n"),
            )
        }
    }
}
