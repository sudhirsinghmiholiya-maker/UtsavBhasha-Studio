package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

enum class DesignSizeUnit(
    val id: String,
    val shortLabel: String,
    val labelHindi: String
) {
    FEET("ft", "ft", "फीट (ft)"),
    INCHES("in", "in", "इंच (in)"),
    PIXELS("px", "px", "पिक्सेल (px)");

    companion object {
        fun fromId(id: String?): DesignSizeUnit =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: FEET
    }
}

enum class DesignFormatGroup(
    val id: String,
    val label: String,
    val hindiLabel: String
) {
    FLEX_BANNER("flex", "Flex Banner", "फ्लेक्स बैनर"),
    CARDS("cards", "Cards & Print", "कार्ड व प्रिंट"),
    SOCIAL_ADS("social", "Ads & Social", "ऐड व सोशल")
}

data class FlexSizePreset(
    val id: String,
    val group: DesignFormatGroup,
    val label: String,
    val subtitle: String,
    val width: Float,
    val height: Float,
    val unit: DesignSizeUnit
) {
    fun toDimensions(): CustomPrintDimensions = CustomPrintDimensions(width, height, unit)
}

object FlexSizePresets {
    val all = listOf(
        // Flex Banner Presets
        FlexSizePreset("flex_6x3", DesignFormatGroup.FLEX_BANNER, "6 × 3 ft", "दुकान बैनर", 6f, 3f, DesignSizeUnit.FEET),
        FlexSizePreset("flex_8x4", DesignFormatGroup.FLEX_BANNER, "8 × 4 ft", "बड़ा फ्लेक्स", 8f, 4f, DesignSizeUnit.FEET),
        FlexSizePreset("flex_10x4", DesignFormatGroup.FLEX_BANNER, "10 × 4 ft", "शॉप बोर्ड", 10f, 4f, DesignSizeUnit.FEET),
        FlexSizePreset("flex_12x6", DesignFormatGroup.FLEX_BANNER, "12 × 6 ft", "होर्डिंग", 12f, 6f, DesignSizeUnit.FEET),
        FlexSizePreset("flex_standee_3x6", DesignFormatGroup.FLEX_BANNER, "3 × 6 ft", "स्टैंडी", 3f, 6f, DesignSizeUnit.FEET),
        FlexSizePreset("flex_stage_10x8", DesignFormatGroup.FLEX_BANNER, "10 × 8 ft", "स्टेज बैकड्रॉप", 10f, 8f, DesignSizeUnit.FEET),

        // Visiting, Wedding & Print Cards
        FlexSizePreset("card_visiting", DesignFormatGroup.CARDS, "3.5 × 2 in", "विज़िटिंग कार्ड", 3.5f, 2f, DesignSizeUnit.INCHES),
        FlexSizePreset("card_wedding", DesignFormatGroup.CARDS, "5 × 7 in", "शादी / इनवाइट", 5f, 7f, DesignSizeUnit.INCHES),
        FlexSizePreset("card_a5_flyer", DesignFormatGroup.CARDS, "5.8 × 8.3 in", "A5 फ़्लायर", 5.8f, 8.3f, DesignSizeUnit.INCHES),

        // Business Ads & Social Media
        FlexSizePreset("social_square", DesignFormatGroup.SOCIAL_ADS, "1:1 Square", "1080×1080 px", 1080f, 1080f, DesignSizeUnit.PIXELS),
        FlexSizePreset("social_portrait", DesignFormatGroup.SOCIAL_ADS, "4:5 Portrait", "1080×1350 px", 1080f, 1350f, DesignSizeUnit.PIXELS),
        FlexSizePreset("social_story", DesignFormatGroup.SOCIAL_ADS, "9:16 Story", "1080×1920 px", 1080f, 1920f, DesignSizeUnit.PIXELS),
        FlexSizePreset("social_banner", DesignFormatGroup.SOCIAL_ADS, "16:9 Banner", "1920×1080 px", 1920f, 1080f, DesignSizeUnit.PIXELS)
    )

    fun byGroup(group: DesignFormatGroup): List<FlexSizePreset> = all.filter { it.group == group }
    fun defaultFlex(): FlexSizePreset = all.first { it.id == "flex_8x4" }
}

data class CustomPrintDimensions(
    val width: Float,
    val height: Float,
    val unit: DesignSizeUnit
) {
    fun isValid(): Boolean {
        if (!width.isFinite() || !height.isFinite()) return false
        return when (unit) {
            DesignSizeUnit.FEET -> width in 0.5f..100f && height in 0.5f..100f
            DesignSizeUnit.INCHES -> width in 1f..600f && height in 1f..600f
            DesignSizeUnit.PIXELS -> width in 200f..12000f && height in 200f..12000f
        }
    }

    fun aspectRatio(): Float {
        val safeW = width.coerceAtLeast(0.1f)
        val safeH = height.coerceAtLeast(0.1f)
        return (safeW / safeH).coerceIn(0.25f, 4.0f)
    }

    /**
     * Converts any real-world ft / in / px size into safe, sharp export pixel dimensions
     * preserving the exact aspect ratio while preventing Android Bitmap OutOfMemoryError.
     */
    fun toSafeRenderPixels(maxSidePx: Int = 2400, minSidePx: Int = 320): Pair<Int, Int> {
        val safeMax = maxSidePx.coerceIn(720, 2560)
        val ratio = aspectRatio()
        val rawW: Float
        val rawH: Float
        if (unit == DesignSizeUnit.PIXELS) {
            val scale = if (max(width, height) > safeMax) {
                safeMax.toFloat() / max(width, height)
            } else {
                1f
            }
            rawW = (width * scale).coerceAtLeast(minSidePx.toFloat())
            rawH = (height * scale).coerceAtLeast(minSidePx.toFloat())
        } else if (ratio >= 1f) {
            rawW = safeMax.toFloat()
            rawH = (safeMax / ratio).coerceAtLeast(minSidePx.toFloat())
        } else {
            rawH = safeMax.toFloat()
            rawW = (safeMax * ratio).coerceAtLeast(minSidePx.toFloat())
        }
        return rawW.roundToInt().coerceIn(minSidePx, safeMax) to
            rawH.roundToInt().coerceIn(minSidePx, safeMax)
    }

    fun formattedSize(): String {
        val wStr = formatDimNumber(width)
        val hStr = formatDimNumber(height)
        return "$wStr × $hStr ${unit.shortLabel}"
    }

    fun formattedRatio(): String {
        val r = aspectRatio()
        val roundedTwo = ((r * 100f).roundToInt()) / 100f
        return when {
            abs(r - 1f) < 0.02f -> "1:1"
            abs(r - 2f) < 0.03f -> "2:1"
            abs(r - 0.5f) < 0.03f -> "1:2"
            abs(r - 2.5f) < 0.04f -> "2.5:1"
            abs(r - 1.777f) < 0.04f -> "16:9"
            abs(r - 0.5625f) < 0.03f -> "9:16"
            abs(r - 0.8f) < 0.03f -> "4:5"
            abs(r - 1.75f) < 0.03f -> "7:4"
            r >= 1f -> "${formatDimNumber(roundedTwo)}:1"
            else -> "1:${formatDimNumber(((1f / r) * 100f).roundToInt() / 100f)}"
        }
    }

    fun displayBadge(maxSidePx: Int = 2400): String {
        val (pxW, pxH) = toSafeRenderPixels(maxSidePx)
        return "${formattedSize()} (${formattedRatio()}) • ${pxW}×${pxH} px"
    }

    companion object {
        private fun formatDimNumber(v: Float): String {
            val rounded = v.roundToInt()
            return if (abs(v - rounded) < 0.01f) {
                rounded.toString()
            } else {
                String.format(Locale.US, "%.1f", v)
            }
        }
    }
}

data class AiDesignBlueprint(
    val badge: String,
    val title: String,
    val message: String,
    val offerStamp: String = "",
    val ctaBannerText: String = "",
    val originalPriceStrike: String = "",
    val offerPrice: String = "",
    val discountTag: String = "",
    val productItems: List<ProductOfferItem> = emptyList(),
    val themeId: String = "kumkum_gold",
    val fontStyle: PosterFontStyle = PosterFontStyle.MODERN_BOLD,
    val backdropStyle: PosterBackdropStyle = PosterBackdropStyle.MINIMAL_BORDER,
    val category: TemplateCategory = TemplateCategory.BUSINESS,
    val recommendedWidth: Float = 8f,
    val recommendedHeight: Float = 4f,
    val recommendedUnit: DesignSizeUnit = DesignSizeUnit.FEET,
    val whatsappCaption: String = "",
    val assistantNote: String = ""
) {
    fun toPosterDraft(
        brandKit: BrandKitProfile,
        showWatermark: Boolean,
        dimensionsOverride: CustomPrintDimensions? = null,
        maxSidePx: Int = 2400
    ): PosterDraft {
        val dims = dimensionsOverride?.takeIf { it.isValid() }
            ?: CustomPrintDimensions(recommendedWidth, recommendedHeight, recommendedUnit)
                .takeIf { it.isValid() }
            ?: FlexSizePresets.defaultFlex().toDimensions()
        val (pxW, pxH) = dims.toSafeRenderPixels(maxSidePx = maxSidePx)
        val resolvedTheme = PosterThemes.findById(themeId).id
        return PosterDraft(
            templateId = "ai_custom_${System.currentTimeMillis()}",
            category = category,
            badge = badge.trim().ifBlank { "SPECIAL OFFER" },
            title = title.trim().ifBlank { brandKit.brandName.ifBlank { "आपका नया डिज़ाइन" } },
            message = message.trim(),
            ownerOrShopName = brandKit.brandName.trim(),
            phone = brandKit.phone.trim(),
            addressOrTagline = brandKit.addressOrTagline.trim(),
            photoUri = brandKit.logoUri?.takeIf { it.isNotBlank() },
            themeId = resolvedTheme,
            fontStyle = fontStyle,
            backdropStyle = backdropStyle,
            aspectRatio = PosterAspectRatio.CUSTOM,
            showWatermark = showWatermark,
            customWidthPx = pxW,
            customHeightPx = pxH,
            isBrandKitApplied = brandKit.isConfigured,
            logoPlaceholderLabel = brandKit.logoPlaceholderLabel.ifBlank { null },
            logoPlaceholderIcon = brandKit.logoPlaceholderIcon,
            offerStamp = offerStamp.trim(),
            textScale = PosterTextScale.STANDARD,
            ctaBannerText = ctaBannerText.trim(),
            originalPriceStrike = originalPriceStrike.trim(),
            offerPrice = offerPrice.trim(),
            discountTag = discountTag.trim(),
            productItems = productItems.take(4)
        )
    }
}

data class AiDesignerChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sizeBadge: String? = null
)

object AiDesignerQuotaPolicy {
    const val FREE_DAILY_LIMIT = 2

    fun todayKey(epochMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun usedTodayCount(
        savedDateKey: String,
        savedUsedCount: Int,
        todayKey: String = todayKey()
    ): Int = if (savedDateKey == todayKey) savedUsedCount.coerceAtLeast(0) else 0

    fun remainingDesigns(
        isPaidPlan: Boolean,
        savedDateKey: String,
        savedUsedCount: Int,
        todayKey: String = todayKey()
    ): Int {
        if (isPaidPlan) return Int.MAX_VALUE
        val used = usedTodayCount(savedDateKey, savedUsedCount, todayKey)
        return (FREE_DAILY_LIMIT - used).coerceAtLeast(0)
    }

    fun canGenerate(
        isPaidPlan: Boolean,
        savedDateKey: String,
        savedUsedCount: Int,
        todayKey: String = todayKey()
    ): Boolean = isPaidPlan || remainingDesigns(false, savedDateKey, savedUsedCount, todayKey) > 0
}
