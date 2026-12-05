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

enum class SubscriptionPlanTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val isRecurring: Boolean,
    val supportsCycleSelector: Boolean
) {
    FREE(
        id = "free",
        title = "Free Mode",
        subtitle = "75 टेम्पलेट व 12 भाषाएँ रोज़ फ्री • वॉटरमार्क + बॉटम बैनर ऐड",
        isRecurring = false,
        supportsCycleSelector = false
    ),
    MICRO_PACK(
        id = "micro_pack",
        title = "Micro-Pack (₹9)",
        subtitle = "24 घंटे • 5 पोस्टर वॉटरमार्क-फ्री + Ad-Free",
        isRecurring = true,
        supportsCycleSelector = false
    ),
    TRIAL_297(
        id = "trial_297",
        title = "5-Day Trial",
        subtitle = "5 दिन फ्री ट्रायल • पूरा Pro + Bulk Create + Ad-Free",
        isRecurring = true,
        supportsCycleSelector = false
    ),
    STARTER(
        id = "starter",
        title = "Starter",
        subtitle = "वॉटरमार्क-फ्री HD + सभी 75 टेम्पलेट्स (बैनर ऐड सहित)",
        isRecurring = true,
        supportsCycleSelector = true
    ),
    STANDARD(
        id = "standard",
        title = "Standard (सबसे लोकप्रिय)",
        subtitle = "100% Ad-Free + 4-Shop Brand Kit + अनलिमिटेड Drafts",
        isRecurring = true,
        supportsCycleSelector = true
    ),
    PRO_BUNDLE(
        id = "pro_bundle",
        title = "Pro Bundle (सबसे फ़ायदेमंद)",
        subtitle = "100% Ad-Free + Bulk Create (3-10 पोस्टर) + Custom 2160px HD",
        isRecurring = true,
        supportsCycleSelector = true
    );

    companion object {
        val paidTiers: List<SubscriptionPlanTier> = listOf(
            MICRO_PACK,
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
    val keyHighlightLabel: String = ""
)

data class ActiveSubscriptionState(
    val activeTier: SubscriptionPlanTier = SubscriptionPlanTier.FREE,
    val billingCycle: BillingCycle = BillingCycle.ONE_MONTH,
    val activatedAtMillis: Long = 0L,
    val currentPeriodEndMillis: Long = 0L,
    val autoPayEnabled: Boolean = false,
    val autoPayStartOrNextDateMillis: Long = 0L,
    val microPackRemainingExports: Int = 5,
    val trialEndMillis: Long = 0L,
    val mandateReference: String = "",
    val mandateProvider: String = "UPI / PhonePe",
    val autoVerified: Boolean = false,
    val renewalTier: SubscriptionPlanTier = SubscriptionCatalog.defaultRenewalTierFor(activeTier),
    val renewalCycle: BillingCycle = BillingCycle.THREE_MONTHS,
    val renewalAmountInr: Int = SubscriptionCatalog.defaultRenewalAmountFor(activeTier)
) {
    fun isProAccessActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (activeTier == SubscriptionPlanTier.FREE) return false
        return currentPeriodEndMillis == 0L || nowMillis <= currentPeriodEndMillis
    }

    fun isAdFreeActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.STANDARD ||
            activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297 ||
            activeTier == SubscriptionPlanTier.MICRO_PACK) && isProAccessActive(nowMillis)

    fun hasMultiBrandSwitcherAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.STANDARD ||
            activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)

    fun maxBrandProfilesAllowed(nowMillis: Long = System.currentTimeMillis()): Int =
        if (hasMultiBrandSwitcherAccess(nowMillis)) 4 else 1

    fun maxSavedDraftsAllowed(nowMillis: Long = System.currentTimeMillis()): Int = when {
        hasMultiBrandSwitcherAccess(nowMillis) -> Int.MAX_VALUE
        (activeTier == SubscriptionPlanTier.STARTER || activeTier == SubscriptionPlanTier.MICRO_PACK) &&
            isProAccessActive(nowMillis) -> 10
        else -> 3
    }

    fun hasBulkCreateAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)

    fun hasCustomUltraHdAccess(nowMillis: Long = System.currentTimeMillis()): Boolean =
        (activeTier == SubscriptionPlanTier.PRO_BUNDLE ||
            activeTier == SubscriptionPlanTier.TRIAL_297) && isProAccessActive(nowMillis)
}

object SubscriptionCatalog {

    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun defaultRenewalTierFor(tier: SubscriptionPlanTier): SubscriptionPlanTier = when (tier) {
        SubscriptionPlanTier.FREE -> SubscriptionPlanTier.FREE
        SubscriptionPlanTier.MICRO_PACK,
        SubscriptionPlanTier.STARTER -> SubscriptionPlanTier.STARTER
        SubscriptionPlanTier.TRIAL_297,
        SubscriptionPlanTier.STANDARD -> SubscriptionPlanTier.STANDARD
        SubscriptionPlanTier.PRO_BUNDLE -> SubscriptionPlanTier.PRO_BUNDLE
    }

    fun defaultRenewalAmountFor(tier: SubscriptionPlanTier): Int = when (defaultRenewalTierFor(tier)) {
        SubscriptionPlanTier.FREE -> 0
        SubscriptionPlanTier.STARTER -> 129
        SubscriptionPlanTier.STANDARD -> 249
        SubscriptionPlanTier.PRO_BUNDLE -> 399
        else -> 0
    }

    fun quoteFor(tier: SubscriptionPlanTier, selectedCycle: BillingCycle): PlanPricingQuote {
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
                    "सभी 75 टेम्पलेट्स (इंगेजमेंट, शादी, सालगिरह, भक्ति व 8 दुकान श्रेणियाँ) फ्री",
                    "सभी 12 भारतीय भाषाएँ + फ़ोटो, नाम, फ़ोन, ऑफर स्टैम्प व CTA पट्टी",
                    "1-टैप साइज़ (9:16 Status, 1:1, 4:5, 16:9) + WhatsApp कैप्शन व शेयर",
                    "1 दुकान प्रोफ़ाइल व 3 Saved Drafts (वॉटरमार्क व बॉटम बैनर ऐड सहित)"
                ),
                watermarkStatusLabel = "छोटा वॉटरमार्क",
                adStatusLabel = "बॉटम बैनर ऐड",
                keyHighlightLabel = "1 प्रोफ़ाइल • 3 Drafts"
            )

            SubscriptionPlanTier.MICRO_PACK -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.ONE_MONTH,
                totalPayableInr = 9,
                dueTodayInr = 9,
                effectiveMonthlyInr = 9,
                effectiveMonthlyLabel = "₹9 • 24 घंटे / 5 पोस्टर",
                discountBadge = "24 घंटे • 5 पोस्टर",
                autoPayTypeLabel = "आगे 3 महीने Starter (₹129)",
                includedFeatures = listOf(
                    "24 घंटे के लिए 5 पोस्टर 100% वॉटरमार्क-फ्री HD (PNG/JPG) डाउनलोड",
                    "24 घंटे Ad-Free अनुभव (कोई बैनर ऐड नहीं)",
                    "सभी 75 टेम्पलेट्स (इंगेजमेंट, शादी, सालगिरह, दुकान व सभी त्यौहार) + 12 भाषाएँ",
                    "Magic Remix, Offer Stamp, CTA पट्टी व 10 Saved Drafts तक"
                ),
                watermarkStatusLabel = "5 पोस्टर वॉटरमार्क-फ्री ✓",
                adStatusLabel = "24h Ad-Free ✓",
                keyHighlightLabel = "तुरंत काम के लिए बेस्ट"
            )

            SubscriptionPlanTier.TRIAL_297 -> PlanPricingQuote(
                tier = tier,
                effectiveCycle = BillingCycle.THREE_MONTHS,
                totalPayableInr = 249,
                dueTodayInr = 0,
                effectiveMonthlyInr = 83,
                effectiveMonthlyLabel = "₹83/माह (3 महीने ₹249)",
                discountBadge = "5-Day Trial • आज ₹0",
                autoPayTypeLabel = "5 दिन बाद 3 महीने Standard (₹249)",
                includedFeatures = listOf(
                    "आज ₹0 • 5 दिन पूरा Pro + Bulk Create (एक साथ 3-10 पोस्टर) अनलॉक",
                    "5 दिन 100% Ad-Free स्टूडियो + अनलिमिटेड वॉटरमार्क-फ्री HD (2160px तक)",
                    "Multi-Shop Brand Kit (4 दुकानें सेव & 1-टैप स्विच) + अनलिमिटेड Drafts",
                    "5 दिन बाद Standard 3-महीने प्लान ₹249 (₹83/माह • 16% बचत)"
                ),
                trialDays = 5,
                trialFeeLabel = "₹0 (5 दिन ट्रायल)",
                postTrialBreakdownLabel = "3 महीने Standard (₹249 • 16% छूट)",
                watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                adStatusLabel = "100% Ad-Free ✓",
                keyHighlightLabel = "5 दिन पूरा Pro एक्सेस"
            )

            SubscriptionPlanTier.STARTER -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 49
                    BillingCycle.THREE_MONTHS -> 129
                    BillingCycle.ONE_YEAR -> 399
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "1 महीना • Starter"
                    BillingCycle.THREE_MONTHS -> "3 महीने • ₹18 बचत (12% छूट)"
                    BillingCycle.ONE_YEAR -> "1 साल • ₹189 बचत (32% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन अनलिमिटेड वॉटरमार्क-फ्री HD PNG & JPG डाउनलोड (₹49/माह)"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन अनलिमिटेड वॉटरमार्क-फ्री HD डाउनलोड (सिर्फ ₹43/माह • ₹18 बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन अनलिमिटेड वॉटरमार्क-फ्री HD डाउनलोड (सिर्फ ₹33/माह • ₹189 बचत)"
                }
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
                        "सभी 75 टेम्पलेट्स (इंगेजमेंट, शादी, सालगिरह, भक्ति व 8 दुकान श्रेणियाँ) + 12 भाषाएँ",
                        "Magic Remix, Fun & Shayari AI कैप्शन, Offer Stamp व CTA पट्टी",
                        "1 दुकान Brand Kit + 10 Saved Drafts (बॉटम बैनर ऐड सहित)"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "बॉटम बैनर ऐड सहित",
                    keyHighlightLabel = "1 प्रोफ़ाइल • 10 Drafts"
                )
            }

            SubscriptionPlanTier.STANDARD -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 99
                    BillingCycle.THREE_MONTHS -> 249
                    BillingCycle.ONE_YEAR -> 799
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "सबसे लोकप्रिय • 1 महीना"
                    BillingCycle.THREE_MONTHS -> "सबसे लोकप्रिय • ₹48 बचत (16% छूट)"
                    BillingCycle.ONE_YEAR -> "सबसे लोकप्रिय • ₹389 बचत (33% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन 100% Ad-Free स्टूडियो (कोई बैनर ऐड नहीं) + अनलिमिटेड वॉटरमार्क-फ्री HD"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन 100% Ad-Free (कोई बैनर ऐड नहीं • ₹83/माह • ₹48 बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन 100% Ad-Free + अनलिमिटेड HD (सिर्फ ₹67/माह • ₹389 बचत)"
                }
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
                        "अनलिमिटेड Saved Drafts + सभी 75 टेम्पलेट्स, 12 भाषाएँ व AI कैप्शन",
                        "Starter के सभी फीचर्स + बिना किसी बैनर ऐड का क्लीन अनुभव"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "4-Shop Kit • अनलिमिटेड Drafts"
                )
            }

            SubscriptionPlanTier.PRO_BUNDLE -> {
                val total = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> 199
                    BillingCycle.THREE_MONTHS -> 399
                    BillingCycle.ONE_YEAR -> 1199
                }
                val effectiveMo = Math.round(total.toFloat() / selectedCycle.months)
                val badge = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "सबसे फ़ायदेमंद • फुल पावर"
                    BillingCycle.THREE_MONTHS -> "सबसे फ़ायदेमंद • ₹198 बचत (33% छूट)"
                    BillingCycle.ONE_YEAR -> "सबसे फ़ायदेमंद • ₹1,189 बचत (50% छूट)"
                }
                val cycleBenefitLine = when (selectedCycle) {
                    BillingCycle.ONE_MONTH -> "30 दिन पूरा Pro: Standard के सभी फीचर्स + 100% Ad-Free + वॉटरमार्क-फ्री"
                    BillingCycle.THREE_MONTHS -> "पूरे 90 दिन Bulk Create + Custom 2160px + 100% Ad-Free (सिर्फ ₹133/माह • 33% बचत)"
                    BillingCycle.ONE_YEAR -> "पूरे 365 दिन Bulk Create + Custom 2160px + 100% Ad-Free (सिर्फ ₹100/माह • 50% बचत)"
                }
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
                        "Bulk Create: एक साथ 3–10 त्योहार पोस्टर ऑटो-ब्रांडिंग के साथ तैयार व डाउनलोड",
                        "Custom Print Size (2160px तक) — बैनर, पंपलेट व होर्डिंग प्रिंट क्वालिटी",
                        "4-Shop Brand Kit स्विचर + अनलिमिटेड Drafts + सभी 75 टेम्पलेट्स"
                    ),
                    watermarkStatusLabel = "वॉटरमार्क-फ्री ✓",
                    adStatusLabel = "100% Ad-Free ✓",
                    keyHighlightLabel = "Bulk Create + 2160px HD"
                )
            }
        }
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
            SubscriptionPlanTier.MICRO_PACK -> nowMillis + DAY_MILLIS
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
            SubscriptionPlanTier.MICRO_PACK -> "MICR"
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
        mandateProvider: String = "UPI / PhonePe"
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
            microPackRemainingExports = if (tier == SubscriptionPlanTier.MICRO_PACK) 5 else 0,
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
    const val LOCKED_UPI_ID = "9454174724@ybl"
    const val LOCKED_MERCHANT_NAME = "Mr PRAVENDRA KUMAR"

    fun lockedPayableAmountInr(tier: SubscriptionPlanTier, cycle: BillingCycle): Int {
        return SubscriptionCatalog.quoteFor(tier, cycle).dueTodayInr
    }

    fun generateTransactionRef(
        tier: SubscriptionPlanTier,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val code = when (tier) {
            SubscriptionPlanTier.MICRO_PACK -> "MIC"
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
}
