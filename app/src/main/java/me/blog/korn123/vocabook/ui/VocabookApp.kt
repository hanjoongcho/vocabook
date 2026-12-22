package me.blog.korn123.vocabook.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt
import me.blog.korn123.vocabook.R
import me.blog.korn123.vocabook.data.LearnerPhotoCrop
import me.blog.korn123.vocabook.data.PhotoCropTransform
import me.blog.korn123.vocabook.data.decodeLearnerPhotoPreview
import me.blog.korn123.vocabook.domain.ClipboardWordParser
import me.blog.korn123.vocabook.domain.QuizEngine
import me.blog.korn123.vocabook.domain.ReviewScheduler
import me.blog.korn123.vocabook.domain.SpellingRules
import me.blog.korn123.vocabook.domain.StudyStats
import me.blog.korn123.vocabook.model.DeckSummary
import me.blog.korn123.vocabook.model.FlashcardSession
import me.blog.korn123.vocabook.model.Notice
import me.blog.korn123.vocabook.model.QuizAnswerOutcome
import me.blog.korn123.vocabook.model.QuizInputMode
import me.blog.korn123.vocabook.model.QuizQuestion
import me.blog.korn123.vocabook.model.QuizSession
import me.blog.korn123.vocabook.model.QuizState
import me.blog.korn123.vocabook.model.Screen
import me.blog.korn123.vocabook.model.StudyLog
import me.blog.korn123.vocabook.model.StudySummary
import me.blog.korn123.vocabook.model.VocabookUiState
import me.blog.korn123.vocabook.model.Word
import me.blog.korn123.vocabook.model.WrongNote
import me.blog.korn123.vocabook.model.WrongReviewState
import me.blog.korn123.vocabook.ui.theme.CorrectContainer
import me.blog.korn123.vocabook.ui.theme.CorrectGreen
import me.blog.korn123.vocabook.ui.theme.WrongContainer
import me.blog.korn123.vocabook.ui.theme.WrongRed
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun VocabookApp(
    state: VocabookUiState,
    learnerPhoto: ImageBitmap?,
    onGoHome: () -> Unit,
    onGoBack: () -> Unit,
    onOpenDeck: (Long) -> Unit,
    onCreateDeck: (String) -> Unit,
    onRenameDeck: (Long, String) -> Unit,
    onDeleteDeck: (Long) -> Unit,
    onSaveWord: (Long, Long?, String, String, String, String) -> Unit,
    onDeleteWord: (Long) -> Unit,
    onToggleMemorized: (Word) -> Unit,
    onStartFlashcard: (Long?) -> Unit,
    onStartDailyReview: () -> Unit,
    onRefreshReview: () -> Unit,
    onFlipCard: () -> Unit,
    onMarkFlashcard: (Boolean) -> Unit,
    onStartQuiz: (Long?) -> Unit,
    onSelectQuizChoice: (Int) -> Unit,
    onSubmitQuizSpelling: (String) -> Unit,
    onUseQuizHint: () -> Unit,
    onQuizInputModeChange: (QuizInputMode) -> Unit,
    onAdvanceQuiz: () -> Unit,
    onRetryQuiz: () -> Unit,
    onOpenWrongNotes: (Long?) -> Unit,
    onOpenStats: () -> Unit,
    onStatsRangeChange: (Int) -> Unit,
    onStartWrongReview: () -> Unit,
    onSelectWrongReviewChoice: (Int) -> Unit,
    onAdvanceWrongReview: () -> Unit,
    onReleaseWrongAnswer: (Long) -> Unit,
    onClearWrongAnswers: (Long?) -> Unit,
    onSaveLearnerProfile: (String, Uri?, Boolean, PhotoCropTransform) -> Unit,
    onImportCsv: (Long, String) -> Unit,
    onBuildCsv: suspend (Long?) -> String,
    onNotifyExported: () -> Unit,
    onNotifyExportFailed: () -> Unit,
    onNotifyImportFailed: () -> Unit,
    onConsumeNotice: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val notice = state.notice
    val noticeMessage = notice?.let { noticeText(it) }

    LaunchedEffect(notice) {
        if (noticeMessage != null) {
            snackbarHostState.showSnackbar(noticeMessage)
            onConsumeNotice()
        }
    }

    // 기기 날짜가 바뀐 채 앱으로 돌아오면 오늘의 복습 기준일을 다시 잽니다.
    LaunchedEffect(Unit) { onRefreshReview() }

    BackHandler(enabled = state.screen != Screen.Home) { onGoBack() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            when (val screen = state.screen) {
                Screen.Home ->
                    HomeScreen(
                        state = state,
                        learnerPhoto = learnerPhoto,
                        onOpenDeck = onOpenDeck,
                        onCreateDeck = onCreateDeck,
                        onRenameDeck = onRenameDeck,
                        onDeleteDeck = onDeleteDeck,
                        onStartFlashcard = onStartFlashcard,
                        onStartDailyReview = onStartDailyReview,
                        onStartQuiz = onStartQuiz,
                        onQuizInputModeChange = onQuizInputModeChange,
                        onOpenWrongNotes = onOpenWrongNotes,
                        onOpenStats = onOpenStats,
                        onSaveLearnerProfile = onSaveLearnerProfile,
                    )

                is Screen.DeckDetail -> {
                    if (state.summaryOf(screen.deckId) == null) {
                        MissingDeckScreen(onGoHome = onGoHome)
                    } else {
                        DeckDetailScreen(
                            state = state,
                            deckId = screen.deckId,
                            onBack = onGoBack,
                            onRenameDeck = onRenameDeck,
                            onDeleteDeck = onDeleteDeck,
                            onSaveWord = onSaveWord,
                            onDeleteWord = onDeleteWord,
                            onToggleMemorized = onToggleMemorized,
                            onStartFlashcard = onStartFlashcard,
                            onStartQuiz = onStartQuiz,
                            onQuizInputModeChange = onQuizInputModeChange,
                            onOpenWrongNotes = onOpenWrongNotes,
                            onImportCsv = onImportCsv,
                            onBuildCsv = onBuildCsv,
                            onNotifyExported = onNotifyExported,
                            onNotifyExportFailed = onNotifyExportFailed,
                            onNotifyImportFailed = onNotifyImportFailed,
                        )
                    }
                }

                is Screen.Flashcard -> {
                    val session = state.flashcard
                    if (session == null) {
                        MissingDeckScreen(onGoHome = onGoHome)
                    } else {
                        FlashcardScreen(
                            session = session,
                            onBack = onGoBack,
                            onFlip = onFlipCard,
                            onMark = onMarkFlashcard,
                        )
                    }
                }

                Screen.DailyReview -> {
                    val session = state.flashcard
                    if (session == null) {
                        MissingDeckScreen(onGoHome = onGoHome)
                    } else {
                        FlashcardScreen(
                            session = session,
                            title = stringResource(R.string.review_title),
                            onBack = onGoBack,
                            onFlip = onFlipCard,
                            onMark = onMarkFlashcard,
                        )
                    }
                }

                is Screen.Quiz ->
                    QuizScreen(
                        state = state,
                        quiz = state.quiz,
                        learnerName = state.learnerName,
                        learnerPhoto = learnerPhoto,
                        onBack = onGoBack,
                        onGoHome = onGoHome,
                        onOpenDeck = onOpenDeck,
                        onSelectChoice = onSelectQuizChoice,
                        onSubmitSpelling = onSubmitQuizSpelling,
                        onUseHint = onUseQuizHint,
                        onAdvance = onAdvanceQuiz,
                        onRetry = onRetryQuiz,
                        onStartQuiz = onStartQuiz,
                    )

                Screen.FlashcardResult ->
                    state.flashcard?.let { session ->
                        FlashcardResultScreen(
                            session = session,
                            learnerName = state.learnerName,
                            learnerPhoto = learnerPhoto,
                            onReviewAgain = { onStartFlashcard(session.deckId) },
                            onGoHome = onGoHome,
                        )
                    } ?: MissingDeckScreen(onGoHome = onGoHome)

                is Screen.WrongNotes ->
                    WrongNotesScreen(
                        state = state,
                        deckId = screen.deckId,
                        onBack = onGoBack,
                        onGoHome = onGoHome,
                        onStartReview = onStartWrongReview,
                        onSelectChoice = onSelectWrongReviewChoice,
                        onAdvance = onAdvanceWrongReview,
                        onRelease = onReleaseWrongAnswer,
                        onClearAll = { onClearWrongAnswers(screen.deckId) },
                    )

                Screen.Stats ->
                    StatsScreen(
                        state = state,
                        onBack = onGoBack,
                        onRangeChange = onStatsRangeChange,
                    )
            }
        }
    }
}

@Composable
private fun noticeText(notice: Notice): String =
    when (notice) {
        is Notice.DeckCreated -> stringResource(R.string.notice_deck_created, notice.name)
        is Notice.DeckRenamed -> stringResource(R.string.notice_deck_renamed, notice.name)
        Notice.DeckDeleted -> stringResource(R.string.notice_deck_deleted)
        is Notice.WordSaved -> stringResource(R.string.notice_word_saved, notice.term)
        is Notice.DuplicateWord -> stringResource(R.string.notice_duplicate_word, notice.term)
        Notice.InvalidWord -> stringResource(R.string.notice_invalid_word)
        is Notice.Imported ->
            if (notice.skipped > 0) {
                stringResource(R.string.csv_imported_with_skipped, notice.imported, notice.skipped)
            } else {
                stringResource(R.string.csv_imported, notice.imported)
            }
        Notice.ImportFailed -> stringResource(R.string.csv_import_failed)
        Notice.Exported -> stringResource(R.string.csv_exported)
        Notice.ExportFailed -> stringResource(R.string.csv_export_failed)
        Notice.DeckIsEmpty -> stringResource(R.string.notice_deck_empty)
        Notice.WrongAnswerReleased -> stringResource(R.string.notice_wrong_released)
        Notice.ProfileSaved -> stringResource(R.string.notice_profile_saved)
        Notice.ProfilePhotoFailed -> stringResource(R.string.notice_profile_photo_failed)
        is Notice.WrongNotesCleared -> stringResource(R.string.notice_wrong_cleared, notice.count)
        Notice.DailyReviewEmpty -> stringResource(R.string.review_empty)
    }

// ------------------------------------------------------------------ 공통 조각

@Composable
private fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = if (onBack == null) 20.dp else 4.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        actions()
    }
}

@Composable
private fun MissingDeckScreen(onGoHome: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_deck_empty_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onGoHome) { Text(stringResource(R.string.action_home)) }
    }
}

// -------------------------------------------------------------------- 홈 화면

@Composable
private fun HomeScreen(
    state: VocabookUiState,
    learnerPhoto: ImageBitmap?,
    onOpenDeck: (Long) -> Unit,
    onCreateDeck: (String) -> Unit,
    onRenameDeck: (Long, String) -> Unit,
    onDeleteDeck: (Long) -> Unit,
    onStartFlashcard: (Long?) -> Unit,
    onStartDailyReview: () -> Unit,
    onStartQuiz: (Long?) -> Unit,
    onQuizInputModeChange: (QuizInputMode) -> Unit,
    onOpenWrongNotes: (Long?) -> Unit,
    onOpenStats: () -> Unit,
    onSaveLearnerProfile: (String, Uri?, Boolean, PhotoCropTransform) -> Unit,
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var renamingDeck by remember { mutableStateOf<DeckSummary?>(null) }
    var deletingDeck by remember { mutableStateOf<DeckSummary?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.home_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            LearnerProfileCard(
                name = state.learnerName,
                photo = learnerPhoto,
                onClick = { showProfileDialog = true },
            )
        }

        if (state.isLoading) {
            item {
                Text(
                    text = stringResource(R.string.home_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item {
                SummaryCard(
                    totalWords = state.totalWordCount,
                    memorizedWords = state.memorizedCount,
                    progress = state.allProgressFraction,
                )
            }

            item {
                StatsEntryCard(
                    stats = state.stats,
                    onClick = onOpenStats,
                )
            }

            if (state.totalWordCount > 0) {
                item {
                    DailyReviewCard(
                        dueCount = state.dueReviewCount,
                        onStart = onStartDailyReview,
                    )
                }
            }

            if (state.totalWordCount > 0 || state.activeWrongCount > 0) {
                item {
                    WrongNotesEntryCard(
                        activeCount = state.activeWrongCount,
                        onClick = { onOpenWrongNotes(null) },
                    )
                }
            }

            if (state.totalWordCount > 0) {
                item {
                    Text(
                        text = stringResource(R.string.home_study_all_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.home_study_all_body, state.totalWordCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item {
                    QuizModeSelector(
                        mode = state.quizInputMode,
                        onModeChange = onQuizInputModeChange,
                    )
                }
                item {
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudyCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Filled.Style, contentDescription = null) },
                            label = stringResource(R.string.home_flashcard),
                            onClick = { onStartFlashcard(null) },
                        )
                        StudyCard(
                            modifier = Modifier.weight(1f),
                            icon = { Icon(Icons.Filled.Quiz, contentDescription = null) },
                            label =
                                stringResource(
                                    if (state.quizInputMode == QuizInputMode.Spelling) {
                                        R.string.quiz_mode_spelling_card
                                    } else {
                                        R.string.home_quiz
                                    },
                                ),
                            onClick = { onStartQuiz(null) },
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_decks_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.home_deck_add))
                    }
                }
            }

            if (state.decks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = stringResource(R.string.home_deck_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_deck_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(state.decks, key = { it.deck.id }) { summary ->
                    DeckCard(
                        summary = summary,
                        onOpen = { onOpenDeck(summary.deck.id) },
                        onRename = { renamingDeck = summary },
                        onDelete = { deletingDeck = summary },
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        TextInputDialog(
            title = stringResource(R.string.deck_create_title),
            label = stringResource(R.string.deck_create_label),
            placeholder = stringResource(R.string.deck_create_placeholder),
            confirmLabel = stringResource(R.string.action_add),
            onConfirm = { name ->
                onCreateDeck(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }

    renamingDeck?.let { summary ->
        TextInputDialog(
            title = stringResource(R.string.deck_rename_title),
            label = stringResource(R.string.deck_create_label),
            placeholder = stringResource(R.string.deck_create_placeholder),
            initialValue = summary.deck.name,
            confirmLabel = stringResource(R.string.action_save),
            onConfirm = { name ->
                onRenameDeck(summary.deck.id, name)
                renamingDeck = null
            },
            onDismiss = { renamingDeck = null },
        )
    }

    deletingDeck?.let { summary ->
        ConfirmDialog(
            title = stringResource(R.string.home_deck_delete_confirm_title),
            body =
                stringResource(
                    R.string.home_deck_delete_confirm_body,
                    summary.deck.name,
                    summary.wordCount,
                ),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                onDeleteDeck(summary.deck.id)
                deletingDeck = null
            },
            onDismiss = { deletingDeck = null },
        )
    }

    if (showProfileDialog) {
        LearnerProfileDialog(
            initialName = state.learnerName,
            currentPhoto = learnerPhoto,
            onSave = { name, pickedPhoto, removePhoto, crop ->
                onSaveLearnerProfile(name, pickedPhoto, removePhoto, crop)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false },
        )
    }
}

/** 홈 맨 위의 학습자 프로필 카드입니다. 탭하면 사진·이름을 고치는 다이얼로그를 엽니다. */
@Composable
private fun LearnerProfileCard(
    name: String,
    photo: ImageBitmap?,
    onClick: () -> Unit,
) {
    val isEmpty = name.isBlank()
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LearnerAvatar(
                photo = photo,
                size = 48.dp,
                contentDescription = stringResource(R.string.profile_photo_description),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                        if (isEmpty) {
                            stringResource(R.string.profile_set_up)
                        } else {
                            stringResource(R.string.profile_greeting, name)
                        },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        if (isEmpty) {
                            stringResource(R.string.profile_set_up_body)
                        } else {
                            stringResource(R.string.profile_edit_body)
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** 둥근 학습자 아바타입니다. 사진이 없으면 기본 사람 아이콘을 그립니다. */
@Composable
private fun LearnerAvatar(
    photo: ImageBitmap?,
    size: Dp,
    contentDescription: String?,
) {
    Box(
        modifier =
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (photo != null) {
            Image(
                bitmap = photo,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}

@Composable
private fun SummaryCard(
    totalWords: Int,
    memorizedWords: Int,
    progress: Float,
) {
    val percent = (progress * 100).toInt()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.home_summary_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(R.string.home_total_words, totalWords),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.home_progress_percent, percent),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.home_memorized_words, memorizedWords),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun DailyReviewCard(
    dueCount: Int,
    onStart: () -> Unit,
) {
    val hasDue = dueCount > 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = if (hasDue) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
            ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = if (hasDue) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.review_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text =
                            if (hasDue) {
                                stringResource(R.string.review_due_count, dueCount)
                            } else {
                                stringResource(R.string.review_empty)
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (hasDue) FontWeight.Bold else FontWeight.Normal,
                        color = if (hasDue) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (hasDue) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.review_start))
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.review_empty_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DeckCard(
    summary: DeckSummary,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.deck.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        stringResource(R.string.home_deck_word_count, summary.wordCount) +
                            " · " +
                            stringResource(R.string.home_deck_memorized_count, summary.memorizedCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (summary.wordCount > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { summary.progressFraction },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                    )
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_deck_menu_rename)) },
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_deck_menu_delete)) },
                        leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyCard(
    modifier: Modifier,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxHeight(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 퀴즈 답 입력 방식을 고르는 칩입니다. 선택은 SharedPreferences에 저장되어 다음 판에도 유지됩니다. */
@Composable
private fun QuizModeSelector(
    mode: QuizInputMode,
    onModeChange: (QuizInputMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.quiz_mode_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuizModeChip(
                label = stringResource(R.string.quiz_mode_multiple_choice),
                selected = mode == QuizInputMode.MultipleChoice,
                onClick = { onModeChange(QuizInputMode.MultipleChoice) },
            )
            QuizModeChip(
                label = stringResource(R.string.quiz_mode_spelling),
                selected = mode == QuizInputMode.Spelling,
                onClick = { onModeChange(QuizInputMode.Spelling) },
            )
        }
    }
}

@Composable
private fun RowScope.QuizModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier.weight(1f),
        leadingIcon =
            if (selected) {
                {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
    )
}

/** 홈·단어장 상세에서 오답 노트로 들어가는 카드입니다. */
@Composable
private fun WrongNotesEntryCard(
    activeCount: Int,
    onClick: () -> Unit,
) {
    val hasWrongAnswers = activeCount > 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors =
            CardDefaults.cardColors(
                containerColor = if (hasWrongAnswers) WrongContainer else MaterialTheme.colorScheme.surface,
            ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Assignment,
                contentDescription = null,
                tint = if (hasWrongAnswers) WrongRed else MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.wrong_notes_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        if (hasWrongAnswers) {
                            stringResource(R.string.wrong_notes_count, activeCount)
                        } else {
                            stringResource(R.string.wrong_notes_empty)
                        },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (hasWrongAnswers) FontWeight.Bold else FontWeight.Normal,
                    color = if (hasWrongAnswers) WrongRed else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!hasWrongAnswers) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.wrong_notes_entry_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- 단어장 상세

@Composable
private fun DeckDetailScreen(
    state: VocabookUiState,
    deckId: Long,
    onBack: () -> Unit,
    onRenameDeck: (Long, String) -> Unit,
    onDeleteDeck: (Long) -> Unit,
    onSaveWord: (Long, Long?, String, String, String, String) -> Unit,
    onDeleteWord: (Long) -> Unit,
    onToggleMemorized: (Word) -> Unit,
    onStartFlashcard: (Long?) -> Unit,
    onStartQuiz: (Long?) -> Unit,
    onQuizInputModeChange: (QuizInputMode) -> Unit,
    onOpenWrongNotes: (Long?) -> Unit,
    onImportCsv: (Long, String) -> Unit,
    onBuildCsv: suspend (Long?) -> String,
    onNotifyExported: () -> Unit,
    onNotifyExportFailed: () -> Unit,
    onNotifyImportFailed: () -> Unit,
) {
    val summary = state.summaryOf(deckId) ?: DeckSummary(
        deck = me.blog.korn123.vocabook.model.Deck(id = deckId, name = "", createdAt = 0L),
        wordCount = 0,
        memorizedCount = 0,
    )
    val words = state.wordsOf(deckId)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var menuExpanded by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editorWord by remember { mutableStateOf<Word?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletingWord by remember { mutableStateOf<Word?>(null) }
    var pendingCsv by remember { mutableStateOf<String?>(null) }

    val exportFileName =
        remember(summary.deck.name) {
            val safe = summary.deck.name.replace(Regex("[\\\\/:*?\"<>|]"), "_").ifBlank { "vocabook" }
            context.getString(R.string.csv_export_file_name, safe)
        }

    val createDocumentLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            val csv = pendingCsv
            pendingCsv = null
            if (uri == null) {
                return@rememberLauncherForActivityResult
            }
            if (csv == null) {
                onNotifyExportFailed()
                return@rememberLauncherForActivityResult
            }
            val ok =
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("no output stream")
                }.isSuccess
            if (ok) onNotifyExported() else onNotifyExportFailed()
        }

    val openDocumentLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) {
                return@rememberLauncherForActivityResult
            }
            scope.launch {
                val text =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                stream.readBytes().toString(Charsets.UTF_8)
                            }
                        }.getOrNull()
                    }
                if (text == null) onNotifyImportFailed() else onImportCsv(deckId, text)
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = summary.deck.name,
                subtitle =
                    stringResource(R.string.deck_detail_words, summary.wordCount) +
                        " · " +
                        stringResource(R.string.deck_detail_memorized, summary.memorizedCount),
                onBack = onBack,
            ) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.home_deck_menu_rename)) },
                            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                showRenameDialog = true
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.home_deck_menu_delete)) },
                            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                showDeleteDialog = true
                            },
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuizModeSelector(
                            mode = state.quizInputMode,
                            onModeChange = onQuizInputModeChange,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartFlashcard(deckId) },
                                modifier = Modifier.weight(1f),
                                enabled = words.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.home_flashcard),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = { onStartQuiz(deckId) },
                                modifier = Modifier.weight(1f),
                                enabled = words.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text =
                                        stringResource(
                                            if (state.quizInputMode == QuizInputMode.Spelling) {
                                                R.string.quiz_mode_spelling_card
                                            } else {
                                                R.string.home_quiz
                                            },
                                        ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                item {
                    WrongNotesEntryCard(
                        activeCount = state.wrongNotesFor(deckId).size,
                        onClick = { onOpenWrongNotes(deckId) },
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                openDocumentLauncher.launch(
                                    arrayOf(
                                        "text/csv",
                                        "text/comma-separated-values",
                                        "text/plain",
                                        "application/csv",
                                        "application/vnd.ms-excel",
                                        "application/octet-stream",
                                    ),
                                )
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.deck_detail_import_csv),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val csv = runCatching { onBuildCsv(deckId) }.getOrNull()
                                    if (csv == null) {
                                        onNotifyExportFailed()
                                    } else {
                                        pendingCsv = csv
                                        createDocumentLauncher.launch(exportFileName)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.deck_detail_export_csv),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (words.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = stringResource(R.string.deck_detail_empty_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.deck_detail_empty_body),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(words, key = { it.id }) { word ->
                        WordRow(
                            word = word,
                            reviewDueBefore = state.reviewDueBefore,
                            onEdit = {
                                editorWord = word
                                showEditor = true
                            },
                            onDelete = { deletingWord = word },
                            onToggleMemorized = { onToggleMemorized(word) },
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                editorWord = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.deck_detail_add_word))
        }
    }

    if (showEditor) {
        WordEditorDialog(
            word = editorWord,
            onSave = { term, meaning, example, memo ->
                onSaveWord(deckId, editorWord?.id, term, meaning, example, memo)
                showEditor = false
                editorWord = null
            },
            onDismiss = {
                showEditor = false
                editorWord = null
            },
        )
    }

    deletingWord?.let { word ->
        ConfirmDialog(
            title = stringResource(R.string.word_delete_confirm_title),
            body = stringResource(R.string.word_delete_confirm_body, word.term),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                onDeleteWord(word.id)
                deletingWord = null
            },
            onDismiss = { deletingWord = null },
        )
    }

    if (showRenameDialog) {
        TextInputDialog(
            title = stringResource(R.string.deck_rename_title),
            label = stringResource(R.string.deck_create_label),
            placeholder = stringResource(R.string.deck_create_placeholder),
            initialValue = summary.deck.name,
            confirmLabel = stringResource(R.string.action_save),
            onConfirm = { name ->
                onRenameDeck(deckId, name)
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false },
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.home_deck_delete_confirm_title),
            body =
                stringResource(
                    R.string.home_deck_delete_confirm_body,
                    summary.deck.name,
                    summary.wordCount,
                ),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                onDeleteDeck(deckId)
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun WordRow(
    word: Word,
    reviewDueBefore: Long,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleMemorized: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val reviewDays = ReviewScheduler.daysUntilReview(word.nextReviewAt, reviewDueBefore)
    val reviewLabel =
        if (reviewDays <= 0L) {
            stringResource(R.string.word_review_today)
        } else {
            stringResource(R.string.word_review_in_days, reviewDays)
        }
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = word.term,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    MemorizedBadge(isMemorized = word.isMemorized)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = word.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (word.example.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = word.example,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (word.memo.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = word.memo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (reviewDays <= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = reviewLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (reviewDays <= 0L) FontWeight.Bold else FontWeight.Normal,
                        color = if (reviewDays <= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onToggleMemorized) {
                    Icon(
                        imageVector = if (word.isMemorized) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = stringResource(R.string.word_memorized_toggle),
                        tint =
                            if (word.isMemorized) {
                                CorrectGreen
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.action_more))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.word_menu_edit)) },
                            leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.word_menu_delete)) },
                            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemorizedBadge(isMemorized: Boolean) {
    val container = if (isMemorized) CorrectContainer else MaterialTheme.colorScheme.secondaryContainer
    val content = if (isMemorized) CorrectGreen else MaterialTheme.colorScheme.onSecondaryContainer
    Box(
        modifier =
            Modifier
                .background(container, RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text =
                stringResource(
                    if (isMemorized) R.string.word_memorized_badge else R.string.word_not_memorized_badge,
                ),
            style = MaterialTheme.typography.labelSmall,
            color = content,
            fontWeight = FontWeight.Bold,
        )
    }
}

// ------------------------------------------------------------------ 플래시카드

@Composable
private fun FlashcardScreen(
    session: FlashcardSession,
    onBack: () -> Unit,
    onFlip: () -> Unit,
    onMark: (Boolean) -> Unit,
    title: String? = null,
) {
    val context = LocalContext.current
    val engineHolder = remember { mutableStateOf<TextToSpeech?>(null) }
    var engineReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val engine =
            TextToSpeech(context.applicationContext) { status ->
                engineReady = status == TextToSpeech.SUCCESS
                if (engineReady) {
                    engineHolder.value?.language = Locale.US
                }
            }
        engineHolder.value = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            engineHolder.value = null
        }
    }

    val speak: (String) -> Unit = { text ->
        val engine = engineHolder.value
        if (engine != null && engineReady) {
            engine.language = Locale.US
            engine.setSpeechRate(0.9f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vocabook-term")
        } else {
            Toast.makeText(context, context.getString(R.string.tts_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    val word = session.current
    val rotation by animateFloatAsState(
        targetValue = if (session.showBack) 180f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "flashcard-flip",
    )
    val density = LocalDensity.current.density

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = title ?: session.deckName ?: stringResource(R.string.flashcard_scope_all),
            subtitle = stringResource(R.string.flashcard_progress, session.index + 1, session.words.size),
            onBack = onBack,
        )
        LinearProgressIndicator(
            progress = { (session.index + 1).toFloat() / session.words.size },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(6.dp),
            color = MaterialTheme.colorScheme.primary,
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        },
                onClick = onFlip,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    if (rotation <= 90f) {
                        FlashcardFront(
                            word = word,
                            onSpeak = { speak(word.term) },
                            hint = stringResource(R.string.flashcard_hint_show),
                        )
                    } else {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { rotationY = 180f },
                        ) {
                            FlashcardBack(word = word)
                        }
                    }
                }
            }

            Text(
                text = stringResource(if (session.showBack) R.string.flashcard_hint_hide else R.string.flashcard_hint_show),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { onMark(false) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.flashcard_need_review),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = { onMark(true) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CorrectGreen, contentColor = Color.White),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.flashcard_memorized),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * 플래시카드 한 판을 마친 뒤의 완료 화면입니다.
 * 학습자 이름을 등록해 두었으면 이름을 부르며 몇 장을 봤는지 알려 줍니다.
 */
@Composable
private fun FlashcardResultScreen(
    session: FlashcardSession,
    learnerName: String,
    learnerPhoto: ImageBitmap?,
    onReviewAgain: () -> Unit,
    onGoHome: () -> Unit,
) {
    val name = learnerName.trim()
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (learnerPhoto != null) {
            LearnerAvatar(photo = learnerPhoto, size = 44.dp, contentDescription = null)
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text =
                if (name.isEmpty()) {
                    stringResource(R.string.flashcard_result_title)
                } else {
                    stringResource(R.string.flashcard_result_title_named, name)
                },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Filled.Style,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.flashcard_result_body, session.words.size),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (session.newlyMemorizedCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.flashcard_result_memorized, session.newlyMemorizedCount),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text =
                        if (name.isEmpty()) {
                            stringResource(R.string.flashcard_result_praise)
                        } else {
                            stringResource(R.string.flashcard_result_praise_named, name)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        if (!session.reviewMode) {
            Button(
                onClick = onReviewAgain,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.flashcard_result_again))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        OutlinedButton(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.action_home))
        }
    }
}

@Composable
private fun FlashcardFront(
    word: Word,
    onSpeak: () -> Unit,
    hint: String,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = word.term,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        FilledTonalButton(onClick = onSpeak) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = stringResource(R.string.flashcard_pronounce))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.flashcard_pronounce))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FlashcardBack(word: Word) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = word.term,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = word.meaning,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        if (word.example.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.label_example),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = word.example,
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
            )
        }
        if (word.memo.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.label_memo),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = word.memo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ---------------------------------------------------------------------- 퀴즈

@Composable
private fun QuizScreen(
    state: VocabookUiState,
    quiz: QuizState,
    learnerName: String,
    learnerPhoto: ImageBitmap?,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onOpenDeck: (Long) -> Unit,
    onSelectChoice: (Int) -> Unit,
    onSubmitSpelling: (String) -> Unit,
    onUseHint: () -> Unit,
    onAdvance: () -> Unit,
    onRetry: () -> Unit,
    onStartQuiz: (Long?) -> Unit,
) {
    val deckId = (state.screen as? Screen.Quiz)?.deckId
    when (quiz) {
        is QuizState.InProgress ->
            QuizPlayScreen(
                session = quiz.session,
                onBack = onBack,
                onSelectChoice = onSelectChoice,
                onSubmitSpelling = onSubmitSpelling,
                onUseHint = onUseHint,
                onAdvance = onAdvance,
            )
        is QuizState.Finished ->
            QuizResultScreen(
                session = quiz.session,
                learnerName = learnerName,
                learnerPhoto = learnerPhoto,
                onRetry = onRetry,
                onGoHome = onGoHome,
            )
        is QuizState.NotEnoughWords ->
            QuizNotEnoughScreen(
                available = quiz.available,
                inputMode = quiz.inputMode,
                onBack = onBack,
                onGoHome = onGoHome,
                onAddWords = {
                    if (deckId != null) {
                        onOpenDeck(deckId)
                    } else {
                        onGoHome()
                    }
                },
            )
        QuizState.Idle -> {
            LaunchedEffect(deckId) { onStartQuiz(deckId) }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.home_loading),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QuizPlayScreen(
    session: QuizSession,
    onBack: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onAdvance: () -> Unit,
    title: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    onSubmitSpelling: (String) -> Unit = {},
    onUseHint: () -> Unit = {},
) {
    val question = session.current
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = title ?: session.deckName ?: stringResource(R.string.flashcard_scope_all),
            subtitle = stringResource(R.string.quiz_progress, session.index + 1, session.total),
            onBack = onBack,
        )
        LinearProgressIndicator(
            progress = { (session.index + 1).toFloat() / session.total },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(6.dp),
            color = accentColor,
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (session.inputMode) {
                QuizInputMode.MultipleChoice -> {
                    QuizPromptCard(
                        prompt = stringResource(R.string.quiz_prompt),
                        main = question.term,
                    )
                    MultipleChoiceChoices(
                        session = session,
                        question = question,
                        onSelectChoice = onSelectChoice,
                    )
                }

                QuizInputMode.Spelling ->
                    SpellingAnswerSection(
                        session = session,
                        question = question,
                        onSubmit = onSubmitSpelling,
                        onUseHint = onUseHint,
                    )
            }

            QuizFeedback(
                session = session,
                question = question,
                onAdvance = onAdvance,
            )
        }
    }
}

/** 퀴즈 문제 카드입니다. 4지선다는 영단어를, 스펠링은 뜻과 가려 둔 예문을 보여 줍니다. */
@Composable
private fun QuizPromptCard(
    prompt: String,
    main: String,
    example: String = "",
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = prompt,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = main,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (example.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.spelling_example, example),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MultipleChoiceChoices(
    session: QuizSession,
    question: QuizQuestion,
    onSelectChoice: (Int) -> Unit,
) {
    question.choices.forEachIndexed { index, choice ->
        val isCorrectChoice = index == question.correctIndex
        val isSelected = index == session.selectedIndex
        val containerColor =
            when {
                !session.isAnswered -> MaterialTheme.colorScheme.surface
                isCorrectChoice -> CorrectContainer
                isSelected -> WrongContainer
                else -> MaterialTheme.colorScheme.surface
            }
        val borderColor =
            when {
                !session.isAnswered -> MaterialTheme.colorScheme.outlineVariant
                isCorrectChoice -> CorrectGreen
                isSelected -> WrongRed
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = { if (!session.isAnswered) onSelectChoice(index) },
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, borderColor),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = choice,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                if (session.isAnswered && isCorrectChoice) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = CorrectGreen)
                } else if (session.isAnswered && isSelected) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = WrongRed)
                }
            }
        }
    }
}

/**
 * 스펠링 답 입력 영역입니다. 뜻을 보고 철자를 입력해 `ImeAction.Done`이나 `제출` 버튼으로 냅니다.
 * 힌트를 보면 그 문제는 점수에 들어가지 않는다는 안내를 함께 보여 줍니다.
 */
@Composable
private fun SpellingAnswerSection(
    session: QuizSession,
    question: QuizQuestion,
    onSubmit: (String) -> Unit,
    onUseHint: () -> Unit,
) {
    var typed by remember(session.index) { mutableStateOf("") }
    val answered = session.isAnswered
    val shownText = session.typedAnswer ?: typed
    val canSubmit = !answered && typed.isNotBlank()

    QuizPromptCard(
        prompt = stringResource(R.string.spelling_prompt),
        main = question.meaning,
        example = question.example,
    )

    OutlinedTextField(
        value = shownText,
        onValueChange = { value -> if (!answered) typed = value },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.spelling_input_label)) },
        placeholder = { Text(stringResource(R.string.spelling_input_placeholder)) },
        singleLine = true,
        enabled = !answered,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit(typed) }),
    )

    if (session.hinted) {
        SpellingHintCard(term = question.term, showPolicy = !answered)
    } else if (!answered) {
        OutlinedButton(
            onClick = onUseHint,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.spelling_hint_show))
        }
        Text(
            text = stringResource(R.string.spelling_hint_policy),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (!answered) {
        Button(
            onClick = { if (canSubmit) onSubmit(typed) },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.spelling_submit))
        }
    }
}

/** 첫 글자와 글자 수만 보여 주는 힌트 카드입니다. */
@Composable
private fun SpellingHintCard(
    term: String,
    showPolicy: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.spelling_hint_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = SpellingRules.hint(term),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace,
            )
            if (showPolicy) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.spelling_hint_policy),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 제출한 답의 정답/오답/힌트 미인정 피드백과 다음 문제 버튼입니다. */
@Composable
private fun QuizFeedback(
    session: QuizSession,
    question: QuizQuestion,
    onAdvance: () -> Unit,
) {
    val outcome = QuizEngine.outcome(session, question) ?: return
    val containerColor =
        when (outcome) {
            QuizAnswerOutcome.Correct -> CorrectContainer
            QuizAnswerOutcome.HintedCorrect -> MaterialTheme.colorScheme.tertiaryContainer
            QuizAnswerOutcome.Wrong -> WrongContainer
        }
    val contentColor =
        when (outcome) {
            QuizAnswerOutcome.Correct -> CorrectGreen
            QuizAnswerOutcome.HintedCorrect -> MaterialTheme.colorScheme.onTertiaryContainer
            QuizAnswerOutcome.Wrong -> WrongRed
        }
    val message =
        when (outcome) {
            QuizAnswerOutcome.Correct -> stringResource(R.string.quiz_correct)
            QuizAnswerOutcome.HintedCorrect -> stringResource(R.string.quiz_hinted_correct)
            QuizAnswerOutcome.Wrong ->
                stringResource(
                    R.string.quiz_wrong,
                    if (session.inputMode == QuizInputMode.Spelling) {
                        question.term
                    } else {
                        question.choices.getOrElse(question.correctIndex) { "" }
                    },
                )
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(16.dp),
        )
    }

    Button(
        onClick = onAdvance,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (outcome == QuizAnswerOutcome.Correct) CorrectGreen else MaterialTheme.colorScheme.primary,
                contentColor = if (outcome == QuizAnswerOutcome.Correct) Color.White else MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        Text(
            stringResource(
                if (session.isLast) R.string.quiz_see_result else R.string.quiz_next,
            ),
        )
        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun QuizResultScreen(
    session: QuizSession,
    learnerName: String,
    learnerPhoto: ImageBitmap?,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
) {
    val name = learnerName.trim()
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (learnerPhoto != null) {
            LearnerAvatar(photo = learnerPhoto, size = 44.dp, contentDescription = null)
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text =
                if (name.isEmpty()) {
                    stringResource(R.string.quiz_result_title)
                } else {
                    stringResource(R.string.quiz_result_title_named, name)
                },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.quiz_result_score, session.correctCount, session.total),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.quiz_result_accuracy, session.accuracyPercent),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text =
                        when {
                            session.correctCount == session.total && name.isNotEmpty() ->
                                stringResource(R.string.quiz_result_perfect_named, name)
                            session.correctCount == session.total -> stringResource(R.string.quiz_result_perfect)
                            session.correctCount + session.hintedCount == session.total && name.isNotEmpty() ->
                                stringResource(R.string.quiz_result_hinted_only_named, name)
                            session.correctCount + session.hintedCount == session.total ->
                                stringResource(R.string.quiz_result_hinted_only)
                            name.isNotEmpty() -> stringResource(R.string.quiz_result_good_named, name)
                            else -> stringResource(R.string.quiz_result_good)
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        if (session.hintedCount > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.quiz_result_hint_note, session.hintedCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (session.correctCount < session.total) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.quiz_result_retry_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.quiz_retry))
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.action_home))
        }
    }
}

@Composable
private fun QuizNotEnoughScreen(
    available: Int,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onAddWords: () -> Unit,
    inputMode: QuizInputMode = QuizInputMode.MultipleChoice,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.quiz_title),
            onBack = onBack,
        )
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.Quiz,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.quiz_not_enough_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text =
                    stringResource(
                        if (inputMode == QuizInputMode.Spelling) {
                            R.string.quiz_not_enough_body_spelling
                        } else {
                            R.string.quiz_not_enough_body
                        },
                        available,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onAddWords,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.quiz_add_words))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onGoHome,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text(stringResource(R.string.action_home))
            }
        }
    }
}

// ------------------------------------------------------------------ 오답 노트

/** 기기(앱) 언어의 날짜 형식(`date_pattern`)으로 오답 날짜를 보여 줍니다. */
@Composable
private fun formatWrongDate(epochMillis: Long): String {
    val pattern = stringResource(R.string.date_pattern)
    val locale = currentLocale()
    val formatter = remember(pattern, locale) { DateTimeFormatter.ofPattern(pattern, locale) }
    return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)
}

/** 화면에 적용 중인 로캘입니다(Android 13+ 앱별 언어 설정 포함). */
@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

@Composable
private fun WrongNotesScreen(
    state: VocabookUiState,
    deckId: Long?,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onStartReview: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onAdvance: () -> Unit,
    onRelease: (Long) -> Unit,
    onClearAll: () -> Unit,
) {
    when (val review = state.wrongReview) {
        WrongReviewState.Idle ->
            WrongNotesList(
                notes = state.wrongNotesFor(deckId),
                deckName = deckId?.let { state.summaryOf(it)?.deck?.name },
                onBack = onBack,
                onStartReview = onStartReview,
                onRelease = onRelease,
                onClearAll = onClearAll,
            )

        is WrongReviewState.InProgress ->
            QuizPlayScreen(
                session = review.session,
                onBack = onBack,
                onSelectChoice = onSelectChoice,
                onAdvance = onAdvance,
                title = stringResource(R.string.wrong_review_title),
                accentColor = MaterialTheme.colorScheme.primary,
            )

        is WrongReviewState.Finished ->
            WrongReviewResultScreen(
                session = review.session,
                activeCount = state.wrongNotesFor(deckId).size,
                onBackToNotes = onBack,
                onRetry = onStartReview,
                onGoHome = onGoHome,
            )

        is WrongReviewState.NotEnoughWords ->
            WrongReviewNotEnoughScreen(
                available = review.available,
                onBackToNotes = onBack,
            )
    }
}

@Composable
private fun WrongNotesList(
    notes: List<WrongNote>,
    deckName: String?,
    onBack: () -> Unit,
    onStartReview: () -> Unit,
    onRelease: (Long) -> Unit,
    onClearAll: () -> Unit,
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.wrong_notes_title),
            subtitle = deckName ?: stringResource(R.string.wrong_notes_scope_all),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text =
                            if (notes.isEmpty()) {
                                stringResource(R.string.wrong_notes_empty)
                            } else {
                                stringResource(R.string.wrong_notes_count, notes.size)
                            },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (notes.isNotEmpty()) {
                        TextButton(onClick = { showClearDialog = true }) {
                            Text(
                                text = stringResource(R.string.wrong_notes_clear_all),
                                color = WrongRed,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (notes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = stringResource(R.string.wrong_notes_empty),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.wrong_notes_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.wrong_review_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                item {
                    Button(
                        onClick = onStartReview,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.wrong_review_start_count, notes.size))
                    }
                }
                items(notes, key = { it.word.id }) { note ->
                    WrongNoteRow(note = note, onRelease = { onRelease(note.word.id) })
                }
            }
        }
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = stringResource(R.string.wrong_notes_clear_confirm_title),
            body =
                if (deckName == null) {
                    stringResource(R.string.wrong_notes_clear_confirm_body_all, notes.size)
                } else {
                    stringResource(R.string.wrong_notes_clear_confirm_body_deck, deckName, notes.size)
                },
            confirmLabel = stringResource(R.string.wrong_notes_clear_all),
            onConfirm = {
                showClearDialog = false
                onClearAll()
            },
            onDismiss = { showClearDialog = false },
        )
    }
}

@Composable
private fun WrongNoteRow(
    note: WrongNote,
    onRelease: () -> Unit,
) {
    val answer = note.wrongAnswer
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.word.term,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = note.word.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onRelease,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = CorrectGreen)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.wrong_notes_release),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .background(WrongContainer, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.wrong_notes_badge_count, answer.wrongCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = WrongRed,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.wrong_notes_last_at, formatWrongDate(answer.lastWrongAt)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text =
                    if (answer.lastWrongAnswer.isBlank()) {
                        stringResource(R.string.wrong_notes_last_choice_flashcard)
                    } else {
                        stringResource(R.string.wrong_notes_last_choice, answer.lastWrongAnswer)
                    },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WrongReviewResultScreen(
    session: QuizSession,
    activeCount: Int,
    onBackToNotes: () -> Unit,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.wrong_review_result_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(24.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.quiz_result_score, session.correctCount, session.total),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.quiz_result_accuracy, session.accuracyPercent),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text =
                        stringResource(
                            if (session.correctCount == session.total) {
                                R.string.wrong_review_result_perfect
                            } else {
                                R.string.wrong_review_result_good
                            },
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.wrong_review_result_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBackToNotes,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.wrong_review_back))
        }
        if (activeCount > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.wrong_review_retry))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.action_home))
        }
    }
}

@Composable
private fun WrongReviewNotEnoughScreen(
    available: Int,
    onBackToNotes: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.Quiz,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.wrong_review_not_enough_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.wrong_review_not_enough_body, available),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onBackToNotes,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(stringResource(R.string.wrong_review_back))
        }
    }
}

// ---------------------------------------------------------------- 학습 통계

@Composable
private fun StatsScreen(
    state: VocabookUiState,
    onBack: () -> Unit,
    onRangeChange: (Int) -> Unit,
) {
    val stats = state.stats
    val deckRows = state.decks.filter { it.wordCount > 0 }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.stats_title),
            subtitle = stringResource(R.string.stats_subtitle),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyStats.RANGE_OPTIONS.forEach { days ->
                        StatsRangeChip(
                            label = statsRangeLabel(days),
                            selected = stats.rangeDays == days,
                            onClick = { onRangeChange(days) },
                        )
                    }
                }
            }

            if (!stats.hasStudyData) {
                item { StatsEmptyCard() }
            } else {
                item { StatsChartCard(days = stats.days, rangeDays = stats.rangeDays) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            label = stringResource(R.string.stats_overall_accuracy),
                            value = stringResource(R.string.stats_percent, stats.overallAccuracyPercent),
                            caption = stringResource(R.string.stats_accuracy_caption, stats.overallCorrect, stats.overallAnswered),
                        )
                        StatTile(
                            label = stringResource(R.string.stats_recent_accuracy),
                            value = stringResource(R.string.stats_percent, stats.recentAccuracyPercent),
                            caption = stringResource(R.string.stats_accuracy_caption, stats.recentCorrect, stats.recentAnswered),
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            label = stringResource(R.string.stats_streak),
                            value = stringResource(R.string.stats_days_value, stats.streakDays),
                            caption = stringResource(R.string.stats_streak_caption),
                        )
                        StatTile(
                            label = stringResource(R.string.stats_total_days),
                            value = stringResource(R.string.stats_days_value, stats.totalStudyDays),
                            caption = stringResource(R.string.stats_total_days_caption),
                        )
                    }
                }
            }

            if (deckRows.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.stats_deck_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                items(deckRows, key = { it.deck.id }) { summary -> DeckMasteryRow(summary) }
            }
        }
    }
}

@Composable
private fun statsRangeLabel(days: Int): String =
    stringResource(
        if (days == StudyStats.RANGE_WEEK_DAYS) R.string.stats_range_week else R.string.stats_range_month,
    )

@Composable
private fun RowScope.StatsRangeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier.weight(1f),
        leadingIcon =
            if (selected) {
                {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
    )
}

/** 일별 학습량 막대 그래프입니다. 외부 차트 라이브러리 없이 Compose `Canvas`로 그립니다. */
@Composable
private fun StatsChartCard(
    days: List<StudyLog>,
    rangeDays: Int,
) {
    val barColor = MaterialTheme.colorScheme.primary
    val emptyBarColor = MaterialTheme.colorScheme.surfaceVariant
    val maxAmount = days.maxOfOrNull { it.studyAmount } ?: 0
    val locale = currentLocale()
    val weekDayFormatter = remember(locale) { DateTimeFormatter.ofPattern("E", locale) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.stats_chart_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text =
                        if (maxAmount > 0) {
                            stringResource(R.string.stats_chart_max, maxAmount)
                        } else {
                            stringResource(R.string.stats_chart_none)
                        },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.stats_chart_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(160.dp),
            ) {
                if (days.isEmpty()) {
                    return@Canvas
                }
                val slot = size.width / days.size
                val barWidth = (slot * 0.6f).coerceAtLeast(2.dp.toPx())
                val baseline = 2.dp.toPx()
                val chartHeight = (size.height - baseline).coerceAtLeast(1f)
                val scale = if (maxAmount > 0) maxAmount.toFloat() else 1f
                days.forEachIndexed { index, day ->
                    val ratio = day.studyAmount / scale
                    val height =
                        if (day.studyAmount > 0) {
                            (chartHeight * ratio).coerceAtLeast(6.dp.toPx())
                        } else {
                            baseline
                        }
                    val left = slot * index + (slot - barWidth) / 2f
                    drawRoundRect(
                        color = if (day.studyAmount > 0) barColor else emptyBarColor,
                        topLeft = Offset(left, chartHeight - height),
                        size = Size(barWidth, height),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                days.forEachIndexed { index, day ->
                    val isToday = index == days.lastIndex
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = statsDayLabel(day, rangeDays, isToday, weekDayFormatter),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** 7일 구간은 요일(월·화…), 30일 구간은 5일 간격과 오늘의 날짜를 보여 줍니다. 요일은 화면 로캘을 따릅니다. */
private fun statsDayLabel(
    day: StudyLog,
    rangeDays: Int,
    isToday: Boolean,
    weekDayFormatter: DateTimeFormatter,
): String =
    if (rangeDays <= StudyStats.RANGE_WEEK_DAYS) {
        day.date.format(weekDayFormatter)
    } else if (isToday || day.date.dayOfMonth % 5 == 0) {
        day.date.dayOfMonth.toString()
    } else {
        ""
    }

@Composable
private fun RowScope.StatTile(
    label: String,
    value: String,
    caption: String,
) {
    Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DeckMasteryRow(summary: DeckSummary) {
    val percent = (summary.progressFraction * 100).toInt()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = summary.deck.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.stats_percent, percent),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { summary.progressFraction },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.stats_deck_progress, summary.memorizedCount, summary.wordCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatsEmptyCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.stats_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.stats_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

/** 홈에서 학습 통계 대시보드로 들어가는 카드입니다. */
@Composable
private fun StatsEntryCard(
    stats: StudySummary,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.BarChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.stats_entry_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text =
                        if (stats.hasStudyData) {
                            stringResource(
                                R.string.stats_entry_summary,
                                stats.streakDays,
                                stats.overallAccuracyPercent,
                            )
                        } else {
                            stringResource(R.string.stats_entry_body)
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// -------------------------------------------------------------------- 다이얼로그

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextInputDialog(
    title: String,
    label: String,
    placeholder: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initialValue: String = "",
) {
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank(),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/** 다이얼로그 미리보기 사진의 한 변 길이(px)입니다. 아바타(80dp)보다 조금 크게 잡습니다. */
private const val PREVIEW_MAX_SIZE = 256

/** 자르기 화면의 정사각형 뷰포트 한 변의 최대값입니다. 세로가 짧은 화면에서는 이보다 줄어듭니다. */
private val CROP_VIEWPORT_SIZE = 264.dp

/**
 * 학습자 프로필(사진·이름)을 고치는 다이얼로그입니다.
 *
 * 사진을 고르면 자르기 화면이 열려 위치·확대를 맞출 수 있고, 자른 결과를 둥근 미리보기로 보여 줍니다.
 * 저장을 눌러야 실제로 저장됩니다.
 */
@Composable
private fun LearnerProfileDialog(
    initialName: String,
    currentPhoto: ImageBitmap?,
    onSave: (String, Uri?, Boolean, PhotoCropTransform) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initialName) }
    var pickedPhoto by remember { mutableStateOf<Uri?>(null) }
    var photoRemoved by remember { mutableStateOf(false) }
    var crop by remember { mutableStateOf(PhotoCropTransform()) }
    var cropSource by remember { mutableStateOf<Bitmap?>(null) }
    var croppedPreview by remember { mutableStateOf<ImageBitmap?>(null) }
    var showCropDialog by remember { mutableStateOf(false) }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                pickedPhoto = uri
                photoRemoved = false
                crop = PhotoCropTransform()
            }
        }

    LaunchedEffect(pickedPhoto) {
        // 고른 사진은 사진 권한 없이 읽는 SAF Uri라 여기서 바로 읽습니다. 저장할 때도 같은 회전 규칙을 씁니다.
        croppedPreview = null
        cropSource = null
        val uri = pickedPhoto ?: return@LaunchedEffect
        val source =
            withContext(Dispatchers.IO) {
                decodeLearnerPhotoPreview(context, uri, LearnerPhotoCrop.SOURCE_MAX_SIZE)
            }
        cropSource = source
        // 사진을 읽었으면 곧바로 자르기 화면을 열어 위치를 맞추게 합니다.
        if (source != null) showCropDialog = true
    }

    LaunchedEffect(cropSource, crop) {
        val source = cropSource ?: return@LaunchedEffect
        croppedPreview =
            withContext(Dispatchers.Default) {
                runCatching {
                    LearnerPhotoCrop.cropSquareBitmap(source, crop, PREVIEW_MAX_SIZE).asImageBitmap()
                }.getOrNull()
            }
    }

    val shownPhoto =
        when {
            pickedPhoto != null -> croppedPreview
            photoRemoved -> null
            else -> currentPhoto
        }
    val canAdjustPhoto = pickedPhoto != null && cropSource != null
    val canRemovePhoto =
        when {
            pickedPhoto != null -> true
            photoRemoved -> false
            else -> currentPhoto != null
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 사진을 읽는 동안(자르기 화면이 열리기 전) 아무것도 안 바뀐 것처럼 보이지 않게 표시합니다.
                if (pickedPhoto != null && cropSource == null) {
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                        )
                    }
                } else {
                    LearnerAvatar(
                        photo = shownPhoto,
                        size = 80.dp,
                        contentDescription = stringResource(R.string.profile_photo_description),
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (shownPhoto == null) R.string.profile_photo_choose else R.string.profile_photo_change,
                                ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (canAdjustPhoto) {
                        OutlinedButton(
                            onClick = { showCropDialog = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.profile_photo_adjust),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (canRemovePhoto) {
                        TextButton(
                            onClick = {
                                pickedPhoto = null
                                photoRemoved = true
                            },
                        ) {
                            Text(
                                text = stringResource(R.string.profile_photo_remove),
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.profile_name_label)) },
                    placeholder = { Text(stringResource(R.string.profile_name_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.profile_dialog_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, pickedPhoto, photoRemoved, crop) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )

    val source = cropSource
    if (showCropDialog && source != null) {
        LearnerPhotoCropDialog(
            source = source,
            initialCrop = crop,
            onCancel = { showCropDialog = false },
            onApply = { applied ->
                crop = applied
                showCropDialog = false
            },
        )
    }
}

/**
 * 사진을 옮기고 확대해 원형 아바타에 넣을 부분을 고르는 다이얼로그입니다.
 *
 * 흰 원 안이 실제 아바타에 들어가는 부분이고, 정사각형 네 모서리의 어두운 부분은 원형으로 잘려 나갑니다.
 */
@Composable
private fun LearnerPhotoCropDialog(
    source: Bitmap,
    initialCrop: PhotoCropTransform,
    onCancel: () -> Unit,
    onApply: (PhotoCropTransform) -> Unit,
) {
    var crop by remember(source) { mutableStateOf(initialCrop) }
    // 가로 모드처럼 세로가 짧은 화면에서도 다이얼로그가 잘리지 않게 뷰포트를 화면 높이에 맞춥니다.
    val configuration = LocalConfiguration.current
    val viewportSize = min(CROP_VIEWPORT_SIZE.value, configuration.screenHeightDp * 0.5f).dp
    Dialog(
        onDismissRequest = onCancel,
        // 뷰포트 크기를 그대로 쓰려고 플랫폼 기본 폭 제한을 끄고 직접 가운데에 놓습니다.
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.profile_crop_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    LearnerPhotoCropViewport(
                        source = source,
                        crop = crop,
                        onCropChange = { crop = it },
                        modifier = Modifier.size(viewportSize),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.profile_crop_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = { crop = PhotoCropTransform() },
                            enabled = crop != PhotoCropTransform(),
                        ) {
                            Text(stringResource(R.string.action_reset))
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
                        TextButton(onClick = { onApply(crop) }) { Text(stringResource(R.string.action_apply)) }
                    }
                }
            }
        }
    }
}

/**
 * 정사각형 자르기 뷰포트입니다. 사진을 옮기고 확대한 모습을 그대로 그리고, 원 밖을 어둡게 가려 아바타 모양을 보여 줍니다.
 */
@Composable
private fun LearnerPhotoCropViewport(
    source: Bitmap,
    crop: PhotoCropTransform,
    onCropChange: (PhotoCropTransform) -> Unit,
    modifier: Modifier = Modifier,
) {
    val image = remember(source) { source.asImageBitmap() }
    val sourceWidth = source.width
    val sourceHeight = source.height
    // 제스처는 오래 살아 있는 클로저에서 실행되므로 최신 상태를 상태로 감싸 읽습니다(pointerInput을 다시 만들지 않도록).
    val latestCrop by rememberUpdatedState(crop)
    val latestOnCropChange by rememberUpdatedState(onCropChange)

    Canvas(
        modifier =
            modifier
                .background(Color.Black)
                .pointerInput(sourceWidth, sourceHeight) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        latestOnCropChange(
                            LearnerPhotoCrop.applyGesture(
                                current = latestCrop,
                                sourceWidth = sourceWidth,
                                sourceHeight = sourceHeight,
                                viewportPx = size.width.toFloat(),
                                zoomChange = zoom,
                                panX = pan.x,
                                panY = pan.y,
                                focusX = centroid.x - size.width / 2f,
                                focusY = centroid.y - size.height / 2f,
                            ),
                        )
                    }
                },
    ) {
        val viewport = min(size.width, size.height)
        val baseScale = viewport / min(sourceWidth, sourceHeight)
        val displayScale = baseScale * LearnerPhotoCrop.clampZoom(crop.zoom)
        val displayWidth = sourceWidth * displayScale
        val displayHeight = sourceHeight * displayScale
        val centerX = size.width / 2f + LearnerPhotoCrop.clampOffset(crop.offsetX) * (displayWidth - viewport) / 2f
        val centerY = size.height / 2f + LearnerPhotoCrop.clampOffset(crop.offsetY) * (displayHeight - viewport) / 2f
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sourceWidth, sourceHeight),
            dstOffset =
                IntOffset(
                    (centerX - displayWidth / 2f).roundToInt(),
                    (centerY - displayHeight / 2f).roundToInt(),
                ),
            dstSize =
                IntSize(
                    displayWidth.roundToInt().coerceAtLeast(1),
                    displayHeight.roundToInt().coerceAtLeast(1),
                ),
            filterQuality = FilterQuality.Medium,
        )
        // 원 밖(정사각형 모서리)은 원형 아바타에서 잘려 나가므로 어둡게 표시합니다.
        val circleCenter = Offset(size.width / 2f, size.height / 2f)
        val circleRadius = viewport / 2f
        val scrim =
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, Size(size.width, size.height)))
                addOval(Rect(center = circleCenter, radius = circleRadius))
            }
        drawPath(path = scrim, color = Color.Black.copy(alpha = 0.56f))
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color = Color.White,
            radius = circleRadius - strokeWidth / 2f,
            center = circleCenter,
            style = Stroke(width = strokeWidth),
        )
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun WordEditorDialog(
    word: Word?,
    onSave: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    // 새 단어를 추가할 때만, 팝업이 처음 열릴 때 클립보드를 한 번 읽습니다(수정 중인 값은 건드리지 않음).
    val clipboardDraft =
        remember(word) {
            if (word == null) ClipboardWordParser.parse(readClipboardText(context)) else null
        }
    var term by remember { mutableStateOf(clipboardDraft?.term ?: word?.term.orEmpty()) }
    var meaning by remember { mutableStateOf(clipboardDraft?.meaning ?: word?.meaning.orEmpty()) }
    var example by remember { mutableStateOf(clipboardDraft?.example ?: word?.example.orEmpty()) }
    var memo by remember { mutableStateOf(clipboardDraft?.memo ?: word?.memo.orEmpty()) }
    val isValid = term.isNotBlank() && meaning.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (word == null) R.string.word_editor_add_title else R.string.word_editor_edit_title,
                ),
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (clipboardDraft != null) {
                    Text(
                        text = stringResource(R.string.word_editor_clipboard_filled),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    label = { Text(stringResource(R.string.word_editor_term)) },
                    placeholder = { Text(stringResource(R.string.word_editor_term_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text(stringResource(R.string.word_editor_meaning)) },
                    placeholder = { Text(stringResource(R.string.word_editor_meaning_placeholder)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text(stringResource(R.string.word_editor_example)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = memo,
                    onValueChange = { memo = it },
                    label = { Text(stringResource(R.string.word_editor_memo)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!isValid && (term.isNotEmpty() || meaning.isNotEmpty())) {
                    Text(
                        text = stringResource(R.string.word_editor_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(term, meaning, example, memo) },
                enabled = isValid,
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/**
 * 새 단어 팝업이 처음 열릴 때 한 번 읽는 클립보드 텍스트입니다.
 *
 * Android 12+에서는 앱이 화면에 떠 있을 때만 클립보드를 읽을 수 있어, 팝업이 그려지는 이 시점에 읽습니다.
 * 클립보드가 비어 있거나 텍스트가 없으면 `null`입니다.
 */
private fun readClipboardText(context: Context): String? {
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboardManager.primaryClip ?: return null
    if (clip.itemCount == 0) {
        return null
    }
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
