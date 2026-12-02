package com.example.data.ai

import android.util.Log
import com.example.data.model.PlanTier
import com.example.data.model.Workspace
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

sealed interface AiStreamEvent {
    data class Chunk(val accumulated: String) : AiStreamEvent
    data class Completed(
        val fullText: String,
        val modelUsed: String,
        val estimatedTokens: Long,
        val estimatedCostIdr: Long
    ) : AiStreamEvent
}

data class StructuredCaptionSuggestion(
    val caption: String,
    val hashtags: String,
    val bestPostingWindow: String,
    val strategyNote: String
)

data class SentimentResult(
    val sentiment: String,
    val confidence: Double,
    val rationale: String
)

sealed class AiQuotaDecision {
    data class Allowed(
        val isPaidPayg: Boolean,
        val modelId: String,
        val estimatedCostIdr: Long
    ) : AiQuotaDecision()

    data class Blocked(val reason: String) : AiQuotaDecision()
}

interface PublifyAiProvider {
    fun evaluateQuota(workspace: Workspace, preferPaidModel: Boolean): AiQuotaDecision
    fun streamMarketingAssistant(prompt: String, modelId: String): Flow<AiStreamEvent>
    suspend fun generateStructuredCaption(
        topic: String,
        platforms: List<String>,
        tone: String,
        languageCode: String,
        modelId: String
    ): Result<StructuredCaptionSuggestion>

    suspend fun classifySentiment(text: String): Result<SentimentResult>
}

class FirebaseGeminiAiService : PublifyAiProvider {

    private val defaultModel by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val fastLiteModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite")
    }

    private val captionSchema = Schema.obj(
        properties = mapOf(
            "caption" to Schema.string("Engaging social media post caption"),
            "hashtags" to Schema.string("Space-separated relevant hashtags"),
            "bestPostingWindow" to Schema.string("Recommended posting window"),
            "strategyNote" to Schema.string("Brief strategic marketing rationale")
        )
    )

    private val structuredCaptionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = captionSchema
            }
        )
    }

    private val sentimentSchema = Schema.obj(
        properties = mapOf(
            "sentiment" to Schema.enumeration(
                values = listOf("POSITIVE", "NEUTRAL", "NEGATIVE"),
                description = "Overall sentiment classification"
            ),
            "confidence" to Schema.double("Confidence between 0.0 and 1.0"),
            "rationale" to Schema.string("Short explanation of the sentiment classification")
        )
    )

    private val sentimentModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sentimentSchema
            }
        )
    }

    override fun evaluateQuota(workspace: Workspace, preferPaidModel: Boolean): AiQuotaDecision {
        val tier = PlanTier.entries.firstOrNull { it.name == workspace.planTier } ?: PlanTier.FREE
        val hasFreeQuota = workspace.aiQuotaUsed < workspace.aiQuotaLimit

        // Never silently switch a free request to a paid provider
        if (!preferPaidModel) {
            return if (hasFreeQuota) {
                AiQuotaDecision.Allowed(
                    isPaidPayg = false,
                    modelId = "gemini-3.8-flash",
                    estimatedCostIdr = 0L
                )
            } else if (tier.supportsPayg && workspace.paygEnabled && workspace.paygSpentIdr + 250L <= workspace.paygCapIdr) {
                AiQuotaDecision.Blocked(
                    "Free workspace AI quota (${workspace.aiQuotaUsed}/${workspace.aiQuotaLimit}) exhausted. Explicitly select PAYG mode to use paid AI capacity."
                )
            } else {
                AiQuotaDecision.Blocked(
                    "Monthly AI quota reached (${workspace.aiQuotaUsed}/${workspace.aiQuotaLimit}). Upgrade plan or enable authorized PAYG on Business/Enterprise."
                )
            }
        }

        if (!tier.supportsPayg) {
            return AiQuotaDecision.Blocked("PAYG AI models are only available on Business and Enterprise plans.")
        }
        if (!workspace.paygEnabled) {
            return AiQuotaDecision.Blocked("PAYG is disabled by default. Enable and authorize a monthly cap in Billing & PAYG first.")
        }
        val estimatedCost = 250L
        if (workspace.paygSpentIdr + estimatedCost > workspace.paygCapIdr) {
            return AiQuotaDecision.Blocked(
                "Monthly PAYG spending cap reached (Rp ${workspace.paygSpentIdr} / Rp ${workspace.paygCapIdr})."
            )
        }
        return AiQuotaDecision.Allowed(
            isPaidPayg = true,
            modelId = "gemini-3.8-flash",
            estimatedCostIdr = estimatedCost
        )
    }

    override fun streamMarketingAssistant(prompt: String, modelId: String): Flow<AiStreamEvent> = flow {
        val selectedModel = if (modelId == "gemini-3.5-flash-lite") fastLiteModel else defaultModel
        val buffer = StringBuilder()
        withTimeout(60_000L) {
            selectedModel.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text.orEmpty()
                if (text.isNotEmpty()) {
                    buffer.append(text)
                    emit(AiStreamEvent.Chunk(buffer.toString()))
                }
            }
        }
        val finalResult = buffer.toString().trim()
        if (finalResult.isEmpty()) {
            throw IllegalStateException("AI model returned an empty response.")
        }
        val estTokens = (prompt.length + finalResult.length) / 4L
        emit(
            AiStreamEvent.Completed(
                fullText = finalResult,
                modelUsed = modelId,
                estimatedTokens = estTokens.coerceAtLeast(1L),
                estimatedCostIdr = 0L
            )
        )
    }

    override suspend fun generateStructuredCaption(
        topic: String,
        platforms: List<String>,
        tone: String,
        languageCode: String,
        modelId: String
    ): Result<StructuredCaptionSuggestion> {
        return try {
            val prompt = buildString {
                append("You are Publify's senior social media strategist. ")
                append("Generate a platform-ready social media caption, relevant hashtags, best posting window, and brief strategy note. ")
                append("Topic: $topic. ")
                append("Target platforms: ${platforms.joinToString(", ").ifBlank { "Instagram, LinkedIn" }}. ")
                append("Tone: $tone. Language code: $languageCode.")
            }
            val response = withTimeout(60_000L) {
                structuredCaptionModel.generateContent(prompt)
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty JSON response from Gemini.")
            val json = JSONObject(rawJson)
            Result.success(
                StructuredCaptionSuggestion(
                    caption = json.getString("caption"),
                    hashtags = json.getString("hashtags"),
                    bestPostingWindow = json.getString("bestPostingWindow"),
                    strategyNote = json.getString("strategyNote")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Structured caption generation timed out", e)
            Result.failure(IllegalStateException("AI request timed out after 60 seconds. Please retry.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Structured caption generation failed", e)
            Result.failure(e)
        }
    }

    override suspend fun classifySentiment(text: String): Result<SentimentResult> {
        return try {
            val response = withTimeout(45_000L) {
                sentimentModel.generateContent(
                    "Classify the sentiment of this social media interaction as POSITIVE, NEUTRAL, or NEGATIVE. Text: $text"
                )
            }
            val rawJson = response.text ?: throw IllegalStateException("Empty sentiment JSON response.")
            val json = JSONObject(rawJson)
            val label = json.optString("sentiment", "NEUTRAL").uppercase()
            val normalized = if (label in listOf("POSITIVE", "NEUTRAL", "NEGATIVE")) label else "NEUTRAL"
            Result.success(
                SentimentResult(
                    sentiment = normalized,
                    confidence = json.optDouble("confidence", 0.75).coerceIn(0.0, 1.0),
                    rationale = json.optString("rationale", "AI-assisted interpretation.")
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Sentiment classification failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "PublifyAiService"
    }
}
