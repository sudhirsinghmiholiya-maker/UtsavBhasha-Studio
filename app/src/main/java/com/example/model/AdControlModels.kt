package com.example.model

import java.net.URLDecoder
import java.net.URLEncoder

enum class AdPlacementType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String
) {
    BANNER(
        id = "banner",
        label = "Bottom Banner Ad",
        shortLabel = "Banner",
        description = "स्क्रीन के नीचे नॉन-इंट्रूसिव बैनर ऐड"
    ),
    PROMO_STRIP(
        id = "promo_strip",
        label = "Sponsor / Promo Strip",
        shortLabel = "Sponsor",
        description = "Admin द्वारा बनाया गया कस्टम ऑफ़र या स्पॉन्सर ऐड"
    ),
    REWARDED_CARD(
        id = "rewarded_card",
        label = "Bonus / Upgrade Card",
        shortLabel = "Bonus",
        description = "फ्री यूज़र के लिए वैकल्पिक बोनस/अपग्रेड कार्ड"
    ),
    INTERSTITIAL_NOTICE(
        id = "interstitial_notice",
        label = "Timed Full-Screen Break Ad",
        shortLabel = "Full-Screen",
        description = "तय समय के बाद दिखने वाला बंद होने योग्य ब्रेक ऐड"
    );

    companion object {
        fun fromId(id: String?): AdPlacementType? =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) }
    }
}

data class AdControlConfig(
    val masterAdsEnabled: Boolean = true,
    val adMobTestMode: Boolean = true,
    val activeAdType: AdPlacementType = AdPlacementType.BANNER,
    val bannerUnitId: String = "",
    val fullScreenUnitId: String = "",
    val rewardedUnitId: String = DEFAULT_REWARDED_UNIT_ID,
    val nativeUnitId: String = "",
    val rewardAdFreeMinutes: Int = 15,
    val customAdHeadline: String = "",
    val customAdSubtitle: String = "",
    val customAdCtaLabel: String = "",
    val customAdTargetUrl: String = "",
    val initialFreeScreenSeconds: Int = 60,
    val adDisplayDurationSeconds: Int = 15,
    val adCooldownFreeScreenSeconds: Int = 180,
    val fullScreenCloseDelaySeconds: Int = 5,
    val bannerPositionTop: Boolean = false,
    val maxInterstitialPerSession: Int = 4,
    val appOpenEnabled: Boolean = false,
    val appOpenUnitId: String = "",
    val appOpenCooldownMinutes: Int = 30,
    val maxAdContentRating: String = "G",
    val childDirectedTreatment: Boolean = false,
    val nonPersonalizedAdsOnly: Boolean = false,
    val testDeviceHashIds: String = "",
    val houseAdFallbackEnabled: Boolean = true,
    val planAllowedAds: Map<SubscriptionPlanTier, Set<AdPlacementType>> = defaultPlanAllowedAds()
) {
    fun allowedAdsFor(tier: SubscriptionPlanTier): Set<AdPlacementType> =
        planAllowedAds[tier].orEmpty()

    fun isAdAllowedForTier(tier: SubscriptionPlanTier, type: AdPlacementType): Boolean =
        masterAdsEnabled && (type in allowedAdsFor(tier))

    fun effectiveBannerUnitId(): String? =
        if (adMobTestMode) TEST_BANNER_UNIT_ID
        else bannerUnitId.trim().takeIf { it.isNotBlank() && isValidAdMobUnitId(it) }

    fun effectiveInterstitialUnitId(): String? =
        if (adMobTestMode) TEST_INTERSTITIAL_UNIT_ID
        else fullScreenUnitId.trim().takeIf { it.isNotBlank() && isValidAdMobUnitId(it) }

    fun effectiveRewardedUnitId(): String? =
        if (adMobTestMode) TEST_REWARDED_UNIT_ID
        else rewardedUnitId.trim().takeIf { it.isNotBlank() && isValidAdMobUnitId(it) }

    fun effectiveNativeUnitId(): String? =
        if (adMobTestMode) TEST_NATIVE_UNIT_ID
        else nativeUnitId.trim().takeIf { it.isNotBlank() && isValidAdMobUnitId(it) }

    fun effectiveAppOpenUnitId(): String? =
        if (adMobTestMode) TEST_APP_OPEN_UNIT_ID
        else appOpenUnitId.trim().takeIf { it.isNotBlank() && isValidAdMobUnitId(it) }

    fun parsedTestDeviceIds(): List<String> =
        testDeviceHashIds
            .split(',', '\n', ';')
            .map { it.trim() }
            .filter { it.matches(Regex("^[A-Za-z0-9]{8,64}$")) }
            .distinct()
            .take(6)

    fun withPlanAdToggled(
        tier: SubscriptionPlanTier,
        type: AdPlacementType,
        enabled: Boolean
    ): AdControlConfig {
        val current = allowedAdsFor(tier).toMutableSet()
        if (enabled) current.add(type) else current.remove(type)
        val updatedMap = planAllowedAds.toMutableMap()
        updatedMap[tier] = current.toSet()
        return copy(planAllowedAds = updatedMap.toMap())
    }

    fun sanitized(): AdControlConfig = copy(
        bannerUnitId = bannerUnitId.trim().take(80),
        fullScreenUnitId = fullScreenUnitId.trim().take(80),
        rewardedUnitId = rewardedUnitId.trim().take(80),
        nativeUnitId = nativeUnitId.trim().take(80),
        appOpenUnitId = appOpenUnitId.trim().take(80),
        rewardAdFreeMinutes = rewardAdFreeMinutes.coerceIn(1, 120),
        customAdHeadline = customAdHeadline.trim().take(90),
        customAdSubtitle = customAdSubtitle.trim().take(140),
        customAdCtaLabel = customAdCtaLabel.trim().take(24),
        customAdTargetUrl = customAdTargetUrl.trim().take(220),
        initialFreeScreenSeconds = initialFreeScreenSeconds.coerceIn(0, 3600),
        adDisplayDurationSeconds = adDisplayDurationSeconds.coerceIn(5, 300),
        adCooldownFreeScreenSeconds = adCooldownFreeScreenSeconds.coerceIn(15, 7200),
        fullScreenCloseDelaySeconds = fullScreenCloseDelaySeconds.coerceIn(0, 20),
        maxInterstitialPerSession = maxInterstitialPerSession.coerceIn(1, 20),
        appOpenCooldownMinutes = appOpenCooldownMinutes.coerceIn(1, 240),
        maxAdContentRating = maxAdContentRating.trim().uppercase().takeIf { it in VALID_CONTENT_RATINGS } ?: "G",
        testDeviceHashIds = parsedTestDeviceIds().joinToString(",")
    )

    fun encodeCompact(): String {
        val s = sanitized()
        val parts = mutableListOf<String>()
        if (!s.masterAdsEnabled) parts.add("on=0")
        if (!s.adMobTestMode) parts.add("tm=0")
        if (s.activeAdType != AdPlacementType.BANNER) parts.add("act=${s.activeAdType.id}")
        if (s.bannerUnitId.isNotBlank()) parts.add("bid=${enc(s.bannerUnitId)}")
        if (s.fullScreenUnitId.isNotBlank()) parts.add("fid=${enc(s.fullScreenUnitId)}")
        if (s.rewardedUnitId != DEFAULT_REWARDED_UNIT_ID) parts.add("rid=${enc(s.rewardedUnitId)}")
        if (s.nativeUnitId.isNotBlank()) parts.add("nid=${enc(s.nativeUnitId)}")
        if (s.appOpenUnitId.isNotBlank()) parts.add("aoid=${enc(s.appOpenUnitId)}")
        if (s.rewardAdFreeMinutes != 15) parts.add("rm=${s.rewardAdFreeMinutes}")
        if (s.customAdHeadline.isNotBlank()) parts.add("hd=${enc(s.customAdHeadline)}")
        if (s.customAdSubtitle.isNotBlank()) parts.add("sb=${enc(s.customAdSubtitle)}")
        if (s.customAdCtaLabel.isNotBlank()) parts.add("ct=${enc(s.customAdCtaLabel)}")
        if (s.customAdTargetUrl.isNotBlank()) parts.add("ul=${enc(s.customAdTargetUrl)}")
        if (s.initialFreeScreenSeconds != 60) parts.add("fs=${s.initialFreeScreenSeconds}")
        if (s.adDisplayDurationSeconds != 15) parts.add("dr=${s.adDisplayDurationSeconds}")
        if (s.adCooldownFreeScreenSeconds != 180) parts.add("cd=${s.adCooldownFreeScreenSeconds}")
        if (s.fullScreenCloseDelaySeconds != 5) parts.add("dl=${s.fullScreenCloseDelaySeconds}")
        if (s.bannerPositionTop) parts.add("bpos=top")
        if (s.maxInterstitialPerSession != 4) parts.add("cap=${s.maxInterstitialPerSession}")
        if (s.appOpenEnabled) parts.add("ao=1")
        if (s.appOpenCooldownMinutes != 30) parts.add("aocd=${s.appOpenCooldownMinutes}")
        if (s.maxAdContentRating != "G") parts.add("cr=${s.maxAdContentRating}")
        if (s.childDirectedTreatment) parts.add("tfcd=1")
        if (s.nonPersonalizedAdsOnly) parts.add("npa=1")
        if (s.testDeviceHashIds.isNotBlank()) parts.add("td=${enc(s.testDeviceHashIds)}")
        if (!s.houseAdFallbackEnabled) parts.add("fb=0")

        val defaults = defaultPlanAllowedAds()
        SubscriptionPlanTier.entries.forEach { tier ->
            val currentSet = s.allowedAdsFor(tier)
            val defaultSet = defaults[tier].orEmpty()
            if (currentSet != defaultSet) {
                val ids = currentSet.map { it.id }.sorted().joinToString(".")
                parts.add("p_${tier.id}=$ids")
            }
        }
        return parts.joinToString(";")
    }

    companion object {
        const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
        const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
        const val TEST_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
        const val TEST_NATIVE_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
        const val TEST_APP_OPEN_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
        const val DEFAULT_REWARDED_UNIT_ID = "ca-app-pub-6131368951670223/7913913216"
        val VALID_CONTENT_RATINGS = listOf("G", "PG", "T", "MA")

        private val ADMOB_UNIT_ID_REGEX = Regex("^ca-app-pub-\\d{10,20}/\\d{8,14}$")

        val DEFAULT = AdControlConfig()

        fun defaultPlanAllowedAds(): Map<SubscriptionPlanTier, Set<AdPlacementType>> = mapOf(
            // Free Plan: All AdMob formats enabled with anti-annoyance balanced timing
            SubscriptionPlanTier.FREE to setOf(
                AdPlacementType.BANNER,
                AdPlacementType.PROMO_STRIP,
                AdPlacementType.REWARDED_CARD,
                AdPlacementType.INTERSTITIAL_NOTICE
            ),
            // Starter Plan: Strictly Banner Ad only (no interstitial, rewarded, or native)
            SubscriptionPlanTier.STARTER to setOf(AdPlacementType.BANNER),
            // Paid ad-free plans
            SubscriptionPlanTier.TRIAL_297 to emptySet(),
            SubscriptionPlanTier.STANDARD to emptySet(),
            SubscriptionPlanTier.PRO_BUNDLE to emptySet()
        )

        fun isValidAdMobUnitId(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return true
            return ADMOB_UNIT_ID_REGEX.matches(trimmed)
        }

        fun isValidHttpsAdUrl(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return true
            if (!trimmed.startsWith("https://", ignoreCase = true)) return false
            if (trimmed.any { it.isWhitespace() }) return false
            val withoutScheme = trimmed.substringAfter("://")
            val host = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
            if (host.isBlank() || host.contains('@')) return false
            return host.contains('.')
        }

        private fun enc(value: String): String =
            URLEncoder.encode(value, "UTF-8")

        private fun dec(value: String): String =
            runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)

        fun decodeCompact(raw: String?): AdControlConfig {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return DEFAULT
            var masterEnabled = true
            var testMode = true
            var activeType = AdPlacementType.BANNER
            var bannerId = ""
            var fullId = ""
            var rewardedId = DEFAULT_REWARDED_UNIT_ID
            var nativeId = ""
            var rewardMins = 15
            var appOpenId = ""
            var headline = ""
            var subtitle = ""
            var cta = ""
            var url = ""
            var initialFree = 60
            var duration = 15
            var cooldown = 180
            var closeDelay = 5
            var bannerTop = false
            var maxInterstitialCap = 4
            var appOpenOn = false
            var appOpenCooldown = 30
            var contentRating = "G"
            var childDirected = false
            var nonPersonalized = false
            var testDevices = ""
            var houseFallback = true
            val planMap = defaultPlanAllowedAds().toMutableMap()

            trimmed.split(';').forEach { token ->
                val idx = token.indexOf('=')
                if (idx <= 0) return@forEach
                val key = token.substring(0, idx).trim()
                val value = token.substring(idx + 1).trim()
                when {
                    key == "on" -> masterEnabled = value != "0"
                    key == "tm" -> testMode = value != "0"
                    key == "act" -> AdPlacementType.fromId(value)?.let { activeType = it }
                    key == "bid" -> bannerId = dec(value)
                    key == "fid" -> fullId = dec(value)
                    key == "rid" -> rewardedId = dec(value)
                    key == "nid" -> nativeId = dec(value)
                    key == "aoid" -> appOpenId = dec(value)
                    key == "rm" -> value.toIntOrNull()?.let { rewardMins = it.coerceIn(1, 120) }
                    key == "hd" -> headline = dec(value)
                    key == "sb" -> subtitle = dec(value)
                    key == "ct" -> cta = dec(value)
                    key == "ul" -> {
                        val decodedUrl = dec(value)
                        if (isValidHttpsAdUrl(decodedUrl)) url = decodedUrl
                    }
                    key == "fs" -> value.toIntOrNull()?.let { initialFree = it.coerceIn(0, 3600) }
                    key == "dr" -> value.toIntOrNull()?.let { duration = it.coerceIn(5, 300) }
                    key == "cd" -> value.toIntOrNull()?.let { cooldown = it.coerceIn(15, 7200) }
                    key == "dl" -> value.toIntOrNull()?.let { closeDelay = it.coerceIn(0, 20) }
                    key == "bpos" -> bannerTop = value.equals("top", ignoreCase = true)
                    key == "cap" -> value.toIntOrNull()?.let { maxInterstitialCap = it.coerceIn(1, 20) }
                    key == "ao" -> appOpenOn = value == "1"
                    key == "aocd" -> value.toIntOrNull()?.let { appOpenCooldown = it.coerceIn(1, 240) }
                    key == "cr" -> {
                        val normalized = value.uppercase()
                        if (normalized in VALID_CONTENT_RATINGS) contentRating = normalized
                    }
                    key == "tfcd" -> childDirected = value == "1"
                    key == "npa" -> nonPersonalized = value == "1"
                    key == "td" -> testDevices = dec(value)
                    key == "fb" -> houseFallback = value != "0"
                    key.startsWith("p_") -> {
                        val tierId = key.removePrefix("p_")
                        val tier = SubscriptionPlanTier.entries.firstOrNull { it.id == tierId }
                        if (tier != null) {
                            val parsedSet = if (value.isBlank()) {
                                emptySet()
                            } else {
                                value.split('.')
                                    .mapNotNull { AdPlacementType.fromId(it) }
                                    .toSet()
                            }
                            planMap[tier] = parsedSet
                        }
                    }
                }
            }
            return AdControlConfig(
                masterAdsEnabled = masterEnabled,
                adMobTestMode = testMode,
                activeAdType = activeType,
                bannerUnitId = bannerId,
                fullScreenUnitId = fullId,
                rewardedUnitId = rewardedId,
                nativeUnitId = nativeId,
                rewardAdFreeMinutes = rewardMins,
                customAdHeadline = headline,
                customAdSubtitle = subtitle,
                customAdCtaLabel = cta,
                customAdTargetUrl = url,
                initialFreeScreenSeconds = initialFree,
                adDisplayDurationSeconds = duration,
                adCooldownFreeScreenSeconds = cooldown,
                fullScreenCloseDelaySeconds = closeDelay,
                bannerPositionTop = bannerTop,
                maxInterstitialPerSession = maxInterstitialCap,
                appOpenEnabled = appOpenOn,
                appOpenUnitId = appOpenId,
                appOpenCooldownMinutes = appOpenCooldown,
                maxAdContentRating = contentRating,
                childDirectedTreatment = childDirected,
                nonPersonalizedAdsOnly = nonPersonalized,
                testDeviceHashIds = testDevices,
                houseAdFallbackEnabled = houseFallback,
                planAllowedAds = planMap.toMap()
            ).sanitized()
        }

        fun formatDurationCompact(seconds: Int): String {
            val s = seconds.coerceAtLeast(0)
            return when {
                s < 60 -> "${s}s"
                s % 60 == 0 -> "${s / 60}m"
                else -> "${s / 60}m ${s % 60}s"
            }
        }
    }
}

data class AdRuntimeDecision(
    val shouldShowBanner: Boolean,
    val shouldShowFullScreenBreak: Boolean,
    val isInFreeScreenGrace: Boolean,
    val remainingFreeScreenSeconds: Int,
    val nextAdInSeconds: Int,
    val activePlacementToShow: AdPlacementType?,
    val statusSummaryHindi: String,
    val shouldShowRewardedOption: Boolean = false,
    val shouldShowNativeCard: Boolean = false,
    val isRewardPassActive: Boolean = false
)

fun evaluateAdRuntimeState(
    config: AdControlConfig,
    userTier: SubscriptionPlanTier,
    sessionElapsedSeconds: Int,
    lastFullScreenClosedAtSec: Int? = null,
    rewardAdFreeRemainingSeconds: Int = 0,
    interstitialsShownThisSession: Int = 0
): AdRuntimeDecision {
    if (!config.masterAdsEnabled) {
        return AdRuntimeDecision(
            shouldShowBanner = false,
            shouldShowFullScreenBreak = false,
            isInFreeScreenGrace = true,
            remainingFreeScreenSeconds = 0,
            nextAdInSeconds = 0,
            activePlacementToShow = null,
            statusSummaryHindi = "सभी विज्ञापन Admin द्वारा बंद हैं (100% Free Screen)"
        )
    }

    val allowed = config.allowedAdsFor(userTier)
    if (allowed.isEmpty()) {
        return AdRuntimeDecision(
            shouldShowBanner = false,
            shouldShowFullScreenBreak = false,
            isInFreeScreenGrace = true,
            remainingFreeScreenSeconds = 0,
            nextAdInSeconds = 0,
            activePlacementToShow = null,
            statusSummaryHindi = "${userTier.title} • पूरी तरह Ad-Free ✓"
        )
    }

    val safeRewardRemaining = rewardAdFreeRemainingSeconds.coerceAtLeast(0)
    if (safeRewardRemaining > 0) {
        return AdRuntimeDecision(
            shouldShowBanner = false,
            shouldShowFullScreenBreak = false,
            isInFreeScreenGrace = true,
            remainingFreeScreenSeconds = safeRewardRemaining,
            nextAdInSeconds = safeRewardRemaining,
            activePlacementToShow = null,
            statusSummaryHindi = "Reward Ad-Free पास चालू • ${AdControlConfig.formatDurationCompact(safeRewardRemaining)} शेष",
            shouldShowRewardedOption = false,
            shouldShowNativeCard = false,
            isRewardPassActive = true
        )
    }

    val rewardedAllowed = AdPlacementType.REWARDED_CARD in allowed
    val nativeAllowed = AdPlacementType.PROMO_STRIP in allowed

    val safeElapsed = sessionElapsedSeconds.coerceAtLeast(0)
    val graceRemaining = (config.initialFreeScreenSeconds - safeElapsed).coerceAtLeast(0)
    if (graceRemaining > 0) {
        return AdRuntimeDecision(
            shouldShowBanner = false,
            shouldShowFullScreenBreak = false,
            isInFreeScreenGrace = true,
            remainingFreeScreenSeconds = graceRemaining,
            nextAdInSeconds = graceRemaining,
            activePlacementToShow = null,
            statusSummaryHindi = "शुरुआती Free Screen चालू • ${AdControlConfig.formatDurationCompact(graceRemaining)} बाद ऐड",
            shouldShowRewardedOption = rewardedAllowed,
            shouldShowNativeCard = false
        )
    }

    val bannerAllowed = AdPlacementType.BANNER in allowed ||
        AdPlacementType.PROMO_STRIP in allowed ||
        AdPlacementType.REWARDED_CARD in allowed

    val preferredBannerPlacement = when {
        config.activeAdType in allowed && config.activeAdType != AdPlacementType.INTERSTITIAL_NOTICE ->
            config.activeAdType
        AdPlacementType.PROMO_STRIP in allowed -> AdPlacementType.PROMO_STRIP
        AdPlacementType.BANNER in allowed -> AdPlacementType.BANNER
        AdPlacementType.REWARDED_CARD in allowed -> AdPlacementType.REWARDED_CARD
        else -> null
    }

    val sessionCapReached = interstitialsShownThisSession >= config.maxInterstitialPerSession
    val fullScreenAllowed = AdPlacementType.INTERSTITIAL_NOTICE in allowed && !sessionCapReached
    val fullScreenCooldownElapsed = if (lastFullScreenClosedAtSec == null) {
        safeElapsed - config.initialFreeScreenSeconds
    } else {
        (safeElapsed - lastFullScreenClosedAtSec).coerceAtLeast(0)
    }
    val nextFullIn = if (!fullScreenAllowed) {
        0
    } else if (lastFullScreenClosedAtSec == null) {
        0
    } else {
        (config.adCooldownFreeScreenSeconds - fullScreenCooldownElapsed).coerceAtLeast(0)
    }
    val triggerFullScreen = fullScreenAllowed && (
        (lastFullScreenClosedAtSec == null && safeElapsed >= config.initialFreeScreenSeconds) ||
            (lastFullScreenClosedAtSec != null && fullScreenCooldownElapsed >= config.adCooldownFreeScreenSeconds)
        )

    val activeToShow = when {
        triggerFullScreen -> AdPlacementType.INTERSTITIAL_NOTICE
        preferredBannerPlacement != null -> preferredBannerPlacement
        else -> null
    }

    val statusText = when {
        triggerFullScreen -> "Interstitial Break Ad तैयार (${config.fullScreenCloseDelaySeconds}s में बंद करें)"
        sessionCapReached && AdPlacementType.INTERSTITIAL_NOTICE in allowed ->
            "चालू: ${preferredBannerPlacement?.shortLabel ?: "Banner"} • सेशन कैप (${config.maxInterstitialPerSession}) पूरा ✓"
        preferredBannerPlacement != null && fullScreenAllowed ->
            "चालू: ${preferredBannerPlacement.shortLabel} • अगला ब्रेक: ${AdControlConfig.formatDurationCompact(nextFullIn)}"
        preferredBannerPlacement != null ->
            "चालू: ${preferredBannerPlacement.shortLabel} (${if (config.adMobTestMode) "Test Mode" else "Live"})"
        fullScreenAllowed ->
            "Free Screen चालू • अगला Break Ad: ${AdControlConfig.formatDurationCompact(nextFullIn)}"
        else -> "कोई ऐड सक्रिय नहीं"
    }

    return AdRuntimeDecision(
        shouldShowBanner = bannerAllowed && preferredBannerPlacement != null,
        shouldShowFullScreenBreak = triggerFullScreen,
        isInFreeScreenGrace = false,
        remainingFreeScreenSeconds = 0,
        nextAdInSeconds = nextFullIn,
        activePlacementToShow = activeToShow,
        statusSummaryHindi = statusText,
        shouldShowRewardedOption = rewardedAllowed,
        shouldShowNativeCard = nativeAllowed
    )
}
