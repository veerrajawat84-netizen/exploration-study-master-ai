package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.calculateGrade
import com.example.data.ALL_CLASS_8_BOOKS
import com.example.data.ALL_CLASS_8_SUBJECTS
import com.example.data.AiHistoryEntry
import com.example.data.AiStudyRepository
import com.example.data.Announcement
import com.example.data.AnswerCheckResult
import com.example.data.ChapterProgress
import com.example.data.ChapterStatus
import com.example.data.ExamResult
import com.example.data.ExamType
import com.example.data.Flashcard
import com.example.data.LeaderboardEntry
import com.example.data.NoteType
import com.example.data.Notebook
import com.example.data.PlannerTask
import com.example.data.QuestionBookmark
import com.example.data.QuizQuestion
import com.example.data.SharedExam
import com.example.data.StudyNote
import com.example.data.StudyRepository
import com.example.data.StudySession
import com.example.data.TaskPriority
import com.example.data.TaskType
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.allQuizQuestions
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val mode: String = ""
)

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Streaming(val partial: String) : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class ActiveExamState(
    val title: String,
    val examType: ExamType,
    val subject: String,
    val bookId: String,
    val chapterTitle: String,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val reviewFlags: Set<Int> = emptySet(),
    val remainingSeconds: Int = 300,
    val totalSeconds: Int = 300,
    val submitted: Boolean = false,
    val score: Int = 0,
    val percentage: Int = 0,
    val grade: String = "C1",
    val weakTopics: List<String> = emptyList()
)

data class FocusTimerState(
    val mode: String = "POMODORO", // POMODORO, SHORT_BREAK, LONG_BREAK, CUSTOM
    val subject: String = "Mathematics",
    val durationMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val running: Boolean = false,
    val completedSessionsToday: Int = 0
)

data class SubjectAnalytics(
    val subject: String,
    val masteredCount: Int,
    val totalChapters: Int,
    val avgQuizScore: Int,
    val readinessPercent: Int
)

class StudyMasterViewModel(
    val currentUserId: String,
    private val repository: StudyRepository,
    private val aiRepository: AiStudyRepository = AiStudyRepository()
) : ViewModel() {

    private fun <T> Flow<T>.safeState(initial: T): StateFlow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            Log.e("StudyMasterVM", "Firestore stream error: ${(fsError ?: error).message}")
            _snackbar.emit((fsError ?: error).localizedMessage ?: "Cloud sync issue — showing cached data.")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val profile: StateFlow<UserProfile?> = repository.observeProfile().safeState(null)
    val chapterProgress: StateFlow<List<ChapterProgress>> = repository.observeChapterProgress().safeState(emptyList())
    val notes: StateFlow<List<StudyNote>> = repository.observeNotes().safeState(emptyList())
    val flashcards: StateFlow<List<Flashcard>> = repository.observeFlashcards().safeState(emptyList())
    val plannerTasks: StateFlow<List<PlannerTask>> = repository.observePlannerTasks().safeState(emptyList())
    val examResults: StateFlow<List<ExamResult>> = repository.observeExamResults().safeState(emptyList())
    val studySessions: StateFlow<List<StudySession>> = repository.observeStudySessions().safeState(emptyList())
    val notebooks: StateFlow<List<Notebook>> = repository.observeNotebooks().safeState(emptyList())
    val questionBookmarks: StateFlow<List<QuestionBookmark>> = repository.observeQuestionBookmarks().safeState(emptyList())
    val aiHistory: StateFlow<List<AiHistoryEntry>> = repository.observeAiHistory().safeState(emptyList())
    val announcements: StateFlow<List<Announcement>> = repository.observeAnnouncements().safeState(emptyList())
    val sharedExams: StateFlow<List<SharedExam>> = repository.observeSharedExams().safeState(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = repository.observeLeaderboard().safeState(emptyList())

    private val _localDarkOverride = MutableStateFlow<Boolean?>(null)
    val localDarkOverride: StateFlow<Boolean?> = _localDarkOverride.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    // AI Studio states
    private val aiConversationHistory = mutableListOf<Content>()
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                fromUser = false,
                text = "Namaste! I am your Study Master AI Tutor for Class 8 (Poorvi, Curiosity, Ganita Prakash, Exploring Society, Malhar & Deepakam).\n\nPick a study mode or language (English, Hindi, Hinglish) and ask any question!",
                mode = "Welcome"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _tutorState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val tutorState: StateFlow<AiTaskState<String>> = _tutorState.asStateFlow()

    private val _photoSolverState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val photoSolverState: StateFlow<AiTaskState<String>> = _photoSolverState.asStateFlow()

    private val _notesGenState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val notesGenState: StateFlow<AiTaskState<String>> = _notesGenState.asStateFlow()

    private val _answerCheckState = MutableStateFlow<AiTaskState<AnswerCheckResult>>(AiTaskState.Idle)
    val answerCheckState: StateFlow<AiTaskState<AnswerCheckResult>> = _answerCheckState.asStateFlow()

    private val _aiQuizLoading = MutableStateFlow(false)
    val aiQuizLoading: StateFlow<Boolean> = _aiQuizLoading.asStateFlow()

    // Exam engine
    private val _activeExam = MutableStateFlow<ActiveExamState?>(null)
    val activeExam: StateFlow<ActiveExamState?> = _activeExam.asStateFlow()
    private var examTimerJob: Job? = null

    // Focus timer
    private val _focusTimer = MutableStateFlow(FocusTimerState())
    val focusTimer: StateFlow<FocusTimerState> = _focusTimer.asStateFlow()
    private var focusTimerJob: Job? = null

    // Pending quick navigation target into AI Tutor
    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    init {
        viewModelScope.launch {
            val res = repository.ensureUserProfile()
            res.onFailure {
                _snackbar.emit("Profile sync note: ${it.localizedMessage ?: "Check network"}")
            }
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch { _snackbar.emit(msg) }
    }

    fun queueAiPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
    }

    fun consumePendingAiPrompt(): String? {
        val p = _pendingAiPrompt.value
        _pendingAiPrompt.value = null
        return p
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val next = !currentlyDark
        _localDarkOverride.value = next
        viewModelScope.launch {
            repository.toggleDarkMode(next)
        }
    }

    fun updateProfile(
        displayName: String,
        studentClass: String,
        role: UserRole,
        schoolName: String,
        darkMode: Boolean,
        ttsLanguage: String,
        leaderboardVisible: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.updateProfile(displayName, studentClass, role, schoolName, darkMode, ttsLanguage, leaderboardVisible)
            res.onSuccess {
                _localDarkOverride.value = darkMode
                _snackbar.emit("Profile saved & synced to cloud.")
            }.onFailure {
                _snackbar.emit(it.localizedMessage ?: "Failed to update profile.")
            }
        }
    }

    fun updateChapterStatus(
        bookId: String,
        chapterNumber: Int,
        chapterTitle: String,
        status: ChapterStatus,
        bookmarked: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.upsertChapterProgress(
                bookId = bookId,
                chapterNumber = chapterNumber,
                chapterTitle = chapterTitle,
                status = status,
                completionPercent = status.defaultPercent,
                bookmarked = bookmarked
            )
            res.onSuccess {
                _snackbar.emit("Chapter marked as ${status.label} (${status.defaultPercent}%).")
            }.onFailure {
                _snackbar.emit(it.localizedMessage ?: "Could not save progress.")
            }
        }
    }

    fun saveNote(
        existingId: String?,
        title: String,
        subject: String,
        bookId: String,
        chapterTitle: String,
        content: String,
        noteType: NoteType,
        bookmarked: Boolean = false
    ) {
        viewModelScope.launch {
            val res = repository.saveNote(existingId, title, subject, bookId, chapterTitle, content, noteType, bookmarked)
            res.onSuccess { _snackbar.emit("Note saved to Digital Notebook.") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Failed to save note.") }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _snackbar.emit("Note deleted.") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Delete failed.") }
        }
    }

    fun createNotebook(title: String, subject: String, colorKey: String) {
        viewModelScope.launch {
            repository.saveNotebook(title, subject, colorKey)
                .onSuccess { _snackbar.emit("Notebook created.") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Failed to create notebook.") }
        }
    }

    fun deleteNotebook(id: String) {
        viewModelScope.launch {
            repository.deleteNotebook(id)
                .onSuccess { _snackbar.emit("Notebook removed.") }
        }
    }

    fun bookmarkQuestion(subject: String, chapterTitle: String, q: String, a: String, marks: Int) {
        viewModelScope.launch {
            repository.bookmarkQuestion(subject, chapterTitle, q, a, marks)
                .onSuccess { _snackbar.emit("Question bookmarked!") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Bookmark failed.") }
        }
    }

    fun saveFlashcard(existingId: String?, subject: String, front: String, back: String, hint: String) {
        viewModelScope.launch {
            repository.saveFlashcard(existingId, subject, front, back, hint)
                .onSuccess { _snackbar.emit("Flashcard saved!") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Failed to save flashcard.") }
        }
    }

    fun reviewFlashcard(card: Flashcard, mastered: Boolean) {
        viewModelScope.launch {
            repository.reviewFlashcard(card, mastered)
                .onSuccess {
                    _snackbar.emit(if (mastered) "Marked Mastered! Next review scheduled." else "Added back to revision queue.")
                }
        }
    }

    fun deleteFlashcard(id: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(id).onSuccess { _snackbar.emit("Flashcard deleted.") }
        }
    }

    fun saveTask(
        existingId: String?,
        title: String,
        subject: String,
        taskType: TaskType,
        dueDate: String,
        timeSlot: String,
        priority: TaskPriority,
        completed: Boolean = false
    ) {
        viewModelScope.launch {
            repository.savePlannerTask(existingId, title, subject, taskType, dueDate, timeSlot, priority, completed)
                .onSuccess { _snackbar.emit("Task saved to planner.") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Failed to save task.") }
        }
    }

    fun toggleTask(task: PlannerTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repository.deletePlannerTask(id).onSuccess { _snackbar.emit("Task removed.") }
        }
    }

    // --- AI Studio Actions ---
    fun sendTutorMessage(question: String, mode: String, language: String) {
        val clean = question.trim()
        if (clean.isBlank()) return
        val userMsg = ChatMessage(id = "u_${System.currentTimeMillis()}", fromUser = true, text = clean, mode = mode)
        _chatMessages.value = _chatMessages.value + userMsg
        _tutorState.value = AiTaskState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamTutorReply(
                    history = aiConversationHistory.toList(),
                    userQuestion = clean,
                    mode = mode,
                    language = language,
                    onPartial = { partial ->
                        _tutorState.value = AiTaskState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    aiConversationHistory.add(content("user") { text(clean) })
                    aiConversationHistory.add(content("model") { text(reply) })
                    _chatMessages.value = _chatMessages.value + ChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        fromUser = false,
                        text = reply,
                        mode = "$mode • $language"
                    )
                    _tutorState.value = AiTaskState.Success(reply)
                    repository.saveAiHistory(mode, "General", clean, reply, language)
                } else {
                    _tutorState.value = AiTaskState.Error("AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("StudyMasterVM", "Tutor timeout", e)
                _tutorState.value = AiTaskState.Error("AI request timed out. Please check internet and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudyMasterVM", "Tutor error", e)
                _tutorState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to connect to AI Tutor.")
            }
        }
    }

    fun clearChat() {
        aiConversationHistory.clear()
        _chatMessages.value = listOf(
            ChatMessage("welcome_${System.currentTimeMillis()}", false, "Fresh study session started! What topic shall we master?", "Ready")
        )
        _tutorState.value = AiTaskState.Idle
    }

    fun solvePhotoQuestion(bitmap: Bitmap, subject: String, language: String, followUp: String = "") {
        _photoSolverState.value = AiTaskState.Loading
        viewModelScope.launch {
            try {
                val answer = aiRepository.solvePhotoQuestion(bitmap, subject, language, followUp) { partial ->
                    _photoSolverState.value = AiTaskState.Streaming(partial)
                }
                if (answer.startsWith("IMAGE_UNCLEAR:", ignoreCase = true)) {
                    _photoSolverState.value = AiTaskState.Error(answer.removePrefix("IMAGE_UNCLEAR:").trim())
                } else if (answer.isNotBlank()) {
                    _photoSolverState.value = AiTaskState.Success(answer)
                    repository.saveAiHistory("Photo Solver", subject, followUp.ifBlank { "Image question" }, answer, language)
                } else {
                    _photoSolverState.value = AiTaskState.Error("Could not read question from image. Please retake in bright light.")
                }
            } catch (e: TimeoutCancellationException) {
                _photoSolverState.value = AiTaskState.Error("Photo solving timed out. Try a clearer or smaller crop.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudyMasterVM", "Photo solver error", e)
                _photoSolverState.value = AiTaskState.Error(e.localizedMessage ?: "Photo solver failed.")
            }
        }
    }

    fun generateAiNotes(
        subject: String,
        bookTitle: String,
        chapterTitle: String,
        language: String,
        length: String,
        focus: String
    ) {
        _notesGenState.value = AiTaskState.Loading
        viewModelScope.launch {
            try {
                val result = aiRepository.generateNotes(subject, bookTitle, chapterTitle, language, length, focus) { partial ->
                    _notesGenState.value = AiTaskState.Streaming(partial)
                }
                if (result.isNotBlank()) {
                    _notesGenState.value = AiTaskState.Success(result)
                    repository.saveAiHistory("Notes Generator", subject, "$chapterTitle ($focus)", result, language)
                } else {
                    _notesGenState.value = AiTaskState.Error("No notes were generated. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                _notesGenState.value = AiTaskState.Error("Notes generation timed out. Try Short length.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudyMasterVM", "Notes gen error", e)
                _notesGenState.value = AiTaskState.Error(e.localizedMessage ?: "Notes generator failed.")
            }
        }
    }

    fun checkStudentAnswer(subject: String, question: String, studentAnswer: String, marks: Int) {
        if (question.isBlank() || studentAnswer.isBlank()) {
            emitMessage("Enter both the question and your answer first.")
            return
        }
        _answerCheckState.value = AiTaskState.Loading
        viewModelScope.launch {
            try {
                val res = aiRepository.checkAnswer(subject, question, studentAnswer, marks)
                _answerCheckState.value = AiTaskState.Success(res)
                repository.saveAiHistory(
                    "Answer Checker",
                    subject,
                    question,
                    "Indicative Score: ${res.indicativeScore}/${res.maxMarks}\n${res.rubricSummary}",
                    "English"
                )
            } catch (e: TimeoutCancellationException) {
                _answerCheckState.value = AiTaskState.Error("Answer check timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("StudyMasterVM", "Answer check error", e)
                _answerCheckState.value = AiTaskState.Error(e.localizedMessage ?: "Answer checker failed.")
            }
        }
    }

    // --- Examination Engine ---
    fun startExam(
        title: String,
        examType: ExamType,
        subject: String,
        bookId: String = "",
        chapterTitle: String = "Mixed",
        customQuestions: List<QuizQuestion>? = null,
        durationMinutes: Int = examType.defaultMinutes
    ) {
        val pool = customQuestions ?: run {
            val base = allQuizQuestions()
            val filtered = if (subject == "All Subjects") base else base.filter { it.subject.equals(subject, ignoreCase = true) }
            val shuffled = (if (filtered.isNotEmpty()) filtered else base).shuffled()
            when (examType) {
                ExamType.DAILY_QUIZ -> shuffled.take(5)
                ExamType.CHAPTER_TEST -> shuffled.take(5)
                ExamType.SUBJECT_TEST -> shuffled.take(8)
                ExamType.FULL_SYLLABUS, ExamType.MOCK -> base.shuffled().take(15)
                else -> shuffled.take(10)
            }
        }
        if (pool.isEmpty()) {
            emitMessage("No questions available for this exam yet.")
            return
        }
        examTimerJob?.cancel()
        val totalSec = durationMinutes.coerceAtLeast(1) * 60
        _activeExam.value = ActiveExamState(
            title = title,
            examType = examType,
            subject = subject,
            bookId = bookId,
            chapterTitle = chapterTitle,
            questions = pool,
            remainingSeconds = totalSec,
            totalSeconds = totalSec
        )
        examTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val curr = _activeExam.value ?: break
                if (curr.submitted) break
                if (curr.remainingSeconds <= 1) {
                    submitExam()
                    break
                } else {
                    _activeExam.value = curr.copy(remainingSeconds = curr.remainingSeconds - 1)
                }
            }
        }
    }

    fun startAiGeneratedQuiz(subject: String, chapterTitle: String) {
        _aiQuizLoading.value = true
        viewModelScope.launch {
            try {
                val qs = aiRepository.generateQuizQuestions(subject, chapterTitle, 5)
                _aiQuizLoading.value = false
                if (qs.isNotEmpty()) {
                    startExam("AI Quiz: $chapterTitle", ExamType.CHAPTER_TEST, subject, "", chapterTitle, qs, 8)
                } else {
                    emitMessage("AI could not generate questions right now.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiQuizLoading.value = false
                emitMessage(e.localizedMessage ?: "AI quiz generation failed.")
            }
        }
    }

    fun selectExamOption(questionIndex: Int, optionIndex: Int) {
        val curr = _activeExam.value ?: return
        if (curr.submitted) return
        val updated = curr.selectedAnswers.toMutableMap()
        updated[questionIndex] = optionIndex
        _activeExam.value = curr.copy(selectedAnswers = updated)
    }

    fun navigateExamQuestion(index: Int) {
        val curr = _activeExam.value ?: return
        _activeExam.value = curr.copy(currentIndex = index.coerceIn(0, curr.questions.lastIndex))
    }

    fun toggleReviewFlag(index: Int) {
        val curr = _activeExam.value ?: return
        val next = curr.reviewFlags.toMutableSet()
        if (!next.add(index)) next.remove(index)
        _activeExam.value = curr.copy(reviewFlags = next)
    }

    fun submitExam() {
        val curr = _activeExam.value ?: return
        if (curr.submitted) return
        examTimerJob?.cancel()
        var score = 0
        val wrongTopics = mutableListOf<String>()
        curr.questions.forEachIndexed { idx, q ->
            if (curr.selectedAnswers[idx] == q.correctIndex) {
                score++
            } else {
                wrongTopics.add(q.chapterTitle)
            }
        }
        val pct = ((score * 100f) / curr.questions.size.coerceAtLeast(1)).toInt()
        val grade = calculateGrade(pct)
        val distinctWeak = wrongTopics.distinct().take(10)
        val elapsed = (curr.totalSeconds - curr.remainingSeconds).coerceAtLeast(1)

        _activeExam.value = curr.copy(
            submitted = true,
            score = score,
            percentage = pct,
            grade = grade,
            weakTopics = distinctWeak
        )
        viewModelScope.launch {
            repository.recordExamResult(
                examTitle = curr.title,
                examType = curr.examType,
                subject = curr.subject,
                bookId = curr.bookId,
                chapterTitle = curr.chapterTitle,
                score = score,
                totalQuestions = curr.questions.size,
                percentage = pct,
                grade = grade,
                durationSeconds = elapsed,
                weakTopics = distinctWeak
            )
            if (curr.bookId.isNotBlank() && curr.examType == ExamType.CHAPTER_TEST) {
                val chNum = ALL_CLASS_8_BOOKS.firstOrNull { it.id == curr.bookId }
                    ?.chapters?.firstOrNull { it.title == curr.chapterTitle }?.number ?: 1
                repository.upsertChapterProgress(
                    bookId = curr.bookId,
                    chapterNumber = chNum,
                    chapterTitle = curr.chapterTitle,
                    status = if (pct >= 80) ChapterStatus.MASTERED else ChapterStatus.REVISED,
                    completionPercent = if (pct >= 80) 100 else 75,
                    bookmarked = false,
                    newScore = pct
                )
            }
        }
    }

    fun closeExam() {
        examTimerJob?.cancel()
        _activeExam.value = null
    }

    // --- Focus Timer Engine ---
    fun configureFocusTimer(mode: String, minutes: Int, subject: String) {
        focusTimerJob?.cancel()
        val safeMin = minutes.coerceIn(1, 120)
        _focusTimer.value = _focusTimer.value.copy(
            mode = mode,
            subject = subject,
            durationMinutes = safeMin,
            remainingSeconds = safeMin * 60,
            running = false
        )
    }

    fun toggleFocusTimer() {
        val curr = _focusTimer.value
        if (curr.running) {
            focusTimerJob?.cancel()
            _focusTimer.value = curr.copy(running = false)
        } else {
            _focusTimer.value = curr.copy(running = true)
            focusTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val s = _focusTimer.value
                    if (!s.running) break
                    if (s.remainingSeconds <= 1) {
                        _focusTimer.value = s.copy(
                            running = false,
                            remainingSeconds = 0,
                            completedSessionsToday = s.completedSessionsToday + 1
                        )
                        repository.recordStudySession(s.subject, s.mode, s.durationMinutes, true)
                        _snackbar.emit("Focus session complete! Logged ${s.durationMinutes} min for ${s.subject}.")
                        break
                    } else {
                        _focusTimer.value = s.copy(remainingSeconds = s.remainingSeconds - 1)
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        val curr = _focusTimer.value
        _focusTimer.value = curr.copy(running = false, remainingSeconds = curr.durationMinutes * 60)
    }

    // --- Announcements, Shared Exams & Backup ---
    fun publishAnnouncement(title: String, body: String, category: String) {
        viewModelScope.launch {
            val author = profile.value?.displayName ?: "Admin"
            repository.publishAnnouncement(title, body, category, author)
                .onSuccess { _snackbar.emit("Announcement published!") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Admin access required to publish announcements.") }
        }
    }

    fun createSharedExam(title: String, subject: String, examType: String, durationMin: Int, question: QuizQuestion) {
        viewModelScope.launch {
            val creator = profile.value?.displayName ?: "Teacher"
            repository.createSharedExam(title, subject, examType, durationMin, creator, listOf(question))
                .onSuccess { _snackbar.emit("Custom exam created & shared!") }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Could not create exam.") }
        }
    }

    fun buildBackupJson(): String = repository.exportBackupJson(
        profile = profile.value,
        notes = notes.value,
        flashcards = flashcards.value,
        tasks = plannerTasks.value,
        progress = chapterProgress.value
    )

    fun restoreFromBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            res.onSuccess { _snackbar.emit(it) }
                .onFailure { _snackbar.emit("Backup error: ${it.localizedMessage ?: "Invalid JSON"}") }
        }
    }

    fun deleteAccountData(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllUserData()
                .onSuccess {
                    _snackbar.emit("Cloud study data deleted.")
                    onDone()
                }
                .onFailure { _snackbar.emit(it.localizedMessage ?: "Could not delete data.") }
        }
    }

    fun computeSubjectAnalytics(
        progressList: List<ChapterProgress>,
        resultsList: List<ExamResult>
    ): List<SubjectAnalytics> {
        return ALL_CLASS_8_SUBJECTS.map { subject ->
            val book = ALL_CLASS_8_BOOKS.firstOrNull { it.subject == subject }
            val total = book?.chapters?.size ?: 1
            val subProg = progressList.filter { it.bookId == book?.id }
            val mastered = subProg.count { it.status == ChapterStatus.MASTERED.name }
            val avgProg = if (total > 0) subProg.sumOf { it.completionPercent } / total else 0
            val subRes = resultsList.filter { it.subject.equals(subject, ignoreCase = true) }
            val avgQuiz = if (subRes.isNotEmpty()) subRes.map { it.percentage }.average().toInt() else 0
            val readiness = if (subRes.isNotEmpty()) ((avgProg * 0.55) + (avgQuiz * 0.45)).toInt() else avgProg
            SubjectAnalytics(subject, mastered, total, avgQuiz, readiness.coerceIn(0, 100))
        }
    }

    override fun onCleared() {
        examTimerJob?.cancel()
        focusTimerJob?.cancel()
        super.onCleared()
    }
}
