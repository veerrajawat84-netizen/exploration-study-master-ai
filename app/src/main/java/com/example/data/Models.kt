package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    PARENT("Parent"),
    ADMIN("Admin");

    companion object {
        fun safeFrom(raw: String?): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class ChapterStatus(val label: String, val defaultPercent: Int) {
    NOT_STARTED("Not Started", 0),
    READING("Reading", 35),
    REVISED("Revised", 75),
    MASTERED("Mastered", 100);

    companion object {
        fun safeFrom(raw: String?): ChapterStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NOT_STARTED
    }
}

enum class NoteType(val label: String) {
    PERSONAL("Personal"),
    CHAPTER("Chapter"),
    AI_GENERATED("AI Generated"),
    REVISION("Revision");

    companion object {
        fun safeFrom(raw: String?): NoteType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERSONAL
    }
}

enum class TaskType(val label: String) {
    HOMEWORK("Homework"),
    REVISION("Revision"),
    GOAL("Goal"),
    TIMETABLE("Timetable");

    companion object {
        fun safeFrom(raw: String?): TaskType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: HOMEWORK
    }
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun safeFrom(raw: String?): TaskPriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ExamType(val label: String, val defaultMinutes: Int) {
    DAILY_QUIZ("Daily Quiz", 5),
    CHAPTER_TEST("Chapter Test", 10),
    SUBJECT_TEST("Subject Test", 15),
    WEEKLY_TEST("Weekly Test", 20),
    MONTHLY_TEST("Monthly Test", 30),
    FULL_SYLLABUS("Full Syllabus", 45),
    PRACTICE("Practice Test", 12),
    MOCK("Mock Exam", 40);

    companion object {
        fun safeFrom(raw: String?): ExamType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PRACTICE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Class 8 Explorer",
    val email: String = "",
    val studentClass: String = "Class 8",
    val role: String = "STUDENT",
    val schoolName: String = "",
    val darkMode: Boolean = false,
    val ttsLanguage: String = "en-IN",
    val leaderboardVisible: Boolean = true,
    val streakDays: Int = 1,
    val totalPoints: Int = 0,
    val totalFocusMinutes: Int = 0,
    val lastActiveDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val bookId: String = "",
    val chapterNumber: Int = 1,
    val chapterTitle: String = "",
    val status: String = "NOT_STARTED",
    val completionPercent: Int = 0,
    val bookmarked: Boolean = false,
    val bestScore: Int = 0,
    val attempts: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "Science",
    val bookId: String = "",
    val chapterTitle: String = "",
    val content: String = "",
    val noteType: String = "PERSONAL",
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val subject: String = "Science",
    val front: String = "",
    val back: String = "",
    val hint: String = "",
    val mastered: Boolean = false,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val reviewCount: Int = 0,
    val nextReviewEpoch: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlannerTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "Mathematics",
    val taskType: String = "HOMEWORK",
    val dueDate: String = "",
    val timeSlot: String = "",
    val completed: Boolean = false,
    val priority: String = "MEDIUM",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val examTitle: String = "",
    val examType: String = "DAILY_QUIZ",
    val subject: String = "Science",
    val bookId: String = "",
    val chapterTitle: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 1,
    val percentage: Int = 0,
    val grade: String = "C1",
    val durationSeconds: Int = 0,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val subject: String = "Mathematics",
    val mode: String = "POMODORO",
    val durationMinutes: Int = 25,
    val completed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Notebook(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "Science",
    val colorKey: String = "teal",
    val pageCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionBookmark(
    @DocumentId val id: String = "",
    val subject: String = "Science",
    val chapterTitle: String = "",
    val questionText: String = "",
    val answerText: String = "",
    val marks: Int = 2,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiHistoryEntry(
    @DocumentId val id: String = "",
    val mode: String = "Explain in English",
    val subject: String = "Science",
    val prompt: String = "",
    val response: String = "",
    val language: String = "English",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "GENERAL",
    val authorName: String = "",
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedExam(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "Science",
    val examType: String = "CHAPTER_TEST",
    val durationMinutes: Int = 15,
    val creatorId: String = "",
    val creatorName: String = "",
    val questionsCount: Int = 0,
    val questionsJson: String = "[]",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Explorer",
    val points: Int = 0,
    val streakDays: Int = 0,
    val masteredChapters: Int = 0,
    val badge: String = "Explorer",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
