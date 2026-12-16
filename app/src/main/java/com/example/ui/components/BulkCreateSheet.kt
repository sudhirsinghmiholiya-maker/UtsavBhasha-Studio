package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ai.AiScenario
import com.example.ai.IndianQuickPresets
import com.example.data.UpcomingFestivalCalendar
import com.example.export.PosterBitmapRenderer
import com.example.model.BrandKitProfile
import com.example.model.ExportImageFormat
import com.example.model.PosterAspectRatio
import com.example.model.PosterDraft
import com.example.model.StudioLanguage

data class BulkPosterItem(
    val id: String,
    val label: String,
    val emoji: String,
    val draft: PosterDraft
)

fun buildBulkPosterItems(
    presetIds: List<String>,
    language: StudioLanguage,
    brandKit: BrandKitProfile,
    applyBrandKit: Boolean,
    aspectRatio: PosterAspectRatio,
    showWatermark: Boolean,
    savedName: String,
    savedPhone: String,
    savedAddress: String,
    savedLogoUri: String?
): List<BulkPosterItem> {
    val presetLookup = IndianQuickPresets.allPresets.associateBy { it.id }
    val resolvedName = brandKit.brandName.ifBlank { savedName }.ifBlank { "UtsavBhasha Studio" }
    val resolvedPhone = brandKit.phone.ifBlank { savedPhone }
    val resolvedAddress = brandKit.addressOrTagline.ifBlank { savedAddress }
    val resolvedLogoUri = brandKit.logoUri ?: savedLogoUri
    val showPlaceholder = applyBrandKit && resolvedLogoUri.isNullOrBlank() && brandKit.useLogoPlaceholderWhenEmpty

    return presetIds.distinct().take(10).mapNotNull { id ->
        val preset = presetLookup[id] ?: return@mapNotNull null
        val copy = preset.copyFor(language)
        val baseDraft = PosterDraft(
            templateId = preset.id,
            category = preset.scenario.defaultCategory,
            badge = copy.badge,
            title = copy.headline,
            message = copy.message,
            ownerOrShopName = resolvedName,
            phone = resolvedPhone,
            addressOrTagline = resolvedAddress,
            photoUri = resolvedLogoUri,
            themeId = preset.themeId,
            fontStyle = if (applyBrandKit) brandKit.preferredFontStyle else com.example.model.PosterFontStyle.CLASSIC,
            backdropStyle = preset.backdropStyle,
            aspectRatio = aspectRatio,
            showWatermark = showWatermark,
            customPrimaryColorArgb = if (applyBrandKit) brandKit.primaryColorArgb else null,
            customSecondaryColorArgb = if (applyBrandKit) brandKit.secondaryColorArgb else null,
            isBrandKitApplied = applyBrandKit,
            logoPlaceholderLabel = if (showPlaceholder) brandKit.resolvedPlaceholderMonogram() else null,
            logoPlaceholderIcon = if (showPlaceholder) brandKit.logoPlaceholderIcon else null
        )
        BulkPosterItem(
            id = preset.id,
            label = copy.chipLabel,
            emoji = preset.emoji,
            draft = baseDraft
        )
    }
}

private enum class BulkFilterTab(val label: String) {
    ALL("All"),
    FESTIVALS("Festivals (27)"),
    SHOP("Shop Offers"),
    MOTIVATION("Motivation"),
    INVITE("Invites")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BulkCreateDialog(
    language: StudioLanguage,
    brandKit: BrandKitProfile,
    savedShopName: String,
    savedPhone: String,
    savedAddress: String,
    savedLogoUri: String?,
    isProUnlocked: Boolean,
    hasBulkCreateAccess: Boolean = isProUnlocked,
    isBulkExporting: Boolean,
    initialPresetIds: List<String>? = null,
    onExportSingle: (PosterDraft, ExportImageFormat) -> Unit,
    onExportAll: (List<BulkPosterItem>, ExportImageFormat) -> Unit,
    onShareSingle: (PosterDraft, PosterBitmapRenderer.ShareTarget) -> Unit,
    onEditInStudio: (PosterDraft) -> Unit,
    onOpenBrandKit: () -> Unit,
    onOpenProUnlock: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultIds = remember(initialPresetIds) {
        initialPresetIds?.takeIf { it.isNotEmpty() }?.take(10)
            ?: listOf("diwali", "holi", "ganesh_chaturthi", "navratri", "makar_sankranti")
    }
    val selectedIds = remember(defaultIds) {
        mutableStateListOf<String>().apply { addAll(defaultIds) }
    }
    var activeFilter by remember { mutableStateOf(BulkFilterTab.ALL) }
    var applyBrandKit by remember { mutableStateOf(true) }
    var selectedRatio by remember { mutableStateOf(PosterAspectRatio.SQUARE) }
    var selectedFormat by remember { mutableStateOf(ExportImageFormat.PNG) }
    var showPreviewGallery by remember { mutableStateOf(false) }

    val filteredPresets = remember(activeFilter) {
        when (activeFilter) {
            BulkFilterTab.ALL -> IndianQuickPresets.allPresets
            BulkFilterTab.FESTIVALS -> IndianQuickPresets.presetsFor(AiScenario.FESTIVAL_WISH)
            BulkFilterTab.SHOP -> IndianQuickPresets.presetsFor(AiScenario.SHOP_OFFER)
            BulkFilterTab.MOTIVATION -> IndianQuickPresets.presetsFor(AiScenario.DAILY_MOTIVATION)
            BulkFilterTab.INVITE -> IndianQuickPresets.presetsFor(AiScenario.EVENT_INVITE)
        }
    }

    val generatedItems = remember(
        selectedIds.toList(),
        language,
        brandKit,
        applyBrandKit,
        selectedRatio,
        isProUnlocked,
        savedShopName,
        savedPhone,
        savedAddress,
        savedLogoUri
    ) {
        buildBulkPosterItems(
            presetIds = selectedIds.toList(),
            language = language,
            brandKit = brandKit,
            applyBrandKit = applyBrandKit,
            aspectRatio = selectedRatio,
            showWatermark = !isProUnlocked,
            savedName = savedShopName,
            savedPhone = savedPhone,
            savedAddress = savedAddress,
            savedLogoUri = savedLogoUri
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (showPreviewGallery) {
                                    showPreviewGallery = false
                                } else {
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.testTag("bulk_create_back_button")
                        ) {
                            Icon(
                                imageVector = if (showPreviewGallery) {
                                    Icons.AutoMirrored.Filled.ArrowBack
                                } else {
                                    Icons.Default.Close
                                },
                                contentDescription = if (showPreviewGallery) "Back to selection" else "Close Bulk Create"
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (showPreviewGallery) {
                                    "Ready Gallery (${generatedItems.size} Posters)"
                                } else {
                                    "Bulk Create (एक साथ कई पोस्टर)"
                                },
                                fontFamily = language.fontFamily,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${language.nativeName} • Select 3–10 occasions with Brand Kit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (!showPreviewGallery) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        // 1. Brand Kit Card
                        item {
                            BulkBrandKitSummaryCard(
                                brandKit = brandKit,
                                savedShopName = savedShopName,
                                savedPhone = savedPhone,
                                savedAddress = savedAddress,
                                savedLogoUri = savedLogoUri,
                                applyBrandKit = applyBrandKit,
                                onToggleApplyBrandKit = { applyBrandKit = it },
                                onOpenBrandKit = {
                                    onDismiss()
                                    onOpenBrandKit()
                                }
                            )
                        }

                        // 2. Output Ratio & Format Bar
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Batch Canvas & Format",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(
                                            listOf(
                                                PosterAspectRatio.SQUARE,
                                                PosterAspectRatio.PORTRAIT,
                                                PosterAspectRatio.STORY,
                                                PosterAspectRatio.BANNER
                                            )
                                        ) { ratio ->
                                            FilterChip(
                                                selected = selectedRatio == ratio,
                                                onClick = { selectedRatio = ratio },
                                                label = { Text(ratio.label) }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ExportImageFormat.entries.forEach { fmt ->
                                            FilterChip(
                                                selected = selectedFormat == fmt,
                                                onClick = { selectedFormat = fmt },
                                                label = { Text(fmt.label) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Occasion Selection Controls + Quick Pickers
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pick 3–10 Occasions (${selectedIds.size}/10)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedIds.size in 3..10) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        },
                                        modifier = Modifier.testTag("bulk_selected_counter")
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                selectedIds.clear()
                                                selectedIds.addAll(
                                                    IndianQuickPresets.allPresets.take(3).map { it.id }
                                                )
                                            },
                                            modifier = Modifier.testTag("bulk_pick_3")
                                        ) {
                                            Text("Pick 3")
                                        }
                                        TextButton(
                                            onClick = {
                                                selectedIds.clear()
                                                selectedIds.addAll(
                                                    IndianQuickPresets.allPresets.take(5).map { it.id }
                                                )
                                            },
                                            modifier = Modifier.testTag("bulk_pick_5")
                                        ) {
                                            Text("Pick 5")
                                        }
                                        TextButton(
                                            onClick = { selectedIds.clear() },
                                            modifier = Modifier.testTag("bulk_clear_selection")
                                        ) {
                                            Text("Clear")
                                        }
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedIds.clear()
                                            selectedIds.addAll(
                                                UpcomingFestivalCalendar.buildWeeklyAutoPackIds(brandKit.businessType)
                                            )
                                            onShowMessage("🗓️ इस हफ्ते के 5 पोस्टर Auto-Pack चुने गए!")
                                        }
                                        .testTag("bulk_weekly_autopack")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🗓️ 1-Tap \"इस हफ्ते के 5 पोस्टर\" Auto-Pack",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                text = "सुविचार + सफलता + सीज़न त्योहार + आपकी दुकान के 2 ऑफ़र",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "Select 5",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(BulkFilterTab.entries) { tab ->
                                        FilterChip(
                                            selected = activeFilter == tab,
                                            onClick = { activeFilter = tab },
                                            label = { Text(tab.label) }
                                        )
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filteredPresets.forEach { preset ->
                                        val isSelected = preset.id in selectedIds
                                        val copy = preset.copyFor(language)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                if (isSelected) {
                                                    selectedIds.remove(preset.id)
                                                } else if (selectedIds.size >= 10) {
                                                    onShowMessage("Maximum 10 occasions allowed per Bulk Create batch.")
                                                } else {
                                                    selectedIds.add(preset.id)
                                                }
                                            },
                                            leadingIcon = {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = "${preset.emoji} ${copy.chipLabel}",
                                                    fontFamily = language.fontFamily
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier.testTag("bulk_preset_chip_${preset.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Generate CTA
                    Surface(
                        tonalElevation = 3.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (selectedIds.size < 3) {
                                Text(
                                    text = "Please select at least ${3 - selectedIds.size} more occasion(s) (minimum 3, maximum 10).",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (!hasBulkCreateAccess) {
                                Text(
                                    text = "एक साथ 3–10 पोस्टर बनाना Pro Ultimate (₹199/₹407) व ₹99 5-Day Trial में शामिल है।",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = {
                                    if (hasBulkCreateAccess) {
                                        showPreviewGallery = true
                                    } else {
                                        onDismiss()
                                        onOpenProUnlock()
                                    }
                                },
                                enabled = selectedIds.size in 3..10,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("bulk_generate_posters_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (hasBulkCreateAccess) {
                                        "Generate ${selectedIds.size} Branded Posters"
                                    } else {
                                        "Pro / 5-Day Trial से ${selectedIds.size} पोस्टर अनलॉक करें"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                // Ready-to-Download / Share Gallery
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${generatedItems.size} posters ready (${selectedFormat.label})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (applyBrandKit) {
                                        "Brand Kit applied: ${brandKit.brandName.ifBlank { savedShopName.ifBlank { "Studio Signature" } }}"
                                    } else {
                                        "Original festival themes applied"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onExportAll(generatedItems, selectedFormat) },
                                enabled = !isBulkExporting && generatedItems.isNotEmpty(),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("bulk_download_all_button")
                            ) {
                                if (isBulkExporting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download All")
                            }
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("bulk_gallery_list")
                    ) {
                        items(generatedItems, key = { it.id }) { item ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bulk_poster_card_${item.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.emoji} ${item.label}",
                                            fontFamily = language.fontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = item.draft.resolvedDimensionsLabel(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    PosterPreviewCanvas(
                                        draft = item.draft,
                                        language = language
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onExportSingle(item.draft, selectedFormat) },
                                            enabled = !isBulkExporting,
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("bulk_save_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Save", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = {
                                                onShareSingle(
                                                    item.draft,
                                                    PosterBitmapRenderer.ShareTarget.WHATSAPP
                                                )
                                            },
                                            enabled = !isBulkExporting,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF16A34A),
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("bulk_whatsapp_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Share,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("WhatsApp", fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onShareSingle(
                                                    item.draft,
                                                    PosterBitmapRenderer.ShareTarget.SYSTEM_CHOOSER
                                                )
                                            },
                                            enabled = !isBulkExporting,
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier
                                                .height(44.dp)
                                                .testTag("bulk_share_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Collections,
                                                contentDescription = "Share poster",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onEditInStudio(item.draft) },
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            modifier = Modifier
                                                .height(44.dp)
                                                .testTag("bulk_edit_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit in Studio",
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
        }
    }
}

@Composable
private fun BulkBrandKitSummaryCard(
    brandKit: BrandKitProfile,
    savedShopName: String,
    savedPhone: String,
    savedAddress: String,
    savedLogoUri: String?,
    applyBrandKit: Boolean,
    onToggleApplyBrandKit: (Boolean) -> Unit,
    onOpenBrandKit: () -> Unit
) {
    val primary = Color(brandKit.primaryColorArgb.toInt())
    val secondary = Color(brandKit.secondaryColorArgb.toInt())
    val displayName = brandKit.brandName.ifBlank { savedShopName }.ifBlank { "Your Shop / Brand" }
    val displayPhone = brandKit.phone.ifBlank { savedPhone }
    val displayTagline = brandKit.addressOrTagline.ifBlank { savedAddress }
    val logoUri = brandKit.logoUri ?: savedLogoUri

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!logoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = logoUri,
                        contentDescription = "Brand logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, secondary, CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(primary, secondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = brandKit.resolvedPlaceholderMonogram(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apply Saved Brand Kit",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val subtitle = buildList {
                        add(displayName)
                        if (displayPhone.isNotBlank()) add(displayPhone)
                        if (displayTagline.isNotBlank()) add(displayTagline)
                    }.joinToString(" • ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Switch(
                    checked = applyBrandKit,
                    onCheckedChange = onToggleApplyBrandKit,
                    modifier = Modifier.testTag("bulk_brand_kit_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(primary)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(secondary)
                    )
                    Text(
                        text = brandKit.preferredFontStyle.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Edit Brand Kit",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onOpenBrandKit() }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                )
            }
        }
    }
}
