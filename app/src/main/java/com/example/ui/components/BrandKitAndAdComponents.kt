package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.BrandColorPresets
import com.example.model.BrandKitProfile
import com.example.model.PosterFontStyle
import com.example.model.PricingRegion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BrandKitSetupSheet(
    initialProfile: BrandKitProfile,
    onSave: (BrandKitProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var brandName by remember(initialProfile) { mutableStateOf(initialProfile.brandName) }
    var phone by remember(initialProfile) { mutableStateOf(initialProfile.phone) }
    var addressOrTagline by remember(initialProfile) { mutableStateOf(initialProfile.addressOrTagline) }
    var logoUri by remember(initialProfile) { mutableStateOf(initialProfile.logoUri) }
    var primaryColorArgb by remember(initialProfile) { mutableLongStateOf(initialProfile.primaryColorArgb) }
    var secondaryColorArgb by remember(initialProfile) { mutableLongStateOf(initialProfile.secondaryColorArgb) }
    var preferredFont by remember(initialProfile) { mutableStateOf(initialProfile.preferredFontStyle) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Safe if temporary read grant only
            }
            logoUri = uri.toString()
        }
    }

    val primaryColor = Color(primaryColorArgb.toInt())
    val secondaryColor = Color(secondaryColorArgb.toInt())
    val isLight = primaryColor.luminance() > 0.55f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "My Signature Style Card",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Save logo, colors & font for 1-tap branding",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_brand_kit_sheet_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Brand Kit")
                }
            }

            // Live Mini Signature Card Preview
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, secondaryColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.85f))))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!logoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = logoUri,
                            contentDescription = "Brand logo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, secondaryColor, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(secondaryColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = brandName.trim().take(2).uppercase().ifBlank { "UB" },
                                color = if (secondaryColor.luminance() > 0.5f) Color(0xFF1F1412) else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = brandName.ifBlank { "Your Shop or Creator Name" },
                            color = if (isLight) Color(0xFF1F1412) else Color.White,
                            fontFamily = if (preferredFont == PosterFontStyle.CLASSIC) FontFamily.Serif else FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOfNotNull(
                                phone.takeIf { it.isNotBlank() },
                                addressOrTagline.takeIf { it.isNotBlank() }
                            ).joinToString(" • ").ifBlank { "Phone • Tagline / Address" },
                            color = if (isLight) Color(0xFF450A0A) else secondaryColor,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Font: ${preferredFont.label}",
                            color = (if (isLight) Color(0xFF1F1412) else Color.White).copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Logo Picker Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        logoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("brand_kit_pick_logo_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (logoUri.isNullOrBlank()) "Upload Logo / Photo" else "Change Logo")
                }

                if (!logoUri.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = { logoUri = null },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("brand_kit_remove_logo_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove logo", modifier = Modifier.size(18.dp))
                    }
                }
            }

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Brand / Creator Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brand_kit_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone / WhatsApp") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_kit_phone_input")
                )
                OutlinedTextField(
                    value = addressOrTagline,
                    onValueChange = { addressOrTagline = it },
                    label = { Text("Tagline / Address") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_kit_address_input")
                )
            }

            Text(
                text = "Primary & Secondary Colors",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BrandColorPresets.all.forEach { preset ->
                    val selected = primaryColorArgb == preset.primaryArgb &&
                        secondaryColorArgb == preset.secondaryArgb
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("brand_color_preset_${preset.id}")
                            .clickable {
                                primaryColorArgb = preset.primaryArgb
                                secondaryColorArgb = preset.secondaryArgb
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(preset.primaryArgb.toInt()),
                                            Color(preset.secondaryArgb.toInt())
                                        )
                                    )
                                )
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = preset.name,
                                    tint = if (Color(preset.primaryArgb.toInt()).luminance() > 0.55f) {
                                        Color(0xFF1F1412)
                                    } else {
                                        Color.White
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = preset.name.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Text(
                text = "Preferred Font Style",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterFontStyle.entries.forEach { style ->
                    FilterChip(
                        selected = preferredFont == style,
                        onClick = { preferredFont = style },
                        label = { Text(style.label) },
                        modifier = Modifier.testTag("brand_kit_font_${style.id}")
                    )
                }
            }

            Button(
                onClick = {
                    onSave(
                        BrandKitProfile(
                            brandName = brandName.trim(),
                            phone = phone.trim(),
                            addressOrTagline = addressOrTagline.trim(),
                            logoUri = logoUri,
                            primaryColorArgb = primaryColorArgb,
                            secondaryColorArgb = secondaryColorArgb,
                            preferredFontStyle = preferredFont
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_brand_kit_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Save Brand Kit", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Non-intrusive bottom Banner Ad displayed in Free Mode and Starter Plan.
 * Integration hook: replace inner banner content with an AndroidView(AdView) when linking Google Mobile Ads SDK.
 * Strictly no interstitial or pop-up ads are ever shown.
 */
@Composable
fun StudioBannerAd(
    onOpenPro: () -> Unit,
    isStarterPlan: Boolean = false,
    pricingRegion: PricingRegion = PricingRegion.INDIA_INR,
    adConfig: com.example.model.AdControlConfig = com.example.model.AdControlConfig.DEFAULT,
    activePlacement: com.example.model.AdPlacementType = com.example.model.AdPlacementType.BANNER,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    val hasCustomCreative = adConfig.customAdHeadline.isNotBlank()
    val customUrl = adConfig.customAdTargetUrl.takeIf {
        it.isNotBlank() && com.example.model.AdControlConfig.isValidHttpsAdUrl(it)
    }

    val badgeLabel = when (activePlacement) {
        com.example.model.AdPlacementType.PROMO_STRIP -> if (isGlobalUsd) "Sponsor" else "प्रोमो"
        com.example.model.AdPlacementType.REWARDED_CARD -> if (isGlobalUsd) "Bonus" else "बोनस"
        else -> "Ad"
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("free_mode_banner_ad")
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            hasCustomCreative -> adConfig.customAdHeadline
                            isStarterPlan && isGlobalUsd -> "Starter Plan • Watermark-Free Active ✓"
                            isStarterPlan -> "Starter Plan • वॉटरमार्क-फ्री चालू ✓"
                            isGlobalUsd -> "Free Mode • 83 Templates & 27 Languages Free"
                            else -> "Free Mode • 83 टेम्पलेट व 27 भाषाएँ फ्री"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            hasCustomCreative && adConfig.customAdSubtitle.isNotBlank() -> adConfig.customAdSubtitle
                            isStarterPlan && isGlobalUsd -> "Go 100% Ad-Free + 4-Brand Kit with Standard ($5.99+)"
                            isStarterPlan -> "100% Ad-Free व 4-Shop Kit के लिए Standard (₹159+) लें"
                            isGlobalUsd -> "No Pop-ups • Remove watermark with $2.99 Trial or Starter"
                            else -> "ऐड और वॉटरमार्क हटाने के लिए ₹99 Trial या Starter देखें"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = {
                        if (customUrl != null) {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(customUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }.onFailure { onOpenPro() }
                        } else {
                            onOpenPro()
                        }
                    },
                    modifier = Modifier.testTag("banner_remove_ads_button")
                ) {
                    Text(
                        text = when {
                            hasCustomCreative && adConfig.customAdCtaLabel.isNotBlank() -> adConfig.customAdCtaLabel
                            isStarterPlan -> "Ad-Free"
                            isGlobalUsd -> "Plans"
                            else -> "प्लान देखें"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TimedFullScreenBreakAdDialog(
    adConfig: com.example.model.AdControlConfig,
    pricingRegion: PricingRegion,
    onOpenPro: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    var secondsLeft by remember(adConfig.fullScreenCloseDelaySeconds) {
        mutableStateOf(adConfig.fullScreenCloseDelaySeconds.coerceIn(0, 20))
    }
    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }
    val customUrl = adConfig.customAdTargetUrl.takeIf {
        it.isNotBlank() && com.example.model.AdControlConfig.isValidHttpsAdUrl(it)
    }

    AlertDialog(
        onDismissRequest = { if (secondsLeft <= 0) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (isGlobalUsd) "Sponsored" else "विज्ञापन",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = adConfig.customAdHeadline.ifBlank {
                        if (isGlobalUsd) "Enjoy Ad-Free UtsavBhasha Studio" else "बिना ऐड के HD पोस्टर बनाएँ"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = adConfig.customAdSubtitle.ifBlank {
                        if (isGlobalUsd) {
                            "Closing starts your next ad-free screen (${com.example.model.AdControlConfig.formatDurationCompact(adConfig.adCooldownFreeScreenSeconds)})."
                        } else {
                            "बंद करने के बाद आपको ${com.example.model.AdControlConfig.formatDurationCompact(adConfig.adCooldownFreeScreenSeconds)} तक पूरी तरह Free Screen मिलेगी।"
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = {
                        if (customUrl != null) {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(customUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        } else {
                            onOpenPro()
                        }
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("fullscreen_ad_cta_button")
                ) {
                    Text(
                        text = adConfig.customAdCtaLabel.ifBlank {
                            if (isGlobalUsd) "Go Ad-Free" else "Ad-Free प्लान देखें"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = secondsLeft <= 0,
                modifier = Modifier.testTag("fullscreen_ad_close_button")
            ) {
                Text(
                    text = if (secondsLeft > 0) {
                        if (isGlobalUsd) "Close (${secondsLeft}s)" else "बंद करें (${secondsLeft}s)"
                    } else {
                        if (isGlobalUsd) "Close & Continue" else "बंद करें और जारी रखें"
                    }
                )
            }
        }
    )
}
