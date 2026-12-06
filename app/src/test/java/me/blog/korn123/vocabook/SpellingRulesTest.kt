package me.blog.korn123.vocabook

import me.blog.korn123.vocabook.domain.SpellingRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 스펠링 채점·힌트·예문 가리기 규칙을 Android 없이 확인합니다.
 *
 * 정책(대소문자·앞뒤 공백·연속 내부 공백은 무시, 하이픈·아포스트로피·글자 사이 공백은 오답)을
 * 테스트 이름과 함께 남겨 두어 나중에 규칙을 바꿀 때 의도한 동작인지 확인할 수 있게 합니다.
 */
class SpellingRulesTest {
    // ------------------------------------------------------------------ 정규화

    @Test
    fun normalize_ignoresCaseAndOuterWhitespace() {
        assertEquals("apple", SpellingRules.normalize("  Apple  "))
        assertEquals("vocabulary", SpellingRules.normalize("\tVocabulary\n"))
    }

    @Test
    fun normalize_collapsesConsecutiveInternalWhitespace() {
        assertEquals("ice cream", SpellingRules.normalize("ice   cream"))
        assertEquals("ice cream", SpellingRules.normalize("ice\tcream"))
        assertEquals("ice cream", SpellingRules.normalize("ice\u00A0cream"))
        assertEquals("a b c", SpellingRules.normalize("a  b \n c"))
    }

    @Test
    fun normalize_keepsHyphenAndApostrophe() {
        assertEquals("well-known", SpellingRules.normalize("Well-Known"))
        assertEquals("don't", SpellingRules.normalize("DON'T"))
    }

    // -------------------------------------------------------------------- 채점

    @Test
    fun isCorrect_acceptsCaseAndSpacingVariants() {
        assertTrue(SpellingRules.isCorrect("Apple", "apple"))
        assertTrue(SpellingRules.isCorrect("  APPLE ", "apple"))
        assertTrue(SpellingRules.isCorrect("ice   cream", "ice cream"))
    }

    @Test
    fun isCorrect_rejectsHyphenAndSpaceVariants() {
        // 하이픈·공백은 철자의 일부로 봅니다. icecream ≠ ice cream, well known ≠ well-known.
        assertFalse(SpellingRules.isCorrect("icecream", "ice cream"))
        assertFalse(SpellingRules.isCorrect("well known", "well-known"))
        assertFalse(SpellingRules.isCorrect("dont", "don't"))
    }

    @Test
    fun isCorrect_rejectsLettersSpacedApart() {
        // 공백은 낱말 경계에서만 허용합니다. 글자 사이에 끼워 넣은 공백은 오답입니다.
        assertFalse(SpellingRules.isCorrect("v o c a b", "vocab"))
    }

    @Test
    fun isCorrect_rejectsBlankInput() {
        assertFalse(SpellingRules.isCorrect("", "vocab"))
        assertFalse(SpellingRules.isCorrect("   ", "vocab"))
    }

    @Test
    fun letterCount_ignoresSpacesAndPunctuation() {
        assertEquals(10, SpellingRules.letterCount("vocabulary"))
        assertEquals(8, SpellingRules.letterCount("ice cream"))
        assertEquals(9, SpellingRules.letterCount("well-known"))
        assertEquals(4, SpellingRules.letterCount("don't"))
    }

    // -------------------------------------------------------------------- 힌트

    @Test
    fun hint_revealsFirstLetterAndMasksTheRest() {
        assertEquals("v _ _ _ _ _ _ _ _ _", SpellingRules.hint("vocabulary"))
        assertEquals("a", SpellingRules.hint("A"))
    }

    @Test
    fun hint_keepsWordGapsAndHyphenVisible() {
        // 공백은 낱말 경계(넓은 간격)로, 하이픈은 철자의 일부라 그대로 보여 줍니다.
        assertEquals("i _ _  _ _ _ _ _", SpellingRules.hint("ice cream"))
        assertEquals("w _ _ _ - _ _ _ _ _", SpellingRules.hint("well-known"))
        assertEquals("d _ _ ' _", SpellingRules.hint("don't"))
    }

    @Test
    fun hint_showsOnlyOneLetterForRepeatedFirstLetter() {
        assertEquals("a _ _ _ _", SpellingRules.hint("aaaaa"))
    }

    @Test
    fun hint_isEmptyForBlankAnswer() {
        assertEquals("", SpellingRules.hint("   "))
    }

    // ------------------------------------------------------------- 예문 가리기

    @Test
    fun maskTermInExample_replacesWholeWordIgnoringCase() {
        assertEquals(
            "I like ___ a lot.",
            SpellingRules.maskTermInExample("I like Vocabulary a lot.", "vocabulary"),
        )
    }

    @Test
    fun maskTermInExample_masksEveryOccurrence() {
        assertEquals(
            "___ and ___ are different words.",
            SpellingRules.maskTermInExample("Apple and apple are different words.", "apple"),
        )
    }

    @Test
    fun maskTermInExample_doesNotTouchLargerWords() {
        // art는 start 안의 일부이므로 가리지 않습니다.
        assertEquals("We start now.", SpellingRules.maskTermInExample("We start now.", "art"))
    }

    @Test
    fun maskTermInExample_handlesMultiWordTerm() {
        assertEquals("I ate ___.", SpellingRules.maskTermInExample("I ate ice cream.", "ice cream"))
    }

    @Test
    fun maskTermInExample_keepsBlankExampleBlank() {
        assertEquals("", SpellingRules.maskTermInExample("   ", "apple"))
        assertEquals("", SpellingRules.maskTermInExample("", "apple"))
    }
}
