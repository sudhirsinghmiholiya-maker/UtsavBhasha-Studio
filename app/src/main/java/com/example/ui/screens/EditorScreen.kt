package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ai.AiScenario
import com.example.ai.AiTone
import com.example.ai.GeneratedPosterBundle
import com.example.export.PosterBitmapRenderer.ShareTarget
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import com.example.ui.AiUiState
import com.example.ui.components.AiGeneratorPanel
import com.example.ui.components.AiSettingsDialog
import com.example.ui.components.PosterPreviewCanvas
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.WhatsAppGreen

@Composable
fun EditorScreen(
    draft: PosterDraft,
    language: StudioLanguage,
    isProUnlocked: Boolean,
    aiTopic: String,
    aiTone: AiTone,
    aiScenario: AiScenario?,
    generatedBundle: GeneratedPosterBundle?,
    appliedToPoster: Boolean,
    aiUiState: AiUiState,
    showAiSettingsDialog: Boolean,
    customApiKey: String,
    preferredModel: String,
    useFirebaseCloudAi: Boolean,
    isExporting: Boolean,
    onUpdateTitle: (String) -> Unit,
    onUpdateMessage: (String) -> Unit,
    onUpdateBadge: (String) -> Unit,
    onUpdateOwnerName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateAddress: (String) -> Unit,
    onUpdatePhotoUri: (String?) -> Unit,
    onUpdatePhotoCropMode: (PhotoCropMode) -> Unit,
    onUpdatePhotoShapeMode: (PhotoShapeMode) -> Unit,
    onUpdateTheme: (String) -> Unit,
    onUpdateFontStyle: (PosterFontStyle) -> Unit,
    onUpdateBackdropStyle: (PosterBackdropStyle) -> Unit,
    onUpdateAspectRatio: (PosterAspectRatio) -> Unit,
    onToggleWatermark: (Boolean) -> Unit,
    onUpdateAiTopic: (String) -> Unit,
    onSelectAiScenario: (AiScenario) -> Unit,
    onSelectAiTone: (AiTone) -> Unit,
    onGenerateAiBundle: () -> Unit,
    onMoreAiIdeas: () -> Unit,
    onUseAiBundleOnPoster: () -> Unit,
    onCaptionCopied: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSaveAiSettings: (apiKey: String, modelName: String, useFirebaseCloudAi: Boolean) -> Unit,
    onDismissAiSettings: () -> Unit,
    onSaveShopBranding: () -> Unit,
    onDownloadPng: () -> Unit,
    onShareToTarget: (ShareTarget) -> Unit,
    onOpenProUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Safe if picker returns temporary read grant
            }
            onUpdatePhotoUri(uri.toString())
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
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
                        .weight(0.46f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CanvasPreviewAndExportSection(
                        draft = draft,
                        language = language,
                        isProUnlocked = isProUnlocked,
                        isExporting = isExporting,
                        onToggleWatermark = onToggleWatermark,
                        onDownloadPng = onDownloadPng,
                        onShareToTarget = onShareToTarget,
                        onOpenProUnlock = onOpenProUnlock
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EditorControlsSection(
                        draft = draft,
                        language = language,
                        aiTopic = aiTopic,
                        aiTone = aiTone,
                        aiScenario = aiScenario,
                        generatedBundle = generatedBundle,
                        appliedToPoster = appliedToPoster,
                        aiUiState = aiUiState,
                        hasCustomApiKey = customApiKey.isNotBlank(),
                        useFirebaseCloudAi = useFirebaseCloudAi,
                        onUpdateTitle = onUpdateTitle,
                        onUpdateMessage = onUpdateMessage,
                        onUpdateBadge = onUpdateBadge,
                        onUpdateOwnerName = onUpdateOwnerName,
                        onUpdatePhone = onUpdatePhone,
                        onUpdateAddress = onUpdateAddress,
                        onPickPhoto = launchPhotoPicker,
                        onRemovePhoto = { onUpdatePhotoUri(null) },
                        onUpdatePhotoCropMode = onUpdatePhotoCropMode,
                        onUpdatePhotoShapeMode = onUpdatePhotoShapeMode,
                        onUpdateTheme = onUpdateTheme,
                        onUpdateFontStyle = onUpdateFontStyle,
                        onUpdateBackdropStyle = onUpdateBackdropStyle,
                        onUpdateAspectRatio = onUpdateAspectRatio,
                        onUpdateAiTopic = onUpdateAiTopic,
                        onSelectAiScenario = onSelectAiScenario,
                        onSelectAiTone = onSelectAiTone,
                        onGenerateAiBundle = onGenerateAiBundle,
                        onMoreAiIdeas = onMoreAiIdeas,
                        onUseAiBundleOnPoster = onUseAiBundleOnPoster,
                        onCaptionCopied = onCaptionCopied,
                        onOpenAiSettings = onOpenAiSettings,
                        onSaveShopBranding = onSaveShopBranding
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CanvasPreviewAndExportSection(
                    draft = draft,
                    language = language,
                    isProUnlocked = isProUnlocked,
                    isExporting = isExporting,
                    onToggleWatermark = onToggleWatermark,
                    onDownloadPng = onDownloadPng,
                    onShareToTarget = onShareToTarget,
                    onOpenProUnlock = onOpenProUnlock
                )

                EditorControlsSection(
                    draft = draft,
                    language = language,
                    aiTopic = aiTopic,
                    aiTone = aiTone,
                    aiScenario = aiScenario,
                    generatedBundle = generatedBundle,
                    appliedToPoster = appliedToPoster,
                    aiUiState = aiUiState,
                    hasCustomApiKey = customApiKey.isNotBlank(),
                    useFirebaseCloudAi = useFirebaseCloudAi,
                    onUpdateTitle = onUpdateTitle,
                    onUpdateMessage = onUpdateMessage,
                    onUpdateBadge = onUpdateBadge,
                    onUpdateOwnerName = onUpdateOwnerName,
                    onUpdatePhone = onUpdatePhone,
                    onUpdateAddress = onUpdateAddress,
                    onPickPhoto = launchPhotoPicker,
                    onRemovePhoto = { onUpdatePhotoUri(null) },
                    onUpdatePhotoCropMode = onUpdatePhotoCropMode,
                    onUpdatePhotoShapeMode = onUpdatePhotoShapeMode,
                    onUpdateTheme = onUpdateTheme,
                    onUpdateFontStyle = onUpdateFontStyle,
                    onUpdateBackdropStyle = onUpdateBackdropStyle,
                    onUpdateAspectRatio = onUpdateAspectRatio,
                    onUpdateAiTopic = onUpdateAiTopic,
                    onSelectAiScenario = onSelectAiScenario,
                    onSelectAiTone = onSelectAiTone,
                    onGenerateAiBundle = onGenerateAiBundle,
                    onMoreAiIdeas = onMoreAiIdeas,
                    onUseAiBundleOnPoster = onUseAiBundleOnPoster,
                    onCaptionCopied = onCaptionCopied,
                    onOpenAiSettings = onOpenAiSettings,
                    onSaveShopBranding = onSaveShopBranding
                )
            }
        }
    }

    if (showAiSettingsDialog) {
        AiSettingsDialog(
            initialApiKey = customApiKey,
            initialModelName = preferredModel,
            initialUseFirebaseCloudAi = useFirebaseCloudAi,
            onSave = onSaveAiSettings,
            onDismiss = onDismissAiSettings
        )
    }
}

@Composable
private fun CanvasPreviewAndExportSection(
    draft: PosterDraft,
    language: StudioLanguage,
    isProUnlocked: Boolean,
    isExporting: Boolean,
    onToggleWatermark: (Boolean) -> Unit,
    onDownloadPng: () -> Unit,
    onShareToTarget: (ShareTarget) -> Unit,
    onOpenProUnlock: () -> Unit
) {
    val strings = language.uiStrings()

    PosterPreviewCanvas(
        draft = draft,
        language = language,
        modifier = Modifier.testTag("poster_canvas_preview")
    )

    // Watermark + Export + Direct Share card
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.watermarkLabel,
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isProUnlocked) {
                            strings.proUnlockedBadge
                        } else {
                            "${strings.watermarkFreeBadge} • ₹199"
                        },
                        fontFamily = language.fontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isProUnlocked) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
                Switch(
                    checked = draft.showWatermark,
                    onCheckedChange = onToggleWatermark,
                    modifier = Modifier.testTag("watermark_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadPng,
                    enabled = !isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("download_png_button")
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.downloadPng,
                        fontFamily = language.fontFamily,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { onShareToTarget(ShareTarget.SYSTEM_CHOOSER) },
                    enabled = !isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_chooser_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share Poster",
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onShareToTarget(ShareTarget.WHATSAPP) },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_whatsapp_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = strings.shareWhatsapp,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp",
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { onShareToTarget(ShareTarget.INSTAGRAM) },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InstagramMagenta,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_instagram_button")
                ) {
                    Icon(
                        Icons.Default.PhotoCamera,
                        contentDescription = "Share to Instagram",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Instagram",
                        maxLines = 1
                    )
                }
            }

            if (!isProUnlocked) {
                TextButton(
                    onClick = onOpenProUnlock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unlock_pro_prompt_button")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.unlockPro,
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditorControlsSection(
    draft: PosterDraft,
    language: StudioLanguage,
    aiTopic: String,
    aiTone: AiTone,
    aiScenario: AiScenario?,
    generatedBundle: GeneratedPosterBundle?,
    appliedToPoster: Boolean,
    aiUiState: AiUiState,
    hasCustomApiKey: Boolean,
    useFirebaseCloudAi: Boolean,
    onUpdateTitle: (String) -> Unit,
    onUpdateMessage: (String) -> Unit,
    onUpdateBadge: (String) -> Unit,
    onUpdateOwnerName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateAddress: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onUpdatePhotoCropMode: (PhotoCropMode) -> Unit,
    onUpdatePhotoShapeMode: (PhotoShapeMode) -> Unit,
    onUpdateTheme: (String) -> Unit,
    onUpdateFontStyle: (PosterFontStyle) -> Unit,
    onUpdateBackdropStyle: (PosterBackdropStyle) -> Unit,
    onUpdateAspectRatio: (PosterAspectRatio) -> Unit,
    onUpdateAiTopic: (String) -> Unit,
    onSelectAiScenario: (AiScenario) -> Unit,
    onSelectAiTone: (AiTone) -> Unit,
    onGenerateAiBundle: () -> Unit,
    onMoreAiIdeas: () -> Unit,
    onUseAiBundleOnPoster: () -> Unit,
    onCaptionCopied: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSaveShopBranding: () -> Unit
) {
    val strings = language.uiStrings()

    // 1. AI Poster & Caption Generator Module
    AiGeneratorPanel(
        language = language,
        aiTopic = aiTopic,
        aiTone = aiTone,
        aiScenario = aiScenario,
        generatedBundle = generatedBundle,
        appliedToPoster = appliedToPoster,
        aiUiState = aiUiState,
        hasCustomApiKey = hasCustomApiKey,
        useFirebaseCloudAi = useFirebaseCloudAi,
        onUpdateTopic = onUpdateAiTopic,
        onSelectScenario = onSelectAiScenario,
        onSelectTone = onSelectAiTone,
        onGenerate = onGenerateAiBundle,
        onMoreIdeas = onMoreAiIdeas,
        onUseOnPoster = onUseAiBundleOnPoster,
        onCaptionCopied = onCaptionCopied,
        onOpenAiSettings = onOpenAiSettings
    )

    // 2. Text & Shop Branding Fields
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
            Text(
                text = strings.editorHeader,
                fontFamily = language.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = draft.badge,
                onValueChange = onUpdateBadge,
                label = { Text("Top Badge / Tag", fontFamily = language.fontFamily) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_badge_input")
            )

            OutlinedTextField(
                value = draft.title,
                onValueChange = onUpdateTitle,
                label = { Text(strings.fieldTitle, fontFamily = language.fontFamily) },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )

            OutlinedTextField(
                value = draft.message,
                onValueChange = onUpdateMessage,
                label = { Text(strings.fieldMessage, fontFamily = language.fontFamily) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_message_input")
            )

            OutlinedTextField(
                value = draft.ownerOrShopName,
                onValueChange = onUpdateOwnerName,
                label = { Text(strings.fieldName, fontFamily = language.fontFamily) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.phone,
                    onValueChange = onUpdatePhone,
                    label = { Text(strings.fieldPhone, fontFamily = language.fontFamily) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_phone_input")
                )
                OutlinedTextField(
                    value = draft.addressOrTagline,
                    onValueChange = onUpdateAddress,
                    label = { Text(strings.fieldAddress, fontFamily = language.fontFamily) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_address_input")
                )
            }

            OutlinedButton(
                onClick = onSaveShopBranding,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_branding_button")
            ) {
                Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.saveBranding,
                    fontFamily = language.fontFamily
                )
            }
        }
    }

    // 3. Photo / Shop Logo Picker Card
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
            Text(
                text = strings.addPhotoLogo,
                fontFamily = language.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (draft.photoUri.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pick_photo_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = strings.addPhotoLogo, fontFamily = language.fontFamily)
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = draft.photoUri,
                        contentDescription = "Selected logo preview",
                        contentScale = if (draft.photoCropMode == PhotoCropMode.FIT_INSIDE) {
                            ContentScale.Fit
                        } else {
                            ContentScale.Crop
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(
                                if (draft.photoShapeMode == PhotoShapeMode.CIRCLE) CircleShape
                                else RoundedCornerShape(12.dp)
                            )
                            .background(Color.White)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onPickPhoto,
                                modifier = Modifier.testTag("change_photo_button")
                            ) {
                                Text(strings.changePhoto, fontFamily = language.fontFamily)
                            }
                            OutlinedButton(
                                onClick = onRemovePhoto,
                                modifier = Modifier.testTag("remove_photo_button")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = strings.removePhoto, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PhotoCropMode.entries.forEach { mode ->
                        FilterChip(
                            selected = draft.photoCropMode == mode,
                            onClick = { onUpdatePhotoCropMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                    PhotoShapeMode.entries.forEach { shape ->
                        FilterChip(
                            selected = draft.photoShapeMode == shape,
                            onClick = { onUpdatePhotoShapeMode(shape) },
                            label = { Text(shape.label) }
                        )
                    }
                }
            }
        }
    }

    // 4. Theme, Font Style, Backdrop & Aspect Ratio Card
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
                text = strings.styleSection,
                fontFamily = language.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Color Theme Swatches
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PosterThemes.all.forEach { theme ->
                    val selected = theme.id == draft.themeId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("theme_swatch_${theme.id}")
                            .clickable { onUpdateTheme(theme.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(theme.gradientStart, theme.gradientEnd)
                                    )
                                )
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else theme.accentColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = theme.name,
                                    tint = if (theme.isLightBackground) Color(0xFF450A0A) else Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = theme.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Font style toggle
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterFontStyle.entries.forEach { style ->
                    FilterChip(
                        selected = draft.fontStyle == style,
                        onClick = { onUpdateFontStyle(style) },
                        label = { Text(style.label) },
                        modifier = Modifier.testTag("font_style_${style.id}")
                    )
                }
            }

            // Backdrop style
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterBackdropStyle.entries.forEach { backdrop ->
                    FilterChip(
                        selected = draft.backdropStyle == backdrop,
                        onClick = { onUpdateBackdropStyle(backdrop) },
                        label = { Text(backdrop.label) },
                        modifier = Modifier.testTag("backdrop_${backdrop.id}")
                    )
                }
            }

            // Aspect ratio (1080x1080 or 1080x1350)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterAspectRatio.entries.forEach { ratio ->
                    FilterChip(
                        selected = draft.aspectRatio == ratio,
                        onClick = { onUpdateAspectRatio(ratio) },
                        label = { Text(ratio.label) },
                        modifier = Modifier.testTag("ratio_${ratio.id}")
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
}
