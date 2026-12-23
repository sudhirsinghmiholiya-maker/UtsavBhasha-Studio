package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AdUnits
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Security
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.security.AdminIntegrityReport
import com.example.security.AdminSecurityLock
import com.example.data.TemplateCatalog
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminAccessPolicy
import com.example.model.AdminGlobalConfigState
import com.example.model.AdminLiveAnalyticsState
import com.example.model.BillingCycle
import com.example.model.CompetitorSuperiorityCatalog
import com.example.model.PricingRegion
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.ui.components.AdminAdControlPanel
import com.example.ui.components.AdminDualMarketPlansPanel
import com.example.ui.components.CompetitorFeatureMatrixCard
import com.example.ui.components.OverallSuperiorityCard
import com.example.ui.components.TwelveLanguageComparativeSection

@Composable
fun AdminDashboardScreen(
    isSignedIn: Boolean,
    accountEmail: String,
    isEmailVerified: Boolean,
    globalConfig: AdminGlobalConfigState,
    liveAnalytics: AdminLiveAnalyticsState,
    isSavingConfig: Boolean,
    activeSubscription: ActiveSubscriptionState = ActiveSubscriptionState(),
    previewRegionOverride: PricingRegion? = null,
    selectedBillingCycle: BillingCycle = BillingCycle.THREE_MONTHS,
    onSelectPreviewRegion: (PricingRegion?) -> Unit = {},
    onOpenPaywallPreview: (PricingRegion) -> Unit = {},
    onSimulateTier: (SubscriptionPlanTier, BillingCycle, PricingRegion) -> Unit = { _, _, _ -> },
    onRefreshAnalytics: () -> Unit,
    onSaveGlobalConfig: (AdminGlobalConfigState) -> Unit,
    onSignOutForAdminLogin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val integrityReport = remember(context) { AdminSecurityLock.verify(context) }
    val isAdminVerified = isSignedIn &&
        AdminAccessPolicy.isVerifiedAdmin(accountEmail, isEmailVerified) &&
        integrityReport.isTrusted

    LaunchedEffect(isAdminVerified) {
        if (isAdminVerified && liveAnalytics.lastRefreshedMillis == 0L && !liveAnalytics.isLoading) {
            onRefreshAnalytics()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Back & Verified Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("admin_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back from Admin Panel"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Admin Control & Analytics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "12 Indian Languages Superiority + Live Cloud Controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }

        if (!isAdminVerified) {
            AdminLockedGateCard(
                isSignedIn = isSignedIn,
                currentEmail = accountEmail,
                isEmailVerified = isEmailVerified,
                integrityReport = integrityReport,
                onSwitchToAdminGmail = onSignOutForAdminLogin,
                onBack = onBack
            )
            return@Column
        }

        // Verified Admin Gmail + Anti-Tamper Security Card
        Surface(
            color = Color(0xFFECFDF5),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_verified_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Admin Gmail Verified",
                    tint = Color(0xFF15803D),
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Admin Gmail Verified ✓",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46)
                    )
                    Text(
                        text = accountEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF047857)
                    )
                }
                Surface(
                    color = Color(0xFF15803D),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "ADMIN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        AdminSecurityStatusCard(integrityReport = integrityReport)

        var selectedTab by remember { mutableIntStateOf(0) }
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Stats", maxLines = 1) },
                icon = { Icon(Icons.Default.Analytics, contentDescription = null) },
                modifier = Modifier.testTag("admin_tab_analytics")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Plans", maxLines = 1) },
                icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                modifier = Modifier.testTag("admin_tab_plans")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Ads", maxLines = 1) },
                icon = { Icon(Icons.Default.AdUnits, contentDescription = null) },
                modifier = Modifier.testTag("admin_tab_ads")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Market", maxLines = 1) },
                icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                modifier = Modifier.testTag("admin_tab_market")
            )
            Tab(
                selected = selectedTab == 4,
                onClick = { selectedTab = 4 },
                text = { Text("AI+", maxLines = 1) },
                icon = { Icon(Icons.Default.SettingsRemote, contentDescription = null) },
                modifier = Modifier.testTag("admin_tab_controls")
            )
        }

        when (selectedTab) {
            0 -> {
                LiveCloudAnalyticsCard(
                    liveAnalytics = liveAnalytics,
                    onRefresh = onRefreshAnalytics
                )

                val languageMetrics = remember {
                    CompetitorSuperiorityCatalog.twelveLanguageMetrics(
                        totalTemplates = TemplateCatalog.allTemplates.size
                    )
                }
                val summary = remember(languageMetrics) {
                    CompetitorSuperiorityCatalog.summarize(languageMetrics)
                }

                OverallSuperiorityCard(summary = summary)

                TwelveLanguageComparativeSection(
                    metrics = languageMetrics,
                    liveAnalytics = liveAnalytics
                )

                CompetitorFeatureMatrixCard()
            }
            1 -> {
                AdminDualMarketPlansPanel(
                    globalConfig = globalConfig,
                    activeSubscription = activeSubscription,
                    previewRegionOverride = previewRegionOverride,
                    selectedBillingCycle = selectedBillingCycle,
                    isSaving = isSavingConfig,
                    onSelectPreviewRegion = onSelectPreviewRegion,
                    onOpenPaywallPreview = onOpenPaywallPreview,
                    onSimulateTier = onSimulateTier,
                    onSaveGlobalConfig = onSaveGlobalConfig
                )
            }
            2 -> {
                AdminAdControlPanel(
                    globalConfig = globalConfig,
                    isSaving = isSavingConfig,
                    previewRegion = previewRegionOverride ?: PricingRegion.INDIA_INR,
                    onSaveGlobalConfig = onSaveGlobalConfig
                )
            }
            3 -> {
                com.example.ui.components.AdminMarketplacePanel(
                    globalConfig = globalConfig,
                    isSavingConfig = isSavingConfig,
                    onSaveGlobalConfig = onSaveGlobalConfig
                )
            }
            else -> {
                com.example.ui.components.AdminAiQuotaPanel(
                    globalConfig = globalConfig,
                    isSaving = isSavingConfig,
                    onSaveGlobalConfig = onSaveGlobalConfig
                )
                AdminRemoteControlsPanel(
                    globalConfig = globalConfig,
                    isSaving = isSavingConfig,
                    onSave = onSaveGlobalConfig
                )
            }
        }
    }
}

@Composable
private fun AdminSecurityStatusCard(
    integrityReport: AdminIntegrityReport
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        border = BorderStroke(
            1.dp,
            if (integrityReport.isCertPinned) Color(0xFF15803D).copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_security_lock_card")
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
                    imageVector = Icons.Default.Security,
                    contentDescription = "App Integrity Lock",
                    tint = if (integrityReport.isCertPinned) Color(0xFF15803D) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Anti-Tamper APK Lock & सुरक्षा स्थिति",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (integrityReport.isCertPinned) Color(0xFF15803D).copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (integrityReport.isCertPinned) "PINNED ✓" else "ACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (integrityReport.isCertPinned) Color(0xFF15803D) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = integrityReport.reasonHindi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Package: ${integrityReport.packageName} • Server Rule: ${AdminAccessPolicy.ADMIN_EMAIL}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (integrityReport.certSha256.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SHA-256: ${integrityReport.shortFingerprint}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(integrityReport.certSha256))
                            copied = true
                        },
                        modifier = Modifier.testTag("admin_copy_sha256_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy SHA-256 fingerprint",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copied) "कॉपी हो गया ✓" else "Copy")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLockedGateCard(
    isSignedIn: Boolean,
    currentEmail: String,
    isEmailVerified: Boolean,
    integrityReport: AdminIntegrityReport,
    onSwitchToAdminGmail: () -> Unit,
    onBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_locked_gate_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Admin access locked",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Admin Panel लॉक है",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when {
                    !integrityReport.isTrusted -> integrityReport.reasonHindi
                    !isSignedIn ->
                        "Admin Panel खोलने के लिए वेरीफाइड Admin Gmail (${AdminAccessPolicy.ADMIN_EMAIL}) से साइन-इन करना ज़रूरी है।"
                    !isEmailVerified ->
                        "आपका Gmail ($currentEmail) अभी वेरीफाइड नहीं है। पहले Gmail वेरीफाई करें।"
                    else ->
                        "मौजूदा अकाउंट ($currentEmail) को Admin अनुमति नहीं है। कृपया ${AdminAccessPolicy.ADMIN_EMAIL} से Gmail वेरीफाइड लॉगिन करें।"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (integrityReport.isTrusted) {
                Button(
                    onClick = onSwitchToAdminGmail,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_gate_switch_account_button")
                ) {
                    Text("Admin Gmail से साइन-इन करें", fontWeight = FontWeight.Bold)
                }
            }
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("वापस जाएं")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveCloudAnalyticsCard(
    liveAnalytics: AdminLiveAnalyticsState,
    onRefresh: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_live_analytics_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Cloud Users Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val refreshedStr = if (liveAnalytics.lastRefreshedMillis > 0L) {
                        "Updated: ${SubscriptionCatalog.formatDate(liveAnalytics.lastRefreshedMillis)}"
                    } else {
                        "Firestore से रीयल-टाइम यूज़र डेटा लोड करें"
                    }
                    Text(
                        text = refreshedStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !liveAnalytics.isLoading,
                    modifier = Modifier.testTag("admin_refresh_analytics_button")
                ) {
                    if (liveAnalytics.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh analytics",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Refresh")
                }
            }

            if (!liveAnalytics.errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = liveAnalytics.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiBox(title = "Total Users", value = "${liveAnalytics.totalUsers}", modifier = Modifier.weight(1f))
                KpiBox(title = "Paid + Trial", value = "${liveAnalytics.paidUsers}", modifier = Modifier.weight(1f))
                KpiBox(title = "AutoPay Active", value = "${liveAnalytics.mandateActiveUsers}", modifier = Modifier.weight(1f))
            }

            if (liveAnalytics.tierCounts.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubscriptionPlanTier.entries.forEach { tier ->
                        val count = liveAnalytics.tierCounts[tier] ?: 0
                        FilterChip(
                            selected = count > 0,
                            onClick = {},
                            label = { Text("${tier.name}: $count") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun AdminRemoteControlsPanel(
    globalConfig: AdminGlobalConfigState,
    isSaving: Boolean,
    onSave: (AdminGlobalConfigState) -> Unit
) {
    var bannerAdsEnabled by remember(globalConfig) { mutableStateOf(globalConfig.bannerAdsEnabled) }
    var aiGeneratorEnabled by remember(globalConfig) { mutableStateOf(globalConfig.aiGeneratorEnabled) }
    var freeTrialEnabled by remember(globalConfig) { mutableStateOf(globalConfig.freeTrialEnabled) }
    var maintenanceBannerEnabled by remember(globalConfig) { mutableStateOf(globalConfig.maintenanceBannerEnabled) }
    var announcementBannerText by remember(globalConfig) { mutableStateOf(globalConfig.announcementBannerText) }
    var merchantUpiId by remember(globalConfig) { mutableStateOf(globalConfig.merchantUpiId) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_remote_controls_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Live App Controls (No APK Update Needed)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "यहाँ से किए गए बदलाव तुरंत सभी यूज़र्स के ऐप में लागू होंगे।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ControlSwitchRow(
                title = "Banner Ads Enable (बॉटम बैनर ऐड)",
                subtitle = "Free और Starter मोड में बॉटम बैनर ऐड दिखाएं या रोकें",
                checked = bannerAdsEnabled,
                onCheckedChange = { bannerAdsEnabled = it },
                tag = "admin_toggle_banner_ads"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            ControlSwitchRow(
                title = "AI Poster & Caption Generator",
                subtitle = "Editor में AI टेक्स्ट और कैप्शन जनरेटर चालू/बंद करें",
                checked = aiGeneratorEnabled,
                onCheckedChange = { aiGeneratorEnabled = it },
                tag = "admin_toggle_ai_generator"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            ControlSwitchRow(
                title = "5-Day Trial Offer (₹99 / $2.99)",
                subtitle = "Pricing स्क्रीन पर 5-दिन का ट्रायल प्लान दिखाएं या छिपाएं",
                checked = freeTrialEnabled,
                onCheckedChange = { freeTrialEnabled = it },
                tag = "admin_toggle_free_trial"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            ControlSwitchRow(
                title = "Home Notice / Festival Announcement",
                subtitle = "होम स्क्रीन के ऊपर लाइव सूचना बैनर दिखाएं",
                checked = maintenanceBannerEnabled,
                onCheckedChange = { maintenanceBannerEnabled = it },
                tag = "admin_toggle_announcement_banner"
            )

            OutlinedTextField(
                value = announcementBannerText,
                onValueChange = { announcementBannerText = it.take(240) },
                label = { Text("लाइव सूचना संदेश (Max 240 chars)") },
                placeholder = { Text("जैसे: दिवाली स्पेशल • 83 टेम्पलेट व AI कैप्शन लाइव!") },
                leadingIcon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_announcement_input")
            )

            OutlinedTextField(
                value = merchantUpiId,
                onValueChange = { merchantUpiId = it.take(300) },
                label = { Text("INR Dodo Payments Product ID / Checkout Link") },
                placeholder = { Text("pdt_xxx या pdc_xxx या https://checkout.dodopayments.com/buy/...") },
                supportingText = {
                    Text("${merchantUpiId.length}/300 • Single (pdc_...) या अलग-अलग: trial:pdt_1;starter:pdt_2;standard:pdt_3;pro:pdt_4")
                },
                leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_merchant_upi_input")
            )

            if (globalConfig.updatedByEmail.isNotBlank()) {
                Text(
                    text = "Last published by ${globalConfig.updatedByEmail} (${SubscriptionCatalog.formatDate(globalConfig.updatedAtMillis)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = {
                    onSave(
                        globalConfig.copy(
                            bannerAdsEnabled = bannerAdsEnabled,
                            aiGeneratorEnabled = aiGeneratorEnabled,
                            freeTrialEnabled = freeTrialEnabled,
                            maintenanceBannerEnabled = maintenanceBannerEnabled,
                            announcementBannerText = announcementBannerText.trim(),
                            merchantUpiId = merchantUpiId.trim()
                        )
                    )
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_save_config_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("बदलाव क्लाउड में सेव करें", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ControlSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
