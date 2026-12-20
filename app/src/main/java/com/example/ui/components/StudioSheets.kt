package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminPricingOverrides
import com.example.model.BillingCycle
import com.example.model.GlobalMarketMode
import com.example.model.PricingRegion
import com.example.model.StudioLanguage
import com.example.model.SubscriptionPlanTier
import com.example.model.uiStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectorSheet(
    selectedLanguage: StudioLanguage,
    onSelectLanguage: (StudioLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = selectedLanguage.uiStrings()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.chooseLanguage,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = selectedLanguage.fontFamily
                    )
                    Text(
                        text = "${StudioLanguage.indianLanguages.size} Indian + ${StudioLanguage.internationalLanguages.size} International Languages",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_language_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close language selector")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val indianLangs = StudioLanguage.indianLanguages
            val internationalLangs = StudioLanguage.internationalLanguages

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("indian_languages_column"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🇮🇳 भारतीय (${indianLangs.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    indianLangs.forEach { lang ->
                        LanguageOptionCard(
                            lang = lang,
                            isSelected = lang == selectedLanguage,
                            onSelect = { onSelectLanguage(lang) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("international_languages_column"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🌍 International (${internationalLangs.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    internationalLangs.forEach { lang ->
                        LanguageOptionCard(
                            lang = lang,
                            isSelected = lang == selectedLanguage,
                            onSelect = { onSelectLanguage(lang) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    lang: StudioLanguage,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lang_option_${lang.code}")
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lang.nativeName,
                    fontFamily = lang.fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${lang.englishName} • ${lang.scriptSample}",
                    fontFamily = lang.fontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProUnlockSheet(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    selectedBillingCycle: BillingCycle,
    selectedPricingRegion: PricingRegion? = null,
    freeTrialEnabled: Boolean = true,
    globalMarketMode: GlobalMarketMode = GlobalMarketMode.AUTO,
    pricingOverrides: AdminPricingOverrides = AdminPricingOverrides.DEFAULT,
    isAdminVerified: Boolean = false,
    onSelectBillingCycle: (BillingCycle) -> Unit,
    onSelectPricingRegion: (PricingRegion?) -> Unit = {},
    onActivatePlan: (SubscriptionPlanTier, BillingCycle, PricingRegion) -> Unit,
    onDemoSwitchPlan: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = androidx.compose.ui.platform.LocalContext.current
    val deviceDetectedRegion = remember(context, selectedLanguage) {
        detectDevicePricingRegion(context, selectedLanguage)
    }
    val resolvedRegion = if (isAdminVerified && selectedPricingRegion != null) {
        selectedPricingRegion
    } else {
        when (globalMarketMode) {
            GlobalMarketMode.INR_ONLY -> PricingRegion.INDIA_INR
            GlobalMarketMode.USD_ONLY -> PricingRegion.GLOBAL_USD
            GlobalMarketMode.AUTO -> deviceDetectedRegion
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isProUnlocked) Icons.Default.Verified else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when {
                            resolvedRegion == PricingRegion.GLOBAL_USD && isProUnlocked -> "UtsavBhasha Pro Plan"
                            resolvedRegion == PricingRegion.GLOBAL_USD -> "UtsavBhasha Pro & 5-Day Trial"
                            isProUnlocked -> "UtsavBhasha प्रो प्लान"
                            else -> "UtsavBhasha प्रो व 5-Day Trial"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_pro_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close plans dialog")
                }
            }

            ActiveSubscriptionStatusCard(
                selectedLanguage = selectedLanguage,
                isProUnlocked = isProUnlocked,
                upiId = upiId,
                activeSubscription = activeSubscription,
                pricingRegion = resolvedRegion,
                onShowMessage = onShowMessage
            )

            if (isAdminVerified) {
                AdminMarketPreviewStrip(
                    selectedOverride = selectedPricingRegion,
                    effectiveRegion = resolvedRegion,
                    onSelectRegion = onSelectPricingRegion
                )
            }

            MultiTierPricingSection(
                activeSubscription = activeSubscription,
                selectedBillingCycle = selectedBillingCycle,
                selectedLanguage = selectedLanguage,
                selectedPricingRegion = resolvedRegion,
                freeTrialEnabled = freeTrialEnabled,
                pricingOverrides = pricingOverrides,
                onSelectPricingRegion = { onSelectPricingRegion(it) },
                onSelectBillingCycle = onSelectBillingCycle,
                onActivatePlanImmediate = { tier, cycle, region ->
                    onActivatePlan(tier, cycle, region)
                }
            )

            if (isAdminVerified) {
                DemoPlanSwitcherCard(
                    activeSubscription = activeSubscription,
                    selectedBillingCycle = selectedBillingCycle,
                    pricingRegion = resolvedRegion,
                    onDemoSwitchPlan = onDemoSwitchPlan
                )
            }
        }
    }
}
