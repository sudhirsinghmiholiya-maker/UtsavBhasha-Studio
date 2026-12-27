package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.billing.OccasionReminderScheduler
import com.example.billing.PlanNotificationHelper
import com.example.ai.AiScenario
import com.example.ai.AiSuggestionService
import com.example.ai.AiTone
import com.example.ai.BuiltInAiEngine
import com.example.ai.GeneratedPosterBundle
import com.example.ai.IndianQuickPreset
import com.example.ai.IndianQuickPresets
import com.example.billing.RecurringMandateRecord
import com.example.billing.SubscriptionManager
import com.example.data.FirestoreUserSyncRepository
import com.example.data.StudioPreferences
import com.example.data.StudioPreferencesRepository
import com.example.data.TemplateCatalog
import com.example.data.UpcomingFestivalCalendar
import com.example.data.UserAccountDoc
import com.example.export.PosterBitmapRenderer
import com.example.export.PosterVideoExporter
import com.example.export.VideoExportOutcome
import com.example.media.BackgroundRemoverHelper
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminGlobalConfigState
import com.example.model.AdminLiveAnalyticsState
import com.example.model.BillingCycle
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.ExportImageFormat
import com.example.model.GalleryFilterCategory
import com.example.model.MerchantUpiConfig
import com.example.model.MoodPreset
import com.example.model.ParticleDensity
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAnimationStyle
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTemplate
import com.example.model.PosterTextScale
import com.example.model.PosterThemes
import com.example.model.PricingRegion
import com.example.model.ProductOfferItem
import com.example.model.ProductRateCardPreset
import com.example.model.ReelMusicTrack
import com.example.model.SavedPosterDraft
import com.example.model.ShopBusinessType
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.example.model.VoiceOverMode
import com.example.ui.components.BulkPosterItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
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
    REFUND_CANCELLATION,
    DIGITAL_DELIVERY,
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
    val savedBrandProfiles: List<BrandKitProfile> = emptyList(),
    val selectedShopType: ShopBusinessType? = null,
    val savedDrafts: List<SavedPosterDraft> = emptyList(),
    val activeSavedDraftId: String? = null,
    val showBrandKitSheet: Boolean = false,
    val selectedExportFormat: ExportImageFormat = ExportImageFormat.PNG,
    val remixCounter: Int = 0,
    val aiTopic: String = "",
    val aiTone: AiTone = AiTone.FESTIVE,
    val aiScenario: AiScenario? = null,
    val selectedQuickPresetId: String? = null,
    val aiVariationIndex: Int = 0,
    val generatedBundle: GeneratedPosterBundle? = null,
    val appliedToPoster: Boolean = false,
    val showAiSettingsSheet: Boolean = false,
    val aiUiState: AiUiState = AiUiState.Idle,
    val isRemovingBackground: Boolean = false,
    val isExporting: Boolean = false,
    val isExportingVideo: Boolean = false,
    val lastExportedVideoFile: File? = null,
    val lastExportVideoOutcome: VideoExportOutcome? = null,
    val isBulkExporting: Boolean = false,
    val snackbarMessage: String? = null,
    val showLanguageSheet: Boolean = false,
    val showProUnlockSheet: Boolean = false,
    val showBulkCreateDialog: Boolean = false,
    val bulkCreatePresetOverride: List<String>? = null,
    val showWelcomeGreeting: Boolean = true,
    val selectedBillingCycle: BillingCycle = BillingCycle.THREE_MONTHS,
    val selectedPricingRegion: PricingRegion? = null,
    val planActivatedNotice: ActiveSubscriptionState? = null,
    val pendingPlanMandate: PendingPlanMandate? = null,
    val activeComplianceDoc: ComplianceDocType? = null,
    val mandateLedger: List<RecurringMandateRecord> = emptyList(),
    val userAccount: UserAccountDoc? = null,
    val cloudSyncError: String? = null,
    val globalAppConfig: AdminGlobalConfigState = AdminGlobalConfigState(),
    val adminLiveAnalytics: AdminLiveAnalyticsState = AdminLiveAnalyticsState(),
    val isSavingAdminConfig: Boolean = false
)

data class PendingPlanMandate(
    val tier: SubscriptionPlanTier,
    val cycle: BillingCycle,
    val region: PricingRegion = PricingRegion.INDIA_INR
)

internal data class RemixRecipe(
    val themeId: String,
    val backdropStyle: PosterBackdropStyle,
    val fontStyle: PosterFontStyle,
    val photoShapeMode: PhotoShapeMode
)

internal val curatedRemixRecipes = listOf(
    RemixRecipe("kumkum_gold", PosterBackdropStyle.FESTIVE_BANNER, PosterFontStyle.CLASSIC, PhotoShapeMode.GOLDEN_ROUND),
    RemixRecipe("peacock_teal", PosterBackdropStyle.MANDALA_FRAME, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.ROUNDED),
    RemixRecipe("marigold_saffron", PosterBackdropStyle.FESTIVE_BANNER, PosterFontStyle.CLASSIC, PhotoShapeMode.CIRCLE),
    RemixRecipe("midnight_diya", PosterBackdropStyle.MANDALA_FRAME, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.DIYA_GLOW),
    RemixRecipe("ivory_temple", PosterBackdropStyle.MANDALA_FRAME, PosterFontStyle.CLASSIC, PhotoShapeMode.ARCH_TEMPLE),
    RemixRecipe("gulal_rose", PosterBackdropStyle.FESTIVE_BANNER, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.CIRCLE),
    RemixRecipe("minimal_slate", PosterBackdropStyle.MINIMAL_BORDER, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.ROUNDED),
    RemixRecipe("bold_desi", PosterBackdropStyle.FESTIVE_BANNER, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.GOLDEN_ORNAMENTAL),
    RemixRecipe("neon_pop", PosterBackdropStyle.MINIMAL_BORDER, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.DIYA_GLOW),
    RemixRecipe("emerald_gold", PosterBackdropStyle.MANDALA_FRAME, PosterFontStyle.CLASSIC, PhotoShapeMode.ARCH_TEMPLE),
    RemixRecipe("turquoise_festive", PosterBackdropStyle.MINIMAL_BORDER, PosterFontStyle.MODERN_BOLD, PhotoShapeMode.ROUNDED),
    RemixRecipe("velvet_crimson", PosterBackdropStyle.FESTIVE_BANNER, PosterFontStyle.CLASSIC, PhotoShapeMode.GOLDEN_ROUND)
)

class StudioViewModel @JvmOverloads constructor(
    application: Application,
    private val currentUserId: String = "",
    private val firestoreSyncRepo: FirestoreUserSyncRepository? = null
) : AndroidViewModel(application) {
    private val prefsRepo = StudioPreferencesRepository(application.applicationContext)
    private val subscriptionManager = SubscriptionManager(prefsRepo)
    private val aiService = AiSuggestionService()
    private var preBrandKitSnapshot: PreBrandKitStyleSnapshot? = null

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.syncSessionOwner(currentUserId)
            subscriptionManager.syncDueMandates()
            if (currentUserId.isNotBlank() && firestoreSyncRepo != null) {
                startCloudSyncObservers(currentUserId, firestoreSyncRepo)
            }
        }
        viewModelScope.launch {
            subscriptionManager.mandateLedger.collect { ledger ->
                _uiState.update { current ->
                    current.copy(mandateLedger = ledger)
                }
            }
        }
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
                            ownerOrShopName = prefs.savedShopName.ifBlank {
                                if (current.draft.isBrandKitApplied && current.brandKit.brandName.isNotBlank()) {
                                    current.brandKit.brandName
                                } else {
                                    copy.defaultName
                                }
                            },
                            phone = prefs.savedPhone.ifBlank {
                                if (current.draft.isBrandKitApplied && current.brandKit.phone.isNotBlank()) {
                                    current.brandKit.phone
                                } else {
                                    copy.defaultPhone
                                }
                            },
                            addressOrTagline = prefs.savedAddress.ifBlank {
                                if (current.draft.isBrandKitApplied && current.brandKit.addressOrTagline.isNotBlank()) {
                                    current.brandKit.addressOrTagline
                                } else {
                                    copy.defaultAddress
                                }
                            },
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
            prefsRepo.savedBrandProfiles.collect { profiles ->
                _uiState.update { current ->
                    current.copy(savedBrandProfiles = profiles)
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

    private fun startCloudSyncObservers(
        uid: String,
        syncRepo: FirestoreUserSyncRepository
    ) {
        viewModelScope.launch {
            val user = runCatching { Firebase.auth.currentUser }.getOrNull()
            val regRes = syncRepo.ensureUserRegistered(
                displayName = user?.displayName.orEmpty(),
                email = user?.email.orEmpty(),
                preferredLanguage = _uiState.value.selectedLanguage.code
            )
            regRes.exceptionOrNull()?.let { err ->
                _uiState.update { it.copy(cloudSyncError = err.localizedMessage ?: "Cloud registration failed") }
            }
        }
        viewModelScope.launch {
            syncRepo.observeUserAccount(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(
                            cloudSyncError = firestoreError?.localizedMessage
                                ?: error.localizedMessage
                                ?: "Cloud account sync unavailable"
                        )
                    }
                }
                .collect { account ->
                    if (account != null) {
                        _uiState.update { it.copy(userAccount = account, cloudSyncError = null) }
                        val localPrefs = _uiState.value.preferences
                        val mergedShop = localPrefs.savedShopName.ifBlank { account.shopName }
                        val mergedPhone = localPrefs.savedPhone.ifBlank { account.phoneNumber }
                        val mergedAddress = localPrefs.savedAddress.ifBlank { account.address }
                        if (mergedShop != localPrefs.savedShopName ||
                            mergedPhone != localPrefs.savedPhone ||
                            mergedAddress != localPrefs.savedAddress
                        ) {
                            prefsRepo.saveShopBranding(
                                shopName = mergedShop,
                                phone = mergedPhone,
                                address = mergedAddress,
                                logoUri = localPrefs.savedLogoUri
                            )
                        }
                        val cloudSub = account.toActiveSubscriptionState()
                        val now = System.currentTimeMillis()
                        val localSub = prefsRepo.preferences.first().activeSubscription
                        val activeReferralExpiry = if (localSub.isReferralProActive(now)) localSub.referralBonusExpiryMillis else 0L
                        val activeReferralCount = if (localSub.isReferralProActive(now)) localSub.referralSharesCount else 0
                        val isCloudPaidActive = cloudSub.activeTier != SubscriptionPlanTier.FREE &&
                            cloudSub.currentPeriodEndMillis > now &&
                            cloudSub.isProAccessActive(now)
                        if (isCloudPaidActive) {
                            val mergedCloudSub = cloudSub.copy(
                                referralBonusExpiryMillis = maxOf(cloudSub.referralBonusExpiryMillis, activeReferralExpiry),
                                referralSharesCount = maxOf(cloudSub.referralSharesCount, activeReferralCount)
                            )
                            if (localSub.activeTier != mergedCloudSub.activeTier ||
                                localSub.currentPeriodEndMillis != mergedCloudSub.currentPeriodEndMillis
                            ) {
                                prefsRepo.saveSubscription(mergedCloudSub)
                            }
                        } else if (localSub.activeTier != SubscriptionPlanTier.FREE ||
                            (localPrefs.isProUnlocked && activeReferralExpiry == 0L)
                        ) {
                            prefsRepo.saveSubscription(
                                ActiveSubscriptionState(
                                    referralBonusExpiryMillis = activeReferralExpiry,
                                    referralSharesCount = activeReferralCount
                                )
                            )
                        }
                    }
                }
        }
        viewModelScope.launch {
            syncRepo.observeBrandProfiles(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(
                            cloudSyncError = firestoreError?.localizedMessage
                                ?: error.localizedMessage
                                ?: "Brand profiles sync unavailable"
                        )
                    }
                }
                .collect { cloudProfiles ->
                    if (cloudProfiles.isNotEmpty() && _uiState.value.savedBrandProfiles.isEmpty()) {
                        val sub = _uiState.value.preferences.activeSubscription
                        val matrixMulti = _uiState.value.globalAppConfig.parsedPlanFeatureMatrix()
                            .isFeatureEnabled(
                                if (sub.isProAccessActive()) sub.activeTier else SubscriptionPlanTier.FREE,
                                com.example.model.PlanFeatureFlag.MULTI_BRAND
                            )
                        val maxProfiles = if (matrixMulti) 4 else 1
                        cloudProfiles.take(maxProfiles).reversed().forEach { profile ->
                            prefsRepo.saveBrandKit(profile, maxProfiles = maxProfiles)
                        }
                    }
                }
        }
        viewModelScope.launch {
            syncRepo.observeSavedDrafts(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(
                            cloudSyncError = firestoreError?.localizedMessage
                                ?: error.localizedMessage
                                ?: "Saved drafts sync unavailable"
                        )
                    }
                }
                .collect { cloudDrafts ->
                    if (cloudDrafts.isNotEmpty()) {
                        val localIds = _uiState.value.savedDrafts.map { it.draftId }.toSet()
                        cloudDrafts
                            .filter { it.draftId !in localIds }
                            .forEach { cloudDraft ->
                                prefsRepo.upsertSavedDraft(cloudDraft)
                            }
                    }
                }
        }
        viewModelScope.launch {
            syncRepo.observeGlobalAppConfig()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { config ->
                    _uiState.update { it.copy(globalAppConfig = config) }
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
            val prevTemplateCopy = template.copyFor(current.selectedLanguage)
            val prefs = current.preferences
            val activePreset = current.selectedQuickPresetId?.let { id ->
                IndianQuickPresets.allPresets.firstOrNull { it.id == id }
            }
            val prevPresetCopy = activePreset?.copyFor(current.selectedLanguage)
            val matchesActivePresetCopy = prevPresetCopy != null &&
                current.draft.badge == prevPresetCopy.badge &&
                current.draft.title == prevPresetCopy.headline &&
                current.draft.message == prevPresetCopy.message
            val matchesPreviousTemplateCopy =
                current.draft.badge == prevTemplateCopy.badge &&
                    current.draft.title == prevTemplateCopy.title &&
                    current.draft.message == prevTemplateCopy.message

            val nextDraft = when {
                matchesActivePresetCopy -> {
                    val localizedPreset = activePreset.copyFor(language)
                    current.draft.copy(
                        badge = localizedPreset.badge,
                        title = localizedPreset.headline,
                        message = localizedPreset.message
                    )
                }

                !current.hasManualTextEdits || matchesPreviousTemplateCopy -> current.draft.copy(
                    badge = copy.badge,
                    title = copy.title,
                    message = copy.message,
                    ownerOrShopName = prefs.savedShopName.ifBlank {
                        if (current.draft.isBrandKitApplied && current.brandKit.brandName.isNotBlank()) {
                            current.brandKit.brandName
                        } else if (current.draft.ownerOrShopName.isBlank() || current.draft.ownerOrShopName == prevTemplateCopy.defaultName) {
                            copy.defaultName
                        } else {
                            current.draft.ownerOrShopName
                        }
                    },
                    phone = prefs.savedPhone.ifBlank {
                        if (current.draft.isBrandKitApplied && current.brandKit.phone.isNotBlank()) {
                            current.brandKit.phone
                        } else if (current.draft.phone == prevTemplateCopy.defaultPhone) {
                            copy.defaultPhone
                        } else {
                            current.draft.phone
                        }
                    },
                    addressOrTagline = prefs.savedAddress.ifBlank {
                        if (current.draft.isBrandKitApplied && current.brandKit.addressOrTagline.isNotBlank()) {
                            current.brandKit.addressOrTagline
                        } else if (current.draft.addressOrTagline.isBlank() || current.draft.addressOrTagline == prevTemplateCopy.defaultAddress) {
                            copy.defaultAddress
                        } else {
                            current.draft.addressOrTagline
                        }
                    }
                )

                else -> current.draft
            }
            val scenario = current.aiScenario
            val updatedTopic = when {
                matchesActivePresetCopy -> activePreset.copyFor(language).topic
                scenario != null &&
                    (current.aiTopic.isBlank() || current.aiTopic == scenario.sampleTopic(current.selectedLanguage)) ->
                    scenario.sampleTopic(language)
                else -> current.aiTopic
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

    fun convertActiveTemplateToLanguage(targetLanguage: StudioLanguage = _uiState.value.selectedLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguageCode(targetLanguage.code)
        }
        _uiState.update { current ->
            val template = TemplateCatalog.findById(current.draft.templateId)
            val copy = template.copyFor(targetLanguage)
            val prevTemplateCopy = template.copyFor(current.selectedLanguage)
            val prefs = current.preferences
            val activePreset = current.selectedQuickPresetId?.let { id ->
                IndianQuickPresets.allPresets.firstOrNull { it.id == id }
            }

            val resolvedBadge: String
            val resolvedTitle: String
            val resolvedMessage: String
            if (activePreset != null) {
                val pCopy = activePreset.copyFor(targetLanguage)
                resolvedBadge = pCopy.badge
                resolvedTitle = pCopy.headline
                resolvedMessage = pCopy.message
            } else {
                resolvedBadge = copy.badge
                resolvedTitle = copy.title
                resolvedMessage = copy.message
            }

            val updatedDraft = current.draft.copy(
                badge = resolvedBadge,
                title = resolvedTitle,
                message = resolvedMessage,
                ownerOrShopName = prefs.savedShopName.ifBlank {
                    if (current.draft.isBrandKitApplied && current.brandKit.brandName.isNotBlank()) {
                        current.brandKit.brandName
                    } else if (current.draft.ownerOrShopName.isBlank() || current.draft.ownerOrShopName == prevTemplateCopy.defaultName) {
                        copy.defaultName
                    } else {
                        current.draft.ownerOrShopName
                    }
                },
                phone = prefs.savedPhone.ifBlank {
                    if (current.draft.isBrandKitApplied && current.brandKit.phone.isNotBlank()) {
                        current.brandKit.phone
                    } else if (current.draft.phone == prevTemplateCopy.defaultPhone) {
                        copy.defaultPhone
                    } else {
                        current.draft.phone
                    }
                },
                addressOrTagline = prefs.savedAddress.ifBlank {
                    if (current.draft.isBrandKitApplied && current.brandKit.addressOrTagline.isNotBlank()) {
                        current.brandKit.addressOrTagline
                    } else if (current.draft.addressOrTagline.isBlank() || current.draft.addressOrTagline == prevTemplateCopy.defaultAddress) {
                        copy.defaultAddress
                    } else {
                        current.draft.addressOrTagline
                    }
                }
            )
            current.copy(
                selectedLanguage = targetLanguage,
                draft = updatedDraft,
                hasManualTextEdits = false,
                snackbarMessage = "पोस्टर ${targetLanguage.nativeName} में कन्वर्ट हो गया ✓"
            )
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

    fun openTemplateById(templateId: String) {
        val template = TemplateCatalog.findById(templateId)
        openTemplateInEditor(template)
    }

    fun selectShopTypeAndOpenSuggestedTemplate(shopType: ShopBusinessType) {
        val template = TemplateCatalog.findById(shopType.suggestedTemplateId)
        openTemplateInEditor(template)
        _uiState.update { current ->
            current.copy(
                selectedShopType = shopType,
                draft = current.draft.copy(
                    offerStamp = current.draft.offerStamp.ifBlank { shopType.suggestedOfferStamp },
                    ctaBannerText = current.draft.ctaBannerText.ifBlank { shopType.suggestedCta }
                ),
                snackbarMessage = "${shopType.emoji} ${shopType.hindiLabel} टेम्पलेट तैयार!"
            )
        }
    }

    fun openTemplateInEditor(template: PosterTemplate) {
        preBrandKitSnapshot = null
        _uiState.update { current ->
            val prefs = current.preferences
            val baseDraft = TemplateCatalog.createDraftFromTemplate(
                template = template,
                language = current.selectedLanguage,
                savedName = prefs.savedShopName,
                savedPhone = prefs.savedPhone,
                savedAddress = prefs.savedAddress,
                savedLogoUri = prefs.savedLogoUri,
                isProUnlocked = prefs.isProUnlocked
            )
            val draft = if (template.id == "flash_sale_offer") {
                baseDraft.copy(offerStamp = "20% OFF")
            } else {
                baseDraft
            }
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
                selectedQuickPresetId = null,
                aiTone = defaultTone,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle,
                lastExportedVideoFile = null
            )
        }
    }

    fun openDraftInEditor(readyDraft: PosterDraft) {
        preBrandKitSnapshot = null
        _uiState.update { current ->
            val prefs = current.preferences
            current.copy(
                draft = readyDraft.copy(
                    showWatermark = !prefs.isProUnlocked
                ),
                hasManualTextEdits = false,
                activeSavedDraftId = null,
                selectedQuickPresetId = null,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle,
                lastExportedVideoFile = null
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
                selectedQuickPresetId = null,
                generatedBundle = null,
                appliedToPoster = false,
                aiUiState = AiUiState.Idle
            )
        }
    }

    fun saveCurrentDraft() {
        val state = _uiState.value
        val sub = state.preferences.activeSubscription
        val matrixMulti = state.globalAppConfig.parsedPlanFeatureMatrix()
            .isFeatureEnabled(
                if (sub.isProAccessActive()) sub.activeTier else SubscriptionPlanTier.FREE,
                com.example.model.PlanFeatureFlag.MULTI_BRAND
            )
        val maxDrafts = when {
            matrixMulti -> Int.MAX_VALUE
            sub.activeTier == SubscriptionPlanTier.STARTER && sub.isProAccessActive() -> 10
            else -> 3
        }
        if (state.activeSavedDraftId == null && state.savedDrafts.size >= maxDrafts) {
            _uiState.update {
                it.copy(
                    showProUnlockSheet = true,
                    snackbarMessage = "आपके प्लान में $maxDrafts Saved Drafts की सीमा पूरी हो गई — अनलिमिटेड Drafts के लिए Standard (₹159+) चुनें!"
                )
            }
            return
        }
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
            val syncRes = firestoreSyncRepo?.upsertSavedDraft(entry)
            _uiState.update {
                it.copy(
                    activeSavedDraftId = draftId,
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else it.cloudSyncError,
                    snackbarMessage = "Saved to My Creations: $label"
                )
            }
        }
    }

    fun deleteSavedDraft(draftId: String) {
        viewModelScope.launch {
            prefsRepo.deleteSavedDraft(draftId)
            val syncRes = firestoreSyncRepo?.deleteSavedDraft(draftId)
            _uiState.update { current ->
                current.copy(
                    activeSavedDraftId = if (current.activeSavedDraftId == draftId) null else current.activeSavedDraftId,
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else current.cloudSyncError,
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

    fun updateOfferStamp(stamp: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(offerStamp = stamp.take(24)))
        }
    }

    fun updateCtaBanner(cta: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(ctaBannerText = cta.take(40)))
        }
    }

    fun updateTextScale(scale: PosterTextScale) {
        _uiState.update {
            it.copy(draft = it.draft.copy(textScale = scale))
        }
    }

    fun updateOwnerOrShopName(name: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(ownerOrShopName = name))
        }
    }

    fun updatePhone(phone: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(phone = phone))
        }
    }

    fun updateAddress(address: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(addressOrTagline = address))
        }
    }

    fun updateRecipientCustomerName(name: String) {
        _uiState.update {
            it.copy(draft = it.draft.copy(recipientCustomerName = name.take(50)))
        }
    }

    fun updatePriceOffer(strike: String, offer: String, discount: String) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    originalPriceStrike = strike.take(20),
                    offerPrice = offer.take(20),
                    discountTag = discount.take(30)
                )
            )
        }
    }

    fun upsertProductItem(index: Int, item: ProductOfferItem) {
        _uiState.update { current ->
            val list = current.draft.productItems.toMutableList()
            val clean = ProductOfferItem(
                name = item.name.take(40),
                originalPrice = item.originalPrice.take(16),
                offerPrice = item.offerPrice.take(16),
                imageUri = item.imageUri
            )
            if (index in list.indices) {
                list[index] = clean
            } else if (list.size < 4) {
                list.add(clean)
            }
            current.copy(draft = current.draft.copy(productItems = list.take(4)))
        }
    }

    fun addBlankProductItem() {
        _uiState.update { current ->
            val list = current.draft.productItems.toMutableList()
            if (list.size >= 4) return@update current
            list.add(ProductOfferItem(name = "", originalPrice = "", offerPrice = ""))
            current.copy(draft = current.draft.copy(productItems = list))
        }
    }

    fun removeProductItem(index: Int) {
        _uiState.update { current ->
            val list = current.draft.productItems.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            current.copy(draft = current.draft.copy(productItems = list))
        }
    }

    fun clearProductItems() {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(productItems = emptyList()),
                snackbarMessage = "प्रोडक्ट रेट लिस्ट साफ़ कर दी गई।"
            )
        }
    }

    fun applyProductRateCardPreset(preset: ProductRateCardPreset) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    productItems = preset.items.take(4),
                    offerStamp = preset.offerStamp,
                    ctaBannerText = preset.ctaText,
                    originalPriceStrike = "",
                    offerPrice = "",
                    discountTag = ""
                ),
                snackbarMessage = "${preset.label} के 4 प्रोडक्ट लोड हो गए!"
            )
        }
    }

    fun applyCustomQrAndOpenVisitingCard(
        qrUrl: String,
        qrLabel: String,
        shopName: String,
        phone: String,
        address: String
    ) {
        openTemplateById("digital_visiting_card")
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    ownerOrShopName = shopName.ifBlank { current.draft.ownerOrShopName },
                    phone = phone.ifBlank { current.draft.phone },
                    addressOrTagline = address.ifBlank { current.draft.addressOrTagline },
                    qrContent = qrUrl.take(180),
                    qrLabel = qrLabel.ifBlank { "Pay UPI 💳" }.take(18),
                    ctaBannerText = current.draft.ctaBannerText.ifBlank { "अभी कॉल या स्कैन करें 📞" }
                ),
                hasManualTextEdits = true,
                snackbarMessage = "🪪 असली QR के साथ डिजिटल विज़िटिंग कार्ड तैयार है!"
            )
        }
    }

    fun shareReferralToFriend(context: Context) {
        viewModelScope.launch {
            val updatedSub = prefsRepo.applyReferralBonus(days = 3)
            _uiState.update { current ->
                current.copy(
                    preferences = current.preferences.copy(
                        activeSubscription = updatedSub,
                        isProUnlocked = true
                    ),
                    snackbarMessage = "🎉 3 दिन का मुफ़्त Pro ट्रायल सक्रिय हो गया है (बिना वॉटरमार्क)!"
                )
            }
            val appShareText = "🚩 UtsavBhasha Studio से मैंने अपनी दुकान व त्योहार के शानदार HD पोस्टर और 30fps वीडियो रील्स बनाए हैं! आप भी 27 भाषाओं में बिना वॉटरमार्क के पोस्टर बनाएं। अभी ऐप खोलें और 3 दिन का मुफ़्त Pro ट्रायल पाएं: https://utsavbhasha.in/invite?ref=UTSAV3PRO"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, appShareText)
                putExtra(Intent.EXTRA_SUBJECT, "UtsavBhasha Studio 3-Day Pro Trial")
            }
            val chooser = Intent.createChooser(intent, "दोस्त को शेयर करें और 3 दिन Pro पाएं 🎁")
            if (context !is Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    fun testTwoDayFestivalAlert(context: Context) {
        if (!PlanNotificationHelper.canPostSystemNotifications(context)) {
            showMessage("कृपया फोन Settings से Notification अनुमति चालू करें।")
            return
        }
        OccasionReminderScheduler.showTwoDayAdvanceSample(context)
        showMessage("⏰ 2 दिन पहले का त्योहार अलर्ट नोटिफिकेशन भेजा गया 🔔")
    }

    fun updatePhotoUri(uri: String?) {
        _uiState.update {
            it.copy(
                draft = it.draft.copy(
                    photoUri = uri,
                    photoRemovedBgUri = null,
                    photoOffsetX = 0f,
                    photoOffsetY = 0f,
                    photoZoom = 1f
                )
            )
        }
    }

    fun removePhotoBackground(context: Context) {
        val state = _uiState.value
        val sourceUri = state.draft.photoUri?.takeIf { it.isNotBlank() } ?: return
        if (state.isRemovingBackground) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRemovingBackground = true) }
            val result = BackgroundRemoverHelper.removeBackground(
                context = context,
                sourceUriString = sourceUri
            )
            _uiState.update { current ->
                result.fold(
                    onSuccess = { outcome ->
                        val engineNote = if (outcome.usedMlKit) "ML Kit AI" else "Smart Cutout"
                        current.copy(
                            isRemovingBackground = false,
                            draft = current.draft.copy(photoRemovedBgUri = outcome.cutoutUriString),
                            snackbarMessage = "✨ Background removed ($engineNote) — 100% Free On-Device!"
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            isRemovingBackground = false,
                            snackbarMessage = "Background remover error: ${err.localizedMessage ?: "Try another photo"}"
                        )
                    }
                )
            }
        }
    }

    fun restoreOriginalPhotoBackground() {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(photoRemovedBgUri = null),
                snackbarMessage = "Original photo background restored."
            )
        }
    }

    fun updatePhotoTransform(dxNorm: Float, dyNorm: Float, zoom: Float) {
        _uiState.update { current ->
            val cur = current.draft
            current.copy(
                draft = cur.clampedWithTransforms(
                    photoX = cur.photoOffsetX + dxNorm,
                    photoY = cur.photoOffsetY + dyNorm,
                    zoom = cur.photoZoom * zoom
                )
            )
        }
    }

    fun updateQrSticker(content: String, label: String = _uiState.value.draft.qrLabel) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    qrContent = content.take(180),
                    qrLabel = label.ifBlank { "Scan Me" }.take(18)
                )
            )
        }
    }

    fun updateQrTransform(dxNorm: Float, dyNorm: Float, scale: Float) {
        _uiState.update { current ->
            val cur = current.draft
            current.copy(
                draft = cur.clampedWithTransforms(
                    qrX = cur.qrOffsetX + dxNorm,
                    qrY = cur.qrOffsetY + dyNorm,
                    qrSizeScale = cur.qrScale * scale
                )
            )
        }
    }

    fun resetCanvasTransforms() {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    photoOffsetX = 0f,
                    photoOffsetY = 0f,
                    photoZoom = 1f,
                    qrOffsetX = 0.34f,
                    qrOffsetY = -0.32f,
                    qrScale = 1f
                ),
                snackbarMessage = "Photo & QR position reset."
            )
        }
    }

    fun updateAnimationStyle(style: PosterAnimationStyle) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(animationStyle = style),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateParticleDensity(density: ParticleDensity) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(particleDensity = density),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateReelMusicTrack(track: ReelMusicTrack) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(reelMusicTrack = track),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateCustomMusicAudio(uri: String, displayName: String) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    reelMusicTrack = ReelMusicTrack.CUSTOM_AUDIO,
                    customMusicUri = uri,
                    customMusicName = displayName
                ),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateMusicVolume(volume: Float) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(musicVolume = volume.coerceIn(0.1f, 1.0f)),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateVoiceOverMode(mode: VoiceOverMode) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(voiceOverMode = mode),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateVoiceOverScript(script: String) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(voiceOverScript = script.take(260)),
                lastExportedVideoFile = null
            )
        }
    }

    fun updateVoiceOverAudio(uri: String, displayName: String, isMicRecording: Boolean) {
        _uiState.update { current ->
            current.copy(
                draft = current.draft.copy(
                    voiceOverMode = if (isMicRecording) VoiceOverMode.MIC_RECORDING else VoiceOverMode.CUSTOM_VOICE_FILE,
                    voiceOverUri = uri,
                    voiceOverName = displayName
                ),
                lastExportedVideoFile = null
            )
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
        val current = _uiState.value
        if (aspectRatio == PosterAspectRatio.CUSTOM &&
            !current.preferences.activeSubscription.hasCustomUltraHdAccess()
        ) {
            _uiState.update {
                it.copy(
                    showProUnlockSheet = true,
                    snackbarMessage = "Custom 2160px प्रिंट साइज Pro Ultimate (₹199+) या ₹99 5-Day Trial में उपलब्ध है!"
                )
            }
            return
        }
        _uiState.update {
            it.copy(draft = it.draft.copy(aspectRatio = aspectRatio))
        }
    }

    fun updateCustomDimensions(widthPx: Int, heightPx: Int) {
        if (!_uiState.value.preferences.activeSubscription.hasCustomUltraHdAccess()) {
            _uiState.update {
                it.copy(
                    showProUnlockSheet = true,
                    snackbarMessage = "Custom 2160px प्रिंट साइज Pro Ultimate (₹199+) या ₹99 5-Day Trial में उपलब्ध है!"
                )
            }
            return
        }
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
            var recipeIndex = Math.floorMod(nextCount - 1, curatedRemixRecipes.size)
            var recipe = curatedRemixRecipes[recipeIndex]
            if (recipe.themeId == current.draft.themeId &&
                recipe.backdropStyle == current.draft.backdropStyle &&
                recipe.fontStyle == current.draft.fontStyle &&
                recipe.photoShapeMode == current.draft.photoShapeMode
            ) {
                recipeIndex = (recipeIndex + 1) % curatedRemixRecipes.size
                recipe = curatedRemixRecipes[recipeIndex]
            }
            val nextTheme = PosterThemes.findById(recipe.themeId)
            current.copy(
                remixCounter = nextCount,
                draft = current.draft.copy(
                    themeId = nextTheme.id,
                    fontStyle = recipe.fontStyle,
                    backdropStyle = recipe.backdropStyle,
                    photoShapeMode = recipe.photoShapeMode,
                    customPrimaryColorArgb = null,
                    customSecondaryColorArgb = null,
                    appliedMoodId = null,
                    isBrandKitApplied = false,
                    logoPlaceholderLabel = null,
                    logoPlaceholderIcon = null
                ),
                snackbarMessage = "✨ Magic Remix #${nextCount}: ${nextTheme.name} • ${recipe.backdropStyle.label}"
            )
        }
    }

    fun setBrandKitSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showBrandKitSheet = visible) }
    }

    fun saveBrandKit(profile: BrandKitProfile, applyNow: Boolean = false) {
        val curState = _uiState.value
        val sub = curState.preferences.activeSubscription
        val matrixMulti = curState.globalAppConfig.parsedPlanFeatureMatrix()
            .isFeatureEnabled(
                if (sub.isProAccessActive()) sub.activeTier else SubscriptionPlanTier.FREE,
                com.example.model.PlanFeatureFlag.MULTI_BRAND
            )
        val maxProfiles = if (matrixMulti) 4 else 1
        viewModelScope.launch {
            prefsRepo.saveBrandKit(profile, maxProfiles = maxProfiles)
            val syncRes = firestoreSyncRepo?.upsertBrandProfile(profile)
            _uiState.update { current ->
                val nextDraft = if (applyNow || current.draft.isBrandKitApplied) {
                    applyKitToDraft(current.draft, profile)
                } else {
                    current.draft
                }
                current.copy(
                    brandKit = profile,
                    draft = nextDraft,
                    showBrandKitSheet = false,
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else current.cloudSyncError,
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

    fun switchBrandProfile(profile: BrandKitProfile) {
        val currentState = _uiState.value
        val sub = currentState.preferences.activeSubscription
        val matrixMulti = currentState.globalAppConfig.parsedPlanFeatureMatrix()
            .isFeatureEnabled(
                if (sub.isProAccessActive()) sub.activeTier else SubscriptionPlanTier.FREE,
                com.example.model.PlanFeatureFlag.MULTI_BRAND
            )
        val maxProfiles = if (matrixMulti) 4 else 1
        val isPrimary = currentState.savedBrandProfiles.firstOrNull()?.brandName
            ?.equals(profile.brandName, ignoreCase = true) == true
        if (maxProfiles <= 1 && !isPrimary) {
            _uiState.update {
                it.copy(
                    showProUnlockSheet = true,
                    snackbarMessage = "4 दुकानों का Brand Kit स्विचर Standard (₹159+) व Pro Ultimate में अनलॉक होता है!"
                )
            }
            return
        }
        viewModelScope.launch {
            prefsRepo.saveBrandKit(profile, maxProfiles = maxProfiles)
            _uiState.update { current ->
                val nextDraft = if (current.draft.isBrandKitApplied) {
                    applyKitToDraft(current.draft, profile)
                } else {
                    current.draft
                }
                current.copy(
                    brandKit = profile,
                    draft = nextDraft,
                    snackbarMessage = "${profile.brandName.ifBlank { "Saved Profile" }} सक्रिय हो गया!"
                )
            }
        }
    }

    fun deleteSavedBrandProfile(brandName: String) {
        viewModelScope.launch {
            prefsRepo.deleteBrandProfile(brandName)
            val syncRes = firestoreSyncRepo?.deleteBrandProfile(brandName)
            _uiState.update {
                it.copy(
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else it.cloudSyncError,
                    snackbarMessage = "प्रोफ़ाइल \"$brandName\" हटाया गया।"
                )
            }
        }
    }

    private fun applyKitToDraft(draft: PosterDraft, kit: BrandKitProfile): PosterDraft {
        val resolvedPhotoUri = kit.logoUri ?: draft.photoUri
        val showPlaceholder = resolvedPhotoUri.isNullOrBlank() && kit.useLogoPlaceholderWhenEmpty
        val resolvedCta = if (draft.ctaBannerText.isBlank() && kit.businessType != ShopBusinessType.GENERAL) {
            kit.businessType.suggestedCta
        } else {
            draft.ctaBannerText
        }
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
            logoPlaceholderIcon = if (showPlaceholder) kit.logoPlaceholderIcon else null,
            ctaBannerText = resolvedCta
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
                selectedQuickPresetId = null,
                aiTopic = scenario.sampleTopic(current.selectedLanguage),
                aiTone = scenario.defaultTone,
                aiVariationIndex = 0
            )
        }
        generateAiBundle(incrementVariation = false)
    }

    fun openQuickPresetInEditor(preset: IndianQuickPreset) {
        preBrandKitSnapshot = null
        _uiState.update { current ->
            current.copy(activeSavedDraftId = null)
        }
        applyQuickPreset(preset)
    }

    fun applyQuickPreset(preset: IndianQuickPreset) {
        _uiState.update { current ->
            val lang = current.selectedLanguage
            val copy = preset.copyFor(lang)
            val targetTone = if (current.aiTone == AiTone.FUN_SHAYARI) {
                AiTone.FUN_SHAYARI
            } else {
                preset.scenario.defaultTone
            }
            val signature = current.draft.ownerOrShopName.trim()
            val caption = buildString {
                appendLine(copy.headline)
                appendLine()
                appendLine(copy.message)
                if (signature.isNotBlank()) {
                    appendLine("— $signature")
                }
                append("#UtsavBhasha #${preset.scenario.label.replace(" ", "")}")
            }.trim()

            val presetBundle = GeneratedPosterBundle(
                headline = copy.headline,
                subline = copy.message,
                whatsappCaption = caption,
                sourceLabel = "1-Tap Indian Preset • ${lang.nativeName}",
                usedFallback = false
            )

            current.copy(
                aiScenario = preset.scenario,
                selectedQuickPresetId = preset.id,
                aiTopic = copy.topic,
                aiTone = targetTone,
                aiVariationIndex = 0,
                hasManualTextEdits = true,
                generatedBundle = presetBundle,
                appliedToPoster = true,
                aiUiState = AiUiState.Success(presetBundle.sourceLabel),
                draft = current.draft.copy(
                    category = preset.scenario.defaultCategory,
                    badge = copy.badge,
                    title = copy.headline,
                    message = copy.message,
                    themeId = preset.themeId,
                    backdropStyle = preset.backdropStyle,
                    customPrimaryColorArgb = null,
                    customSecondaryColorArgb = null,
                    appliedMoodId = null,
                    isBrandKitApplied = false,
                    logoPlaceholderLabel = null,
                    logoPlaceholderIcon = null
                ),
                snackbarMessage = "${preset.emoji} ${copy.chipLabel} preset applied!"
            )
        }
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
            val fallbackName = runCatching { Firebase.auth.currentUser?.displayName }.getOrNull().orEmpty()
            val syncRes = firestoreSyncRepo?.updateAccountContactProfile(
                displayName = _uiState.value.userAccount?.displayName?.ifBlank { fallbackName } ?: fallbackName,
                phoneNumber = draft.phone,
                shopName = draft.ownerOrShopName,
                address = draft.addressOrTagline,
                preferredLanguage = _uiState.value.selectedLanguage.code
            )
            _uiState.update {
                it.copy(
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else it.cloudSyncError,
                    snackbarMessage = "Shop name, phone & logo saved for all templates!"
                )
            }
        }
    }

    fun updateCloudAccountProfile(
        displayName: String,
        phoneNumber: String,
        shopName: String,
        address: String
    ) {
        viewModelScope.launch {
            prefsRepo.saveShopBranding(
                shopName = shopName,
                phone = phoneNumber,
                address = address,
                logoUri = _uiState.value.preferences.savedLogoUri
            )
            val syncRes = firestoreSyncRepo?.updateAccountContactProfile(
                displayName = displayName,
                phoneNumber = phoneNumber,
                shopName = shopName,
                address = address,
                preferredLanguage = _uiState.value.selectedLanguage.code
            )
            _uiState.update { current ->
                val err = syncRes?.exceptionOrNull()
                if (err != null) {
                    current.copy(
                        cloudSyncError = err.localizedMessage ?: "Cloud sync error",
                        snackbarMessage = "लोकल सेव हुआ, लेकिन क्लाउड सिंक में त्रुटि: ${err.localizedMessage}"
                    )
                } else {
                    current.copy(
                        cloudSyncError = null,
                        snackbarMessage = "सुरक्षित क्लाउड अकाउंट प्रोफ़ाइल सेव हो गई ✅"
                    )
                }
            }
        }
    }

    fun applyRegistrationProfileIfProvided(
        displayName: String,
        shopName: String,
        phoneNumber: String,
        address: String = ""
    ) {
        val cleanName = displayName.trim()
        val cleanShop = shopName.trim()
        val cleanPhone = phoneNumber.trim()
        val cleanAddress = address.trim()
        if (cleanName.isBlank() && cleanShop.isBlank() && cleanPhone.isBlank() && cleanAddress.isBlank()) return

        viewModelScope.launch {
            val prefs = prefsRepo.preferences.first()
            val mergedShop = cleanShop.ifBlank { prefs.savedShopName }
            val mergedPhone = cleanPhone.ifBlank { prefs.savedPhone }
            val mergedAddress = cleanAddress.ifBlank { prefs.savedAddress }
            prefsRepo.saveShopBranding(
                shopName = mergedShop,
                phone = mergedPhone,
                address = mergedAddress,
                logoUri = prefs.savedLogoUri
            )
            val fallbackName = cleanName.ifBlank {
                runCatching { Firebase.auth.currentUser?.displayName }.getOrNull().orEmpty()
            }
            val currentKit = _uiState.value.brandKit
            if (!currentKit.isConfigured && (mergedShop.isNotBlank() || mergedPhone.isNotBlank() || mergedAddress.isNotBlank())) {
                val starterKit = currentKit.copy(
                    brandName = mergedShop,
                    phone = mergedPhone,
                    addressOrTagline = mergedAddress
                )
                val matrixMulti = _uiState.value.globalAppConfig.parsedPlanFeatureMatrix()
                    .isFeatureEnabled(
                        if (prefs.activeSubscription.isProAccessActive()) prefs.activeSubscription.activeTier else SubscriptionPlanTier.FREE,
                        com.example.model.PlanFeatureFlag.MULTI_BRAND
                    )
                prefsRepo.saveBrandKit(
                    starterKit,
                    maxProfiles = if (matrixMulti) 4 else 1
                )
                firestoreSyncRepo?.upsertBrandProfile(starterKit)
            }
            val syncRes = firestoreSyncRepo?.updateAccountContactProfile(
                displayName = fallbackName,
                phoneNumber = mergedPhone,
                shopName = mergedShop,
                address = mergedAddress,
                preferredLanguage = _uiState.value.selectedLanguage.code
            )
            _uiState.update { current ->
                val updatedDraft = current.draft.copy(
                    ownerOrShopName = mergedShop.ifBlank { current.draft.ownerOrShopName },
                    phone = mergedPhone.ifBlank { current.draft.phone },
                    addressOrTagline = mergedAddress.ifBlank { current.draft.addressOrTagline }
                )
                current.copy(
                    draft = updatedDraft,
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else current.cloudSyncError,
                    snackbarMessage = "स्वागत है ${fallbackName.ifBlank { mergedShop }.ifBlank { "स्टूडियो यूज़र" }}! आपकी प्रोफ़ाइल व ब्रांडिंग सेव हो गई ✅"
                )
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

    /**
     * 1-Click Magic Resize: exports the exact poster in all 3 top social/print sizes:
     * 9:16 WhatsApp Status, 1:1 Instagram Post, and 4:5 Instagram Portrait together.
     */
    fun exportMagicResizeAllPlatforms(context: Context) {
        val state = _uiState.value
        if (state.isExporting) return
        val targets = listOf(
            PosterAspectRatio.STORY,
            PosterAspectRatio.SQUARE,
            PosterAspectRatio.PORTRAIT
        )
        val format = state.selectedExportFormat
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val savedCount = withContext(Dispatchers.IO) {
                var ok = 0
                targets.forEach { ratio ->
                    val resizedDraft = state.draft.copy(aspectRatio = ratio)
                    val bitmap = PosterBitmapRenderer.renderHighResBitmapForSize(
                        context = context,
                        draft = resizedDraft,
                        language = state.selectedLanguage,
                        targetWidth = ratio.widthPx,
                        targetHeight = ratio.heightPx
                    )
                    val saveRes = PosterBitmapRenderer.saveImageToGallery(
                        context = context,
                        bitmap = bitmap,
                        filenamePrefix = "UtsavBhasha_${state.draft.templateId}_${ratio.id}",
                        format = format
                    )
                    bitmap.recycle()
                    if (saveRes.isSuccess) ok++
                }
                ok
            }
            _uiState.update { current ->
                current.copy(
                    isExporting = false,
                    snackbarMessage = if (savedCount == targets.size) {
                        "✨ Magic Resize: 3/3 साइज (9:16 Status, 1:1 Post, 4:5 Portrait) गैलरी में सेव!"
                    } else {
                        "Magic Resize: $savedCount/${targets.size} साइज सेव हुए।"
                    }
                )
            }
        }
    }

    fun exportAnimatedReel(
        context: Context,
        saveToGallery: Boolean = true,
        customDestinationUri: Uri? = null,
        directShareTarget: PosterBitmapRenderer.ShareTarget? = null
    ) {
        val state = _uiState.value
        if (state.isExportingVideo) return
        val draftForReel = if (state.draft.animationStyle == PosterAnimationStyle.NONE) {
            state.draft.copy(animationStyle = PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE)
        } else {
            state.draft
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isExportingVideo = true,
                    draft = draftForReel,
                    lastExportVideoOutcome = null
                )
            }
            val shouldSaveGallery = saveToGallery && customDestinationUri == null && directShareTarget == null
            val result = withContext(Dispatchers.Default) {
                PosterVideoExporter.exportAnimatedReel(
                    context = context,
                    draft = draftForReel,
                    language = state.selectedLanguage,
                    saveToGallery = shouldSaveGallery
                )
            }
            val finalOutcome = result.mapCatching { outcome ->
                if (customDestinationUri != null) {
                    val customName = PosterVideoExporter.copyVideoToSafUri(
                        context = context,
                        mp4File = outcome.shareCacheFile,
                        destinationUri = customDestinationUri
                    ).getOrThrow()
                    outcome.copy(
                        galleryPath = "चुना गया फ़ोल्डर / $customName",
                        savedToGallery = true
                    )
                } else {
                    outcome
                }
            }

            if (directShareTarget != null && finalOutcome.isSuccess) {
                val outcome = finalOutcome.getOrThrow()
                val aiCaption = if (state.generatedBundle != null && state.appliedToPoster) {
                    state.generatedBundle.whatsappCaption
                } else null
                val caption = PosterBitmapRenderer.buildShareCaption(
                    draft = draftForReel,
                    aiWhatsappCaption = aiCaption
                )
                val shareRes = PosterVideoExporter.shareVideoReel(
                    context = context,
                    mp4File = outcome.shareCacheFile,
                    caption = caption,
                    title = draftForReel.title,
                    target = directShareTarget
                )
                _uiState.update { current ->
                    current.copy(
                        isExportingVideo = false,
                        lastExportedVideoFile = outcome.shareCacheFile,
                        lastExportVideoOutcome = outcome,
                        snackbarMessage = shareRes.fold(
                            onSuccess = { it.statusMessage },
                            onFailure = { "शेयर नहीं हो सका: ${it.localizedMessage ?: "कोई संगत ऐप नहीं मिला"}" }
                        )
                    )
                }
                return@launch
            }

            _uiState.update { current ->
                finalOutcome.fold(
                    onSuccess = { outcome ->
                        val audioTag = when {
                            outcome.hasVoice -> " • आवाज़ व संगीत शामिल 🎵"
                            outcome.hasAudio -> " • संगीत शामिल 🎵"
                            else -> ""
                        }
                        current.copy(
                            isExportingVideo = false,
                            lastExportedVideoFile = outcome.shareCacheFile,
                            lastExportVideoOutcome = outcome,
                            snackbarMessage = "🎬 MP4 Reel (${outcome.durationSeconds}s, ${outcome.widthPx}×${outcome.heightPx})$audioTag: ${outcome.galleryPath}"
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            isExportingVideo = false,
                            snackbarMessage = "Reel export failed: ${err.localizedMessage ?: "Encoder unavailable"}"
                        )
                    }
                )
            }
        }
    }

    fun saveLastExportToSaf(context: Context, destinationUri: Uri) {
        val state = _uiState.value
        val file = state.lastExportVideoOutcome?.shareCacheFile
            ?: state.lastExportedVideoFile
            ?: return
        if (!file.exists() || file.length() <= 0L) {
            showMessage("वीडियो फ़ाइल उपलब्ध नहीं है — कृपया दोबारा Export करें।")
            return
        }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PosterVideoExporter.copyVideoToSafUri(context, file, destinationUri)
            }
            _uiState.update { current ->
                res.fold(
                    onSuccess = { displayName ->
                        current.copy(
                            lastExportVideoOutcome = current.lastExportVideoOutcome?.copy(
                                galleryPath = "चुना गया फ़ोल्डर / $displayName",
                                savedToGallery = true
                            ),
                            snackbarMessage = "✓ चुने गए फ़ोल्डर में सेव हुआ: $displayName"
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            snackbarMessage = "फ़ोल्डर में सेव नहीं हुआ: ${err.localizedMessage ?: "Permission error"}"
                        )
                    }
                )
            }
        }
    }

    fun dismissVideoExportOutcome() {
        _uiState.update { it.copy(lastExportVideoOutcome = null) }
    }

    fun shareAnimatedReel(
        context: Context,
        target: PosterBitmapRenderer.ShareTarget
    ) {
        val state = _uiState.value
        if (state.isExportingVideo) return
        val draftForReel = if (state.draft.animationStyle == PosterAnimationStyle.NONE) {
            state.draft.copy(animationStyle = PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE)
        } else {
            state.draft
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isExportingVideo = true,
                    draft = draftForReel
                )
            }
            val cached = state.lastExportedVideoFile?.takeIf { it.exists() && it.length() > 0L }
            val fileResult = if (cached != null) {
                Result.success(cached)
            } else {
                withContext(Dispatchers.Default) {
                    PosterVideoExporter.exportAnimatedReel(
                        context = context,
                        draft = draftForReel,
                        language = state.selectedLanguage
                    ).map { it.shareCacheFile }
                }
            }

            val aiCaption = if (state.generatedBundle != null && state.appliedToPoster) {
                state.generatedBundle.whatsappCaption
            } else {
                null
            }
            val caption = PosterBitmapRenderer.buildShareCaption(
                draft = draftForReel,
                aiWhatsappCaption = aiCaption
            )

            val shareOutcome = fileResult.mapCatching { mp4File ->
                PosterVideoExporter.shareVideoReel(
                    context = context,
                    mp4File = mp4File,
                    caption = caption,
                    title = draftForReel.title,
                    target = target
                ).getOrThrow() to mp4File
            }

            _uiState.update { current ->
                shareOutcome.fold(
                    onSuccess = { (outcome, mp4File) ->
                        current.copy(
                            isExportingVideo = false,
                            lastExportedVideoFile = mp4File,
                            snackbarMessage = outcome.statusMessage
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            isExportingVideo = false,
                            snackbarMessage = "Reel share failed: ${err.localizedMessage ?: "No compatible app found"}"
                        )
                    }
                )
            }
        }
    }

    fun setBulkCreateVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                showBulkCreateDialog = visible,
                bulkCreatePresetOverride = if (visible) it.bulkCreatePresetOverride else null
            )
        }
    }

    fun openWeeklyAutoPack() {
        val current = _uiState.value
        val weeklyIds = UpcomingFestivalCalendar.buildWeeklyAutoPackIds(
            businessType = current.brandKit.businessType
        )
        _uiState.update {
            it.copy(
                bulkCreatePresetOverride = weeklyIds,
                showBulkCreateDialog = true,
                snackbarMessage = "🗓️ इस हफ्ते के 5 पोस्टर Auto-Pack तैयार हैं!"
            )
        }
    }

    fun openBulkDraftInStudio(bulkDraft: PosterDraft) {
        preBrandKitSnapshot = null
        _uiState.update { current ->
            current.copy(
                draft = bulkDraft.copy(
                    showWatermark = if (current.preferences.isProUnlocked) false else true
                ),
                hasManualTextEdits = true,
                showBulkCreateDialog = false,
                snackbarMessage = "Loaded poster into Studio editor!"
            )
        }
    }

    fun exportSingleBulkPoster(
        context: Context,
        draft: PosterDraft,
        format: ExportImageFormat
    ) {
        val state = _uiState.value
        if (state.isBulkExporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkExporting = true) }
            val result = withContext(Dispatchers.IO) {
                val bitmap = PosterBitmapRenderer.renderHighResBitmap(
                    context = context,
                    draft = draft,
                    language = state.selectedLanguage
                )
                val saveRes = PosterBitmapRenderer.saveImageToGallery(
                    context = context,
                    bitmap = bitmap,
                    filenamePrefix = "UtsavBhasha_Bulk_${draft.templateId}",
                    format = format
                )
                bitmap.recycle()
                saveRes
            }
            _uiState.update { current ->
                current.copy(
                    isBulkExporting = false,
                    snackbarMessage = result.fold(
                        onSuccess = { path -> "Saved ${format.label}: $path" },
                        onFailure = { err -> "Save failed: ${err.localizedMessage ?: "Unknown error"}" }
                    )
                )
            }
        }
    }

    fun exportAllBulkPosters(
        context: Context,
        items: List<BulkPosterItem>,
        format: ExportImageFormat
    ) {
        val state = _uiState.value
        if (state.isBulkExporting || items.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkExporting = true) }
            val savedCount = withContext(Dispatchers.IO) {
                var okCount = 0
                items.forEach { item ->
                    val bitmap = PosterBitmapRenderer.renderHighResBitmap(
                        context = context,
                        draft = item.draft,
                        language = state.selectedLanguage
                    )
                    val saveRes = PosterBitmapRenderer.saveImageToGallery(
                        context = context,
                        bitmap = bitmap,
                        filenamePrefix = "UtsavBhasha_Bulk_${item.id}",
                        format = format
                    )
                    bitmap.recycle()
                    if (saveRes.isSuccess) {
                        okCount++
                    }
                }
                okCount
            }
            _uiState.update { current ->
                current.copy(
                    isBulkExporting = false,
                    snackbarMessage = if (savedCount == items.size) {
                        "Saved $savedCount/${items.size} posters to Pictures/UtsavBhasha Studio!"
                    } else {
                        "Saved $savedCount of ${items.size} posters."
                    }
                )
            }
        }
    }

    fun shareBulkPoster(
        context: Context,
        draft: PosterDraft,
        target: PosterBitmapRenderer.ShareTarget
    ) {
        val state = _uiState.value
        if (state.isBulkExporting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBulkExporting = true) }
            val result = withContext(Dispatchers.IO) {
                val bitmap = PosterBitmapRenderer.renderHighResBitmap(
                    context = context,
                    draft = draft,
                    language = state.selectedLanguage
                )
                val caption = PosterBitmapRenderer.buildShareCaption(draft = draft)
                val shareRes = withContext(Dispatchers.Main) {
                    PosterBitmapRenderer.sharePoster(
                        context = context,
                        bitmap = bitmap,
                        caption = caption,
                        title = draft.title,
                        target = target
                    )
                }
                bitmap.recycle()
                shareRes
            }
            _uiState.update { current ->
                current.copy(
                    isBulkExporting = false,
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

    fun copyCurrentCaption(context: Context) {
        val state = _uiState.value
        val aiCaption = if (state.generatedBundle != null && state.appliedToPoster) {
            state.generatedBundle.whatsappCaption
        } else {
            null
        }
        val caption = PosterBitmapRenderer.buildShareCaption(
            draft = state.draft,
            aiWhatsappCaption = aiCaption
        )
        PosterBitmapRenderer.copyCaptionToClipboard(context, caption)
        _uiState.update {
            it.copy(snackbarMessage = "WhatsApp कैप्शन कॉपी हो गया — कहीं भी पेस्ट करें!")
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
            _uiState.update {
                it.copy(snackbarMessage = "पेमेंट पार्टनर सक्रिय: ${MerchantUpiConfig.PAYMENT_PROVIDER}")
            }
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
            val updatedSub = prefsRepo.preferences.first().activeSubscription
            val syncRes = firestoreSyncRepo?.syncSubscriptionState(updatedSub)
            _uiState.update { current ->
                current.copy(
                    draft = current.draft.copy(showWatermark = !unlocked),
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else current.cloudSyncError,
                    snackbarMessage = if (unlocked) {
                        "Pro Unlocked! Watermark removed for all exports."
                    } else {
                        "Switched to Free mode (watermark enabled)."
                    }
                )
            }
        }
    }

    fun selectBillingCycle(cycle: BillingCycle) {
        _uiState.update { it.copy(selectedBillingCycle = cycle) }
    }

    fun selectPricingRegion(region: PricingRegion?) {
        _uiState.update { it.copy(selectedPricingRegion = region) }
    }

    fun requestPlanActivation(
        tier: SubscriptionPlanTier,
        cycle: BillingCycle = _uiState.value.selectedBillingCycle,
        region: PricingRegion = _uiState.value.globalAppConfig.resolveEffectivePricingRegion(
            deviceDetected = PricingRegion.detectDefault(language = _uiState.value.selectedLanguage),
            adminPreviewOverride = _uiState.value.selectedPricingRegion,
            isAdminVerified = isCurrentUserVerifiedAdmin()
        )
    ) {
        if (tier == SubscriptionPlanTier.FREE) {
            activateSubscriptionPlan(tier = tier, cycle = cycle, isDemoSwitch = false, regionOverride = region)
        } else {
            _uiState.update {
                it.copy(
                    pendingPlanMandate = PendingPlanMandate(tier, cycle, region)
                )
            }
        }
    }

    fun dismissPendingPlanMandate() {
        _uiState.update { it.copy(pendingPlanMandate = null) }
    }

    private fun isCurrentUserVerifiedAdmin(): Boolean {
        val currentUser = runCatching {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        }.getOrNull()
        val email = currentUser?.email ?: _uiState.value.userAccount?.email.orEmpty()
        val emailVerified = currentUser?.isEmailVerified == true
        return com.example.model.AdminAccessPolicy.isVerifiedAdmin(email, isEmailVerified = emailVerified)
    }

    fun confirmPendingPlanMandate(mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER) {
        val pending = _uiState.value.pendingPlanMandate ?: return
        _uiState.update { it.copy(pendingPlanMandate = null) }
        val isVerifiedAdmin = isCurrentUserVerifiedAdmin()
        if (isVerifiedAdmin && mandateProvider.contains("admin", ignoreCase = true)) {
            activateSubscriptionPlan(
                tier = pending.tier,
                cycle = pending.cycle,
                isDemoSwitch = true,
                mandateProvider = mandateProvider,
                regionOverride = pending.region
            )
        } else {
            showMessage("पेमेंट की पुष्टि केवल Dodo Webhook / सर्वर वेरिफ़िकेशन के बाद होती है।")
        }
    }

    fun clearLocalSubscriptionSession() {
        viewModelScope.launch {
            prefsRepo.clearSessionSubscription()
        }
    }

    fun handleDodoReturnUri(uri: android.net.Uri?) {
        if (uri == null) return
        if (!uri.scheme.equals("utsavbhasha", ignoreCase = true) ||
            !uri.host.equals("checkout", ignoreCase = true)
        ) {
            return
        }
        val status = uri.getQueryParameter("status").orEmpty().trim().lowercase()
        val paymentId = uri.getQueryParameter("payment_id").orEmpty().trim()
        val subscriptionId = uri.getQueryParameter("subscription_id").orEmpty().trim()
        val safePaymentId = paymentId.takeIf { Regex("^[a-zA-Z0-9_-]{4,80}$").matches(it) }.orEmpty()
        val safeSubscriptionId = subscriptionId.takeIf { Regex("^[a-zA-Z0-9_-]{4,80}$").matches(it) }.orEmpty()

        if (status == "failed" || status == "cancelled" || status == "canceled") {
            _uiState.update {
                it.copy(
                    pendingPlanMandate = null,
                    snackbarMessage = "पेमेंट पूरा नहीं हो सका। कृपया पुनः प्रयास करें।"
                )
            }
            return
        }

        // Security: NEVER unlock Pro directly from deep-link query params.
        // Verify with the server endpoint (when configured) and refresh authoritative Firestore entitlements.
        val verifyUrl = _uiState.value.globalAppConfig.dodoVerifyEndpointUrl()
        _uiState.update {
            it.copy(
                pendingPlanMandate = null,
                snackbarMessage = "पेमेंट की पुष्टि सर्वर से की जा रही है..."
            )
        }

        viewModelScope.launch {
            val repo = firestoreSyncRepo
            val uid = repo?.currentUserId()
            if (repo == null || uid.isNullOrBlank()) {
                showMessage("पेमेंट की पुष्टि के लिए पहले Google / Gmail से लॉगिन करें।")
                return@launch
            }

            var serverVerifiedMessage: String? = null
            if (verifyUrl.isNotBlank() && (safePaymentId.isNotBlank() || safeSubscriptionId.isNotBlank())) {
                val idToken = repo.getCurrentIdToken()
                if (!idToken.isNullOrBlank()) {
                    val verifyResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        postDodoVerifyRequest(
                            verifyUrl = verifyUrl,
                            firebaseIdToken = idToken,
                            paymentId = safePaymentId,
                            subscriptionId = safeSubscriptionId
                        )
                    }
                    serverVerifiedMessage = verifyResult.fold(
                        onSuccess = { verified ->
                            if (verified) "सर्वर ने आपका पेमेंट वेरिफाई कर दिया है ✓"
                            else "पेमेंट अभी पेंडिंग है — Dodo Webhook कन्फर्म होते ही प्लान अपने आप खुल जाएगा।"
                        },
                        onFailure = {
                            "पेमेंट सर्वर से पुष्टि की प्रतीक्षा में है — कृपया कुछ सेकंड में दोबारा जांचें।"
                        }
                    )
                }
            }

            val refreshedDoc = repo.refreshUserAccountOnce(uid).getOrNull()
            val cloudSub = refreshedDoc?.toActiveSubscriptionState()
            val now = System.currentTimeMillis()
            val isServerPaidActive = cloudSub != null &&
                cloudSub.activeTier != SubscriptionPlanTier.FREE &&
                cloudSub.currentPeriodEndMillis > now &&
                cloudSub.isProAccessActive(now)

            if (isServerPaidActive && cloudSub != null) {
                prefsRepo.saveSubscription(cloudSub)
                _uiState.update { current ->
                    current.copy(
                        userAccount = refreshedDoc,
                        draft = current.draft.copy(showWatermark = false),
                        planActivatedNotice = cloudSub,
                        snackbarMessage = serverVerifiedMessage
                            ?: "पेमेंट सर्वर से वेरिफाई हो गया ✓ आपका प्लान सक्रिय है!"
                    )
                }
            } else {
                showMessage(
                    serverVerifiedMessage
                        ?: "पेमेंट अभी सर्वर वेरिफ़िकेशन की प्रतीक्षा में है। Dodo Webhook कन्फर्म होते ही प्लान अपने आप अनलॉक हो जाएगा।"
                )
            }
        }
    }

    private fun postDodoVerifyRequest(
        verifyUrl: String,
        firebaseIdToken: String,
        paymentId: String,
        subscriptionId: String
    ): Result<Boolean> = runCatching {
        require(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl(verifyUrl)) {
            "Invalid verify endpoint URL"
        }
        val conn = (java.net.URL(verifyUrl).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $firebaseIdToken")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val payload = org.json.JSONObject().apply {
                if (paymentId.isNotBlank()) put("paymentId", paymentId)
                if (subscriptionId.isNotBlank()) put("subscriptionId", subscriptionId)
            }.toString()
            conn.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("Server verification HTTP $code")
            }
            org.json.JSONObject(body).optBoolean("verified", false)
        } finally {
            conn.disconnect()
        }
    }

    fun activateSubscriptionPlan(
        tier: SubscriptionPlanTier,
        cycle: BillingCycle = _uiState.value.selectedBillingCycle,
        isDemoSwitch: Boolean = false,
        mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER,
        regionOverride: PricingRegion? = null
    ) {
        viewModelScope.launch {
            val newState: ActiveSubscriptionState = subscriptionManager.activatePlanAndInitiateMandate(
                tier = tier,
                selectedCycle = cycle,
                mandateProvider = mandateProvider
            )
            val syncRes = if (!isDemoSwitch) {
                firestoreSyncRepo?.syncSubscriptionState(newState)
            } else {
                null
            }
            val unlocked = newState.isProAccessActive()
            val endStr = SubscriptionCatalog.formatDate(newState.currentPeriodEndMillis)
            val activeRegion = regionOverride
                ?: _uiState.value.globalAppConfig.resolveEffectivePricingRegion(
                    deviceDetected = PricingRegion.detectDefault(language = _uiState.value.selectedLanguage),
                    adminPreviewOverride = _uiState.value.selectedPricingRegion,
                    isAdminVerified = isDemoSwitch && _uiState.value.selectedPricingRegion != null
                )
            val overrides = _uiState.value.globalAppConfig.parsedPricingOverrides()
            val message = when {
                tier == SubscriptionPlanTier.FREE ->
                    "Switched to Free Mode (banner ad & watermark active)."
                tier == SubscriptionPlanTier.TRIAL_297 -> {
                    val quote = SubscriptionCatalog.quoteFor(tier, newState.billingCycle, activeRegion, overrides)
                    val startStr = SubscriptionCatalog.formatDate(newState.activatedAtMillis)
                    "${if (isDemoSwitch) "Admin Preview (${activeRegion.currencyCode}): " else ""}5-Day Ultimate Trial (${quote.displayPrimaryPrice}) सक्रिय हो गया ($startStr – $endStr)!"
                }
                else -> {
                    val quote = SubscriptionCatalog.quoteFor(tier, newState.billingCycle, activeRegion, overrides)
                    val planLabel = if (activeRegion == PricingRegion.GLOBAL_USD) tier.globalTitle else tier.title
                    "${if (isDemoSwitch) "Admin Preview (${activeRegion.currencyCode}): " else ""}$planLabel (${quote.displayPrimaryPrice}) सक्रिय! वैधता: $endStr तक।"
                }
            }
            _uiState.update { current ->
                current.copy(
                    draft = current.draft.copy(showWatermark = !unlocked),
                    planActivatedNotice = if (tier != SubscriptionPlanTier.FREE) newState else null,
                    cloudSyncError = syncRes?.exceptionOrNull()?.localizedMessage ?: if (syncRes?.isSuccess == true) null else current.cloudSyncError,
                    snackbarMessage = message
                )
            }
        }
    }

    fun dismissPlanActivatedNotice() {
        _uiState.update { it.copy(planActivatedNotice = null) }
    }

    fun dismissWelcomeGreeting() {
        _uiState.update { it.copy(showWelcomeGreeting = false) }
    }

    fun setWelcomeSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setWelcomeSoundEnabled(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "स्वागत संगीत चालू किया गया 🎵"
                    } else {
                        "स्वागत संगीत म्यूट किया गया 🔇"
                    }
                )
            }
        }
    }

    fun setOccasionRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setOccasionRemindersEnabled(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "जन्मदिन, सालगिरह व आमंत्रण रिमाइंडर चालू हो गए 🔔"
                    } else {
                        "रिमाइंडर सूचनाएँ बंद की गईं।"
                    }
                )
            }
        }
    }

    fun refreshAdminAnalytics() {
        val repo = firestoreSyncRepo ?: run {
            _uiState.update {
                it.copy(
                    adminLiveAnalytics = it.adminLiveAnalytics.copy(
                        isLoading = false,
                        errorMessage = "Cloud repository उपलब्ध नहीं है।"
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(adminLiveAnalytics = it.adminLiveAnalytics.copy(isLoading = true, errorMessage = null))
            }
            val result = repo.loadAdminUsersAnalytics()
            _uiState.update { current ->
                result.fold(
                    onSuccess = { loaded ->
                        current.copy(adminLiveAnalytics = loaded)
                    },
                    onFailure = { err ->
                        current.copy(
                            adminLiveAnalytics = current.adminLiveAnalytics.copy(
                                isLoading = false,
                                errorMessage = err.localizedMessage ?: "Analytics लोड करने में त्रुटि हुई।"
                            )
                        )
                    }
                )
            }
        }
    }

    fun saveGlobalAppConfig(config: AdminGlobalConfigState) {
        val repo = firestoreSyncRepo ?: run {
            showMessage("क्लाउड से कनेक्ट नहीं है — पहले Google / Gmail से लॉगिन करें।")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAdminConfig = true) }
            val result = repo.saveGlobalAppConfig(config)
            _uiState.update { current ->
                result.fold(
                    onSuccess = {
                        current.copy(
                            isSavingAdminConfig = false,
                            globalAppConfig = config,
                            snackbarMessage = "Admin सेटिंग्स क्लाउड में लाइव हो गईं ✓"
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            isSavingAdminConfig = false,
                            snackbarMessage = "सेव विफल: ${err.localizedMessage ?: "अनुमति अस्वीकृत"}"
                        )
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
