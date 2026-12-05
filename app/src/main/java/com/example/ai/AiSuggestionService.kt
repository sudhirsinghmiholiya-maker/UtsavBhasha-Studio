package com.example.ai

import android.util.Log
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "AiSuggestionService"

data class SuggestedPosterCopy(
    val title: String,
    val message: String,
    val isFromCloudAi: Boolean
)

class AiSuggestionService {

    private val bundleSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(
                description = "Crisp poster headline (3 to 7 words) in the exact requested Indian language script."
            ),
            "subline" to Schema.string(
                description = "Supporting poster sub-line or tagline (10 to 22 words) in the exact requested Indian language script."
            ),
            "whatsappCaption" to Schema.string(
                description = "Ready-to-paste WhatsApp caption with 2-4 relevant hashtags and emojis in the requested language."
            )
        )
    )

    private val firebaseModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = bundleSchema
            }
        )
    }

    suspend fun generatePosterBundle(
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory,
        shopOrOwnerName: String,
        variationIndex: Int,
        customApiKey: String,
        preferredModel: String,
        useFirebaseCloudAi: Boolean
    ): GeneratedPosterBundle {
        val cleanKey = customApiKey.trim()
        val cleanModel = preferredModel.trim().ifEmpty { "gemini-3.8-flash" }

        // Priority 1: Optional User-Entered Gemini API Key via REST API
        if (cleanKey.isNotEmpty()) {
            val restResult = callGeminiRestApi(
                apiKey = cleanKey,
                modelName = cleanModel,
                topic = topic,
                language = language,
                tone = tone,
                category = category,
                shopOrOwnerName = shopOrOwnerName,
                variationIndex = variationIndex
            )
            if (restResult != null) {
                return restResult
            }
            // Seamless fallback to Built-in Smart AI Engine
            return BuiltInAiEngine.generate(
                topic = topic,
                language = language,
                tone = tone,
                category = category,
                shopOrOwnerName = shopOrOwnerName,
                variationIndex = variationIndex
            ).copy(
                sourceLabel = "Gemini API unavailable — used Built-in Smart AI (${language.nativeName})",
                usedFallback = true
            )
        }

        // Priority 2: Optional Firebase AI Logic Cloud Mode (keyless App Check)
        if (useFirebaseCloudAi) {
            val firebaseResult = callFirebaseAiLogic(
                topic = topic,
                language = language,
                tone = tone,
                category = category,
                shopOrOwnerName = shopOrOwnerName,
                variationIndex = variationIndex
            )
            if (firebaseResult != null) {
                return firebaseResult
            }
            return BuiltInAiEngine.generate(
                topic = topic,
                language = language,
                tone = tone,
                category = category,
                shopOrOwnerName = shopOrOwnerName,
                variationIndex = variationIndex
            ).copy(
                sourceLabel = "Cloud AI unavailable — used Built-in Smart AI (${language.nativeName})",
                usedFallback = true
            )
        }

        // Priority 3 (Default): Zero-Cost Built-in Smart AI Engine (Always works offline & online)
        return BuiltInAiEngine.generate(
            topic = topic,
            language = language,
            tone = tone,
            category = category,
            shopOrOwnerName = shopOrOwnerName,
            variationIndex = variationIndex
        )
    }

    private fun buildPrompt(
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory,
        shopOrOwnerName: String,
        variationIndex: Int
    ): String = buildString {
        appendLine("You are UtsavBhasha Studio's Indian creative copywriter.")
        appendLine("Write natural, culturally authentic copy strictly in ${language.englishName} (${language.nativeName}) script.")
        appendLine("Tone: ${tone.label}. Category: ${category.name}.")
        if (tone == AiTone.FUN_SHAYARI) {
            appendLine("Style note: Craft a warm, witty, poetic 2-line Shayari or rhythmic couplet with playful desi charm.")
        }
        appendLine("Topic / Idea: ${topic.trim().ifEmpty { "Festive greeting or local promotion" }}")
        if (shopOrOwnerName.isNotBlank()) {
            appendLine("Sender / Shop Name: $shopOrOwnerName")
        }
        appendLine("Variation seed: #$variationIndex (generate a fresh, distinct angle from previous variants).")
        appendLine("Return ONLY valid JSON with keys: headline (3-7 words, short enough to fit on a poster), subline (10-22 words), whatsappCaption (ready-to-paste WhatsApp caption with relevant emojis and 3 hashtags in ${language.englishName}).")
    }

    private suspend fun callFirebaseAiLogic(
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory,
        shopOrOwnerName: String,
        variationIndex: Int
    ): GeneratedPosterBundle? {
        return try {
            val prompt = buildPrompt(topic, language, tone, category, shopOrOwnerName, variationIndex)
            val response = withTimeout(45_000L) {
                firebaseModel.generateContent(prompt)
            }
            val jsonText = response.text?.trim() ?: return null
            parseBundleJson(
                jsonText = jsonText,
                sourceLabel = "Gemini Cloud AI • ${language.nativeName}"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase AI Logic fallback triggered: ${e.localizedMessage}")
            null
        }
    }

    private suspend fun callGeminiRestApi(
        apiKey: String,
        modelName: String,
        topic: String,
        language: StudioLanguage,
        tone: AiTone,
        category: TemplateCategory,
        shopOrOwnerName: String,
        variationIndex: Int
    ): GeneratedPosterBundle? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val prompt = buildPrompt(topic, language, tone, category, shopOrOwnerName, variationIndex)
            val safeModel = modelName.replace(Regex("[^a-zA-Z0-9._-]"), "")
            val endpoint = URL("https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent")

            connection = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }

            val requestBody = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("responseMimeType", "application/json")
                        put("temperature", 0.9)
                    }
                )
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(requestBody.toString())
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "Gemini REST API returned HTTP $code")
                return@withContext null
            }

            val responseText = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            val root = JSONObject(responseText)
            val candidateText = root
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?.trim()
                ?: return@withContext null

            parseBundleJson(
                jsonText = candidateText,
                sourceLabel = "Gemini API ($safeModel) • ${language.nativeName}"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gemini REST API fallback triggered: ${e.localizedMessage}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseBundleJson(jsonText: String, sourceLabel: String): GeneratedPosterBundle? {
        return try {
            val clean = jsonText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val json = JSONObject(clean)
            val headline = json.optString("headline").trim()
            val subline = json.optString("subline").trim()
            val caption = json.optString("whatsappCaption").trim()
            if (headline.isBlank() || subline.isBlank()) {
                null
            } else {
                GeneratedPosterBundle(
                    headline = headline,
                    subline = subline,
                    whatsappCaption = caption.ifBlank { "$headline\n\n$subline" },
                    sourceLabel = sourceLabel,
                    usedFallback = false
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse AI JSON response", e)
            null
        }
    }

    fun generateOfflineSuggestion(
        topic: String,
        language: StudioLanguage,
        category: TemplateCategory,
        variationIndex: Int = 0
    ): SuggestedPosterCopy {
        val bundle = BuiltInAiEngine.generate(
            topic = topic,
            language = language,
            tone = when (category) {
                TemplateCategory.GREETINGS -> AiTone.FRIENDLY
                TemplateCategory.FESTIVALS -> AiTone.FESTIVE
                TemplateCategory.BUSINESS -> AiTone.PROMOTIONAL
                TemplateCategory.INVITATIONS -> AiTone.FORMAL
            },
            category = category,
            shopOrOwnerName = "",
            variationIndex = variationIndex
        )
        return SuggestedPosterCopy(
            title = bundle.headline,
            message = bundle.subline,
            isFromCloudAi = false
        )
    }
}
