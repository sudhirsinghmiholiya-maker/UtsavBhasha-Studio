package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.StudioLanguage
import com.example.model.SubscriptionPlanTier
import com.example.model.uiStrings
import com.example.ui.ComplianceDocType
import com.example.ui.components.ActiveSubscriptionStatusCard
import com.example.ui.components.CancelAutoPayConfirmDialog
import com.example.ui.components.DemoPlanSwitcherCard
import com.example.ui.components.MultiTierPricingSection

@Composable
fun InfoComplianceScreen(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeSubscription: ActiveSubscriptionState,
    selectedBillingCycle: BillingCycle,
    showCancelAutoPayDialog: Boolean,
    activeComplianceDoc: ComplianceDocType?,
    onSelectBillingCycle: (BillingCycle) -> Unit,
    onActivatePlanImmediate: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onDemoSwitchPlan: (SubscriptionPlanTier, BillingCycle) -> Unit,
    onRequestCancelAutoPay: () -> Unit,
    onConfirmCancelAutoPay: () -> Unit,
    onDismissCancelAutoPay: () -> Unit,
    onOpenLanguageSheet: () -> Unit,
    onOpenBrandKitScreen: () -> Unit,
    onOpenComplianceDoc: (ComplianceDocType?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = selectedLanguage.uiStrings()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Active Plan & PhonePe / UPI Auto-Pay Mandate Card
        ActiveSubscriptionStatusCard(
            selectedLanguage = selectedLanguage,
            isProUnlocked = isProUnlocked,
            upiId = upiId,
            activeSubscription = activeSubscription,
            onRequestCancelAutoPay = onRequestCancelAutoPay,
            onShowMessage = onShowMessage
        )

        // 2. Duration Switcher (1 महीना | 3 महीने | 1 साल) + All 5 Plans + 5-Day Trial
        MultiTierPricingSection(
            activeSubscription = activeSubscription,
            selectedBillingCycle = selectedBillingCycle,
            onSelectBillingCycle = onSelectBillingCycle,
            onActivatePlanImmediate = onActivatePlanImmediate
        )

        // 3. Demo / Test Plan Switcher Card
        DemoPlanSwitcherCard(
            activeSubscription = activeSubscription,
            selectedBillingCycle = selectedBillingCycle,
            onDemoSwitchPlan = onDemoSwitchPlan
        )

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
            subtitle = "Switch between all 12 Indian languages with bundled Noto scripts",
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
            subtitle = "On-device poster rendering, Photo Picker privacy & AI usage",
            tag = "privacy_policy_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.PRIVACY_POLICY) }
        )

        ComplianceRowCard(
            icon = Icons.Default.Description,
            title = "Terms of Use",
            subtitle = "Personal & small-business poster rights, UPI plans & Auto-Pay rules",
            tag = "terms_of_use_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.TERMS_OF_USE) }
        )

        ComplianceRowCard(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            title = "Help & Support",
            subtitle = "12-language guide, WhatsApp sharing, Bulk Create & Auto-Pay FAQ",
            tag = "help_support_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.HELP_SUPPORT) }
        )

        // 7. Sync Status & Build Note (Preserved v2.0-phase2-complete)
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
                    contentDescription = "Sync status",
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
                            text = "Sync Status & Build Note",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "v2.0-phase2-complete",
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
                        text = "Ready for GitHub sync & APK build • Phase 2 Bulk Create & Multi-Tier Plans",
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
                    text = "Bundled scripts: Devanagari, Bengali/Assamese, Tamil, Telugu, Gujarati, Kannada, Malayalam, Gurmukhi, Odia & Latin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showCancelAutoPayDialog) {
        CancelAutoPayConfirmDialog(
            activeSubscription = activeSubscription,
            onConfirmCancelAutoPay = onConfirmCancelAutoPay,
            onDismiss = onDismissCancelAutoPay
        )
    }

    if (activeComplianceDoc != null) {
        ComplianceDocDialog(
            docType = activeComplianceDoc,
            upiId = upiId,
            onDismiss = { onOpenComplianceDoc(null) }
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
    onDismiss: () -> Unit
) {
    val (title, body) = when (docType) {
        ComplianceDocType.PRIVACY_POLICY -> "Privacy Policy" to """
            Effective Date: November 2026
            
            1. On-Device Poster Creation
            UtsavBhasha Studio renders all poster graphics, shop details, and custom photos locally on your device. Your saved shop name, phone number, address, and subscription status are stored privately in local app preferences (DataStore).
            
            2. Zero-Permission Photo Selection
            When you upload a photo or shop logo, the app uses the official Android Photo Picker. We never request broad access to your device photo library or external storage.
            
            3. AI Text Suggestions
            When you tap "Generate Lines with AI", only the short topic prompt, selected language, and optional shop name you provide are sent securely via Firebase AI Logic to generate poster text suggestions. Offline Smart Suggestions work 100% locally without network calls.
            
            4. Sharing & Downloads
            Downloaded PNGs and JPGs are saved to your Pictures/UtsavBhasha Studio folder. Sharing on WhatsApp only transmits the final rendered poster when you tap Share.
        """.trimIndent()

        ComplianceDocType.TERMS_OF_USE -> "Terms of Use" to """
            1. Permitted Use
            You may create and share unlimited personal greetings, festival wishes, local shop offers, and event invitations for personal or small-business marketing.
            
            2. User Content Responsibility
            You are responsible for ensuring that uploaded photos, logos, phone numbers, and offer claims belong to you or have permission for commercial promotion.
            
            3. Free & Paid Plans
            Free exports include a small "Made with UtsavBhasha Studio" badge and a non-intrusive bottom banner ad. Paid tiers (Micro-Pack ₹9, 5-Day Trial ₹297, Starter, Standard, Pro Bundle) unlock watermark-free exports, Ad-Free studio (Standard & Pro Bundle), Brand Kit auto-apply, and Bulk Create tools.
            
            4. 5-Day Trial & PhonePe / UPI Auto-Pay Cancellation
            The 5-day trial displays exact start and end dates upfront. If Auto-Pay is not deleted within 5 days, the 3-month plan at ₹99/month (₹297 / 3 months) activates automatically after 5 days. You can cancel Auto-Pay in one tap inside the app or inside PhonePe / your UPI app's Autopay (Mandates) section before the trigger date without any charge. UPI details: $upiId.
        """.trimIndent()

        ComplianceDocType.HELP_SUPPORT -> "Help & Support" to """
            Quick Start Guide:
            • Switch Languages: Tap any of the 12 Indian languages at the top of the Templates screen (Hindi, English, Marathi, Bengali, Tamil, Telugu, Gujarati, Kannada, Malayalam, Punjabi, Odia, Assamese).
            • Bulk Create: Tap "Bulk Create (एक साथ कई पोस्टर)" on the Templates screen to select 3–10 festivals/occasions, auto-apply your Brand Kit, and download or share all ready-made posters.
            • Save Brand Kit: Define your primary & secondary colors, font style, shop info, and logo in the Brand Kit tab for 1-tap branding everywhere.
            • AI Text & Fun Shayari: Choose a tone (including Fun & Shayari) or tap one of 27+ festival Quick Presets in Studio.
            • Plans & Auto-Pay: Pick 1 महीना, 3 महीने, or 1 साल in Info & Pro, tap "पेमेंट करें / प्लान चालू करें" for instant Auto-Verify, or use "Auto-Pay डिलीट / बंद करें" anytime.
        """.trimIndent()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = body, style = MaterialTheme.typography.bodyMedium)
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
