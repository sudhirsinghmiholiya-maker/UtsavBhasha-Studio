package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BillingCycle(
    val id: String,
    val label: String,
    val englishLabel: String,
    val months: Int,
    val days: Int
) {
    ONE_MONTH("1m", "1 महीना", "1 Month", 1, 30),
    THREE_MONTHS("3m", "3 महीने", "3 Months", 3, 90),
    ONE_YEAR("1y", "1 साल", "1 Year", 12, 365);

    companion object {
        fun fromId(id: String?): BillingCycle =
            entries.firstOrNull { it.id == id } ?: THREE_MONTHS
    }
}

enum class PricingRegion(
    val id: String,
    val badgeLabel: String,
    val shortLabel: String,
    val currencyCode: String,
    val currencySymbol: String
) {
    INDIA_INR(
        id = "india_inr",
        badgeLabel = "🇮🇳 India & Value Markets (₹ INR)",
        shortLabel = "🇮🇳 India / ₹ INR",
        currencyCode = "INR",
        currencySymbol = "₹"
    ),
    GLOBAL_USD(
        id = "global_usd",
        badgeLabel = "🌍 Global Markets ($ USD)",
        shortLabel = "🌍 Global / $ USD",
        currencyCode = "USD",
        currencySymbol = "$"
    );

    companion object {
        private val VALUE_MARKET_COUNTRY_CODES = setOf(
            "IN", "NP", "BD", "LK", "PK", "BT", "AF", "MM", "ID", "VN", "PH",
            "KH", "LA", "NG", "KE", "TZ", "UG", "GH", "ZM", "ZW", "ET", "EG",
            "SD", "MA", "DZ", "TN"
        )

        private val VALUE_MARKET_LANGUAGE_CODES = setOf(
            "hi", "mr", "bn", "ta", "te", "gu", "kn", "ml", "pa", "or", "as", "id"
        )

        fun detectDefault(
            countryCode: String? = Locale.getDefault().country,
            language: StudioLanguage = StudioLanguage.HINDI
        ): PricingRegion {
            val normalizedCountry = countryCode?.trim()?.uppercase(Locale.ENGLISH).orEmpty()
            if (normalizedCountry.isNotEmpty()) {
                return if (normalizedCountry in VALUE_MARKET_COUNTRY_CODES) {
                    INDIA_INR
                } else {
                    GLOBAL_USD
                }
            }
            if (language.code in VALUE_MARKET_LANGUAGE_CODES) {
                return INDIA_INR
            }
            return GLOBAL_USD
        }
    }
}

enum class SubscriptionPlanTier(
    val id: String,
    val title: String,
    val globalTitle: String,
    val subtitle: String,
    val globalSubtitle: String,
    val isRecurring: Boolean,
    val supportsCycleSelector: Boolean
) {
    FREE(
        id = "free",
        title = "Free Mode",
        globalTitle = "Free Starter",
        subtitle = "83 टेम्पलेट व 27 भाषाएँ + Free BG Remover व QR • वॉटरमार्क + बैनर ऐड",
        globalSubtitle = "83 templates, 27 languages (RTL), Free BG Remover & QR • Watermark + Banner Ad",
        isRecurring = false,
        supportsCycleSelector = false
    ),
    TRIAL_297(
        id = "trial_297",
        title = "5-Day Ultimate Trial",
        globalTitle = "5-Day Ultimate Trial",
        subtitle = "आज ₹99 • 5 दिन सभी Ultimate फीचर्स + Bulk Create + HD Reels + Ad-Free",
        globalSubtitle = "Just $2.99 today • 5 days of full Ultimate Power + Bulk Create + 30fps HD Reels",
        isRecurring = true,
        supportsCycleSelector = false
    ),
    STARTER(
        id = "starter",
        title = "Starter",
        globalTitle = "Creator Starter",
        subtitle = "वॉटरमार्क-फ्री HD + 83 टेम्पलेट्स + BG Remover + QR स्टीकर (बैनर ऐड सहित)",
        globalSubtitle = "Watermark-free HD + 83 templates + Free BG Remover + QR Sticker (with banner ad)",
        isRecurring = true,
        supportsCycleSelector = true
    ),
    STANDARD(
        id = "standard",
        title = "Standard (सबसे लोकप्रिय)",
        globalTitle = "Business Standard (Most Popular)",
        subtitle = "100% Ad-Free + Animated 30fps HD Reels + 4-Shop Brand Kit + अनलिमिटेड Drafts",
        globalSubtitle = "100% Ad-Free + Animated 30fps HD Reels + 4-Brand Kit Switcher + Unlimited Drafts",
        isRecurring = true,
        supportsCycleSelector = true
    ),
    PRO_BUNDLE(
        id = "pro_bundle",
        title = "Pro Ultimate (सबसे फ़ायदेमंद)",
        globalTitle = "Pro Ultimate (Save 50% vs $120/yr Apps)",
        subtitle = "100% Ad-Free + Bulk Create (3-10) + 30fps HD Reels + Custom 2160px Print HD",
        globalSubtitle = "All-in-One: Bulk Create (3-10), 30fps HD Reels, 2160px Print & 4-Brand Kit",
        isRecurring = true,
        supportsCycleSelector = true
    );

    companion object {
        val paidTiers: List<SubscriptionPlanTier> = listOf(
            TRIAL_297,
            STARTER,
            STANDARD,
            PRO_BUNDLE
        )

        fun fromId(id: String?): SubscriptionPlanTier =
            entries.firstOrNull { it.id == id } ?: FREE
    }
}

data class PlanPricingQuote(
    val tier: SubscriptionPlanTier,
    val effectiveCycle: BillingCycle,
    val totalPayableInr: Int,
    val dueTodayInr: Int,
    val effectiveMonthlyInr: Int,
    val effectiveMonthlyLabel: String,
    val discountBadge: String,
    val autoPayTypeLabel: String,
    val includedFeatures: List<String>,
    val trialDays: Int = 0,
    val trialFeeLabel: String = "",
    val postTrialBreakdownLabel: String = "",
    val watermarkStatusLabel: String = "",
    val adStatusLabel: String = "",
    val keyHighlightLabel: String = "",
    val pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
    val totalPayableUsdCents: Int = 0,
    val dueTodayUsdCents: Int = 0,
    val effectiveMonthlyUsdCents: Int = 0,
    val displayPrimaryPrice: String = "",
    val displayButtonPrice: String = "",
    val competitorValueBadge: String = ""
)

data class ActiveSubscriptionState(
    val activeTier: SubscriptionPlanTier = SubscriptionPlanTier.FREE,
    val billingCycle: BillingCycle = BillingCycle.ONE_MONTH,
    val activatedAtMillis: Long = 0L,
    val currentPeriodEndMillis: Long = 0L,
    val autoPayEnabled: Boolean = false,
    val autoPayStartOrNextDateMillis: Long = 0L,
    val microPackRemainingExports: Int = 0,
    val trialEndMillis: Long = 0L,
    val mandateReference: String = "",
    val mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER,
    val autoVerified: Boolean = false,
    val renewalTier: SubscriptionPlanTier = SubscriptionCatalog.defaultRenewalTierFor(activeTier),
    val renewalCycle: BillingCycle = BillingCycle.THREE_MONTHS,
    val renewalAmountInr: Int = SubscriptionCatalog.defaultRenewalAmountFor(activeTier),
    val referralBonusExpiryMillis: Long = 0L,
    val referralSharesCount: Int = 0
) {
    fun isReferralProActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        referralBonusExpiryMillis > 0L && nowMillis <= referralBonusExpiryMillis

    fun isProAccessActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (isReferralProActive(nowMillis)) return true
        if (activeTier == SubscriptionPlanTier.FREE) return false
        return currentPeriodEndMillis > 0L && nowMillis <= currentPeriodEndMillis
    }

    fun isAdFreeActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        isReferralProActive(nowMillis) ||
            ((activeTier == SubscriptionPlanTier.STANDARD ||
                activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
                activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis))

    fun hasMultiBrandSwitcherAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.STANDARD ||
            activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)

    fun maxBrandProfilesAllowed(nowMillis: Long = System.currentTimeMillis()): Int =
        if (hasMultiBrandSwitcherAccess(nowMillis)) 4 else 1

    fun maxSavedDraftsAllowed(nowMillis: Long = System.currentTimeMillis()): Int = when {
        hasMultiBrandSwitcherAccess(nowMillis) -> Int.MAX_VALUE
        activeTier == SubscriptionPlanTier.STARTER && isProAccessActive(nowMillis) -> 10
        else -> 3
    }

    fun hasBulkCreateAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)

    fun hasCustomUltraHdAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)
}

data class PlanFeatureAuditItem(
    val label: String,
    val detail: String,
    val isUnlocked: Boolean
)

data class AdminPricingOverrides(
    val hiddenTierKeys: Set<String> = emptySet(),
    val inrPriceOverrides: Map<String, Int> = emptyMap(),
    val usdCentsOverrides: Map<String, Int> = emptyMap()
) {
    fun isTierHidden(tier: SubscriptionPlanTier, region: PricingRegion): Boolean {
        val scopedKey = "${regionScope(region)}:${tier.id}"
        return scopedKey in hiddenTierKeys || tier.id in hiddenTierKeys
    }

    fun isTierVisible(
        tier: SubscriptionPlanTier,
        region: PricingRegion,
        freeTrialEnabled: Boolean = true
    ): Boolean {
        if (tier == SubscriptionPlanTier.FREE) return true
        if (tier == SubscriptionPlanTier.TRIAL_297 && !freeTrialEnabled) return false
        return !isTierHidden(tier, region)
    }

    fun withTierHidden(
        tier: SubscriptionPlanTier,
        region: PricingRegion,
        hidden: Boolean
    ): AdminPricingOverrides {
        val scopedKey = "${regionScope(region)}:${tier.id}"
        val next = hiddenTierKeys.toMutableSet()
        next.remove(tier.id)
        if (hidden) next.add(scopedKey) else next.remove(scopedKey)
        return copy(hiddenTierKeys = next)
    }

    fun priceOverrideInr(tier: SubscriptionPlanTier, cycle: BillingCycle): Int? =
        inrPriceOverrides[priceKey(tier, cycle)]

    fun trialDueTodayOverrideInr(): Int? =
        inrPriceOverrides[TRIAL_TODAY_KEY]

    fun priceOverrideUsdCents(tier: SubscriptionPlanTier, cycle: BillingCycle): Int? =
        usdCentsOverrides[priceKey(tier, cycle)]

    fun trialDueTodayOverrideUsdCents(): Int? =
        usdCentsOverrides[TRIAL_TODAY_KEY]

    fun withInrPrice(tier: SubscriptionPlanTier, cycle: BillingCycle, amountInr: Int?): AdminPricingOverrides {
        val key = priceKey(tier, cycle)
        val next = inrPriceOverrides.toMutableMap()
        if (amountInr == null || amountInr <= 0 || amountInr == SubscriptionCatalog.defaultTotalInr(tier, cycle)) {
            next.remove(key)
        } else {
            next[key] = amountInr.coerceIn(1, 999_999)
        }
        return copy(inrPriceOverrides = next)
    }

    fun withInrTrialToday(amountInr: Int?): AdminPricingOverrides {
        val next = inrPriceOverrides.toMutableMap()
        if (amountInr == null || amountInr <= 0 || amountInr == SubscriptionCatalog.defaultDueTodayInr(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS)) {
            next.remove(TRIAL_TODAY_KEY)
        } else {
            next[TRIAL_TODAY_KEY] = amountInr.coerceIn(1, 99_999)
        }
        return copy(inrPriceOverrides = next)
    }

    fun withUsdCentsPrice(tier: SubscriptionPlanTier, cycle: BillingCycle, cents: Int?): AdminPricingOverrides {
        val key = priceKey(tier, cycle)
        val next = usdCentsOverrides.toMutableMap()
        if (cents == null || cents <= 0 || cents == SubscriptionCatalog.defaultTotalUsdCents(tier, cycle)) {
            next.remove(key)
        } else {
            next[key] = cents.coerceIn(50, 999_900)
        }
        return copy(usdCentsOverrides = next)
    }

    fun withUsdTrialTodayCents(cents: Int?): AdminPricingOverrides {
        val next = usdCentsOverrides.toMutableMap()
        if (cents == null || cents <= 0 || cents == SubscriptionCatalog.defaultDueTodayUsdCents(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS)) {
            next.remove(TRIAL_TODAY_KEY)
        } else {
            next[TRIAL_TODAY_KEY] = cents.coerceIn(50, 99_900)
        }
        return copy(usdCentsOverrides = next)
    }

    fun resetRegion(region: PricingRegion): AdminPricingOverrides {
        val prefix = "${regionScope(region)}:"
        val nextHidden = hiddenTierKeys.filterNot { it.startsWith(prefix) || !it.contains(':') }.toSet()
        return if (region == PricingRegion.INDIA_INR) {
            copy(hiddenTierKeys = nextHidden, inrPriceOverrides = emptyMap())
        } else {
            copy(hiddenTierKeys = nextHidden, usdCentsOverrides = emptyMap())
        }
    }

    fun encodeCompact(): String {
        val parts = mutableListOf<String>()
        if (hiddenTierKeys.isNotEmpty()) {
            parts.add("h=${hiddenTierKeys.sorted().joinToString(",")}")
        }
        if (inrPriceOverrides.isNotEmpty()) {
            parts.add("i=${inrPriceOverrides.toSortedMap().entries.joinToString(",") { "${it.key}:${it.value}" }}")
        }
        if (usdCentsOverrides.isNotEmpty()) {
            parts.add("u=${usdCentsOverrides.toSortedMap().entries.joinToString(",") { "${it.key}:${it.value}" }}")
        }
        return parts.joinToString("|")
    }

    companion object {
        val DEFAULT = AdminPricingOverrides()
        const val TRIAL_TODAY_KEY = "trial_today"

        fun regionScope(region: PricingRegion): String =
            if (region == PricingRegion.GLOBAL_USD) "usd" else "inr"

        fun priceKey(tier: SubscriptionPlanTier, cycle: BillingCycle): String =
            "${tier.id}_${if (tier == SubscriptionPlanTier.TRIAL_297) BillingCycle.THREE_MONTHS.id else cycle.id}"

        fun decodeCompact(raw: String?): AdminPricingOverrides {
            if (raw.isNullOrBlank()) return DEFAULT
            val hidden = mutableSetOf<String>()
            val inr = mutableMapOf<String, Int>()
            val usd = mutableMapOf<String, Int>()
            raw.split('|').forEach { segment ->
                val eq = segment.indexOf('=')
                if (eq <= 0) return@forEach
                val section = segment.substring(0, eq).trim()
                val body = segment.substring(eq + 1).trim()
                if (body.isBlank()) return@forEach
                when (section) {
                    "h" -> body.split(',').map { it.trim() }.filter { it.isNotBlank() }.forEach { hidden.add(it) }
                    "i" -> body.split(',').forEach { pair ->
                        val col = pair.indexOf(':')
                        if (col > 0) {
                            val k = pair.substring(0, col).trim()
                            val v = pair.substring(col + 1).trim().toIntOrNull()
                            if (k.isNotBlank() && v != null && v > 0) inr[k] = v
                        }
                    }
                    "u" -> body.split(',').forEach { pair ->
                        val col = pair.indexOf(':')
                        if (col > 0) {
                            val k = pair.substring(0, col).trim()
                            val v = pair.substring(col + 1).trim().toIntOrNull()
                            if (k.isNotBlank() && v != null && v > 0) usd[k] = v
                        }
                    }
                }
            }
            return AdminPricingOverrides(
                hiddenTierKeys = hidden,
                inrPriceOverrides = inr,
                usdCentsOverrides = usd
            )
        }
    }
}

object SubscriptionCatalog {

    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun activateReferralBonus(current: ActiveSubscriptionState, days: Int = 3): ActiveSubscriptionState {
        val now = System.currentTimeMillis()
        val bonusDuration = days * DAY_MILLIS
        val newExpiry = maxOf(now, current.referralBonusExpiryMillis) + bonusDuration
        return current.copy(
            referralBonusExpiryMillis = newExpiry,
            referralSharesCount = current.referralSharesCount + 1
        )
    }

    fun defaultRenewalTierFor(tier: SubscriptionPlanTier): SubscriptionPlanTier = when (tier) {
        SubscriptionPlanTier.FREE -> SubscriptionPlanTier.FREE
        SubscriptionPlanTier.STARTER -> SubscriptionPlanTier.STARTER
        SubscriptionPlanTier.STANDARD -> SubscriptionPlanTier.STANDARD
        SubscriptionPlanTier.TRIAL_297,
        SubscriptionPlanTier.PRO_BUNDLE -> SubscriptionPlanTier.PRO_BUNDLE
    }

    fun defaultRenewalAmountFor(tier: SubscriptionPlanTier): Int = when (defaultRenewalTierFor(tier)) {
        SubscriptionPlanTier.FREE -> 0
        SubscriptionPlanTier.STARTER -> 269
        SubscriptionPlanTier.STANDARD -> 328
        SubscriptionPlanTier.PRO_BUNDLE -> 407
        else -> 0
    }

    fun defaultTotalInr(tier: SubscriptionPlanTier, cycle: BillingCycle): Int = when (tier) {
        SubscriptionPlanTier.FREE -> 0
        SubscriptionPlanTier.TRIAL_297 -> 407
        SubscriptionPlanTier.STARTER -> when (cycle) {
            BillingCycle.ONE_MONTH -> 129
            BillingCycle.THREE_MONTHS -> 269
            BillingCycle.ONE_YEAR -> 899
        }
        SubscriptionPlanTier.STANDARD -> when (cycle) {
            BillingCycle.ONE_MONTH -> 159
            BillingCycle.THREE_MONTHS -> 328
            BillingCycle.ONE_YEAR -> 1099
        }
        SubscriptionPlanTier.PRO_BUNDLE -> when (cycle) {
            BillingCycle.ONE_MONTH -> 199
            BillingCycle.THREE_MONTHS -> 407
            BillingCycle.ONE_YEAR -> 1399
        }
    }

    fun defaultDueTodayInr(tier: SubscriptionPlanTier, cycle: BillingCycle): Int =
        if (tier == SubscriptionPlanTier.TRIAL_297) 99 else defaultTotalInr(tier, cycle)

    fun defaultTotalUsdCents(tier: SubscriptionPlanTier, cycle: BillingCycle): Int = when (tier) {
        SubscriptionPlanTier.FREE -> 0
        SubscriptionPlanTier.TRIAL_297 -> 1799
        SubscriptionPlanTier.STARTER -> when (cycle) {
            BillingCycle.ONE_MONTH -> 399
            BillingCycle.THREE_MONTHS -> 899
            BillingCycle.ONE_YEAR -> 2499
        }
        SubscriptionPlanTier.STANDARD -> when (cycle) {
            BillingCycle.ONE_MONTH -> 599
            BillingCycle.THREE_MONTHS -> 1299
            BillingCycle.ONE_YEAR -> 3999
        }
        SubscriptionPlanTier.PRO_BUNDLE -> when (cycle) {
            BillingCycle.ONE_MONTH -> 799
            BillingCycle.THREE_MONTHS -> 1799
            BillingCycle.ONE_YEAR -> 5999
        }
    }

    fun defaultDueTodayUsdCents(tier: SubscriptionPlanTier, cycle: BillingCycle): Int =
        if (tier == SubscriptionPlanTier.TRIAL_297) 299 else defaultTotalUsdCents(tier, cycle)

    fun auditChecklistFor(tier: SubscriptionPlanTier): List<PlanFeatureAuditItem> {
        val now = 1_800_000_000_000L
        val sampleState = if (tier == SubscriptionPlanTier.FREE) {
            ActiveSubscriptionState()
        } else {
            ActiveSubscriptionState(
                activeTier = tier,
                billingCycle = if (tier == SubscriptionPlanTier.TRIAL_297) BillingCycle.THREE_MONTHS else BillingCycle.ONE_MONTH,
                activatedAtMillis = now,
                currentPeriodEndMillis = now + 30L * DAY_MILLIS
            )
        }
        val draftsLimit = sampleState.maxSavedDraftsAllowed(now)
        val draftsText = if (draftsLimit == Int.MAX_VALUE) "Unlimited" else "$draftsLimit Drafts"
        return listOf(
            PlanFeatureAuditItem("83 Templates + 27 Languages (RTL)", "Free & All Tiers", true),
            PlanFeatureAuditItem("BG Remover + Multi-Product Rate Card + UPI QR", "Free & All Tiers", true),
            PlanFeatureAuditItem(
                "Watermark-Free HD Export",
                if (sampleState.isProAccessActive(now)) "Unlocked ✓" else "Watermark shown",
                sampleState.isProAccessActive(now)
            ),
            PlanFeatureAuditItem(
                "100% Ad-Free Studio",
                if (sampleState.isAdFreeActive(now)) "No Banner Ads ✓" else "Banner Ad active",
                sampleState.isAdFreeActive(now)
            ),
            PlanFeatureAuditItem(
                "Multi-Shop Brand Kit Switcher",
                "${sampleState.maxBrandProfilesAllowed(now)} Profile(s)",
                sampleState.hasMultiBrandSwitcherAccess(now)
            ),
            PlanFeatureAuditItem(
                "Saved Poster Drafts Limit",
                draftsText,
                draftsLimit >= 10
            ),
            PlanFeatureAuditItem(
                "Bulk Create & Weekly 5-Poster Pack",
                if (sampleState.hasBulkCreateAccess(now)) "Unlocked ✓" else "Pro / Trial Only",
                sampleState.hasBulkCreateAccess(now)
            ),
            PlanFeatureAuditItem(
                "Custom 2160px Print HD Export",
                if (sampleState.hasCustomUltraHdAccess(now)) "Unlocked ✓" else "Pro / Trial Only",
                sampleState.hasCustomUltraHdAccess(now)
            )
        )
    }

    fun quoteFor(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        region: PricingRegion = PricingRegion.INDIA_INR,
        overrides: AdminPricingOverrides = AdminPricingOverrides.DEFAULT
    ): PlanPricingQuote {
        val defaultUsdTotal = defaultTotalUsdCents(tier, selectedCycle)
        val usdTotalCents = overrides.priceOverrideUsdCents(tier, selectedCycle) ?: defaultUsdTotal
        val usdDueTodayCents = if (tier == SubscriptionPlanTier.TRIAL_297) {
            overrides.trialDueTodayOverrideUsdCents() ?: 299
        } else {
            usdTotalCents
        }
        val usdMonthlyBase = overrides.priceOverrideUsdCents(tier, BillingCycle.ONE_MONTH)
            ?: defaultTotalUsdCents(tier, BillingCycle.ONE_MONTH)

        if (region == PricingRegion.GLOBAL_USD) {
            return globalUsdQuoteFor(
                tier = tier,
                selectedCycle = selectedCycle,
                totalUsdCents = usdTotalCents,
                dueTodayUsdCents = usdDueTodayCents,
                baseMonthlyUsdCents = usdMonthlyBase,
                isCustomOverride = usdTotalCents != defaultUsdTotal ||
                    (tier == SubscriptionPlanTier.TRIAL_297 && usdDueTodayCents != 299)
            )
        }

        val inrQuote = buildDefaultInrQuote(tier, selectedCycle, usdTotalCents, usdDueTodayCents)
        if (tier == SubscriptionPlanTier.FREE) return inrQuote

        val defaultInrTotal = defaultTotalInr(tier, selectedCycle)
        val inrTotal = overrides.priceOverrideInr(tier, selectedCycle) ?: defaultInrTotal
        val inrDueToday = if (tier == SubscriptionPlanTier.TRIAL_297) {
            overrides.trialDueTodayOverrideInr() ?: 99
        } else {
            inrTotal
        }
        val hasCustomInr = inrTotal != defaultInrTotal ||
            (tier == SubscriptionPlanTier.TRIAL_297 && inrDueToday != 99)
        if (!hasCustomInr) return inrQuote

        val effCycle = inrQuote.effectiveCycle
        val effMo = Math.round(inrTotal.toFloat() / effCycle.months)
        val monthlyBase = overrides.priceOverrideInr(tier, BillingCycle.ONE_MONTH)
            ?: defaultTotalInr(tier, BillingCycle.ONE_MONTH)
        val savings = ((monthlyBase * effCycle.months) - inrTotal).coerceAtLeast(0)
        val pct = if (monthlyBase * effCycle.months > 0) {
            Math.round(savings.toFloat() * 100f / (monthlyBase * effCycle.months))
        } else 0
        return if (tier == SubscriptionPlanTier.TRIAL_297) {
            inrQuote.copy(
                totalPayableInr = inrTotal,
                dueTodayInr = inrDueToday,
                effectiveMonthlyInr = effMo,
                effectiveMonthlyLabel = "आज ${formatInr(inrDueToday)} • फिर ${formatInr(effMo)}/माह",
                discountBadge = "5-Day Ultimate Trial • आज ${formatInr(inrDueToday)}",
                autoPayTypeLabel = "5 दिन बाद 3 महीने Pro Ultimate (${formatInr(inrTotal)})",
                trialFeeLabel = "${formatInr(inrDueToday)} (5 दिन ट्रायल)",
                postTrialBreakdownLabel = "5 दिन बाद 3 महीने Pro Ultimate (${formatInr(inrTotal)})",
                displayPrimaryPrice = "${formatInr(inrDueToday)} आज",
                displayButtonPrice = "${formatInr(inrDueToday)} आज"
            )
        } else {
            inrQuote.copy(
                totalPayableInr = inrTotal,
                dueTodayInr = inrDueToday,
                effectiveMonthlyInr = effMo,
                effectiveMonthlyLabel = "${formatInr(effMo)}/माह",
                discountBadge = if (savings > 0) {
                    "${effCycle.label} • ${formatInr(savings)} बचत ($pct% छूट)"
                } else {
                    "${effCycle.label} • Custom Admin Price"
                },
                displayPrimaryPrice = formatInr(inrTotal),
                displayButtonPrice = formatInr(inrTotal)
            )
        }
    }

    private fun buildDefaultInrQuote(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        usdTotalCents: Int,
        usdDueTodayCents: Int
    ): PlanPricingQuote {

        return when (tier) {
            SubscriptionPlanTier.FREE -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.ONE_MONTH,
                totalPayableInr = 0,
                dueTodayInr = 0,
                effectiveMonthlyInr = 0,
                effectiveMonthlyLabel = "₹0 / हमेशा फ्री",
                discountBadge = "रोज़ाना फ्री इस्तेमाल",
                autoPayTypeLabel = "हमेशा फ्री • कोई पेमेंट नहीं",
                includedFeatures = listOf(
                    "सभी 83 टेम्पलेट्स (भारतीय उत्सव + Global Business Pack) और 27 भाषाएँ (अरबी RTL सहित) फ्री",
                    "1-Click Free BG Remover (बिना सर्वर खर्च फ़ोटो कटआउट) + Drag/Zoom QR कोड स्टीकर",
                    "1-टैप साइज़ (9:16 Reels, 1:1, 4:5, 16:9) + WhatsApp कैप्शन व डायरेक्ट शेयर",
                    "1 दुकान प्रोफ़ाइल व 3 Saved Drafts (वॉटरमार्क व बॉटम बैनर ऐड सहित)"
                ),
                watermarkStatusLabel = "छोटा वॉटरमार्क",
                adStatusLabel = "बॉटम बैनर ऐड",
                keyHighlightLabel = "1 प्रोफ़ाइल • 3 Drafts",
                pricingRegion = PricingRegion.INDIA_INR,
                totalPayableUsdCents = 0,
                dueTodayUsdCents = 0,
                effectiveMonthlyUsdCents = 0,
                displayPrimaryPrice = "₹0",
                displayButtonPrice = "₹0",
                competitorValueBadge = "3 ऐप्स की पावर एक साथ"
            )

            SubscriptionPlanTier.TRIAL_297 -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.THREE_MONTHS,
                totalPayableInr = 407,
                dueTodayInr = 99,
                effectiveMonthlyInr = 136,
                effectiveMonthlyLabel = "आज ₹99 • फिर ₹136/माह",
                discountBadge = "5-Day Ultimate Trial • आज ₹99",
                autoPayTypeLabel = "5 दिन बाद 3 महीने Pro Ultimate (₹407)",
                includedFeatures = listOf(
                    "आज 5-Day Trial ₹99 → 5 दिन बाद 3 महीने Pro Ultimate (₹407 • ₹136/माह)",
                    "5 दिन सभी Ultimate फीचर्स: Bulk Create (3–10 पोस्टर) + Custom 2160px Print HD",
                    "Animated 30fps HD MP4 Reels एक्सपोर्ट + Free BG Remover + Drag/Zoom QR स्टीकर",
                    "100% Ad-Free स्टूडियो + 4-Shop Brand Kit + 83 टेम्पलेट्स + 27 भाषाएँ (RTL सहित)"
                ),
                trialDays = 5,
                trialFeeLabel = "₹99 (5 दिन ट्रायल)",
                postTrialBreakdownLabel = "5 दिन बाद 3 महीने Pro Ultimate (₹407)",
                watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                adStatusLabel = "100% Ad-Free ✓",
                keyHighlightLabel = "5 दिन पूरा Ultimate",
                pricingRegion = PricingRegion.INDIA_INR,
                totalPayableUsdCents = usdTotalCents,
                dueTodayUsdCents = usdDueTodayCents,
                effectiveMonthlyUsdCents = 600,
                displayPrimaryPrice = "₹99 आज",
                displayButtonPrice = "₹99 आज",
                competitorValueBadge = "30fps Reels + Bulk + 2160px"
            )

            SubscriptionPlanTier.STARTER -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 129
                    BillingCycle.THREE_MONTHS -> 269
                    BillingCycle.ONE_YEAR -> 899
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "1 महीना • Starter"
                    BillingCycle.THREE_MONTHS -> "3 महीने • ₹118 बचत (30% छूट)"
                    BillingCycle.ONE_YEAR -> "1 साल • 5 महीने फ्री (₹649 बचत • 42% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन अनलिमिटेड वॉटरमार्क-फ्री HD PNG & JPG डाउनलोड (₹129/माह)"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन अनलिमिटेड वॉटरमार्क-फ्री HD डाउनलोड (सिर्फ ₹90/माह • ₹118 बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन अनलिमिटेड वॉटरमार्क-फ्री HD डाउनलोड (सिर्फ ₹75/माह • 5 महीने फ्री)"
                }
                val moUsd = Math.round(usdTotalCents.toFloat() / selectedCycle.months)
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = total,
                    dueTodayInr = total,
                    effectiveMonthlyInr = effectiveMo,
                    effectiveMonthlyLabel = "₹$effectiveMo/माह",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.label} (+${selectedCycle.days} दिन)",
                    includedFeatures = listOf(
                        cycleBenefitLine,
                        "सभी 83 टेम्पलेट्स (भारतीय + Global Business Pack) व 27 भाषाएँ (RTL अरबी सहित)",
                        "1-Click Free BG Remover + Drag/Zoom QR स्टीकर + Magic Remix & AI शायरी",
                        "1 दुकान Brand Kit + 10 Saved Drafts (बॉटम बैनर ऐड सहित)"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "बॉटम बैनर ऐड सहित",
                    keyHighlightLabel = "1 प्रोफ़ाइल • 10 Drafts",
                    pricingRegion = PricingRegion.INDIA_INR,
                    totalPayableUsdCents = usdTotalCents,
                    dueTodayUsdCents = usdDueTodayCents,
                    effectiveMonthlyUsdCents = moUsd,
                    displayPrimaryPrice = formatInr(total),
                    displayButtonPrice = formatInr(total),
                    competitorValueBadge = "Global ₹129+ से शुरू"
                )
            }

            SubscriptionPlanTier.STANDARD -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 159
                    BillingCycle.THREE_MONTHS -> 328
                    BillingCycle.ONE_YEAR -> 1099
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "सबसे लोकप्रिय • 1 महीना"
                    BillingCycle.THREE_MONTHS -> "सबसे लोकप्रिय • ₹149 बचत (31% छूट)"
                    BillingCycle.ONE_YEAR -> "सबसे लोकप्रिय • 5 महीने फ्री (₹809 बचत • 42% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन 100% Ad-Free स्टूडियो + वॉटरमार्क-फ्री HD + Animated MP4 Reels (₹159/माह)"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन 100% Ad-Free + Animated MP4 Reels (₹109/माह • ₹149 बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन 100% Ad-Free + Animated MP4 Reels (सिर्फ ₹92/माह • 5 महीने फ्री)"
                }
                val moUsd = Math.round(usdTotalCents.toFloat() / selectedCycle.months)
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = total,
                    dueTodayInr = total,
                    effectiveMonthlyInr = effectiveMo,
                    effectiveMonthlyLabel = "₹$effectiveMo/माह",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.label} (+${selectedCycle.days} दिन)",
                    includedFeatures = listOf(
                        cycleBenefitLine,
                        "Multi-Shop Brand Kit: 4 दुकानें/प्रोफ़ाइल सेव व 1-टैप ऑटो-अप्लाई (लोगो, रंग व फ़ॉन्ट)",
                        "अनलिमिटेड Drafts + 83 टेम्पलेट्स + 27 भाषाएँ + 30fps HD Reels Video एक्सपोर्ट",
                        "Free 1-Click BG Remover + Drag/Zoom QR स्टीकर + 100% Ad-Free अनुभव"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "4-Shop Kit • HD Reels",
                    pricingRegion = PricingRegion.INDIA_INR,
                    totalPayableUsdCents = usdTotalCents,
                    dueTodayUsdCents = usdDueTodayCents,
                    effectiveMonthlyUsdCents = moUsd,
                    displayPrimaryPrice = formatInr(total),
                    displayButtonPrice = formatInr(total),
                    competitorValueBadge = "4-Shop Kit + Reels"
                )
            }

            SubscriptionPlanTier.PRO_BUNDLE -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 199
                    BillingCycle.THREE_MONTHS -> 407
                    BillingCycle.ONE_YEAR -> 1399
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "सबसे फ़ायदेमंद • फुल पावर"
                    BillingCycle.THREE_MONTHS -> "सबसे फ़ायदेमंद • ₹190 बचत (32% छूट)"
                    BillingCycle.ONE_YEAR -> "सबसे फ़ायदेमंद • 5 महीने फ्री (₹989 बचत • 41% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन पूरा Pro Ultimate: Bulk Create + Custom 2160px HD + 30fps MP4 Reels (₹199/माह)"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन Bulk Create + Custom 2160px + 30fps MP4 Reels (₹136/माह • ₹190 बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन Bulk Create + Custom 2160px + 30fps MP4 Reels (सिर्फ ₹117/माह • 5 महीने फ्री)"
                }
                val moUsd = Math.round(usdTotalCents.toFloat() / selectedCycle.months)
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = total,
                    dueTodayInr = total,
                    effectiveMonthlyInr = effectiveMo,
                    effectiveMonthlyLabel = "₹$effectiveMo/माह",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.label} (+${selectedCycle.days} दिन)",
                    includedFeatures = listOf(
                        cycleBenefitLine,
                        "Bulk Create: एक साथ 3–10 पोस्टर ऑटो-ब्रांडिंग के साथ तैयार व डाउनलोड",
                        "Custom Print Size (2160px तक) + Animated 30fps HD MP4 Reels (WhatsApp/Insta)",
                        "4-Shop Brand Kit + 1-Click BG Remover + QR स्टीकर + 83 टेम्पलेट्स + 27 भाषाएँ"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "Bulk + 2160px + Reels",
                    pricingRegion = PricingRegion.INDIA_INR,
                    totalPayableUsdCents = usdTotalCents,
                    dueTodayUsdCents = usdDueTodayCents,
                    effectiveMonthlyUsdCents = moUsd,
                    displayPrimaryPrice = formatInr(total),
                    displayButtonPrice = formatInr(total),
                    competitorValueBadge = "3 ऐप्स से बेहतर क्वालिटी"
                )
            }
        }
    }

    private fun globalUsdQuoteFor(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        totalUsdCents: Int,
        dueTodayUsdCents: Int,
        baseMonthlyUsdCents: Int = defaultTotalUsdCents(tier, BillingCycle.ONE_MONTH),
        isCustomOverride: Boolean = false
    ): PlanPricingQuote {
        val baseQuote = when (tier) {
            SubscriptionPlanTier.FREE -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.ONE_MONTH,
                totalPayableInr = 0,
                dueTodayInr = 0,
                effectiveMonthlyInr = 0,
                effectiveMonthlyLabel = "$0 / Free Forever",
                discountBadge = "Daily Free Studio",
                autoPayTypeLabel = "No card required",
                includedFeatures = listOf(
                    "All 83 Templates (Festivals + Global Business Pack) & 27 Languages (incl. Arabic RTL)",
                    "1-Click Free On-Device BG Remover + Pinch/Drag QR Code Sticker",
                    "1-Tap Formats (9:16 Reels, 1:1, 4:5, 16:9) + AI Captions & Direct Share",
                    "1 Brand Profile & 3 Saved Drafts (includes subtle badge & banner ad)"
                ),
                watermarkStatusLabel = "Small Badge",
                adStatusLabel = "Banner Ad",
                keyHighlightLabel = "1 Profile • 3 Drafts",
                pricingRegion = PricingRegion.GLOBAL_USD,
                totalPayableUsdCents = 0,
                dueTodayUsdCents = 0,
                effectiveMonthlyUsdCents = 0,
                displayPrimaryPrice = "$0",
                displayButtonPrice = "$0",
                competitorValueBadge = "All 4 Super-Tools Included"
            )

            SubscriptionPlanTier.TRIAL_297 -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.THREE_MONTHS,
                totalPayableInr = 407,
                dueTodayInr = 99,
                effectiveMonthlyInr = 136,
                effectiveMonthlyLabel = "$2.99 today • then $6.00/mo",
                discountBadge = "5-Day Ultimate Trial • $2.99",
                autoPayTypeLabel = "Renews at $17.99 / 3 Months",
                includedFeatures = listOf(
                    "5-Day Trial for $2.99 today → continues into 3M Pro Ultimate ($17.99 • $6.00/mo)",
                    "Unlock Bulk Create (3–10 posters at once) + Custom 2160px Print-Grade HD",
                    "30fps Animated H.264 MP4 Reels Export + 1-Click Free BG Remover + QR Sticker",
                    "100% Ad-Free Studio + 4-Business Brand Kit + 83 Templates + 27 Languages (RTL)"
                ),
                trialDays = 5,
                trialFeeLabel = "$2.99 (5-Day Trial)",
                postTrialBreakdownLabel = "After 5 days: 3 Months Pro Ultimate ($17.99)",
                watermarkStatusLabel = "Watermark-Free ✓",
                adStatusLabel = "100% Ad-Free ✓",
                keyHighlightLabel = "5-Day Full Ultimate",
                pricingRegion = PricingRegion.GLOBAL_USD,
                totalPayableUsdCents = totalUsdCents,
                dueTodayUsdCents = dueTodayUsdCents,
                effectiveMonthlyUsdCents = 600,
                displayPrimaryPrice = "${formatUsdCents(dueTodayUsdCents)} today",
                displayButtonPrice = "${formatUsdCents(dueTodayUsdCents)} today",
                competitorValueBadge = "Save 50% vs $120/yr Pro"
            )

            SubscriptionPlanTier.STARTER -> {
                val effectiveMoCents = Math.round(totalUsdCents.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "1 Month • Starter"
                    BillingCycle.THREE_MONTHS -> "3 Months • Save 25% ($3.00/mo)"
                    BillingCycle.ONE_YEAR -> "1 Year • Save 48% ($2.08/mo)"
                }
                val cycleLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 days unlimited watermark-free HD PNG & JPG downloads (${formatUsdCents(totalUsdCents)}/mo)"
                    BillingCycle.THREE_MONTHS -> "90 days unlimited watermark-free HD exports (${formatUsdCents(effectiveMoCents)}/mo avg)"
                    BillingCycle.ONE_YEAR -> "365 days unlimited watermark-free HD exports (just ${formatUsdCents(effectiveMoCents)}/mo)"
                }
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 129
                        BillingCycle.THREE_MONTHS -> 269
                        BillingCycle.ONE_YEAR -> 899
                    },
                    dueTodayInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 129
                        BillingCycle.THREE_MONTHS -> 269
                        BillingCycle.ONE_YEAR -> 899
                    },
                    effectiveMonthlyInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 129
                        BillingCycle.THREE_MONTHS -> 90
                        BillingCycle.ONE_YEAR -> 75
                    },
                    effectiveMonthlyLabel = "${formatUsdCents(effectiveMoCents)}/mo",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.englishLabel} (+${selectedCycle.days} days)",
                    includedFeatures = listOf(
                        cycleLine,
                        "All 83 Templates (Festivals + Global Business Pack) & 27 Languages (incl. Arabic RTL)",
                        "1-Click Free BG Remover + Drag/Zoom QR Sticker + AI Copy & Offer Stamps",
                        "1 Brand Kit Profile + 10 Saved Drafts (keeps bottom banner ad)"
                    ),
                    watermarkStatusLabel = "Watermark-Free ✓",
                    adStatusLabel = "With Banner Ad",
                    keyHighlightLabel = "1 Profile • 10 Drafts",
                    pricingRegion = PricingRegion.GLOBAL_USD,
                    totalPayableUsdCents = totalUsdCents,
                    dueTodayUsdCents = dueTodayUsdCents,
                    effectiveMonthlyUsdCents = effectiveMoCents,
                    displayPrimaryPrice = formatUsdCents(totalUsdCents),
                    displayButtonPrice = formatUsdCents(totalUsdCents),
                    competitorValueBadge = "Beats $9.99/mo Design Apps"
                )
            }

            SubscriptionPlanTier.STANDARD -> {
                val effectiveMoCents = Math.round(totalUsdCents.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "Most Popular • 1 Month"
                    BillingCycle.THREE_MONTHS -> "Most Popular • Save 28%"
                    BillingCycle.ONE_YEAR -> "Most Popular • Save 44% ($3.33/mo)"
                }
                val cycleLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 days 100% Ad-Free Studio + Watermark-Free HD + 30fps MP4 Reels (${formatUsdCents(totalUsdCents)}/mo)"
                    BillingCycle.THREE_MONTHS -> "90 days 100% Ad-Free + Animated 30fps MP4 Reels (${formatUsdCents(effectiveMoCents)}/mo avg)"
                    BillingCycle.ONE_YEAR -> "365 days 100% Ad-Free + Animated 30fps MP4 Reels (just ${formatUsdCents(effectiveMoCents)}/mo)"
                }
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 159
                        BillingCycle.THREE_MONTHS -> 328
                        BillingCycle.ONE_YEAR -> 1099
                    },
                    dueTodayInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 159
                        BillingCycle.THREE_MONTHS -> 328
                        BillingCycle.ONE_YEAR -> 1099
                    },
                    effectiveMonthlyInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 159
                        BillingCycle.THREE_MONTHS -> 109
                        BillingCycle.ONE_YEAR -> 92
                    },
                    effectiveMonthlyLabel = "${formatUsdCents(effectiveMoCents)}/mo",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.englishLabel} (+${selectedCycle.days} days)",
                    includedFeatures = listOf(
                        cycleLine,
                        "Multi-Business Brand Kit: Save & 1-tap switch up to 4 brands (logo, colors & fonts)",
                        "Unlimited Saved Drafts + 83 Templates + 27 Languages (incl. RTL Arabic)",
                        "1-Click Free BG Remover + Drag/Zoom QR Sticker + Zero Banner Ads"
                    ),
                    watermarkStatusLabel = "Watermark-Free ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "4-Brand Kit • 30fps Reels",
                    pricingRegion = PricingRegion.GLOBAL_USD,
                    totalPayableUsdCents = totalUsdCents,
                    dueTodayUsdCents = dueTodayUsdCents,
                    effectiveMonthlyUsdCents = effectiveMoCents,
                    displayPrimaryPrice = formatUsdCents(totalUsdCents),
                    displayButtonPrice = formatUsdCents(totalUsdCents),
                    competitorValueBadge = "4x Value vs Single-Tool Apps"
                )
            }

            SubscriptionPlanTier.PRO_BUNDLE -> {
                val effectiveMoCents = Math.round(totalUsdCents.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "50% Cheaper vs $14.99/mo Pro Apps"
                    BillingCycle.THREE_MONTHS -> "Save 50% vs Global Competitors ($6.00/mo)"
                    BillingCycle.ONE_YEAR -> "50% Off $120/yr Standard ($5.00/mo)"
                }
                val cycleLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 days full Pro Ultimate: Bulk Create + Custom 2160px Print + 30fps HD MP4 Reels (${formatUsdCents(totalUsdCents)}/mo)"
                    BillingCycle.THREE_MONTHS -> "90 days Bulk Create + 2160px Print HD + 30fps MP4 Reels (${formatUsdCents(effectiveMoCents)}/mo avg)"
                    BillingCycle.ONE_YEAR -> "365 days full Pro Ultimate for $59.99/yr ($5.00/mo — half the $120/yr Canva/InVideo price)"
                }
                PlanPricingQuote(
                    tier = tier,
                    effectiveCycle = selectedCycle,
                    totalPayableInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 199
                        BillingCycle.THREE_MONTHS -> 407
                        BillingCycle.ONE_YEAR -> 1399
                    },
                    dueTodayInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 199
                        BillingCycle.THREE_MONTHS -> 407
                        BillingCycle.ONE_YEAR -> 1399
                    },
                    effectiveMonthlyInr = when (selectedCycle) {
                        BillingCycle.ONE_MONTH -> 199
                        BillingCycle.THREE_MONTHS -> 136
                        BillingCycle.ONE_YEAR -> 117
                    },
                    effectiveMonthlyLabel = "${formatUsdCents(effectiveMoCents)}/mo",
                    discountBadge = badge,
                    autoPayTypeLabel = "${selectedCycle.englishLabel} (+${selectedCycle.days} days)",
                    includedFeatures = listOf(
                        cycleLine,
                        "Bulk Create: Auto-brand & export 3–10 posters simultaneously in 1 tap",
                        "Custom 2160px Ultra-HD Print Export + 30fps Animated MP4 Reels (5.5 Mbps H.264)",
                        "4-Brand Kit Switcher + 1-Click Free BG Remover + Drag/Zoom QR + 83 Templates"
                    ),
                    watermarkStatusLabel = "Watermark-Free ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "Bulk + 2160px + 30fps Reels",
                    pricingRegion = PricingRegion.GLOBAL_USD,
                    totalPayableUsdCents = totalUsdCents,
                    dueTodayUsdCents = dueTodayUsdCents,
                    effectiveMonthlyUsdCents = effectiveMoCents,
                    displayPrimaryPrice = formatUsdCents(totalUsdCents),
                    displayButtonPrice = formatUsdCents(totalUsdCents),
                    competitorValueBadge = "Half the Price of $120/yr Apps"
                )
            }
        }
        if (!isCustomOverride || tier == SubscriptionPlanTier.FREE) return baseQuote
        val effCycle = baseQuote.effectiveCycle
        val effMoCents = Math.round(totalUsdCents.toFloat() / effCycle.months)
        val savingsCents = ((baseMonthlyUsdCents * effCycle.months) - totalUsdCents).coerceAtLeast(0)
        val pct = if (baseMonthlyUsdCents * effCycle.months > 0) {
            Math.round(savingsCents.toFloat() * 100f / (baseMonthlyUsdCents * effCycle.months))
        } else 0
        return if (tier == SubscriptionPlanTier.TRIAL_297) {
            baseQuote.copy(
                effectiveMonthlyUsdCents = effMoCents,
                effectiveMonthlyLabel = "${formatUsdCents(dueTodayUsdCents)} today • then ${formatUsdCents(effMoCents)}/mo",
                discountBadge = "5-Day Ultimate Trial • ${formatUsdCents(dueTodayUsdCents)}",
                autoPayTypeLabel = "Renews at ${formatUsdCents(totalUsdCents)} / 3 Months",
                trialFeeLabel = "${formatUsdCents(dueTodayUsdCents)} (5-Day Trial)",
                postTrialBreakdownLabel = "After 5 days: 3 Months Pro Ultimate (${formatUsdCents(totalUsdCents)})",
                displayPrimaryPrice = "${formatUsdCents(dueTodayUsdCents)} today",
                displayButtonPrice = "${formatUsdCents(dueTodayUsdCents)} today"
            )
        } else {
            baseQuote.copy(
                effectiveMonthlyUsdCents = effMoCents,
                effectiveMonthlyLabel = "${formatUsdCents(effMoCents)}/mo",
                discountBadge = if (savingsCents > 0) {
                    "${effCycle.englishLabel} • Save $pct% (${formatUsdCents(effMoCents)}/mo)"
                } else {
                    "${effCycle.englishLabel} • Custom Admin Price"
                },
                displayPrimaryPrice = formatUsdCents(totalUsdCents),
                displayButtonPrice = formatUsdCents(totalUsdCents)
            )
        }
    }

    fun formatUsdCents(cents: Int): String {
        if (cents <= 0) return "$0"
        val dollars = cents / 100
        val rem = cents % 100
        return String.format(Locale.ENGLISH, "$%d.%02d", dollars, rem)
    }

    fun computeAutoPayStartMillis(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        nowMillis: Long
    ): Long {
        if (!tier.isRecurring) return 0L
        return computePeriodEndMillis(tier, selectedCycle, nowMillis)
    }

    fun computePeriodEndMillis(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        nowMillis: Long
    ): Long {
        return when (tier) {
            SubscriptionPlanTier.FREE -> 0L
            SubscriptionPlanTier.TRIAL_297 -> nowMillis + 5L * DAY_MILLIS
            SubscriptionPlanTier.STARTER,
            SubscriptionPlanTier.STANDARD,
            SubscriptionPlanTier.PRO_BUNDLE -> nowMillis + selectedCycle.days.toLong() * DAY_MILLIS
        }
    }

    fun computeTrialWindow(nowMillis: Long): Pair<Long, Long> =
        nowMillis to (nowMillis + 5L * DAY_MILLIS)

    fun computePostTrialPlanEndMillis(trialEndMillis: Long): Long =
        trialEndMillis + 90L * DAY_MILLIS

    fun generateMandateReference(tier: SubscriptionPlanTier, nowMillis: Long): String {
        val code = when (tier) {
            SubscriptionPlanTier.TRIAL_297 -> "TRIAL"
            SubscriptionPlanTier.STARTER -> "STRT"
            SubscriptionPlanTier.STANDARD -> "STND"
            SubscriptionPlanTier.PRO_BUNDLE -> "PROB"
            else -> "PLAN"
        }
        val suffix = ((nowMillis / 1000L) % 90000L) + 10000L
        return "UB-UPI-$code-$suffix"
    }

    fun activateSubscription(
        tier: SubscriptionPlanTier,
        selectedCycle: BillingCycle,
        nowMillis: Long = System.currentTimeMillis(),
        mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER
    ): ActiveSubscriptionState {
        if (tier == SubscriptionPlanTier.FREE) {
            return ActiveSubscriptionState()
        }
        val quote = quoteFor(tier, selectedCycle)
        val periodEnd = computePeriodEndMillis(tier, quote.effectiveCycle, nowMillis)
        val nextRenewalDate = computeAutoPayStartMillis(tier, quote.effectiveCycle, nowMillis)
        val trialEnd = if (tier == SubscriptionPlanTier.TRIAL_297) periodEnd else 0L
        val mandateRef = if (tier.isRecurring) generateMandateReference(tier, nowMillis) else ""
        val renewalTier = defaultRenewalTierFor(tier)
        val renewalAmount = defaultRenewalAmountFor(tier)
        return ActiveSubscriptionState(
            activeTier = tier,
            billingCycle = quote.effectiveCycle,
            activatedAtMillis = nowMillis,
            currentPeriodEndMillis = periodEnd,
            autoPayEnabled = tier.isRecurring,
            autoPayStartOrNextDateMillis = nextRenewalDate,
            microPackRemainingExports = 0,
            trialEndMillis = trialEnd,
            mandateReference = mandateRef,
            mandateProvider = mandateProvider,
            autoVerified = true,
            renewalTier = renewalTier,
            renewalCycle = BillingCycle.THREE_MONTHS,
            renewalAmountInr = renewalAmount
        )
    }

    fun cancelAutoPayKeepPeriod(state: ActiveSubscriptionState): ActiveSubscriptionState {
        if (!state.autoPayEnabled) return state
        return state.copy(
            autoPayEnabled = false,
            autoPayStartOrNextDateMillis = 0L
        )
    }

    fun formatDate(millis: Long): String {
        if (millis <= 0L) return "—"
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        return formatter.format(Date(millis))
    }

    fun formatInr(amount: Int): String {
        return when {
            amount >= 1000 -> {
                val thousands = amount / 1000
                val remainder = amount % 1000
                String.format(Locale.ENGLISH, "₹%d,%03d", thousands, remainder)
            }
            else -> "₹$amount"
        }
    }
}

enum class UpiPaymentCallbackStatus {
    SUCCESS,
    SUBMITTED,
    FAILURE,
    CANCELLED
}

object MerchantUpiConfig {
    const val MERCHANT_NAME = "Sudhir Singh (UtsavBhasha Studio)"
    const val PAYMENT_PROVIDER = "Dodo Payments"
    const val LOCKED_MERCHANT_NAME = MERCHANT_NAME
    const val LOCKED_UPI_ID = ""

    fun lockedPayableAmountInr(tier: SubscriptionPlanTier, cycle: BillingCycle): Int {
        return SubscriptionCatalog.quoteFor(tier, cycle, PricingRegion.INDIA_INR).dueTodayInr
    }

    fun lockedPayableAmountUsdCents(tier: SubscriptionPlanTier, cycle: BillingCycle): Int {
        return SubscriptionCatalog.quoteFor(tier, cycle, PricingRegion.GLOBAL_USD).dueTodayUsdCents
    }

    fun generateTransactionRef(
        tier: SubscriptionPlanTier,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val code = when (tier) {
            SubscriptionPlanTier.TRIAL_297 -> "TRL"
            SubscriptionPlanTier.STARTER -> "STR"
            SubscriptionPlanTier.STANDARD -> "STD"
            SubscriptionPlanTier.PRO_BUNDLE -> "PRO"
            SubscriptionPlanTier.FREE -> "FRE"
        }
        return "UB$code${nowMillis % 100000000L}"
    }

    fun parseUpiResponseStatus(responseRaw: String?): UpiPaymentCallbackStatus {
        if (responseRaw.isNullOrBlank()) return UpiPaymentCallbackStatus.CANCELLED
        val normalized = responseRaw.lowercase(Locale.ENGLISH)
        val statusPair = normalized.split("&")
            .firstOrNull { it.trim().startsWith("status=") }
            ?.substringAfter("status=")
            ?.trim()
        return when (statusPair) {
            "success" -> UpiPaymentCallbackStatus.SUCCESS
            "submitted", "pending" -> UpiPaymentCallbackStatus.SUBMITTED
            "failure", "failed" -> UpiPaymentCallbackStatus.FAILURE
            else -> if (normalized.contains("responsecode=00")) {
                UpiPaymentCallbackStatus.SUCCESS
            } else if (normalized.contains("failure") || normalized.contains("failed")) {
                UpiPaymentCallbackStatus.FAILURE
            } else {
                UpiPaymentCallbackStatus.CANCELLED
            }
        }
    }

    fun hasConfiguredTarget(
        configuredValue: String,
        tier: SubscriptionPlanTier,
        cycle: BillingCycle? = null
    ): Boolean {
        val raw = configuredValue.trim()
        if (raw.isBlank() ||
            raw.equals(PAYMENT_PROVIDER, ignoreCase = true) ||
            raw.contains("@upi", ignoreCase = true)
        ) {
            return false
        }
        val selectedTarget = extractTierTarget(raw, tier, cycle) ?: return false
        return isValidDodoTarget(selectedTarget)
    }

    fun hasConfiguredOperatorTarget(
        configuredOperatorIds: String,
        deviceCount: Int,
        cycleMonths: Int = 1
    ): Boolean {
        val raw = configuredOperatorIds.trim()
        if (raw.isBlank() || raw.contains("@upi", ignoreCase = true)) return false
        val selected = extractOperatorTarget(raw, deviceCount, cycleMonths) ?: return false
        return isValidDodoTarget(selected)
    }

    private fun isValidDodoTarget(target: String): Boolean {
        return target.startsWith("https://", ignoreCase = true) ||
            target.startsWith("pdt_", ignoreCase = true) ||
            target.startsWith("pdc_", ignoreCase = true)
    }

    fun resolveDodoCheckoutUrl(
        configuredValue: String,
        tier: SubscriptionPlanTier,
        cycle: BillingCycle,
        customerName: String = "",
        customerEmail: String = "",
        customerUid: String = "",
        pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
        returnUrl: String = "utsavbhasha://checkout/return"
    ): String? {
        val raw = configuredValue.trim()
        if (raw.isBlank() ||
            raw.equals(PAYMENT_PROVIDER, ignoreCase = true) ||
            raw.contains("@upi", ignoreCase = true)
        ) {
            return null
        }

        val selectedTarget = extractTierTarget(raw, tier, cycle) ?: return null
        val baseUrl = toDodoBaseCheckoutUrl(selectedTarget) ?: return null

        val sep = if (baseUrl.contains("?")) "&" else "?"
        val params = buildList {
            add("quantity=1")
            if (customerName.isNotBlank()) {
                add("fullName=${java.net.URLEncoder.encode(customerName.trim(), "UTF-8")}")
            }
            if (customerEmail.isNotBlank()) {
                add("email=${java.net.URLEncoder.encode(customerEmail.trim(), "UTF-8")}")
            }
            if (returnUrl.isNotBlank()) {
                add("redirect_url=${java.net.URLEncoder.encode(returnUrl, "UTF-8")}")
            }
            if (customerUid.isNotBlank()) {
                add("metadata_firebase_uid=${java.net.URLEncoder.encode(customerUid.trim(), "UTF-8")}")
            }
            add("metadata_role=customer")
            add("metadata_tier=${java.net.URLEncoder.encode(tier.id, "UTF-8")}")
            add("metadata_cycle=${java.net.URLEncoder.encode(cycle.id, "UTF-8")}")
            add("metadata_region=${java.net.URLEncoder.encode(pricingRegion.currencyCode, "UTF-8")}")
            add("metadata_plan=${java.net.URLEncoder.encode("${tier.id}_${cycle.id}", "UTF-8")}")
        }
        return "$baseUrl$sep${params.joinToString("&")}"
    }

    fun resolveOperatorDodoCheckoutUrl(
        configuredOperatorIds: String,
        deviceCount: Int,
        cycleMonths: Int,
        customerName: String = "",
        customerEmail: String = "",
        customerUid: String = "",
        pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
        returnUrl: String = "utsavbhasha://checkout/return"
    ): String? {
        val raw = configuredOperatorIds.trim()
        if (raw.isBlank() || raw.contains("@upi", ignoreCase = true)) return null
        val safeSeats = OperatorPricingPolicy.clampDevices(deviceCount)
        val cycleId = when (cycleMonths) {
            3 -> "3m"
            12 -> "1y"
            else -> "1m"
        }
        val selectedTarget = extractOperatorTarget(raw, safeSeats, cycleMonths) ?: return null
        val baseUrl = toDodoBaseCheckoutUrl(selectedTarget) ?: return null

        val sep = if (baseUrl.contains("?")) "&" else "?"
        val params = buildList {
            add("quantity=1")
            if (customerName.isNotBlank()) {
                add("fullName=${java.net.URLEncoder.encode(customerName.trim(), "UTF-8")}")
            }
            if (customerEmail.isNotBlank()) {
                add("email=${java.net.URLEncoder.encode(customerEmail.trim(), "UTF-8")}")
            }
            if (returnUrl.isNotBlank()) {
                add("redirect_url=${java.net.URLEncoder.encode(returnUrl, "UTF-8")}")
            }
            if (customerUid.isNotBlank()) {
                add("metadata_firebase_uid=${java.net.URLEncoder.encode(customerUid.trim(), "UTF-8")}")
            }
            add("metadata_role=print_operator")
            add("metadata_device_seats=$safeSeats")
            add("metadata_cycle=$cycleId")
            add("metadata_region=${java.net.URLEncoder.encode(pricingRegion.currencyCode, "UTF-8")}")
            add("metadata_plan=${java.net.URLEncoder.encode("op_${safeSeats}_${cycleId}", "UTF-8")}")
        }
        return "$baseUrl$sep${params.joinToString("&")}"
    }

    private fun toDodoBaseCheckoutUrl(selectedTarget: String): String? = when {
        selectedTarget.startsWith("https://", ignoreCase = true) -> selectedTarget
        selectedTarget.startsWith("pdt_", ignoreCase = true) ||
            selectedTarget.startsWith("pdc_", ignoreCase = true) ->
            "https://checkout.dodopayments.com/buy/$selectedTarget"
        else -> null
    }

    private fun isDirectUrl(raw: String): Boolean =
        raw.startsWith("https://", ignoreCase = true) || raw.startsWith("http://", ignoreCase = true)

    private fun extractOperatorTarget(raw: String, deviceCount: Int, cycleMonths: Int): String? {
        if (!raw.contains(";") && !raw.contains(",")) {
            if (isDirectUrl(raw) || (!raw.contains(":") && !raw.contains("="))) {
                return raw.trim().takeIf { it.isNotBlank() }
            }
        }
        val safeSeats = OperatorPricingPolicy.clampDevices(deviceCount)
        val cycleId = when (cycleMonths) {
            3 -> "3m"
            12 -> "1y"
            else -> "1m"
        }
        val exactCycleKeys = listOf(
            "op${safeSeats}_$cycleId",
            "op_${safeSeats}_$cycleId",
            "operator_${safeSeats}d_$cycleId",
            "operator_${safeSeats}_$cycleId"
        )
        val seatFallbackKeys = listOf(
            "op$safeSeats",
            "op_$safeSeats",
            "operator_${safeSeats}d",
            "operator_$safeSeats"
        )
        val entries = raw.split(';', ',')
            .map { it.trim() }
            .filter { it.isNotBlank() }

        for (candidateSet in listOf(exactCycleKeys, seatFallbackKeys)) {
            for (entry in entries) {
                if (isDirectUrl(entry)) continue
                val idx = entry.indexOfAny(charArrayOf(':', '='))
                if (idx > 0) {
                    val key = entry.substring(0, idx).trim().lowercase(Locale.ENGLISH)
                    val value = entry.substring(idx + 1).trim()
                    if (key in candidateSet && value.isNotBlank()) {
                        return value
                    }
                }
            }
        }
        return entries.firstOrNull { isDirectUrl(it) || (!it.contains(':') && !it.contains('=')) }
            ?.takeIf { it.isNotBlank() }
    }

    private fun extractTierTarget(
        raw: String,
        tier: SubscriptionPlanTier,
        cycle: BillingCycle? = null
    ): String? {
        if (!raw.contains(";") && !raw.contains(",")) {
            if (isDirectUrl(raw)) {
                return raw.trim().takeIf { it.isNotBlank() }
            }
            val idx = raw.indexOfAny(charArrayOf(':', '='))
            if (idx > 0) {
                val singleKey = raw.substring(0, idx).trim().lowercase(Locale.ENGLISH)
                val singleVal = raw.substring(idx + 1).trim()
                val tierKeys = tierKeyCandidates(tier)
                val cycleKeys = cycle?.let { tierCycleKeyCandidates(tier, it) }.orEmpty()
                return if (singleKey in cycleKeys || singleKey in tierKeys) {
                    singleVal.takeIf { it.isNotBlank() }
                } else {
                    null
                }
            }
            return raw.trim().takeIf { it.isNotBlank() }
        }
        val entries = raw.split(';', ',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val cycleKeys = cycle?.let { tierCycleKeyCandidates(tier, it) }.orEmpty()
        val tierKeys = tierKeyCandidates(tier)

        // 1. Exact tier + cycle match (highest priority)
        if (cycleKeys.isNotEmpty()) {
            for (entry in entries) {
                if (isDirectUrl(entry)) continue
                val idx = entry.indexOfAny(charArrayOf(':', '='))
                if (idx > 0) {
                    val key = entry.substring(0, idx).trim().lowercase(Locale.ENGLISH)
                    val value = entry.substring(idx + 1).trim()
                    if (key in cycleKeys && value.isNotBlank()) {
                        return value
                    }
                }
            }
        }

        // 2. Tier-level fallback match (backward compatible with trial/starter/standard/pro)
        for (entry in entries) {
            if (isDirectUrl(entry)) continue
            val idx = entry.indexOfAny(charArrayOf(':', '='))
            if (idx > 0) {
                val key = entry.substring(0, idx).trim().lowercase(Locale.ENGLISH)
                val value = entry.substring(idx + 1).trim()
                if (key in tierKeys && value.isNotBlank()) {
                    return value
                }
            }
        }

        // 3. Unkeyed single collection ID / direct HTTPS URL fallback (e.g. pdc_xxx)
        val fallback = entries.firstOrNull { isDirectUrl(it) || (!it.contains(':') && !it.contains('=')) }
        return fallback?.takeIf { it.isNotBlank() }
    }

    private fun tierKeyCandidates(tier: SubscriptionPlanTier): List<String> = when (tier) {
        SubscriptionPlanTier.TRIAL_297 -> listOf("trial", "trial_297")
        SubscriptionPlanTier.STARTER -> listOf("starter")
        SubscriptionPlanTier.STANDARD -> listOf("standard")
        SubscriptionPlanTier.PRO_BUNDLE -> listOf("pro", "pro_bundle", "ultimate")
        SubscriptionPlanTier.FREE -> listOf("free")
    }

    private fun tierCycleKeyCandidates(tier: SubscriptionPlanTier, cycle: BillingCycle): List<String> {
        val c = cycle.id.lowercase(Locale.ENGLISH)
        return when (tier) {
            SubscriptionPlanTier.TRIAL_297 -> listOf("trial_$c", "trial_297_$c", "trial_5d")
            SubscriptionPlanTier.STARTER -> listOf("starter_$c")
            SubscriptionPlanTier.STANDARD -> listOf("standard_$c")
            SubscriptionPlanTier.PRO_BUNDLE -> listOf("pro_$c", "pro_bundle_$c", "ultimate_$c")
            SubscriptionPlanTier.FREE -> listOf("free_$c")
        }
    }
}

