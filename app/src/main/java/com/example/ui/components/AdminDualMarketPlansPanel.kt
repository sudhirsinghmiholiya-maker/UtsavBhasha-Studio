package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminGlobalConfigState
import com.example.model.AdminPricingOverrides
import com.example.model.AppRolloutAudienceMode
import com.example.model.AudienceFreeMode
import com.example.model.BillingCycle
import com.example.model.GlobalAppOperatingMode
import com.example.model.GlobalMarketMode
import com.example.model.PlanFeatureMatrix
import com.example.model.PricingRegion
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDualMarketPlansPanel(
    globalConfig: AdminGlobalConfigState,
    activeSubscription: ActiveSubscriptionState,
    previewRegionOverride: PricingRegion?,
    selectedBillingCycle: BillingCycle,
    isSaving: Boolean,
    onSelectPreviewRegion: (PricingRegion?) -> Unit,
    onOpenPaywallPreview: (PricingRegion) -> Unit,
    onSimulateTier: (SubscriptionPlanTier, BillingCycle, PricingRegion) -> Unit,
    onSaveGlobalConfig: (AdminGlobalConfigState) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingRegion by remember { mutableStateOf(previewRegionOverride ?: PricingRegion.INDIA_INR) }
    var draftOverrides by remember(globalConfig.planPricingJson) {
        mutableStateOf(globalConfig.parsedPricingOverrides())
    }
    var selectedMarketMode by remember(globalConfig.marketMode) {
        mutableStateOf(globalConfig.resolvedMarketMode())
    }
    var selectedAppMode by remember(globalConfig.extraFlagsJson, globalConfig.maintenanceBannerEnabled) {
        mutableStateOf(globalConfig.resolvedAppOperatingMode())
    }
    var selectedAudienceMode by remember(globalConfig.extraFlagsJson, globalConfig.maintenanceBannerEnabled) {
        mutableStateOf(globalConfig.resolvedAudienceFreeMode())
    }
    var selectedRolloutMode by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.resolvedAppRolloutMode())
    }
    val savedFeatureMatrix = remember(globalConfig.extraFlagsJson) {
        globalConfig.parsedPlanFeatureMatrix()
    }
    var inrDodoId by remember(globalConfig.merchantUpiId) { mutableStateOf(globalConfig.merchantUpiId) }
    var usdDodoId by remember(globalConfig.dodoUsdPaymentId) { mutableStateOf(globalConfig.dodoUsdPaymentId) }
    var inrCycleDodoIds by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.dodoInrCycleIds())
    }
    var usdCycleDodoIds by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.dodoUsdCycleIds())
    }
    var verifyEndpointUrl by remember(globalConfig.extraFlagsJson) {
        mutableStateOf(globalConfig.dodoVerifyEndpointUrl())
    }
    var auditTier by remember { mutableStateOf(SubscriptionPlanTier.STANDARD) }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    val saveCurrentDualMarketConfig: () -> Unit = {
        val encoded = draftOverrides.encodeCompact()
        val trimmedVerifyUrl = verifyEndpointUrl.trim()
        val candidateConfig = globalConfig
            .copy(
                marketMode = selectedMarketMode.id,
                merchantUpiId = inrDodoId.trim(),
                dodoUsdPaymentId = usdDodoId.trim(),
                planPricingJson = encoded
            )
            .withDodoInrCycleIds(inrCycleDodoIds)
            .withDodoUsdCycleIds(usdCycleDodoIds)
            .withDodoVerifyEndpointUrl(trimmedVerifyUrl)
            .withAppOperatingMode(selectedAppMode)
            .withAudienceFreeMode(selectedAudienceMode)
            .withAppRolloutMode(selectedRolloutMode)
            .withPlanFeatureMatrix(savedFeatureMatrix)
        when {
            encoded.length > 2000 ->
                validationMessage = "प्राइसिंग कॉन्फ़िगरेशन बहुत बड़ा है। कृपया कुछ बदलाव रीसेट करें।"
            candidateConfig.extraFlagsJson.length >= 1980 ->
                validationMessage = "अतिरिक्त कॉन्फ़िगरेशन सीमा (2000 अक्षर) भर गई है — कृपया छोटे keys रखें (जैसे str_1m:pdt_...) या कम IDs लिखें।"
            trimmedVerifyUrl.isNotBlank() && !AdminGlobalConfigState.isValidVerifyEndpointUrl(trimmedVerifyUrl) ->
                validationMessage = "Server Verify URL केवल वैध HTTPS पता होना चाहिए (जैसे https://.../verifyDodoPayment)।"
            else -> {
                validationMessage = null
                onSaveGlobalConfig(candidateConfig)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 00. Live Rollout Control (Customer Only LIVE vs Both LIVE vs Printer Only LIVE)
        AdminLiveRolloutCard(
            currentMode = selectedRolloutMode,
            onSelectMode = { nextRollout ->
                selectedRolloutMode = nextRollout
                val nextCfg = globalConfig
                    .copy(
                        marketMode = selectedMarketMode.id,
                        merchantUpiId = inrDodoId.trim(),
                        dodoUsdPaymentId = usdDodoId.trim(),
                        planPricingJson = draftOverrides.encodeCompact()
                    )
                    .withDodoInrCycleIds(inrCycleDodoIds)
                    .withDodoUsdCycleIds(usdCycleDodoIds)
                    .withDodoVerifyEndpointUrl(verifyEndpointUrl.trim())
                    .withAppOperatingMode(selectedAppMode)
                    .withAudienceFreeMode(selectedAudienceMode)
                    .withAppRolloutMode(nextRollout)
                if (nextCfg.extraFlagsJson.length < 1980) {
                    onSaveGlobalConfig(nextCfg)
                }
            }
        )

        // 01. Per-Plan Feature Matrix (Admin picks which feature belongs in which plan; defaults match decided setup)
        AdminPlanFeatureMatrixCard(
            savedMatrix = savedFeatureMatrix,
            isSaving = isSaving,
            onSaveMatrix = { nextMatrix ->
                val nextCfg = globalConfig
                    .copy(
                        marketMode = selectedMarketMode.id,
                        merchantUpiId = inrDodoId.trim(),
                        dodoUsdPaymentId = usdDodoId.trim(),
                        planPricingJson = draftOverrides.encodeCompact()
                    )
                    .withDodoInrCycleIds(inrCycleDodoIds)
                    .withDodoUsdCycleIds(usdCycleDodoIds)
                    .withDodoVerifyEndpointUrl(verifyEndpointUrl.trim())
                    .withAppOperatingMode(selectedAppMode)
                    .withAudienceFreeMode(selectedAudienceMode)
                    .withAppRolloutMode(selectedRolloutMode)
                    .withPlanFeatureMatrix(nextMatrix)
                if (nextCfg.extraFlagsJson.length < 1980) {
                    onSaveGlobalConfig(nextCfg)
                } else {
                    validationMessage = "कॉन्फ़िगरेशन सीमा (2000 अक्षर) भर गई है — कृपया कुछ अनावश्यक Dodo IDs छोटी करें।"
                }
            }
        )

        // 0. Global Server Market Mode (Applies to ALL users once saved — no rule edits ever needed)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_global_market_mode_card")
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
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Global Server Market Mode (सभी यूज़र्स के लिए)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "एक बार चुनकर सेव करें — फ़ायरबेस नियम पहले से सेट हैं, पूरा पेमेंट सिस्टम अपने आप इसी मोड से चलेगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlobalMarketMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMarketMode == mode,
                            onClick = { selectedMarketMode = mode },
                            label = { Text(mode.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("admin_global_mode_${mode.id}_chip")
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (selectedMarketMode) {
                            GlobalMarketMode.AUTO -> "चालू प्रभाव: भारत व कमज़ोर/बराबर करेंसी → ₹ INR प्लान • स्ट्रॉन्ग करेंसी देश → \$ USD प्लान।"
                            GlobalMarketMode.INR_ONLY -> "चालू प्रभाव: मैन्युअल लॉक — दुनिया भर के सभी यूज़र्स को सिर्फ़ ₹ INR प्लान और INR Dodo ID दिखेगा।"
                            GlobalMarketMode.USD_ONLY -> "चालू प्रभाव: मैन्युअल लॉक — दुनिया भर के सभी यूज़र्स को सिर्फ़ \$ USD प्लान और USD Dodo ID दिखेगा।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                AdminAudienceModeControlCard(
                    currentMode = selectedAudienceMode,
                    isMaintenanceActive = selectedAppMode == GlobalAppOperatingMode.MAINTENANCE,
                    onSelectMode = { nextMode ->
                        selectedAudienceMode = nextMode
                        if (selectedAppMode != GlobalAppOperatingMode.MAINTENANCE) {
                            selectedAppMode = if (nextMode == AudienceFreeMode.BOTH_FREE) {
                                GlobalAppOperatingMode.PROMO_FREE_ALL
                            } else {
                                GlobalAppOperatingMode.NORMAL
                            }
                        }
                        val nextCfg = globalConfig
                            .copy(
                                marketMode = selectedMarketMode.id,
                                merchantUpiId = inrDodoId.trim(),
                                dodoUsdPaymentId = usdDodoId.trim(),
                                planPricingJson = draftOverrides.encodeCompact()
                            )
                            .withDodoInrCycleIds(inrCycleDodoIds)
                            .withDodoUsdCycleIds(usdCycleDodoIds)
                            .withDodoVerifyEndpointUrl(verifyEndpointUrl.trim())
                            .withAppOperatingMode(selectedAppMode)
                            .withAudienceFreeMode(nextMode)
                        if (nextCfg.extraFlagsJson.length < 1980) {
                            onSaveGlobalConfig(nextCfg)
                        }
                    }
                )

                Text(
                    text = "Global App Operating Mode (Maintenance / Promo):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlobalAppOperatingMode.entries.forEach { appMode ->
                        FilterChip(
                            selected = selectedAppMode == appMode,
                            onClick = {
                                selectedAppMode = appMode
                                when (appMode) {
                                    GlobalAppOperatingMode.PROMO_FREE_ALL -> selectedAudienceMode = AudienceFreeMode.BOTH_FREE
                                    GlobalAppOperatingMode.NORMAL -> {
                                        if (selectedAudienceMode == AudienceFreeMode.BOTH_FREE) {
                                            selectedAudienceMode = AudienceFreeMode.BOTH_PAID
                                        }
                                    }
                                    GlobalAppOperatingMode.MAINTENANCE -> Unit
                                }
                            },
                            label = { Text(appMode.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (appMode == GlobalAppOperatingMode.PROMO_FREE_ALL) {
                                    Color(0xFF15803D)
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("admin_app_mode_${appMode.id}_chip")
                        )
                    }
                }
                Text(
                    text = selectedAppMode.descriptionHindi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val hasPendingGlobalChange =
                    selectedMarketMode != globalConfig.resolvedMarketMode() ||
                        selectedAppMode != globalConfig.resolvedAppOperatingMode() ||
                        selectedAudienceMode != globalConfig.resolvedAudienceFreeMode()

                Button(
                    onClick = saveCurrentDualMarketConfig,
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_global_market_mode_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasPendingGlobalChange) {
                            "अभी सभी यूज़र्स पर लागू करें (${selectedMarketMode.shortLabel} • ${selectedAppMode.shortLabel})"
                        } else {
                            "Live: ${selectedMarketMode.shortLabel} • ${selectedAppMode.shortLabel} ✓"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 1. Live Admin Market Preview Switcher (Only changes Admin's own screen for testing)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_market_preview_card")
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
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Local Preview (सिर्फ़ आपकी स्क्रीन)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "इससे आम यूज़र्स पर कोई असर नहीं पड़ता — आप अपनी स्क्रीन पर INR या USD प्लान खोलकर टेस्ट कर सकते हैं।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = previewRegionOverride == PricingRegion.INDIA_INR,
                        onClick = {
                            onSelectPreviewRegion(PricingRegion.INDIA_INR)
                            editingRegion = PricingRegion.INDIA_INR
                        },
                        label = { Text("🇮🇳 INR (India & Value)") },
                        modifier = Modifier.testTag("admin_preview_inr_chip")
                    )
                    FilterChip(
                        selected = previewRegionOverride == PricingRegion.GLOBAL_USD,
                        onClick = {
                            onSelectPreviewRegion(PricingRegion.GLOBAL_USD)
                            editingRegion = PricingRegion.GLOBAL_USD
                        },
                        label = { Text("🌍 USD (Strong Currency)") },
                        modifier = Modifier.testTag("admin_preview_usd_chip")
                    )
                    FilterChip(
                        selected = previewRegionOverride == null,
                        onClick = { onSelectPreviewRegion(null) },
                        label = { Text("Auto-Detect") },
                        modifier = Modifier.testTag("admin_preview_auto_chip")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenPaywallPreview(PricingRegion.INDIA_INR) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_open_inr_paywall_button")
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("🇮🇳 INR पेज", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onOpenPaywallPreview(PricingRegion.GLOBAL_USD) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_open_usd_paywall_button")
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("🌍 USD पेज", maxLines = 1)
                    }
                }
            }
        }

        // 2. Plan Price Adjuster & Show/Skip Manager (Per Market)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_dual_plan_editor_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Plan Price & Show/Skip Manager",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "कीमत कम/ज़्यादा करें या किसी प्लान को इस मार्केट में बंद (Skip) करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            draftOverrides = draftOverrides.resetRegion(editingRegion)
                            validationMessage = null
                        },
                        modifier = Modifier.testTag("admin_reset_region_prices_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset selected market prices to default"
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = editingRegion == PricingRegion.INDIA_INR,
                        onClick = { editingRegion = PricingRegion.INDIA_INR },
                        label = { Text("🇮🇳 Edit INR Plans") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_edit_region_inr")
                    )
                    FilterChip(
                        selected = editingRegion == PricingRegion.GLOBAL_USD,
                        onClick = { editingRegion = PricingRegion.GLOBAL_USD },
                        label = { Text("🌍 Edit USD Plans") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_edit_region_usd")
                    )
                }

                SubscriptionPlanTier.paidTiers.forEach { tier ->
                    AdminEditableTierCard(
                        tier = tier,
                        region = editingRegion,
                        overrides = draftOverrides,
                        onToggleVisible = { visible ->
                            draftOverrides = draftOverrides.withTierHidden(tier, editingRegion, hidden = !visible)
                        },
                        onChangeOverrides = { updated ->
                            draftOverrides = updated
                            validationMessage = null
                        }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                // Separate Dodo Payment IDs for INR & USD
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Dodo Payments Product IDs (INR & USD अलग-अलग)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = inrDodoId,
                    onValueChange = { inrDodoId = it.take(300) },
                    label = { Text("🇮🇳 INR मुख्य/टियर Dodo ID (Max 300)") },
                    placeholder = { Text("pdc_xxx या trial:pdt_1;starter:pdt_2;standard:pdt_3;pro:pdt_4") },
                    supportingText = { Text("${inrDodoId.length}/300 • एक ID या टियर-वाइज़ बैकअप मैप") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_inr_input")
                )

                OutlinedTextField(
                    value = inrCycleDodoIds,
                    onValueChange = { inrCycleDodoIds = it.take(700) },
                    label = { Text("🇮🇳 INR हर प्लान/अवधि (1m / 3m / 1y) Dodo IDs") },
                    placeholder = { Text("trial_3m:pdt_...;starter_1m:pdt_...;starter_3m:pdt_...;starter_1y:pdt_...;standard_1m:pdt_...;standard_3m:pdt_...;standard_1y:pdt_...;pro_1m:pdt_...;pro_3m:pdt_...;pro_1y:pdt_...") },
                    supportingText = { Text("${inrCycleDodoIds.length}/700 • ऊपर के टियर ID से पहले यही सटीक अवधि मैच होगी") },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_inr_cycles_input")
                )

                OutlinedTextField(
                    value = usdDodoId,
                    onValueChange = { usdDodoId = it.take(300) },
                    label = { Text("🌍 USD मुख्य/टियर Dodo ID (Max 300)") },
                    placeholder = { Text("pdc_xxx या trial:pdt_1;starter:pdt_2;standard:pdt_3;pro:pdt_4") },
                    supportingText = { Text("${usdDodoId.length}/300 • खाली छोड़ने पर INR ID ही उपयोग होगा") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_usd_input")
                )

                OutlinedTextField(
                    value = usdCycleDodoIds,
                    onValueChange = { usdCycleDodoIds = it.take(700) },
                    label = { Text("🌍 USD हर प्लान/अवधि (1m / 3m / 1y) Dodo IDs") },
                    placeholder = { Text("trial_3m:pdt_...;starter_1m:pdt_...;starter_3m:pdt_...;starter_1y:pdt_...;pro_1y:pdt_...") },
                    supportingText = { Text("${usdCycleDodoIds.length}/700 • ग्लोबल USD ग्राहकों के लिए सटीक प्लान मैप") },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_usd_cycles_input")
                )

                OutlinedTextField(
                    value = verifyEndpointUrl,
                    onValueChange = { verifyEndpointUrl = it.take(300) },
                    label = { Text("🔐 Server Verify Endpoint URL (Optional HTTPS)") },
                    placeholder = { Text("https://asia-south1-xxx.cloudfunctions.net/verifyDodoPayment") },
                    supportingText = { Text("खाली छोड़ने पर भी Dodo Webhook से Firestore अपने आप अपडेट होगा") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_verify_url_input")
                )

                val allPlanCyclePairs = listOf(
                    SubscriptionPlanTier.TRIAL_297 to BillingCycle.THREE_MONTHS,
                    SubscriptionPlanTier.STARTER to BillingCycle.ONE_MONTH,
                    SubscriptionPlanTier.STARTER to BillingCycle.THREE_MONTHS,
                    SubscriptionPlanTier.STARTER to BillingCycle.ONE_YEAR,
                    SubscriptionPlanTier.STANDARD to BillingCycle.ONE_MONTH,
                    SubscriptionPlanTier.STANDARD to BillingCycle.THREE_MONTHS,
                    SubscriptionPlanTier.STANDARD to BillingCycle.ONE_YEAR,
                    SubscriptionPlanTier.PRO_BUNDLE to BillingCycle.ONE_MONTH,
                    SubscriptionPlanTier.PRO_BUNDLE to BillingCycle.THREE_MONTHS,
                    SubscriptionPlanTier.PRO_BUNDLE to BillingCycle.ONE_YEAR
                )
                val combinedInr = listOf(inrCycleDodoIds, inrDodoId).filter { it.isNotBlank() }.joinToString(";")
                val combinedUsd = listOf(usdCycleDodoIds, usdDodoId).filter { it.isNotBlank() }.joinToString(";").ifBlank { combinedInr }
                val inrCoveredCount = allPlanCyclePairs.count { (t, c) ->
                    com.example.model.MerchantUpiConfig.hasConfiguredTarget(combinedInr, t, c)
                }
                val usdCoveredCount = allPlanCyclePairs.count { (t, c) ->
                    com.example.model.MerchantUpiConfig.hasConfiguredTarget(combinedUsd, t, c)
                }
                val opIds = globalConfig.operatorDodoProductIds()
                val opCoveredCount = (1..5).count { seats ->
                    com.example.model.MerchantUpiConfig.hasConfiguredOperatorTarget(opIds, seats, 1)
                }
                Surface(
                    color = Color(0xFF15803D).copy(alpha = 0.09f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF15803D).copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_dodo_readiness_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "सुरक्षा व लाइव लॉन्च स्थिति (सभी प्लान)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                        Text(
                            text = "• Deep-link spoofing ब्लॉक: सक्रिय ✓ (केवल सर्वर Webhook से अनलॉक)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• INR ग्राहक प्लान (1m/3m/1y): $inrCoveredCount/10 सेट ${if (inrCoveredCount == 10) "✓" else "(Dodo से कॉपी कर पेस्ट करें)"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• USD ग्राहक प्लान (1m/3m/1y): $usdCoveredCount/10 सेट ${if (usdCoveredCount == 10) "✓" else ""}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• प्रिंट ऑपरेटर प्लान (1–5 डिवाइस): $opCoveredCount/5 सेट (Print Hub टैब में एडिट करें)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (!validationMessage.isNullOrBlank()) {
                    Text(
                        text = validationMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = saveCurrentDualMarketConfig,
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_save_dual_plans_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("INR/USD प्लान क्लाउड में सेव करें", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Feature-Entitlement Audit & Live Plan Test Simulator
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_feature_audit_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Plan Feature Audit & Test Simulator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "हर प्लान पर टैप करके जांचें कि वादे के मुताबिक कौन-से फीचर अनलॉक हैं, फिर 1-टैप में स्टूडियो में टेस्ट करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubscriptionPlanTier.entries.forEach { tier ->
                        FilterChip(
                            selected = auditTier == tier,
                            onClick = { auditTier = tier },
                            label = {
                                Text(
                                    text = if (editingRegion == PricingRegion.GLOBAL_USD) {
                                        tier.globalTitle.substringBefore(" (")
                                    } else {
                                        tier.title.substringBefore(" (")
                                    }
                                )
                            },
                            modifier = Modifier.testTag("admin_audit_tier_${tier.id}")
                        )
                    }
                }

                val auditQuote = remember(auditTier, selectedBillingCycle, editingRegion, draftOverrides) {
                    SubscriptionCatalog.quoteFor(auditTier, selectedBillingCycle, editingRegion, draftOverrides)
                }
                val auditItems = remember(auditTier) {
                    SubscriptionCatalog.auditChecklistFor(auditTier)
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (editingRegion == PricingRegion.GLOBAL_USD) auditTier.globalTitle else auditTier.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${auditQuote.effectiveMonthlyLabel} • ${auditQuote.adStatusLabel} • ${auditQuote.watermarkStatusLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = auditQuote.displayPrimaryPrice,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    auditItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (item.isUnlocked) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = if (item.isUnlocked) "Included" else "Locked",
                                tint = if (item.isUnlocked) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (item.isUnlocked) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.isUnlocked) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val isCurrentlySimulated = activeSubscription.activeTier == auditTier &&
                    (auditTier == SubscriptionPlanTier.FREE || activeSubscription.isProAccessActive())

                Button(
                    onClick = { onSimulateTier(auditTier, selectedBillingCycle, editingRegion) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_simulate_selected_tier_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCurrentlySimulated) {
                            "अभी यही प्लान टेस्ट मोड में सक्रिय है ✓"
                        } else {
                            "इस प्लान को अपने स्टूडियो में टेस्ट करें"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminEditableTierCard(
    tier: SubscriptionPlanTier,
    region: PricingRegion,
    overrides: AdminPricingOverrides,
    onToggleVisible: (Boolean) -> Unit,
    onChangeOverrides: (AdminPricingOverrides) -> Unit
) {
    val isVisible = !overrides.isTierHidden(tier, region)
    val isUsd = region == PricingRegion.GLOBAL_USD
    val title = if (isUsd) tier.globalTitle else tier.title

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isVisible) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isVisible) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_plan_card_${AdminPricingOverrides.regionScope(region)}_${tier.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isVisible) "दिखेगा (Active in ${region.currencyCode})" else "छिपाया गया (Skipped / Hidden)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isVisible) Color(0xFF15803D) else MaterialTheme.colorScheme.error
                    )
                }
                Switch(
                    checked = isVisible,
                    onCheckedChange = onToggleVisible,
                    modifier = Modifier.testTag("admin_toggle_tier_${AdminPricingOverrides.regionScope(region)}_${tier.id}")
                )
            }

            if (tier == SubscriptionPlanTier.TRIAL_297) {
                if (isUsd) {
                    val todayCents = overrides.trialDueTodayOverrideUsdCents()
                        ?: SubscriptionCatalog.defaultDueTodayUsdCents(tier, BillingCycle.THREE_MONTHS)
                    val renewCents = overrides.priceOverrideUsdCents(tier, BillingCycle.THREE_MONTHS)
                        ?: SubscriptionCatalog.defaultTotalUsdCents(tier, BillingCycle.THREE_MONTHS)
                    UsdPriceStepperRow(
                        label = "Trial Today",
                        cents = todayCents,
                        stepCents = 50,
                        onCentsChange = { onChangeOverrides(overrides.withUsdTrialTodayCents(it)) }
                    )
                    UsdPriceStepperRow(
                        label = "Renew 3M",
                        cents = renewCents,
                        stepCents = 100,
                        onCentsChange = { onChangeOverrides(overrides.withUsdCentsPrice(tier, BillingCycle.THREE_MONTHS, it)) }
                    )
                } else {
                    val todayInr = overrides.trialDueTodayOverrideInr()
                        ?: SubscriptionCatalog.defaultDueTodayInr(tier, BillingCycle.THREE_MONTHS)
                    val renewInr = overrides.priceOverrideInr(tier, BillingCycle.THREE_MONTHS)
                        ?: SubscriptionCatalog.defaultTotalInr(tier, BillingCycle.THREE_MONTHS)
                    InrPriceStepperRow(
                        label = "Trial Today",
                        amountInr = todayInr,
                        stepInr = 10,
                        onAmountChange = { onChangeOverrides(overrides.withInrTrialToday(it)) }
                    )
                    InrPriceStepperRow(
                        label = "Renew 3M",
                        amountInr = renewInr,
                        stepInr = 20,
                        onAmountChange = { onChangeOverrides(overrides.withInrPrice(tier, BillingCycle.THREE_MONTHS, it)) }
                    )
                }
            } else {
                BillingCycle.entries.forEach { cycle ->
                    val quote = SubscriptionCatalog.quoteFor(tier, cycle, region, overrides)
                    if (isUsd) {
                        val currentCents = overrides.priceOverrideUsdCents(tier, cycle)
                            ?: SubscriptionCatalog.defaultTotalUsdCents(tier, cycle)
                        val step = if (cycle == BillingCycle.ONE_YEAR) 500 else 100
                        UsdPriceStepperRow(
                            label = "${cycle.englishLabel} (${quote.effectiveMonthlyLabel})",
                            cents = currentCents,
                            stepCents = step,
                            onCentsChange = { onChangeOverrides(overrides.withUsdCentsPrice(tier, cycle, it)) }
                        )
                    } else {
                        val currentInr = overrides.priceOverrideInr(tier, cycle)
                            ?: SubscriptionCatalog.defaultTotalInr(tier, cycle)
                        val step = if (cycle == BillingCycle.ONE_YEAR) 50 else 10
                        InrPriceStepperRow(
                            label = "${cycle.label} (${quote.effectiveMonthlyLabel})",
                            amountInr = currentInr,
                            stepInr = step,
                            onAmountChange = { onChangeOverrides(overrides.withInrPrice(tier, cycle, it)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InrPriceStepperRow(
    label: String,
    amountInr: Int,
    stepInr: Int,
    onAmountChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onAmountChange((amountInr - stepInr).coerceAtLeast(1)) }) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease INR price", modifier = Modifier.size(18.dp))
        }
        OutlinedTextField(
            value = amountInr.toString(),
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(6)
                digits.toIntOrNull()?.let { if (it > 0) onAmountChange(it) }
            },
            prefix = { Text("₹") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(104.dp)
        )
        IconButton(onClick = { onAmountChange((amountInr + stepInr).coerceAtMost(999_999)) }) {
            Icon(Icons.Default.Add, contentDescription = "Increase INR price", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun UsdPriceStepperRow(
    label: String,
    cents: Int,
    stepCents: Int,
    onCentsChange: (Int) -> Unit
) {
    val displayDollars = String.format(Locale.ENGLISH, "%.2f", cents / 100.0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onCentsChange((cents - stepCents).coerceAtLeast(50)) }) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease USD price", modifier = Modifier.size(18.dp))
        }
        OutlinedTextField(
            value = displayDollars,
            onValueChange = { raw ->
                val cleaned = raw.filter { it.isDigit() || it == '.' }.take(8)
                val parsed = cleaned.toDoubleOrNull()
                if (parsed != null && parsed >= 0.5) {
                    onCentsChange(Math.round(parsed * 100.0).toInt())
                }
            },
            prefix = { Text("$") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(108.dp)
        )
        IconButton(onClick = { onCentsChange((cents + stepCents).coerceAtMost(999_900)) }) {
            Icon(Icons.Default.Add, contentDescription = "Increase USD price", modifier = Modifier.size(18.dp))
        }
    }
}
