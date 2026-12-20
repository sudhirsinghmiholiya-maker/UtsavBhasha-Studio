package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.TelephonyManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminPricingOverrides
import com.example.model.BillingCycle
import com.example.model.CompliancePolicies
import com.example.model.MerchantUpiConfig
import com.example.model.PlanPricingQuote
import com.example.model.PricingRegion
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminMarketPreviewStrip(
    selectedOverride: PricingRegion?,
    effectiveRegion: PricingRegion,
    onSelectRegion: (PricingRegion?) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_inline_market_preview_strip")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Admin Market Test (${effectiveRegion.currencyCode}) — आम यूज़र्स को सिर्फ़ 1 ऑटो-डिटेक्ट मार्केट दिखता है",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedOverride == PricingRegion.INDIA_INR,
                    onClick = { onSelectRegion(PricingRegion.INDIA_INR) },
                    label = { Text("🇮🇳 INR Plans") },
                    modifier = Modifier.testTag("inline_admin_inr_chip")
                )
                FilterChip(
                    selected = selectedOverride == PricingRegion.GLOBAL_USD,
                    onClick = { onSelectRegion(PricingRegion.GLOBAL_USD) },
                    label = { Text("🌍 USD Plans") },
                    modifier = Modifier.testTag("inline_admin_usd_chip")
                )
                FilterChip(
                    selected = selectedOverride == null,
                    onClick = { onSelectRegion(null) },
                    label = { Text("Auto") },
                    modifier = Modifier.testTag("inline_admin_auto_chip")
                )
            }
        }
    }
}

fun detectDevicePricingRegion(
    context: Context,
    language: StudioLanguage
): PricingRegion {
    val telephonyCountry = runCatching {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        tm?.networkCountryIso?.takeIf { it.isNotBlank() }
            ?: tm?.simCountryIso?.takeIf { it.isNotBlank() }
    }.getOrNull()
    val localeCountry = runCatching { Locale.getDefault().country }.getOrNull()
    val resolvedCountry = telephonyCountry ?: localeCountry
    return PricingRegion.detectDefault(
        countryCode = resolvedCountry,
        language = language
    )
}

@Composable
fun ActiveSubscriptionStatusCard(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    pricingRegion: PricingRegion? = null,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val effectiveRegion = pricingRegion ?: remember(context, selectedLanguage) {
        detectDevicePricingRegion(context, selectedLanguage)
    }
    val isGlobalUsd = effectiveRegion == PricingRegion.GLOBAL_USD
    val tier = activeSubscription.activeTier
    val isPaidActive = tier != SubscriptionPlanTier.FREE && activeSubscription.isProAccessActive()
    val startStr = SubscriptionCatalog.formatDate(activeSubscription.activatedAtMillis)
    val periodEndStr = SubscriptionCatalog.formatDate(activeSubscription.currentPeriodEndMillis)
    val nextAutoPayStr = SubscriptionCatalog.formatDate(activeSubscription.autoPayStartOrNextDateMillis)
    val isTrial = tier == SubscriptionPlanTier.TRIAL_297

    val renewalQuote = remember(activeSubscription.renewalTier, activeSubscription.renewalCycle, effectiveRegion) {
        SubscriptionCatalog.quoteFor(
            tier = activeSubscription.renewalTier,
            selectedCycle = activeSubscription.renewalCycle,
            region = effectiveRegion
        )
    }
    val trialQuote = remember(effectiveRegion) {
        SubscriptionCatalog.quoteFor(
            tier = SubscriptionPlanTier.TRIAL_297,
            selectedCycle = BillingCycle.THREE_MONTHS,
            region = effectiveRegion
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPaidActive || isProUnlocked) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_plan_status_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isPaidActive || isProUnlocked) Icons.Default.Verified else Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = if (isPaidActive || isProUnlocked) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when {
                                isPaidActive && isGlobalUsd -> "Active Plan: ${tier.globalTitle}"
                                isPaidActive -> "सक्रिय प्लान: ${tier.title}"
                                else -> "Free Starter Mode"
                            },
                            fontFamily = selectedLanguage.fontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isPaidActive && activeSubscription.autoVerified) {
                            Surface(
                                color = Color(0xFF15803D),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Active ✓",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                        .testTag("auto_verified_badge")
                                )
                            }
                        }
                    }

                    Text(
                        text = when {
                            isGlobalUsd && isTrial && isPaidActive && activeSubscription.autoPayEnabled ->
                                "Trial Period: $startStr to $periodEndStr (+5 days • ${trialQuote.displayButtonPrice})"
                            isGlobalUsd && isTrial && isPaidActive ->
                                "Renewal paused • Trial remains active until $periodEndStr"
                            isGlobalUsd && isPaidActive && tier.isRecurring && activeSubscription.autoPayEnabled ->
                                "${activeSubscription.billingCycle.englishLabel} (+${activeSubscription.billingCycle.days} days) • Valid until $periodEndStr"
                            isGlobalUsd && isPaidActive && tier.isRecurring ->
                                "Renewal paused • Plan active until $periodEndStr"
                            isGlobalUsd ->
                                "Pick your preferred plan or ${trialQuote.displayButtonPrice} 5-Day Ultimate Trial below (${MerchantUpiConfig.PAYMENT_PROVIDER})"
                            isTrial && isPaidActive && activeSubscription.autoPayEnabled ->
                                "ट्रायल अवधि: $startStr से $periodEndStr (+5 दिन • आज ₹99)"
                            isTrial && isPaidActive && !activeSubscription.autoPayEnabled ->
                                "रिन्यूअल बंद किया गया • ट्रायल $periodEndStr तक सक्रिय रहेगा"
                            isPaidActive && tier.isRecurring && activeSubscription.autoPayEnabled ->
                                "${activeSubscription.billingCycle.label} (+${activeSubscription.billingCycle.days} दिन) • वैधता: $periodEndStr तक"
                            isPaidActive && tier.isRecurring && !activeSubscription.autoPayEnabled ->
                                "रिन्यूअल बंद किया गया • प्लान $periodEndStr तक सक्रिय रहेगा"
                            else ->
                                "नीचे से अपना पसंदीदा प्लान या ₹99 का 5-Day Ultimate Trial चुनें (${MerchantUpiConfig.PAYMENT_PROVIDER})"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isPaidActive && tier.isRecurring) {
                val renewalAmountStr = renewalQuote.displayPrimaryPrice
                val renewalTierName = if (isGlobalUsd) {
                    activeSubscription.renewalTier.globalTitle
                } else {
                    activeSubscription.renewalTier.title
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_mandate_details_box")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = MerchantUpiConfig.PAYMENT_PROVIDER,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (activeSubscription.mandateReference.isNotBlank()) {
                                Text(
                                    text = "Ref: ${activeSubscription.mandateReference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isTrial) {
                            Text(
                                text = if (isGlobalUsd) {
                                    "Trial window: $startStr to $periodEndStr (5 days • ${trialQuote.displayButtonPrice} → ${renewalQuote.displayPrimaryPrice} / 3M)"
                                } else {
                                    "ट्रायल अवधि: $startStr से $periodEndStr (5 दिन • आज ₹99 → फिर ₹407 / 3 महीने)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("active_trial_window_text")
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (activeSubscription.autoPayEnabled) {
                                    Icons.Default.Autorenew
                                } else {
                                    Icons.Default.CheckCircle
                                },
                                contentDescription = null,
                                tint = if (activeSubscription.autoPayEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color(0xFF15803D)
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when {
                                    isGlobalUsd && activeSubscription.autoPayEnabled ->
                                        "Next 3M renewal ($renewalTierName): $nextAutoPayStr ($renewalAmountStr / 3 Months)"
                                    isGlobalUsd ->
                                        "Renewal paused • No upcoming charge (Active until $periodEndStr)"
                                    activeSubscription.autoPayEnabled ->
                                        "अगला 3-महीने रिन्यूअल ($renewalTierName): $nextAutoPayStr ($renewalAmountStr / 3 महीने)"
                                    else ->
                                        "रिन्यूअल बंद किया गया • कोई आगामी शुल्क नहीं ($periodEndStr तक सक्रिय)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("active_autopay_date_text")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MultiTierPricingSection(
    activeSubscription: ActiveSubscriptionState,
    selectedBillingCycle: BillingCycle,
    selectedLanguage: StudioLanguage = StudioLanguage.HINDI,
    selectedPricingRegion: PricingRegion? = null,
    freeTrialEnabled: Boolean = true,
    pricingOverrides: AdminPricingOverrides = AdminPricingOverrides.DEFAULT,
    onSelectPricingRegion: (PricingRegion) -> Unit = {},
    onSelectBillingCycle: (BillingCycle) -> Unit,
    onActivatePlanImmediate: (SubscriptionPlanTier, BillingCycle, PricingRegion) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewStartMillis = remember(activeSubscription.activatedAtMillis) {
        System.currentTimeMillis()
    }
    // Single Market Auto-Detection (no manual switcher shown to users)
    val activeRegion = selectedPricingRegion ?: remember(context, selectedLanguage) {
        detectDevicePricingRegion(context, selectedLanguage)
    }
    val isGlobalUsd = activeRegion == PricingRegion.GLOBAL_USD

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_tier_pricing_section")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (isGlobalUsd) {
                        "Choose Your Plan & Billing Cycle"
                    } else {
                        "अपना प्लान और अवधि चुनें"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isGlobalUsd) {
                        "Half the price of $120/yr design tools • 83 Templates, 27 Languages (RTL), BG Remover, QR & 30fps HD Reels"
                    } else {
                        "तुरंत सक्रियण • 83 टेम्पलेट, 27 भाषाएँ (RTL), Free BG Remover, QR व 30fps HD Reels"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Duration Switcher at Top: "1 महीना" / "1 Month" | "3 महीने" / "3 Months" | "1 साल" / "1 Year"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BillingCycle.entries.forEach { cycle ->
                    val selected = cycle == selectedBillingCycle
                    val isYearly = cycle == BillingCycle.ONE_YEAR
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            selected -> MaterialTheme.colorScheme.primary
                            isYearly -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = if (selected || isYearly) 1.5.dp else 1.dp,
                            color = when {
                                selected -> MaterialTheme.colorScheme.primary
                                isYearly -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("billing_cycle_${cycle.id}")
                            .clickable { onSelectBillingCycle(cycle) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (isGlobalUsd) cycle.englishLabel else cycle.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = when {
                                    selected -> MaterialTheme.colorScheme.onPrimary
                                    isYearly -> MaterialTheme.colorScheme.onTertiaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (isYearly) {
                                Surface(
                                    color = if (selected) Color(0xFFFBBF24) else MaterialTheme.colorScheme.tertiary,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (isGlobalUsd) "Best Value • Save ~50%" else "सबसे फ़ायदेमंद • 5 महीने फ्री",
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        color = if (selected) Color(0xFF450A0A) else MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isGlobalUsd) {
                                        "+${cycle.days} days"
                                    } else {
                                        if (cycle == BillingCycle.ONE_MONTH) "+30 दिन" else "+90 दिन"
                                    },
                                    fontSize = 10.sp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Quick Comparison Bar across all tiers
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_comparison_strip")
            ) {
                Text(
                    text = if (isGlobalUsd) {
                        "Compare Tiers: Free ($0) → Starter ($3.99+, No Watermark) → Standard ($5.99+, Ad-Free + Reels + 4 Brands) → Pro Ultimate ($7.99+, Bulk 10x + 2160px HD)"
                    } else {
                        "अंतर समझें: Free (ऐड+वॉटरमार्क) → Starter (₹129+, वॉटरमार्क-फ्री) → Standard (₹159+, Ad-Free + Reels + 4-Shop Kit) → Pro Ultimate (₹199+, Bulk + 2160px)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            // Competitor Comparison Matrix: Why No Poster/Video App Beats UtsavBhasha
            SuperAppComparisonCard(isGlobalUsd = isGlobalUsd)

            // Free Mode Card so users always see what's free + what's upgraded in paid tiers
            FreeModeOverviewCard(
                isCurrentFree = activeSubscription.activeTier == SubscriptionPlanTier.FREE ||
                    !activeSubscription.isProAccessActive(),
                pricingRegion = activeRegion
            )

            val visibleTiers = remember(freeTrialEnabled, pricingOverrides, activeRegion) {
                SubscriptionPlanTier.paidTiers.filter { tier ->
                    pricingOverrides.isTierVisible(tier, activeRegion, freeTrialEnabled)
                }
            }
            visibleTiers.forEach { tier ->
                val quote = SubscriptionCatalog.quoteFor(
                    tier = tier,
                    selectedCycle = selectedBillingCycle,
                    region = activeRegion,
                    overrides = pricingOverrides
                )
                val periodEndMillis = SubscriptionCatalog.computePeriodEndMillis(
                    tier = tier,
                    selectedCycle = quote.effectiveCycle,
                    nowMillis = previewStartMillis
                )
                val isCurrentTier = activeSubscription.activeTier == tier &&
                    (!tier.supportsCycleSelector || activeSubscription.billingCycle == quote.effectiveCycle) &&
                    activeSubscription.isProAccessActive()

                PlanPricingCard(
                    tier = tier,
                    quote = quote,
                    previewStartMillis = previewStartMillis,
                    periodEndMillis = periodEndMillis,
                    isCurrentActive = isCurrentTier,
                    onActivateClick = {
                        onActivatePlanImmediate(tier, quote.effectiveCycle, activeRegion)
                    }
                )
            }
        }
    }
}

@Composable
private fun SuperAppComparisonCard(isGlobalUsd: Boolean) {
    val rows = remember(isGlobalUsd) {
        if (isGlobalUsd) {
            listOf(
                Triple("Templates + Global Pack", "83 Built-In ✓", "Indian only / Paid"),
                Triple("27 Languages + Arabic RTL", "Bundled Fonts ✓", "No Indic / RTL"),
                Triple("1-Click BG Remover", "Free On-Device ✓", "$120/yr Pro Only"),
                Triple("Drag/Zoom QR Sticker", "1-Tap Pinch ✓", "External App"),
                Triple("Animated MP4 Reels", "30fps 5.5Mbps ✓", "Watermarked / Paid"),
                Triple("Bulk 10x + 4 Brand Kits", "1-Tap Auto ✓", "Manual 1-by-1"),
                Triple("Yearly Cost", "$24.99–$59.99 ✓", "$120+ / year")
            )
        } else {
            listOf(
                Triple("83 टेम्पलेट + Global पैक", "83 शामिल ✓", "सीमित / पेड"),
                Triple("27 भाषाएँ + अरबी RTL", "सभी फ़ॉन्ट फ्री ✓", "3–10 भाषाएँ"),
                Triple("1-Click BG Remover", "मुफ़्त On-Device ✓", "$120/yr में अलग"),
                Triple("Drag/Zoom QR स्टीकर", "1-टैप पिंच/ड्रैग ✓", "मैनुअल अपलोड"),
                Triple("Animated MP4 Reels", "30fps Full HD ✓", "बैनर ऐड / बेसिक"),
                Triple("Bulk 10x + 4-Shop Kit", "1-टैप बैच ✓", "महंगा Add-on"),
                Triple("सालाना कीमत", "₹899–₹1,399 ✓", "₹2,500–₹9,900/yr")
            )
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("super_app_comparison_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGlobalUsd) {
                        "Why UtsavBhasha Beats $120/yr Apps"
                    } else {
                        "क्वालिटी व फीचर तुलना (3 ऐप्स एक साथ)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    color = Color(0xFF15803D),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isGlobalUsd) "2x Lower Cost" else "#1 Super-App",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGlobalUsd) "Feature" else "फीचर",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.35f)
                )
                Text(
                    text = "UtsavBhasha",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (isGlobalUsd) "Others" else "अन्य ऐप्स",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.95f)
                )
            }

            rows.forEachIndexed { idx, (feature, ours, theirs) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1.35f)
                    )
                    Text(
                        text = ours,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF15803D),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = theirs,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.95f)
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FreeModeOverviewCard(
    isCurrentFree: Boolean,
    pricingRegion: PricingRegion
) {
    val freeQuote = remember(pricingRegion) {
        SubscriptionCatalog.quoteFor(
            tier = SubscriptionPlanTier.FREE,
            selectedCycle = BillingCycle.ONE_MONTH,
            region = pricingRegion
        )
    }
    val isGlobal = pricingRegion == PricingRegion.GLOBAL_USD
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        ),
        border = BorderStroke(
            width = if (isCurrentFree) 1.5.dp else 1.dp,
            color = if (isCurrentFree) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pricing_card_free")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val activeTag = if (isCurrentFree) {
                        if (isGlobal) " (Active)" else " (सक्रिय)"
                    } else {
                        ""
                    }
                    Text(
                        text = (if (isGlobal) freeQuote.tier.globalTitle else freeQuote.tier.title) + activeTag,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGlobal) freeQuote.tier.globalSubtitle else freeQuote.tier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = freeQuote.displayPrimaryPrice,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = if (isGlobal) "Free Forever" else "हमेशा फ्री",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            PlanEntitlementBadgesRow(quote = freeQuote)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                freeQuote.includedFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanEntitlementBadgesRow(quote: PlanPricingQuote) {
    val isWatermarkFree = quote.tier != SubscriptionPlanTier.FREE
    val isAdFree = quote.tier == SubscriptionPlanTier.STANDARD ||
        quote.tier == SubscriptionPlanTier.PRO_BUNDLE ||
        quote.tier == SubscriptionPlanTier.TRIAL_297

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (quote.watermarkStatusLabel.isNotBlank()) {
            Surface(
                color = if (isWatermarkFree) Color(0xFFDCFCE7) else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = quote.watermarkStatusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isWatermarkFree) Color(0xFF166534) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        if (quote.adStatusLabel.isNotBlank()) {
            Surface(
                color = if (isAdFree) Color(0xFFDBEAFE) else Color(0xFFFEF3C7),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = quote.adStatusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isAdFree) Color(0xFF1E40AF) else Color(0xFF92400E),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        if (quote.keyHighlightLabel.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = quote.keyHighlightLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun PlanPricingCard(
    tier: SubscriptionPlanTier,
    quote: PlanPricingQuote,
    previewStartMillis: Long,
    periodEndMillis: Long,
    isCurrentActive: Boolean,
    onActivateClick: () -> Unit
) {
    val startDateStr = SubscriptionCatalog.formatDate(previewStartMillis)
    val endDateStr = SubscriptionCatalog.formatDate(periodEndMillis)
    val isGlobal = quote.pricingRegion == PricingRegion.GLOBAL_USD
    val isHighlighted = tier == SubscriptionPlanTier.STANDARD ||
        tier == SubscriptionPlanTier.PRO_BUNDLE ||
        tier == SubscriptionPlanTier.TRIAL_297

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentActive) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
            } else if (isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
        ),
        border = BorderStroke(
            width = if (isCurrentActive || tier == SubscriptionPlanTier.PRO_BUNDLE || tier == SubscriptionPlanTier.TRIAL_297) 1.5.dp else 1.dp,
            color = if (isCurrentActive) {
                MaterialTheme.colorScheme.tertiary
            } else if (tier == SubscriptionPlanTier.PRO_BUNDLE || tier == SubscriptionPlanTier.TRIAL_297) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pricing_card_${tier.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isGlobal) tier.globalTitle else tier.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGlobal) tier.globalSubtitle else tier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = quote.displayPrimaryPrice,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = quote.effectiveMonthlyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("monthly_avg_${tier.id}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = quote.discountBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = quote.autoPayTypeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PlanEntitlementBadgesRow(quote = quote)

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                quote.includedFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = when {
                            isGlobal && tier == SubscriptionPlanTier.TRIAL_297 ->
                                "5-Day Trial ($startDateStr – $endDateStr • $2.99) → Renews 3M Pro Ultimate ($17.99)"
                            isGlobal ->
                                "Valid: $startDateStr to $endDateStr (${quote.effectiveCycle.englishLabel})"
                            tier == SubscriptionPlanTier.TRIAL_297 ->
                                "आज 5-Day Trial ($startDateStr – $endDateStr • ₹99) → 5 दिन बाद 3 महीने Pro Ultimate (₹407)"
                            else ->
                                "वैधता: $startDateStr से $endDateStr (${quote.effectiveCycle.label})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("autopay_preview_${tier.id}")
                    )
                }
            }

            Button(
                onClick = onActivateClick,
                enabled = !isCurrentActive,
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("activate_plan_${tier.id}")
            ) {
                Text(
                    text = when {
                        isCurrentActive && isGlobal -> "Active Plan ✓"
                        isCurrentActive -> "सक्रिय प्लान (Active) ✓"
                        isGlobal -> "Unlock Plan (${quote.displayButtonPrice})"
                        else -> "पेमेंट करें / प्लान चालू करें (${quote.displayButtonPrice})"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DemoPlanSwitcherCard(
    activeSubscription: ActiveSubscriptionState,
    selectedBillingCycle: BillingCycle,
    pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
    onDemoSwitchPlan: (SubscriptionPlanTier, BillingCycle) -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("demo_plan_switcher_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Column {
                    Text(
                        text = if (isGlobalUsd) "Preview Plan Switcher" else "Demo / Test Plan Switcher",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGlobalUsd) {
                            "Instant preview of any tier (${selectedBillingCycle.englishLabel})"
                        } else {
                            "किसी भी प्लान (${selectedBillingCycle.label}) को तुरंत टेस्ट करें"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubscriptionPlanTier.entries.forEach { tier ->
                    val isActiveTier = activeSubscription.activeTier == tier &&
                        (tier == SubscriptionPlanTier.FREE || activeSubscription.isProAccessActive())
                    FilterChip(
                        selected = isActiveTier,
                        onClick = { onDemoSwitchPlan(tier, selectedBillingCycle) },
                        label = {
                            Text(
                                text = if (isGlobalUsd) tier.globalTitle else tier.title,
                                fontWeight = if (isActiveTier) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("demo_switch_${tier.id}")
                    )
                }
            }
        }
    }
}

@Composable
fun PlanActivatedNoticeDialog(
    activeSubscription: ActiveSubscriptionState,
    pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
    pricingOverrides: AdminPricingOverrides = AdminPricingOverrides.DEFAULT,
    onDismiss: () -> Unit
) {
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    val activeUntilStr = SubscriptionCatalog.formatDate(activeSubscription.currentPeriodEndMillis)
    val nextChargeStr = SubscriptionCatalog.formatDate(activeSubscription.autoPayStartOrNextDateMillis)
    val renewalQuote = remember(activeSubscription.renewalTier, activeSubscription.renewalCycle, pricingRegion, pricingOverrides) {
        SubscriptionCatalog.quoteFor(
            tier = activeSubscription.renewalTier,
            selectedCycle = activeSubscription.renewalCycle,
            region = pricingRegion,
            overrides = pricingOverrides
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = null,
                tint = Color(0xFF15803D)
            )
        },
        title = {
            Text(
                text = if (isGlobalUsd) "Plan Activated Successfully ✓" else "बधाई हो! प्लान सक्रिय हो गया ✓",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("plan_activated_notice_title")
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isGlobalUsd) {
                        "Your ${activeSubscription.activeTier.globalTitle} plan is active until $activeUntilStr. All premium templates, HD exports, and Reels are now unlocked."
                    } else {
                        "आपका ${activeSubscription.activeTier.title} प्लान $activeUntilStr तक सक्रिय है। अब सभी प्रीमियम त्योहार पोस्टर, HD एक्सपोर्ट और स्टूडियो फीचर्स अनलॉक हो गए हैं।"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (isGlobalUsd) {
                        "Next renewal: $nextChargeStr (${renewalQuote.displayPrimaryPrice} / 3 Months)"
                    } else {
                        "अगला रिन्यूअल: $nextChargeStr (${renewalQuote.displayPrimaryPrice} / 3 महीने)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("acknowledge_plan_notice_button")
            ) {
                Text(if (isGlobalUsd) "Open Studio" else "स्टूडियो इस्तेमाल करें")
            }
        }
    )
}

@Composable
fun PlanUpiPaymentDialog(
    tier: SubscriptionPlanTier,
    cycle: BillingCycle,
    pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
    pricingOverrides: AdminPricingOverrides = AdminPricingOverrides.DEFAULT,
    configuredPaymentId: String = "",
    customerName: String = "",
    customerEmail: String = "",
    customerUid: String = "",
    isAdminVerified: Boolean = false,
    onPaymentVerified: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val quote = remember(tier, cycle, pricingRegion, pricingOverrides) {
        SubscriptionCatalog.quoteFor(tier, cycle, pricingRegion, pricingOverrides)
    }
    val txnRef = remember(tier, cycle) { MerchantUpiConfig.generateTransactionRef(tier) }
    val isTrialTier = tier == SubscriptionPlanTier.TRIAL_297
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    val checkoutUrl = remember(configuredPaymentId, tier, quote.effectiveCycle, customerName, customerEmail, customerUid, pricingRegion) {
        MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = configuredPaymentId,
            tier = tier,
            cycle = quote.effectiveCycle,
            customerName = customerName,
            customerEmail = customerEmail,
            customerUid = customerUid,
            pricingRegion = pricingRegion
        )
    }
    var checkoutLaunched by remember(tier, quote.effectiveCycle) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF15803D)
                )
                Text(
                    text = when {
                        isGlobalUsd && isTrialTier -> "5-Day Ultimate Trial (${quote.displayButtonPrice})"
                        isGlobalUsd -> "${MerchantUpiConfig.PAYMENT_PROVIDER} Checkout (${quote.displayButtonPrice})"
                        isTrialTier -> "5-Day Ultimate Trial (₹99)"
                        else -> "${MerchantUpiConfig.PAYMENT_PROVIDER} चेकआउट"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGlobalUsd) tier.globalTitle else tier.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isGlobalUsd && isTrialTier ->
                                        "${SubscriptionCatalog.formatUsdCents(quote.dueTodayUsdCents)} today (5 days) → ${SubscriptionCatalog.formatUsdCents(quote.totalPayableUsdCents)} / 3M"
                                    isGlobalUsd ->
                                        "${quote.effectiveCycle.englishLabel} • 50% off vs $120/yr Pro"
                                    isTrialTier ->
                                        "आज ${SubscriptionCatalog.formatInr(quote.dueTodayInr)} (5 दिन Ultimate) → फिर ${SubscriptionCatalog.formatInr(quote.totalPayableInr)} / 3 महीने"
                                    else -> quote.effectiveCycle.label
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = quote.displayButtonPrice,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Merchant & Dodo Payments Integration Status Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dodo_checkout_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${MerchantUpiConfig.PAYMENT_PROVIDER} • ${MerchantUpiConfig.MERCHANT_NAME}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = when {
                                checkoutUrl != null && checkoutLaunched && isGlobalUsd ->
                                    "Dodo Payments checkout opened. Once the server verifies your payment webhook, your plan unlocks automatically. Ref: $txnRef"
                                checkoutUrl != null && checkoutLaunched ->
                                    "Dodo Payments पेज खुल गया है। सर्वर से पेमेंट वेरिफाई होते ही प्लान अपने आप अनलॉक हो जाएगा। Ref: $txnRef"
                                checkoutUrl != null && isGlobalUsd ->
                                    "Secure ${MerchantUpiConfig.PAYMENT_PROVIDER} checkout (${quote.displayButtonPrice} • Server-verified Webhook unlock). Ref: $txnRef"
                                checkoutUrl != null ->
                                    "सुरक्षित ${MerchantUpiConfig.PAYMENT_PROVIDER} चेकआउट (${quote.displayButtonPrice} • सर्वर Webhook वेरिफ़ाइड अनलॉक)। Ref: $txnRef"
                                isGlobalUsd ->
                                    "Online checkout link is not configured by the store owner yet. Ref: $txnRef • Support: ${CompliancePolicies.SUPPORT_EMAIL}"
                                else ->
                                    "Dodo Payments प्रोडक्ट लिंक अभी Admin Panel से सेट नहीं किया गया है। Ref: $txnRef • सहायता: ${CompliancePolicies.SUPPORT_EMAIL}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (checkoutUrl != null) {
                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                                checkoutLaunched = true
                            }.onFailure {
                                onShowMessage(
                                    if (isGlobalUsd) {
                                        "Could not open Dodo Payments browser checkout."
                                    } else {
                                        "पेमेंट ब्राउज़र खोलने में समस्या आई। कृपया Chrome ब्राउज़र जांचें।"
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("launch_dodo_checkout_button")
                    ) {
                        Text(
                            text = if (isGlobalUsd) {
                                "Pay ${quote.displayButtonPrice} via Dodo Payments"
                            } else {
                                "Dodo Payments से पेमेंट करें (${quote.displayButtonPrice})"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isAdminVerified) {
                    OutlinedButton(
                        onClick = { onPaymentVerified(tier, quote.effectiveCycle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_upi_payment_button")
                    ) {
                        Text(
                            text = if (isGlobalUsd) {
                                "Admin Preview: Activate ${tier.globalTitle}"
                            } else {
                                "Admin टेस्ट: प्लान प्रीव्यू चालू करें"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_upi_payment_dialog")
            ) {
                Text(if (isGlobalUsd) "Close" else "बंद करें")
            }
        }
    )
}
