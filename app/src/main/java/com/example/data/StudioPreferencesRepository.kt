package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.billing.MandateStatus
import com.example.billing.RecurringMandateRecord
import com.example.billing.SubscriptionManager
import com.example.model.ActiveSubscriptionState
import com.example.model.BillingCycle
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.BrandKitProfile
import com.example.model.MerchantUpiConfig
import com.example.model.ParticleDensity
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterAnimationStyle
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTextScale
import com.example.model.ProductOfferItem
import com.example.model.ReelMusicTrack
import com.example.model.SavedPosterDraft
import com.example.model.ShopBusinessType
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.example.model.VoiceOverMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.studioDataStore by preferencesDataStore(name = "utsav_bhasha_prefs")

data class StudioPreferences(
    val languageCode: String = "hi",
    val isProUnlocked: Boolean = false,
    val upiId: String = MerchantUpiConfig.PAYMENT_PROVIDER,
    val upiMerchantName: String = MerchantUpiConfig.MERCHANT_NAME,
    val savedShopName: String = "",
    val savedPhone: String = "",
    val savedAddress: String = "",
    val savedLogoUri: String? = null,
    val customGeminiApiKey: String = "",
    val preferredGeminiModel: String = "gemini-3.8-flash",
    val useFirebaseCloudAi: Boolean = false,
    val welcomeSoundEnabled: Boolean = true,
    val occasionRemindersEnabled: Boolean = false,
    val activeSubscription: ActiveSubscriptionState = ActiveSubscriptionState(),
    val aiDesignerQuotaDate: String = "",
    val aiDesignerUsedToday: Int = 0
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
        val WELCOME_SOUND_ENABLED = booleanPreferencesKey("welcome_sound_enabled")
        val OCCASION_REMINDERS_ENABLED = booleanPreferencesKey("occasion_reminders_enabled")
        val BRAND_KIT_JSON = stringPreferencesKey("brand_kit_profile_json")
        val BRAND_PROFILES_JSON = stringPreferencesKey("saved_brand_profiles_json")
        val SAVED_DRAFTS_JSON = stringPreferencesKey("saved_poster_drafts_json")
        val SUBSCRIPTION_JSON = stringPreferencesKey("active_subscription_json")
        val MANDATE_LEDGER_JSON = stringPreferencesKey("recurring_mandate_ledger_json")
        val LAST_USER_ID = stringPreferencesKey("last_active_user_id")
        val AI_DESIGNER_QUOTA_DATE = stringPreferencesKey("ai_designer_quota_date")
        val AI_DESIGNER_USED_TODAY = intPreferencesKey("ai_designer_used_today")
    }

    val preferences: Flow<StudioPreferences> = context.studioDataStore.data.map { prefs ->
        val rawSub = prefs[Keys.SUBSCRIPTION_JSON]
        val rawDecodedSub = if (!rawSub.isNullOrBlank()) {
            decodeSubscription(rawSub)
        } else {
            ActiveSubscriptionState()
        }
        val decodedSub = SubscriptionManager.evaluateAndAdvanceCycle(rawDecodedSub).state
        val effectivePro = decodedSub.isProAccessActive()
        StudioPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "hi",
            isProUnlocked = effectivePro,
            upiId = MerchantUpiConfig.PAYMENT_PROVIDER,
            upiMerchantName = MerchantUpiConfig.MERCHANT_NAME,
            savedShopName = prefs[Keys.SHOP_NAME] ?: "",
            savedPhone = prefs[Keys.PHONE] ?: "",
            savedAddress = prefs[Keys.ADDRESS] ?: "",
            savedLogoUri = prefs[Keys.LOGO_URI]?.takeIf { it.isNotBlank() },
            customGeminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            preferredGeminiModel = prefs[Keys.GEMINI_MODEL]?.takeIf { it.isNotBlank() } ?: "gemini-3.8-flash",
            useFirebaseCloudAi = prefs[Keys.USE_FIREBASE_AI] ?: false,
            welcomeSoundEnabled = prefs[Keys.WELCOME_SOUND_ENABLED] ?: true,
            occasionRemindersEnabled = prefs[Keys.OCCASION_REMINDERS_ENABLED] ?: false,
            activeSubscription = decodedSub,
            aiDesignerQuotaDate = prefs[Keys.AI_DESIGNER_QUOTA_DATE] ?: "",
            aiDesignerUsedToday = prefs[Keys.AI_DESIGNER_USED_TODAY] ?: 0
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

    val savedBrandProfiles: Flow<List<BrandKitProfile>> = context.studioDataStore.data.map { prefs ->
        decodeBrandProfiles(prefs[Keys.BRAND_PROFILES_JSON])
    }

    val mandateLedger: Flow<List<RecurringMandateRecord>> = context.studioDataStore.data.map { prefs ->
        decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON])
    }

    suspend fun setLanguageCode(code: String) {
        context.studioDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun syncSessionOwner(userId: String) {
        val normalizedUid = userId.trim()
        context.studioDataStore.edit { prefs ->
            val previousUid = prefs[Keys.LAST_USER_ID].orEmpty()
            if (previousUid != normalizedUid) {
                prefs[Keys.PRO_UNLOCKED] = false
                prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(ActiveSubscriptionState())
                prefs[Keys.MANDATE_LEDGER_JSON] = "[]"
                prefs[Keys.LAST_USER_ID] = normalizedUid
            }
        }
    }

    suspend fun clearSessionSubscription() {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PRO_UNLOCKED] = false
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(ActiveSubscriptionState())
            prefs[Keys.MANDATE_LEDGER_JSON] = "[]"
            prefs[Keys.LAST_USER_ID] = ""
        }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PRO_UNLOCKED] = unlocked
            if (unlocked) {
                val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
                if (current.activeTier == SubscriptionPlanTier.FREE) {
                    val proSub = SubscriptionManager.initiateSubscription(
                        tier = SubscriptionPlanTier.PRO_BUNDLE,
                        selectedCycle = SubscriptionManager.DEFAULT_BILLING_CYCLE
                    )
                    prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(proSub)
                    val ledger = upsertLedgerForActivation(
                        existing = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON]),
                        activatedState = proSub
                    )
                    prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(ledger)
                }
            } else {
                prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(ActiveSubscriptionState())
                val ledger = markActiveMandatesCancelled(decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON]))
                prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(ledger)
            }
        }
    }

    suspend fun initiatePlan(
        tier: SubscriptionPlanTier,
        cycle: BillingCycle = SubscriptionManager.DEFAULT_BILLING_CYCLE,
        nowMillis: Long = System.currentTimeMillis(),
        mandateProvider: String = MerchantUpiConfig.PAYMENT_PROVIDER
    ): ActiveSubscriptionState {
        val newState = SubscriptionManager.initiateSubscription(
            tier = tier,
            selectedCycle = cycle,
            nowMillis = nowMillis,
            mandateProvider = mandateProvider
        )
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(newState)
            prefs[Keys.PRO_UNLOCKED] = newState.isProAccessActive(nowMillis)
            val existingLedger = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON])
            val updatedLedger = if (tier == SubscriptionPlanTier.FREE) {
                markActiveMandatesCancelled(existingLedger)
            } else {
                upsertLedgerForActivation(existingLedger, newState)
            }
            prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(updatedLedger)
        }
        return newState
    }

    suspend fun syncRecurringMandateIfDue(
        nowMillis: Long = System.currentTimeMillis()
    ): ActiveSubscriptionState? {
        var rolledState: ActiveSubscriptionState? = null
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            val result = SubscriptionManager.evaluateAndAdvanceCycle(current, nowMillis)
            if (result.didRollover) {
                prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(result.state)
                prefs[Keys.PRO_UNLOCKED] = result.state.isProAccessActive(nowMillis)
                val existingLedger = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON])
                val updatedLedger = updateLedgerForRollover(
                    existing = existingLedger,
                    rolledState = result.state,
                    rolledAtMillis = nowMillis
                )
                prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(updatedLedger)
                rolledState = result.state
            }
        }
        return rolledState
    }

    suspend fun saveSubscription(state: ActiveSubscriptionState) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(state)
            prefs[Keys.PRO_UNLOCKED] = state.isProAccessActive()
            val existingLedger = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON])
            val updatedLedger = if (state.activeTier == SubscriptionPlanTier.FREE) {
                markActiveMandatesCancelled(existingLedger)
            } else {
                upsertLedgerForActivation(existingLedger, state)
            }
            prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(updatedLedger)
        }
    }

    suspend fun cancelAutoPay(): ActiveSubscriptionState {
        var updated = ActiveSubscriptionState()
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            updated = SubscriptionManager.cancelRecurringMandate(current)
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(updated)
            prefs[Keys.PRO_UNLOCKED] = updated.isProAccessActive()
            val updatedLedger = markMandateStatus(
                existing = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON]),
                mandateId = updated.mandateReference,
                status = MandateStatus.CANCELLED,
                nextBillingAtMillis = 0L
            )
            prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(updatedLedger)
        }
        return updated
    }

    suspend fun resumeMandate(nowMillis: Long = System.currentTimeMillis()): ActiveSubscriptionState {
        var updated = ActiveSubscriptionState()
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            updated = SubscriptionManager.resumeRecurringMandate(current, nowMillis)
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(updated)
            prefs[Keys.PRO_UNLOCKED] = updated.isProAccessActive(nowMillis)
            val updatedLedger = markMandateStatus(
                existing = decodeMandateLedger(prefs[Keys.MANDATE_LEDGER_JSON]),
                mandateId = updated.mandateReference,
                status = SubscriptionManager.mandateStatusOf(updated),
                nextBillingAtMillis = updated.autoPayStartOrNextDateMillis
            )
            prefs[Keys.MANDATE_LEDGER_JSON] = encodeMandateLedger(updatedLedger)
        }
        return updated
    }

    suspend fun applyReferralBonus(days: Int = 3): ActiveSubscriptionState {
        var updated = ActiveSubscriptionState()
        context.studioDataStore.edit { prefs ->
            val current = decodeSubscription(prefs[Keys.SUBSCRIPTION_JSON])
            updated = SubscriptionCatalog.activateReferralBonus(current, days)
            prefs[Keys.SUBSCRIPTION_JSON] = encodeSubscription(updated)
            prefs[Keys.PRO_UNLOCKED] = updated.isProAccessActive()
        }
        return updated
    }

    suspend fun setWelcomeSoundEnabled(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.WELCOME_SOUND_ENABLED] = enabled }
    }

    suspend fun setOccasionRemindersEnabled(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.OCCASION_REMINDERS_ENABLED] = enabled }
    }

    suspend fun consumeFreeAiDesignCredit(todayKey: String): Int {
        var nextUsed = 0
        context.studioDataStore.edit { prefs ->
            val currentDate = prefs[Keys.AI_DESIGNER_QUOTA_DATE].orEmpty()
            val currentUsed = if (currentDate == todayKey) {
                (prefs[Keys.AI_DESIGNER_USED_TODAY] ?: 0).coerceAtLeast(0)
            } else {
                0
            }
            nextUsed = currentUsed + 1
            prefs[Keys.AI_DESIGNER_QUOTA_DATE] = todayKey
            prefs[Keys.AI_DESIGNER_USED_TODAY] = nextUsed
        }
        return nextUsed
    }

    suspend fun updateUpiDetails(upiId: String, merchantName: String) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.UPI_ID] = MerchantUpiConfig.PAYMENT_PROVIDER
            prefs[Keys.UPI_MERCHANT] = MerchantUpiConfig.MERCHANT_NAME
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

    suspend fun saveBrandKit(profile: BrandKitProfile, maxProfiles: Int = 4) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.BRAND_KIT_JSON] = encodeBrandKit(profile)
            prefs[Keys.SHOP_NAME] = profile.brandName.trim()
            prefs[Keys.PHONE] = profile.phone.trim()
            prefs[Keys.ADDRESS] = profile.addressOrTagline.trim()
            prefs[Keys.LOGO_URI] = profile.logoUri.orEmpty()
            if (profile.brandName.isNotBlank()) {
                val existing = decodeBrandProfiles(prefs[Keys.BRAND_PROFILES_JSON]).toMutableList()
                existing.removeAll { it.brandName.equals(profile.brandName.trim(), ignoreCase = true) }
                existing.add(0, profile)
                prefs[Keys.BRAND_PROFILES_JSON] = encodeBrandProfiles(existing.take(maxProfiles.coerceIn(1, 4)))
            }
        }
    }

    suspend fun deleteBrandProfile(brandName: String) {
        context.studioDataStore.edit { prefs ->
            val updated = decodeBrandProfiles(prefs[Keys.BRAND_PROFILES_JSON])
                .filterNot { it.brandName.equals(brandName.trim(), ignoreCase = true) }
            prefs[Keys.BRAND_PROFILES_JSON] = encodeBrandProfiles(updated)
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
            put("renewalTier", state.renewalTier.id)
            put("renewalCycle", state.renewalCycle.id)
            put("renewalAmountInr", state.renewalAmountInr)
            put("referralBonusExpiryMillis", state.referralBonusExpiryMillis)
            put("referralSharesCount", state.referralSharesCount)
        }.toString()

        fun decodeSubscription(raw: String?): ActiveSubscriptionState {
            if (raw.isNullOrBlank()) return ActiveSubscriptionState()
            return runCatching {
                val obj = JSONObject(raw)
                val tier = SubscriptionPlanTier.fromId(obj.optString("activeTier", SubscriptionPlanTier.FREE.id))
                val periodEnd = obj.optLong("currentPeriodEndMillis", 0L)
                val defaultTrialEnd = if (tier == SubscriptionPlanTier.TRIAL_297) periodEnd else 0L
                val defaultRenewalTier = SubscriptionCatalog.defaultRenewalTierFor(tier)
                val defaultRenewalAmt = SubscriptionCatalog.defaultRenewalAmountFor(tier)
                val renewalTier = if (obj.has("renewalTier")) {
                    SubscriptionPlanTier.fromId(obj.optString("renewalTier", defaultRenewalTier.id))
                } else {
                    defaultRenewalTier
                }
                val renewalCycle = if (obj.has("renewalCycle")) {
                    BillingCycle.fromId(obj.optString("renewalCycle", BillingCycle.THREE_MONTHS.id))
                } else {
                    BillingCycle.THREE_MONTHS
                }
                val renewalAmount = if (obj.has("renewalAmountInr")) {
                    obj.optInt("renewalAmountInr", defaultRenewalAmt)
                } else {
                    defaultRenewalAmt
                }
                ActiveSubscriptionState(
                    activeTier = tier,
                    billingCycle = BillingCycle.fromId(obj.optString("billingCycle", BillingCycle.THREE_MONTHS.id)),
                    activatedAtMillis = obj.optLong("activatedAtMillis", 0L),
                    currentPeriodEndMillis = periodEnd,
                    autoPayEnabled = obj.optBoolean("autoPayEnabled", false),
                    autoPayStartOrNextDateMillis = obj.optLong("autoPayStartOrNextDateMillis", 0L),
                    microPackRemainingExports = obj.optInt("microPackRemainingExports", 0).coerceIn(0, 5),
                    trialEndMillis = obj.optLong("trialEndMillis", defaultTrialEnd),
                    mandateReference = obj.optString("mandateReference", ""),
                    mandateProvider = obj.optString("mandateProvider", MerchantUpiConfig.PAYMENT_PROVIDER),
                    autoVerified = obj.optBoolean("autoVerified", tier != SubscriptionPlanTier.FREE),
                    renewalTier = renewalTier,
                    renewalCycle = renewalCycle,
                    renewalAmountInr = renewalAmount,
                    referralBonusExpiryMillis = obj.optLong("referralBonusExpiryMillis", 0L),
                    referralSharesCount = obj.optInt("referralSharesCount", 0)
                )
            }.getOrDefault(ActiveSubscriptionState())
        }

        fun encodeBrandKit(profile: BrandKitProfile): String = buildBrandKitJson(profile).toString()

        private fun buildBrandKitJson(profile: BrandKitProfile): JSONObject = JSONObject().apply {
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
            put("businessType", profile.businessType.id)
        }

        fun decodeBrandKit(raw: String): BrandKitProfile = runCatching {
            parseBrandKitJson(JSONObject(raw))
        }.getOrDefault(BrandKitProfile())

        private fun parseBrandKitJson(obj: JSONObject): BrandKitProfile {
            val fontId = obj.optString("preferredFontStyle", PosterFontStyle.CLASSIC.id)
            val placeholderIconId = obj.optString(
                "logoPlaceholderIcon",
                BrandLogoPlaceholderIcon.STOREFRONT.id
            )
            val bizId = obj.optString("businessType", ShopBusinessType.GENERAL.id)
            return BrandKitProfile(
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
                useLogoPlaceholderWhenEmpty = obj.optBoolean("useLogoPlaceholderWhenEmpty", true),
                businessType = ShopBusinessType.entries.firstOrNull { it.id == bizId }
                    ?: ShopBusinessType.GENERAL
            )
        }

        fun encodeBrandProfiles(profiles: List<BrandKitProfile>): String {
            val array = JSONArray()
            profiles.forEach { array.put(buildBrandKitJson(it)) }
            return array.toString()
        }

        fun decodeBrandProfiles(raw: String?): List<BrandKitProfile> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        add(parseBrandKitJson(obj))
                    }
                }
            }.getOrDefault(emptyList())
        }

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
                    put("photoRemovedBgUri", d.photoRemovedBgUri ?: "")
                    put("photoOffsetX", d.photoOffsetX.toDouble())
                    put("photoOffsetY", d.photoOffsetY.toDouble())
                    put("photoZoom", d.photoZoom.toDouble())
                    put("photoCropMode", d.photoCropMode.id)
                    put("photoShapeMode", d.photoShapeMode.id)
                    put("qrContent", d.qrContent)
                    put("qrLabel", d.qrLabel)
                    put("qrOffsetX", d.qrOffsetX.toDouble())
                    put("qrOffsetY", d.qrOffsetY.toDouble())
                    put("qrScale", d.qrScale.toDouble())
                    put("animationStyle", d.animationStyle.id)
                    put("particleDensity", d.particleDensity.id)
                    put("reelMusicTrack", d.reelMusicTrack.id)
                    put("customMusicUri", d.customMusicUri ?: "")
                    put("customMusicName", d.customMusicName ?: "")
                    put("voiceOverMode", d.voiceOverMode.id)
                    put("voiceOverUri", d.voiceOverUri ?: "")
                    put("voiceOverName", d.voiceOverName ?: "")
                    put("voiceOverScript", d.voiceOverScript)
                    put("musicVolume", d.musicVolume.toDouble())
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
                    put("offerStamp", d.offerStamp)
                    put("textScale", d.textScale.id)
                    put("ctaBannerText", d.ctaBannerText)
                    put("recipientCustomerName", d.recipientCustomerName)
                    put("originalPriceStrike", d.originalPriceStrike)
                    put("offerPrice", d.offerPrice)
                    put("discountTag", d.discountTag)
                    if (d.productItems.isNotEmpty()) {
                        val prodArr = JSONArray()
                        d.productItems.take(4).forEach { prod ->
                            prodArr.put(
                                JSONObject().apply {
                                    put("name", prod.name)
                                    put("originalPrice", prod.originalPrice)
                                    put("offerPrice", prod.offerPrice)
                                    put("imageUri", prod.imageUri ?: "")
                                }
                            )
                        }
                        put("productItems", prodArr)
                    }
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
                        val textScaleId = d.optString("textScale", PosterTextScale.STANDARD.id)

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
                            photoRemovedBgUri = d.optString("photoRemovedBgUri", "").takeIf { it.isNotBlank() },
                            photoCropMode = PhotoCropMode.entries.firstOrNull { it.id == cropId }
                                ?: PhotoCropMode.CENTER_CROP,
                            photoShapeMode = PhotoShapeMode.entries.firstOrNull { it.id == shapeId }
                                ?: PhotoShapeMode.CIRCLE,
                            qrContent = d.optString("qrContent", ""),
                            qrLabel = d.optString("qrLabel", "Scan Me"),
                            animationStyle = PosterAnimationStyle.fromId(d.optString("animationStyle", PosterAnimationStyle.NONE.id)),
                            particleDensity = ParticleDensity.fromId(d.optString("particleDensity", ParticleDensity.FESTIVE.id)),
                            reelMusicTrack = ReelMusicTrack.fromId(d.optString("reelMusicTrack", ReelMusicTrack.NONE.id)),
                            customMusicUri = d.optString("customMusicUri", "").takeIf { it.isNotBlank() },
                            customMusicName = d.optString("customMusicName", "").takeIf { it.isNotBlank() },
                            voiceOverMode = VoiceOverMode.fromId(d.optString("voiceOverMode", VoiceOverMode.NONE.id)),
                            voiceOverUri = d.optString("voiceOverUri", "").takeIf { it.isNotBlank() },
                            voiceOverName = d.optString("voiceOverName", "").takeIf { it.isNotBlank() },
                            voiceOverScript = d.optString("voiceOverScript", ""),
                            musicVolume = d.optDouble("musicVolume", 0.72).toFloat().coerceIn(0f, 1f),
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
                            logoPlaceholderIcon = BrandLogoPlaceholderIcon.entries.firstOrNull { it.id == placeholderIconId },
                            offerStamp = d.optString("offerStamp", ""),
                            textScale = PosterTextScale.entries.firstOrNull { it.id == textScaleId }
                                ?: PosterTextScale.STANDARD,
                            ctaBannerText = d.optString("ctaBannerText", ""),
                            recipientCustomerName = d.optString("recipientCustomerName", ""),
                            originalPriceStrike = d.optString("originalPriceStrike", ""),
                            offerPrice = d.optString("offerPrice", ""),
                            discountTag = d.optString("discountTag", ""),
                            productItems = buildList {
                                val arr = d.optJSONArray("productItems")
                                if (arr != null) {
                                    for (j in 0 until arr.length().coerceAtMost(4)) {
                                        val pObj = arr.optJSONObject(j) ?: continue
                                        add(
                                            ProductOfferItem(
                                                name = pObj.optString("name", ""),
                                                originalPrice = pObj.optString("originalPrice", ""),
                                                offerPrice = pObj.optString("offerPrice", ""),
                                                imageUri = pObj.optString("imageUri", "").takeIf { it.isNotBlank() }
                                            )
                                        )
                                    }
                                }
                            }
                        ).clampedWithTransforms(
                            photoX = d.optDouble("photoOffsetX", 0.0).toFloat(),
                            photoY = d.optDouble("photoOffsetY", 0.0).toFloat(),
                            zoom = d.optDouble("photoZoom", 1.0).toFloat(),
                            qrX = d.optDouble("qrOffsetX", 0.34).toFloat(),
                            qrY = d.optDouble("qrOffsetY", -0.32).toFloat(),
                            qrSizeScale = d.optDouble("qrScale", 1.0).toFloat()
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
        fun encodeMandateLedger(records: List<RecurringMandateRecord>): String {
            val array = JSONArray()
            records.forEach { rec ->
                array.put(
                    JSONObject().apply {
                        put("mandateId", rec.mandateId)
                        put("activatedTier", rec.activatedTier.id)
                        put("activatedCycle", rec.activatedCycle.id)
                        put("renewalTier", rec.renewalTier.id)
                        put("baseMonthlyRateInr", rec.baseMonthlyRateInr)
                        put("renewalCycle", rec.renewalCycle.id)
                        put("renewalAmountInr", rec.renewalAmountInr)
                        put("status", rec.status.name)
                        put("initiatedAtMillis", rec.initiatedAtMillis)
                        put("nextBillingAtMillis", rec.nextBillingAtMillis)
                        put("lastRolledOverAtMillis", rec.lastRolledOverAtMillis)
                        put("cycleCount", rec.cycleCount)
                        put("provider", rec.provider)
                    }
                )
            }
            return array.toString()
        }

        fun decodeMandateLedger(raw: String?): List<RecurringMandateRecord> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = JSONArray(raw)
                buildList {
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val statusStr = obj.optString("status", MandateStatus.ACTIVE.name)
                        val status = MandateStatus.entries.firstOrNull { it.name == statusStr }
                            ?: MandateStatus.ACTIVE
                        val activatedTier = SubscriptionPlanTier.fromId(obj.optString("activatedTier"))
                        val renewalTier = SubscriptionPlanTier.fromId(obj.optString("renewalTier"))
                        add(
                            RecurringMandateRecord(
                                mandateId = obj.optString("mandateId", ""),
                                activatedTier = activatedTier,
                                activatedCycle = BillingCycle.fromId(obj.optString("activatedCycle")),
                                renewalTier = renewalTier,
                                baseMonthlyRateInr = obj.optInt("baseMonthlyRateInr", 0),
                                renewalCycle = BillingCycle.fromId(obj.optString("renewalCycle")),
                                renewalAmountInr = obj.optInt("renewalAmountInr", 0),
                                status = status,
                                initiatedAtMillis = obj.optLong("initiatedAtMillis", 0L),
                                nextBillingAtMillis = obj.optLong("nextBillingAtMillis", 0L),
                                lastRolledOverAtMillis = obj.optLong("lastRolledOverAtMillis", 0L),
                                cycleCount = obj.optInt("cycleCount", 1).coerceAtLeast(1),
                                provider = obj.optString("provider", MerchantUpiConfig.PAYMENT_PROVIDER)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        private fun markActiveMandatesCancelled(
            existing: List<RecurringMandateRecord>
        ): List<RecurringMandateRecord> = existing.map { rec ->
            if (rec.status == MandateStatus.ACTIVE) {
                rec.copy(status = MandateStatus.CANCELLED, nextBillingAtMillis = 0L)
            } else {
                rec
            }
        }

        private fun upsertLedgerForActivation(
            existing: List<RecurringMandateRecord>,
            activatedState: ActiveSubscriptionState
        ): List<RecurringMandateRecord> {
            val newRecord = SubscriptionManager.buildMandateRecord(activatedState) ?: return existing
            val deactivatedOld = markActiveMandatesCancelled(existing)
                .filterNot { it.mandateId == newRecord.mandateId }
            return (listOf(newRecord) + deactivatedOld).take(30)
        }

        private fun updateLedgerForRollover(
            existing: List<RecurringMandateRecord>,
            rolledState: ActiveSubscriptionState,
            rolledAtMillis: Long
        ): List<RecurringMandateRecord> {
            val idx = existing.indexOfFirst { it.mandateId == rolledState.mandateReference }
            if (idx < 0) {
                val created = SubscriptionManager.buildMandateRecord(rolledState)?.copy(
                    lastRolledOverAtMillis = rolledAtMillis,
                    cycleCount = 2
                ) ?: return existing
                return (listOf(created) + existing).take(30)
            }
            return existing.mapIndexed { index, rec ->
                if (index == idx) {
                    rec.copy(
                        renewalTier = rolledState.renewalTier,
                        renewalCycle = rolledState.renewalCycle,
                        renewalAmountInr = rolledState.renewalAmountInr,
                        status = MandateStatus.ACTIVE,
                        nextBillingAtMillis = rolledState.autoPayStartOrNextDateMillis,
                        lastRolledOverAtMillis = rolledAtMillis,
                        cycleCount = rec.cycleCount + 1
                    )
                } else {
                    rec
                }
            }
        }

        private fun markMandateStatus(
            existing: List<RecurringMandateRecord>,
            mandateId: String,
            status: MandateStatus,
            nextBillingAtMillis: Long
        ): List<RecurringMandateRecord> {
            if (mandateId.isBlank()) return markActiveMandatesCancelled(existing)
            return existing.map { rec ->
                if (rec.mandateId == mandateId) {
                    rec.copy(status = status, nextBillingAtMillis = nextBillingAtMillis)
                } else {
                    rec
                }
            }
        }
    }
}
