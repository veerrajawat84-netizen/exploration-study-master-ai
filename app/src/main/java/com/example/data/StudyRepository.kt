package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.computeBadge
import com.example.core.handleFirestoreError
import com.example.core.todayIsoDate
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class StudyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access cloud study data.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> observeUserSubcollection(
        collectionName: String,
        clazz: Class<T>,
        orderByField: String? = null,
        descending: Boolean = true
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        var query: Query = userDoc(uid).collection(collectionName)
        if (orderByField != null) {
            query = query.orderBy(
                orderByField,
                if (descending) Query.Direction.DESCENDING else Query.Direction.ASCENDING
            )
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeChapterProgress(): Flow<List<ChapterProgress>> =
        observeUserSubcollection("chapterProgress", ChapterProgress::class.java)

    fun observeNotes(): Flow<List<StudyNote>> =
        observeUserSubcollection("notes", StudyNote::class.java, "updatedAt", true)

    fun observeFlashcards(): Flow<List<Flashcard>> =
        observeUserSubcollection("flashcards", Flashcard::class.java, "updatedAt", true)

    fun observePlannerTasks(): Flow<List<PlannerTask>> =
        observeUserSubcollection("plannerTasks", PlannerTask::class.java, "updatedAt", true)

    fun observeExamResults(): Flow<List<ExamResult>> =
        observeUserSubcollection("examResults", ExamResult::class.java, "createdAt", true)

    fun observeStudySessions(): Flow<List<StudySession>> =
        observeUserSubcollection("studySessions", StudySession::class.java, "createdAt", true)

    fun observeNotebooks(): Flow<List<Notebook>> =
        observeUserSubcollection("notebooks", Notebook::class.java, "updatedAt", true)

    fun observeQuestionBookmarks(): Flow<List<QuestionBookmark>> =
        observeUserSubcollection("questionBookmarks", QuestionBookmark::class.java, "createdAt", true)

    fun observeAiHistory(): Flow<List<AiHistoryEntry>> =
        observeUserSubcollection("aiHistory", AiHistoryEntry::class.java, "createdAt", true)

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { it.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "announcements")
                    }
                    throw error
                }
        )
    }

    fun observeSharedExams(): Flow<List<SharedExam>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("sharedExams")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { it.toObjects(SharedExam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "sharedExams")
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("leaderboard")
                .orderBy("points", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { it.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, "leaderboard")
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
            val uid = user.uid
            val ref = userDoc(uid)
            docPath = ref.path
            val snap = ref.get().await()
            val today = todayIsoDate()
            if (!snap.exists()) {
                val safeName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Class 8 Explorer").take(80)
                val safeEmail = user.email.orEmpty().take(150)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "studentClass" to "Class 8",
                    "role" to "STUDENT",
                    "darkMode" to false,
                    "ttsLanguage" to "en-IN",
                    "leaderboardVisible" to true,
                    "streakDays" to 1,
                    "totalPoints" to 50,
                    "totalFocusMinutes" to 0,
                    "lastActiveDate" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeEmail.isNotBlank()) payload["email"] = safeEmail
                ref.set(payload).await()
                seedStarterFlashcards(uid)
                syncLeaderboardEntry(uid, safeName, 50, 1, 0, true)
            } else {
                val lastActive = snap.getString("lastActiveDate").orEmpty()
                if (lastActive != today) {
                    val prevStreak = (snap.getLong("streakDays") ?: 1L).toInt()
                    ref.update(
                        mapOf(
                            "streakDays" to (prevStreak + 1).coerceAtMost(10000),
                            "lastActiveDate" to today,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun seedStarterFlashcards(uid: String) {
        try {
            val col = userDoc(uid).collection("flashcards")
            val existing = col.limit(1).get().await()
            if (!existing.isEmpty) return
            val batch = db.batch()
            val nowSec = System.currentTimeMillis() / 1000L
            STARTER_FLASHCARDS.take(12).forEach { seed ->
                val ref = col.document()
                batch.set(
                    ref,
                    mapOf(
                        "subject" to seed.subject,
                        "front" to seed.front,
                        "back" to seed.back,
                        "hint" to seed.hint,
                        "mastered" to false,
                        "intervalDays" to 1,
                        "easeFactor" to 2.5,
                        "reviewCount" to 0,
                        "nextReviewEpoch" to nowSec,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/flashcards")
        }
    }

    suspend fun updateProfile(
        displayName: String,
        studentClass: String,
        role: UserRole,
        schoolName: String,
        darkMode: Boolean,
        ttsLanguage: String,
        leaderboardVisible: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            // Never allow client self-assignment of ADMIN
            val safeRole = if (role == UserRole.ADMIN) UserRole.STUDENT else role
            val updates = mutableMapOf<String, Any>(
                "displayName" to displayName.trim().ifBlank { "Explorer" }.take(80),
                "studentClass" to studentClass.trim().ifBlank { "Class 8" }.take(30),
                "role" to safeRole.name,
                "schoolName" to schoolName.trim().take(120),
                "darkMode" to darkMode,
                "ttsLanguage" to if (ttsLanguage == "hi-IN") "hi-IN" else "en-IN",
                "leaderboardVisible" to leaderboardVisible,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updates).await()
            val snap = ref.get().await()
            val pts = (snap.getLong("totalPoints") ?: 0L).toInt()
            val streak = (snap.getLong("streakDays") ?: 1L).toInt()
            syncLeaderboardEntry(uid, displayName.take(50), pts, streak, 0, leaderboardVisible)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleDarkMode(darkMode: Boolean): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(mapOf("darkMode" to darkMode, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun addPointsAndSync(uid: String, deltaPoints: Int, deltaFocusMinutes: Int = 0) {
        try {
            val ref = userDoc(uid)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (deltaPoints > 0) updates["totalPoints"] = FieldValue.increment(deltaPoints.toLong())
            if (deltaFocusMinutes > 0) updates["totalFocusMinutes"] = FieldValue.increment(deltaFocusMinutes.toLong())
            ref.update(updates).await()
            val snap = ref.get().await()
            val visible = snap.getBoolean("leaderboardVisible") ?: true
            val name = snap.getString("displayName") ?: "Explorer"
            val pts = (snap.getLong("totalPoints") ?: 0L).toInt()
            val streak = (snap.getLong("streakDays") ?: 1L).toInt()
            syncLeaderboardEntry(uid, name, pts, streak, 0, visible)
        } catch (_: Exception) {
        }
    }

    private suspend fun syncLeaderboardEntry(
        uid: String,
        displayName: String,
        points: Int,
        streakDays: Int,
        masteredChapters: Int,
        visible: Boolean
    ) {
        val ref = db.collection("leaderboard").document(uid)
        try {
            if (!visible) {
                ref.delete().await()
                return
            }
            val safeName = displayName.trim().ifBlank { "Explorer" }.take(50)
            val badge = computeBadge(points, streakDays, masteredChapters)
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "points" to points.coerceAtLeast(0),
                        "streakDays" to streakDays.coerceAtLeast(0),
                        "masteredChapters" to masteredChapters.coerceAtLeast(0),
                        "badge" to badge,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "points" to points.coerceAtLeast(0),
                        "streakDays" to streakDays.coerceAtLeast(0),
                        "masteredChapters" to masteredChapters.coerceAtLeast(0),
                        "badge" to badge,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
        }
    }

    suspend fun upsertChapterProgress(
        bookId: String,
        chapterNumber: Int,
        chapterTitle: String,
        status: ChapterStatus,
        completionPercent: Int,
        bookmarked: Boolean,
        newScore: Int? = null
    ): Result<Unit> {
        var docPath = "users/unknown/chapterProgress"
        return try {
            val uid = requireUserId()
            val progressId = "${bookId}_$chapterNumber"
            val ref = userDoc(uid).collection("chapterProgress").document(progressId)
            docPath = ref.path
            val snap = ref.get().await()
            val clampedPct = completionPercent.coerceIn(0, 100)
            if (snap.exists()) {
                val prevBest = (snap.getLong("bestScore") ?: 0L).toInt()
                val prevAttempts = (snap.getLong("attempts") ?: 0L).toInt()
                val best = if (newScore != null) maxOf(prevBest, newScore.coerceIn(0, 100)) else prevBest
                val attempts = if (newScore != null) prevAttempts + 1 else prevAttempts
                ref.update(
                    mapOf(
                        "chapterTitle" to chapterTitle.take(200),
                        "status" to status.name,
                        "completionPercent" to clampedPct,
                        "bookmarked" to bookmarked,
                        "bestScore" to best,
                        "attempts" to attempts,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "bookId" to bookId.take(60),
                        "chapterNumber" to chapterNumber.coerceIn(1, 50),
                        "chapterTitle" to chapterTitle.take(200),
                        "status" to status.name,
                        "completionPercent" to clampedPct,
                        "bookmarked" to bookmarked,
                        "bestScore" to (newScore?.coerceIn(0, 100) ?: 0),
                        "attempts" to (if (newScore != null) 1 else 0),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (status == ChapterStatus.MASTERED) addPointsAndSync(uid, 30)
            else if (status == ChapterStatus.REVISED) addPointsAndSync(uid, 15)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveNote(
        existingId: String?,
        title: String,
        subject: String,
        bookId: String,
        chapterTitle: String,
        content: String,
        noteType: NoteType,
        bookmarked: Boolean = false
    ): Result<Unit> {
        var docPath = "users/unknown/notes"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().ifBlank { "Untitled Note" }.take(200)
            val cleanContent = content.take(50000)
            val col = userDoc(uid).collection("notes")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "title" to cleanTitle,
                        "subject" to subject.take(60),
                        "bookId" to bookId.take(60),
                        "chapterTitle" to chapterTitle.take(200),
                        "content" to cleanContent,
                        "noteType" to noteType.name,
                        "bookmarked" to bookmarked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                addPointsAndSync(uid, 10)
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "subject" to subject.take(60),
                        "bookId" to bookId.take(60),
                        "chapterTitle" to chapterTitle.take(200),
                        "content" to cleanContent,
                        "noteType" to noteType.name,
                        "bookmarked" to bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> = deleteSubDoc("notes", noteId)

    suspend fun saveNotebook(title: String, subject: String, colorKey: String): Result<Unit> {
        var docPath = "users/unknown/notebooks"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("notebooks").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().ifBlank { "My Notebook" }.take(120),
                    "subject" to subject.take(60),
                    "colorKey" to colorKey.take(30),
                    "pageCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNotebook(id: String): Result<Unit> = deleteSubDoc("notebooks", id)

    suspend fun saveFlashcard(
        existingId: String?,
        subject: String,
        front: String,
        back: String,
        hint: String
    ): Result<Unit> {
        var docPath = "users/unknown/flashcards"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("flashcards")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                val payload = mutableMapOf<String, Any>(
                    "subject" to subject.take(60),
                    "front" to front.trim().take(500),
                    "back" to back.trim().take(2000),
                    "mastered" to false,
                    "intervalDays" to 1,
                    "easeFactor" to 2.5,
                    "reviewCount" to 0,
                    "nextReviewEpoch" to (System.currentTimeMillis() / 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (hint.isNotBlank()) payload["hint"] = hint.trim().take(300)
                ref.set(payload).await()
                addPointsAndSync(uid, 5)
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                val updates = mutableMapOf<String, Any>(
                    "subject" to subject.take(60),
                    "front" to front.trim().take(500),
                    "back" to back.trim().take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (hint.isNotBlank()) updates["hint"] = hint.trim().take(300)
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewFlashcard(card: Flashcard, mastered: Boolean): Result<Unit> {
        var docPath = "users/unknown/flashcards/${card.id}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("flashcards").document(card.id)
            docPath = ref.path
            // Simple SM-2 spaced repetition scheduling
            val newEase = if (mastered) (card.easeFactor + 0.1).coerceAtMost(3.5) else (card.easeFactor - 0.2).coerceAtLeast(1.3)
            val newInterval = if (mastered) maxOf(1, (card.intervalDays * newEase).toInt()).coerceAtMost(180) else 1
            val nextEpoch = (System.currentTimeMillis() / 1000L) + (newInterval * 86400L)
            ref.update(
                mapOf(
                    "mastered" to mastered,
                    "intervalDays" to newInterval,
                    "easeFactor" to newEase,
                    "reviewCount" to (card.reviewCount + 1),
                    "nextReviewEpoch" to nextEpoch,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (mastered) addPointsAndSync(uid, 5)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(cardId: String): Result<Unit> = deleteSubDoc("flashcards", cardId)

    suspend fun savePlannerTask(
        existingId: String?,
        title: String,
        subject: String,
        taskType: TaskType,
        dueDate: String,
        timeSlot: String,
        priority: TaskPriority,
        completed: Boolean = false
    ): Result<Unit> {
        var docPath = "users/unknown/plannerTasks"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("plannerTasks")
            if (existingId.isNullOrBlank()) {
                val ref = col.document()
                docPath = ref.path
                ref.set(
                    mapOf(
                        "title" to title.trim().take(200),
                        "subject" to subject.take(60),
                        "taskType" to taskType.name,
                        "dueDate" to dueDate.take(20),
                        "timeSlot" to timeSlot.take(40),
                        "completed" to completed,
                        "priority" to priority.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = col.document(existingId)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "title" to title.trim().take(200),
                        "subject" to subject.take(60),
                        "taskType" to taskType.name,
                        "dueDate" to dueDate.take(20),
                        "timeSlot" to timeSlot.take(40),
                        "completed" to completed,
                        "priority" to priority.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (completed) addPointsAndSync(uid, 10)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(task: PlannerTask): Result<Unit> =
        savePlannerTask(
            existingId = task.id,
            title = task.title,
            subject = task.subject,
            taskType = TaskType.safeFrom(task.taskType),
            dueDate = task.dueDate,
            timeSlot = task.timeSlot,
            priority = TaskPriority.safeFrom(task.priority),
            completed = !task.completed
        )

    suspend fun deletePlannerTask(taskId: String): Result<Unit> = deleteSubDoc("plannerTasks", taskId)

    suspend fun recordExamResult(
        examTitle: String,
        examType: ExamType,
        subject: String,
        bookId: String,
        chapterTitle: String,
        score: Int,
        totalQuestions: Int,
        percentage: Int,
        grade: String,
        durationSeconds: Int,
        weakTopics: List<String>
    ): Result<Unit> {
        var docPath = "users/unknown/examResults"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("examResults").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "examTitle" to examTitle.take(200),
                    "examType" to examType.name,
                    "subject" to subject.take(60),
                    "bookId" to bookId.take(60),
                    "chapterTitle" to chapterTitle.take(200),
                    "score" to score.coerceIn(0, 500),
                    "totalQuestions" to totalQuestions.coerceIn(1, 500),
                    "percentage" to percentage.coerceIn(0, 100),
                    "grade" to grade.take(10),
                    "durationSeconds" to durationSeconds.coerceIn(0, 36000),
                    "weakTopics" to weakTopics.take(10),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addPointsAndSync(uid, 20 + (percentage / 5))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordStudySession(
        subject: String,
        mode: String,
        durationMinutes: Int,
        completed: Boolean = true
    ): Result<Unit> {
        var docPath = "users/unknown/studySessions"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studySessions").document()
            docPath = ref.path
            val safeDur = durationMinutes.coerceIn(1, 240)
            ref.set(
                mapOf(
                    "subject" to subject.take(60),
                    "mode" to mode.take(20),
                    "durationMinutes" to safeDur,
                    "completed" to completed,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (mode == "POMODORO" || mode == "CUSTOM") {
                addPointsAndSync(uid, safeDur.coerceAtMost(60), safeDur)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun bookmarkQuestion(
        subject: String,
        chapterTitle: String,
        questionText: String,
        answerText: String,
        marks: Int
    ): Result<Unit> {
        var docPath = "users/unknown/questionBookmarks"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("questionBookmarks").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "subject" to subject.take(60),
                    "chapterTitle" to chapterTitle.take(200),
                    "questionText" to questionText.take(2000),
                    "answerText" to answerText.take(8000),
                    "marks" to marks.coerceIn(1, 10),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAiHistory(
        mode: String,
        subject: String,
        prompt: String,
        response: String,
        language: String
    ): Result<Unit> {
        var docPath = "users/unknown/aiHistory"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("aiHistory").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "mode" to mode.take(60),
                    "subject" to subject.take(60),
                    "prompt" to prompt.take(5000),
                    "response" to response.take(30000),
                    "language" to language.take(30),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishAnnouncement(title: String, body: String, category: String, authorName: String): Result<Unit> {
        val docPath = "announcements"
        return try {
            val uid = requireUserId()
            val ref = db.collection("announcements").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(200),
                    "body" to body.trim().take(5000),
                    "category" to category.take(40),
                    "authorName" to authorName.ifBlank { "Admin" }.take(80),
                    "authorId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createSharedExam(
        title: String,
        subject: String,
        examType: String,
        durationMinutes: Int,
        creatorName: String,
        questions: List<QuizQuestion>
    ): Result<Unit> {
        val docPath = "sharedExams"
        return try {
            val uid = requireUserId()
            val arr = JSONArray()
            questions.forEach { q ->
                arr.put(JSONObject().apply {
                    put("id", q.id)
                    put("subject", q.subject)
                    put("chapterTitle", q.chapterTitle)
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                })
            }
            val ref = db.collection("sharedExams").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(200),
                    "subject" to subject.take(60),
                    "examType" to examType.take(40),
                    "durationMinutes" to durationMinutes.coerceIn(1, 300),
                    "creatorId" to uid,
                    "creatorName" to creatorName.ifBlank { "Teacher" }.take(80),
                    "questionsCount" to questions.size.coerceIn(1, 100),
                    "questionsJson" to arr.toString().take(100000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun deleteSubDoc(collection: String, docId: String): Result<Unit> {
        var docPath = "users/unknown/$collection/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection(collection).document(docId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun exportBackupJson(
        profile: UserProfile?,
        notes: List<StudyNote>,
        flashcards: List<Flashcard>,
        tasks: List<PlannerTask>,
        progress: List<ChapterProgress>
    ): String {
        val root = JSONObject()
        root.put("version", "4.0")
        root.put("exportedOn", todayIsoDate())
        root.put("displayName", profile?.displayName ?: "")
        root.put("notes", JSONArray().apply {
            notes.forEach { n ->
                put(JSONObject().apply {
                    put("title", n.title)
                    put("subject", n.subject)
                    put("bookId", n.bookId)
                    put("chapterTitle", n.chapterTitle)
                    put("content", n.content)
                    put("noteType", n.noteType)
                    put("bookmarked", n.bookmarked)
                })
            }
        })
        root.put("flashcards", JSONArray().apply {
            flashcards.forEach { f ->
                put(JSONObject().apply {
                    put("subject", f.subject)
                    put("front", f.front)
                    put("back", f.back)
                    put("hint", f.hint)
                })
            }
        })
        root.put("plannerTasks", JSONArray().apply {
            tasks.forEach { t ->
                put(JSONObject().apply {
                    put("title", t.title)
                    put("subject", t.subject)
                    put("taskType", t.taskType)
                    put("dueDate", t.dueDate)
                    put("timeSlot", t.timeSlot)
                    put("completed", t.completed)
                    put("priority", t.priority)
                })
            }
        })
        root.put("chapterProgress", JSONArray().apply {
            progress.forEach { p ->
                put(JSONObject().apply {
                    put("bookId", p.bookId)
                    put("chapterNumber", p.chapterNumber)
                    put("chapterTitle", p.chapterTitle)
                    put("status", p.status)
                    put("completionPercent", p.completionPercent)
                    put("bookmarked", p.bookmarked)
                })
            }
        })
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Result<String> {
        return try {
            requireUserId()
            val root = JSONObject(jsonString)
            require(root.has("version")) { "Invalid backup file: missing version header." }
            var importedCount = 0

            val notesArr = root.optJSONArray("notes") ?: JSONArray()
            for (i in 0 until notesArr.length().coerceAtMost(100)) {
                val obj = notesArr.getJSONObject(i)
                saveNote(
                    existingId = null,
                    title = obj.optString("title", "Imported Note"),
                    subject = obj.optString("subject", "Science"),
                    bookId = obj.optString("bookId", ""),
                    chapterTitle = obj.optString("chapterTitle", ""),
                    content = obj.optString("content", ""),
                    noteType = NoteType.safeFrom(obj.optString("noteType")),
                    bookmarked = obj.optBoolean("bookmarked", false)
                )
                importedCount++
            }
            val fcArr = root.optJSONArray("flashcards") ?: JSONArray()
            for (i in 0 until fcArr.length().coerceAtMost(100)) {
                val obj = fcArr.getJSONObject(i)
                saveFlashcard(
                    existingId = null,
                    subject = obj.optString("subject", "Science"),
                    front = obj.optString("front", ""),
                    back = obj.optString("back", ""),
                    hint = obj.optString("hint", "")
                )
                importedCount++
            }
            val taskArr = root.optJSONArray("plannerTasks") ?: JSONArray()
            for (i in 0 until taskArr.length().coerceAtMost(100)) {
                val obj = taskArr.getJSONObject(i)
                savePlannerTask(
                    existingId = null,
                    title = obj.optString("title", "Imported Task"),
                    subject = obj.optString("subject", "Mathematics"),
                    taskType = TaskType.safeFrom(obj.optString("taskType")),
                    dueDate = obj.optString("dueDate", todayIsoDate()),
                    timeSlot = obj.optString("timeSlot", "17:00"),
                    priority = TaskPriority.safeFrom(obj.optString("priority")),
                    completed = obj.optBoolean("completed", false)
                )
                importedCount++
            }
            val progArr = root.optJSONArray("chapterProgress") ?: JSONArray()
            for (i in 0 until progArr.length().coerceAtMost(100)) {
                val obj = progArr.getJSONObject(i)
                upsertChapterProgress(
                    bookId = obj.optString("bookId", ""),
                    chapterNumber = obj.optInt("chapterNumber", 1),
                    chapterTitle = obj.optString("chapterTitle", ""),
                    status = ChapterStatus.safeFrom(obj.optString("status")),
                    completionPercent = obj.optInt("completionPercent", 0),
                    bookmarked = obj.optBoolean("bookmarked", false)
                )
                importedCount++
            }
            Result.success("Restored $importedCount study items successfully.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("leaderboard").document(uid).delete().await()
            userDoc(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
