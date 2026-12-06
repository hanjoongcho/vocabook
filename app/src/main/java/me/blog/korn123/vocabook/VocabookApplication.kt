package me.blog.korn123.vocabook

import android.app.Application
import me.blog.korn123.vocabook.data.DefaultVocabookRepository
import me.blog.korn123.vocabook.data.QuizInputModeStore
import me.blog.korn123.vocabook.data.SharedPreferencesQuizInputModeStore
import me.blog.korn123.vocabook.data.VocabookRepository
import me.blog.korn123.vocabook.data.local.VocabookDatabase

/**
 * 수동 DI 진입점입니다. 화면(ViewModel)은 여기서 만든 저장소 하나만 받습니다.
 */
class VocabookApplication : Application() {
    val vocabookRepository: VocabookRepository by lazy {
        DefaultVocabookRepository(
            deckDao = VocabookDatabase.getInstance(this).deckDao(),
            wordDao = VocabookDatabase.getInstance(this).wordDao(),
            wrongAnswerDao = VocabookDatabase.getInstance(this).wrongAnswerDao(),
        )
    }

    /** 퀴즈 답 입력 방식(4지선다·스펠링) 선택을 기억하는 저장소입니다. */
    val quizInputModeStore: QuizInputModeStore by lazy { SharedPreferencesQuizInputModeStore(this) }
}
