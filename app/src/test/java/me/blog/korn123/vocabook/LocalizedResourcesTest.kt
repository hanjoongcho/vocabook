package me.blog.korn123.vocabook

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 영어 기기(로캘 `en`)에서 실제로 `values-en/strings.xml`이 선택되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행 — 앱을 띄우지 않고 리소스 해석만 봅니다)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "en")
class EnglishResourcesTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun flashcardActionsUseEnglishPhrasing() {
        assertEquals("Got it", context.getString(R.string.flashcard_memorized))
        assertEquals("Review again", context.getString(R.string.flashcard_need_review))
    }

    @Test
    fun formatArgumentsAreAppliedInEnglish() {
        assertEquals(
            "“TOEIC” and its 3 words will be deleted together. This can't be undone.",
            context.getString(R.string.home_deck_delete_confirm_body, "TOEIC", 3),
        )
        assertEquals(
            "This clears all 4 words waiting for review in “TOEIC”. Your total miss counts stay on record.",
            context.getString(R.string.wrong_notes_clear_confirm_body_deck, "TOEIC", 4),
        )
        assertEquals("68% accuracy", context.getString(R.string.quiz_result_accuracy, 68))
    }

    @Test
    fun sampleDeckNameAndHomeTitleAreEnglish() {
        assertEquals("Essential starter words", context.getString(R.string.sample_deck_name))
        assertEquals("Your progress", context.getString(R.string.home_summary_title))
        assertEquals("Last 30 days", context.getString(R.string.stats_range_month))
    }
}

/**
 * 로캘 `ko`(또는 지원하지 않는 언어)에서는 기본 `values/strings.xml`의 한국어가 선택되는지 확인합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ko")
class KoreanResourcesTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun koreanIsTheDefaultStrings() {
        assertEquals("외웠어요", context.getString(R.string.flashcard_memorized))
        assertEquals("다시 볼래요", context.getString(R.string.flashcard_need_review))
        assertEquals("기초 필수 영단어", context.getString(R.string.sample_deck_name))
        assertEquals(
            "‘TOEIC’와 안에 있는 단어 3개가 함께 지워집니다. 되돌릴 수 없어요.",
            context.getString(R.string.home_deck_delete_confirm_body, "TOEIC", 3),
        )
    }
}
