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
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import com.example.ui.ComplianceDocType

@Composable
fun InfoComplianceScreen(
    selectedLanguage: StudioLanguage,
    isProUnlocked: Boolean,
    upiId: String,
    activeComplianceDoc: ComplianceDocType?,
    onOpenLanguageSheet: () -> Unit,
    onOpenBrandKitScreen: () -> Unit,
    onOpenProUnlockSheet: () -> Unit,
    onOpenComplianceDoc: (ComplianceDocType?) -> Unit,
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
        // Pro Status Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isProUnlocked) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ),
            modifier = Modifier.fillMaxWidth()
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
                        imageVector = if (isProUnlocked) Icons.Default.Verified else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = if (isProUnlocked) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                    Column {
                        Text(
                            text = if (isProUnlocked) strings.proUnlockedBadge else strings.unlockPro,
                            fontFamily = selectedLanguage.fontFamily,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isProUnlocked) {
                                "Watermark removed on all high-res PNG exports."
                            } else {
                                "UPI ID: $upiId • One-time Pro unlock or Test toggle"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    onClick = onOpenProUnlockSheet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("info_open_pro_button")
                ) {
                    Text(
                        text = if (isProUnlocked) "Manage Pro & UPI Settings" else strings.unlockPro,
                        fontFamily = selectedLanguage.fontFamily
                    )
                }
            }
        }

        // Brand Kit Settings Quick Access
        ComplianceRowCard(
            icon = Icons.Default.Palette,
            title = "Brand Kit Settings",
            subtitle = "Define primary color, secondary color & logo placeholder",
            tag = "info_brand_kit_row",
            onClick = onOpenBrandKitScreen
        )

        // Language Quick Access
        ComplianceRowCard(
            icon = Icons.Default.Translate,
            title = "${strings.chooseLanguage} (${selectedLanguage.nativeName})",
            subtitle = "Switch between all 12 Indian languages with bundled Noto scripts",
            tag = "info_language_row",
            onClick = onOpenLanguageSheet
        )

        // Compliance & App Store Readiness Section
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
            subtitle = "Personal & small-business poster rights, UPI unlock & content rules",
            tag = "terms_of_use_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.TERMS_OF_USE) }
        )

        ComplianceRowCard(
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            title = "Help & Support",
            subtitle = "12-language guide, WhatsApp sharing, PNG quality & Pro unlock FAQ",
            tag = "help_support_row",
            onClick = { onOpenComplianceDoc(ComplianceDocType.HELP_SUPPORT) }
        )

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
                                text = "v1.2-sync-ready",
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
                        text = "Ready for GitHub sync & APK build",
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
                    text = "UtsavBhasha Studio • Version 1.0",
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
            UtsavBhasha Studio renders all poster graphics, shop details, and custom photos locally on your device. Your saved shop name, phone number, address, and Pro status are stored privately in local app preferences (DataStore).
            
            2. Zero-Permission Photo Selection
            When you upload a photo or shop logo, the app uses the official Android Photo Picker. We never request broad access to your device photo library or external storage.
            
            3. AI Text Suggestions
            When you tap "Generate Lines with AI", only the short topic prompt, selected language, and optional shop name you provide are sent securely via Firebase AI Logic to generate poster text suggestions. Offline Smart Suggestions work 100% locally without network calls.
            
            4. Sharing & Downloads
            Downloaded PNGs are saved to your Pictures/UtsavBhasha Studio folder. Sharing on WhatsApp only transmits the final rendered poster when you tap Share.
        """.trimIndent()

        ComplianceDocType.TERMS_OF_USE -> "Terms of Use" to """
            1. Permitted Use
            You may create and share unlimited personal greetings, festival wishes, local shop offers, and event invitations for personal or small-business marketing.
            
            2. User Content Responsibility
            You are responsible for ensuring that uploaded photos, logos, phone numbers, and offer claims belong to you or have permission for commercial promotion.
            
            3. Free & Pro Features
            Free exports include a small "Made with UtsavBhasha Studio" badge. Unlocking Pro removes the watermark across all 1080×1080 and 1080×1350 exports.
            
            4. Payments & Support
            UPI payments are verified directly with the studio administrator ($upiId). Test mode toggles are provided for evaluation builds.
        """.trimIndent()

        ComplianceDocType.HELP_SUPPORT -> "Help & Support" to """
            Quick Start Guide:
            • Switch Languages: Tap any of the 12 Indian languages at the top of the Templates screen (Hindi, English, Marathi, Bengali, Tamil, Telugu, Gujarati, Kannada, Malayalam, Punjabi, Odia, Assamese).
            • 1-Click Customize: Tap any template card to open the Poster Customizer. Edit your title, message, shop name, phone, and address.
            • Save Shop Branding: Tap "Save Shop Branding" once to auto-fill your shop name, phone, and logo on every template.
            • AI Text Suggestion: Type a short topic (e.g., "Diwali 20% off") and tap "Generate Lines with AI" for natural regional copy—or tap "Instant Smart Line" offline anytime.
            • Export & WhatsApp: Choose 1:1 (1080×1080) for WhatsApp Status or 4:5 (1080×1350) for Flyers, then tap Download PNG or Share on WhatsApp.
            • Pro Unlock: Tap "Unlock Pro", pay via UPI ($upiId), or use demo passcode UTSAVPRO in test mode.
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
