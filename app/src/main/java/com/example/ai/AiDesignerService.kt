package com.example.ai

import android.util.Log
import com.example.model.AiDesignBlueprint
import com.example.model.BrandKitProfile
import com.example.model.CustomPrintDimensions
import com.example.model.DesignSizeUnit
import com.example.model.PosterBackdropStyle
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
import com.example.model.ProductOfferItem
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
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
import org.json.JSONObject

private const val TAG = "AiDesignerService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiDesignerService {

    private val themeIds = PosterThemes.all.map { it.id }

    private val productItemSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Product or service name in target language"),
            "originalPrice" to Schema.string(description = "Original price with currency symbol or empty"),
            "offerPrice" to Schema.string(description = "Discounted offer price with currency symbol")
        ),
        optionalProperties = listOf("originalPrice")
    )

    private val designSchema = Schema.obj(
        properties = mapOf(
            "badge" to Schema.string(description = "Short top badge (1-3 words), e.g., BUMPER SALE, GRAND OPENING, शुभ विवाह"),
            "title" to Schema.string(description = "Bold main headline (2-7 words) suitable for flex banner/card/ad"),
            "message" to Schema.string(description = "Clear body copy or tagline (8-26 words) with key details"),
            "offerStamp" to Schema.string(description = "Short highlight stamp like 40% OFF, फ्री डिलीवरी, NEW ARRIVAL, or empty"),
            "ctaBannerText" to Schema.string(description = "Strong call-to-action line with phone/visit prompt, or empty"),
            "originalPriceStrike" to Schema.string(description = "Optional strikethrough MRP price, or empty"),
            "offerPrice" to Schema.string(description = "Optional featured offer price, or empty"),
            "discountTag" to Schema.string(description = "Optional short discount badge like 30% OFF, or empty"),
            "productItems" to Schema.array(
                items = productItemSchema,
                description = "Up to 4 rate-list items if user asks for rate card/menu/multiple offers, else empty array"
            ),
            "themeId" to Schema.enumeration(
                values = themeIds,
                description = "Best matching color theme ID for the design"
            ),
            "fontStyle" to Schema.enumeration(
                values = listOf("classic", "modern_bold"),
                description = "Use classic for wedding/invitation/traditional, modern_bold for flex/sales/ads"
            ),
            "backdropStyle" to Schema.enumeration(
                values = listOf("mandala", "banner", "minimal"),
                description = "mandala for festive/royal/wedding, banner for festive diya promo, minimal for clean business/flex/cards"
            ),
            "category" to Schema.enumeration(
                values = listOf("greetings", "festivals", "business", "invitations"),
                description = "Design category"
            ),
            "recommendedWidth" to Schema.double(description = "Recommended width in recommendedUnit"),
            "recommendedHeight" to Schema.double(description = "Recommended height in recommendedUnit"),
            "recommendedUnit" to Schema.enumeration(
                values = listOf("ft", "in", "px"),
                description = "Unit: ft for flex/hoardings/standees, in for cards/flyers, px for social/digital ads"
            ),
            "whatsappCaption" to Schema.string(description = "Ready-to-share caption with 2-4 hashtags"),
            "assistantNote" to Schema.string(description = "Short 1-line friendly explanation of the design in user's language")
        ),
        optionalProperties = listOf(
            "offerStamp",
            "ctaBannerText",
            "originalPriceStrike",
            "offerPrice",
            "discountTag",
            "productItems"
        )
    )

    private val systemPrompt = content {
        text(
            "You are UtsavBhasha AI Designer — an expert print, flex banner, visiting card, wedding invitation, " +
                "and social ad designer for Indian flex-printing shops and global small businesses. " +
                "Always output clean structured JSON matching the schema. " +
                "Match the user's requested language accurately (default Hindi Devanagari if user writes in Hindi/Hinglish unless they ask for English or another language). " +
                "Keep flex banner titles punchy, high-impact, and legible from a distance."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = designSchema
        maxOutputTokens = 4096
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
                TRANSIENT_SERVER_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        preferEconomyModel: Boolean = false,
        block: suspend (GenerativeModel) -> T
    ): T {
        if (preferEconomyModel) {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
        }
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
            Log.w(TAG, "Primary model transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateDesignBlueprint(
        userRequest: String,
        targetLanguage: StudioLanguage,
        requestedDimensions: CustomPrintDimensions,
        brandKit: BrandKitProfile,
        previousBlueprint: AiDesignBlueprint? = null,
        preferEconomyModel: Boolean = false
    ): AiDesignBlueprint {
        val promptText = buildString {
            appendLine("Target script/language: ${targetLanguage.nativeName} (${targetLanguage.englishName}).")
            appendLine("Requested print/canvas size: ${requestedDimensions.formattedSize()} (ratio ${requestedDimensions.formattedRatio()}).")
            if (brandKit.brandName.isNotBlank()) {
                appendLine("Saved brand/shop name: ${brandKit.brandName}")
            }
            if (brandKit.phone.isNotBlank()) {
                appendLine("Saved phone: ${brandKit.phone}")
            }
            if (brandKit.addressOrTagline.isNotBlank()) {
                appendLine("Saved address/tagline: ${brandKit.addressOrTagline}")
            }
            if (previousBlueprint != null) {
                appendLine()
                appendLine("Current design to modify (keep unchanged details unless user asks to change):")
                appendLine("- badge: ${previousBlueprint.badge}")
                appendLine("- title: ${previousBlueprint.title}")
                appendLine("- message: ${previousBlueprint.message}")
                appendLine("- offerStamp: ${previousBlueprint.offerStamp}")
                appendLine("- ctaBannerText: ${previousBlueprint.ctaBannerText}")
                appendLine("- themeId: ${previousBlueprint.themeId}")
                appendLine("- fontStyle: ${previousBlueprint.fontStyle.id}")
                appendLine("- backdropStyle: ${previousBlueprint.backdropStyle.id}")
                appendLine("- category: ${previousBlueprint.category.id}")
                appendLine("- originalPriceStrike: ${previousBlueprint.originalPriceStrike}")
                appendLine("- offerPrice: ${previousBlueprint.offerPrice}")
                appendLine("- discountTag: ${previousBlueprint.discountTag}")
                appendLine()
                appendLine("User refinement instruction: ${userRequest.trim()}")
            } else {
                appendLine()
                appendLine("User design request: ${userRequest.trim()}")
            }
        }

        val jsonText = runWithFallback(preferEconomyModel = preferEconomyModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptText).collect { chunk ->
                chunk.text?.let { buffer.append(it) }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty design response. Please try again.")
        }

        return parseBlueprintJson(jsonText, requestedDimensions)
    }

    internal fun parseBlueprintJson(
        rawJson: String,
        fallbackDims: CustomPrintDimensions
    ): AiDesignBlueprint {
        val obj = JSONObject(rawJson)
        val items = mutableListOf<ProductOfferItem>()
        val itemsArr = obj.optJSONArray("productItems")
        if (itemsArr != null) {
            for (i in 0 until minOf(itemsArr.length(), 4)) {
                val itemObj = itemsArr.optJSONObject(i) ?: continue
                val name = itemObj.optString("name").trim()
                val offer = itemObj.optString("offerPrice").trim()
                val original = itemObj.optString("originalPrice").trim()
                if (name.isNotBlank() || offer.isNotBlank()) {
                    items.add(ProductOfferItem(name = name, originalPrice = original, offerPrice = offer))
                }
            }
        }

        val themeIdRaw = obj.optString("themeId").trim()
        val validThemeId = PosterThemes.findById(themeIdRaw).id

        val fontStyle = when (obj.optString("fontStyle").trim().lowercase()) {
            "classic" -> PosterFontStyle.CLASSIC
            else -> PosterFontStyle.MODERN_BOLD
        }
        val backdropStyle = when (obj.optString("backdropStyle").trim().lowercase()) {
            "mandala" -> PosterBackdropStyle.MANDALA_FRAME
            "banner" -> PosterBackdropStyle.FESTIVE_BANNER
            else -> PosterBackdropStyle.MINIMAL_BORDER
        }
        val category = when (obj.optString("category").trim().lowercase()) {
            "greetings" -> TemplateCategory.GREETINGS
            "festivals" -> TemplateCategory.FESTIVALS
            "invitations" -> TemplateCategory.INVITATIONS
            else -> TemplateCategory.BUSINESS
        }

        val recUnit = DesignSizeUnit.fromId(obj.optString("recommendedUnit", fallbackDims.unit.id))
        val recW = obj.optDouble("recommendedWidth", fallbackDims.width.toDouble()).toFloat()
            .takeIf { it.isFinite() && it > 0f } ?: fallbackDims.width
        val recH = obj.optDouble("recommendedHeight", fallbackDims.height.toDouble()).toFloat()
            .takeIf { it.isFinite() && it > 0f } ?: fallbackDims.height

        return AiDesignBlueprint(
            badge = obj.optString("badge").trim().ifBlank { "SPECIAL OFFER" },
            title = obj.optString("title").trim().ifBlank { "नया कस्टम डिज़ाइन" },
            message = obj.optString("message").trim(),
            offerStamp = obj.optString("offerStamp").trim(),
            ctaBannerText = obj.optString("ctaBannerText").trim(),
            originalPriceStrike = obj.optString("originalPriceStrike").trim(),
            offerPrice = obj.optString("offerPrice").trim(),
            discountTag = obj.optString("discountTag").trim(),
            productItems = items,
            themeId = validThemeId,
            fontStyle = fontStyle,
            backdropStyle = backdropStyle,
            category = category,
            recommendedWidth = recW,
            recommendedHeight = recH,
            recommendedUnit = recUnit,
            whatsappCaption = obj.optString("whatsappCaption").trim(),
            assistantNote = obj.optString("assistantNote").trim()
        )
    }
}
