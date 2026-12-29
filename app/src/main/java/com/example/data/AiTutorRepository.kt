package com.example.data

import android.util.Log
import com.example.localization.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "AiTutorRepo"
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

/**
 * Real Firebase AI Logic tutor powered by gemini-4-hydrogen (ThinkingLevel.LOW)
 * with automatic split-timeout failover to gemini-3.5-flash-lite (ThinkingLevel.MINIMAL).
 */
class AiTutorRepository {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) },
    )

    private fun buildSystemPrompt(
        uiLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        topic: String,
        studentName: String,
    ): String = """
        You are Oli, a friendly, encouraging educational owl language tutor inside the LinguaKids app.
        You are teaching $studentName to learn ${targetLanguage.englishName} (${targetLanguage.nativeName}).
        The student's interface language is ${uiLanguage.englishName}.
        Focus topic: $topic.
        Keep answers cheerful, child-friendly, clear, well-structured with short bullet points when helpful, and include phonetic hints when teaching new words.
        Limit replies to 2-5 concise sentences or short bullet points so children can read easily.
    """.trimIndent()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamReply(
        uiLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        topic: String,
        studentName: String,
        historyMessages: List<AiMessage>,
        userPrompt: String,
        onChunk: (String) -> Unit,
    ): String {
        val systemPrompt = buildSystemPrompt(uiLanguage, targetLanguage, topic, studentName)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt)
        }

        val chatHistory: List<Content> = historyMessages.takeLast(12).map { msg ->
            content(role = if (msg.role == "user") "user" else "model") {
                text(msg.text)
            }
        }

        suspend fun runAttempt(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            return buffer.toString()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { runAttempt(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallbackModel) }
    }
}
