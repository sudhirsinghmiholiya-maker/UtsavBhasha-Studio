package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.model.ActiveSubscriptionState
import com.example.model.AdminAccessPolicy
import com.example.model.AdminGlobalConfigState
import com.example.model.AdminLiveAnalyticsState
import com.example.model.GlobalMarketMode
import com.example.model.BillingCycle
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAspectRatio
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTextScale
import com.example.model.SavedPosterDraft
import com.example.model.ShopBusinessType
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = Firebase.auth
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class UserAccountDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val shopName: String = "",
    val address: String = "",
    val preferredLanguage: String = "hi",
    val activeTierId: String = SubscriptionPlanTier.FREE.id,
    val billingCycleId: String = BillingCycle.THREE_MONTHS.id,
    val periodEndMillis: Long = 0L,
    val renewalTierId: String = SubscriptionPlanTier.FREE.id,
    val renewalAmountInr: Long = 0L,
    val mandateActive: Boolean = false,
    val mandateReference: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toActiveSubscriptionState(): ActiveSubscriptionState {
        val tier = SubscriptionPlanTier.fromId(activeTierId)
        val cycle = BillingCycle.fromId(billingCycleId)
        val renewalTier = SubscriptionPlanTier.fromId(renewalTierId)
        return ActiveSubscriptionState(
            activeTier = tier,
            billingCycle = cycle,
            activatedAtMillis = createdAt?.toDate()?.time ?: 0L,
            currentPeriodEndMillis = periodEndMillis,
            autoPayEnabled = mandateActive,
            autoPayStartOrNextDateMillis = if (mandateActive) periodEndMillis else 0L,
            microPackRemainingExports = 0,
            trialEndMillis = if (tier == SubscriptionPlanTier.TRIAL_297) periodEndMillis else 0L,
            mandateReference = mandateReference,
            mandateProvider = com.example.model.MerchantUpiConfig.PAYMENT_PROVIDER,
            autoVerified = tier != SubscriptionPlanTier.FREE,
            renewalTier = if (renewalTier == SubscriptionPlanTier.FREE) SubscriptionCatalog.defaultRenewalTierFor(tier) else renewalTier,
            renewalCycle = BillingCycle.THREE_MONTHS,
            renewalAmountInr = renewalAmountInr.toInt()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudBrandProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val brandName: String = "",
    val phone: String = "",
    val addressOrTagline: String = "",
    val primaryColorArgb: Long = 0xFF8E1C1AL,
    val secondaryColorArgb: Long = 0xFFFBBF24L,
    val preferredFontStyleId: String = PosterFontStyle.CLASSIC.id,
    val logoPlaceholderIconId: String = BrandLogoPlaceholderIcon.STOREFRONT.id,
    val usePlaceholderLogo: Boolean = true,
    val businessTypeId: String = ShopBusinessType.GENERAL.id,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toBrandKitProfile(): BrandKitProfile = BrandKitProfile(
        brandName = brandName,
        phone = phone,
        addressOrTagline = addressOrTagline,
        primaryColorArgb = primaryColorArgb,
        secondaryColorArgb = secondaryColorArgb,
        preferredFontStyle = PosterFontStyle.entries.firstOrNull { it.id == preferredFontStyleId }
            ?: PosterFontStyle.CLASSIC,
        logoPlaceholderIcon = BrandLogoPlaceholderIcon.entries.firstOrNull { it.id == logoPlaceholderIconId }
            ?: BrandLogoPlaceholderIcon.STOREFRONT,
        useLogoPlaceholderWhenEmpty = usePlaceholderLogo,
        businessType = ShopBusinessType.entries.firstOrNull { it.id == businessTypeId }
            ?: ShopBusinessType.GENERAL
    )
}

@Keep
@IgnoreExtraProperties
data class CloudPosterDraftDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val savedTitle: String = "",
    val templateId: String = "diwali",
    val categoryId: String = TemplateCategory.FESTIVALS.id,
    val languageCode: String = "hi",
    val badge: String = "",
    val title: String = "",
    val message: String = "",
    val ownerOrShopName: String = "",
    val phone: String = "",
    val addressOrTagline: String = "",
    val themeId: String = "kumkum_gold",
    val fontStyleId: String = PosterFontStyle.CLASSIC.id,
    val backdropStyleId: String = PosterBackdropStyle.MANDALA_FRAME.id,
    val aspectRatioId: String = PosterAspectRatio.SQUARE.id,
    val offerStamp: String = "",
    val ctaBannerText: String = "",
    val brandKitApplied: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toSavedPosterDraft(): SavedPosterDraft = SavedPosterDraft(
        draftId = id,
        savedTitle = savedTitle,
        languageCode = languageCode,
        updatedAtMillis = (updatedAt ?: createdAt)?.toDate()?.time ?: System.currentTimeMillis(),
        draft = PosterDraft(
            templateId = templateId,
            category = TemplateCategory.entries.firstOrNull { it.id == categoryId }
                ?: TemplateCategory.FESTIVALS,
            badge = badge,
            title = title,
            message = message,
            ownerOrShopName = ownerOrShopName,
            phone = phone,
            addressOrTagline = addressOrTagline,
            photoCropMode = PhotoCropMode.CENTER_CROP,
            photoShapeMode = PhotoShapeMode.CIRCLE,
            themeId = themeId,
            fontStyle = PosterFontStyle.entries.firstOrNull { it.id == fontStyleId }
                ?: PosterFontStyle.CLASSIC,
            backdropStyle = PosterBackdropStyle.entries.firstOrNull { it.id == backdropStyleId }
                ?: PosterBackdropStyle.MANDALA_FRAME,
            aspectRatio = PosterAspectRatio.entries.firstOrNull { it.id == aspectRatioId }
                ?: PosterAspectRatio.SQUARE,
            isBrandKitApplied = brandKitApplied,
            offerStamp = offerStamp,
            textScale = PosterTextScale.STANDARD,
            ctaBannerText = ctaBannerText
        )
    )
}

@Keep
@IgnoreExtraProperties
data class GlobalAppConfigDoc(
    @DocumentId val id: String = "",
    val bannerAdsEnabled: Boolean = true,
    val aiGeneratorEnabled: Boolean = true,
    val freeTrialEnabled: Boolean = true,
    val maintenanceBannerEnabled: Boolean = false,
    val announcementBannerText: String = "",
    val merchantUpiId: String = "",
    val dodoUsdPaymentId: String = "",
    val planPricingJson: String = "",
    val marketMode: String = GlobalMarketMode.AUTO.id,
    val extraFlagsJson: String = "",
    val updatedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toConfigState(): AdminGlobalConfigState = AdminGlobalConfigState(
        bannerAdsEnabled = bannerAdsEnabled,
        aiGeneratorEnabled = aiGeneratorEnabled,
        freeTrialEnabled = freeTrialEnabled,
        maintenanceBannerEnabled = maintenanceBannerEnabled,
        announcementBannerText = announcementBannerText,
        merchantUpiId = merchantUpiId,
        dodoUsdPaymentId = dodoUsdPaymentId,
        planPricingJson = planPricingJson,
        marketMode = GlobalMarketMode.fromId(marketMode).id,
        extraFlagsJson = extraFlagsJson,
        updatedByEmail = updatedByEmail,
        updatedAtMillis = (updatedAt ?: createdAt)?.toDate()?.time ?: 0L,
        hasRemoteDoc = true
    )
}

class FirestoreUserSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            resolveFirestoreDatabaseId(context)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserAccount(userId: String): Flow<UserAccountDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for profile stream." }
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserAccountDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeBrandProfiles(userId: String): Flow<List<BrandKitProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for brandProfiles stream." }
        val colRef = db.collection("users").document(uid).collection("brandProfiles")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudBrandProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toBrandKitProfile() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedDrafts(userId: String): Flow<List<SavedPosterDraft>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for savedDrafts stream." }
        val colRef = db.collection("users").document(uid).collection("savedDrafts")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPosterDraftDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toSavedPosterDraft() }
                        .sortedByDescending { it.updatedAtMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserRegistered(
        displayName: String,
        email: String,
        preferredLanguage: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().take(80),
                    "email" to email.trim().take(120),
                    "phoneNumber" to "",
                    "shopName" to "",
                    "address" to "",
                    "preferredLanguage" to preferredLanguage.trim().ifBlank { "hi" }.take(10),
                    "activeTierId" to SubscriptionPlanTier.FREE.id,
                    "billingCycleId" to BillingCycle.THREE_MONTHS.id,
                    "periodEndMillis" to 0L,
                    "renewalTierId" to SubscriptionPlanTier.FREE.id,
                    "renewalAmountInr" to 0L,
                    "mandateActive" to false,
                    "mandateReference" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to displayName.trim().take(80),
                        "email" to email.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAccountContactProfile(
        displayName: String,
        phoneNumber: String,
        shopName: String,
        address: String,
        preferredLanguage: String
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val email = auth.currentUser?.email.orEmpty().take(120)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().take(80),
                        "email" to email,
                        "phoneNumber" to phoneNumber.trim().take(24),
                        "shopName" to shopName.trim().take(100),
                        "address" to address.trim().take(180),
                        "preferredLanguage" to preferredLanguage.trim().ifBlank { "hi" }.take(10),
                        "activeTierId" to SubscriptionPlanTier.FREE.id,
                        "billingCycleId" to BillingCycle.THREE_MONTHS.id,
                        "periodEndMillis" to 0L,
                        "renewalTierId" to SubscriptionPlanTier.FREE.id,
                        "renewalAmountInr" to 0L,
                        "mandateActive" to false,
                        "mandateReference" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to displayName.trim().take(80),
                        "phoneNumber" to phoneNumber.trim().take(24),
                        "shopName" to shopName.trim().take(100),
                        "address" to address.trim().take(180),
                        "preferredLanguage" to preferredLanguage.trim().ifBlank { "hi" }.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun currentUserId(): String? = auth.currentUser?.uid

    suspend fun getCurrentIdToken(): String? {
        return try {
            auth.currentUser?.getIdToken(false)?.await()?.token
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun refreshUserAccountOnce(userId: String): Result<UserAccountDoc?> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch for account refresh." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get(com.google.firebase.firestore.Source.SERVER).await()
            val doc = if (snapshot.exists()) {
                snapshot.toObject(
                    UserAccountDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
            Result.success(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncSubscriptionState(state: ActiveSubscriptionState): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
            // Paid subscription entitlements are server-authoritative (written by Dodo Webhook Admin SDK).
            // Only verified Admin may write entitlement fields directly for support/testing.
            if (!AdminAccessPolicy.isVerifiedAdmin(user.email, user.isEmailVerified)) {
                return Result.success(Unit)
            }
            val uid = user.uid
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            val validPeriodEnd = state.currentPeriodEndMillis.coerceAtLeast(0L)
            val validRenewalAmt = state.renewalAmountInr.coerceIn(0, 50000).toLong()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to (user?.displayName ?: "").take(80),
                        "email" to (user?.email ?: "").take(120),
                        "phoneNumber" to "",
                        "shopName" to "",
                        "address" to "",
                        "preferredLanguage" to "hi",
                        "activeTierId" to state.activeTier.id,
                        "billingCycleId" to state.billingCycle.id,
                        "periodEndMillis" to validPeriodEnd,
                        "renewalTierId" to state.renewalTier.id,
                        "renewalAmountInr" to validRenewalAmt,
                        "mandateActive" to state.autoPayEnabled,
                        "mandateReference" to state.mandateReference.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "activeTierId" to state.activeTier.id,
                        "billingCycleId" to state.billingCycle.id,
                        "periodEndMillis" to validPeriodEnd,
                        "renewalTierId" to state.renewalTier.id,
                        "renewalAmountInr" to validRenewalAmt,
                        "mandateActive" to state.autoPayEnabled,
                        "mandateReference" to state.mandateReference.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertBrandProfile(profile: BrandKitProfile): Result<Unit> {
        val safeName = profile.brandName.trim().take(80)
        if (safeName.isEmpty()) return Result.success(Unit)
        val profileId = safeDocId(safeName, prefix = "shop")
        var docPath = "users/unauthenticated/brandProfiles/$profileId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("brandProfiles").document(profileId)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "brandName" to safeName,
                        "phone" to profile.phone.trim().take(24),
                        "addressOrTagline" to profile.addressOrTagline.trim().take(180),
                        "primaryColorArgb" to profile.primaryColorArgb,
                        "secondaryColorArgb" to profile.secondaryColorArgb,
                        "preferredFontStyleId" to profile.preferredFontStyle.id.take(40),
                        "logoPlaceholderIconId" to profile.logoPlaceholderIcon.id.take(40),
                        "usePlaceholderLogo" to profile.useLogoPlaceholderWhenEmpty,
                        "businessTypeId" to profile.businessType.id.take(40),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "brandName" to safeName,
                        "phone" to profile.phone.trim().take(24),
                        "addressOrTagline" to profile.addressOrTagline.trim().take(180),
                        "primaryColorArgb" to profile.primaryColorArgb,
                        "secondaryColorArgb" to profile.secondaryColorArgb,
                        "preferredFontStyleId" to profile.preferredFontStyle.id.take(40),
                        "logoPlaceholderIconId" to profile.logoPlaceholderIcon.id.take(40),
                        "usePlaceholderLogo" to profile.useLogoPlaceholderWhenEmpty,
                        "businessTypeId" to profile.businessType.id.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBrandProfile(brandName: String): Result<Unit> {
        val profileId = safeDocId(brandName, prefix = "shop")
        var docPath = "users/unauthenticated/brandProfiles/$profileId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("brandProfiles").document(profileId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertSavedDraft(savedDraft: SavedPosterDraft): Result<Unit> {
        val safeDraftId = safeDocId(savedDraft.draftId, prefix = "draft")
        var docPath = "users/unauthenticated/savedDrafts/$safeDraftId"
        return try {
            val uid = requireUserId()
            val d = savedDraft.draft
            val docRef = db.collection("users").document(uid).collection("savedDrafts").document(safeDraftId)
            docPath = docRef.path
            val snap = docRef.get().await()
            val titleSafe = savedDraft.savedTitle.trim().ifBlank { d.title.ifBlank { "Poster Draft" } }.take(120)
            val langSafe = savedDraft.languageCode.trim().ifBlank { "hi" }.take(10)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "savedTitle" to titleSafe,
                        "templateId" to d.templateId.ifBlank { "diwali" }.take(60),
                        "categoryId" to d.category.id.take(40),
                        "languageCode" to langSafe,
                        "badge" to d.badge.take(80),
                        "title" to d.title.take(140),
                        "message" to d.message.take(400),
                        "ownerOrShopName" to d.ownerOrShopName.take(100),
                        "phone" to d.phone.take(24),
                        "addressOrTagline" to d.addressOrTagline.take(180),
                        "themeId" to d.themeId.ifBlank { "kumkum_gold" }.take(40),
                        "fontStyleId" to d.fontStyle.id.take(40),
                        "backdropStyleId" to d.backdropStyle.id.take(40),
                        "aspectRatioId" to d.aspectRatio.id.take(30),
                        "offerStamp" to d.offerStamp.take(50),
                        "ctaBannerText" to d.ctaBannerText.take(80),
                        "brandKitApplied" to d.isBrandKitApplied,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "savedTitle" to titleSafe,
                        "templateId" to d.templateId.ifBlank { "diwali" }.take(60),
                        "categoryId" to d.category.id.take(40),
                        "languageCode" to langSafe,
                        "badge" to d.badge.take(80),
                        "title" to d.title.take(140),
                        "message" to d.message.take(400),
                        "ownerOrShopName" to d.ownerOrShopName.take(100),
                        "phone" to d.phone.take(24),
                        "addressOrTagline" to d.addressOrTagline.take(180),
                        "themeId" to d.themeId.ifBlank { "kumkum_gold" }.take(40),
                        "fontStyleId" to d.fontStyle.id.take(40),
                        "backdropStyleId" to d.backdropStyle.id.take(40),
                        "aspectRatioId" to d.aspectRatio.id.take(30),
                        "offerStamp" to d.offerStamp.take(50),
                        "ctaBannerText" to d.ctaBannerText.take(80),
                        "brandKitApplied" to d.isBrandKitApplied,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedDraft(draftId: String): Result<Unit> {
        val safeDraftId = safeDocId(draftId, prefix = "draft")
        var docPath = "users/unauthenticated/savedDrafts/$safeDraftId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedDrafts").document(safeDraftId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeGlobalAppConfig(): Flow<AdminGlobalConfigState> = flow {
        val uid = requireUserId()
        val docRef = db.collection("app_config").document("global")
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            GlobalAppConfigDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toConfigState() ?: AdminGlobalConfigState()
                    } else {
                        AdminGlobalConfigState()
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveGlobalAppConfig(config: AdminGlobalConfigState): Result<Unit> {
        val docPath = "app_config/global"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("Admin must be signed in.")
            val email = user.email.orEmpty().trim()
            require(AdminAccessPolicy.isVerifiedAdmin(email, user.isEmailVerified)) {
                "केवल वेरीफाइड Admin Gmail (${AdminAccessPolicy.ADMIN_EMAIL}) ही बदलाव सेव कर सकता है।"
            }
            val docRef = db.collection("app_config").document("global")
            val existing = docRef.get().await()
            val safeAnnouncement = config.announcementBannerText.trim().take(240)
            val safeUpi = config.merchantUpiId.trim().take(300)
            val safeUsdDodo = config.dodoUsdPaymentId.trim().take(300)
            val safePricingJson = config.planPricingJson.trim().take(2000)
            val safeMarketMode = GlobalMarketMode.fromId(config.marketMode).id
            val safeExtraFlagsJson = config.extraFlagsJson.trim().take(2000)
            val safeUpdatedBy = email.take(120)
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "bannerAdsEnabled" to config.bannerAdsEnabled,
                        "aiGeneratorEnabled" to config.aiGeneratorEnabled,
                        "freeTrialEnabled" to config.freeTrialEnabled,
                        "maintenanceBannerEnabled" to config.maintenanceBannerEnabled,
                        "announcementBannerText" to safeAnnouncement,
                        "merchantUpiId" to safeUpi,
                        "dodoUsdPaymentId" to safeUsdDodo,
                        "planPricingJson" to safePricingJson,
                        "marketMode" to safeMarketMode,
                        "extraFlagsJson" to safeExtraFlagsJson,
                        "updatedByEmail" to safeUpdatedBy,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "bannerAdsEnabled" to config.bannerAdsEnabled,
                        "aiGeneratorEnabled" to config.aiGeneratorEnabled,
                        "freeTrialEnabled" to config.freeTrialEnabled,
                        "maintenanceBannerEnabled" to config.maintenanceBannerEnabled,
                        "announcementBannerText" to safeAnnouncement,
                        "merchantUpiId" to safeUpi,
                        "dodoUsdPaymentId" to safeUsdDodo,
                        "planPricingJson" to safePricingJson,
                        "marketMode" to safeMarketMode,
                        "extraFlagsJson" to safeExtraFlagsJson,
                        "updatedByEmail" to safeUpdatedBy,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun loadAdminUsersAnalytics(): Result<AdminLiveAnalyticsState> {
        val colPath = "users"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("Admin must be signed in.")
            require(AdminAccessPolicy.isVerifiedAdmin(user.email, user.isEmailVerified)) {
                "केवल वेरीफाइड Admin Gmail (${AdminAccessPolicy.ADMIN_EMAIL}) ही लाइव Analytics देख सकता है।"
            }
            val snapshot = db.collection(colPath).limit(500).get().await()
            val docs = snapshot.documents.mapNotNull { snap ->
                snap.toObject(
                    UserAccountDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            val tierMap = SubscriptionPlanTier.entries.associateWith { 0 }.toMutableMap()
            val langMap = mutableMapOf<String, Int>()
            var paidCount = 0
            var trialCount = 0
            var freeCount = 0
            var mandateCount = 0

            docs.forEach { doc ->
                val tier = SubscriptionPlanTier.fromId(doc.activeTierId)
                tierMap[tier] = (tierMap[tier] ?: 0) + 1
                when (tier) {
                    SubscriptionPlanTier.FREE -> freeCount++
                    SubscriptionPlanTier.TRIAL_297 -> {
                        trialCount++
                        paidCount++
                    }
                    else -> paidCount++
                }
                if (doc.mandateActive) mandateCount++
                val langCode = doc.preferredLanguage.trim().ifBlank { "hi" }
                langMap[langCode] = (langMap[langCode] ?: 0) + 1
            }

            Result.success(
                AdminLiveAnalyticsState(
                    isLoading = false,
                    errorMessage = null,
                    totalUsers = docs.size,
                    paidUsers = paidCount,
                    trialUsers = trialCount,
                    freeUsers = freeCount,
                    mandateActiveUsers = mandateCount,
                    tierCounts = tierMap,
                    languageUserCounts = langMap,
                    lastRefreshedMillis = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
            Result.failure(e)
        }
    }

    companion object {
        @SuppressLint("DiscouragedApi")
        fun resolveFirestoreDatabaseId(context: Context): String {
            val appCtx = context.applicationContext
            val resId = appCtx.resources.getIdentifier(
                "firestore_database_id",
                "string",
                appCtx.packageName
            )
            return if (resId != 0) {
                appCtx.getString(resId).trim().ifEmpty { "(default)" }
            } else {
                "(default)"
            }
        }

        fun safeDocId(raw: String, prefix: String): String {
            val normalized = raw.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")
                .replace(Regex("_+"), "_")
                .trim('_')
                .take(48)
            val hash = (raw.trim().hashCode().toLong() and 0xffffffffL).toString(16)
            return if (normalized.isNotEmpty()) "${prefix}_${normalized}_$hash" else "${prefix}_$hash"
        }
    }
}
