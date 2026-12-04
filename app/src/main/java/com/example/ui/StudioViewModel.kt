package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiScenario
import com.example.ai.AiSuggestionService
import com.example.ai.AiTone
import com.example.ai.GeneratedPosterBundle
import com.example.data.StudioPreferences
import com.example.data.StudioPreferencesRepository
import com.example.data.TemplateCatalog
import com.example.export.PosterBitmapRenderer
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.ExportImageFormat
import com.example.model.GalleryFilterCategory
import com.example.model.MoodPreset
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTemplate
import com.example.model.PosterThemes
import com.example.model.SavedPosterDraft
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val sourceLabel: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class ComplianceDocType {
    PRIVACY_POLICY,
    TERMS_OF_USE,
    HELP_SUPPORT
}

private data class PreBrandKitStyleSnapshot(
    val themeId: String,
    val fontStyle: PosterFontStyle,
    val ownerOrShopName: String,
    val phone: String,
    val addressOrTagline: String,
    val photoUri: String?,
    val customPrimaryColorArgb: Long?,
    val customSecondaryColorArgb: Long?,
    val logoPlaceholderLabel: String?,
    val logoPlaceholderIcon: BrandLogoPlaceholderIcon?
)

data class StudioUiState(
    val selectedLanguage: StudioLanguage = StudioLanguage.HINDI,
    val selectedCategory: TemplateCategory? = null,
    val selectedGalleryFilter: GalleryFilterCategory = GalleryFilterCategory.ALL,
    val searchQuery: String = "",
    val draft: PosterDraft = TemplateCatalog.createDraftFromTemplate(
        template = TemplateCatalog.findById("diwali"),
        language = StudioLanguage.HINDI,
        savedName = "",
        savedPhone = "",
        savedAddress = "",
        savedLogoUri = null,
        isProUnlocked = false
    ),
    val hasManualTextEdits: Boolean = false,
    val preferences: StudioPreferences = StudioPreferences(),
    val brandKit: BrandKitProfile = BrandKitProfile(),
    val savedDrafts: List<SavedPosterDraft> = emptyList(),
    val activeSavedDraftId: String? = null,
    val showBrandKitSheet: Boolean = false,
    val selectedExportFormat: ExportImageFormat = ExportImageFormat.PNG,
    val remixCounter: Int = 0,
    val aiTopic: String = "",
    val aiTone: AiTone = AiTone.FESTIVE,
    val aiScenario: AiScenario? = null,
    val aiVariationIndex: Int = 0,
    val generatedBundle: GeneratedPosterBundle? = null,
    val appliedToPoster: Boolean = false,
    val showAiSettingsSheet: Boolean = false,
    val aiUiState: AiUiState = AiUiState.Idle,
    val isExporting: Boolean = false,
    val snackbarMessage: String? = null,
    val showLanguageSheet: Boolean = false,
    val showProUnlockSheet: Boolean = false,
    val activeComplianceDoc: ComplianceDocType? = null
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = StudioPreferencesRepository(application.applicationContext)
    private val aiService = AiSuggestionService()
    private var preBrandKitSnapshot: PreBrandKitStyleSnapshot? = null

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.preferences.collect { prefs ->
                val lang = StudioLanguage.fromCode(prefs.languageCode)
                _uiState.update { current ->
                    val updatedDraft = if (!current.hasManualTextEdits) {
                        val template = TemplateCatalog.findById(current.draft.templateId)
                        val copy = template.copyFor(lang)
                        current.draft.copy(
                            badge = copy.badge,
                            title = copy.title,
                            message = copy.message,
                            ownerOrShopName = prefs.savedShopName.ifBlank { copy.defaultName },
                            phone = prefs.savedPhone.ifBlank { copy.defaultPhone },
                            addressOrTagline = prefs.savedAddress.ifBlank { copy.defaultAddress },
                            photoUri = current.draft.photoUri ?: prefs.savedLogoUri,
                            showWatermark = if (prefs.isProUnlocked) false else current.draft.showWatermark
                        )
                    } else {
                        current.draft.copy(
                            showWatermark = if (prefs.isProUnlocked) current.draft.showWatermark else true
                        )
                    }
                    current.copy(
                        selectedLanguage = lang,
                        preferences = prefs,
                        draft = updatedDraft
                    )
                }
            }
        }
        viewModelScope.launch {
            prefsRepo.brandKit.collect { kit ->
                _uiState.update { current ->
                    current.copy(brandKit = kit)
                }
            }
        }
        viewModelScope.launch {
            prefsRepo.savedDrafts.collect { drafts ->
                _uiState.update { current ->
                    current.copy(savedDrafts = drafts)
                }
            }
        }
    }

    fun selectLanguage(language: StudioLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguageCode(language.code)
        }
        val hadGeneratedBundle = _uiState.value.generatedBundle != null
        _uiState.update { current ->
            val template = TemplateCatalog.findById(current.draft.templateId)
            val copy = template.copyFor(language)
            val prefs = current.preferences
            val nextDraft = if (!current.hasManualTextEdits) {
                current.draft.copy(
                    badge = copy.badge,
                    title = copy.title,
                    message = copy.message,
                    ownerOrShopName = prefs.savedShopName.ifBlank { copy.defaultName },
                    phone = prefs.savedPhone.ifBlank { copy.defaultPhone },
                    addressOrTagline = prefs.savedAddress.ifBlank { copy.defaultAddress }
                )
            } else {
                current.draft
            }
            val scenario = current.aiScenario
            val updatedTopic = if (scenario != null &&
                (current.aiTopic.isBlank() || current.aiTopic == scenario.sampleTopic(current.selectedLanguage))
            ) {
                scenario.sampleTopic(language)
            } else {
                current.aiTopic
            }
            current.copy(
                selectedLanguage = language,
                draft = nextDraft,
                aiTopic = updatedTopic,
                showLanguageSheet = false,
                aiUiState = AiUiState.Idle
            )
        }
        if (hadGeneratedBundle) {
            generateAiBundle(incrementVariation = false)
        }
    }

    fun selectCategory(category: TemplateCategory?) {
        val mapped = when (category) {
            null -> GalleryFilterCategory.ALL
            TemplateCategory.GREETINGS -> GalleryFilterCategory.GREETINGS
            TemplateCategory.FESTIVALS -> GalleryFilterCategory.FESTIVALS
            TemplateCategory.BUSINESS -> GalleryFilterCategory.BUSINESS
            TemplateCategory.INVITATIONS -> GalleryFilterCategory.INVITATIONS
        }
        _uiState.update { it.copy(selectedCategory = category, selectedGalleryFilter = mapped) }
    }

    fun selectGalleryFilter(filter: GalleryFilterCategory) {
        val mappedCat = when (filter) {
            GalleryFilterCategory.GREETINGS -> TemplateCategory.GREETINGS
            GalleryFilterCategory.FESTIVALS -> TemplateCategory.FESTIVALS
            GalleryFilterCategory.BUSINESS -> TemplateCategory.BUSINESS
            GalleryFilterCategory.INVITATIONS -> TemplateCategory.INVITATIONS
            else -> null
        }
        _uiState.update { it.copy(selectedGalleryFilter = filter, selectedCategory = mappedCat) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun resetGalleryFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedGalleryFilter = GalleryFilterCategory.ALL
            )
        }
    }

    fun openTemplateInEditor(template: PosterTemplate) {
        preBrandKitSnapshot = null
        _uiState.update { current ->
            val prefs = current.preferences
            val draft = TemplateCatalog.createDraftFromTemplate(
                template = template,
                language = current.selectedLanguage,
                savedName = prefs.savedShopName,
                savedPhone = prefs.savedPhone,
                savedAddress = prefs.savedAddress,
                savedLogoUri = prefs.savedLogoUri,
                isProUnlocked = prefs.isProUnlocked
            )
            val defaultTone = when (template.category) {
                TemplateCategory.GREETINGS -> AiTone.FRIENDLY
                TemplateCategory.FESTIVALS -> AiTone.FESTIVE
                TemplateCategory.BUSINESS -> AiTone.PROMOTIONAL
                TemplateCategory.INVITATIONS -> AiTone.FORMAL
            }
            current.copy(
                draft = draft,
                hasManualTextEdits = false,
                activeSavedDraftId = null,
                aiTone = defaultTone,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle
            )
        }
    }

    fun openSavedDraft(saved: SavedPosterDraft) {
        preBrandKitSnapshot = null
        val targetLang = StudioLanguage.fromCode(saved.languageCode)
        viewModelScope.launch {
            prefsRepo.setLanguageCode(targetLang.code)
        }
        _uiState.update { current ->
            current.copy(
                selectedLanguage = targetLang,
                draft = saved.draft.copy(
                    showWatermark = if (current.preferences.isProUnlocked) saved.draft.showWatermark else true
                ),
                hasManualTextEdits = true,
                activeSavedDraftId = saved.draftId,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle
            )
        }
    }

    fun saveCurrentDraft() {
        val state = _uiState.value
        val draftId = state.activeSavedDraftId ?: UUID.randomUUID().toString()
        val label = state.draft.title.ifBlank { state.draft.badge }.ifBlank { "Untitled Poster" }
        val entry = SavedPosterDraft(
            draftId = draftId,
            savedTitle = label,
            languageCode = state.selectedLanguage.code,
            updatedAtMillis = System.currentTimeMillis(),
            draft = state.draft
        )
        viewModelScope.launch {
            prefsRepo.upsertSavedDraft(entry)
            _uiState.update {
                it.copy(
                    activeSavedDraftId = draftId,
                    snackbarMessage = "Saved to My Creations: $label"
                )
            }
        }
    }

    fun deleteSavedDraft(draftId: String) {
        viewModelScope.launch {
            prefsRepo.deleteSavedDraft(draftId)
            _uiState.update { current ->
                current.copy(
                    activeSavedDraftId = if (current.activeSavedDraftId == draftId) null else current.activeSavedDraftId,
                    snackbarMessage = "Draft removed from My Creations."
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(title = title), hasManualTextEdits = true)
        }
    }

    fun updateMessage(message: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(message = message), hasManualTextEdits = true)
        }
    }

    fun updateBadge(badge: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(badge = badge), hasManualTextEdits = true)
        }
    }

    fun updateOwnerOrShopName(name: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(ownerOrShopName = name), hasManualTextEdits = true)
        }
    }

    fun updatePhone(phone: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(phone = phone), hasManualTextEdits = true)
        }
    }

    fun updateAddress(address: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(addressOrTagline = address), hasManualTextEdits = true)
        }
    }

    fun updatePhotoUri(uri: String?) {
        _uiState.update {
            it.copy(draft = it.draft.copy(photoUri = uri))
        }
    }

    fun updatePhotoCropMode(mode: PhotoCropMode) {
        _uiState.update {
            it.copy(draft = it.draft.copy(photoCropMode = mode))
        }
    }

    fun updatePhotoShapeMode(mode: PhotoShapeMode) {
        _uiState.update {
            it.copy(draft = it.draft.copy(photoShapeMode = mode))
        }
    }

    fun updateTheme(themeId: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    themeId = themeId,
                    customPrimaryColorArgb = null,
                    customSecondaryColorArgb = null,
                    appliedMoodId = null,
                    isBrandKitApplied = false,
                    logoPlaceholderLabel = null,
                    logoPlaceholderIcon = null
                )
            )
        }
    }

    fun updateFontStyle(fontStyle: PosterFontStyle) {
        _uiState.update {
            it.copy(draft = it.draft.copy(fontStyle = fontStyle, appliedMoodId = null))
        }
    }

    fun updateBackdropStyle(backdropStyle: PosterBackdropStyle) {
        _uiState.update {
            it.copy(draft = it.draft.copy(backdropStyle = backdropStyle, appliedMoodId = null))
        }
    }

    fun updateAspectRatio(aspectRatio: PosterAspectRatio) {
        _uiState.update {
            it.copy(draft = it.draft.copy(aspectRatio = aspectRatio))
        }
    }

    fun updateCustomDimensions(widthPx: Int, heightPx: Int) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    aspectRatio = PosterAspectRatio.CUSTOM,
                    customWidthPx = widthPx.coerceIn(512, 2160),
                    customHeightPx = heightPx.coerceIn(512, 2160)
                )
            )
        }
    }

    fun selectExportFormat(format: ExportImageFormat) {
        _uiState.update { it.copy(selectedExportFormat = format) }
    }

    fun applyMoodPreset(mood: MoodPreset) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    themeId = mood.themeId,
                    fontStyle = mood.fontStyle,
                    backdropStyle = mood.backdropStyle,
                    photoShapeMode = mood.photoShapeMode,
                    customPrimaryColorArgb = null,
                    customSecondaryColorArgb = null,
                    appliedMoodId = mood.id,
                    isBrandKitApplied = false,
                    logoPlaceholderLabel = null,
                    logoPlaceholderIcon = null
                ),
                snackbarMessage = "${mood.emoji} ${mood.label} vibe applied!"
            )
        }
    }

    fun magicRemix() {
        _uiState.update { current ->
            val nextCount = current.remixCounter + 1
            val themes = PosterThemes.all
            val currentIdx = themes.indexOfFirst { it.id == current.draft.themeId }.coerceAtLeast(0)
            val nextTheme = themes[(currentIdx + 1 + (nextCount % 2)) % themes.size]
            val backdrops = PosterBackdropStyle.entries
            val nextBackdrop = backdrops[(backdrops.indexOf(current.draft.backdropStyle) + 1) % backdrops.size]
            val nextFont = if (current.draft.fontStyle == PosterFontStyle.CLASSIC) {
                PosterFontStyle.MODERN_BOLD
            } else {
                PosterFontStyle.CLASSIC
            }
            val nextShape = if (current.draft.photoShapeMode == PhotoShapeMode.CIRCLE) {
                PhotoShapeMode.ROUNDED
            } else {
                PhotoShapeMode.CIRCLE
            }
            current.copy(
                remixCounter = nextCount,
                draft = current.draft.copy(
                    themeId = nextTheme.id,
                    fontStyle = nextFont,
                    backdropStyle = nextBackdrop,
                    photoShapeMode = nextShape,
                    customPrimaryColorArgb = null,
                    customSecondaryColorArgb = null,
                    appliedMoodId = null,
                    isBrandKitApplied = false,
                    logoPlaceholderLabel = null,
                    logoPlaceholderIcon = null
                ),
                snackbarMessage = "✨ Magic Remix #${nextCount}: ${nextTheme.name} + ${nextBackdrop.label}"
            )
        }
    }

    fun setBrandKitSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showBrandKitSheet = visible) }
    }

    fun saveBrandKit(profile: BrandKitProfile, applyNow: Boolean = false) {
        viewModelScope.launch {
            prefsRepo.saveBrandKit(profile)
            _uiState.update { current ->
                val nextDraft = if (applyNow || current.draft.isBrandKitApplied) {
                    applyKitToDraft(current.draft, profile)
                } else {
                    current.draft
                }
                current.copy(
                    brandKit = profile,
                    draft = nextDraft,
                    hasManualTextEdits = if (applyNow) true else current.hasManualTextEdits,
                    showBrandKitSheet = false,
                    snackbarMessage = if (applyNow) {
                        "Brand Kit saved & applied to poster!"
                    } else {
                        "Brand Kit settings saved!"
                    }
                )
            }
        }
    }

    fun toggleApplyBrandKit(apply: Boolean) {
        val current = _uiState.value
        val kit = current.brandKit
        if (apply) {
            preBrandKitSnapshot = PreBrandKitStyleSnapshot(
                themeId = current.draft.themeId,
                fontStyle = current.draft.fontStyle,
                ownerOrShopName = current.draft.ownerOrShopName,
                phone = current.draft.phone,
                addressOrTagline = current.draft.addressOrTagline,
                photoUri = current.draft.photoUri,
                customPrimaryColorArgb = current.draft.customPrimaryColorArgb,
                customSecondaryColorArgb = current.draft.customSecondaryColorArgb,
                logoPlaceholderLabel = current.draft.logoPlaceholderLabel,
                logoPlaceholderIcon = current.draft.logoPlaceholderIcon
            )
            _uiState.update { state ->
                state.copy(
                    draft = applyKitToDraft(state.draft, kit),
                    hasManualTextEdits = true,
                    snackbarMessage = if (kit.isConfigured) {
                        "Brand Kit applied to poster!"
                    } else {
                        "Brand colors & logo placeholder applied!"
                    }
                )
            }
        } else {
            val snap = preBrandKitSnapshot
            _uiState.update { state ->
                val reverted = if (snap != null) {
                    state.draft.copy(
                        themeId = snap.themeId,
                        fontStyle = snap.fontStyle,
                        ownerOrShopName = snap.ownerOrShopName,
                        phone = snap.phone,
                        addressOrTagline = snap.addressOrTagline,
                        photoUri = snap.photoUri,
                        customPrimaryColorArgb = snap.customPrimaryColorArgb,
                        customSecondaryColorArgb = snap.customSecondaryColorArgb,
                        logoPlaceholderLabel = snap.logoPlaceholderLabel,
                        logoPlaceholderIcon = snap.logoPlaceholderIcon,
                        isBrandKitApplied = false
                    )
                } else {
                    state.draft.copy(
                        customPrimaryColorArgb = null,
                        customSecondaryColorArgb = null,
                        logoPlaceholderLabel = null,
                        logoPlaceholderIcon = null,
                        isBrandKitApplied = false
                    )
                }
                state.copy(
                    draft = reverted,
                    snackbarMessage = "Template styling restored."
                )
            }
        }
    }

    private fun applyKitToDraft(draft: PosterDraft, kit: BrandKitProfile): PosterDraft {
        val resolvedPhotoUri = kit.logoUri ?: draft.photoUri
        val showPlaceholder = resolvedPhotoUri.isNullOrBlank() && kit.useLogoPlaceholderWhenEmpty
        return draft.copy(
            ownerOrShopName = kit.brandName.ifBlank { draft.ownerOrShopName },
            phone = kit.phone.ifBlank { draft.phone },
            addressOrTagline = kit.addressOrTagline.ifBlank { draft.addressOrTagline },
            photoUri = resolvedPhotoUri,
            fontStyle = kit.preferredFontStyle,
            customPrimaryColorArgb = kit.primaryColorArgb,
            customSecondaryColorArgb = kit.secondaryColorArgb,
            appliedMoodId = null,
            isBrandKitApplied = true,
            logoPlaceholderLabel = if (showPlaceholder) kit.resolvedPlaceholderMonogram() else null,
            logoPlaceholderIcon = if (showPlaceholder) kit.logoPlaceholderIcon else null
        )
    }

    fun toggleWatermark(desiredShow: Boolean) {
        val current = _uiState.value
        if (!desiredShow && !current.preferences.isProUnlocked) {
            _uiState.update { it.copy(showProUnlockSheet = true) }
            return
        }
        _uiState.update { it.copy(draft = it.draft.copy(showWatermark = desiredShow)) }
    }

    fun updateAiTopic(topic: String) {
        _uiState.update { it.copy(aiTopic = topic) }
    }

    fun selectAiTone(tone: AiTone) {
        _uiState.update { it.copy(aiTone = tone) }
    }

    fun selectAiScenario(scenario: AiScenario) {
        _uiState.update { current ->
            current.copy(
                aiScenario = scenario,
                aiTopic = scenario.sampleTopic(current.selectedLanguage),
                aiTone = scenario.defaultTone,
                aiVariationIndex = 0
            )
        }
        generateAiBundle(incrementVariation = false)
    }

    fun generateAiBundle(incrementVariation: Boolean) {
        val snapshot = _uiState.value
        val nextVariation = if (incrementVariation || snapshot.generatedBundle != null) {
            snapshot.aiVariationIndex + 1
        } else {
            0
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    aiUiState = AiUiState.Loading,
                    aiVariationIndex = nextVariation
                )
            }
            val bundle = aiService.generatePosterBundle(
                topic = snapshot.aiTopic,
                language = snapshot.selectedLanguage,
                tone = snapshot.aiTone,
                category = snapshot.aiScenario?.defaultCategory ?: snapshot.draft.category,
                shopOrOwnerName = snapshot.draft.ownerOrShopName,
                variationIndex = nextVariation,
                customApiKey = snapshot.preferences.customGeminiApiKey,
                preferredModel = snapshot.preferences.preferredGeminiModel,
                useFirebaseCloudAi = snapshot.preferences.useFirebaseCloudAi
            )
            _uiState.update { current ->
                current.copy(
                    generatedBundle = bundle,
                    appliedToPoster = false,
                    aiUiState = AiUiState.Success(bundle.sourceLabel)
                )
            }
        }
    }

    fun applyGeneratedBundleToPoster() {
        val bundle = _uiState.value.generatedBundle ?: return
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    title = bundle.headline,
                    message = bundle.subline
                ),
                hasManualTextEdits = true,
                appliedToPoster = true,
                snackbarMessage = "Headline & sub-line applied to poster!"
            )
        }
    }

    fun setAiSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showAiSettingsSheet = visible) }
    }

    fun saveAiSettings(
        apiKey: String,
        modelName: String,
        useFirebaseCloudAi: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.saveAiSettings(
                apiKey = apiKey,
                modelName = modelName,
                useFirebaseCloudAi = useFirebaseCloudAi
            )
            _uiState.update {
                it.copy(
                    showAiSettingsSheet = false,
                    snackbarMessage = when {
                        apiKey.isNotBlank() -> "Gemini API settings saved (${modelName.ifBlank { "gemini-3.8-flash" }})."
                        useFirebaseCloudAi -> "Firebase Cloud AI mode enabled."
                        else -> "Using Built-in Smart AI mode (Zero-Cost)."
                    }
                )
            }
        }
    }

    fun saveCurrentShopBranding() {
        val draft = _uiState.value.draft
        viewModelScope.launch {
            prefsRepo.saveShopBranding(
                shopName = draft.ownerOrShopName,
                phone = draft.phone,
                address = draft.addressOrTagline,
                logoUri = draft.photoUri
            )
            _uiState.update {
                it.copy(snackbarMessage = "Shop name, phone & logo saved for all templates!")
            }
        }
    }

    fun exportPng(context: Context) {
        exportPoster(context, ExportImageFormat.PNG)
    }

    fun exportPoster(
        context: Context,
        format: ExportImageFormat = _uiState.value.selectedExportFormat
    ) {
        val state = _uiState.value
        if (state.isExporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = withContext(Dispatchers.IO) {
                val bitmap = PosterBitmapRenderer.renderHighResBitmap(
                    context = context,
                    draft = state.draft,
                    language = state.selectedLanguage
                )
                val saveRes = PosterBitmapRenderer.saveImageToGallery(
                    context = context,
                    bitmap = bitmap,
                    filenamePrefix = "UtsavBhasha_${state.draft.templateId}",
                    format = format
                )
                bitmap.recycle()
                saveRes
            }
            _uiState.update { current ->
                current.copy(
                    isExporting = false,
                    snackbarMessage = result.fold(
                        onSuccess = { path ->
                            "Saved ${format.label} (${state.draft.resolvedDimensionsLabel()}): $path"
                        },
                        onFailure = { err -> "Save failed: ${err.localizedMessage ?: "Unknown error"}" }
                    )
                )
            }
        }
    }

    fun shareOnWhatsapp(context: Context) {
        sharePoster(context, PosterBitmapRenderer.ShareTarget.WHATSAPP)
    }

    fun sharePoster(
        context: Context,
        target: PosterBitmapRenderer.ShareTarget
    ) {
        val state = _uiState.value
        if (state.isExporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = withContext(Dispatchers.IO) {
                val bitmap = PosterBitmapRenderer.renderHighResBitmap(
                    context = context,
                    draft = state.draft,
                    language = state.selectedLanguage
                )
                val aiCaption = if (state.generatedBundle != null && state.appliedToPoster) {
                    state.generatedBundle.whatsappCaption
                } else {
                    null
                }
                val caption = PosterBitmapRenderer.buildShareCaption(
                    draft = state.draft,
                    aiWhatsappCaption = aiCaption
                )
                val shareRes = withContext(Dispatchers.Main) {
                    PosterBitmapRenderer.sharePoster(
                        context = context,
                        bitmap = bitmap,
                        caption = caption,
                        title = state.draft.title,
                        target = target
                    )
                }
                bitmap.recycle()
                shareRes
            }
            _uiState.update { current ->
                current.copy(
                    isExporting = false,
                    snackbarMessage = result.fold(
                        onSuccess = { outcome -> outcome.statusMessage },
                        onFailure = { err ->
                            "Share failed: ${err.localizedMessage ?: "No compatible app found"}"
                        }
                    )
                )
            }
        }
    }

    fun setLanguageSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showLanguageSheet = visible) }
    }

    fun setProUnlockSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showProUnlockSheet = visible) }
    }

    fun openComplianceDoc(docType: ComplianceDocType?) {
        _uiState.update { it.copy(activeComplianceDoc = docType) }
    }

    fun saveUpiDetails(upiId: String, merchantName: String) {
        viewModelScope.launch {
            prefsRepo.updateUpiDetails(upiId, merchantName)
            _uiState.update { it.copy(snackbarMessage = "UPI details updated.") }
        }
    }

    fun unlockProWithPasscode(code: String): Boolean {
        val normalized = code.trim().uppercase()
        val validCodes = setOf("UTSAVPRO", "2026", "UTSAV2026", "PRO199")
        return if (normalized in validCodes) {
            setProUnlocked(true)
            true
        } else {
            false
        }
    }

    fun setProUnlocked(unlocked: Boolean) {
        viewModelScope.launch {
            prefsRepo.setProUnlocked(unlocked)
            _uiState.update { current ->
                current.copy(
                    draft = current.draft.copy(showWatermark = !unlocked),
                    snackbarMessage = if (unlocked) {
                        "Pro Unlocked! Watermark removed for all exports."
                    } else {
                        "Switched to Free mode (watermark enabled)."
                    }
                )
            }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
