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
    fun starterDeckNamesAndHomeTitleAreEnglish() {
        assertEquals("Animals & Nature", context.getString(R.string.starter_deck_animals_nature))
        assertEquals("School & Family", context.getString(R.string.starter_deck_school_family))
        assertEquals("Food & Home", context.getString(R.string.starter_deck_food_home))
        assertEquals("Actions, Colors & Feelings", context.getString(R.string.starter_deck_actions_colors_feelings))
        assertEquals("Your progress", context.getString(R.string.home_summary_title))
        assertEquals("Last 30 days", context.getString(R.string.stats_range_month))
    }

    @Test
    fun learnerProfileAndResultScreensUseEnglishPhrasing() {
        assertEquals("Set up your learner profile", context.getString(R.string.profile_set_up))
        assertEquals("Jiu's wordbook", context.getString(R.string.profile_greeting, "Jiu"))
        assertEquals("Jiu, here are your results", context.getString(R.string.quiz_result_title_named, "Jiu"))
        assertEquals("Jiu, perfect! You knew every word.", context.getString(R.string.quiz_result_perfect_named, "Jiu"))
        assertEquals("Jiu, all done!", context.getString(R.string.flashcard_result_title_named, "Jiu"))
        assertEquals("You went through all 12 cards", context.getString(R.string.flashcard_result_body, 12))
    }

    @Test
    fun wordEditorClipboardHintIsEnglish() {
        assertEquals("Filled from clipboard JSON", context.getString(R.string.word_editor_clipboard_filled))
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
        assertEquals("동물과 자연", context.getString(R.string.starter_deck_animals_nature))
        assertEquals("학교와 가족", context.getString(R.string.starter_deck_school_family))
        assertEquals("음식과 집", context.getString(R.string.starter_deck_food_home))
        assertEquals("동작 · 색 · 마음", context.getString(R.string.starter_deck_actions_colors_feelings))
        assertEquals(
            "‘TOEIC’와 안에 있는 단어 3개가 함께 지워집니다. 되돌릴 수 없어요.",
            context.getString(R.string.home_deck_delete_confirm_body, "TOEIC", 3),
        )
    }

    @Test
    fun learnerProfileAndResultScreensUseKoreanPhrasing() {
        assertEquals("학습자 프로필 설정", context.getString(R.string.profile_set_up))
        assertEquals("지우님의 단어장", context.getString(R.string.profile_greeting, "지우"))
        assertEquals("지우님, 퀴즈 결과예요", context.getString(R.string.quiz_result_title_named, "지우"))
        assertEquals("지우님, 플래시카드 완료!", context.getString(R.string.flashcard_result_title_named, "지우"))
        assertEquals("새로 외운 단어 5개", context.getString(R.string.flashcard_result_memorized, 5))
    }

    @Test
    fun wordEditorClipboardHintIsKorean() {
        assertEquals("클립보드 JSON에서 불러왔어요", context.getString(R.string.word_editor_clipboard_filled))
    }
}
