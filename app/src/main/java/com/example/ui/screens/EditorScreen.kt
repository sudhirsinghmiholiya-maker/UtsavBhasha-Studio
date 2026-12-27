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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ai.AiScenario
import com.example.ai.AiTone
import com.example.ai.GeneratedPosterBundle
import com.example.ai.IndianQuickPreset
import com.example.export.PosterBitmapRenderer.ShareTarget
import com.example.export.QrCodeGenerator
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.CallToActionPresets
import com.example.model.ExportImageFormat
import com.example.model.MoodPreset
import com.example.model.OfferStampPresets
import com.example.model.ParticleDensity
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAnimationStyle
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTextScale
import com.example.model.PosterThemes
import com.example.model.ProductOfferItem
import com.example.model.ProductRateCardPreset
import com.example.model.ReelMusicTrack
import com.example.model.StudioLanguage
import com.example.model.VoiceOverMode
import com.example.model.uiStrings
import com.example.ui.AiUiState
import com.example.ui.components.AiGeneratorPanel
import com.example.ui.components.AiSettingsDialog
import com.example.ui.components.DigitalUpiQrDialog
import com.example.ui.components.FestivalEffectsAndAnimationCard
import com.example.ui.components.MultiProductOfferCard
import com.example.ui.components.PosterPreviewCanvas
import com.example.ui.components.ExportVideoCompleteDialog
import com.example.ui.components.ExportVideoDestinationDialog
import com.example.ui.components.QrSetupMode
import com.example.ui.components.ReelMusicAndVoiceOverCard
import com.example.ui.theme.InstagramMagenta
import com.example.ui.theme.WhatsAppGreen

@Composable
fun EditorScreen(
    draft: PosterDraft,
    language: StudioLanguage,
    isProUnlocked: Boolean,
    hasCustomUltraHdAccess: Boolean = isProUnlocked,
    brandKit: BrandKitProfile,
    selectedExportFormat: ExportImageFormat,
    aiTopic: String,
    aiTone: AiTone,
    aiScenario: AiScenario?,
    selectedQuickPresetId: String?,
    generatedBundle: GeneratedPosterBundle?,
    appliedToPoster: Boolean,
    aiUiState: AiUiState,
    showAiSettingsDialog: Boolean,
    customApiKey: String,
    preferredModel: String,
    useFirebaseCloudAi: Boolean,
    aiGeneratorEnabled: Boolean = true,
    isRemovingBackground: Boolean = false,
    isExporting: Boolean,
    isExportingVideo: Boolean = false,
    onUpdateTitle: (String) -> Unit,
    onUpdateMessage: (String) -> Unit,
    onUpdateBadge: (String) -> Unit,
    onUpdateOfferStamp: (String) -> Unit,
    onUpdateCtaBanner: (String) -> Unit,
    onUpdateOwnerName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateAddress: (String) -> Unit,
    onUpdateRecipientCustomerName: (String) -> Unit = {},
    onUpdatePriceOffer: (strike: String, offer: String, discount: String) -> Unit = { _, _, _ -> },
    onUpsertProductItem: (index: Int, item: ProductOfferItem) -> Unit = { _, _ -> },
    onAddBlankProductItem: () -> Unit = {},
    onRemoveProductItem: (index: Int) -> Unit = {},
    onClearProductItems: () -> Unit = {},
    onApplyProductRateCardPreset: (ProductRateCardPreset) -> Unit = {},
    onOpenDigitalVisitingCard: () -> Unit = {},
    onOpenCustomVisitingCard: (qrUrl: String, qrLabel: String, shopName: String, phone: String, address: String) -> Unit = { _, _, _, _, _ -> },
    onMagicResizeAllPlatforms: () -> Unit = {},
    onUpdatePhotoUri: (String?) -> Unit,
    onRemovePhotoBackground: () -> Unit = {},
    onRestoreOriginalPhotoBg: () -> Unit = {},
    onPhotoTransform: (Float, Float, Float) -> Unit = { _, _, _ -> },
    onResetCanvasTransforms: () -> Unit = {},
    onUpdatePhotoCropMode: (PhotoCropMode) -> Unit,
    onUpdatePhotoShapeMode: (PhotoShapeMode) -> Unit,
    onUpdateQrSticker: (String, String) -> Unit = { _, _ -> },
    onQrTransform: (Float, Float, Float) -> Unit = { _, _, _ -> },
    onUpdateAnimationStyle: (PosterAnimationStyle) -> Unit = {},
    onUpdateParticleDensity: (ParticleDensity) -> Unit = {},
    onSelectMusicTrack: (ReelMusicTrack) -> Unit = {},
    onPickCustomMusic: (uri: String, displayName: String) -> Unit = { _, _ -> },
    onUpdateMusicVolume: (Float) -> Unit = {},
    onSelectVoiceOverMode: (VoiceOverMode) -> Unit = {},
    onUpdateVoiceOverScript: (String) -> Unit = {},
    onSaveVoiceOverAudio: (uri: String, displayName: String, isMic: Boolean) -> Unit = { _, _, _ -> },
    onShowMessage: (String) -> Unit = {},
    onUpdateTheme: (String) -> Unit,
    onUpdateFontStyle: (PosterFontStyle) -> Unit,
    onUpdateTextScale: (PosterTextScale) -> Unit,
    onUpdateBackdropStyle: (PosterBackdropStyle) -> Unit,
    onUpdateAspectRatio: (PosterAspectRatio) -> Unit,
    onUpdateCustomDimensions: (Int, Int) -> Unit,
    onApplyMoodPreset: (MoodPreset) -> Unit,
    onMagicRemix: () -> Unit,
    onToggleApplyBrandKit: (Boolean) -> Unit,
    onOpenBrandKitSetup: () -> Unit,
    onSelectExportFormat: (ExportImageFormat) -> Unit,
    onSaveDraft: () -> Unit,
    onToggleWatermark: (Boolean) -> Unit,
    onUpdateAiTopic: (String) -> Unit,
    onSelectAiScenario: (AiScenario) -> Unit,
    onSelectQuickPreset: (IndianQuickPreset) -> Unit,
    onSelectAiTone: (AiTone) -> Unit,
    onGenerateAiBundle: () -> Unit,
    onMoreAiIdeas: () -> Unit,
    onUseAiBundleOnPoster: () -> Unit,
    onCaptionCopied: () -> Unit,
    onCopyPosterCaption: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSaveAiSettings: (apiKey: String, modelName: String, useFirebaseCloudAi: Boolean) -> Unit,
    onDismissAiSettings: () -> Unit,
    onSaveShopBranding: () -> Unit,
    onDownloadPoster: (ExportImageFormat) -> Unit,
    onShareToTarget: (ShareTarget) -> Unit,
    onExportAnimatedReel: () -> Unit = {},
    onShareAnimatedReel: (ShareTarget) -> Unit = {},
    lastExportVideoOutcome: com.example.export.VideoExportOutcome? = null,
    onExportAnimatedReelWithOptions: (saveToGallery: Boolean, customSafUri: android.net.Uri?, shareTarget: ShareTarget?) -> Unit = { _, _, _ -> onExportAnimatedReel() },
    onSaveVideoToSaf: (android.net.Uri) -> Unit = {},
    onDismissVideoExportOutcome: () -> Unit = {},
    onOpenProUnlock: () -> Unit,
    onOpenLanguageSheet: () -> Unit = {},
    onConvertTemplateToLanguage: () -> Unit = {},
    onOpenPrintMarketplace: () -> Unit = {},
    isPrintOperatorUnlocked: Boolean = false,
    isVerifiedAdmin: Boolean = false,
    operatorCommissionPercent: Int = com.example.model.PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT,
    aiQuotaConfig: com.example.model.AiQuotaControlConfig = com.example.model.AiQuotaControlConfig.DEFAULT,
    onWatchRewardedAdForAiBonus: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingProductSlotIndex by remember { mutableStateOf<Int?>(null) }
    var qrSetupDialogMode by remember { mutableStateOf<QrSetupMode?>(null) }

    // Pro Studio state: Freeform layers, Undo/Redo, Front/Back Card Side, AI Background, Print Spec, Guides
    var activeCardSide by remember { mutableStateOf(com.example.model.CardSide.FRONT) }
    var backCardDraft by remember { mutableStateOf(com.example.model.BackSideCardDraft()) }
    var studioLayers by remember { mutableStateOf<List<com.example.model.StudioCanvasLayer>>(emptyList()) }
    var undoHistory by remember { mutableStateOf<List<List<com.example.model.StudioCanvasLayer>>>(emptyList()) }
    var redoHistory by remember { mutableStateOf<List<List<com.example.model.StudioCanvasLayer>>>(emptyList()) }
    var selectedLayerId by remember { mutableStateOf<String?>(null) }
    var aiBackgroundUri by remember { mutableStateOf<String?>(null) }
    var printJobSpec by remember { mutableStateOf(com.example.model.PrintJobSpec()) }
    var studioGuides by remember { mutableStateOf(com.example.model.StudioGuideSettings()) }
    var showVideoExportDestDialog by remember { mutableStateOf(false) }

    val exportVideoSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { uri ->
        if (uri != null) {
            onExportAnimatedReelWithOptions(false, uri, null)
        }
    }

    val saveCopySafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { uri ->
        if (uri != null) {
            onSaveVideoToSaf(uri)
        }
    }

    val suggestedVideoName = remember(draft.templateId, draft.title) {
        val clean = draft.templateId.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)
        "UtsavBhasha_${clean}_${System.currentTimeMillis() % 10000}.mp4"
    }

    val pushLayersWithHistory: (List<com.example.model.StudioCanvasLayer>) -> Unit = { updated ->
        undoHistory = (undoHistory + listOf(studioLayers)).takeLast(15)
        redoHistory = emptyList()
        studioLayers = updated
    }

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

    val productPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val slotIndex = pendingProductSlotIndex
        pendingProductSlotIndex = null
        if (uri != null && slotIndex != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Safe if picker returns temporary read grant
            }
            val currentItem = draft.productItems.getOrNull(slotIndex) ?: ProductOfferItem()
            onUpsertProductItem(slotIndex, currentItem.copy(imageUri = uri.toString()))
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchProductPhotoPicker: (Int) -> Unit = { idx ->
        pendingProductSlotIndex = idx
        productPhotoPickerLauncher.launch(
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
                        selectedExportFormat = selectedExportFormat,
                        isExporting = isExporting,
                        isExportingVideo = isExportingVideo,
                        onPhotoTransform = onPhotoTransform,
                        onQrTransform = onQrTransform,
                        onResetCanvasTransforms = onResetCanvasTransforms,
                        onUpdateAnimationStyle = onUpdateAnimationStyle,
                        onSelectExportFormat = onSelectExportFormat,
                        onUpdateAspectRatio = onUpdateAspectRatio,
                        onSaveDraft = onSaveDraft,
                        onCopyPosterCaption = onCopyPosterCaption,
                        onToggleWatermark = onToggleWatermark,
                        onDownloadPoster = onDownloadPoster,
                        onMagicResizeAllPlatforms = onMagicResizeAllPlatforms,
                        onShareToTarget = onShareToTarget,
                        onExportAnimatedReel = { showVideoExportDestDialog = true },
                        onShareAnimatedReel = onShareAnimatedReel,
                        onOpenProUnlock = onOpenProUnlock,
                        activeSide = activeCardSide,
                        layers = studioLayers,
                        selectedLayerId = selectedLayerId,
                        aiBackgroundUri = aiBackgroundUri,
                        backDraft = backCardDraft,
                        guides = studioGuides,
                        printSizeLabel = printJobSpec.physicalDimensionsText(),
                        onSelectLayer = { selectedLayerId = it },
                        onTransformLayer = { id, dx, dy, scaleF, rotD ->
                            studioLayers = studioLayers.map { l ->
                                if (l.id == id && !l.isLocked) {
                                    l.copy(
                                        offsetX = (l.offsetX + dx).coerceIn(-0.45f, 0.45f),
                                        offsetY = (l.offsetY + dy).coerceIn(-0.45f, 0.45f),
                                        scale = (l.scale * scaleF).coerceIn(0.45f, 2.8f),
                                        rotationDeg = l.rotationDeg + rotD
                                    )
                                } else l
                            }
                        }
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
                        brandKit = brandKit,
                        hasCustomUltraHdAccess = hasCustomUltraHdAccess,
                        isRemovingBackground = isRemovingBackground,
                        aiTopic = aiTopic,
                        aiTone = aiTone,
                        aiScenario = aiScenario,
                        selectedQuickPresetId = selectedQuickPresetId,
                        generatedBundle = generatedBundle,
                        appliedToPoster = appliedToPoster,
                        aiUiState = aiUiState,
                        hasCustomApiKey = customApiKey.isNotBlank(),
                        useFirebaseCloudAi = useFirebaseCloudAi,
                        aiGeneratorEnabled = aiGeneratorEnabled,
                        onOpenLanguageSheet = onOpenLanguageSheet,
                        onConvertTemplateToLanguage = onConvertTemplateToLanguage,
                        onToggleApplyBrandKit = onToggleApplyBrandKit,
                        onOpenBrandKitSetup = onOpenBrandKitSetup,
                        onApplyMoodPreset = onApplyMoodPreset,
                        onMagicRemix = onMagicRemix,
                        onUpdateTitle = onUpdateTitle,
                        onUpdateMessage = onUpdateMessage,
                        onUpdateBadge = onUpdateBadge,
                        onUpdateOfferStamp = onUpdateOfferStamp,
                        onUpdateCtaBanner = onUpdateCtaBanner,
                        onUpdateOwnerName = onUpdateOwnerName,
                        onUpdatePhone = onUpdatePhone,
                        onUpdateAddress = onUpdateAddress,
                        onUpdateRecipientCustomerName = onUpdateRecipientCustomerName,
                        onUpdatePriceOffer = onUpdatePriceOffer,
                        onUpsertProductItem = onUpsertProductItem,
                        onAddBlankProductItem = onAddBlankProductItem,
                        onRemoveProductItem = onRemoveProductItem,
                        onClearProductItems = onClearProductItems,
                        onApplyProductRateCardPreset = onApplyProductRateCardPreset,
                        onPickProductImage = launchProductPhotoPicker,
                        onOpenDigitalVisitingCard = { qrSetupDialogMode = QrSetupMode.UPI_PAY },
                        onOpenQrSetupDialog = { mode -> qrSetupDialogMode = mode },
                        onPickPhoto = launchPhotoPicker,
                        onRemovePhoto = { onUpdatePhotoUri(null) },
                        onRemovePhotoBackground = onRemovePhotoBackground,
                        onRestoreOriginalPhotoBg = onRestoreOriginalPhotoBg,
                        onResetCanvasTransforms = onResetCanvasTransforms,
                        onUpdatePhotoCropMode = onUpdatePhotoCropMode,
                        onUpdatePhotoShapeMode = onUpdatePhotoShapeMode,
                        onUpdateQrSticker = onUpdateQrSticker,
                        onUpdateAnimationStyle = onUpdateAnimationStyle,
                        onUpdateParticleDensity = onUpdateParticleDensity,
                        onSelectMusicTrack = onSelectMusicTrack,
                        onPickCustomMusic = onPickCustomMusic,
                        onUpdateMusicVolume = onUpdateMusicVolume,
                        onSelectVoiceOverMode = onSelectVoiceOverMode,
                        onUpdateVoiceOverScript = onUpdateVoiceOverScript,
                        onSaveVoiceOverAudio = onSaveVoiceOverAudio,
                        onShowMessage = onShowMessage,
                        onExportAnimatedReel = { showVideoExportDestDialog = true },
                        isExportingVideo = isExportingVideo,
                        onUpdateTheme = onUpdateTheme,
                        onUpdateFontStyle = onUpdateFontStyle,
                        onUpdateTextScale = onUpdateTextScale,
                        onUpdateBackdropStyle = onUpdateBackdropStyle,
                        onUpdateAspectRatio = onUpdateAspectRatio,
                        onUpdateCustomDimensions = onUpdateCustomDimensions,
                        onUpdateAiTopic = onUpdateAiTopic,
                        onSelectAiScenario = onSelectAiScenario,
                        onSelectQuickPreset = onSelectQuickPreset,
                        onSelectAiTone = onSelectAiTone,
                        onGenerateAiBundle = onGenerateAiBundle,
                        onMoreAiIdeas = onMoreAiIdeas,
                        onUseAiBundleOnPoster = onUseAiBundleOnPoster,
                        onCaptionCopied = onCaptionCopied,
                        onOpenAiSettings = onOpenAiSettings,
                        onSaveShopBranding = onSaveShopBranding
                    )

                    com.example.ui.components.ProStudioAndPrintCard(
                        draft = draft,
                        language = language,
                        activeSide = activeCardSide,
                        backDraft = backCardDraft,
                        layers = studioLayers,
                        selectedLayerId = selectedLayerId,
                        canUndo = undoHistory.isNotEmpty(),
                        canRedo = redoHistory.isNotEmpty(),
                        aiBackgroundUri = aiBackgroundUri,
                        printSpec = printJobSpec,
                        guides = studioGuides,
                        isPrintOperatorUnlocked = isPrintOperatorUnlocked,
                        onChangeActiveSide = { activeCardSide = it },
                        onUpdateBackDraft = { backCardDraft = it },
                        onAddLayer = { kind, text ->
                            val newLayer = com.example.model.StudioCanvasLayer(
                                id = "lyr_${java.util.UUID.randomUUID().toString().take(8)}",
                                kind = kind,
                                text = text,
                                side = activeCardSide
                            )
                            pushLayersWithHistory(studioLayers + newLayer)
                            selectedLayerId = newLayer.id
                        },
                        onSelectLayer = { selectedLayerId = it },
                        onUpdateLayer = { updated ->
                            studioLayers = studioLayers.map { if (it.id == updated.id) updated else it }
                        },
                        onDuplicateLayer = { id ->
                            val src = studioLayers.firstOrNull { it.id == id } ?: return@ProStudioAndPrintCard
                            val copy = src.copy(
                                id = "lyr_${java.util.UUID.randomUUID().toString().take(8)}",
                                offsetX = (src.offsetX + 0.04f).coerceIn(-0.42f, 0.42f),
                                offsetY = (src.offsetY + 0.04f).coerceIn(-0.42f, 0.42f)
                            )
                            pushLayersWithHistory(studioLayers + copy)
                            selectedLayerId = copy.id
                        },
                        onMoveLayerOrder = { id, moveForward ->
                            val idx = studioLayers.indexOfFirst { it.id == id }
                            if (idx >= 0) {
                                val target = if (moveForward) idx + 1 else idx - 1
                                if (target in studioLayers.indices) {
                                    val mut = studioLayers.toMutableList()
                                    val item = mut.removeAt(idx)
                                    mut.add(target, item)
                                    pushLayersWithHistory(mut)
                                }
                            }
                        },
                        onApplyAiLayers = { aiLayers ->
                            pushLayersWithHistory(studioLayers.filter { it.side != activeCardSide } + aiLayers)
                            selectedLayerId = aiLayers.firstOrNull()?.id
                        },
                        onDeleteLayer = { id ->
                            pushLayersWithHistory(studioLayers.filterNot { it.id == id })
                            if (selectedLayerId == id) selectedLayerId = null
                        },
                        onUndo = {
                            val prev = undoHistory.lastOrNull() ?: return@ProStudioAndPrintCard
                            redoHistory = redoHistory + listOf(studioLayers)
                            undoHistory = undoHistory.dropLast(1)
                            studioLayers = prev
                        },
                        onRedo = {
                            val next = redoHistory.lastOrNull() ?: return@ProStudioAndPrintCard
                            undoHistory = undoHistory + listOf(studioLayers)
                            redoHistory = redoHistory.dropLast(1)
                            studioLayers = next
                        },
                        onSetAiBackgroundUri = { aiBackgroundUri = it },
                        onUpdatePrintSpec = { printJobSpec = it },
                        onUpdateGuides = { studioGuides = it },
                        onOpenPrintMarketplace = onOpenPrintMarketplace,
                        onShowMessage = onShowMessage,
                        isPaidForAi = isProUnlocked,
                        isVerifiedAdmin = isVerifiedAdmin,
                        quotaConfig = aiQuotaConfig,
                        onWatchRewardedAdForBonus = onWatchRewardedAdForAiBonus,
                        onOpenUpgradeSheet = onOpenProUnlock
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
                    selectedExportFormat = selectedExportFormat,
                    isExporting = isExporting,
                    isExportingVideo = isExportingVideo,
                    onPhotoTransform = onPhotoTransform,
                    onQrTransform = onQrTransform,
                    onResetCanvasTransforms = onResetCanvasTransforms,
                    onUpdateAnimationStyle = onUpdateAnimationStyle,
                    onSelectExportFormat = onSelectExportFormat,
                    onUpdateAspectRatio = onUpdateAspectRatio,
                    onSaveDraft = onSaveDraft,
                    onCopyPosterCaption = onCopyPosterCaption,
                    onToggleWatermark = onToggleWatermark,
                    onDownloadPoster = onDownloadPoster,
                    onMagicResizeAllPlatforms = onMagicResizeAllPlatforms,
                    onShareToTarget = onShareToTarget,
                    onExportAnimatedReel = { showVideoExportDestDialog = true },
                    onShareAnimatedReel = onShareAnimatedReel,
                    onOpenProUnlock = onOpenProUnlock,
                    activeSide = activeCardSide,
                    layers = studioLayers,
                    selectedLayerId = selectedLayerId,
                    aiBackgroundUri = aiBackgroundUri,
                    backDraft = backCardDraft,
                    guides = studioGuides,
                    printSizeLabel = printJobSpec.physicalDimensionsText(),
                    onSelectLayer = { selectedLayerId = it },
                    onTransformLayer = { id, dx, dy, scaleF, rotD ->
                        studioLayers = studioLayers.map { l ->
                            if (l.id == id && !l.isLocked) {
                                l.copy(
                                    offsetX = (l.offsetX + dx).coerceIn(-0.45f, 0.45f),
                                    offsetY = (l.offsetY + dy).coerceIn(-0.45f, 0.45f),
                                    scale = (l.scale * scaleF).coerceIn(0.45f, 2.8f),
                                    rotationDeg = l.rotationDeg + rotD
                                )
                            } else l
                        }
                    }
                )

                com.example.ui.components.ProStudioAndPrintCard(
                    draft = draft,
                    language = language,
                    activeSide = activeCardSide,
                    backDraft = backCardDraft,
                    layers = studioLayers,
                    selectedLayerId = selectedLayerId,
                    canUndo = undoHistory.isNotEmpty(),
                    canRedo = redoHistory.isNotEmpty(),
                    aiBackgroundUri = aiBackgroundUri,
                    printSpec = printJobSpec,
                    guides = studioGuides,
                    isPrintOperatorUnlocked = isPrintOperatorUnlocked,
                    operatorCommissionPercent = operatorCommissionPercent,
                    onChangeActiveSide = { activeCardSide = it },
                    onUpdateBackDraft = { backCardDraft = it },
                    onAddLayer = { kind, text ->
                        val newLayer = com.example.model.StudioCanvasLayer(
                            id = "lyr_${java.util.UUID.randomUUID().toString().take(8)}",
                            kind = kind,
                            text = text,
                            side = activeCardSide
                        )
                        pushLayersWithHistory(studioLayers + newLayer)
                        selectedLayerId = newLayer.id
                    },
                    onSelectLayer = { selectedLayerId = it },
                    onUpdateLayer = { updated ->
                        studioLayers = studioLayers.map { if (it.id == updated.id) updated else it }
                    },
                    onDuplicateLayer = { id ->
                        val src = studioLayers.firstOrNull { it.id == id } ?: return@ProStudioAndPrintCard
                        val copy = src.copy(
                            id = "lyr_${java.util.UUID.randomUUID().toString().take(8)}",
                            offsetX = (src.offsetX + 0.04f).coerceIn(-0.42f, 0.42f),
                            offsetY = (src.offsetY + 0.04f).coerceIn(-0.42f, 0.42f)
                        )
                        pushLayersWithHistory(studioLayers + copy)
                        selectedLayerId = copy.id
                    },
                    onMoveLayerOrder = { id, moveForward ->
                        val idx = studioLayers.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val target = if (moveForward) idx + 1 else idx - 1
                            if (target in studioLayers.indices) {
                                val mut = studioLayers.toMutableList()
                                val item = mut.removeAt(idx)
                                mut.add(target, item)
                                pushLayersWithHistory(mut)
                            }
                        }
                    },
                    onApplyAiLayers = { aiLayers ->
                        pushLayersWithHistory(studioLayers.filter { it.side != activeCardSide } + aiLayers)
                        selectedLayerId = aiLayers.firstOrNull()?.id
                    },
                    onDeleteLayer = { id ->
                        pushLayersWithHistory(studioLayers.filterNot { it.id == id })
                        if (selectedLayerId == id) selectedLayerId = null
                    },
                    onUndo = {
                        val prev = undoHistory.lastOrNull() ?: return@ProStudioAndPrintCard
                        redoHistory = redoHistory + listOf(studioLayers)
                        undoHistory = undoHistory.dropLast(1)
                        studioLayers = prev
                    },
                    onRedo = {
                        val next = redoHistory.lastOrNull() ?: return@ProStudioAndPrintCard
                        undoHistory = undoHistory + listOf(studioLayers)
                        redoHistory = redoHistory.dropLast(1)
                        studioLayers = next
                    },
                    onSetAiBackgroundUri = { aiBackgroundUri = it },
                    onUpdatePrintSpec = { printJobSpec = it },
                    onUpdateGuides = { studioGuides = it },
                    onOpenPrintMarketplace = onOpenPrintMarketplace,
                    onShowMessage = onShowMessage,
                    isPaidForAi = isProUnlocked,
                    isVerifiedAdmin = isVerifiedAdmin,
                    quotaConfig = aiQuotaConfig,
                    onWatchRewardedAdForBonus = onWatchRewardedAdForAiBonus,
                    onOpenUpgradeSheet = onOpenProUnlock
                )

                EditorControlsSection(
                    draft = draft,
                    language = language,
                    brandKit = brandKit,
                    hasCustomUltraHdAccess = hasCustomUltraHdAccess,
                    isRemovingBackground = isRemovingBackground,
                    aiTopic = aiTopic,
                    aiTone = aiTone,
                    aiScenario = aiScenario,
                    selectedQuickPresetId = selectedQuickPresetId,
                    generatedBundle = generatedBundle,
                    appliedToPoster = appliedToPoster,
                    aiUiState = aiUiState,
                    hasCustomApiKey = customApiKey.isNotBlank(),
                    useFirebaseCloudAi = useFirebaseCloudAi,
                    aiGeneratorEnabled = aiGeneratorEnabled,
                    onOpenLanguageSheet = onOpenLanguageSheet,
                    onConvertTemplateToLanguage = onConvertTemplateToLanguage,
                    onToggleApplyBrandKit = onToggleApplyBrandKit,
                    onOpenBrandKitSetup = onOpenBrandKitSetup,
                    onApplyMoodPreset = onApplyMoodPreset,
                    onMagicRemix = onMagicRemix,
                    onUpdateTitle = onUpdateTitle,
                    onUpdateMessage = onUpdateMessage,
                    onUpdateBadge = onUpdateBadge,
                    onUpdateOfferStamp = onUpdateOfferStamp,
                    onUpdateCtaBanner = onUpdateCtaBanner,
                    onUpdateOwnerName = onUpdateOwnerName,
                    onUpdatePhone = onUpdatePhone,
                    onUpdateAddress = onUpdateAddress,
                    onUpdateRecipientCustomerName = onUpdateRecipientCustomerName,
                    onUpdatePriceOffer = onUpdatePriceOffer,
                    onUpsertProductItem = onUpsertProductItem,
                    onAddBlankProductItem = onAddBlankProductItem,
                    onRemoveProductItem = onRemoveProductItem,
                    onClearProductItems = onClearProductItems,
                    onApplyProductRateCardPreset = onApplyProductRateCardPreset,
                    onPickProductImage = launchProductPhotoPicker,
                    onOpenDigitalVisitingCard = { qrSetupDialogMode = QrSetupMode.UPI_PAY },
                    onOpenQrSetupDialog = { mode -> qrSetupDialogMode = mode },
                    onPickPhoto = launchPhotoPicker,
                    onRemovePhoto = { onUpdatePhotoUri(null) },
                    onRemovePhotoBackground = onRemovePhotoBackground,
                    onRestoreOriginalPhotoBg = onRestoreOriginalPhotoBg,
                    onResetCanvasTransforms = onResetCanvasTransforms,
                    onUpdatePhotoCropMode = onUpdatePhotoCropMode,
                    onUpdatePhotoShapeMode = onUpdatePhotoShapeMode,
                    onUpdateQrSticker = onUpdateQrSticker,
                    onUpdateAnimationStyle = onUpdateAnimationStyle,
                    onUpdateParticleDensity = onUpdateParticleDensity,
                    onSelectMusicTrack = onSelectMusicTrack,
                    onPickCustomMusic = onPickCustomMusic,
                    onUpdateMusicVolume = onUpdateMusicVolume,
                    onSelectVoiceOverMode = onSelectVoiceOverMode,
                    onUpdateVoiceOverScript = onUpdateVoiceOverScript,
                    onSaveVoiceOverAudio = onSaveVoiceOverAudio,
                    onShowMessage = onShowMessage,
                    onExportAnimatedReel = { showVideoExportDestDialog = true },
                    isExportingVideo = isExportingVideo,
                    onUpdateTheme = onUpdateTheme,
                    onUpdateFontStyle = onUpdateFontStyle,
                    onUpdateTextScale = onUpdateTextScale,
                    onUpdateBackdropStyle = onUpdateBackdropStyle,
                    onUpdateAspectRatio = onUpdateAspectRatio,
                    onUpdateCustomDimensions = onUpdateCustomDimensions,
                    onUpdateAiTopic = onUpdateAiTopic,
                    onSelectAiScenario = onSelectAiScenario,
                    onSelectQuickPreset = onSelectQuickPreset,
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

    qrSetupDialogMode?.let { activeQrMode ->
        DigitalUpiQrDialog(
            initialMode = activeQrMode,
            initialShopName = draft.ownerOrShopName.ifBlank { brandKit.brandName },
            initialPhone = draft.phone.ifBlank { brandKit.phone },
            initialAddress = draft.addressOrTagline.ifBlank { brandKit.addressOrTagline },
            onApplyQrToCurrentPoster = { qrUrl, qrLabel ->
                onUpdateQrSticker(qrUrl, qrLabel)
                qrSetupDialogMode = null
                onShowMessage("✅ कस्टम QR कोड पोस्टर पर लग गया है!")
            },
            onOpenDigitalVisitingCard = { qrUrl, qrLabel, shopName, phone, address ->
                qrSetupDialogMode = null
                onOpenCustomVisitingCard(qrUrl, qrLabel, shopName, phone, address)
            },
            onDismiss = { qrSetupDialogMode = null }
        )
    }

    if (showVideoExportDestDialog) {
        ExportVideoDestinationDialog(
            isExporting = isExportingVideo,
            hasAudio = draft.reelMusicTrack != ReelMusicTrack.NONE || draft.voiceOverMode != VoiceOverMode.NONE,
            hasVoice = draft.voiceOverMode != VoiceOverMode.NONE,
            onDismiss = { showVideoExportDestDialog = false },
            onSaveToGallery = {
                onExportAnimatedReelWithOptions(true, null, null)
            },
            onPickCustomFolder = {
                exportVideoSafLauncher.launch(suggestedVideoName)
            },
            onDirectShare = { target ->
                onExportAnimatedReelWithOptions(false, null, target)
            }
        )
    }

    lastExportVideoOutcome?.let { outcome ->
        ExportVideoCompleteDialog(
            outcome = outcome,
            onDismiss = onDismissVideoExportOutcome,
            onShare = { target ->
                onShareAnimatedReel(target)
            },
            onSaveCopyToFolder = {
                saveCopySafLauncher.launch(suggestedVideoName)
            },
            onShowMessage = onShowMessage
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CanvasPreviewAndExportSection(
    draft: PosterDraft,
    language: StudioLanguage,
    isProUnlocked: Boolean,
    selectedExportFormat: ExportImageFormat,
    isExporting: Boolean,
    isExportingVideo: Boolean,
    onPhotoTransform: (Float, Float, Float) -> Unit,
    onQrTransform: (Float, Float, Float) -> Unit,
    onResetCanvasTransforms: () -> Unit,
    onUpdateAnimationStyle: (PosterAnimationStyle) -> Unit,
    onSelectExportFormat: (ExportImageFormat) -> Unit,
    onUpdateAspectRatio: (PosterAspectRatio) -> Unit,
    onSaveDraft: () -> Unit,
    onCopyPosterCaption: () -> Unit,
    onToggleWatermark: (Boolean) -> Unit,
    onDownloadPoster: (ExportImageFormat) -> Unit,
    onMagicResizeAllPlatforms: () -> Unit = {},
    onShareToTarget: (ShareTarget) -> Unit,
    onExportAnimatedReel: () -> Unit,
    onShareAnimatedReel: (ShareTarget) -> Unit,
    onOpenProUnlock: () -> Unit,
    activeSide: com.example.model.CardSide = com.example.model.CardSide.FRONT,
    layers: List<com.example.model.StudioCanvasLayer> = emptyList(),
    selectedLayerId: String? = null,
    aiBackgroundUri: String? = null,
    backDraft: com.example.model.BackSideCardDraft = com.example.model.BackSideCardDraft(),
    guides: com.example.model.StudioGuideSettings = com.example.model.StudioGuideSettings(),
    printSizeLabel: String = "",
    onSelectLayer: (String?) -> Unit = {},
    onTransformLayer: (id: String, dxNorm: Float, dyNorm: Float, scaleFactor: Float, rotateDelta: Float) -> Unit = { _, _, _, _, _ -> }
) {
    val strings = language.uiStrings()

    Box(modifier = Modifier.fillMaxWidth()) {
        if (activeSide == com.example.model.CardSide.FRONT) {
            if (!aiBackgroundUri.isNullOrBlank()) {
                AsyncImage(
                    model = aiBackgroundUri,
                    contentDescription = "AI Generated Background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            PosterPreviewCanvas(
                draft = draft,
                language = language,
                interactiveGesturesEnabled = true,
                onPhotoTransform = onPhotoTransform,
                onQrTransform = onQrTransform,
                modifier = Modifier.testTag("poster_canvas_preview")
            )
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = draft.effectiveTheme().gradientStart,
                border = BorderStroke(2.dp, draft.effectiveTheme().accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .testTag("poster_back_side_preview")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BACK SIDE (पीछे का हिस्सा)",
                        style = MaterialTheme.typography.labelSmall,
                        color = draft.effectiveTheme().accentColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = backDraft.headline.ifBlank { draft.ownerOrShopName.ifBlank { "धन्यवाद!" } },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = draft.effectiveTheme().accentColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = backDraft.servicesLine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (draft.effectiveTheme().isLightBackground) Color(0xFF1F2937) else Color.White
                    )
                    if (backDraft.timingLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = backDraft.timingLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = draft.effectiveTheme().accentColor
                        )
                    }
                }
            }
        }
        com.example.ui.components.InteractiveCanvasLayerOverlay(
            layers = layers,
            activeSide = activeSide,
            selectedLayerId = selectedLayerId,
            onSelectLayer = onSelectLayer,
            onTransformLayer = onTransformLayer,
            guides = guides,
            printSizeLabel = printSizeLabel,
            modifier = Modifier.matchParentSize()
        )
    }

    if (!draft.effectivePhotoUri().isNullOrBlank() || draft.qrContent.isNotBlank()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "👆 उंगली से फोटो / QR को खींचें व ज़ूम करें",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onResetCanvasTransforms,
                modifier = Modifier.testTag("reset_canvas_transforms_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset Position", fontSize = 12.sp)
            }
        }
    }

    // 1-Tap Quick Size Switcher (Status / Post / Portrait / Banner) directly below preview
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        listOf(
            PosterAspectRatio.STORY to "9:16 Status",
            PosterAspectRatio.SQUARE to "1:1 Post",
            PosterAspectRatio.PORTRAIT to "4:5 Portrait",
            PosterAspectRatio.BANNER to "16:9 Banner"
        ).forEach { (ratio, chipLabel) ->
            FilterChip(
                selected = draft.aspectRatio == ratio,
                onClick = { onUpdateAspectRatio(ratio) },
                label = {
                    Text(
                        text = chipLabel,
                        fontWeight = if (draft.aspectRatio == ratio) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                },
                modifier = Modifier.testTag("quick_resize_${ratio.id}")
            )
        }
    }

    FilledTonalButton(
        onClick = onMagicResizeAllPlatforms,
        enabled = !isExporting,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("magic_resize_all_button")
    ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "✨ Magic Resize: 3 साइज साथ सेव (Status + Post + 4:5)",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Bold
        )
    }

    // Watermark + Format + Export + Save Draft + Direct Share card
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
            // Dimensions & Format Selector Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${draft.aspectRatio.label} • ${draft.resolvedDimensionsLabel()}px",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportImageFormat.entries.forEach { format ->
                        FilterChip(
                            selected = selectedExportFormat == format,
                            onClick = { onSelectExportFormat(format) },
                            label = { Text(format.label, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("export_format_${format.id}")
                        )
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
                        text = strings.watermarkLabel,
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isProUnlocked) {
                            strings.proUnlockedBadge
                        } else {
                            "${strings.watermarkFreeBadge} • ₹99 Trial / Starter+"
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
                    onClick = { onDownloadPoster(selectedExportFormat) },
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
                        text = if (selectedExportFormat == ExportImageFormat.PNG) {
                            strings.downloadPng
                        } else {
                            "Save JPG"
                        },
                        fontFamily = language.fontFamily,
                        maxLines = 1
                    )
                }

                FilledTonalButton(
                    onClick = onSaveDraft,
                    enabled = !isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_draft_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Save Draft",
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = { onShareToTarget(ShareTarget.SYSTEM_CHOOSER) },
                enabled = !isExporting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_chooser_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Share Poster", maxLines = 1)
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

            OutlinedButton(
                onClick = onCopyPosterCaption,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_poster_caption_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Copy WhatsApp Caption (टेक्स्ट कॉपी करें)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Animated Video / Reels (MP4) Export Section
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🎬 Animated Reels / Status Video (MP4)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PosterAnimationStyle.entries.forEach { animStyle ->
                            FilterChip(
                                selected = draft.animationStyle == animStyle,
                                onClick = { onUpdateAnimationStyle(animStyle) },
                                label = {
                                    Text(
                                        text = "${animStyle.emoji} ${animStyle.label}",
                                        fontSize = 12.sp
                                    )
                                },
                                modifier = Modifier.testTag("anim_style_${animStyle.id}")
                            )
                        }
                    }

                    val audioSummary = buildList {
                        if (draft.reelMusicTrack != ReelMusicTrack.NONE) {
                            add("${draft.reelMusicTrack.emoji} ${draft.reelMusicTrack.label}")
                        }
                        if (draft.voiceOverMode != VoiceOverMode.NONE) {
                            add("${draft.voiceOverMode.emoji} ${draft.voiceOverMode.label}")
                        }
                    }.joinToString(" + ")
                    if (audioSummary.isNotBlank()) {
                        Text(
                            text = "Audio attached: $audioSummary",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onExportAnimatedReel,
                            enabled = !isExportingVideo && !isExporting,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("export_video_reel_button")
                        ) {
                            if (isExportingVideo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isExportingVideo) "Rendering MP4..." else "Export MP4 Reel",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { onShareAnimatedReel(ShareTarget.SYSTEM_CHOOSER) },
                            enabled = !isExportingVideo && !isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_video_reel_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Share Reel", maxLines = 1)
                        }
                    }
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
    brandKit: BrandKitProfile,
    hasCustomUltraHdAccess: Boolean,
    isRemovingBackground: Boolean,
    aiTopic: String,
    aiTone: AiTone,
    aiScenario: AiScenario?,
    selectedQuickPresetId: String?,
    generatedBundle: GeneratedPosterBundle?,
    appliedToPoster: Boolean,
    aiUiState: AiUiState,
    hasCustomApiKey: Boolean,
    useFirebaseCloudAi: Boolean,
    aiGeneratorEnabled: Boolean = true,
    onOpenLanguageSheet: () -> Unit,
    onConvertTemplateToLanguage: () -> Unit,
    onToggleApplyBrandKit: (Boolean) -> Unit,
    onOpenBrandKitSetup: () -> Unit,
    onApplyMoodPreset: (MoodPreset) -> Unit,
    onMagicRemix: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateMessage: (String) -> Unit,
    onUpdateBadge: (String) -> Unit,
    onUpdateOfferStamp: (String) -> Unit,
    onUpdateCtaBanner: (String) -> Unit,
    onUpdateOwnerName: (String) -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateAddress: (String) -> Unit,
    onUpdateRecipientCustomerName: (String) -> Unit = {},
    onUpdatePriceOffer: (strike: String, offer: String, discount: String) -> Unit = { _, _, _ -> },
    onUpsertProductItem: (index: Int, item: ProductOfferItem) -> Unit = { _, _ -> },
    onAddBlankProductItem: () -> Unit = {},
    onRemoveProductItem: (index: Int) -> Unit = {},
    onClearProductItems: () -> Unit = {},
    onApplyProductRateCardPreset: (ProductRateCardPreset) -> Unit = {},
    onPickProductImage: (index: Int) -> Unit = {},
    onOpenDigitalVisitingCard: () -> Unit = {},
    onOpenQrSetupDialog: (QrSetupMode) -> Unit = {},
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onRemovePhotoBackground: () -> Unit,
    onRestoreOriginalPhotoBg: () -> Unit,
    onResetCanvasTransforms: () -> Unit,
    onUpdatePhotoCropMode: (PhotoCropMode) -> Unit,
    onUpdatePhotoShapeMode: (PhotoShapeMode) -> Unit,
    onUpdateQrSticker: (String, String) -> Unit,
    onUpdateAnimationStyle: (PosterAnimationStyle) -> Unit,
    onUpdateParticleDensity: (ParticleDensity) -> Unit,
    onSelectMusicTrack: (ReelMusicTrack) -> Unit,
    onPickCustomMusic: (uri: String, displayName: String) -> Unit,
    onUpdateMusicVolume: (Float) -> Unit,
    onSelectVoiceOverMode: (VoiceOverMode) -> Unit,
    onUpdateVoiceOverScript: (String) -> Unit,
    onSaveVoiceOverAudio: (uri: String, displayName: String, isMic: Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onExportAnimatedReel: () -> Unit,
    isExportingVideo: Boolean,
    onUpdateTheme: (String) -> Unit,
    onUpdateFontStyle: (PosterFontStyle) -> Unit,
    onUpdateTextScale: (PosterTextScale) -> Unit,
    onUpdateBackdropStyle: (PosterBackdropStyle) -> Unit,
    onUpdateAspectRatio: (PosterAspectRatio) -> Unit,
    onUpdateCustomDimensions: (Int, Int) -> Unit,
    onUpdateAiTopic: (String) -> Unit,
    onSelectAiScenario: (AiScenario) -> Unit,
    onSelectQuickPreset: (IndianQuickPreset) -> Unit,
    onSelectAiTone: (AiTone) -> Unit,
    onGenerateAiBundle: () -> Unit,
    onMoreAiIdeas: () -> Unit,
    onUseAiBundleOnPoster: () -> Unit,
    onCaptionCopied: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onSaveShopBranding: () -> Unit
) {
    val strings = language.uiStrings()

    // 0a. Quick 27-Language Switcher & 1-Tap Template Converter Bar
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenLanguageSheet,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_language_chip")
                ) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = strings.chooseLanguage,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${language.nativeName} • ${strings.chooseLanguage}",
                        fontFamily = language.fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onConvertTemplateToLanguage,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("editor_convert_template_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Convert → ${language.nativeName}",
                        fontFamily = language.fontFamily,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "27 भाषाओं में किसी भी टेम्पलेट को तुरंत कन्वर्ट करने के लिए भाषा चुनें या Convert दबाएं",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 0b. 1-Tap Apply My Brand Kit Card
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (draft.isBrandKitApplied) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (draft.isBrandKitApplied) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!brandKit.logoUri.isNullOrBlank()) {
                AsyncImage(
                    model = brandKit.logoUri,
                    contentDescription = "Brand Kit logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(brandKit.secondaryColorArgb.toInt()), CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(brandKit.primaryColorArgb.toInt()),
                                    Color(brandKit.secondaryColorArgb.toInt())
                                )
                            )
                        )
                        .border(1.5.dp, Color(brandKit.secondaryColorArgb.toInt()), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (brandKit.useLogoPlaceholderWhenEmpty) {
                        if (brandKit.logoPlaceholderIcon == BrandLogoPlaceholderIcon.MONOGRAM) {
                            Text(
                                text = brandKit.resolvedPlaceholderMonogram().take(2),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        } else {
                            Text(
                                text = brandKit.logoPlaceholderIcon.symbol,
                                fontSize = 18.sp
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Apply My Brand Kit",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (brandKit.isConfigured) {
                        val name = brandKit.brandName.ifBlank { "Saved Colors" }
                        val logoTag = if (!brandKit.logoUri.isNullOrBlank()) "Logo" else "Logo Placeholder"
                        "$name • $logoTag"
                    } else {
                        "Set primary, secondary & logo placeholder"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onOpenBrandKitSetup,
                modifier = Modifier.testTag("edit_brand_kit_editor_button")
            ) {
                Text(if (brandKit.isConfigured) "Edit Kit" else "Setup")
            }

            Switch(
                checked = draft.isBrandKitApplied,
                onCheckedChange = onToggleApplyBrandKit,
                modifier = Modifier.testTag("apply_brand_kit_switch")
            )
        }
    }

    // 1. AI Poster & Caption Generator Module
    if (aiGeneratorEnabled) {
        AiGeneratorPanel(
            language = language,
            aiTopic = aiTopic,
            aiTone = aiTone,
            aiScenario = aiScenario,
            selectedQuickPresetId = selectedQuickPresetId,
            generatedBundle = generatedBundle,
            appliedToPoster = appliedToPoster,
            aiUiState = aiUiState,
            hasCustomApiKey = hasCustomApiKey,
            useFirebaseCloudAi = useFirebaseCloudAi,
            onUpdateTopic = onUpdateAiTopic,
            onSelectScenario = onSelectAiScenario,
            onSelectQuickPreset = onSelectQuickPreset,
            onSelectTone = onSelectAiTone,
            onGenerate = onGenerateAiBundle,
            onMoreIdeas = onMoreAiIdeas,
            onUseOnPoster = onUseAiBundleOnPoster,
            onCaptionCopied = onCaptionCopied,
            onOpenAiSettings = onOpenAiSettings
        )
    } else {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "AI टेक्स्ट जनरेटर को Admin द्वारा अस्थायी रूप से रोका गया है। आप नीचे अपने टेक्स्ट सीधे एडिट कर सकते हैं।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
    }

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

            Text(
                text = "Offer / Promo Stamp (ऑफ़र स्टैम्प)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = draft.offerStamp.isBlank(),
                    onClick = { onUpdateOfferStamp("") },
                    label = { Text("None") },
                    modifier = Modifier.testTag("offer_chip_clear")
                )
                OfferStampPresets.all.forEachIndexed { index, stamp ->
                    FilterChip(
                        selected = draft.offerStamp == stamp,
                        onClick = { onUpdateOfferStamp(stamp) },
                        label = { Text(stamp) },
                        modifier = Modifier.testTag("offer_chip_$index")
                    )
                }
            }
            OutlinedTextField(
                value = draft.offerStamp,
                onValueChange = onUpdateOfferStamp,
                label = { Text("Custom Stamp (e.g. 20% OFF, फ्री डिलीवरी)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("offer_stamp_input")
            )

            Text(
                text = "CTA Highlight Strip (ऑर्डर / कॉल पट्टी)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = draft.ctaBannerText.isBlank(),
                    onClick = { onUpdateCtaBanner("") },
                    label = { Text("None") },
                    modifier = Modifier.testTag("cta_chip_clear")
                )
                CallToActionPresets.all.forEachIndexed { index, cta ->
                    FilterChip(
                        selected = draft.ctaBannerText == cta,
                        onClick = { onUpdateCtaBanner(cta) },
                        label = { Text(cta) },
                        modifier = Modifier.testTag("cta_chip_$index")
                    )
                }
            }
            OutlinedTextField(
                value = draft.ctaBannerText,
                onValueChange = onUpdateCtaBanner,
                label = { Text("Custom CTA Strip (e.g. WhatsApp पर ऑर्डर करें 📱)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cta_banner_input")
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Text(
                text = "ग्राहक के नाम का पर्सनल कार्ड व ऑफ़र प्राइस टैग",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = draft.recipientCustomerName,
                onValueChange = onUpdateRecipientCustomerName,
                label = { Text("प्रिय ग्राहक / मेहमान का नाम (उदा: रमेश शर्मा)") },
                placeholder = { Text("नाम लिखें -> कार्ड पर '✨ प्रिय रमेश शर्मा जी ✨' दिखेगा") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_recipient_customer_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft.originalPriceStrike,
                    onValueChange = { onUpdatePriceOffer(it, draft.offerPrice, draft.discountTag) },
                    label = { Text("पुरानी कीमत (MRP)") },
                    placeholder = { Text("₹499") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_price_strike_input")
                )
                OutlinedTextField(
                    value = draft.offerPrice,
                    onValueChange = { onUpdatePriceOffer(draft.originalPriceStrike, it, draft.discountTag) },
                    label = { Text("ऑफ़र कीमत") },
                    placeholder = { Text("₹299") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_price_offer_input")
                )
                OutlinedTextField(
                    value = draft.discountTag,
                    onValueChange = { onUpdatePriceOffer(draft.originalPriceStrike, draft.offerPrice, it) },
                    label = { Text("छूट टैग") },
                    placeholder = { Text("40% OFF") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_price_discount_input")
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = draft.originalPriceStrike == "₹499" && draft.offerPrice == "₹299",
                    onClick = { onUpdatePriceOffer("₹499", "₹299", "40% OFF") },
                    label = { Text("₹499 → ₹299 (40% OFF)") },
                    modifier = Modifier.testTag("price_preset_499_299")
                )
                FilterChip(
                    selected = draft.originalPriceStrike == "₹999" && draft.offerPrice == "₹599",
                    onClick = { onUpdatePriceOffer("₹999", "₹599", "FLAT 40% छूट") },
                    label = { Text("₹999 → ₹599 (40% छूट)") },
                    modifier = Modifier.testTag("price_preset_999_599")
                )
                if (draft.hasPriceOffer()) {
                    FilterChip(
                        selected = false,
                        onClick = { onUpdatePriceOffer("", "", "") },
                        label = { Text("Clear Price") },
                        modifier = Modifier.testTag("price_preset_clear")
                    )
                }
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

    // 2b. Multi-Product Offer / Rate Card Builder (2-4 Shop Items)
    MultiProductOfferCard(
        productItems = draft.productItems,
        onUpsertItem = onUpsertProductItem,
        onRemoveItem = onRemoveProductItem,
        onAddBlankItem = onAddBlankProductItem,
        onApplyPreset = onApplyProductRateCardPreset,
        onClearAll = onClearProductItems,
        onPickProductImage = onPickProductImage
    )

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
                    val isArchFrame = draft.photoShapeMode == PhotoShapeMode.ARCH_TEMPLE
                    val isCircleOrGolden = draft.photoShapeMode == PhotoShapeMode.CIRCLE ||
                        draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                        draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                        draft.photoShapeMode == PhotoShapeMode.DIYA_GLOW
                    val isGoldenFrame = draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                        draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                        draft.photoShapeMode == PhotoShapeMode.ARCH_TEMPLE ||
                        draft.photoShapeMode == PhotoShapeMode.DIYA_GLOW
                    val previewShape = when {
                        isArchFrame -> RoundedCornerShape(
                            topStartPercent = 50,
                            topEndPercent = 50,
                            bottomStartPercent = 14,
                            bottomEndPercent = 14
                        )
                        isCircleOrGolden -> CircleShape
                        else -> RoundedCornerShape(12.dp)
                    }
                    AsyncImage(
                        model = draft.effectivePhotoUri(),
                        contentDescription = "Selected logo preview",
                        contentScale = if (draft.photoCropMode == PhotoCropMode.FIT_INSIDE) {
                            ContentScale.Fit
                        } else {
                            ContentScale.Crop
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(previewShape)
                            .background(Color.White)
                            .border(
                                width = if (isGoldenFrame) 2.5.dp else 1.dp,
                                color = if (isGoldenFrame) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                                shape = previewShape
                            )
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

                // 1-Click On-Device Background Remover Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = onRemovePhotoBackground,
                        enabled = !isRemovingBackground,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("remove_bg_button")
                    ) {
                        if (isRemovingBackground) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRemovingBackground) {
                                "Cleaning BG..."
                            } else if (draft.photoRemovedBgUri != null) {
                                "✨ BG Removed (Re-run)"
                            } else {
                                "✨ 1-Click Remove BG (Free)"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (draft.photoRemovedBgUri != null) {
                        OutlinedButton(
                            onClick = onRestoreOriginalPhotoBg,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("restore_bg_button")
                        ) {
                            Text("Undo BG", maxLines = 1)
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
                            label = { Text("${shape.emoji} ${shape.label}") },
                            modifier = Modifier.testTag("photo_shape_${shape.id}")
                        )
                    }
                }
                Text(
                    text = "💡 सेल्फ़ी/फोटो पर 1-Click Remove BG दबाएं और '🟡 Golden Ring' या '👑 Royal Frame' चुनें!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // 3b. 1-Tap QR Code Sticker Card (Drag & Pinch-Zoom on Canvas)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "1-Tap QR Code Sticker (स्कैन व ऑर्डर)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (draft.qrContent.isNotBlank()) {
                    TextButton(
                        onClick = onResetCanvasTransforms,
                        modifier = Modifier.testTag("qr_reset_pos_button")
                    ) {
                        Text("Reset Pos", fontSize = 12.sp)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = draft.qrContent.startsWith("https://wa.me/"),
                    onClick = {
                        onUpdateQrSticker(
                            QrCodeGenerator.buildWhatsappQrUrl(draft.phone),
                            "WhatsApp"
                        )
                    },
                    label = { Text("WhatsApp QR") },
                    modifier = Modifier.testTag("qr_preset_whatsapp")
                )
                FilterChip(
                    selected = draft.qrContent.startsWith("https://www."),
                    onClick = { onUpdateQrSticker("https://www.yourshop.com", "Visit Site") },
                    label = { Text("Website") },
                    modifier = Modifier.testTag("qr_preset_website")
                )
                FilterChip(
                    selected = draft.qrContent.contains("instagram.com"),
                    onClick = { onUpdateQrSticker("https://instagram.com/yourbrand", "Follow Us") },
                    label = { Text("Instagram") },
                    modifier = Modifier.testTag("qr_preset_instagram")
                )
                FilterChip(
                    selected = draft.qrContent.startsWith("upi://"),
                    onClick = { onOpenQrSetupDialog(QrSetupMode.UPI_PAY) },
                    label = { Text("💳 UPI Pay QR") },
                    modifier = Modifier.testTag("qr_preset_upi")
                )
                FilterChip(
                    selected = draft.qrContent.contains("maps.google.com"),
                    onClick = { onOpenQrSetupDialog(QrSetupMode.GOOGLE_MAPS) },
                    label = { Text("📍 Maps QR") },
                    modifier = Modifier.testTag("qr_preset_maps")
                )
                FilterChip(
                    selected = draft.templateId == "digital_visiting_card" && draft.qrContent.isNotBlank(),
                    onClick = onOpenDigitalVisitingCard,
                    label = { Text("🪪 डिजिटल UPI विजिटिंग कार्ड") },
                    modifier = Modifier.testTag("qr_preset_visiting_card")
                )
                if (draft.qrContent.isNotBlank()) {
                    FilterChip(
                        selected = false,
                        onClick = { onUpdateQrSticker("", "Scan Me") },
                        label = { Text("Remove QR") },
                        modifier = Modifier.testTag("qr_preset_clear")
                    )
                }
            }

            OutlinedTextField(
                value = draft.qrContent,
                onValueChange = { onUpdateQrSticker(it, draft.qrLabel) },
                label = { Text("QR Link, WhatsApp URL, Menu or UPI ID") },
                placeholder = { Text("https://wa.me/9198... or website link") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qr_content_input")
            )

            if (draft.qrContent.isNotBlank()) {
                OutlinedTextField(
                    value = draft.qrLabel,
                    onValueChange = { onUpdateQrSticker(draft.qrContent, it) },
                    label = { Text("Sticker Caption (e.g. Scan Me, Menu, Order)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_label_input")
                )
                Text(
                    text = "💡 ऊपर पोस्टर पर बने QR स्टीकर को उंगली से खींचकर (Drag) या दो उंगलियों से ज़ूम करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // 4. Moods, Magic Remix, Theme, Font Style, Backdrop & Aspect Ratio Card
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
                    text = strings.styleSection,
                    fontFamily = language.fontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(
                    onClick = onMagicRemix,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("magic_remix_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Surprise Me!", fontWeight = FontWeight.SemiBold)
                }
            }

            // One-Tap Mood / Vibe Presets
            Text(
                text = "Mood & Vibe Presets",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MoodPreset.entries.forEach { mood ->
                    FilterChip(
                        selected = draft.appliedMoodId == mood.id,
                        onClick = { onApplyMoodPreset(mood) },
                        label = { Text("${mood.emoji} ${mood.label}") },
                        modifier = Modifier.testTag("mood_${mood.id}")
                    )
                }
            }

            // Color Theme Swatches
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PosterThemes.all.forEach { theme ->
                    val selected = theme.id == draft.themeId && !draft.isBrandKitApplied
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

            // Text size / readability scale
            Text(
                text = "Text Size (टेक्स्ट साइज़)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosterTextScale.entries.forEach { scaleOpt ->
                    FilterChip(
                        selected = draft.textScale == scaleOpt,
                        onClick = { onUpdateTextScale(scaleOpt) },
                        label = { Text(scaleOpt.label) },
                        modifier = Modifier.testTag("text_scale_${scaleOpt.id}")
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

            // Canvas Size Presets (1:1, 4:5, 9:16 Story, 16:9 Banner, Custom)
            Text(
                text = "Canvas Size & Aspect Ratio",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PosterAspectRatio.entries.forEach { ratio ->
                    val label = if (ratio == PosterAspectRatio.CUSTOM && !hasCustomUltraHdAccess) {
                        "${ratio.label} (Pro)"
                    } else {
                        ratio.label
                    }
                    FilterChip(
                        selected = draft.aspectRatio == ratio,
                        onClick = { onUpdateAspectRatio(ratio) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("ratio_${ratio.id}")
                    )
                }
            }

            if (draft.aspectRatio == PosterAspectRatio.CUSTOM) {
                var widthText by remember { mutableStateOf(draft.customWidthPx.toString()) }
                var heightText by remember { mutableStateOf(draft.customHeightPx.toString()) }

                LaunchedEffect(draft.customWidthPx, draft.customHeightPx) {
                    widthText = draft.customWidthPx.toString()
                    heightText = draft.customHeightPx.toString()
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = widthText,
                            onValueChange = { input ->
                                widthText = input.filter { it.isDigit() }.take(4)
                            },
                            label = { Text("Width (px)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_width_input")
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { input ->
                                heightText = input.filter { it.isDigit() }.take(4)
                            },
                            label = { Text("Height (px)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_height_input")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Supported range: 512 – 2160 px",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                val w = widthText.toIntOrNull() ?: draft.customWidthPx
                                val h = heightText.toIntOrNull() ?: draft.customHeightPx
                                onUpdateCustomDimensions(w, h)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("apply_custom_size_button")
                        ) {
                            Text("Apply Size")
                        }
                    }
                }
            }
        }
    }

    // 5. Festival Particles & Sparkle Effects
    FestivalEffectsAndAnimationCard(
        draft = draft,
        onUpdateAnimationStyle = onUpdateAnimationStyle,
        onUpdateParticleDensity = onUpdateParticleDensity
    )

    // 6. Background Devotional / Celebratory Music & Voice-Over for Video Greetings
    ReelMusicAndVoiceOverCard(
        draft = draft,
        language = language,
        isExportingVideo = isExportingVideo,
        onSelectMusicTrack = onSelectMusicTrack,
        onPickCustomMusic = onPickCustomMusic,
        onUpdateMusicVolume = onUpdateMusicVolume,
        onSelectVoiceOverMode = onSelectVoiceOverMode,
        onUpdateVoiceOverScript = onUpdateVoiceOverScript,
        onSaveVoiceOverAudio = onSaveVoiceOverAudio,
        onShowMessage = onShowMessage,
        onExportVideoWithAudio = onExportAnimatedReel
    )

    Spacer(modifier = Modifier.height(12.dp))
}
