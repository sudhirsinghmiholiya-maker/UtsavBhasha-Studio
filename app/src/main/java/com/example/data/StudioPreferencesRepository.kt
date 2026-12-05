package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.BrandKitProfile
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.SavedPosterDraft
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.studioDataStore by preferencesDataStore(name = "utsav_bhasha_prefs")

data class StudioPreferences(
    val languageCode: String = "hi",
    val isProUnlocked: Boolean = false,
    val upiId: String = "utsavbhasha@upi",
    val upiMerchantName: String = "UtsavBhasha Studio",
    val savedShopName: String = "",
    val savedPhone: String = "",
    val savedAddress: String = "",
    val savedLogoUri: String? = null,
    val customGeminiApiKey: String = "",
    val preferredGeminiModel: String = "gemini-3.8-flash",
    val useFirebaseCloudAi: Boolean = false,
    val activeSubscription: ActiveSubscriptionState = ActiveSubscriptionState()
)

class StudioPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val PRO_UNLOCKED = booleanPreferencesKey("pro_unlocked")
        val UPI_ID = stringPreferencesKey("upi_id")
        val UPI_MERCHANT = stringPreferencesKey("upi_merchant")
        val SHOP_NAME = stringPreferencesKey("saved_shop_name")
        val PHONE = stringPreferencesKey("saved_phone")
        val ADDRESS = stringPreferencesKey("saved_address")
        val LOGO_URI = stringPreferencesKey("saved_logo_uri")
        val GEMINI_API_KEY = stringPreferencesKey("custom_gemini_api_key")
        val GEMINI_MODEL = stringPreferencesKey("preferred_gemini_model")
        val USE_FIREBASE_AI = booleanPreferencesKey("use_firebase_cloud_ai")
        val BRAND_KIT_JSON = stringPreferencesKey("brand_kit_profile_json")
        val SAVED_DRAFTS_JSON = stringPreferencesKey("saved_poster_drafts_json")
        val SUBSCRIPTION_JSON = stringPreferencesKey("active_subscription_json")
    }

    val preferences: Flow<StudioPreferences> = context.studioDataStore.data.map { prefs ->
        val rawSub = prefs[Keys.SUBSCRIPTION_JSON]
        val legacyPro = prefs[Keys.PRO_UNLOCKED] ?: false
        val decodedSub = if (!rawSub.isNullOrBlank()) {
            decodeSubscription(rawSub)
        } else if (legacyPro) {
            SubscriptionCatalog.activateSubscription(
                tier = SubscriptionPlanTier.PRO_BUNDLE,
                selectedCycle = BillingCycle.ONE_MONTH
            )
        } else {
            ActiveSubscriptionState()
        }
        val effectivePro = when (decodedSub.activeTier) {
            SubscriptionPlanTier.FREE -> legacyPro
            SubscriptionPlanTier.MICRO_PACK ->
                decodedSub.isProAccessActive() && decodedSub.microPackRemainingExports > 0
            else -> decodedSub.isProAccessActive()
        }
        StudioPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "hi",
            isProUnlocked = effectivePro,
            upiId = prefs[Keys.UPI_ID] ?: "utsavbhasha@upi",
            upiMerchantName = prefs[Keys.UPI_MERCHANT] ?: "UtsavBhasha Studio",
            savedShopName = prefs[Keys.SHOP_NAME] ?: "",
            savedPhone = prefs[Keys.PHONE] ?: "",
            savedAddress = prefs[Keys.ADDRESS] ?: "",
            savedLogoUri = prefs[Keys.LOGO_URI]?.takeIf { it.isNotBlank() },
            customGeminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            preferredGeminiModel = prefs[Keys.GEMINI_MODEL]?.takeIf { it.isNotBlank() } ?: "gemini-3.8-flash",
            useFirebaseCloudAi = prefs[Keys.USE_FIREBASE_AI] ?: false,
            activeSubscription = decodedSub
        )
    }

    val brandKit: Flow<BrandKitProfile> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.BRAND_KIT_JSON]
        if (raw.isNullOrBlank()) {
            BrandKitProfile(
                brandName = prefs[Keys.SHOP_NAME] ?: "",
                phone = prefs[Keys.PHONE] ?: "",
                addressOrTagline = prefs[Keys.ADDRESS] ?: "",
                logoUri = prefs[Keys.LOGO_URI]?.takeIf { it.isNotBlank() }
            )
        } else {
            decodeBrandKit(raw)
        }
    }

    val savedDrafts: Flow<List<SavedPosterDraft>> = context.studioDataStore.data.map { prefs ->
        decodeSavedDrafts(prefs[Keys.SAVED_DRAFTS_JSON])
    }

    suspend fun setLanguageCode(code: String) {
        context.studioDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PRO_UNLOCKED] = unlocked
            if (unlocked) {
                val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
                if (current.activeTier == SubscriptionPlanTier.FREE) {
                    val proSub = SubscriptionCatalog.activateSubscription(
                        tier = SubscriptionPlanTier.PRO_BUNDLE,
                        selectedCycle = BillingCycle.ONE_MONTH
                    )
                    prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(proSub)
                }
            } else {
                prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(ActiveSubscriptionState())
            }
        }
    }

    suspend fun saveSubscription(state: ActiveSubscriptionState) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(state)
            prefs[Keys.PRO_UNLOCKED] = state.isProAccessActive()
        }
    }

    suspend fun cancelAutoPay(): ActiveSubscriptionState {
        var updated = ActiveSubscriptionState()
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            updated = SubscriptionCatalog.cancelAutoPayKeepPeriod(current)
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(updated)
            prefs[Keys.PRO_UNLOCKED] = updated.isProAccessActive()
        }
        return updated
    }

    suspend fun decrementMicroPackExportIfNeeded(exportedCount: Int = 1) {
        if (exportedCount <= 0) return
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            if (current.activeTier == SubscriptionPlanTier.MICRO_PACK && current.microPackRemainingExports > 0) {
                val nextRemaining = (current.microPackRemainingExports - exportedCount).coerceAtLeast(0)
                val updated = current.copy(microPackRemainingExports = nextRemaining)
                prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(updated)
                prefs[Keys.PRO_UNLOCKED] = updated.isProAccessActive() && nextRemaining > 0
            }
        }
    }

    suspend fun updateUpiDetails(upiId: String, merchantName: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.UPI_ID] = upiId.trim().ifEmpty { "utsavbhasha@upi" }
            prefs[Keys.UPI_MERCHANT] = merchantName.trim().ifEmpty { "UtsavBhasha Studio" }
        }
    }

    suspend fun saveShopBranding(
        shopName: String,
        phone: String,
        address: String,
        logoUri: String?
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SHOP_NAME] = shopName.trim()
            prefs[Keys.PHONE] = phone.trim()
            prefs[Keys.ADDRESS] = address.trim()
            prefs[Keys.LOGO_URI] = logoUri.orEmpty()
        }
    }

    suspend fun saveAiSettings(
        apiKey: String,
        modelName: String,
        useFirebaseCloudAi: Boolean
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.GEMINI_API_KEY] = apiKey.trim()
            prefs[Keys.GEMINI_MODEL] = modelName.trim().ifEmpty { "gemini-3.8-flash" }
            prefs[Keys.USE_FIREBASE_AI] = useFirebaseCloudAi
        }
    }

    suspend fun saveBrandKit(profile: BrandKitProfile) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.BRAND_KIT_JSON] = encodeBrandKit(profile)
            prefs[Keys.SHOP_NAME] = profile.brandName.trim()
            prefs[Keys.PHONE] = profile.phone.trim()
            prefs[Keys.ADDRESS] = profile.addressOrTagline.trim()
            prefs[Keys.LOGO_URI] = profile.logoUri.orEmpty()
        }
    }

    suspend fun upsertSavedDraft(savedDraft: SavedPosterDraft) {
        context.studioDataStore.edit { prefs ->
            val current = decodeSavedDrafts(prefs[Keys.SAVED_DRAFTS_JSON]).toMutableList()
            current.removeAll { it.draftId == savedDraft.draftId }
            current.add(0, savedDraft)
            val trimmed = current.sortedByDescending { it.updatedAtMillis }.take(25)
            prefs[Keys.SAVED_DRAFTS_JSON] = encodeSavedDrafts(trimmed)
        }
    }

    suspend fun deleteSavedDraft(draftId: String) {
        context.studioDataStore.edit { prefs ->
            val current = decodeSavedDrafts(prefs[Keys.SAVED_DRAFTS_JSON])
                .filterNot { it.draftId == draftId }
            prefs[Keys.SAVED_DRAFTS_JSON] = encodeSavedDrafts(current)
        }
    }

    companion object {
        fun encodeSubscription(state: ActiveSubscriptionState): String = JSONObject().apply {
            put("activeTier", state.activeTier.id)
            put("billingCycle", state.billingCycle.id)
            put("activatedAtMillis", state.activatedAtMillis)
            put("currentPeriodEndMillis", state.currentPeriodEndMillis)
            put("autoPayEnabled", state.autoPayEnabled)
            put("autoPayStartOrNextDateMillis", state.autoPayStartOrNextDateMillis)
            put("microPackRemainingExports", state.microPackRemainingExports)
            put("trialEndMillis", state.trialEndMillis)
            put("mandateReference", state.mandateReference)
            put("mandateProvider", state.mandateProvider)
            put("autoVerified", state.autoVerified)
        }.toString()

        fun decodeSubscription(raw: String?): ActiveSubscriptionState {
            if (raw.isNullOrBlank()) return ActiveSubscriptionState()
            return runCatching {
                val obj = JSONObject(raw)
                val tier = SubscriptionPlanTier.fromId(obj.optString("activeTier", SubscriptionPlanTier.FREE.id))
                val periodEnd = obj.optLong("currentPeriodEndMillis", 0L)
                val defaultTrialEnd = if (tier == SubscriptionPlanTier.TRIAL_297) periodEnd else 0L
                ActiveSubscriptionState(
                    activeTier = tier,
                    billingCycle = BillingCycle.fromId(obj.optString("billingCycle", BillingCycle.ONE_MONTH.id)),
                    activatedAtMillis = obj.optLong("activatedAtMillis", 0L),
                    currentPeriodEndMillis = periodEnd,
                    autoPayEnabled = obj.optBoolean("autoPayEnabled", false),
                    autoPayStartOrNextDateMillis = obj.optLong("autoPayStartOrNextDateMillis", 0L),
                    microPackRemainingExports = obj.optInt("microPackRemainingExports", 5).coerceIn(0, 5),
                    trialEndMillis = obj.optLong("trialEndMillis", defaultTrialEnd),
                    mandateReference = obj.optString("mandateReference", ""),
                    mandateProvider = obj.optString("mandateProvider", "PhonePe / UPI Auto-Pay"),
                    autoVerified = obj.optBoolean("autoVerified", tier != SubscriptionPlanTier.FREE)
                )
            }.getOrDefault(ActiveSubscriptionState())
        }

        fun encodeBrandKit(profile: BrandKitProfile): String = JSONObject().apply {
            put("brandName", profile.brandName)
            put("phone", profile.phone)
            put("addressOrTagline", profile.addressOrTagline)
            put("logoUri", profile.logoUri ?: "")
            put("primaryColorArgb", profile.primaryColorArgb)
            put("secondaryColorArgb", profile.secondaryColorArgb)
            put("preferredFontStyle", profile.preferredFontStyle.id)
            put("logoPlaceholderLabel", profile.logoPlaceholderLabel)
            put("logoPlaceholderIcon", profile.logoPlaceholderIcon.id)
            put("useLogoPlaceholderWhenEmpty", profile.useLogoPlaceholderWhenEmpty)
        }.toString()

        fun decodeBrandKit(raw: String): BrandKitProfile = runCatching {
            val obj = JSONObject(raw)
            val fontId = obj.optString("preferredFontStyle", PosterFontStyle.CLASSIC.id)
            val placeholderIconId = obj.optString(
                "logoPlaceholderIcon",
                BrandLogoPlaceholderIcon.STOREFRONT.id
            )
            BrandKitProfile(
                brandName = obj.optString("brandName", ""),
                phone = obj.optString("phone", ""),
                addressOrTagline = obj.optString("addressOrTagline", ""),
                logoUri = obj.optString("logoUri", "").takeIf { it.isNotBlank() },
                primaryColorArgb = obj.optLong("primaryColorArgb", 0xFF8E1C1AL),
                secondaryColorArgb = obj.optLong("secondaryColorArgb", 0xFFFBBF24L),
                preferredFontStyle = PosterFontStyle.entries.firstOrNull { it.id == fontId }
                    ?: PosterFontStyle.CLASSIC,
                logoPlaceholderLabel = obj.optString("logoPlaceholderLabel", ""),
                logoPlaceholderIcon = BrandLogoPlaceholderIcon.entries.firstOrNull {
                    it.id == placeholderIconId
                } ?: BrandLogoPlaceholderIcon.STOREFRONT,
                useLogoPlaceholderWhenEmpty = obj.optBoolean("useLogoPlaceholderWhenEmpty", true)
            )
        }.getOrDefault(BrandKitProfile())

        fun encodeSavedDrafts(drafts: List<SavedPosterDraft>): String {
            val array = JSONArray()
            drafts.forEach { item ->
                val d = item.draft
                val draftJson = JSONObject().apply {
                    put("templateId", d.templateId)
                    put("category", d.category.id)
                    put("badge", d.badge)
                    put("title", d.title)
                    put("message", d.message)
                    put("ownerOrShopName", d.ownerOrShopName)
                    put("phone", d.phone)
                    put("addressOrTagline", d.addressOrTagline)
                    put("photoUri", d.photoUri ?: "")
                    put("photoCropMode", d.photoCropMode.id)
                    put("photoShapeMode", d.photoShapeMode.id)
                    put("themeId", d.themeId)
                    put("fontStyle", d.fontStyle.id)
                    put("backdropStyle", d.backdropStyle.id)
                    put("aspectRatio", d.aspectRatio.id)
                    put("showWatermark", d.showWatermark)
                    put("customWidthPx", d.customWidthPx)
                    put("customHeightPx", d.customHeightPx)
                    if (d.customPrimaryColorArgb != null) put("customPrimaryColorArgb", d.customPrimaryColorArgb)
                    if (d.customSecondaryColorArgb != null) put("customSecondaryColorArgb", d.customSecondaryColorArgb)
                    put("appliedMoodId", d.appliedMoodId ?: "")
                    put("isBrandKitApplied", d.isBrandKitApplied)
                    put("logoPlaceholderLabel", d.logoPlaceholderLabel ?: "")
                    put("logoPlaceholderIcon", d.logoPlaceholderIcon?.id ?: "")
                }
                array.put(
                    JSONObject().apply {
                        put("draftId", item.draftId)
                        put("savedTitle", item.savedTitle)
                        put("languageCode", item.languageCode)
                        put("updatedAtMillis", item.updatedAtMillis)
                        put("draft", draftJson)
                    }
                )
            }
            return array.toString()
        }

        fun decodeSavedDrafts(raw: String?): List<SavedPosterDraft> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val d = obj.optJSONObject("draft") ?: continue
                        val categoryId = d.optString("category", TemplateCategory.FESTIVALS.id)
                        val cropId = d.optString("photoCropMode", PhotoCropMode.CENTER_CROP.id)
                        val shapeId = d.optString("photoShapeMode", PhotoShapeMode.CIRCLE.id)
                        val fontId = d.optString("fontStyle", PosterFontStyle.CLASSIC.id)
                        val backdropId = d.optString("backdropStyle", PosterBackdropStyle.MANDALA_FRAME.id)
                        val ratioId = d.optString("aspectRatio", PosterAspectRatio.SQUARE.id)
                        val placeholderIconId = d.optString("logoPlaceholderIcon", "")

                        val posterDraft = PosterDraft(
                            templateId = d.optString("templateId", "diwali"),
                            category = TemplateCategory.entries.firstOrNull { it.id == categoryId }
                                ?: TemplateCategory.FESTIVALS,
                            badge = d.optString("badge", ""),
                            title = d.optString("title", ""),
                            message = d.optString("message", ""),
                            ownerOrShopName = d.optString("ownerOrShopName", ""),
                            phone = d.optString("phone", ""),
                            addressOrTagline = d.optString("addressOrTagline", ""),
                            photoUri = d.optString("photoUri", "").takeIf { it.isNotBlank() },
                            photoCropMode = PhotoCropMode.entries.firstOrNull { it.id == cropId }
                                ?: PhotoCropMode.CENTER_CROP,
                            photoShapeMode = PhotoShapeMode.entries.firstOrNull { it.id == shapeId }
                                ?: PhotoShapeMode.CIRCLE,
                            themeId = d.optString("themeId", "kumkum_gold"),
                            fontStyle = PosterFontStyle.entries.firstOrNull { it.id == fontId }
                                ?: PosterFontStyle.CLASSIC,
                            backdropStyle = PosterBackdropStyle.entries.firstOrNull { it.id == backdropId }
                                ?: PosterBackdropStyle.MANDALA_FRAME,
                            aspectRatio = PosterAspectRatio.entries.firstOrNull { it.id == ratioId }
                                ?: PosterAspectRatio.SQUARE,
                            showWatermark = d.optBoolean("showWatermark", true),
                            customWidthPx = d.optInt("customWidthPx", 1200).coerceIn(512, 2160),
                            customHeightPx = d.optInt("customHeightPx", 1200).coerceIn(512, 2160),
                            customPrimaryColorArgb = if (d.has("customPrimaryColorArgb")) d.optLong("customPrimaryColorArgb") else null,
                            customSecondaryColorArgb = if (d.has("customSecondaryColorArgb")) d.optLong("customSecondaryColorArgb") else null,
                            appliedMoodId = d.optString("appliedMoodId", "").takeIf { it.isNotBlank() },
                            isBrandKitApplied = d.optBoolean("isBrandKitApplied", false),
                            logoPlaceholderLabel = d.optString("logoPlaceholderLabel", "").takeIf { it.isNotBlank() },
                            logoPlaceholderIcon = BrandLogoPlaceholderIcon.entries.firstOrNull { it.id == placeholderIconId }
                        )
                        add(
                            SavedPosterDraft(
                                draftId = obj.optString("draftId"),
                                savedTitle = obj.optString("savedTitle"),
                                languageCode = obj.optString("languageCode", "hi"),
                                updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                                draft = posterDraft
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
