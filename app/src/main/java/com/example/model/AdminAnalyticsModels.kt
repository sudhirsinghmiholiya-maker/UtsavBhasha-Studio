package com.example.model

object AdminAccessPolicy {
    const val ADMIN_EMAIL = "sudhirsinghmiholiya@gmail.com"

    fun isVerifiedAdmin(email: String?, isEmailVerified: Boolean): Boolean {
        val normalized = email?.trim().orEmpty()
        return isEmailVerified && normalized.equals(ADMIN_EMAIL, ignoreCase = true)
    }
}

enum class GlobalMarketMode(
    val id: String,
    val label: String,
    val shortLabel: String
) {
    AUTO(
        id = "auto",
        label = "Auto-Detect (India/Value → INR, Strong → USD)",
        shortLabel = "Auto-Detect"
    ),
    INR_ONLY(
        id = "inr_only",
        label = "Manual INR Only (सभी यूज़र्स को ₹ INR)",
        shortLabel = "INR Only"
    ),
    USD_ONLY(
        id = "usd_only",
        label = "Manual USD Only (सभी यूज़र्स को $ USD)",
        shortLabel = "USD Only"
    );

    companion object {
        fun fromId(id: String?): GlobalMarketMode =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: AUTO
    }
}

enum class GlobalAppOperatingMode(
    val id: String,
    val shortLabel: String,
    val descriptionHindi: String
) {
    NORMAL(
        id = "normal",
        shortLabel = "Normal Mode",
        descriptionHindi = "हर यूज़र को उसके अपने प्लान (Free / Starter / Paid) के हिसाब से फीचर्स और ऐड दिखेंगे।"
    ),
    PROMO_FREE_ALL(
        id = "free_all",
        shortLabel = "Free Promo (सभी को Pro)",
        descriptionHindi = "ऑफ़र मोड: सभी यूज़र्स के लिए बिना वॉटरमार्क, अनलिमिटेड AI और Ad-Free अनुभव तुरंत चालू।"
    ),
    MAINTENANCE(
        id = "maintenance",
        shortLabel = "Maintenance Mode",
        descriptionHindi = "सभी यूज़र्स को ऊपर सूचना बैनर दिखेगा और नया अपडेट या रखरखाव स्थिति तुरंत लागू होगी।"
    );

    companion object {
        fun fromId(id: String?): GlobalAppOperatingMode =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: NORMAL
    }
}

enum class AudienceFreeMode(
    val id: String,
    val shortLabel: String,
    val descriptionHindi: String,
    val customerFree: Boolean,
    val operatorFree: Boolean
) {
    BOTH_PAID(
        id = "both_paid",
        shortLabel = "दोनों पेड",
        descriptionHindi = "ग्राहक और प्रिंटर — दोनों के लिए सामान्य पेड प्लान व नियम लागू रहेंगे।",
        customerFree = false,
        operatorFree = false
    ),
    CUSTOMER_ONLY_FREE(
        id = "customer_free",
        shortLabel = "केवल Customer फ्री",
        descriptionHindi = "केवल ग्राहकों के लिए Pro, AI और Ad-Free चालू — प्रिंटर्स के लिए स्टूडियो पेड रहेगा।",
        customerFree = true,
        operatorFree = false
    ),
    OPERATOR_ONLY_FREE(
        id = "operator_free",
        shortLabel = "केवल Printer फ्री",
        descriptionHindi = "केवल प्रिंटर्स के लिए 5× Pro Studio फ्री — ग्राहकों के लिए पेड प्लान लागू रहेंगे।",
        customerFree = false,
        operatorFree = true
    ),
    BOTH_FREE(
        id = "both_free",
        shortLabel = "दोनों फ्री",
        descriptionHindi = "ग्राहक और प्रिंटर — दोनों के लिए सभी Pro फीचर्स, AI और 5× Studio पूरी तरह फ्री।",
        customerFree = true,
        operatorFree = true
    );

    companion object {
        fun fromFlags(customerFree: Boolean, operatorFree: Boolean): AudienceFreeMode = when {
            customerFree && operatorFree -> BOTH_FREE
            customerFree -> CUSTOMER_ONLY_FREE
            operatorFree -> OPERATOR_ONLY_FREE
            else -> BOTH_PAID
        }
    }
}

data class AdminGlobalConfigState(
    val bannerAdsEnabled: Boolean = true,
    val aiGeneratorEnabled: Boolean = true,
    val freeTrialEnabled: Boolean = true,
    val maintenanceBannerEnabled: Boolean = false,
    val announcementBannerText: String = "",
    val merchantUpiId: String = "",
    val dodoUsdPaymentId: String = "",
    val planPricingJson: String = "",
    val marketMode: String = GlobalMarketMode.AUTO.id,
    val extraFlagsJson: String = "",
    val updatedByEmail: String = "",
    val updatedAtMillis: Long = 0L,
    val hasRemoteDoc: Boolean = false
) {
    fun parsedPricingOverrides(): AdminPricingOverrides =
        AdminPricingOverrides.decodeCompact(planPricingJson)

    fun resolvedMarketMode(): GlobalMarketMode =
        GlobalMarketMode.fromId(marketMode)

    fun resolveEffectivePricingRegion(
        deviceDetected: PricingRegion,
        adminPreviewOverride: PricingRegion?,
        isAdminVerified: Boolean
    ): PricingRegion {
        if (isAdminVerified && adminPreviewOverride != null) {
            return adminPreviewOverride
        }
        return when (resolvedMarketMode()) {
            GlobalMarketMode.INR_ONLY -> PricingRegion.INDIA_INR
            GlobalMarketMode.USD_ONLY -> PricingRegion.GLOBAL_USD
            GlobalMarketMode.AUTO -> deviceDetected
        }
    }

    fun dodoVerifyEndpointUrl(): String {
        val raw = parseFlatStringJson(extraFlagsJson)["verifyUrl"].orEmpty().trim()
        return if (isValidVerifyEndpointUrl(raw)) raw else ""
    }

    fun withDodoVerifyEndpointUrl(url: String): AdminGlobalConfigState {
        val trimmed = url.trim()
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (trimmed.isBlank()) {
            map.remove("verifyUrl")
        } else {
            map["verifyUrl"] = trimmed
        }
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun parsedAdControl(): AdControlConfig {
        val raw = parseFlatStringJson(extraFlagsJson)["adCfg"]
        val parsed = AdControlConfig.decodeCompact(raw)
        return parsed.copy(masterAdsEnabled = bannerAdsEnabled && parsed.masterAdsEnabled)
    }

    fun withAdControl(adConfig: AdControlConfig): AdminGlobalConfigState {
        val sanitized = adConfig.sanitized()
        val encoded = sanitized.encodeCompact()
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (encoded.isBlank()) {
            map.remove("adCfg")
        } else {
            map["adCfg"] = encoded
        }
        return copy(
            bannerAdsEnabled = sanitized.masterAdsEnabled,
            extraFlagsJson = encodeFlatStringJson(map).take(2000)
        )
    }

    fun resolvedAppOperatingMode(): GlobalAppOperatingMode {
        val raw = parseFlatStringJson(extraFlagsJson)["appMode"]
        if (!raw.isNullOrBlank()) return GlobalAppOperatingMode.fromId(raw)
        return if (maintenanceBannerEnabled) GlobalAppOperatingMode.MAINTENANCE else GlobalAppOperatingMode.NORMAL
    }

    fun withAppOperatingMode(mode: GlobalAppOperatingMode): AdminGlobalConfigState {
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        when (mode) {
            GlobalAppOperatingMode.NORMAL -> {
                val wasPromoFreeAll = map["appMode"] == GlobalAppOperatingMode.PROMO_FREE_ALL.id
                map.remove("appMode")
                if (wasPromoFreeAll) {
                    map.remove("custFree")
                    map.remove("opFree")
                }
            }
            GlobalAppOperatingMode.PROMO_FREE_ALL -> {
                map["appMode"] = mode.id
                map["custFree"] = "1"
                map["opFree"] = "1"
            }
            GlobalAppOperatingMode.MAINTENANCE -> {
                map["appMode"] = mode.id
            }
        }
        return copy(
            maintenanceBannerEnabled = mode == GlobalAppOperatingMode.MAINTENANCE,
            extraFlagsJson = encodeFlatStringJson(map).take(2000)
        )
    }

    fun printCommissionPercent(): Int {
        val raw = parseFlatStringJson(extraFlagsJson)["pComm"]?.toIntOrNull()
            ?: PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT
        return PrintCommissionPolicy.clampPercent(raw)
    }

    fun withPrintCommissionPercent(percent: Int): AdminGlobalConfigState {
        val safe = PrintCommissionPolicy.clampPercent(percent)
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (safe == PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT) {
            map.remove("pComm")
        } else {
            map["pComm"] = safe.toString()
        }
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun operatorBaseMonthlyInr(): Int {
        val raw = parseFlatStringJson(extraFlagsJson)["opBase"]?.toIntOrNull()
            ?: OperatorPricingPolicy.DEFAULT_BASE_MONTHLY_INR
        return raw.coerceIn(0, 25000)
    }

    fun operatorExtraDeviceInr(): Int {
        val raw = parseFlatStringJson(extraFlagsJson)["opExtra"]?.toIntOrNull()
            ?: OperatorPricingPolicy.DEFAULT_EXTRA_DEVICE_INR
        return raw.coerceIn(0, 10000)
    }

    fun withOperatorPricing(baseMonthlyInr: Int, extraPerDeviceInr: Int): AdminGlobalConfigState {
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        val safeBase = baseMonthlyInr.coerceIn(0, 25000)
        val safeExtra = extraPerDeviceInr.coerceIn(0, 10000)
        if (safeBase == OperatorPricingPolicy.DEFAULT_BASE_MONTHLY_INR) map.remove("opBase") else map["opBase"] = safeBase.toString()
        if (safeExtra == OperatorPricingPolicy.DEFAULT_EXTRA_DEVICE_INR) map.remove("opExtra") else map["opExtra"] = safeExtra.toString()
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun customerFreeForAll(): Boolean {
        val raw = parseFlatStringJson(extraFlagsJson)["custFree"].orEmpty().trim()
        return raw == "1" || raw.equals("true", ignoreCase = true)
    }

    fun operatorStudioFreeForAll(): Boolean {
        val raw = parseFlatStringJson(extraFlagsJson)["opFree"].orEmpty().trim()
        return raw == "1" || raw.equals("true", ignoreCase = true)
    }

    /**
     * Effective free-access state for Customers (supports legacy PROMO_FREE_ALL docs).
     */
    fun effectiveCustomerFreeForAll(): Boolean =
        customerFreeForAll() || resolvedAppOperatingMode() == GlobalAppOperatingMode.PROMO_FREE_ALL

    /**
     * Effective free-access state for Print Operators (supports legacy PROMO_FREE_ALL docs).
     */
    fun effectiveOperatorFreeForAll(): Boolean =
        operatorStudioFreeForAll() || resolvedAppOperatingMode() == GlobalAppOperatingMode.PROMO_FREE_ALL

    fun resolvedAudienceFreeMode(): AudienceFreeMode =
        AudienceFreeMode.fromFlags(
            customerFree = effectiveCustomerFreeForAll(),
            operatorFree = effectiveOperatorFreeForAll()
        )

    fun withAudienceFreeMode(mode: AudienceFreeMode): AdminGlobalConfigState {
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (mode.customerFree) map["custFree"] = "1" else map.remove("custFree")
        if (mode.operatorFree) map["opFree"] = "1" else map.remove("opFree")

        val currentAppMode = resolvedAppOperatingMode()
        val nextAppMode = when {
            currentAppMode == GlobalAppOperatingMode.MAINTENANCE -> GlobalAppOperatingMode.MAINTENANCE
            mode == AudienceFreeMode.BOTH_FREE -> GlobalAppOperatingMode.PROMO_FREE_ALL
            else -> GlobalAppOperatingMode.NORMAL
        }
        if (nextAppMode == GlobalAppOperatingMode.NORMAL) {
            map.remove("appMode")
        } else {
            map["appMode"] = nextAppMode.id
        }
        return copy(
            maintenanceBannerEnabled = nextAppMode == GlobalAppOperatingMode.MAINTENANCE,
            extraFlagsJson = encodeFlatStringJson(map).take(2000)
        )
    }

    fun withCustomerFreeForAll(freeForAll: Boolean): AdminGlobalConfigState =
        withAudienceFreeMode(
            AudienceFreeMode.fromFlags(
                customerFree = freeForAll,
                operatorFree = effectiveOperatorFreeForAll()
            )
        )

    fun withOperatorStudioFreeForAll(freeForAll: Boolean): AdminGlobalConfigState =
        withAudienceFreeMode(
            AudienceFreeMode.fromFlags(
                customerFree = effectiveCustomerFreeForAll(),
                operatorFree = freeForAll
            )
        )

    fun resolvedAppRolloutMode(): AppRolloutAudienceMode =
        AppRolloutAudienceMode.fromId(parseFlatStringJson(extraFlagsJson)["liveM"])

    fun withAppRolloutMode(mode: AppRolloutAudienceMode): AdminGlobalConfigState {
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (mode == AppRolloutAudienceMode.BOTH_LIVE) {
            map.remove("liveM")
        } else {
            map["liveM"] = mode.id
        }
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun parsedPlanFeatureMatrix(): PlanFeatureMatrix =
        PlanFeatureMatrix.decodeCompact(parseFlatStringJson(extraFlagsJson)["pfm"])

    fun withPlanFeatureMatrix(matrix: PlanFeatureMatrix): AdminGlobalConfigState {
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        val encoded = matrix.encodeCompact()
        if (encoded.isBlank()) {
            map.remove("pfm")
        } else {
            map["pfm"] = encoded
        }
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun parsedAiQuotaConfig(): AiQuotaControlConfig =
        AiQuotaControlConfig.decodeCompact(parseFlatStringJson(extraFlagsJson)["aiQ"])

    fun withAiQuotaConfig(config: AiQuotaControlConfig): AdminGlobalConfigState {
        val sanitized = config.sanitized()
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        val encoded = sanitized.encodeCompact()
        if (encoded == AiQuotaControlConfig.DEFAULT.encodeCompact()) {
            map.remove("aiQ")
        } else {
            map["aiQ"] = encoded
        }
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun dodoInrCycleIds(): String =
        parseFlatStringJson(extraFlagsJson)["dInrC"].orEmpty().trim()

    fun withDodoInrCycleIds(raw: String): AdminGlobalConfigState {
        val trimmed = raw.trim().take(700)
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (trimmed.isBlank()) map.remove("dInrC") else map["dInrC"] = trimmed
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun dodoUsdCycleIds(): String =
        parseFlatStringJson(extraFlagsJson)["dUsdC"].orEmpty().trim()

    fun withDodoUsdCycleIds(raw: String): AdminGlobalConfigState {
        val trimmed = raw.trim().take(700)
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (trimmed.isBlank()) map.remove("dUsdC") else map["dUsdC"] = trimmed
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    fun operatorDodoProductIds(): String =
        parseFlatStringJson(extraFlagsJson)["opDodo"].orEmpty().trim()

    fun withOperatorDodoProductIds(raw: String): AdminGlobalConfigState {
        val trimmed = raw.trim().take(600)
        val map = parseFlatStringJson(extraFlagsJson).toMutableMap()
        if (trimmed.isBlank()) map.remove("opDodo") else map["opDodo"] = trimmed
        return copy(extraFlagsJson = encodeFlatStringJson(map).take(2000))
    }

    /**
     * Combines exact per-cycle product IDs (higher priority) with legacy tier-level IDs
     * so all 1m / 3m / 1y plans resolve accurately without exceeding Firestore 300-char field caps.
     */
    fun effectiveCustomerDodoIds(region: PricingRegion): String {
        val inrCycle = dodoInrCycleIds()
        val inrBase = merchantUpiId.trim()
        val inrCombined = listOf(inrCycle, inrBase).filter { it.isNotBlank() }.joinToString(";")
        if (region == PricingRegion.INDIA_INR) return inrCombined

        val usdCycle = dodoUsdCycleIds()
        val usdBase = dodoUsdPaymentId.trim()
        val usdCombined = listOf(usdCycle, usdBase).filter { it.isNotBlank() }.joinToString(";")
        return usdCombined.ifBlank { inrCombined }
    }

    companion object {
        fun isValidVerifyEndpointUrl(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return false
            if (!trimmed.startsWith("https://", ignoreCase = true)) return false
            if (trimmed.any { it.isWhitespace() }) return false
            val withoutScheme = trimmed.substringAfter("://")
            val hostPart = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            if (hostPart.isBlank() || hostPart.contains('@')) return false
            val hostLower = hostPart.substringBefore(':').lowercase()
            if (hostLower == "localhost" ||
                hostLower == "127.0.0.1" ||
                hostLower == "0.0.0.0" ||
                hostLower.startsWith("10.") ||
                hostLower.startsWith("192.168.") ||
                hostLower.startsWith("169.254.") ||
                hostLower.endsWith(".local")
            ) {
                return false
            }
            return hostLower.contains('.')
        }

        private fun parseFlatStringJson(raw: String): Map<String, String> {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return emptyMap()
            val result = linkedMapOf<String, String>()
            val regex = Regex(""""([a-zA-Z0-9_]+)"\s*:\s*"((?:\\.|[^"\\])*)"""")
            regex.findAll(trimmed).forEach { match ->
                val key = match.groupValues[1]
                val value = match.groupValues[2]
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                result[key] = value
            }
            return result
        }

        private fun encodeFlatStringJson(map: Map<String, String>): String {
            if (map.isEmpty()) return ""
            return map.entries.joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
                val safeKey = k.replace(Regex("[^a-zA-Z0-9_]"), "")
                val safeVal = v.replace("\\", "\\\\").replace("\"", "\\\"")
                "\"$safeKey\":\"$safeVal\""
            }
        }
    }
}

data class AdminLiveAnalyticsState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totalUsers: Int = 0,
    val paidUsers: Int = 0,
    val trialUsers: Int = 0,
    val freeUsers: Int = 0,
    val mandateActiveUsers: Int = 0,
    val tierCounts: Map<SubscriptionPlanTier, Int> = emptyMap(),
    val languageUserCounts: Map<String, Int> = emptyMap(),
    val lastRefreshedMillis: Long = 0L
)

data class IndianLanguageSuperiorityMetric(
    val language: StudioLanguage,
    val scriptName: String,
    val regionFocus: String,
    val templatesCount: Int,
    val utsavScore: Int,
    val craftoScore: Int,
    val adBanaoScore: Int,
    val canvaScore: Int,
    val keyAdvantage: String
) {
    val bestCompetitorScore: Int
        get() = maxOf(craftoScore, adBanaoScore, canvaScore)

    val superiorityLeadPoints: Int
        get() = (utsavScore - bestCompetitorScore).coerceAtLeast(0)
}

data class CompetitorBenchmarkRow(
    val pillar: String,
    val utsavBhashaValue: String,
    val craftoValue: String,
    val adBanaoValue: String,
    val canvaValue: String,
    val brandsLiveValue: String,
    val winnerBadge: String
)

data class OverallSuperioritySummary(
    val utsavAvg: Int,
    val craftoAvg: Int,
    val adBanaoAvg: Int,
    val canvaAvg: Int,
    val totalLanguagesCompared: Int,
    val templatesPerLanguage: Int
)

object CompetitorSuperiorityCatalog {

    val twelveCoreIndianLanguages: List<StudioLanguage> = listOf(
        StudioLanguage.HINDI,
        StudioLanguage.ENGLISH,
        StudioLanguage.MARATHI,
        StudioLanguage.BENGALI,
        StudioLanguage.TAMIL,
        StudioLanguage.TELUGU,
        StudioLanguage.GUJARATI,
        StudioLanguage.KANNADA,
        StudioLanguage.MALAYALAM,
        StudioLanguage.PUNJABI,
        StudioLanguage.ODIA,
        StudioLanguage.ASSAMESE
    )

    fun twelveLanguageMetrics(totalTemplates: Int = 83): List<IndianLanguageSuperiorityMetric> = listOf(
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.HINDI,
            scriptName = "देवनागरी (Noto TTF)",
            regionFocus = "UP, Bihar, MP, Rajasthan, Delhi",
            templatesCount = totalTemplates,
            utsavScore = 99,
            craftoScore = 82,
            adBanaoScore = 79,
            canvaScore = 64,
            keyAdvantage = "83 त्योहार/व्यापार टेम्पलेट्स + शायरी AI + फ्री BG रिमूवर (Zero Pop-up)"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.ENGLISH,
            scriptName = "Latin / Playfair TTF",
            regionFocus = "Pan-India & Global Businesses",
            templatesCount = totalTemplates,
            utsavScore = 98,
            craftoScore = 74,
            adBanaoScore = 76,
            canvaScore = 91,
            keyAdvantage = "₹119/mo में MP4 Reels + Bulk Create + QR जो Canva से 75% सस्ता"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.MARATHI,
            scriptName = "देवनागरी मराठी TTF",
            regionFocus = "Maharashtra & Goa",
            templatesCount = totalTemplates,
            utsavScore = 98,
            craftoScore = 76,
            adBanaoScore = 74,
            canvaScore = 52,
            keyAdvantage = "गुड़ी पड़वा, गणेशोत्सव व दुकान ऑफ़र मराठी AI कॉपी और 1-टैप कन्वर्टर"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.BENGALI,
            scriptName = "বাংলা (Noto Bengali)",
            regionFocus = "West Bengal & Tripura",
            templatesCount = totalTemplates,
            utsavScore = 97,
            craftoScore = 61,
            adBanaoScore = 55,
            canvaScore = 49,
            keyAdvantage = "दुर्गा पूजा, पोइला बैसाख व स्वदेशी दुकान टेम्पलेट्स ऑफ़लाइन बंगाली फ़ॉन्ट में"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.TAMIL,
            scriptName = "தமிழ் (Noto Tamil)",
            regionFocus = "Tamil Nadu & Puducherry",
            templatesCount = totalTemplates,
            utsavScore = 97,
            craftoScore = 62,
            adBanaoScore = 58,
            canvaScore = 50,
            keyAdvantage = "पोंगल, तमिल पुथांडु व लोकल शॉप कैप्शन सटीक तमिल लिपि में"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.TELUGU,
            scriptName = "తెలుగు (Noto Telugu)",
            regionFocus = "Andhra Pradesh & Telangana",
            templatesCount = totalTemplates,
            utsavScore = 97,
            craftoScore = 64,
            adBanaoScore = 59,
            canvaScore = 48,
            keyAdvantage = "उगादि, संक्रांति व ज्वेलरी/किराना ऑफ़र्स के 1-टैप तेलुगु पोस्टर्स"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.GUJARATI,
            scriptName = "ગુજરાતી (Noto Gujarati)",
            regionFocus = "Gujarat & Global Gujarati Trade",
            templatesCount = totalTemplates,
            utsavScore = 98,
            craftoScore = 75,
            adBanaoScore = 72,
            canvaScore = 49,
            keyAdvantage = "नवरात्रि, उत्तरायण, बेस्टु वरस व टेक्सटाइल/सराफा व्यवसाय पैक"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.KANNADA,
            scriptName = "ಕನ್ನಡ (Noto Kannada)",
            regionFocus = "Karnataka",
            templatesCount = totalTemplates,
            utsavScore = 96,
            craftoScore = 56,
            adBanaoScore = 52,
            canvaScore = 46,
            keyAdvantage = "कन्नड़ राज्योत्सव, युगादि और कोचिंग/कैफे बिज़नेस टेम्पलेट्स"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.MALAYALAM,
            scriptName = "മലയാളം (Noto Malayalam)",
            regionFocus = "Kerala & Gulf NRI Shops",
            templatesCount = totalTemplates,
            utsavScore = 96,
            craftoScore = 51,
            adBanaoScore = 46,
            canvaScore = 45,
            keyAdvantage = "ओणम, विशु व ब्यूटी/रेस्टोरेंट टेम्पलेट्स बिना फ़ॉन्ट टूटे"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.PUNJABI,
            scriptName = "ਪੰਜਾਬੀ (Noto Gurmukhi)",
            regionFocus = "Punjab, Haryana & NRI Markets",
            templatesCount = totalTemplates,
            utsavScore = 96,
            craftoScore = 58,
            adBanaoScore = 54,
            canvaScore = 44,
            keyAdvantage = "बैसाखी, लोहड़ी, गुरुपुरब गुरुमुखी लिपि व पंजाबी स्टाइलिंग में"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.ODIA,
            scriptName = "ଓଡ଼ିଆ (Noto Oriya)",
            regionFocus = "Odisha",
            templatesCount = totalTemplates,
            utsavScore = 95,
            craftoScore = 39,
            adBanaoScore = 36,
            canvaScore = 38,
            keyAdvantage = "रथ यात्रा, नुआखाई व रज पर्व के लिए भारत का सबसे पूरा उड़िया पैक"
        ),
        IndianLanguageSuperiorityMetric(
            language = StudioLanguage.ASSAMESE,
            scriptName = "অসমীয়া (Noto Bengali/As)",
            regionFocus = "Assam & North-East",
            templatesCount = totalTemplates,
            utsavScore = 95,
            craftoScore = 34,
            adBanaoScore = 31,
            canvaScore = 35,
            keyAdvantage = "रंगाली/भोगाली बिहू व लोकल व्यापार के लिए अनूठा असमिया टेम्पलेट सपोर्ट"
        )
    )

    fun summarize(metrics: List<IndianLanguageSuperiorityMetric>): OverallSuperioritySummary {
        if (metrics.isEmpty()) {
            return OverallSuperioritySummary(0, 0, 0, 0, 0, 0)
        }
        return OverallSuperioritySummary(
            utsavAvg = metrics.sumOf { it.utsavScore } / metrics.size,
            craftoAvg = metrics.sumOf { it.craftoScore } / metrics.size,
            adBanaoAvg = metrics.sumOf { it.adBanaoScore } / metrics.size,
            canvaAvg = metrics.sumOf { it.canvaScore } / metrics.size,
            totalLanguagesCompared = metrics.size,
            templatesPerLanguage = metrics.first().templatesCount
        )
    }

    val featureMatrix: List<CompetitorBenchmarkRow> = listOf(
        CompetitorBenchmarkRow(
            pillar = "12 Indian + 15 Global Languages (Bundled TTF)",
            utsavBhashaValue = "27 (All 12 Indian Native)",
            craftoValue = "6–8 (No Odia/As)",
            adBanaoValue = "8–10 (Limited East)",
            canvaValue = "Weak Regional Copy",
            brandsLiveValue = "7–9 Languages",
            winnerBadge = "#1 Script Depth"
        ),
        CompetitorBenchmarkRow(
            pillar = "Starting Watermark-Free Price",
            utsavBhashaValue = "₹99 Trial / ₹129/mo",
            craftoValue = "₹199–₹299/mo",
            adBanaoValue = "₹249–₹499/mo",
            canvaValue = "₹499/mo (₹3,999/yr)",
            brandsLiveValue = "₹299–₹599/mo",
            winnerBadge = "Up to 75% Cheaper"
        ),
        CompetitorBenchmarkRow(
            pillar = "On-Device Free BG Remover (ML Kit)",
            utsavBhashaValue = "Free Unlimited",
            craftoValue = "Pro Only / Limited",
            adBanaoValue = "Pro Credits Only",
            canvaValue = "Pro Only (₹499)",
            brandsLiveValue = "Paid Add-on",
            winnerBadge = "Zero Server Cost"
        ),
        CompetitorBenchmarkRow(
            pillar = "30fps Animated HD MP4 Reels",
            utsavBhashaValue = "Built-in Standard+",
            craftoValue = "Basic GIF/Video",
            adBanaoValue = "Higher Plan Only",
            canvaValue = "Pro Export",
            brandsLiveValue = "Premium Plan",
            winnerBadge = "1-Tap Reel Engine"
        ),
        CompetitorBenchmarkRow(
            pillar = "Multi-Shop 4-Brand Kit Switcher",
            utsavBhashaValue = "4 Brands (₹159+)",
            craftoValue = "1 Profile Only",
            adBanaoValue = "Extra Per Business",
            canvaValue = "Team Plan (₹999+)",
            brandsLiveValue = "Extra Charge",
            winnerBadge = "4x Shop Value"
        ),
        CompetitorBenchmarkRow(
            pillar = "Bulk Create (3–10 Posters at Once)",
            utsavBhashaValue = "1-Click Batch",
            craftoValue = "Missing",
            adBanaoValue = "Missing",
            canvaValue = "Desktop Pro Only",
            brandsLiveValue = "Missing",
            winnerBadge = "Time Saver"
        ),
        CompetitorBenchmarkRow(
            pillar = "1-Tap Language Poster Converter",
            utsavBhashaValue = "27 Languages Instant",
            craftoValue = "Manual Re-pick",
            adBanaoValue = "Manual Re-pick",
            canvaValue = "Pro Translate Limit",
            brandsLiveValue = "Missing",
            winnerBadge = "Unique Moat"
        ),
        CompetitorBenchmarkRow(
            pillar = "Ad Experience (No Pop-Up Interstitials)",
            utsavBhashaValue = "Zero Pop-ups",
            craftoValue = "Frequent Pop-ups",
            adBanaoValue = "Banner + Video Ads",
            canvaValue = "Clean (Paywalls)",
            brandsLiveValue = "Paywall Prompts",
            winnerBadge = "Clean UX"
        )
    )
}
