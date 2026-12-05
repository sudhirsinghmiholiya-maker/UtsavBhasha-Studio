package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.model.BillingCycle
import com.example.model.PlanPricingQuote
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier

@Composable
fun ActiveSubscriptionStatusCard(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    onRequestCancelAutoPay: () -> Unit,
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
                            tier == SubscriptionPlanTier.MICRO_PACK && isPaidActive ->
                                "${activeSubscription.microPackRemainingExports}/5 पोस्टर शेष • 24 घंटे वैध ($periodEndStr तक) • बिना Auto-Pay"
                            isTrial && isPaidActive && activeSubscription.autoPayEnabled ->
                                "ट्रायल अवधि: $startStr से $periodEndStr (+5 दिन)"
                            isTrial && isPaidActive && !activeSubscription.autoPayEnabled ->
                                "Auto-Pay डिलीट / बंद किया गया • ट्रायल $periodEndStr तक सक्रिय रहेगा"
                            isPaidActive && tier.isRecurring && activeSubscription.autoPayEnabled ->
                                "${activeSubscription.billingCycle.label} (+${activeSubscription.billingCycle.days} दिन) • वैधता: $periodEndStr तक"
                            isPaidActive && tier.isRecurring && !activeSubscription.autoPayEnabled ->
                                "Auto-Pay डिलीट / बंद किया गया • प्लान $periodEndStr तक सक्रिय रहेगा"
                            else ->
                                "नीचे से 1 महीना / 3 महीने / 1 साल का प्लान या 5-Day Trial चुनें (UPI: $upiId)"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isPaidActive && tier.isRecurring) {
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
                                text = "ट्रायल अवधि: $startStr से $periodEndStr (5 दिन • ट्रायल शुल्क ₹0)",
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
                                    isTrial && activeSubscription.autoPayEnabled ->
                                        "₹99/माह × 3 महीने Auto-Pay शुरू होने की तारीख: $nextAutoPayStr (₹297 / 3 महीने)"
                                    activeSubscription.autoPayEnabled ->
                                        "अगली Auto-Pay तारीख: $nextAutoPayStr (+${activeSubscription.billingCycle.days} दिन)"
                                    else ->
                                        "Auto-Pay बंद किया गया • कोई आगामी शुल्क नहीं ($periodEndStr तक सक्रिय)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("active_autopay_date_text")
                            )
                        }

                        if (isTrial && activeSubscription.autoPayEnabled) {
                            Text(
                                text = SubscriptionCatalog.TRIAL_AUTOPAY_HINDI_RULE,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "PhonePe / UPI निर्देश: आप Auto-Pay तारीख ($nextAutoPayStr) से पहले PhonePe या अपने UPI ऐप के Autopay / Mandates सेक्शन में जाकर भी Mandate डिलीट/रिवोक कर सकते हैं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        if (activeSubscription.autoPayEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRequestCancelAutoPay,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .height(48.dp)
                                        .testTag("cancel_autopay_button")
                                ) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Auto-Pay डिलीट / बंद करें",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val ok = launchPhonePeOrUpiMandates(context, upiId)
                                        if (!ok) {
                                            onShowMessage("इस डिवाइस पर PhonePe / UPI ऐप नहीं मिला — ऊपर 'Auto-Pay डिलीट / बंद करें' से तुरंत बंद कर सकते हैं।")
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .height(48.dp)
                                        .testTag("open_phonepe_autopay_button")
                                ) {
                                    Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "PhonePe",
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
                    text = "तुरंत Auto-Verify सक्रियण • Auto-Pay तारीख पहले ही साफ दिखती है",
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

            SubscriptionPlanTier.paidTiers.forEach { tier ->
                val quote = SubscriptionCatalog.quoteFor(tier, selectedBillingCycle)
                val autoPayStartMillis = SubscriptionCatalog.computeAutoPayStartMillis(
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
                    autoPayStartMillis = autoPayStartMillis,
                    isCurrentActive = isCurrentTier,
                    onActivateClick = { onActivatePlanImmediate(tier, quote.effectiveCycle) }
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
    autoPayStartMillis: Long,
    isCurrentActive: Boolean,
    onActivateClick: () -> Unit
) {
    val startDateStr = SubscriptionCatalog.formatDate(previewStartMillis)
    val autoPayDateStr = SubscriptionCatalog.formatDate(autoPayStartMillis)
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

            // Exact Trial Window & Auto-Pay Start / Next Billing Date BEFORE activation
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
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
                                    "कुल भुगतान: ₹9 (24 घंटे / 5 पोस्टर • बिना Auto-Pay)"
                                SubscriptionPlanTier.TRIAL_297 ->
                                    "ट्रायल अवधि: $startDateStr से $autoPayDateStr (+5 दिन • आज ₹0)"
                                else ->
                                    "अगली Auto-Pay तारीख: $autoPayDateStr (+${quote.effectiveCycle.days} दिन)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("autopay_preview_${tier.id}")
                        )
                    }

                    if (tier == SubscriptionPlanTier.TRIAL_297) {
                        val postTrialEndStr = SubscriptionCatalog.formatDate(
                            SubscriptionCatalog.computePostTrialPlanEndMillis(autoPayStartMillis)
                        )
                        Text(
                            text = "₹99/माह × 3 महीने Auto-Pay शुरू होने की तारीख: $autoPayDateStr (₹297 / 3 महीने • $postTrialEndStr तक)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("trial_autopay_schedule_text")
                        )
                        Text(
                            text = SubscriptionCatalog.TRIAL_AUTOPAY_HINDI_RULE,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trial_hindi_rule_text")
                        )
                    }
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
                        text = "किसी भी प्लान (${selectedBillingCycle.label}) और Auto-Pay बंद करने को तुरंत टेस्ट करें",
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
fun CancelAutoPayConfirmDialog(
    activeSubscription: ActiveSubscriptionState,
    onConfirmCancelAutoPay: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeUntilStr = SubscriptionCatalog.formatDate(activeSubscription.currentPeriodEndMillis)
    val nextChargeStr = SubscriptionCatalog.formatDate(activeSubscription.autoPayStartOrNextDateMillis)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Auto-Pay डिलीट / बंद करें?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (activeSubscription.activeTier == SubscriptionPlanTier.TRIAL_297) {
                        "$nextChargeStr को शुरू होने वाला ₹99/माह × 3 महीने (₹297) Auto-Pay तुरंत बंद कर दिया जाएगा। आपका 5-दिन का ट्रायल बिना किसी शुल्क के $activeUntilStr तक सक्रिय रहेगा।"
                    } else {
                        "$nextChargeStr को होने वाला Auto-Pay नवीनीकरण बंद कर दिया जाएगा। आपका वर्तमान ${activeSubscription.activeTier.title} एक्सेस $activeUntilStr तक सक्रिय रहेगा।"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "नोट: यदि आपने PhonePe / किसी UPI ऐप में Mandate सेट किया है, तो वहां भी Profile → Autopay (Mandates) में जाकर Mandate डिलीट कर दें।",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmCancelAutoPay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_cancel_autopay_button")
            ) {
                Text("हाँ, Auto-Pay बंद करें")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_cancel_autopay_button")
            ) {
                Text("Keep Active")
            }
        }
    )
}

fun launchPhonePeOrUpiMandates(context: Context, upiId: String): Boolean {
    val upiUri = Uri.parse(
        "upi://pay?pa=${Uri.encode(upiId.trim())}&pn=${Uri.encode("UtsavBhasha Studio")}&am=1&cu=INR&tn=${Uri.encode("UtsavBhasha Auto-Pay Mandate")}"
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
