package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.TtsHelper
import com.example.core.observeConnectivity
import com.example.data.ExamType
import com.example.data.TextbookBook
import com.example.data.TextbookChapter
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.BookDetailScreen
import com.example.ui.screens.BooksListScreen
import com.example.ui.screens.ChapterStudyScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.ReportsAndRolesScreen
import com.example.ui.screens.ToolsHubScreen

private data class NavDest(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_DESTINATIONS = listOf(
    NavDest("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDest("books", "Books", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NavDest("ai", "AI Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDest("practice", "Practice", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    NavDest("tools", "Tools", Icons.Filled.Schedule, Icons.Outlined.Schedule),
    NavDest("more", "More", Icons.Filled.BarChart, Icons.Outlined.BarChart)
)

@Composable
fun StudyMasterApp(
    viewModel: StudyMasterViewModel,
    isDark: Boolean,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val ttsHelper = remember(context) { TtsHelper(context) }
    val isSpeaking by ttsHelper.isSpeaking.collectAsStateWithLifecycle()
    val isOnline by observeConnectivity(context).collectAsStateWithLifecycle(initialValue = true)

    DisposableEffect(Unit) {
        onDispose { ttsHelper.shutdown() }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val chapterProgress by viewModel.chapterProgress.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val flashcards by viewModel.flashcards.collectAsStateWithLifecycle()
    val tasks by viewModel.plannerTasks.collectAsStateWithLifecycle()
    val examResults by viewModel.examResults.collectAsStateWithLifecycle()
    val studySessions by viewModel.studySessions.collectAsStateWithLifecycle()
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val sharedExams by viewModel.sharedExams.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val tutorState by viewModel.tutorState.collectAsStateWithLifecycle()
    val photoSolverState by viewModel.photoSolverState.collectAsStateWithLifecycle()
    val notesGenState by viewModel.notesGenState.collectAsStateWithLifecycle()
    val answerCheckState by viewModel.answerCheckState.collectAsStateWithLifecycle()
    val aiQuizLoading by viewModel.aiQuizLoading.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
    val focusTimer by viewModel.focusTimer.collectAsStateWithLifecycle()
    val pendingAiPrompt by viewModel.pendingAiPrompt.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf("home") }
    var selectedBook by remember { mutableStateOf<TextbookBook?>(null) }
    var selectedChapter by remember { mutableStateOf<TextbookChapter?>(null) }
    var aiInitialTab by remember { mutableIntStateOf(0) }
    var toolsInitialTab by remember { mutableIntStateOf(0) }

    val analytics = remember(chapterProgress, examResults) {
        viewModel.computeSubjectAnalytics(chapterProgress, examResults)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && selectedBook == null && selectedChapter == null && activeExam == null) {
                    NavigationBar {
                        MAIN_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentRoute = dest.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && selectedBook == null && selectedChapter == null && activeExam == null) {
                    NavigationRail {
                        MAIN_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentRoute = dest.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        selectedBook != null && selectedChapter != null -> {
                            val book = selectedBook!!
                            val ch = selectedChapter!!
                            val prog = chapterProgress.firstOrNull { it.bookId == book.id && it.chapterNumber == ch.number }
                            ChapterStudyScreen(
                                book = book,
                                chapter = ch,
                                progress = prog,
                                isSpeaking = isSpeaking,
                                ttsLanguage = profile?.ttsLanguage ?: "en-IN",
                                onBack = { selectedChapter = null },
                                onUpdateStatus = { st, bm -> viewModel.updateChapterStatus(book.id, ch.number, ch.title, st, bm) },
                                onSavePersonalNote = { t, s, bid, ct, content, type ->
                                    viewModel.saveNote(null, t, s, bid, ct, content, type, false)
                                },
                                onBookmarkQuestion = { qa ->
                                    viewModel.bookmarkQuestion(book.subject, ch.title, qa.question, qa.answer, qa.marks)
                                },
                                onAskAi = { prompt ->
                                    selectedChapter = null
                                    selectedBook = null
                                    aiInitialTab = 0
                                    viewModel.queueAiPrompt(prompt)
                                    currentRoute = "ai"
                                },
                                onStartChapterTest = {
                                    selectedChapter = null
                                    selectedBook = null
                                    viewModel.startExam(
                                        title = "${ch.title} Test",
                                        examType = ExamType.CHAPTER_TEST,
                                        subject = book.subject,
                                        bookId = book.id,
                                        chapterTitle = ch.title,
                                        customQuestions = ch.mcqs,
                                        durationMinutes = 8
                                    )
                                    currentRoute = "practice"
                                },
                                onSpeak = { text, lang -> ttsHelper.speak(text, lang) },
                                onStopSpeak = { ttsHelper.stop() }
                            )
                        }

                        selectedBook != null -> {
                            val book = selectedBook!!
                            BookDetailScreen(
                                book = book,
                                chapterProgress = chapterProgress,
                                onBack = { selectedBook = null },
                                onOpenChapter = { ch -> selectedChapter = ch }
                            )
                        }

                        else -> when (currentRoute) {
                            "home" -> DashboardScreen(
                                profile = profile,
                                chapterProgress = chapterProgress,
                                examResults = examResults,
                                tasks = tasks,
                                announcements = announcements,
                                isDark = isDark,
                                isOnline = isOnline,
                                onToggleTheme = { viewModel.toggleTheme(isDark) },
                                onOpenBook = { selectedBook = it },
                                onNavigateTab = { currentRoute = it },
                                onOpenAiSubTab = { tab ->
                                    aiInitialTab = tab
                                    currentRoute = "ai"
                                },
                                onStartDailyQuiz = {
                                    viewModel.startExam("Daily Quiz Challenge", ExamType.DAILY_QUIZ, "All Subjects")
                                    currentRoute = "practice"
                                },
                                onOpenTools = { tab ->
                                    toolsInitialTab = tab
                                    currentRoute = "tools"
                                }
                            )

                            "books" -> BooksListScreen(
                                chapterProgress = chapterProgress,
                                onOpenBook = { selectedBook = it },
                                onOpenChapter = { b, c ->
                                    selectedBook = b
                                    selectedChapter = c
                                }
                            )

                            "ai" -> AiStudioScreen(
                                initialTab = aiInitialTab,
                                pendingPrompt = pendingAiPrompt,
                                onConsumePendingPrompt = { viewModel.consumePendingAiPrompt() },
                                chatMessages = chatMessages,
                                tutorState = tutorState,
                                photoSolverState = photoSolverState,
                                notesGenState = notesGenState,
                                answerCheckState = answerCheckState,
                                isSpeaking = isSpeaking,
                                onSendTutor = viewModel::sendTutorMessage,
                                onClearChat = viewModel::clearChat,
                                onSolvePhoto = viewModel::solvePhotoQuestion,
                                onGenerateNotes = viewModel::generateAiNotes,
                                onCheckAnswer = viewModel::checkStudentAnswer,
                                onSaveNote = { t, s, bid, ct, content, type ->
                                    viewModel.saveNote(null, t, s, bid, ct, content, type, false)
                                },
                                onSpeak = { text, lang -> ttsHelper.speak(text, lang) },
                                onStopSpeak = { ttsHelper.stop() }
                            )

                            "practice" -> PracticeHubScreen(
                                activeExam = activeExam,
                                examResults = examResults,
                                sharedExams = sharedExams,
                                flashcards = flashcards,
                                aiQuizLoading = aiQuizLoading,
                                onStartExam = { title, type, sub, qs, mins ->
                                    viewModel.startExam(title, type, sub, "", "Mixed", qs, mins)
                                },
                                onStartAiQuiz = viewModel::startAiGeneratedQuiz,
                                onSelectOption = viewModel::selectExamOption,
                                onNavigateQuestion = viewModel::navigateExamQuestion,
                                onToggleReview = viewModel::toggleReviewFlag,
                                onSubmitExam = viewModel::submitExam,
                                onCloseExam = viewModel::closeExam,
                                onSaveFlashcard = viewModel::saveFlashcard,
                                onReviewFlashcard = viewModel::reviewFlashcard,
                                onDeleteFlashcard = viewModel::deleteFlashcard
                            )

                            "tools" -> ToolsHubScreen(
                                initialTab = toolsInitialTab,
                                tasks = tasks,
                                focusTimer = focusTimer,
                                studySessions = studySessions,
                                notes = notes,
                                notebooks = notebooks,
                                onSaveTask = viewModel::saveTask,
                                onToggleTask = viewModel::toggleTask,
                                onDeleteTask = viewModel::deleteTask,
                                onConfigureTimer = viewModel::configureFocusTimer,
                                onToggleTimer = viewModel::toggleFocusTimer,
                                onResetTimer = viewModel::resetFocusTimer,
                                onSaveNote = viewModel::saveNote,
                                onDeleteNote = viewModel::deleteNote,
                                onCreateNotebook = viewModel::createNotebook
                            )

                            "more" -> ReportsAndRolesScreen(
                                profile = profile,
                                analytics = analytics,
                                chapterProgress = chapterProgress,
                                examResults = examResults,
                                tasks = tasks,
                                leaderboard = leaderboard,
                                announcements = announcements,
                                isDark = isDark,
                                onUpdateProfile = viewModel::updateProfile,
                                onPublishAnnouncement = viewModel::publishAnnouncement,
                                onCreateSharedExam = viewModel::createSharedExam,
                                onExportBackup = { viewModel.buildBackupJson() },
                                onImportBackup = viewModel::restoreFromBackupJson,
                                onSignOut = onSignOut,
                                onDeleteData = { viewModel.deleteAccountData(onSignOut) }
                            )
                        }
                    }
                }
            }
        }
    }
}
