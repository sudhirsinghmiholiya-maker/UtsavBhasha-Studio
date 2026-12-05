package com.example.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.MerchantUpiConfig
import com.example.model.PlanPricingQuote
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.UpiPaymentCallbackStatus

@Composable
fun ActiveSubscriptionStatusCard(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tier = activeSubscription.activeTier
    val isPaidActive = tier != SubscriptionPlanTier.FREE && activeSubscription.isProAccessActive()
    val startStr = SubscriptionCatalog.formatDate(activeSubscription.activatedAtMillis)
    val periodEndStr = SubscriptionCatalog.formatDate(activeSubscription.currentPeriodEndMillis)
    val nextAutoPayStr = SubscriptionCatalog.formatDate(activeSubscription.autoPayStartOrNextDateMillis)
    val isTrial = tier == SubscriptionPlanTier.TRIAL_297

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
                            text = if (isPaidActive) {
                                "सक्रिय प्लान: ${tier.title}"
                            } else {
                                "Free Starter Mode"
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
                                    text = "Auto-Verified ✓",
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
                            tier == SubscriptionPlanTier.MICRO_PACK && isPaidActive && activeSubscription.autoPayEnabled ->
                                "${activeSubscription.microPackRemainingExports}/5 पोस्टर शेष • 24 घंटे वैध ($periodEndStr तक)"
                            tier == SubscriptionPlanTier.MICRO_PACK && isPaidActive ->
                                "${activeSubscription.microPackRemainingExports}/5 पोस्टर शेष • वैधता: $periodEndStr तक (रिन्यूअल बंद)"
                            isTrial && isPaidActive && activeSubscription.autoPayEnabled ->
                                "ट्रायल अवधि: $startStr से $periodEndStr (+5 दिन)"
                            isTrial && isPaidActive && !activeSubscription.autoPayEnabled ->
                                "रिन्यूअल बंद किया गया • ट्रायल $periodEndStr तक सक्रिय रहेगा"
                            isPaidActive && tier.isRecurring && activeSubscription.autoPayEnabled ->
                                "${activeSubscription.billingCycle.label} (+${activeSubscription.billingCycle.days} दिन) • वैधता: $periodEndStr तक"
                            isPaidActive && tier.isRecurring && !activeSubscription.autoPayEnabled ->
                                "रिन्यूअल बंद किया गया • प्लान $periodEndStr तक सक्रिय रहेगा"
                            else ->
                                "नीचे से अपना पसंदीदा प्लान या 5-Day Trial चुनें (UPI: $upiId)"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isPaidActive && tier.isRecurring) {
                val renewalAmountStr = SubscriptionCatalog.formatInr(activeSubscription.renewalAmountInr)
                val renewalTierName = activeSubscription.renewalTier.title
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
                                text = activeSubscription.mandateProvider,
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
                                text = "ट्रायल अवधि: $startStr से $periodEndStr (5 दिन • आज शुल्क ₹0)",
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
                                text = if (activeSubscription.autoPayEnabled) {
                                    "अगला 3-महीने रिन्यूअल ($renewalTierName): $nextAutoPayStr ($renewalAmountStr / 3 महीने)"
                                } else {
                                    "रिन्यूअल बंद किया गया • कोई आगामी शुल्क नहीं ($periodEndStr तक सक्रिय)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("active_autopay_date_text")
                            )
                        }

                        if (activeSubscription.autoPayEnabled) {
                            OutlinedButton(
                                onClick = {
                                    val ok = launchPhonePeOrUpiMandates(context, upiId)
                                    if (!ok) {
                                        onShowMessage("इस डिवाइस पर PhonePe / UPI ऐप नहीं मिला — कृपया अपने PhonePe / UPI ऐप के Mandates सेक्शन से रिन्यूअल बंद करें।")
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_phonepe_autopay_button")
                            ) {
                                Icon(
                                    Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "PhonePe / UPI ऐप खोलें (मैंडेट प्रबंधन)",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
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
    onSelectBillingCycle: (BillingCycle) -> Unit,
    onActivatePlanImmediate: (SubscriptionPlanTier, BillingCycle) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewStartMillis = remember(activeSubscription.activatedAtMillis) {
        System.currentTimeMillis()
    }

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
                    text = "अपना प्लान और अवधि चुनें",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "तुरंत सक्रियण • सभी भारतीय त्योहार, Brand Kit और HD एक्सपोर्ट",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Duration Switcher at Top: "1 महीना" | "3 महीने" | "1 साल" (highlighted 50% savings)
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
                                text = cycle.label,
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
                                        text = "सबसे फ़ायदेमंद • 50% तक बचत",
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
                                    text = if (cycle == BillingCycle.ONE_MONTH) "+30 दिन" else "+90 दिन",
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
                    text = "अंतर समझें: Free (ऐड+वॉटरमार्क) → Starter (वॉटरमार्क-फ्री, ऐड सहित) → Standard (Ad-Free + 4-Shop Kit) → Pro (Bulk Create + 2160px HD)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            // Free Mode Card so users always see what's free + what's upgraded in paid tiers
            FreeModeOverviewCard(
                isCurrentFree = activeSubscription.activeTier == SubscriptionPlanTier.FREE ||
                    !activeSubscription.isProAccessActive()
            )

            SubscriptionPlanTier.paidTiers.forEach { tier ->
                val quote = SubscriptionCatalog.quoteFor(tier, selectedBillingCycle)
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
                    onActivateClick = { onActivatePlanImmediate(tier, quote.effectiveCycle) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FreeModeOverviewCard(
    isCurrentFree: Boolean
) {
    val freeQuote = remember {
        SubscriptionCatalog.quoteFor(SubscriptionPlanTier.FREE, BillingCycle.ONE_MONTH)
    }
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
                    Text(
                        text = freeQuote.tier.title + if (isCurrentFree) " (सक्रिय)" else "",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = freeQuote.tier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹0",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "हमेशा फ्री",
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
        quote.tier == SubscriptionPlanTier.TRIAL_297 ||
        quote.tier == SubscriptionPlanTier.MICRO_PACK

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
                        text = tier.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (tier == SubscriptionPlanTier.TRIAL_297) {
                            "₹0 आज"
                        } else {
                            SubscriptionCatalog.formatInr(quote.totalPayableInr)
                        },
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
                        text = when (tier) {
                            SubscriptionPlanTier.MICRO_PACK ->
                                "वैधता: 24 घंटे ($endDateStr तक • 5 पोस्टर)"
                            SubscriptionPlanTier.TRIAL_297 ->
                                "ट्रायल अवधि: $startDateStr से $endDateStr (5 दिन फ्री • बाद में ₹249 / 3 महीने)"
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
                    text = if (isCurrentActive) {
                        "सक्रिय प्लान (Active) ✓"
                    } else {
                        "पेमेंट करें / प्लान चालू करें (${if (tier == SubscriptionPlanTier.TRIAL_297) "₹0 आज" else SubscriptionCatalog.formatInr(quote.totalPayableInr)})"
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
    onDemoSwitchPlan: (SubscriptionPlanTier, BillingCycle) -> Unit,
    modifier: Modifier = Modifier
) {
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
                        text = "Demo / Test Plan Switcher",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "किसी भी प्लान (${selectedBillingCycle.label}) को तुरंत टेस्ट करें",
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
                                text = tier.title,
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
    onDismiss: () -> Unit
) {
    val activeUntilStr = SubscriptionCatalog.formatDate(activeSubscription.currentPeriodEndMillis)
    val nextChargeStr = SubscriptionCatalog.formatDate(activeSubscription.autoPayStartOrNextDateMillis)
    val renewalAmtStr = SubscriptionCatalog.formatInr(activeSubscription.renewalAmountInr)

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
                text = "बधाई हो! प्लान सक्रिय हो गया ✓",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("plan_activated_notice_title")
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "आपका ${activeSubscription.activeTier.title} प्लान $activeUntilStr तक सक्रिय है। अब सभी प्रीमियम त्योहार पोस्टर, HD एक्सपोर्ट और स्टूडियो फीचर्स अनलॉक हो गए हैं।",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "अगला रिन्यूअल: $nextChargeStr ($renewalAmtStr / 3 महीने)",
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
                Text("स्टूडियो इस्तेमाल करें")
            }
        }
    )
}

fun launchPhonePeOrUpiMandates(context: Context, upiId: String): Boolean {
    val lockedUpi = MerchantUpiConfig.LOCKED_UPI_ID
    val upiUri = Uri.parse(
        "upi://pay?pa=${Uri.encode(lockedUpi)}&pn=${Uri.encode(MerchantUpiConfig.LOCKED_MERCHANT_NAME)}&cu=INR&tn=${Uri.encode("UtsavBhasha Studio Subscription")}"
    )
    val phonePeIntent = Intent(Intent.ACTION_VIEW, upiUri).apply {
        setPackage("com.phonepe.app")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(phonePeIntent)
        true
    } catch (_: Exception) {
        val genericUpi = Intent(Intent.ACTION_VIEW, upiUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(genericUpi)
            true
        } catch (_: Exception) {
            false
        }
    }
}

fun buildPlanUpiPaymentIntent(
    tier: SubscriptionPlanTier,
    cycle: BillingCycle,
    txnRef: String
): Intent {
    val quote = SubscriptionCatalog.quoteFor(tier, cycle)
    val amountDecimal = "${quote.dueTodayInr}.00"
    val note = "UtsavBhasha ${tier.title} ${quote.effectiveCycle.label}"
    val upiUri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", MerchantUpiConfig.LOCKED_UPI_ID)
        .appendQueryParameter("pn", MerchantUpiConfig.LOCKED_MERCHANT_NAME)
        .appendQueryParameter("am", amountDecimal)
        .appendQueryParameter("cu", "INR")
        .appendQueryParameter("tr", txnRef)
        .appendQueryParameter("tn", note)
        .build()
    return Intent(Intent.ACTION_VIEW, upiUri)
}

@Composable
fun PlanUpiPaymentDialog(
    tier: SubscriptionPlanTier,
    cycle: BillingCycle,
    onPaymentVerified: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val quote = remember(tier, cycle) { SubscriptionCatalog.quoteFor(tier, cycle) }
    val txnRef = remember(tier, cycle) { MerchantUpiConfig.generateTransactionRef(tier) }
    var statusNote by remember(tier, cycle) { mutableStateOf<String?>(null) }
    val isFreeTrialStart = quote.dueTodayInr == 0

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val rawResponse = activityResult.data?.getStringExtra("response")
            ?: activityResult.data?.dataString
        when (MerchantUpiConfig.parseUpiResponseStatus(rawResponse)) {
            UpiPaymentCallbackStatus.SUCCESS -> {
                onPaymentVerified(tier, quote.effectiveCycle)
            }
            UpiPaymentCallbackStatus.SUBMITTED -> {
                statusNote = "पेमेंट प्रोसेस हो रहा है — कन्फर्म होने पर नीचे 'पेमेंट सत्यापित करें' दबाएं।"
            }
            UpiPaymentCallbackStatus.FAILURE -> {
                statusNote = "UPI पेमेंट पूरा नहीं हो सका। कृपया पुनः प्रयास करें।"
            }
            UpiPaymentCallbackStatus.CANCELLED -> {
                if (activityResult.resultCode == Activity.RESULT_OK && rawResponse.isNullOrBlank()) {
                    statusNote = "यदि आपका पेमेंट सफल हो गया है, तो नीचे 'मैंने पेमेंट कर दिया — प्लान चालू करें' दबाएं।"
                } else {
                    statusNote = "पेमेंट रद्द किया गया या पूरा नहीं हुआ।"
                }
            }
        }
    }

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
                    text = if (isFreeTrialStart) {
                        "5-Day Trial सक्रिय करें"
                    } else {
                        "सुरक्षित UPI पेमेंट"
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
                                text = tier.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isFreeTrialStart) {
                                    "5 दिन फ्री • बाद में ₹249 / 3 महीने"
                                } else {
                                    quote.effectiveCycle.label
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (isFreeTrialStart) "₹0 आज" else SubscriptionCatalog.formatInr(quote.dueTodayInr),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Locked Merchant Details — non-editable
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("locked_upi_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = MerchantUpiConfig.LOCKED_MERCHANT_NAME,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "UPI ID: ${MerchantUpiConfig.LOCKED_UPI_ID} (Verified & Locked)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("UPI ID", MerchantUpiConfig.LOCKED_UPI_ID))
                                onShowMessage("UPI ID कॉपी की गई: ${MerchantUpiConfig.LOCKED_UPI_ID}")
                            },
                            modifier = Modifier.testTag("copy_locked_upi_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy UPI ID"
                            )
                        }
                    }
                }

                if (!isFreeTrialStart) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.phonepe_merchant_qr),
                            contentDescription = "PhonePe QR for ${MerchantUpiConfig.LOCKED_MERCHANT_NAME}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .testTag("merchant_qr_image")
                        )
                        Text(
                            text = "PhonePe / GPay / Paytm से स्कैन करें या नीचे बटन दबाएं",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = {
                            val intent = buildPlanUpiPaymentIntent(tier, quote.effectiveCycle, txnRef)
                            val chooser = Intent.createChooser(intent, "UPI ऐप से पेमेंट करें")
                            try {
                                upiLauncher.launch(chooser)
                            } catch (_: Exception) {
                                statusNote = "इस डिवाइस पर UPI ऐप नहीं मिला — ऊपर PhonePe QR स्कैन करें या UPI ID कॉपी करके पेमेंट करें।"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("launch_upi_pay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PhonePe / UPI ऐप से पेमेंट करें (${SubscriptionCatalog.formatInr(quote.dueTodayInr)})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!statusNote.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusNote.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onPaymentVerified(tier, quote.effectiveCycle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_upi_payment_button")
                ) {
                    Text(
                        text = if (isFreeTrialStart) {
                            "अभी 5-Day Trial शुरू करें (₹0 आज)"
                        } else {
                            "मैंने पेमेंट कर दिया — प्लान चालू करें"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_upi_payment_dialog")
            ) {
                Text("बंद करें")
            }
        }
    )
}
