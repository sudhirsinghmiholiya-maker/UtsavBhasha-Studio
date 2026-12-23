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
import androidx.compose.material.icons.filled.AdUnits
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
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
import com.example.ads.AdMobRuntimeManager
import com.example.model.AdControlConfig
import com.example.model.AdPlacementType
import com.example.model.AdminGlobalConfigState
import com.example.model.PricingRegion
import com.example.model.SubscriptionPlanTier
import com.example.model.evaluateAdRuntimeState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAdControlPanel(
    globalConfig: AdminGlobalConfigState,
    isSaving: Boolean,
    previewRegion: PricingRegion = PricingRegion.INDIA_INR,
    onSaveGlobalConfig: (AdminGlobalConfigState) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(globalConfig.extraFlagsJson, globalConfig.bannerAdsEnabled) {
        mutableStateOf(globalConfig.parsedAdControl())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val previewDecision = remember(draft) {
        evaluateAdRuntimeState(
            config = draft,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = draft.initialFreeScreenSeconds + 1,
            lastFullScreenClosedAtSec = draft.initialFreeScreenSeconds
        )
    }

    val sdkInitialized by AdMobRuntimeManager.isInitialized.collectAsStateWithLifecycle()
    val sdkStatusText by AdMobRuntimeManager.lastStatusMessage.collectAsStateWithLifecycle()

    val saveConfig: () -> Unit = {
        val sanitized = draft.sanitized()
        when {
            !AdControlConfig.isValidHttpsAdUrl(sanitized.customAdTargetUrl) ->
                validationError = "कस्टम ऐड लिंक केवल सुरक्षित HTTPS पता होना चाहिए (जैसे https://example.com)।"
            !AdControlConfig.isValidAdMobUnitId(sanitized.bannerUnitId) ->
                validationError = "Banner Ad Unit ID सही प्रारूप में डालें (ca-app-pub-xxxx/yyyy)।"
            !AdControlConfig.isValidAdMobUnitId(sanitized.fullScreenUnitId) ->
                validationError = "Interstitial Ad Unit ID सही प्रारूप में डालें (ca-app-pub-xxxx/yyyy)।"
            !AdControlConfig.isValidAdMobUnitId(sanitized.rewardedUnitId) ->
                validationError = "Rewarded Ad Unit ID सही प्रारूप में डालें (ca-app-pub-xxxx/yyyy)।"
            !AdControlConfig.isValidAdMobUnitId(sanitized.nativeUnitId) ->
                validationError = "Native Ad Unit ID सही प्रारूप में डालें (ca-app-pub-xxxx/yyyy)।"
            !AdControlConfig.isValidAdMobUnitId(sanitized.appOpenUnitId) ->
                validationError = "App Open Ad Unit ID सही प्रारूप में डालें (ca-app-pub-xxxx/yyyy)।"
            globalConfig.withAdControl(sanitized).extraFlagsJson.length >= 1995 ->
                validationError = "ऐड कॉन्फ़िग बहुत बड़ा हो गया है — कृपया कुछ टेक्स्ट छोटा करें।"
            else -> {
                validationError = null
                onSaveGlobalConfig(globalConfig.withAdControl(sanitized))
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Environment Overview & Master Toggle
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (draft.masterAdsEnabled) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                }
            ),
            border = BorderStroke(
                1.dp,
                if (draft.masterAdsEnabled) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_ad_env_status_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdUnits,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ad Control Environment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (draft.masterAdsEnabled) {
                                "अभी चालू: ${draft.activeAdType.label}"
                            } else {
                                "सभी विज्ञापन बंद हैं — सभी यूज़र्स को 100% Free Screen"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.masterAdsEnabled,
                        onCheckedChange = { draft = draft.copy(masterAdsEnabled = it) },
                        modifier = Modifier.testTag("admin_ads_master_switch")
                    )
                }

                // Live status summary chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdStatusPill(
                        label = "शुरुआती Free: ${AdControlConfig.formatDurationCompact(draft.initialFreeScreenSeconds)}",
                        highlight = true
                    )
                    AdStatusPill(
                        label = "ऐड अवधि: ${AdControlConfig.formatDurationCompact(draft.adDisplayDurationSeconds)}"
                    )
                    AdStatusPill(
                        label = "अगली Free: ${AdControlConfig.formatDurationCompact(draft.adCooldownFreeScreenSeconds)}"
                    )
                    AdStatusPill(
                        label = "Reward Pass: ${draft.rewardAdFreeMinutes}m"
                    )
                    AdStatusPill(
                        label = if (draft.adMobTestMode) "AdMob: TEST (Safe)" else "AdMob: LIVE",
                        highlight = !draft.adMobTestMode
                    )
                    AdStatusPill(
                        label = if (sdkInitialized) "SDK: Ready ✓" else "SDK: Standby"
                    )
                }

                Text(
                    text = "AdMob स्थिति: $sdkStatusText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (draft.adMobTestMode) {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (draft.adMobTestMode) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (draft.adMobTestMode) "Google Test Mode चालू (सुरक्षित)" else "Live AdMob Mode चालू",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (draft.adMobTestMode) {
                                    "आधिकारिक Test IDs चलते हैं — अकाउंट सस्पेंड होने का रिस्क नहीं।"
                                } else {
                                    "नीचे डाले गए आपके असली AdMob Unit IDs चलेंगे। खुद के लाइव ऐड पर क्लिक न करें।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = draft.adMobTestMode,
                            onCheckedChange = { draft = draft.copy(adMobTestMode = it) },
                            modifier = Modifier.testTag("admin_admob_test_mode_switch")
                        )
                    }
                }

                Text(
                    text = "Free यूज़र लाइव स्थिति: ${previewDecision.statusSummaryHindi}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Live inline banner preview
                if (draft.masterAdsEnabled) {
                    Text(
                        text = "लाइव प्रीव्यू (ऐप में ऐसा दिखेगा):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        StudioBannerAd(
                            onOpenPro = {},
                            isStarterPlan = false,
                            pricingRegion = previewRegion,
                            adConfig = draft,
                            activePlacement = if (draft.activeAdType == AdPlacementType.INTERSTITIAL_NOTICE) {
                                AdPlacementType.PROMO_STRIP
                            } else {
                                draft.activeAdType
                            }
                        )
                    }
                }
            }
        }

        // 2. Active Ad Type & Live Creative / Ad Unit IDs
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_ad_creative_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "कौन-सी ऐड चले (चाहे जब बदलें)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "प्राइमरी ऐड प्रकार चुनें और अपना कस्टम स्पॉन्सर ऐड या Ad Unit ID सेट करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            draft = draft.copy(
                                customAdHeadline = "",
                                customAdSubtitle = "",
                                customAdCtaLabel = "",
                                customAdTargetUrl = ""
                            )
                            validationError = null
                        },
                        modifier = Modifier.testTag("admin_ad_clear_creative_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Clear custom ad copy"
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdPlacementType.entries.forEach { type ->
                        FilterChip(
                            selected = draft.activeAdType == type,
                            onClick = { draft = draft.copy(activeAdType = type) },
                            label = { Text(type.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("admin_active_ad_${type.id}_chip")
                        )
                    }
                }

                Text(
                    text = draft.activeAdType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = draft.customAdHeadline,
                    onValueChange = { draft = draft.copy(customAdHeadline = it.take(90)) },
                    label = { Text("Custom Ad Headline (Sponsor / Offer)") },
                    placeholder = { Text("जैसे: दीपावली स्पेशल: Business Card ₹99 में") },
                    supportingText = { Text("${draft.customAdHeadline.length}/90 • खाली रखने पर डिफ़ॉल्ट ऐप ऐड दिखेगा") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_headline_input")
                )

                OutlinedTextField(
                    value = draft.customAdSubtitle,
                    onValueChange = { draft = draft.copy(customAdSubtitle = it.take(140)) },
                    label = { Text("Custom Ad Subtitle / Details") },
                    placeholder = { Text("सीमित समय के लिए — अभी देखें") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_subtitle_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft.customAdCtaLabel,
                        onValueChange = { draft = draft.copy(customAdCtaLabel = it.take(24)) },
                        label = { Text("Button Text") },
                        placeholder = { Text("देखें") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.4f)
                            .testTag("admin_ad_cta_input")
                    )
                    OutlinedTextField(
                        value = draft.customAdTargetUrl,
                        onValueChange = {
                            draft = draft.copy(customAdTargetUrl = it.take(220))
                            validationError = null
                        },
                        label = { Text("Target HTTPS Link (Optional)") },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("admin_ad_url_input")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Text(
                    text = "Google AdMob Unit IDs (Live Mode के लिए):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = draft.bannerUnitId,
                    onValueChange = {
                        draft = draft.copy(bannerUnitId = it.take(80))
                        validationError = null
                    },
                    label = { Text("Banner Ad Unit ID (Free + Starter)") },
                    placeholder = { Text(AdControlConfig.TEST_BANNER_UNIT_ID) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_banner_unit_input")
                )
                OutlinedTextField(
                    value = draft.fullScreenUnitId,
                    onValueChange = {
                        draft = draft.copy(fullScreenUnitId = it.take(80))
                        validationError = null
                    },
                    label = { Text("Interstitial Ad Unit ID (Free Break Ad)") },
                    placeholder = { Text(AdControlConfig.TEST_INTERSTITIAL_UNIT_ID) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_fullscreen_unit_input")
                )
                OutlinedTextField(
                    value = draft.rewardedUnitId,
                    onValueChange = {
                        draft = draft.copy(rewardedUnitId = it.take(80))
                        validationError = null
                    },
                    label = { Text("Rewarded Video Unit ID (Free Ad-Free Pass)") },
                    placeholder = { Text(AdControlConfig.TEST_REWARDED_UNIT_ID) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_rewarded_unit_input")
                )
                OutlinedTextField(
                    value = draft.nativeUnitId,
                    onValueChange = {
                        draft = draft.copy(nativeUnitId = it.take(80))
                        validationError = null
                    },
                    label = { Text("Native Advanced Unit ID (Free Home Card)") },
                    placeholder = { Text(AdControlConfig.TEST_NATIVE_UNIT_ID) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_native_unit_input")
                )
            }
        }

        // 3. Timing & Free-Screen Controls
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_ad_timing_card")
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
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "टाइमिंग और Free Screen कंट्रोल",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "तय करें कि ऐप खुलने पर और ऐड के बाद यूज़र को कितनी देर बिना ऐड की फ्री स्क्रीन मिले।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AdSecondsStepperRow(
                    label = "ऐप खुलने पर Free Screen (${AdControlConfig.formatDurationCompact(draft.initialFreeScreenSeconds)})",
                    valueSeconds = draft.initialFreeScreenSeconds,
                    stepSeconds = 15,
                    minSeconds = 0,
                    maxSeconds = 3600,
                    tag = "admin_ad_initial_free",
                    onChange = { draft = draft.copy(initialFreeScreenSeconds = it) }
                )

                AdSecondsStepperRow(
                    label = "एक ऐड चलने की अवधि (${AdControlConfig.formatDurationCompact(draft.adDisplayDurationSeconds)})",
                    valueSeconds = draft.adDisplayDurationSeconds,
                    stepSeconds = 5,
                    minSeconds = 5,
                    maxSeconds = 300,
                    tag = "admin_ad_duration",
                    onChange = { draft = draft.copy(adDisplayDurationSeconds = it) }
                )

                AdSecondsStepperRow(
                    label = "ऐड के बाद Free Screen (${AdControlConfig.formatDurationCompact(draft.adCooldownFreeScreenSeconds)})",
                    valueSeconds = draft.adCooldownFreeScreenSeconds,
                    stepSeconds = 30,
                    minSeconds = 15,
                    maxSeconds = 7200,
                    tag = "admin_ad_cooldown",
                    onChange = { draft = draft.copy(adCooldownFreeScreenSeconds = it) }
                )

                AdSecondsStepperRow(
                    label = "Full-Screen Close देरी (${draft.fullScreenCloseDelaySeconds}s)",
                    valueSeconds = draft.fullScreenCloseDelaySeconds,
                    stepSeconds = 1,
                    minSeconds = 0,
                    maxSeconds = 20,
                    tag = "admin_ad_close_delay",
                    onChange = { draft = draft.copy(fullScreenCloseDelaySeconds = it) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Rewarded वीडियो पर Ad-Free पास (${draft.rewardAdFreeMinutes} मिनट)",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { draft = draft.copy(rewardAdFreeMinutes = (draft.rewardAdFreeMinutes - 5).coerceAtLeast(1)) },
                        modifier = Modifier.testTag("admin_ad_reward_mins_minus")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease reward minutes", modifier = Modifier.size(18.dp))
                    }
                    OutlinedTextField(
                        value = draft.rewardAdFreeMinutes.toString(),
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(3)
                            digits.toIntOrNull()?.let {
                                draft = draft.copy(rewardAdFreeMinutes = it.coerceIn(1, 120))
                            }
                        },
                        suffix = { Text("m") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .width(88.dp)
                            .testTag("admin_ad_reward_mins_input")
                    )
                    IconButton(
                        onClick = { draft = draft.copy(rewardAdFreeMinutes = (draft.rewardAdFreeMinutes + 5).coerceAtMost(120)) },
                        modifier = Modifier.testTag("admin_ad_reward_mins_plus")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase reward minutes", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 3b. Full AdMob Controls (Position, Session Cap, App Open, Content Rating, Privacy & Test Devices)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_admob_advanced_card")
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
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "पूरे AdMob कंट्रोल (पोजीशन, ऐप-ओपन व नीति)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "सभी ज़रूरी Google AdMob विकल्प यहीं से लाइव बदलें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Banner Position
                Text(
                    text = "Banner ऐड की जगह:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !draft.bannerPositionTop,
                        onClick = { draft = draft.copy(bannerPositionTop = false) },
                        label = { Text("नीचे (Bottom)") },
                        modifier = Modifier.testTag("admin_ad_banner_pos_bottom")
                    )
                    FilterChip(
                        selected = draft.bannerPositionTop,
                        onClick = { draft = draft.copy(bannerPositionTop = true) },
                        label = { Text("ऊपर (Top)") },
                        modifier = Modifier.testTag("admin_ad_banner_pos_top")
                    )
                }

                // Max Interstitials per session
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "एक सेशन में अधिकतम Full-Screen ऐड (${draft.maxInterstitialPerSession})",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { draft = draft.copy(maxInterstitialPerSession = (draft.maxInterstitialPerSession - 1).coerceAtLeast(1)) },
                        modifier = Modifier.testTag("admin_ad_cap_minus")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease session cap", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = draft.maxInterstitialPerSession.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { draft = draft.copy(maxInterstitialPerSession = (draft.maxInterstitialPerSession + 1).coerceAtMost(20)) },
                        modifier = Modifier.testTag("admin_ad_cap_plus")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase session cap", modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // App Open Ad Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "App Open Ad (ऐप खुलने पर)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "सिर्फ़ Free यूज़र्स के लिए — कूलडाउन के साथ सुरक्षित",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.appOpenEnabled,
                        onCheckedChange = { draft = draft.copy(appOpenEnabled = it) },
                        modifier = Modifier.testTag("admin_ad_app_open_switch")
                    )
                }

                if (draft.appOpenEnabled) {
                    OutlinedTextField(
                        value = draft.appOpenUnitId,
                        onValueChange = {
                            draft = draft.copy(appOpenUnitId = it.take(80))
                            validationError = null
                        },
                        label = { Text("App Open Ad Unit ID (Live Mode)") },
                        placeholder = { Text(AdControlConfig.TEST_APP_OPEN_UNIT_ID) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_app_open_unit_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "App Open कूलडाउन (${draft.appOpenCooldownMinutes} मिनट)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { draft = draft.copy(appOpenCooldownMinutes = (draft.appOpenCooldownMinutes - 10).coerceAtLeast(1)) },
                            modifier = Modifier.testTag("admin_ad_ao_cooldown_minus")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease app open cooldown", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "${draft.appOpenCooldownMinutes}m",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { draft = draft.copy(appOpenCooldownMinutes = (draft.appOpenCooldownMinutes + 10).coerceAtMost(240)) },
                            modifier = Modifier.testTag("admin_ad_ao_cooldown_plus")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase app open cooldown", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Content Rating
                Text(
                    text = "Max Ad Content Rating (उम्र के अनुसार ऐड):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdControlConfig.VALID_CONTENT_RATINGS.forEach { rating ->
                        val desc = when (rating) {
                            "G" -> "G (सबके लिए)"
                            "PG" -> "PG (परिवार)"
                            "T" -> "T (किशोर)"
                            else -> "MA (वयस्क)"
                        }
                        FilterChip(
                            selected = draft.maxAdContentRating == rating,
                            onClick = { draft = draft.copy(maxAdContentRating = rating) },
                            label = { Text(desc) },
                            modifier = Modifier.testTag("admin_ad_rating_$rating")
                        )
                    }
                }

                // Privacy & Fallback toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Child-Directed Mode (TFCD)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "बच्चों के अनुकूल विज्ञापनों के लिए चालू करें",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.childDirectedTreatment,
                        onCheckedChange = { draft = draft.copy(childDirectedTreatment = it) },
                        modifier = Modifier.testTag("admin_ad_tfcd_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Non-Personalized Ads (npa=1)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "बिना ट्रैकिंग वाले सामान्य विज्ञापन (GDPR/Privacy सुरक्षित)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.nonPersonalizedAdsOnly,
                        onCheckedChange = { draft = draft.copy(nonPersonalizedAdsOnly = it) },
                        modifier = Modifier.testTag("admin_ad_npa_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "House-Ad Fallback",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "AdMob नो-फिल/ऑफ़लाइन होने पर अपना अपग्रेड कार्ड दिखाएं",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.houseAdFallbackEnabled,
                        onCheckedChange = { draft = draft.copy(houseAdFallbackEnabled = it) },
                        modifier = Modifier.testTag("admin_ad_house_fallback_switch")
                    )
                }

                OutlinedTextField(
                    value = draft.testDeviceHashIds,
                    onValueChange = { draft = draft.copy(testDeviceHashIds = it.take(180)) },
                    label = { Text("Test Device Hash IDs (Comma separated)") },
                    placeholder = { Text("उदाहरण: ABCDEF0123456789") },
                    supportingText = { Text("Logcat से अपने फ़ोन की टेस्ट ID डालें ताकि असली लाइव ऐड पर सेल्फ-क्लिक न हो।") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ad_test_devices_input")
                )
            }
        }

        // 4. Per-Plan Ad Matrix
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_ad_plan_matrix_card")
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
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "किस प्लान में कौन-से ऐड चलें",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "हर प्लान के लिए अलग-अलग तय करें कि कौन-सा विज्ञापन प्रकार चालू रहेगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SubscriptionPlanTier.entries.forEach { tier ->
                    val tierAds = draft.allowedAdsFor(tier)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (tierAds.isEmpty()) {
                            Color(0xFF15803D).copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (tierAds.isEmpty()) {
                                Color(0xFF15803D).copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_tier_row_${tier.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (tierAds.isEmpty()) "Ad-Free ✓" else "${tierAds.size} चालू",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tierAds.isEmpty()) Color(0xFF15803D) else MaterialTheme.colorScheme.primary
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AdPlacementType.entries.forEach { adType ->
                                    val checked = adType in tierAds
                                    FilterChip(
                                        selected = checked,
                                        onClick = {
                                            draft = draft.withPlanAdToggled(tier, adType, enabled = !checked)
                                        },
                                        label = { Text(adType.shortLabel) },
                                        modifier = Modifier.testTag("admin_plan_ad_${tier.id}_${adType.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!validationError.isNullOrBlank()) {
            Text(
                text = validationError!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = saveConfig,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("admin_save_ad_control_button")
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
            Text("ऐड कंट्रोल सेटिंग्स लाइव सेव करें", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdStatusPill(
    label: String,
    highlight: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (highlight) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun AdSecondsStepperRow(
    label: String,
    valueSeconds: Int,
    stepSeconds: Int,
    minSeconds: Int,
    maxSeconds: Int,
    tag: String,
    onChange: (Int) -> Unit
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
        IconButton(
            onClick = { onChange((valueSeconds - stepSeconds).coerceAtLeast(minSeconds)) },
            modifier = Modifier.testTag("${tag}_minus")
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease seconds", modifier = Modifier.size(18.dp))
        }
        OutlinedTextField(
            value = valueSeconds.toString(),
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(4)
                digits.toIntOrNull()?.let { onChange(it.coerceIn(minSeconds, maxSeconds)) }
            },
            suffix = { Text("s") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .width(88.dp)
                .testTag("${tag}_input")
        )
        IconButton(
            onClick = { onChange((valueSeconds + stepSeconds).coerceAtMost(maxSeconds)) },
            modifier = Modifier.testTag("${tag}_plus")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Increase seconds", modifier = Modifier.size(18.dp))
        }
    }
}
