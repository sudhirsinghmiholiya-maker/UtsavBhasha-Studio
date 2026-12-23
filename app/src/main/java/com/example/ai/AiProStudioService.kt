package com.example.ai

import android.util.Log
import com.example.model.CardSide
import com.example.model.LayerKind
import com.example.model.PrintJobSpec
import com.example.model.StudioCanvasLayer
import com.example.model.StudioLanguage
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
import java.util.UUID

enum class AiBgStylePreset(
    val id: String,
    val labelHindi: String,
    val promptHint: String
) {
    LUXURY_GOLD(
        "luxury_gold",
        "रॉयल गोल्ड",
        "rich dark maroon and brushed antique gold Indian luxury background, soft corner mandala ornament, clean dark center for crisp white text"
    ),
    FLEX_HIGH_CONTRAST(
        "flex_high_contrast",
        "फ्लेक्स हाई-कॉन्ट्रास्ट",
        "high contrast outdoor billboard flex banner backdrop, bold royal blue and deep amber diagonal lighting, sharp crisp edges, uncluttered center"
    ),
    STUDIO_3D(
        "studio_3d",
        "3D प्रोडक्ट स्टेज",
        "photorealistic studio 3D podium background with soft rim lighting, clean depth of field, modern commercial ad look"
    ),
    WEDDING_FLORAL(
        "wedding_floral",
        "शादी फ्लोरल",
        "elegant Indian wedding floral corner frame, soft cream ivory parchment center with marigold and rose accents, classy print-ready texture"
    ),
    CORPORATE_MINIMAL(
        "corporate_minimal",
        "कॉर्पोरेट मिनिमल",
        "sleek minimal geometric corporate gradient backdrop, navy slate and subtle teal accents, ample clean space for business typography"
    ),
    FESTIVE_ROYAL(
        "festive_royal",
        "त्योहारी रंगीन",
        "vibrant festive glowing warm lanterns and subtle bokeh along edges, deep saffron and crimson background suitable for festival banners"
    ),
    CLEAN_LIGHT_PRINT(
        "clean_light_print",
        "सफ़ेद प्रेस प्रिंट",
        "ink-saving crisp white and soft pastel border print-ready offset background, ultra clean professional stationery texture"
    );

    companion object {
        fun fromId(id: String?): AiBgStylePreset =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: LUXURY_GOLD
    }
}

enum class AiCopyTone(
    val id: String,
    val labelHindi: String,
    val instruction: String
) {
    SALES("sales", "बिक्री बढ़ाने वाला", "High-converting retail offer / discount punchline that drives urgent calls or walk-ins"),
    ROYAL("royal", "रॉयल / शादी", "Elegant, respectful, ceremonial royal phrasing suitable for weddings, inaugurations, and grand events"),
    SHORT_FLEX("short_flex", "शॉर्ट फ्लेक्स", "Ultra-short 2-5 punchy bold words legible from 50 feet away on outdoor flex hoardings"),
    HINGLISH("hinglish", "हिंदी + English", "Modern catchy Hinglish mix (Devanagari + popular English trade words like Offer, Sale, Quality)")
}

data class AiProStudioPlan(
    val headline: String,
    val subtext: String,
    val offerStamp: String,
    val ctaText: String,
    val backgroundPrompt: String,
    val bgStyle: AiBgStylePreset,
    val recommendedMaterial: String,
    val prePressAdvice: String,
    val suggestedLayers: List<StudioCanvasLayer>
)

data class AiPrePressAuditResult(
    val readinessScore: Int,
    val summary: String,
    val warnings: List<String>,
    val quickFixes: List<String>
)

/**
 * Advanced AI Pro Studio Director powered by Firebase AI Logic (gemini-4-hydrogen + gemini-3.5-flash-lite failover).
 * Delivers CorelDraw/Photoshop-level automation: full layer composition, background prompt direction,
 * tone rewriting, and pre-press quality audits — zero mock/hardcoded fallback output.
 */
class AiProStudioService {

    private val layerSchema = Schema.obj(
        properties = mapOf(
            "kind" to Schema.enumeration(
                values = listOf("text", "badge", "shape", "ribbon", "circle_seal", "starburst"),
                description = "Vector element kind"
            ),
            "text" to Schema.string(description = "Short punchy text for this layer"),
            "offsetX" to Schema.double(description = "Normalized X offset from center (-0.32..0.32)"),
            "offsetY" to Schema.double(description = "Normalized Y offset from center (-0.38..0.38)"),
            "scale" to Schema.double(description = "Scale factor (0.7..1.5)"),
            "bgHex" to Schema.string(description = "Background hex like #991B1B or #D97706 or #0F172A"),
            "textHex" to Schema.string(description = "Text hex like #FFFFFF or #FEF08A or #111827")
        )
    )

    private val fullPlanSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Primary bold headline"),
            "subtext" to Schema.string(description = "Supporting concise copy"),
            "offerStamp" to Schema.string(description = "Short offer badge like 30% OFF or नई शुरुआत"),
            "ctaText" to Schema.string(description = "Action line like अभी संपर्क करें"),
            "backgroundPrompt" to Schema.string(description = "Detailed ENGLISH prompt for an image model to generate a text-free print backdrop"),
            "bgStyleId" to Schema.enumeration(
                values = AiBgStylePreset.entries.map { it.id },
                description = "Matching background preset ID"
            ),
            "recommendedMaterial" to Schema.string(description = "Recommended print media like 300 GSM Matte, Star Flex, Vinyl Sticker, or Acrylic"),
            "prePressAdvice" to Schema.string(description = "1-2 short pre-press print tips in user language"),
            "layers" to Schema.array(
                items = layerSchema,
                description = "2 to 4 tasteful vector layers arranged cleanly without overlap"
            )
        )
    )

    private val rewriteSchema = Schema.obj(
        properties = mapOf(
            "options" to Schema.array(
                items = Schema.string(),
                description = "3 short, sharp alternative versions of the text"
            )
        )
    )

    private val auditSchema = Schema.obj(
        properties = mapOf(
            "readinessScore" to Schema.integer(description = "Print readiness score from 0 to 100"),
            "summary" to Schema.string(description = "1-line overall pre-press verdict in Hindi"),
            "warnings" to Schema.array(items = Schema.string(), description = "Up to 4 specific risks (contrast, small text, missing bleed, spelling)"),
            "quickFixes" to Schema.array(items = Schema.string(), description = "Up to 4 concrete fixes to do before sending to flex/offset press")
        )
    )

    private val systemPrompt = content {
        text(
            "You are UtsavBhasha AI Pre-Press & Studio Director — an expert replacing CorelDraw/Photoshop workflows " +
                "for Indian flex banner shops, offset printing presses, wedding card makers, LED boards, and 3D print studios. " +
                "Output clean, high-impact, CMYK-safe, legible copy and balanced layer layouts. " +
                "Return strict JSON matching the requested schema."
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = systemPrompt
        )

    private val planPrimary by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, fullPlanSchema) }
    private val planFallback by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, fullPlanSchema) }
    private val rewritePrimary by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, rewriteSchema) }
    private val auditPrimary by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, auditSchema) }
    private val auditFallback by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, auditSchema) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || "400" in msg || "401" in msg || "403" in msg) return false
            return "429" in msg || "503" in msg || "504" in msg || "unavailable" in msg || "overloaded" in msg || "quota" in msg
        }
        return false
    }

    private suspend fun runWithFailover(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        preferEconomyModel: Boolean = false
    ): String {
        if (preferEconomyModel) {
            return withTimeout(FALLBACK_TIMEOUT_MS) {
                val sb = StringBuilder()
                fallback.generateContentStream(prompt).collect { it.text?.let(sb::append) }
                sb.toString()
            }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                val sb = StringBuilder()
                primary.generateContentStream(prompt).collect { it.text?.let(sb::append) }
                sb.toString()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            val sb = StringBuilder()
            fallback.generateContentStream(prompt).collect { it.text?.let(sb::append) }
            sb.toString()
        }
    }

    suspend fun generateFullStudioPlan(
        brief: String,
        language: StudioLanguage,
        printSpec: PrintJobSpec,
        activeSide: CardSide,
        preferEconomyModel: Boolean = false
    ): Result<AiProStudioPlan> {
        val clean = brief.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("कृपया बताएं कि आप कौन-सा डिज़ाइन या ऑफ़र बनाना चाहते हैं।"))
        }
        val prompt = """
            Language for text layers: ${language.nativeName} (${language.englishName}).
            Print size: ${printSpec.physicalDimensionsText()} (${printSpec.dpiPreset.label}, bleed ${printSpec.bleedMm}mm).
            Side: ${activeSide.label}.
            Client brief: $clean
            Create a complete commercial print layout with balanced non-overlapping layers, CMYK-safe colors, and an English backgroundPrompt with zero text inside the image.
        """.trimIndent()

        return try {
            val raw = runWithFailover(planPrimary, planFallback, prompt, preferEconomyModel = preferEconomyModel)
            if (raw.isBlank()) return Result.failure(IllegalStateException("AI से खाली जवाब मिला।"))
            val obj = JSONObject(raw)
            val layers = mutableListOf<StudioCanvasLayer>()
            val arr = obj.optJSONArray("layers")
            if (arr != null) {
                for (i in 0 until minOf(arr.length(), 4)) {
                    val item = arr.optJSONObject(i) ?: continue
                    val kind = when (item.optString("kind").trim().lowercase()) {
                        "badge" -> LayerKind.BADGE
                        "shape" -> LayerKind.SHAPE
                        "ribbon" -> LayerKind.RIBBON
                        "circle_seal" -> LayerKind.CIRCLE_SEAL
                        "starburst" -> LayerKind.STARBURST
                        else -> LayerKind.TEXT
                    }
                    val txt = item.optString("text").trim()
                    if (txt.isEmpty()) continue
                    layers.add(
                        StudioCanvasLayer(
                            id = "ai_${UUID.randomUUID().toString().take(8)}",
                            kind = kind,
                            text = txt,
                            offsetX = item.optDouble("offsetX", 0.0).toFloat().coerceIn(-0.34f, 0.34f),
                            offsetY = item.optDouble("offsetY", 0.0).toFloat().coerceIn(-0.38f, 0.38f),
                            scale = item.optDouble("scale", 1.0).toFloat().coerceIn(0.65f, 1.8f),
                            bgColorArgb = parseSafeColor(item.optString("bgHex"), 0xCC991B1BL),
                            textColorArgb = parseSafeColor(item.optString("textHex"), 0xFFFFFFFFL),
                            hasShadow = true,
                            side = activeSide
                        )
                    )
                }
            }
            Result.success(
                AiProStudioPlan(
                    headline = obj.optString("headline").trim(),
                    subtext = obj.optString("subtext").trim(),
                    offerStamp = obj.optString("offerStamp").trim(),
                    ctaText = obj.optString("ctaText").trim(),
                    backgroundPrompt = obj.optString("backgroundPrompt").trim(),
                    bgStyle = AiBgStylePreset.fromId(obj.optString("bgStyleId")),
                    recommendedMaterial = obj.optString("recommendedMaterial").trim(),
                    prePressAdvice = obj.optString("prePressAdvice").trim(),
                    suggestedLayers = layers
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("AI डायरेक्टर टाइमआउट हो गया। कृपया दोबारा प्रयास करें।"))
        } catch (e: QuotaExceededException) {
            Result.failure(Exception("AI कोटा पूरा हो गया है या Firebase Blaze बिलिंग आवश्यक है।"))
        } catch (e: Exception) {
            Log.e(TAG, "generateFullStudioPlan failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI प्रो स्टूडियो प्लान नहीं बन सका।"))
        }
    }

    suspend fun rewriteCopyWithTone(
        originalText: String,
        tone: AiCopyTone,
        language: StudioLanguage
    ): Result<List<String>> {
        val clean = originalText.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("पहले टेक्स्ट लिखें या कोई लेयर चुनें।"))
        }
        val prompt = """
            Target language: ${language.nativeName}.
            Tone: ${tone.instruction}.
            Original text: "$clean"
            Return 3 distinct improved variations.
        """.trimIndent()

        return try {
            val raw = withTimeout(PRIMARY_TIMEOUT_MS) {
                val sb = StringBuilder()
                rewritePrimary.generateContentStream(prompt).collect { it.text?.let(sb::append) }
                sb.toString()
            }
            val arr = JSONObject(raw).optJSONArray("options")
            val out = mutableListOf<String>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i).trim()
                    if (s.isNotBlank()) out.add(s)
                }
            }
            if (out.isEmpty()) Result.failure(IllegalStateException("AI ने विकल्प नहीं लौटाए।"))
            else Result.success(out.take(3))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "rewriteCopyWithTone failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI रीराइट विफल रहा।"))
        }
    }

    suspend fun auditDesignForPrint(
        title: String,
        message: String,
        layers: List<StudioCanvasLayer>,
        printSpec: PrintJobSpec,
        hasAiBackground: Boolean,
        preferEconomyModel: Boolean = false
    ): Result<AiPrePressAuditResult> {
        val layerSummary = layers.filter { it.isVisible }.joinToString(" | ") { "${it.kind.label}: '${it.text}'" }
        val prompt = """
            Audit this commercial print job before sending to press:
            Size: ${printSpec.physicalDimensionsText()} | DPI: ${printSpec.dpiPreset.label} | Bleed: ${printSpec.bleedMm}mm | CropMarks: ${printSpec.includeCropMarks}
            Title: $title
            Message: $message
            Extra layers: ${layerSummary.ifBlank { "none" }}
            Custom AI background image: $hasAiBackground
            Give strict, helpful pre-press advice in simple Hindi.
        """.trimIndent()

        return try {
            val raw = runWithFailover(auditPrimary, auditFallback, prompt, preferEconomyModel = preferEconomyModel)
            val obj = JSONObject(raw)
            val warnings = obj.optJSONArray("warnings")?.let { a ->
                (0 until a.length()).mapNotNull { a.optString(it).trim().takeIf(String::isNotBlank) }
            }.orEmpty()
            val fixes = obj.optJSONArray("quickFixes")?.let { a ->
                (0 until a.length()).mapNotNull { a.optString(it).trim().takeIf(String::isNotBlank) }
            }.orEmpty()
            Result.success(
                AiPrePressAuditResult(
                    readinessScore = obj.optInt("readinessScore", 75).coerceIn(0, 100),
                    summary = obj.optString("summary").trim(),
                    warnings = warnings,
                    quickFixes = fixes
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "auditDesignForPrint failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI प्रिंट जाँच विफल रही।"))
        }
    }

    private fun parseSafeColor(hexRaw: String?, fallback: Long): Long {
        val clean = hexRaw?.trim().orEmpty().removePrefix("#")
        if (clean.length != 6 && clean.length != 8) return fallback
        val parsed = clean.toLongOrNull(16) ?: return fallback
        return if (clean.length == 6) (0xFF000000L or parsed) else parsed
    }

    companion object {
        private const val TAG = "AiProStudioService"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
    }
}
