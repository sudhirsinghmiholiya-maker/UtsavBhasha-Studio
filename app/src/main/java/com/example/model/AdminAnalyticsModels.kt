package com.example.model

object AdminAccessPolicy {
    const val ADMIN_EMAIL = "sudhirsinghmiholiya@gmail.com"

    fun isVerifiedAdmin(email: String?, isEmailVerified: Boolean): Boolean {
        val normalized = email?.trim().orEmpty()
        return isEmailVerified && normalized.equals(ADMIN_EMAIL, ignoreCase = true)
    }
}

data class AdminGlobalConfigState(
    val bannerAdsEnabled: Boolean = true,
    val aiGeneratorEnabled: Boolean = true,
    val freeTrialEnabled: Boolean = true,
    val maintenanceBannerEnabled: Boolean = false,
    val announcementBannerText: String = "",
    val merchantUpiId: String = "",
    val updatedByEmail: String = "",
    val updatedAtMillis: Long = 0L,
    val hasRemoteDoc: Boolean = false
)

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
            utsavBhashaValue = "₹99 Trial / ₹119/mo",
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
