package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "AiStudyRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AnswerCheckResult(
    val indicativeScore: Int,
    val maxMarks: Int,
    val rubricSummary: String,
    val correctPoints: List<String>,
    val missingPoints: List<String>,
    val grammarFeedback: String,
    val suggestions: List<String>,
    val improvedAnswer: String
)

class AiStudyRepository {

    private val systemPrompt = content {
        text(
            """
            You are Study Master AI, an encouraging, accurate Class 8 NCERT tutor for India (books: Poorvi, Curiosity, Ganita Prakash, Exploring Society: India and Beyond, Malhar, Deepakam).
            Always teach clearly, step by step, suitable for Class 8 learners.
            When asked in Hindi or Hinglish, reply naturally in that language.
            Format answers neatly with headings, bullet points, formulas, and exam-ready tips.
            Never invent textbook quotations or claim AI marks are official school marks.
            """.trimIndent()
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val answerCheckSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "indicativeScore" to Schema.integer(description = "Indicative score out of maxMarks"),
                "maxMarks" to Schema.integer(description = "Maximum marks for the question"),
                "rubricSummary" to Schema.string(description = "Short explanation of how the indicative score was given"),
                "correctPoints" to Schema.array(items = Schema.string(), description = "Accurate points covered by student"),
                "missingPoints" to Schema.array(items = Schema.string(), description = "Important missing points"),
                "grammarFeedback" to Schema.string(description = "Spelling, grammar, and presentation feedback"),
                "suggestions" to Schema.array(items = Schema.string(), description = "Concrete improvement tips"),
                "improvedAnswer" to Schema.string(description = "Model exam-ready answer matching maxMarks")
            )
        )
    }

    private fun createAnswerCheckModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = answerCheckSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryCheckModel by lazy {
        createAnswerCheckModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackCheckModel by lazy {
        createAnswerCheckModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val quizSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string(description = "Clear Class 8 MCQ question"),
                            "options" to Schema.array(items = Schema.string(), description = "Exactly 4 answer choices"),
                            "correctIndex" to Schema.integer(description = "0-based index of the correct option"),
                            "explanation" to Schema.string(description = "Short explanation of why the answer is right")
                        )
                    )
                )
            )
        )
    }

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryQuizModel by lazy {
        createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(AI_TAG, "Primary model transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        history: List<Content>,
        userQuestion: String,
        mode: String,
        language: String,
        onPartial: (String) -> Unit
    ): String {
        val enrichedPrompt = """
            Study Mode: $mode
            Preferred Language: $language
            Student Question: $userQuestion
            
            Give a clear, accurate Class 8 explanation with examples. If explaining difficult English words, include Hindi meaning and simple pronunciation.
        """.trimIndent()

        return runWithFallback { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun solvePhotoQuestion(
        bitmap: Bitmap,
        subject: String,
        language: String,
        followUp: String = "",
        onPartial: (String) -> Unit
    ): String {
        val promptText = buildString {
            appendLine("Subject: $subject | Language: $language")
            appendLine("1. First extract the exact readable question text from this image.")
            appendLine("2. CRITICAL: If the image is blurry, cropped, unreadable, or does not contain a clear educational question, reply starting with 'IMAGE_UNCLEAR:' and explain what the student should retake. Do NOT invent a question.")
            appendLine("3. Otherwise provide a clear Step-by-Step Explanation and clearly label the Final Answer.")
            if (followUp.isNotBlank()) {
                appendLine("Student follow-up note: $followUp")
            }
        }
        val inputContent = content {
            image(bitmap)
            text(promptText)
        }
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateNotes(
        subject: String,
        bookTitle: String,
        chapterTitle: String,
        language: String,
        length: String,
        noteFocus: String,
        onPartial: (String) -> Unit
    ): String {
        val prompt = """
            Create $length study notes for Class 8 NCERT.
            Subject: $subject
            Book: $bookTitle
            Chapter: $chapterTitle
            Focus Type: $noteFocus (e.g. Complete Chapter Notes, Short Notes, Definitions, Formula Sheet, Vocabulary, Exam Revision)
            Language: $language
            
            Include clear headings, bullet points, key definitions, and 3 quick exam-ready tips. Keep it accurate and easy to memorize.
        """.trimIndent()
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun checkAnswer(
        subject: String,
        question: String,
        studentAnswer: String,
        maxMarks: Int
    ): AnswerCheckResult {
        val prompt = """
            Evaluate this Class 8 $subject answer fairly using a transparent marking rubric.
            Question ($maxMarks marks): $question
            Student Answer: $studentAnswer
            
            Note: Indicative score must be between 0 and $maxMarks. Be constructive and encouraging.
        """.trimIndent()
        val rawJson = runWithFallback(primary = primaryCheckModel, fallback = fallbackCheckModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val obj = JSONObject(rawJson)
        val correctArr = obj.optJSONArray("correctPoints")
        val missingArr = obj.optJSONArray("missingPoints")
        val suggArr = obj.optJSONArray("suggestions")
        return AnswerCheckResult(
            indicativeScore = obj.optInt("indicativeScore", 0).coerceIn(0, maxMarks),
            maxMarks = obj.optInt("maxMarks", maxMarks).coerceAtLeast(1),
            rubricSummary = obj.optString("rubricSummary", "Evaluated for accuracy, completeness, and clarity."),
            correctPoints = if (correctArr != null) (0 until correctArr.length()).map { correctArr.getString(it) } else emptyList(),
            missingPoints = if (missingArr != null) (0 until missingArr.length()).map { missingArr.getString(it) } else emptyList(),
            grammarFeedback = obj.optString("grammarFeedback", "Clear phrasing."),
            suggestions = if (suggArr != null) (0 until suggArr.length()).map { suggArr.getString(it) } else emptyList(),
            improvedAnswer = obj.optString("improvedAnswer", "")
        )
    }

    suspend fun generateQuizQuestions(
        subject: String,
        chapterTitle: String,
        count: Int = 5
    ): List<QuizQuestion> {
        val prompt = "Generate $count accurate Class 8 NCERT multiple-choice questions for $subject — Chapter: $chapterTitle. Each question must have exactly 4 distinct options and a valid correctIndex (0..3)."
        val rawJson = runWithFallback(primary = primaryQuizModel, fallback = fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val root = JSONObject(rawJson)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { idx ->
            val q = arr.getJSONObject(idx)
            val optsArr = q.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { optsArr.getString(it) }
            QuizQuestion(
                id = "ai_${System.currentTimeMillis()}_$idx",
                subject = subject,
                chapterTitle = chapterTitle,
                question = q.getString("question"),
                options = opts,
                correctIndex = q.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                explanation = q.optString("explanation", "")
            )
        }
    }
}
