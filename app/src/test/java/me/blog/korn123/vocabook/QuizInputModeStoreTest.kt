package me.blog.korn123.vocabook

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.vocabook.data.SharedPreferencesQuizInputModeStore
import me.blog.korn123.vocabook.model.QuizInputMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 퀴즈 답 입력 방식 선택이 SharedPreferences에 저장되어 다음 판에도 유지되는지 확인합니다.
 * (JVM에서 Robolectric으로 실행)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuizInputModeStoreTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun load_withoutSavedValue_returnsMultipleChoice() {
        val store = SharedPreferencesQuizInputModeStore(context, fileName = "quiz-mode-default")

        assertEquals(QuizInputMode.MultipleChoice, store.load())
    }

    @Test
    fun save_thenLoad_keepsSpellingChoice() {
        val fileName = "quiz-mode-spelling"

        SharedPreferencesQuizInputModeStore(context, fileName).save(QuizInputMode.Spelling)

        // 앱을 다시 열어도 남도록 새 인스턴스로 읽습니다.
        assertEquals(QuizInputMode.Spelling, SharedPreferencesQuizInputModeStore(context, fileName).load())
    }

    @Test
    fun save_thenLoad_keepsMultipleChoiceAfterSwitchingBack() {
        val fileName = "quiz-mode-switch"
        val store = SharedPreferencesQuizInputModeStore(context, fileName)

        store.save(QuizInputMode.Spelling)
        store.save(QuizInputMode.MultipleChoice)

        assertEquals(QuizInputMode.MultipleChoice, SharedPreferencesQuizInputModeStore(context, fileName).load())
    }

    @Test
    fun load_withUnknownStoredValue_fallsBackToMultipleChoice() {
        val fileName = "quiz-mode-unknown"
        context
            .getSharedPreferences(fileName, Context.MODE_PRIVATE)
            .edit()
            .putString(SharedPreferencesQuizInputModeStore.KEY_QUIZ_INPUT_MODE, "typing")
            .commit()

        assertEquals(QuizInputMode.MultipleChoice, SharedPreferencesQuizInputModeStore(context, fileName).load())
    }

    @Test
    fun fromStored_mapsEveryStorageValue() {
        QuizInputMode.entries.forEach { mode ->
            assertEquals(mode, QuizInputMode.fromStored(mode.storageValue))
        }
        assertEquals(QuizInputMode.MultipleChoice, QuizInputMode.fromStored(null))
    }
}
