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
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

data class StudioUiState(
    val selectedLanguage: StudioLanguage = StudioLanguage.HINDI,
    val selectedCategory: TemplateCategory? = null,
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
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun openTemplateInEditor(template: PosterTemplate) {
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
                aiTone = defaultTone,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle
            )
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
            it.copy(draft = it.draft.copy(themeId = themeId))
        }
    }

    fun updateFontStyle(fontStyle: PosterFontStyle) {
        _uiState.update {
            it.copy(draft = it.draft.copy(fontStyle = fontStyle))
        }
    }

    fun updateBackdropStyle(backdropStyle: PosterBackdropStyle) {
        _uiState.update {
            it.copy(draft = it.draft.copy(backdropStyle = backdropStyle))
        }
    }

    fun updateAspectRatio(aspectRatio: PosterAspectRatio) {
        _uiState.update {
            it.copy(draft = it.draft.copy(aspectRatio = aspectRatio))
        }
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
                val saveRes = PosterBitmapRenderer.savePngToGallery(
                    context = context,
                    bitmap = bitmap,
                    filenamePrefix = "UtsavBhasha_${state.draft.templateId}"
                )
                bitmap.recycle()
                saveRes
            }
            _uiState.update { current ->
                current.copy(
                    isExporting = false,
                    snackbarMessage = result.fold(
                        onSuccess = { path -> "Saved PNG (${state.draft.aspectRatio.label}): $path" },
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
