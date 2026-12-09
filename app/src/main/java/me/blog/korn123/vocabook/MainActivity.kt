package me.blog.korn123.vocabook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.blog.korn123.vocabook.ui.VocabookApp
import me.blog.korn123.vocabook.ui.VocabookViewModel
import me.blog.korn123.vocabook.ui.theme.VocabookTheme

class MainActivity : ComponentActivity() {
    private val viewModel: VocabookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VocabookTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val learnerPhoto by viewModel.learnerPhoto.collectAsStateWithLifecycle()
                VocabookApp(
                    state = uiState,
                    learnerPhoto = learnerPhoto,
                    onGoHome = viewModel::goHome,
                    onGoBack = viewModel::goBack,
                    onOpenDeck = viewModel::openDeck,
                    onCreateDeck = viewModel::createDeck,
                    onRenameDeck = viewModel::renameDeck,
                    onDeleteDeck = viewModel::deleteDeck,
                    onSaveWord = viewModel::saveWord,
                    onDeleteWord = viewModel::deleteWord,
                    onToggleMemorized = viewModel::toggleMemorized,
                    onStartFlashcard = viewModel::startFlashcard,
                    onStartDailyReview = viewModel::startDailyReview,
                    onRefreshReview = viewModel::refreshReviewWindow,
                    onFlipCard = viewModel::flipCard,
                    onMarkFlashcard = viewModel::markFlashcard,
                    onStartQuiz = viewModel::startQuiz,
                    onSelectQuizChoice = viewModel::selectQuizChoice,
                    onSubmitQuizSpelling = viewModel::submitQuizSpelling,
                    onUseQuizHint = viewModel::useQuizHint,
                    onQuizInputModeChange = viewModel::setQuizInputMode,
                    onAdvanceQuiz = viewModel::advanceQuiz,
                    onRetryQuiz = viewModel::retryQuiz,
                    onOpenWrongNotes = viewModel::openWrongNotes,
                    onOpenStats = viewModel::openStats,
                    onStatsRangeChange = viewModel::setStatsRange,
                    onStartWrongReview = viewModel::startWrongReview,
                    onSelectWrongReviewChoice = viewModel::selectWrongReviewChoice,
                    onAdvanceWrongReview = viewModel::advanceWrongReview,
                    onReleaseWrongAnswer = viewModel::releaseWrongAnswer,
                    onClearWrongAnswers = viewModel::clearWrongAnswers,
                    onSaveLearnerProfile = viewModel::saveLearnerProfile,
                    onImportCsv = viewModel::importCsv,
                    onBuildCsv = viewModel::buildCsv,
                    onNotifyExported = viewModel::notifyExported,
                    onNotifyExportFailed = viewModel::notifyExportFailed,
                    onNotifyImportFailed = viewModel::notifyImportFailed,
                    onConsumeNotice = viewModel::consumeNotice,
                )
            }
        }
    }
}
