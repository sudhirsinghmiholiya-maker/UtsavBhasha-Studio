package com.example.model

/**
 * Controls which user audience(s) are currently LIVE in the app.
 * Verified Admin can always inspect and test both roles regardless of rollout mode.
 */
enum class AppRolloutAudienceMode(
    val id: String,
    val shortLabel: String,
    val descriptionHindi: String,
    val allowCustomerPublic: Boolean,
    val allowPrinterPublic: Boolean
) {
    BOTH_LIVE(
        id = "both",
        shortLabel = "Customer + Printer दोनों LIVE",
        descriptionHindi = "पुराना पूरा सेटअप: लॉगिन और ऐप में ग्राहक (Customer) व प्रिंट ऑपरेटर (Printer) दोनों विकल्प चालू हैं।",
        allowCustomerPublic = true,
        allowPrinterPublic = true
    ),
    CUSTOMER_ONLY(
        id = "cust",
        shortLabel = "केवल Customer LIVE",
        descriptionHindi = "अभी सिर्फ़ Customer ऐप लाइव है — Print Operator लॉगिन व शॉप रजिस्ट्रेशन पब्लिक से छिपे रहेंगे।",
        allowCustomerPublic = true,
        allowPrinterPublic = false
    ),
    PRINTER_ONLY(
        id = "op",
        shortLabel = "केवल Printer LIVE",
        descriptionHindi = "अभी सिर्फ़ Print Operator / पार्टनर मोड लाइव है — नए लॉगिन पर प्रिंटर फ्लो मुख्य रूप से दिखेगा।",
        allowCustomerPublic = false,
        allowPrinterPublic = true
    );

    companion object {
        fun fromId(id: String?): AppRolloutAudienceMode =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: BOTH_LIVE
    }
}

/**
 * Per-plan toggleable feature flags controlled live by Admin.
 * Default bitmasks strictly preserve the existing decided plan entitlements.
 */
enum class PlanFeatureFlag(
    val bit: Int,
    val shortCode: String,
    val labelHindi: String,
    val detailHindi: String
) {
    WATERMARK_FREE(
        bit = 0,
        shortCode = "wm",
        labelHindi = "वॉटरमार्क-फ्री HD",
        detailHindi = "पोस्टर व कार्ड बिना ऐप वॉटरमार्क के डाउनलोड"
    ),
    AD_FREE(
        bit = 1,
        shortCode = "ad",
        labelHindi = "100% Ad-Free",
        detailHindi = "बैनर व अन्य सभी विज्ञापन बंद"
    ),
    HD_REELS(
        bit = 2,
        shortCode = "rl",
        labelHindi = "30fps HD रील",
        detailHindi = "एनिमेटेड MP4 वीडियो रील एक्सपोर्ट"
    ),
    MULTI_BRAND(
        bit = 3,
        shortCode = "br",
        labelHindi = "4-शॉप ब्रांड किट",
        detailHindi = "4 बिज़नेस प्रोफ़ाइल + अनलिमिटेड Drafts"
    ),
    AI_UNLIMITED(
        bit = 4,
        shortCode = "ai",
        labelHindi = "अनलिमिटेड AI डिज़ाइन",
        detailHindi = "डेली फ्री लिमिट के बिना AI कॉपी/डिज़ाइन"
    ),
    BULK_CREATE(
        bit = 5,
        shortCode = "bk",
        labelHindi = "Bulk Create (3–10)",
        detailHindi = "एक क्लिक में 3–10 पोस्टर एक साथ बनाएँ"
    ),
    ULTRA_HD(
        bit = 6,
        shortCode = "hd",
        labelHindi = "2160px Print HD",
        detailHindi = "कस्टम हाई-रिज़ॉल्यूशन 2160px एक्सपोर्ट"
    ),
    PRINT_STUDIO(
        bit = 7,
        shortCode = "ps",
        labelHindi = "5× Pro Print Studio",
        detailHindi = "Preflight, Gang Sheet PDF व कोट कैलकुलेटर"
    );

    val mask: Int get() = 1 shl bit
}

data class PlanFeatureMatrix(
    val tierMasks: Map<SubscriptionPlanTier, Int> = defaultMasks
) {
    fun maskFor(tier: SubscriptionPlanTier): Int =
        tierMasks[tier] ?: defaultMaskFor(tier)

    fun isFeatureEnabled(tier: SubscriptionPlanTier, feature: PlanFeatureFlag): Boolean =
        (maskFor(tier) and feature.mask) != 0

    fun withFeatureEnabled(
        tier: SubscriptionPlanTier,
        feature: PlanFeatureFlag,
        enabled: Boolean
    ): PlanFeatureMatrix {
        val current = maskFor(tier)
        val next = if (enabled) current or feature.mask else current and feature.mask.inv()
        return copy(tierMasks = tierMasks + (tier to next))
    }

    fun enabledCount(tier: SubscriptionPlanTier): Int =
        PlanFeatureFlag.entries.count { isFeatureEnabled(tier, it) }

    fun isDefault(): Boolean =
        SubscriptionPlanTier.entries.all { maskFor(it) == defaultMaskFor(it) }

    /**
     * Compact encoding stored inside AdminGlobalConfigState.extraFlagsJson under key "pfm".
     * Returns empty string when equal to defaults to save Firestore field budget.
     */
    fun encodeCompact(): String {
        if (isDefault()) return ""
        return SubscriptionPlanTier.entries.joinToString(",") { tier ->
            val code = tierCode(tier)
            val hex = maskFor(tier).toString(16).padStart(2, '0')
            "$code:$hex"
        }
    }

    companion object {
        private val defaultFreeMask = 0
        private val defaultStarterMask =
            PlanFeatureFlag.WATERMARK_FREE.mask or PlanFeatureFlag.AI_UNLIMITED.mask
        private val defaultStandardMask =
            PlanFeatureFlag.WATERMARK_FREE.mask or
                PlanFeatureFlag.AD_FREE.mask or
                PlanFeatureFlag.HD_REELS.mask or
                PlanFeatureFlag.MULTI_BRAND.mask or
                PlanFeatureFlag.AI_UNLIMITED.mask
        private val defaultAllMask =
            PlanFeatureFlag.entries.fold(0) { acc, flag -> acc or flag.mask }

        val defaultMasks: Map<SubscriptionPlanTier, Int> = mapOf(
            SubscriptionPlanTier.FREE to defaultFreeMask,
            SubscriptionPlanTier.TRIAL_297 to defaultAllMask,
            SubscriptionPlanTier.STARTER to defaultStarterMask,
            SubscriptionPlanTier.STANDARD to defaultStandardMask,
            SubscriptionPlanTier.PRO_BUNDLE to defaultAllMask
        )

        val DEFAULT: PlanFeatureMatrix = PlanFeatureMatrix(defaultMasks)

        fun defaultMaskFor(tier: SubscriptionPlanTier): Int = defaultMasks[tier] ?: 0

        private fun tierCode(tier: SubscriptionPlanTier): String = when (tier) {
            SubscriptionPlanTier.FREE -> "f"
            SubscriptionPlanTier.TRIAL_297 -> "t"
            SubscriptionPlanTier.STARTER -> "s"
            SubscriptionPlanTier.STANDARD -> "d"
            SubscriptionPlanTier.PRO_BUNDLE -> "p"
        }

        private fun tierFromCode(code: String): SubscriptionPlanTier? = when (code.lowercase()) {
            "f" -> SubscriptionPlanTier.FREE
            "t" -> SubscriptionPlanTier.TRIAL_297
            "s" -> SubscriptionPlanTier.STARTER
            "d" -> SubscriptionPlanTier.STANDARD
            "p" -> SubscriptionPlanTier.PRO_BUNDLE
            else -> null
        }

        fun decodeCompact(raw: String?): PlanFeatureMatrix {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isBlank()) return DEFAULT
            val next = defaultMasks.toMutableMap()
            trimmed.split(",").forEach { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val tier = tierFromCode(parts[0].trim())
                    val mask = parts[1].trim().toIntOrNull(16)
                    if (tier != null && mask != null) {
                        next[tier] = mask and defaultAllMask
                    }
                }
            }
            return PlanFeatureMatrix(next)
        }
    }
}
