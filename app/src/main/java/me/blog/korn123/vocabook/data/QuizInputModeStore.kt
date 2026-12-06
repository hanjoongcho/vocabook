package me.blog.korn123.vocabook.data

import android.content.Context
import me.blog.korn123.vocabook.model.QuizInputMode

/**
 * 퀴즈 답 입력 방식 선택을 기기에 기억해 두는 저장소입니다.
 * DB가 아니라 `SharedPreferences`에 두어 앱을 다시 열어도 마지막 선택을 그대로 씁니다.
 */
interface QuizInputModeStore {
    /** 저장된 방식을 읽습니다. 저장한 적이 없거나 알 수 없는 값이면 [QuizInputMode.DEFAULT]입니다. */
    fun load(): QuizInputMode

    /** 사용자가 고른 방식을 저장합니다. */
    fun save(mode: QuizInputMode)
}

/** `SharedPreferences` 기반 구현입니다. */
class SharedPreferencesQuizInputModeStore(
    context: Context,
    fileName: String = DEFAULT_FILE_NAME,
) : QuizInputModeStore {
    private val preferences = context.applicationContext.getSharedPreferences(fileName, Context.MODE_PRIVATE)

    override fun load(): QuizInputMode = QuizInputMode.fromStored(preferences.getString(KEY_QUIZ_INPUT_MODE, null))

    override fun save(mode: QuizInputMode) {
        preferences.edit().putString(KEY_QUIZ_INPUT_MODE, mode.storageValue).apply()
    }

    companion object {
        const val DEFAULT_FILE_NAME: String = "vocabook_settings"
        const val KEY_QUIZ_INPUT_MODE: String = "quiz_input_mode"
    }
}
