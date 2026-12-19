package com.example.data.ai

import android.util.Log
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.model.QuizCategory
import com.example.model.QuizDifficulty
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "NaadQuizAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GroundedQuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sourceId: String,
    val sourceCitation: String,
    val playableSwaraTokens: String = ""
)

class NaadQuizAiService {
    private val quizQuestionSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "Question prompt in the requested language."),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 distinct answer choices."
            ),
            "correctIndex" to Schema.integer(description = "0-based index (0 to 3) of the strictly verified correct option."),
            "explanation" to Schema.string(description = "Concise pedagogical explanation referencing the verified source."),
            "sourceId" to Schema.string(description = "Exact sourceId copied verbatim from the provided authorized sources."),
            "playableSwaraTokens" to Schema.string(
                description = "Optional semicolon-separated swara tokens (devanagari|roman|semitone|durationMs) copied from an authorized source when helpful for Raag Recognition or Music Notation.",
                nullable = true
            )
        ),
        optionalProperties = listOf("playableSwaraTokens")
    )

    private val quizListSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = quizQuestionSchema,
                description = "Generated ABGMV practice questions grounded strictly in the authorized sources."
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are an academic Hindustani classical vocal music examiner for Akhil Bharatiya Gandharva Mahavidyalaya Mandal (ABGMV).
            STRICT GROUNDING RULES (ZERO HALLUCINATION):
            1. Every single question MUST be grounded strictly in the authorized ABGMV source records supplied in the prompt.
            2. Every question MUST include the exact `sourceId` string copied verbatim from one of the supplied source records.
            3. Validate that `correctIndex` (0..3) matches the exact factual truth in that `sourceId` record.
            4. Never invent unverified ragas, thaats, or historical dates not present in the supplied records.
            5. For Raag Recognition or Music Notation categories, copy `arohTokens` or `pakadTokens` verbatim into `playableSwaraTokens` when relevant so students can audition the phrase, without giving away the answer inside the question text if the question asks to identify the phrase.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizListSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateGroundedQuiz(
        category: QuizCategory,
        difficulty: QuizDifficulty,
        questionCount: Int,
        approvedLevelOrder: Int,
        language: NaadLanguage,
        authorizedSources: List<CurriculumItemEntity>
    ): Result<List<GroundedQuizQuestion>> {
        if (authorizedSources.isEmpty()) {
            return Result.failure(IllegalStateException("No authorized ABGMV sources available for this level."))
        }

        val sourceById = authorizedSources.associateBy { it.sourceId }
        val langName = when (language) {
            NaadLanguage.EN -> "English only (use Roman swara names like Sa, Re, Ga, Ma', Pa, Dha, Ni — do not repeat in Devanagari)"
            NaadLanguage.MR -> "Marathi (Devanagari script only — do not repeat in English/Roman)"
        }

        val sourcesBlock = authorizedSources.joinToString("\n---\n") { item ->
            buildString {
                appendLine("sourceId: ${item.sourceId}")
                appendLine("sourceCitation: ${item.sourceCitation}")
                appendLine("pillar: ${item.pillar} | levelOrder: ${item.levelOrder} | topic: ${item.raagOrTopic}")
                appendLine("titleEn: ${item.titleEn}")
                appendLine("factsEn: ${item.bodyEn}")
                if (item.arohTokens.isNotBlank()) appendLine("arohTokens: ${item.arohTokens}")
                if (item.avrohTokens.isNotBlank()) appendLine("avrohTokens: ${item.avrohTokens}")
                if (item.pakadTokens.isNotBlank()) appendLine("pakadTokens: ${item.pakadTokens}")
                if (item.taalBolGrid.isNotBlank()) appendLine("taalBolGrid: ${item.taalBolGrid}")
            }
        }

        val prompt = """
            Generate exactly $questionCount multiple-choice practice questions.
            Category: ${category.labelEn}
            Difficulty: ${difficulty.labelEn}
            Student Approved ABGMV Level: $approvedLevelOrder (only test concepts up to this level).
            Output Language: $langName.

            Authorized Curriculum Sources:
            $sourcesBlock
        """.trimIndent()

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty response."))
            }

            val root = JSONObject(rawJson)
            val arr = root.getJSONArray("questions")
            val parsed = mutableListOf<GroundedQuizQuestion>()

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val sourceId = obj.optString("sourceId", "").trim()
                val matchedSource = sourceById[sourceId] ?: continue
                val optsArr = obj.optJSONArray("options") ?: JSONArray()
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.filter { it.isNotBlank() }
                if (opts.size < 2) continue
                val correctIdx = obj.optInt("correctIndex", 0)
                if (correctIdx !in opts.indices) continue

                val questionText = obj.optString("question", "").trim()
                val explanation = obj.optString("explanation", "").trim()
                if (questionText.isBlank() || explanation.isBlank()) continue

                val playable = obj.optString("playableSwaraTokens", "").let {
                    if (it == "null") "" else it
                }

                parsed.add(
                    GroundedQuizQuestion(
                        id = "q_${System.currentTimeMillis()}_$i",
                        question = questionText,
                        options = opts,
                        correctIndex = correctIdx,
                        explanation = explanation,
                        sourceId = matchedSource.sourceId,
                        sourceCitation = matchedSource.sourceCitation,
                        playableSwaraTokens = playable
                    )
                )
            }

            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("Generated quiz items could not be verified against authorized ABGMV sources. Please try again."))
            } else {
                Result.success(parsed.take(questionCount))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Quiz generation timed out after fallback attempt", e)
            Result.failure(IllegalStateException("Quiz generation timed out. Check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Grounded quiz generation failed", e)
            Result.failure(e)
        }
    }
}
