package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.BrandColorPresets
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.BrandSwatchColor
import com.example.model.PosterFontStyle
import com.example.model.ShopBusinessType

@Composable
fun BrandKitScreen(
    initialProfile: BrandKitProfile,
    isBrandKitAppliedInEditor: Boolean,
    hasMultiBrandAccess: Boolean = true,
    onOpenProUpgrade: () -> Unit = {},
    savedProfiles: List<BrandKitProfile> = emptyList(),
    onSelectSavedProfile: (BrandKitProfile) -> Unit = {},
    onDeleteSavedProfile: (String) -> Unit = {},
    onSaveBrandKit: (BrandKitProfile) -> Unit,
    onSaveAndApplyToEditor: (BrandKitProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var brandName by remember(initialProfile) { mutableStateOf(initialProfile.brandName) }
    var phone by remember(initialProfile) { mutableStateOf(initialProfile.phone) }
    var addressOrTagline by remember(initialProfile) { mutableStateOf(initialProfile.addressOrTagline) }
    var logoUri by remember(initialProfile) { mutableStateOf(initialProfile.logoUri) }
    var primaryColorArgb by remember(initialProfile) { mutableLongStateOf(initialProfile.primaryColorArgb) }
    var secondaryColorArgb by remember(initialProfile) { mutableLongStateOf(initialProfile.secondaryColorArgb) }
    var primaryHexText by remember(initialProfile) {
        mutableStateOf(BrandColorPresets.formatHex(initialProfile.primaryColorArgb))
    }
    var secondaryHexText by remember(initialProfile) {
        mutableStateOf(BrandColorPresets.formatHex(initialProfile.secondaryColorArgb))
    }
    var preferredFont by remember(initialProfile) { mutableStateOf(initialProfile.preferredFontStyle) }
    var placeholderLabel by remember(initialProfile) { mutableStateOf(initialProfile.logoPlaceholderLabel) }
    var placeholderIcon by remember(initialProfile) { mutableStateOf(initialProfile.logoPlaceholderIcon) }
    var useLogoPlaceholder by remember(initialProfile) { mutableStateOf(initialProfile.useLogoPlaceholderWhenEmpty) }
    var businessType by remember(initialProfile) { mutableStateOf(initialProfile.businessType) }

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
                // Temporary read grant still works for preview/export
            }
            logoUri = uri.toString()
        }
    }

    val launchLogoPicker = {
        logoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val draftProfile = BrandKitProfile(
        brandName = brandName.trim(),
        phone = phone.trim(),
        addressOrTagline = addressOrTagline.trim(),
        logoUri = logoUri,
        primaryColorArgb = primaryColorArgb,
        secondaryColorArgb = secondaryColorArgb,
        preferredFontStyle = preferredFont,
        logoPlaceholderLabel = placeholderLabel.trim(),
        logoPlaceholderIcon = placeholderIcon,
        useLogoPlaceholderWhenEmpty = useLogoPlaceholder,
        businessType = businessType
    )

    val hasUnsavedChanges = draftProfile != initialProfile

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("brand_kit_settings_screen")
    ) {
        val isTwoPane = maxWidth >= 720.dp

        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BrandKitLivePreviewCard(
                        profile = draftProfile,
                        hasUnsavedChanges = hasUnsavedChanges,
                        isAppliedInEditor = isBrandKitAppliedInEditor,
                        onPickLogo = launchLogoPicker,
                        onSave = { onSaveBrandKit(draftProfile) },
                        onSaveAndApply = { onSaveAndApplyToEditor(draftProfile) }
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.58f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BrandKitConfigCards(
                        profile = draftProfile,
                        hasMultiBrandAccess = hasMultiBrandAccess,
                        onOpenProUpgrade = onOpenProUpgrade,
                        savedProfiles = savedProfiles,
                        primaryHexText = primaryHexText,
                        secondaryHexText = secondaryHexText,
                        onSelectSavedProfile = onSelectSavedProfile,
                        onDeleteSavedProfile = onDeleteSavedProfile,
                        onPrimarySwatchClick = { argb ->
                            primaryColorArgb = argb
                            primaryHexText = BrandColorPresets.formatHex(argb)
                        },
                        onPrimaryHexChange = { raw ->
                            primaryHexText = raw.uppercase().take(9)
                            BrandColorPresets.parseHexColorOrNull(raw)?.let { parsed ->
                                primaryColorArgb = parsed
                            }
                        },
                        onSecondarySwatchClick = { argb ->
                            secondaryColorArgb = argb
                            secondaryHexText = BrandColorPresets.formatHex(argb)
                        },
                        onSecondaryHexChange = { raw ->
                            secondaryHexText = raw.uppercase().take(9)
                            BrandColorPresets.parseHexColorOrNull(raw)?.let { parsed ->
                                secondaryColorArgb = parsed
                            }
                        },
                        onApplyPairPreset = { p, s ->
                            primaryColorArgb = p
                            secondaryColorArgb = s
                            primaryHexText = BrandColorPresets.formatHex(p)
                            secondaryHexText = BrandColorPresets.formatHex(s)
                        },
                        onPickLogo = launchLogoPicker,
                        onRemoveLogo = { logoUri = null },
                        onUseLogoPlaceholderChange = { useLogoPlaceholder = it },
                        onPlaceholderLabelChange = { placeholderLabel = it.take(6) },
                        onPlaceholderIconSelect = { placeholderIcon = it },
                        onBrandNameChange = { brandName = it },
                        onPhoneChange = { phone = it },
                        onAddressChange = { addressOrTagline = it },
                        onBusinessTypeSelect = { businessType = it },
                        onPreferredFontSelect = { preferredFont = it },
                        onResetDefaults = {
                            val defaults = BrandKitProfile()
                            brandName = defaults.brandName
                            phone = defaults.phone
                            addressOrTagline = defaults.addressOrTagline
                            logoUri = defaults.logoUri
                            primaryColorArgb = defaults.primaryColorArgb
                            secondaryColorArgb = defaults.secondaryColorArgb
                            primaryHexText = BrandColorPresets.formatHex(defaults.primaryColorArgb)
                            secondaryHexText = BrandColorPresets.formatHex(defaults.secondaryColorArgb)
                            preferredFont = defaults.preferredFontStyle
                            placeholderLabel = defaults.logoPlaceholderLabel
                            placeholderIcon = defaults.logoPlaceholderIcon
                            useLogoPlaceholder = defaults.useLogoPlaceholderWhenEmpty
                            businessType = defaults.businessType
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BrandKitLivePreviewCard(
                    profile = draftProfile,
                    hasUnsavedChanges = hasUnsavedChanges,
                    isAppliedInEditor = isBrandKitAppliedInEditor,
                    onPickLogo = launchLogoPicker,
                    onSave = { onSaveBrandKit(draftProfile) },
                    onSaveAndApply = { onSaveAndApplyToEditor(draftProfile) }
                )

                BrandKitConfigCards(
                    profile = draftProfile,
                    hasMultiBrandAccess = hasMultiBrandAccess,
                    onOpenProUpgrade = onOpenProUpgrade,
                    savedProfiles = savedProfiles,
                    primaryHexText = primaryHexText,
                    secondaryHexText = secondaryHexText,
                    onSelectSavedProfile = onSelectSavedProfile,
                    onDeleteSavedProfile = onDeleteSavedProfile,
                    onPrimarySwatchClick = { argb ->
                        primaryColorArgb = argb
                        primaryHexText = BrandColorPresets.formatHex(argb)
                    },
                    onPrimaryHexChange = { raw ->
                        primaryHexText = raw.uppercase().take(9)
                        BrandColorPresets.parseHexColorOrNull(raw)?.let { parsed ->
                            primaryColorArgb = parsed
                        }
                    },
                    onSecondarySwatchClick = { argb ->
                        secondaryColorArgb = argb
                        secondaryHexText = BrandColorPresets.formatHex(argb)
                    },
                    onSecondaryHexChange = { raw ->
                        secondaryHexText = raw.uppercase().take(9)
                        BrandColorPresets.parseHexColorOrNull(raw)?.let { parsed ->
                            secondaryColorArgb = parsed
                        }
                    },
                    onApplyPairPreset = { p, s ->
                        primaryColorArgb = p
                        secondaryColorArgb = s
                        primaryHexText = BrandColorPresets.formatHex(p)
                        secondaryHexText = BrandColorPresets.formatHex(s)
                    },
                    onPickLogo = launchLogoPicker,
                    onRemoveLogo = { logoUri = null },
                    onUseLogoPlaceholderChange = { useLogoPlaceholder = it },
                    onPlaceholderLabelChange = { placeholderLabel = it.take(6) },
                    onPlaceholderIconSelect = { placeholderIcon = it },
                    onBrandNameChange = { brandName = it },
                    onPhoneChange = { phone = it },
                    onAddressChange = { addressOrTagline = it },
                    onBusinessTypeSelect = { businessType = it },
                    onPreferredFontSelect = { preferredFont = it },
                    onResetDefaults = {
                        val defaults = BrandKitProfile()
                        brandName = defaults.brandName
                        phone = defaults.phone
                        addressOrTagline = defaults.addressOrTagline
                        logoUri = defaults.logoUri
                        primaryColorArgb = defaults.primaryColorArgb
                        secondaryColorArgb = defaults.secondaryColorArgb
                        primaryHexText = BrandColorPresets.formatHex(defaults.primaryColorArgb)
                        secondaryHexText = BrandColorPresets.formatHex(defaults.secondaryColorArgb)
                        preferredFont = defaults.preferredFontStyle
                        placeholderLabel = defaults.logoPlaceholderLabel
                        placeholderIcon = defaults.logoPlaceholderIcon
                        useLogoPlaceholder = defaults.useLogoPlaceholderWhenEmpty
                        businessType = defaults.businessType
                    }
                )
            }
        }
    }
}

@Composable
private fun BrandKitLivePreviewCard(
    profile: BrandKitProfile,
    hasUnsavedChanges: Boolean,
    isAppliedInEditor: Boolean,
    onPickLogo: () -> Unit,
    onSave: () -> Unit,
    onSaveAndApply: () -> Unit
) {
    val primaryColor = Color(profile.primaryColorArgb.toInt())
    val secondaryColor = Color(profile.secondaryColorArgb.toInt())
    val isLight = primaryColor.luminance() > 0.55f
    val footerBg = Color(
        red = (primaryColor.red * 0.62f).coerceIn(0f, 1f),
        green = (primaryColor.green * 0.62f).coerceIn(0f, 1f),
        blue = (primaryColor.blue * 0.62f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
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
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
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
                            text = "Brand Kit Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Saved in DataStore • 1-tap toggle in Studio Editor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = if (hasUnsavedChanges) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("brand_kit_sync_badge")
                ) {
                    Text(
                        text = if (hasUnsavedChanges) "Unsaved" else "Synced",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        color = if (hasUnsavedChanges) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Signature Brand Preview Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                primaryColor,
                                Color(
                                    red = (primaryColor.red * 0.78f + secondaryColor.red * 0.22f).coerceIn(0f, 1f),
                                    green = (primaryColor.green * 0.78f + secondaryColor.green * 0.22f).coerceIn(0f, 1f),
                                    blue = (primaryColor.blue * 0.78f + secondaryColor.blue * 0.22f).coerceIn(0f, 1f),
                                    alpha = 1f
                                )
                            )
                        )
                    )
                    .border(2.dp, secondaryColor.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Live Logo Image or Logo Placeholder Slot
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .clickable { onPickLogo() }
                            .testTag("brand_kit_preview_logo_slot"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profile.logoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = profile.logoUri,
                                contentDescription = "Selected brand logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.5.dp, secondaryColor, CircleShape)
                            )
                        } else {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(color = footerBg.copy(alpha = 0.9f))
                                drawCircle(
                                    color = secondaryColor,
                                    style = Stroke(
                                        width = 5f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                            if (profile.logoPlaceholderIcon == BrandLogoPlaceholderIcon.MONOGRAM) {
                                Text(
                                    text = profile.resolvedPlaceholderMonogram(),
                                    color = secondaryColor,
                                    fontFamily = if (profile.preferredFontStyle == PosterFontStyle.CLASSIC) {
                                        FontFamily.Serif
                                    } else {
                                        FontFamily.SansSerif
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = profile.logoPlaceholderIcon.symbol,
                                        fontSize = 24.sp
                                    )
                                    Text(
                                        text = profile.resolvedPlaceholderMonogram(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = profile.brandName.ifBlank { "Your Brand / Shop Name" },
                        color = if (isLight) Color(0xFF1F1412) else Color.White,
                        fontFamily = if (profile.preferredFontStyle == PosterFontStyle.CLASSIC) {
                            FontFamily.Serif
                        } else {
                            FontFamily.SansSerif
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        color = (if (isLight) Color(0xFF1F1412) else footerBg).copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = listOfNotNull(
                                    profile.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                                    profile.addressOrTagline.takeIf { it.isNotBlank() }?.let { "📍 $it" }
                                ).joinToString("  •  ").ifBlank {
                                    "Primary ${BrandColorPresets.formatHex(profile.primaryColorArgb)}  •  Secondary ${BrandColorPresets.formatHex(profile.secondaryColorArgb)}"
                                },
                                color = secondaryColor,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_brand_kit_screen_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Kit", fontWeight = FontWeight.SemiBold, maxLines = 1)
                }

                Button(
                    onClick = onSaveAndApply,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("apply_and_open_editor_button")
                ) {
                    Icon(Icons.Default.Brush, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAppliedInEditor) "Update & Edit Poster" else "Apply in Editor",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrandKitConfigCards(
    profile: BrandKitProfile,
    hasMultiBrandAccess: Boolean,
    onOpenProUpgrade: () -> Unit,
    savedProfiles: List<BrandKitProfile>,
    primaryHexText: String,
    secondaryHexText: String,
    onSelectSavedProfile: (BrandKitProfile) -> Unit,
    onDeleteSavedProfile: (String) -> Unit,
    onPrimarySwatchClick: (Long) -> Unit,
    onPrimaryHexChange: (String) -> Unit,
    onSecondarySwatchClick: (Long) -> Unit,
    onSecondaryHexChange: (String) -> Unit,
    onApplyPairPreset: (primaryArgb: Long, secondaryArgb: Long) -> Unit,
    onPickLogo: () -> Unit,
    onRemoveLogo: () -> Unit,
    onUseLogoPlaceholderChange: (Boolean) -> Unit,
    onPlaceholderLabelChange: (String) -> Unit,
    onPlaceholderIconSelect: (BrandLogoPlaceholderIcon) -> Unit,
    onBrandNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onBusinessTypeSelect: (ShopBusinessType) -> Unit,
    onPreferredFontSelect: (PosterFontStyle) -> Unit,
    onResetDefaults: () -> Unit
) {
    if (savedProfiles.isNotEmpty() || !hasMultiBrandAccess) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasMultiBrandAccess) {
                            "Saved Shop Profiles (1-टैप स्विच • max 4)"
                        } else {
                            "1 प्रोफ़ाइल फ्री • 4 दुकानें (Standard ₹159+)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!hasMultiBrandAccess) {
                        TextButton(
                            onClick = onOpenProUpgrade,
                            modifier = Modifier.testTag("unlock_multi_brand_button")
                        ) {
                            Text("Standard लें")
                        }
                    }
                }
                if (savedProfiles.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedProfiles.forEachIndexed { idx, saved ->
                            val isCurrent = saved.brandName.equals(profile.brandName, ignoreCase = true)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                FilterChip(
                                    selected = isCurrent,
                                    onClick = { onSelectSavedProfile(saved) },
                                    label = {
                                        Text("${saved.businessType.emoji} ${saved.brandName}")
                                    },
                                    modifier = Modifier.testTag("switch_brand_profile_$idx")
                                )
                                TextButton(
                                    onClick = { onDeleteSavedProfile(saved.brandName) },
                                    modifier = Modifier.testTag("delete_brand_profile_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete profile ${saved.brandName}",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 1. Primary & Secondary Brand Colors Card
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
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
                Text(
                    text = "Brand Colors",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.testTag("reset_brand_kit_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }

            // Primary Color
            ColorPickerSection(
                title = "Primary Color (Background)",
                selectedArgb = profile.primaryColorArgb,
                hexText = primaryHexText,
                swatches = BrandColorPresets.primarySwatches,
                hexFieldTestTag = "brand_kit_primary_hex_input",
                swatchTagPrefix = "primary_swatch",
                onSwatchSelect = onPrimarySwatchClick,
                onHexChange = onPrimaryHexChange
            )

            // Secondary Color
            ColorPickerSection(
                title = "Secondary Color (Accent & Borders)",
                selectedArgb = profile.secondaryColorArgb,
                hexText = secondaryHexText,
                swatches = BrandColorPresets.secondarySwatches,
                hexFieldTestTag = "brand_kit_secondary_hex_input",
                swatchTagPrefix = "secondary_swatch",
                onSwatchSelect = onSecondarySwatchClick,
                onHexChange = onSecondaryHexChange
            )

            Text(
                text = "Quick Color Pairs",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrandColorPresets.all.forEach { preset ->
                    val selected = profile.primaryColorArgb == preset.primaryArgb &&
                        profile.secondaryColorArgb == preset.secondaryArgb
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyPairPreset(preset.primaryArgb, preset.secondaryArgb) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(preset.primaryArgb.toInt()),
                                                Color(preset.secondaryArgb.toInt())
                                            )
                                        )
                                    )
                            )
                        },
                        label = { Text(preset.name) },
                        modifier = Modifier.testTag("brand_color_preset_${preset.id}")
                    )
                }
            }
        }
    }

    // 2. Logo Image & Logo Placeholder Card
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Logo Image & Placeholder",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Interactive Logo Dropzone / Placeholder Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .clickable { onPickLogo() }
                    .testTag("brand_kit_logo_dropzone")
            ) {
                val strokeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = strokeColor,
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!profile.logoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = profile.logoUri,
                            contentDescription = "Uploaded brand logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Logo Selected",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap to replace image from Photo Picker",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color(profile.primaryColorArgb.toInt()))
                                .border(2.dp, Color(profile.secondaryColorArgb.toInt()), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.logoPlaceholderIcon == BrandLogoPlaceholderIcon.MONOGRAM) {
                                Text(
                                    text = profile.resolvedPlaceholderMonogram(),
                                    color = Color(profile.secondaryColorArgb.toInt()),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            } else {
                                Text(
                                    text = profile.logoPlaceholderIcon.symbol,
                                    fontSize = 24.sp
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Logo Placeholder Active",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap to upload a PNG/JPG logo, or customize the placeholder below",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onPickLogo,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("brand_kit_pick_logo_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (profile.logoUri.isNullOrBlank()) "Upload Logo" else "Change Logo")
                }

                if (!profile.logoUri.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onRemoveLogo,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("brand_kit_remove_logo_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove logo", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Show Logo Placeholder on Posters",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Renders your emblem/monogram when no logo image is uploaded",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = profile.useLogoPlaceholderWhenEmpty,
                    onCheckedChange = onUseLogoPlaceholderChange,
                    modifier = Modifier.testTag("brand_kit_logo_placeholder_switch")
                )
            }

            OutlinedTextField(
                value = profile.logoPlaceholderLabel,
                onValueChange = onPlaceholderLabelChange,
                label = { Text("Placeholder Monogram / Text (e.g. SG, LOGO)") },
                placeholder = { Text(profile.resolvedPlaceholderMonogram()) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brand_kit_placeholder_label_input")
            )

            Text(
                text = "Placeholder Emblem Style",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrandLogoPlaceholderIcon.entries.forEach { icon ->
                    FilterChip(
                        selected = profile.logoPlaceholderIcon == icon,
                        onClick = { onPlaceholderIconSelect(icon) },
                        label = {
                            Text(
                                if (icon == BrandLogoPlaceholderIcon.MONOGRAM) icon.label
                                else "${icon.symbol} ${icon.label}"
                            )
                        },
                        modifier = Modifier.testTag("logo_placeholder_icon_${icon.id}")
                    )
                }
            }
        }
    }

    // 3. Brand Details & Typography Card
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Brand Identity & Font",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedTextField(
                value = profile.brandName,
                onValueChange = onBrandNameChange,
                label = { Text("Brand / Shop / Creator Name") },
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
                    value = profile.phone,
                    onValueChange = onPhoneChange,
                    label = { Text("Phone / WhatsApp") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_kit_phone_input")
                )
                OutlinedTextField(
                    value = profile.addressOrTagline,
                    onValueChange = onAddressChange,
                    label = { Text("Tagline / Address") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_kit_address_input")
                )
            }

            Text(
                text = "Shop / Business Category (व्यापार श्रेणी)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShopBusinessType.entries.forEach { type ->
                    FilterChip(
                        selected = profile.businessType == type,
                        onClick = { onBusinessTypeSelect(type) },
                        label = { Text("${type.emoji} ${type.label}") },
                        modifier = Modifier.testTag("brand_kit_business_${type.id}")
                    )
                }
            }

            Text(
                text = "Preferred Font Style",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterFontStyle.entries.forEach { style ->
                    FilterChip(
                        selected = profile.preferredFontStyle == style,
                        onClick = { onPreferredFontSelect(style) },
                        label = { Text(style.label) },
                        modifier = Modifier.testTag("brand_kit_font_${style.id}")
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorPickerSection(
    title: String,
    selectedArgb: Long,
    hexText: String,
    swatches: List<BrandSwatchColor>,
    hexFieldTestTag: String,
    swatchTagPrefix: String,
    onSwatchSelect: (Long) -> Unit,
    onHexChange: (String) -> Unit
) {
    val isHexValid = BrandColorPresets.parseHexColorOrNull(hexText) != null

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            swatches.forEach { swatch ->
                val selected = selectedArgb == swatch.argb
                val color = Color(swatch.argb.toInt())
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("${swatchTagPrefix}_${swatch.id}")
                        .clickable { onSwatchSelect(swatch.argb) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = swatch.name,
                                tint = if (color.luminance() > 0.55f) Color(0xFF1F1412) else Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = swatch.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp
                    )
                }
            }
        }

        OutlinedTextField(
            value = hexText,
            onValueChange = onHexChange,
            label = { Text("Custom Hex Color (#RRGGBB)") },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(selectedArgb.toInt()))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
            },
            isError = hexText.isNotBlank() && !isHexValid,
            supportingText = if (hexText.isNotBlank() && !isHexValid) {
                { Text("Enter valid 6-digit hex, e.g. #8E1C1A") }
            } else null,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(hexFieldTestTag)
        )
    }
}
