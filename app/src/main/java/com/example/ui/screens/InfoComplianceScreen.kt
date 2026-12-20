package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.CompliancePolicies
import com.example.model.PricingRegion
import com.example.model.StudioLanguage
import com.example.model.SubscriptionPlanTier
import com.example.model.uiStrings
import com.example.ui.ComplianceDocType
import com.example.ui.components.ActiveSubscriptionStatusCard
import com.example.ui.components.DemoPlanSwitcherCard
import com.example.ui.components.MultiTierPricingSection
import com.example.ui.components.detectDevicePricingRegion

@Composable
fun InfoComplianceScreen(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    selectedBillingCycle: BillingCycle,
    selectedPricingRegion: PricingRegion? = null,
    activeComplianceDoc: ComplianceDocType?,
    welcomeSoundEnabled: Boolean = true,
    occasionRemindersEnabled: Boolean = false,
    accountEmail: String = "",
    accountDisplayName: String = "",
    accountPhoneNumber: String = "",
    accountShopName: String = "",
    accountAddress: String = "",
    isSignedIn: Boolean = false,
    isEmailVerified: Boolean = true,
    isEmailPasswordUser: Boolean = false,
    isAdminVerified: Boolean = false,
    freeTrialEnabled: Boolean = true,
    globalMarketMode: com.example.model.GlobalMarketMode = com.example.model.GlobalMarketMode.AUTO,
    pricingOverrides: com.example.model.AdminPricingOverrides = com.example.model.AdminPricingOverrides.DEFAULT,
    cloudSyncError: String? = null,
    onSaveCloudProfile: (displayName: String, phoneNumber: String, shopName: String, address: String) -> Unit = { _, _, _, _ -> },
    onSignInClick: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onSelectBillingCycle: (BillingCycle) -> Unit,
    onSelectPricingRegion: (PricingRegion?) -> Unit = {},
    onActivatePlanImmediate: (SubscriptionPlanTier, BillingCycle, PricingRegion) -> Unit,
    onDemoSwitchPlan: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onToggleWelcomeSound: (Boolean) -> Unit = {},
    onReplayWelcomeSound: () -> Unit = {},
    onToggleOccasionReminders: (Boolean) -> Unit = {},
    onTestOccasionReminder: () -> Unit = {},
    onTestTwoDayFestivalAlert: () -> Unit = {},
    onShareReferralForPro: () -> Unit = {},
    onOpenLanguageSheet: () -> Unit,
    onOpenBrandKitScreen: () -> Unit,
    onOpenComplianceDoc: (ComplianceDocType?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = selectedLanguage.uiStrings()
    val context = LocalContext.current
    val deviceDetectedRegion = remember(context, selectedLanguage) {
        detectDevicePricingRegion(context, selectedLanguage)
    }
    val detectedRegion = if (isAdminVerified && selectedPricingRegion != null) {
        selectedPricingRegion
    } else {
        when (globalMarketMode) {
            com.example.model.GlobalMarketMode.INR_ONLY -> PricingRegion.INDIA_INR
            com.example.model.GlobalMarketMode.USD_ONLY -> PricingRegion.GLOBAL_USD
            com.example.model.GlobalMarketMode.AUTO -> deviceDetectedRegion
        }
    }

    var nameInput by remember(accountDisplayName) { mutableStateOf(accountDisplayName) }
    var phoneInput by remember(accountPhoneNumber) { mutableStateOf(accountPhoneNumber) }
    var shopInput by remember(accountShopName) { mutableStateOf(accountShopName) }
    var addressInput by remember(accountAddress) { mutableStateOf(accountAddress) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Secure Cloud Account Card (Google Login + Mobile/Shop Profile + Sign Out)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cloud_account_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "सुरक्षित क्लाउड अकाउंट",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isSignedIn) {
                                accountEmail.ifBlank { "Google साइन-इन सक्रिय" }
                            } else {
                                "अभी लॉगिन नहीं हुआ है • क्लाउड बैकअप के लिए लॉगिन करें"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = if (isSignedIn) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = if (isSignedIn) "Verified account" else "Not signed in",
                                tint = if (isSignedIn) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isSignedIn) "Verified" else "Guest",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSignedIn) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }
                    }
                }

                if (!cloudSyncError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "क्लाउड सिंक चेतावनी: $cloudSyncError",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(80) },
                    label = { Text("आपका नाम (Display Name)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_account_name_input")
                )

                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it.take(24) },
                    label = { Text("दुकानदार का मोबाइल / WhatsApp नंबर") },
                    supportingText = { Text("केवल दुकान व पोस्टर संपर्क जानकारी के लिए") },
                    placeholder = { Text("+91 98XXXXXXXX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_account_phone_input")
                )

                OutlinedTextField(
                    value = shopInput,
                    onValueChange = { shopInput = it.take(100) },
                    label = { Text("दुकान / संस्था का नाम") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_account_shop_input")
                )

                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it.take(180) },
                    label = { Text("पता या टैगलाइन (Optional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cloud_account_address_input")
                )

                Button(
                    onClick = {
                        onSaveCloudProfile(
                            nameInput.trim(),
                            phoneInput.trim(),
                            shopInput.trim(),
                            addressInput.trim()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_cloud_profile_button")
                ) {
                    Text("प्रोफ़ाइल क्लाउड में सेव करें", fontWeight = FontWeight.Bold)
                }

                if (isSignedIn) {
                    if (isEmailPasswordUser) {
                        OutlinedButton(
                            onClick = { showChangePasswordDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("change_password_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockReset,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("पासवर्ड बदलें / रीसेट करें", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("साइन आउट करें / अकाउंट बदलें", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignInClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("info_google_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gmail / Google से लॉगिन करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isAdminVerified) {
            ComplianceRowCard(
                icon = Icons.Default.AdminPanelSettings,
                title = "Admin Control & 12-Language Analytics",
                subtitle = "Verified Gmail Admin ($accountEmail) • Banner Ads, AI Controls & Competitor Metrics",
                tag = "open_admin_panel_row",
                onClick = onOpenAdminPanel
            )
        }

        ComplianceRowCard(
            icon = Icons.Default.CardGiftcard,
            title = if (activeSubscription.isReferralProActive()) {
                "🎁 Referral Pro सक्रिय है (${activeSubscription.referralSharesCount} शेयर)"
            } else {
                "🎁 1 दोस्त को शेयर करें और 3 दिन मुफ्त Pro पाएं"
            },
            subtitle = "बिना वॉटरमार्क के HD पोस्टर और 30fps रील्स बनाने के लिए WhatsApp पर शेयर करें",
            tag = "info_referral_pro_row",
            onClick = onShareReferralForPro
        )

        // 1. Active Plan & Subscription Status Card
        ActiveSubscriptionStatusCard(
            selectedLanguage = selectedLanguage,
            isProUnlocked = isProUnlocked,
            upiId = upiId,
            activeSubscription = activeSubscription,
            pricingRegion = detectedRegion,
            onShowMessage = onShowMessage
        )

        if (isAdminVerified) {
            com.example.ui.components.AdminMarketPreviewStrip(
                selectedOverride = selectedPricingRegion,
                effectiveRegion = detectedRegion,
                onSelectRegion = onSelectPricingRegion
            )
        }

        // 2. Duration Switcher + Auto-Detected Single Market Pricing + Super-App Comparison
        MultiTierPricingSection(
            activeSubscription = activeSubscription,
            selectedBillingCycle = selectedBillingCycle,
            selectedLanguage = selectedLanguage,
            selectedPricingRegion = detectedRegion,
            freeTrialEnabled = freeTrialEnabled,
            pricingOverrides = pricingOverrides,
            onSelectPricingRegion = { onSelectPricingRegion(it) },
            onSelectBillingCycle = onSelectBillingCycle,
            onActivatePlanImmediate = onActivatePlanImmediate
        )

        // 3. Admin-Only Preview Plan Switcher Card
        if (isAdminVerified) {
            DemoPlanSwitcherCard(
                activeSubscription = activeSubscription,
                selectedBillingCycle = selectedBillingCycle,
                pricingRegion = detectedRegion,
                onDemoSwitchPlan = onDemoSwitchPlan
            )
        }

        // 3b. Welcome Music & Occasion Reminder Notifications Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("welcome_and_reminders_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "स्वागत संगीत व कार्ड रिमाइंडर",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ऐप खुलने पर स्वागत धुन",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "खुलते समय मधुर उत्सव संगीत सुनाएं",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = welcomeSoundEnabled,
                        onCheckedChange = onToggleWelcomeSound,
                        modifier = Modifier.testTag("welcome_sound_switch")
                    )
                }

                OutlinedButton(
                    onClick = onReplayWelcomeSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("replay_welcome_sound_button")
                ) {
                    Text("🎵 स्वागत धुन अभी सुनें", fontWeight = FontWeight.SemiBold)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "दोस्त आमंत्रण, जन्मदिन व सालगिरह रिमाइंडर",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "समय-समय पर फोन में कार्ड बनाने की सूचना भेजें",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = occasionRemindersEnabled,
                        onCheckedChange = onToggleOccasionReminders,
                        modifier = Modifier.testTag("occasion_reminders_switch")
                    )
                }

                OutlinedButton(
                    onClick = onTestOccasionReminder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_occasion_reminder_button")
                ) {
                    Text("🔔 सैंपल रिमाइंडर सूचना देखें", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onTestTwoDayFestivalAlert,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_two_day_festival_alert_button")
                ) {
                    Text("⏰ 2 दिन पहले का त्योहार अलर्ट टेस्ट करें", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 4. Brand Kit Settings Quick Access (Preserved)
        ComplianceRowCard(
            icon = Icons.Default.Palette,
            title = "Brand Kit Settings",
            subtitle = "Define primary color, secondary color & logo placeholder",
            tag = "info_brand_kit_row",
            onClick = onOpenBrandKitScreen
        )

        // 5. Language Quick Access (Preserved)
        ComplianceRowCard(
            icon = Icons.Default.Translate,
            title = "${strings.chooseLanguage} (${selectedLanguage.nativeName})",
            subtitle = "Switch between all 27 Indian & Global languages (incl. RTL Arabic, CJK & European) with bundled fonts",
            tag = "info_language_row",
            onClick = onOpenLanguageSheet
        )

        // 6. Compliance & App Store Readiness Section (Preserved)
        Text(
            text = "App Info & Store Compliance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )

        ComplianceRowCard(
            icon = Icons.Default.PrivacyTip,
            title = "Privacy Policy",
            subtitle = "On-device rendering, Photo Picker privacy, UPI security & grievance contact",
            tag = "privacy_policy_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.PRIVACY_POLICY) }
        )

        ComplianceRowCard(
            icon = Icons.Default.Description,
            title = "Terms & Conditions",
            subtitle = "Local plan pricing, permitted poster rights & merchant terms",
            tag = "terms_of_use_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.TERMS_OF_USE) }
        )

        ComplianceRowCard(
            icon = Icons.Default.CurrencyRupee,
            title = "Refund & Cancellation Policy",
            subtitle = "Digital purchase terms, renewal policy & billing support",
            tag = "refund_cancellation_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.REFUND_CANCELLATION) }
        )

        ComplianceRowCard(
            icon = Icons.Default.LocalShipping,
            title = "Digital Delivery Policy",
            subtitle = "Instant in-app unlock & on-device poster delivery (no physical shipping)",
            tag = "digital_delivery_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.DIGITAL_DELIVERY) }
        )

        ComplianceRowCard(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            title = "Contact Us & Help Guide",
            subtitle = "${CompliancePolicies.SUPPORT_EMAIL} • Grievance officer & quick guide",
            tag = "help_support_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.HELP_SUPPORT) }
        )

        // 7. User-facing App & Cloud Sync Status Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sync_status_build_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "Cloud status",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "App & Cloud Status",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "v2.0",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("sync_version_tag")
                            )
                        }
                    }
                    Text(
                        text = if (isSignedIn) {
                            "Cloud backup active • 83 templates, 27 languages & multi-brand kit ready"
                        } else {
                            "Offline studio ready • Sign in with Google to sync Brand Kit & Drafts"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "UtsavBhasha Studio • Version 2.0",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Bundled scripts (27 languages): Devanagari, Bengali/Assamese, Tamil, Telugu, Gujarati, Kannada, Malayalam, Gurmukhi, Odia, Arabic RTL, CJK, Thai, Cyrillic & Latin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (activeComplianceDoc != null) {
        ComplianceDocDialog(
            docType = activeComplianceDoc,
            upiId = upiId,
            pricingRegion = detectedRegion,
            onCopyPolicy = { label ->
                onShowMessage("$label copied to clipboard.")
            },
            onDismiss = { onOpenComplianceDoc(null) }
        )
    }

    if (showChangePasswordDialog) {
        ChangeOrResetPasswordDialog(
            userEmail = accountEmail,
            isEmailVerified = isEmailVerified,
            onSuccessMessage = onShowMessage,
            onDismiss = { showChangePasswordDialog = false }
        )
    }
}

@Composable
private fun ComplianceRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ComplianceDocDialog(
    docType: ComplianceDocType,
    upiId: String,
    pricingRegion: PricingRegion,
    onCopyPolicy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val policy = when (docType) {
        ComplianceDocType.PRIVACY_POLICY -> CompliancePolicies.privacyPolicy(upiId)
        ComplianceDocType.TERMS_OF_USE -> CompliancePolicies.termsOfUse(upiId, pricingRegion)
        ComplianceDocType.REFUND_CANCELLATION -> CompliancePolicies.refundAndCancellation(upiId)
        ComplianceDocType.DIGITAL_DELIVERY -> CompliancePolicies.digitalDeliveryPolicy()
        ComplianceDocType.HELP_SUPPORT -> CompliancePolicies.contactAndSupport(upiId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = policy.title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = policy.body, style = MaterialTheme.typography.bodyMedium)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText(policy.title, policy.body))
                    onCopyPolicy(policy.title)
                },
                modifier = Modifier.testTag("copy_compliance_policy")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy")
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_compliance_dialog")
            ) {
                Text("Close")
            }
        }
    )
}
