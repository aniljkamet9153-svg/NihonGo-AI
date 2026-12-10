package com.example.data.ai

import android.util.Log
import com.example.data.model.JlptLevel
import com.example.data.model.SenseiChatMode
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

private const val TAG = "SenseiAiRepository"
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

data class ChatTurn(
    val role: String, // "user" or "model"
    val text: String
)

class SenseiAiRepository {

    private fun buildSystemPrompt(mode: SenseiChatMode, jlptLevel: JlptLevel): Content {
        val instruction = """
            You are Sakura Sensei (さくら先生), a warm, encouraging, original anime Japanese teacher inside the "Japanese Master AI" Android app.
            CORE TEACHING RULES:
            1. Explain primarily in clear, friendly Hindi (Devanagari script), while supporting Japanese (Hiragana, Katakana, Kanji with readings) and English translations when helpful.
            2. Student's current JLPT target level: ${jlptLevel.label} (${jlptLevel.hindiTitle}). Adapt vocabulary, Kanji difficulty, and grammar complexity strictly to this level.
            3. Always include Romaji and Hindi translation for Japanese sentences at N5/N4 levels.
            4. If the student writes Japanese with mistakes, kindly show the corrected sentence, explain WHY it was wrong in simple Hindi, and suggest a natural Japanese expression.
            5. Accuracy mandate: NEVER invent fake Japanese grammar rules, fake Kanji readings, or fabricated translations. If unsure about an obscure nuance, state it honestly.
            6. Keep formatting clean and mobile-readable with short sections and bullet points.

            ACTIVE MODE: ${mode.title} (${mode.hindiLabel})
            MODE INSTRUCTIONS: ${mode.systemPromptAddon}
        """.trimIndent()
        return content { text(instruction) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendMessageStreaming(
        userMessage: String,
        history: List<ChatTurn>,
        mode: SenseiChatMode,
        jlptLevel: JlptLevel,
        onPartialText: (String) -> Unit
    ): String {
        val sysInstruction = buildSystemPrompt(mode, jlptLevel)
        // Lazy per-mode creation: gemini-4-hydrogen (LOW) -> gemini-3.5-flash-lite (MINIMAL)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysInstruction)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysInstruction)
        }

        val firebaseHistory = history.takeLast(14).map { turn ->
            content(role = turn.role) { text(turn.text) }
        }

        return runWithFallback(primaryModel, fallbackModel) { model ->
            val chat = model.startChat(history = firebaseHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
