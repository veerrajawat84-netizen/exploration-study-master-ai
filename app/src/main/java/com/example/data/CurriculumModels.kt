package com.example.data

data class TextbookBook(
    val id: String,
    val subject: String,
    val title: String,
    val subtitle: String,
    val intro: String,
    val languageTag: String,
    val chapters: List<TextbookChapter>
)

data class TextbookChapter(
    val bookId: String,
    val subject: String,
    val number: Int,
    val unitLabel: String,
    val title: String,
    val introduction: String,
    val explanation: String,
    val keyTopics: List<String>,
    val definitions: List<Pair<String, String>>,
    val shortNotes: List<String>,
    val importantQuestions: List<StudyQA>,
    val fillInBlanks: List<Pair<String, String>>,
    val trueFalse: List<Pair<String, Boolean>>,
    val matchPairs: List<Pair<String, String>>,
    val revisionNotes: List<String>,
    val mcqs: List<QuizQuestion>
)

data class StudyQA(
    val question: String,
    val answer: String,
    val marks: Int, // 1, 2, 3, or 5
    val category: String = "Q&A" // "Important", "Short", "Long", "Q&A"
)

data class QuizQuestion(
    val id: String,
    val subject: String,
    val chapterTitle: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LibraryResource(
    val id: String,
    val subject: String,
    val title: String,
    val category: String, // "Formula Sheet", "Grammar Guide", "Sample Paper", "Revision Sheet", "Worksheet"
    val content: String
)

data class SeedFlashcard(
    val subject: String,
    val front: String,
    val back: String,
    val hint: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
