package me.blog.korn123.vocabook

import android.app.Application
import me.blog.korn123.vocabook.data.DefaultStudyStatsRepository
import me.blog.korn123.vocabook.data.DefaultVocabookRepository
import me.blog.korn123.vocabook.data.QuizInputModeStore
import me.blog.korn123.vocabook.data.SharedPreferencesQuizInputModeStore
import me.blog.korn123.vocabook.data.StudyStatsRepository
import me.blog.korn123.vocabook.data.VocabookRepository
import me.blog.korn123.vocabook.data.local.VocabookDatabase

/**
 * 수동 DI 진입점입니다. 화면(ViewModel)은 여기서 만든 저장소만 받습니다.
 */
class VocabookApplication : Application() {
    val vocabookRepository: VocabookRepository by lazy {
        DefaultVocabookRepository(
            deckDao = VocabookDatabase.getInstance(this).deckDao(),
            wordDao = VocabookDatabase.getInstance(this).wordDao(),
            wrongAnswerDao = VocabookDatabase.getInstance(this).wrongAnswerDao(),
        )
    }

    /** 일별 학습 기록(통계 대시보드)을 읽고 쓰는 저장소입니다. */
    val studyStatsRepository: StudyStatsRepository by lazy {
        DefaultStudyStatsRepository(studyLogDao = VocabookDatabase.getInstance(this).studyLogDao())
    }

    /** 퀴즈 답 입력 방식(4지선다·스펠링) 선택을 기억하는 저장소입니다. */
    val quizInputModeStore: QuizInputModeStore by lazy { SharedPreferencesQuizInputModeStore(this) }
}
