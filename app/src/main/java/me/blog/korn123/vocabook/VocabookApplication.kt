package me.blog.korn123.vocabook

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import me.blog.korn123.vocabook.data.DefaultStudyStatsRepository
import me.blog.korn123.vocabook.data.DefaultVocabookRepository
import me.blog.korn123.vocabook.data.LearnerProfileStore
import me.blog.korn123.vocabook.data.QuizInputModeStore
import me.blog.korn123.vocabook.data.SharedPreferencesLearnerProfileStore
import me.blog.korn123.vocabook.data.SharedPreferencesQuizInputModeStore
import me.blog.korn123.vocabook.data.StudyStatsRepository
import me.blog.korn123.vocabook.data.VocabookRepository
import me.blog.korn123.vocabook.data.local.StarterDeckSeeder
import me.blog.korn123.vocabook.data.local.VocabookDatabase

/**
 * 수동 DI 진입점입니다. 화면(ViewModel)은 여기서 만든 저장소만 받습니다.
 */
class VocabookApplication : Application() {
    /** 화면과 무관하게 앱이 살아 있는 동안 돌리는 작업 범위입니다(DB·파일 입출력은 IO). */
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

    /** 학습자 프로필(이름·사진)을 기억하는 저장소입니다. */
    val learnerProfileStore: LearnerProfileStore by lazy { SharedPreferencesLearnerProfileStore(this) }

    override fun onCreate() {
        super.onCreate()
        // 업데이트 설치에서는 DB를 만들 때(onCreate)가 불리지 않으므로, 첫 실행에 기초 단어장이
        // 빠져 있으면 여기서 채웁니다. 한 번 확인한 뒤로는 SharedPreferences 깃발로 건너뜁니다.
        applicationScope.launch {
            runCatching {
                StarterDeckSeeder
                    .create(this@VocabookApplication, VocabookDatabase.getInstance(this@VocabookApplication))
                    .seedIfNeeded()
            }.onFailure { error ->
                Log.w(TAG, "기초 단어장을 확인하지 못했습니다. 다음 실행에서 다시 시도합니다.", error)
            }
        }
    }

    private companion object {
        const val TAG = "VocabookApplication"
    }
}
