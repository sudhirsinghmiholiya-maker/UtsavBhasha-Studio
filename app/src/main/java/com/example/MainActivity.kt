package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.auth.authStateFlow
import com.example.auth.isEmailPasswordUser
import com.example.auth.isUserEmailVerifiedOrGoogle
import com.example.auth.signOutUser
import com.example.billing.OccasionReminderScheduler
import com.example.billing.PlanNotificationHelper
import com.example.data.FirestoreUserSyncRepository
import com.example.media.WelcomeChimePlayer
import com.example.model.AdminAccessPolicy
import com.example.model.StudioLanguage
import com.example.model.SubscriptionPlanTier
import com.example.model.uiStrings
import com.example.ui.StudioViewModel
import com.example.ads.AdMobAdaptiveBannerSlot
import com.example.ads.AdMobNativeAdCard
import com.example.ads.AdMobRuntimeManager
import com.example.ads.RewardedAdFreePassCard
import com.example.ui.components.BrandKitSetupSheet
import com.example.ui.components.BulkCreateDialog
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.components.PlanActivatedNoticeDialog
import com.example.ui.components.PlanUpiPaymentDialog
import com.example.ui.components.ProUnlockSheet
import com.example.ui.components.StudioBannerAd
import com.example.ui.components.WelcomeGreetingDialog
import com.example.ui.components.detectDevicePricingRegion
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EmailVerificationPendingScreen
import com.example.ui.screens.RegistrationProfileDraft
import com.example.ui.screens.BrandKitScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.InfoComplianceScreen
import com.example.ui.screens.TemplateSelectionScreen
import com.example.data.StudioPreferencesRepository
import com.example.model.ExportImageFormat
import com.example.ui.AiDesignerViewModel
import com.example.ui.screens.AiDesignerScreen
import kotlinx.coroutines.launch
import com.example.ui.theme.UtsavBhashaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_TEMPLATES = "templates"
private const val ROUTE_AI_DESIGNER = "ai_designer"
private const val ROUTE_STUDIO = "studio"
private const val ROUTE_BRAND_KIT = "brand_kit"
private const val ROUTE_INFO = "info"
private const val ROUTE_ADMIN = "admin_panel"
private const val ROUTE_PRINT_HUB = "print_hub"

private data class StudioDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private var launchedTemplateIdState = mutableStateOf<String?>(null)
    private var dodoReturnUriState = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase & App Check safely before Compose UI or ViewModels
        val firebaseInitialized = configureAppCheck(this, intent)
        launchedTemplateIdState.value = intent?.getStringExtra(OccasionReminderScheduler.EXTRA_TEMPLATE_ID)
        if (intent?.data?.scheme.equals("utsavbhasha", ignoreCase = true)) {
            dodoReturnUriState.value = intent?.data
        }

        enableEdgeToEdge()
        setContent {
            val firebaseAuth = remember(firebaseInitialized) {
                if (firebaseInitialized) runCatching { Firebase.auth }.getOrNull() else null
            }
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val credentialManager = remember(context) {
                runCatching { CredentialManager.create(context) }.getOrNull()
            }

            var pendingOnboardingProfile by remember {
                mutableStateOf<RegistrationProfileDraft?>(null)
            }
            var roleSyncNonce by remember { mutableStateOf(0) }
            val rootDeviceSessionMgr = remember(context) {
                com.example.data.FirestoreDeviceSessionManager(context.applicationContext)
            }

            if (firebaseAuth == null) {
                var showFallbackAuthScreen by remember { mutableStateOf(false) }
                var localSignedInEmail by rememberSaveable { mutableStateOf("") }
                var localSignedInName by rememberSaveable { mutableStateOf("") }
                if (showFallbackAuthScreen) {
                    val cachedRolloutMode = remember(context) {
                        val raw = context.getSharedPreferences("utsav_rollout_prefs", Context.MODE_PRIVATE)
                            .getString("last_rollout_mode", null)
                        com.example.model.AppRolloutAudienceMode.fromId(raw)
                    }
                    BackHandler { showFallbackAuthScreen = false }
                    UtsavBhashaTheme(language = StudioLanguage.HINDI) {
                        AuthScreen(
                            rolloutMode = cachedRolloutMode,
                            onContinueWithoutLogin = { showFallbackAuthScreen = false },
                            onAuthSuccess = { draft ->
                                if (draft.email.isNotBlank()) {
                                    localSignedInEmail = draft.email
                                    localSignedInName = draft.displayName
                                }
                                pendingOnboardingProfile = draft
                                showFallbackAuthScreen = false
                            }
                        )
                    }
                } else {
                    val localViewModel: StudioViewModel = viewModel(
                        key = "local_offline_studio",
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(
                                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                                )
                                StudioViewModel(application = app)
                            }
                        }
                    )
                    LaunchedEffect(pendingOnboardingProfile) {
                        val pending = pendingOnboardingProfile ?: return@LaunchedEffect
                        rootDeviceSessionMgr.setLocalRole(
                            context = context,
                            role = pending.accountRole,
                            markConfirmed = pending.isRoleExplicitlyChosen
                        )
                        rootDeviceSessionMgr.setLocalDeviceSeats(context, pending.deviceSeats)
                        roleSyncNonce += 1
                        localViewModel.applyRegistrationProfileIfProvided(
                            displayName = pending.displayName,
                            shopName = pending.shopName,
                            phoneNumber = pending.phoneNumber,
                            address = pending.address.ifBlank { pending.city }
                        )
                        if (pending.accountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                            localViewModel.showMessage("प्रिंट ऑपरेटर मोड चालू ✓ अपनी शॉप जोड़ने के लिए Print Hub → ऑपरेटर खोलें।")
                        }
                        pendingOnboardingProfile = null
                    }
                    val state by localViewModel.uiState.collectAsStateWithLifecycle()
                    UtsavBhashaTheme(language = state.selectedLanguage) {
                        UtsavBhashaApp(
                            viewModel = localViewModel,
                            accountEmail = localSignedInEmail,
                            fallbackDisplayName = localSignedInName,
                            isSignedIn = localSignedInEmail.isNotBlank(),
                            isEmailVerified = localSignedInEmail.isNotBlank(),
                            roleSyncNonce = roleSyncNonce,
                            onSignInClick = { showFallbackAuthScreen = true },
                            onSignOut = {
                                localSignedInEmail = ""
                                localSignedInName = ""
                                rootDeviceSessionMgr.clearRoleConfirmation(context)
                                localViewModel.clearLocalSubscriptionSession()
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            launchedTemplateId = launchedTemplateIdState.value,
                            onConsumeLaunchedTemplate = { launchedTemplateIdState.value = null },
                            dodoReturnUri = dodoReturnUriState.value,
                            onConsumeDodoReturnUri = { dodoReturnUriState.value = null }
                        )
                    }
                }
            } else {
                val currentUser by firebaseAuth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)
                var emailVerifiedNonce by remember { mutableStateOf(0) }
                var holdAuthScreenForRegistrationOtp by remember { mutableStateOf(false) }

                val user = currentUser
                val isUserVerified = remember(user?.uid, user?.isEmailVerified, emailVerifiedNonce) {
                    user != null && isUserEmailVerifiedOrGoogle(user)
                }
                if (user == null || holdAuthScreenForRegistrationOtp) {
                    val cachedRolloutMode = remember(context) {
                        val raw = context.getSharedPreferences("utsav_rollout_prefs", Context.MODE_PRIVATE)
                            .getString("last_rollout_mode", null)
                        com.example.model.AppRolloutAudienceMode.fromId(raw)
                    }
                    UtsavBhashaTheme(language = StudioLanguage.HINDI) {
                        AuthScreen(
                            rolloutMode = cachedRolloutMode,
                            onRegistrationFlowActiveChange = { active ->
                                holdAuthScreenForRegistrationOtp = active
                            },
                            onRegistrationProfileDraft = { draft ->
                                pendingOnboardingProfile = draft
                            },
                            onAuthSuccess = { draft ->
                                holdAuthScreenForRegistrationOtp = false
                                pendingOnboardingProfile = draft
                            }
                        )
                    }
                } else if (!isUserVerified) {
                    UtsavBhashaTheme(language = StudioLanguage.HINDI) {
                        EmailVerificationPendingScreen(
                            email = user.email.orEmpty(),
                            displayName = pendingOnboardingProfile?.displayName?.ifBlank { user.displayName.orEmpty() }
                                ?: user.displayName.orEmpty(),
                            initialCooldownSeconds = if (pendingOnboardingProfile != null) 60 else 0,
                            onVerifiedContinue = {
                                emailVerifiedNonce += 1
                            },
                            onSignOut = {
                                rootDeviceSessionMgr.clearRoleConfirmation(context)
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                } else {
                    key(user.uid) {
                        val studioViewModel: StudioViewModel = viewModel(
                            key = user.uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(
                                        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                                    )
                                    val syncRepo = runCatching {
                                        val db = FirebaseFirestore.getInstance(
                                            FirestoreUserSyncRepository.resolveFirestoreDatabaseId(app)
                                        )
                                        FirestoreUserSyncRepository(db)
                                    }.getOrNull()
                                    StudioViewModel(
                                        application = app,
                                        currentUserId = user.uid,
                                        firestoreSyncRepo = syncRepo
                                    )
                                }
                            }
                        )
                        LaunchedEffect(user.uid, pendingOnboardingProfile) {
                            val pending = pendingOnboardingProfile ?: return@LaunchedEffect
                            rootDeviceSessionMgr.setLocalRole(
                                context = context,
                                role = pending.accountRole,
                                markConfirmed = pending.isRoleExplicitlyChosen
                            )
                            rootDeviceSessionMgr.setLocalDeviceSeats(context, pending.deviceSeats)
                            roleSyncNonce += 1
                            runCatching {
                                rootDeviceSessionMgr.registerCurrentDevice(
                                    context = context,
                                    role = pending.accountRole,
                                    maxAllowedDevices = pending.deviceSeats
                                )
                            }
                            studioViewModel.applyRegistrationProfileIfProvided(
                                displayName = pending.displayName,
                                shopName = pending.shopName,
                                phoneNumber = pending.phoneNumber,
                                address = pending.address.ifBlank { pending.city }
                            )
                            if (pending.accountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                                studioViewModel.showMessage("प्रिंट ऑपरेटर मोड चालू ✓ अपनी शॉप जोड़ने के लिए Print Hub → ऑपरेटर खोलें।")
                            }
                            pendingOnboardingProfile = null
                        }
                        val state by studioViewModel.uiState.collectAsStateWithLifecycle()
                        UtsavBhashaTheme(language = state.selectedLanguage) {
                            UtsavBhashaApp(
                                viewModel = studioViewModel,
                                accountEmail = user.email.orEmpty(),
                                fallbackDisplayName = user.displayName.orEmpty(),
                                isSignedIn = true,
                                isEmailVerified = user.isEmailVerified,
                                isEmailPasswordUser = isEmailPasswordUser(user),
                                roleSyncNonce = roleSyncNonce,
                                onSignOut = {
                                    rootDeviceSessionMgr.clearRoleConfirmation(context)
                                    studioViewModel.clearLocalSubscriptionSession()
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                },
                                launchedTemplateId = launchedTemplateIdState.value,
                                onConsumeLaunchedTemplate = { launchedTemplateIdState.value = null },
                                dodoReturnUri = dodoReturnUriState.value,
                                onConsumeDodoReturnUri = { dodoReturnUriState.value = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchedTemplateIdState.value = intent.getStringExtra(OccasionReminderScheduler.EXTRA_TEMPLATE_ID)
        if (intent.data?.scheme.equals("utsavbhasha", ignoreCase = true)) {
            dodoReturnUriState.value = intent.data
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtsavBhashaApp(
    viewModel: StudioViewModel = viewModel(),
    accountEmail: String = "",
    fallbackDisplayName: String = "",
    isSignedIn: Boolean = false,
    isEmailVerified: Boolean = true,
    isEmailPasswordUser: Boolean = false,
    roleSyncNonce: Int = 0,
    onSignInClick: () -> Unit = {},
    onSignOut: () -> Unit = {},
    launchedTemplateId: String? = null,
    onConsumeLaunchedTemplate: () -> Unit = {},
    dodoReturnUri: Uri? = null,
    onConsumeDodoReturnUri: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_TEMPLATES
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = state.selectedLanguage.uiStrings()
    val activeSub = state.preferences.activeSubscription
    val isStarterBannerMode = activeSub.activeTier == SubscriptionPlanTier.STARTER &&
        activeSub.isProAccessActive()
    val globalConfig = state.globalAppConfig
    val appOperatingMode = remember(globalConfig.extraFlagsJson, globalConfig.maintenanceBannerEnabled) {
        globalConfig.resolvedAppOperatingMode()
    }
    val isCustomerFreeGlobal = remember(globalConfig.extraFlagsJson, globalConfig.maintenanceBannerEnabled) {
        globalConfig.effectiveCustomerFreeForAll()
    }
    val isOperatorStudioFreeGlobal = remember(globalConfig.extraFlagsJson, globalConfig.maintenanceBannerEnabled) {
        globalConfig.effectiveOperatorFreeForAll()
    }
    val isPromoFreeAll = isCustomerFreeGlobal && isOperatorStudioFreeGlobal
    val isMaintenanceMode = appOperatingMode == com.example.model.GlobalAppOperatingMode.MAINTENANCE
    val rolloutMode = remember(globalConfig.extraFlagsJson) {
        globalConfig.resolvedAppRolloutMode()
    }
    LaunchedEffect(rolloutMode) {
        context.getSharedPreferences("utsav_rollout_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("last_rollout_mode", rolloutMode.id)
            .apply()
    }
    val featureMatrix = remember(globalConfig.extraFlagsJson) {
        globalConfig.parsedPlanFeatureMatrix()
    }
    val effectiveTierForMatrix = if (activeSub.isProAccessActive()) {
        activeSub.activeTier
    } else {
        SubscriptionPlanTier.FREE
    }
    val matrixWatermarkFree = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.WATERMARK_FREE)
    val matrixAdFree = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.AD_FREE)
    val matrixMultiBrand = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.MULTI_BRAND)
    val matrixAiUnlimited = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.AI_UNLIMITED)
    val matrixBulkCreate = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.BULK_CREATE)
    val matrixUltraHd = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.ULTRA_HD)
    val matrixPrintStudio = featureMatrix.isFeatureEnabled(effectiveTierForMatrix, com.example.model.PlanFeatureFlag.PRINT_STUDIO)
    val pricingOverrides = remember(globalConfig.planPricingJson) {
        globalConfig.parsedPricingOverrides()
    }
    val adConfig = remember(globalConfig.extraFlagsJson, globalConfig.bannerAdsEnabled) {
        globalConfig.parsedAdControl()
    }
    val deviceSessionMgr = remember(context) {
        com.example.data.FirestoreDeviceSessionManager(context.applicationContext)
    }
    var currentAccountRole by remember(roleSyncNonce, isSignedIn, accountEmail) {
        mutableStateOf(deviceSessionMgr.getLocalRole(context))
    }
    val isRoleProPromoForAds = if (currentAccountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
        isOperatorStudioFreeGlobal
    } else {
        isCustomerFreeGlobal
    }
    val effectiveAdTier = when {
        isRoleProPromoForAds || matrixAdFree -> SubscriptionPlanTier.PRO_BUNDLE
        activeSub.isProAccessActive() && activeSub.activeTier == SubscriptionPlanTier.STARTER -> SubscriptionPlanTier.STARTER
        else -> SubscriptionPlanTier.FREE
    }
    val tierAllowedAds = adConfig.allowedAdsFor(effectiveAdTier)
    val tierHasAnyAdsAllowed = adConfig.masterAdsEnabled && tierAllowedAds.isNotEmpty()
    val isRewardedReady by AdMobRuntimeManager.isRewardedReady.collectAsStateWithLifecycle()
    val isAppOpenReady by AdMobRuntimeManager.isAppOpenReady.collectAsStateWithLifecycle()
    var sessionElapsedSeconds by remember { mutableStateOf(0) }
    var lastFullScreenClosedAtSec by remember { mutableStateOf<Int?>(null) }
    var interstitialsShownThisSession by remember { mutableStateOf(0) }
    var hasTriedAppOpenThisSession by rememberSaveable { mutableStateOf(false) }
    var rewardAdFreeUntilMillis by rememberSaveable { mutableStateOf(0L) }
    var nowEpochMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showTimedFullScreenAd by remember { mutableStateOf(false) }

    val rewardAdFreeRemainingSeconds = remember(rewardAdFreeUntilMillis, nowEpochMillis) {
        ((rewardAdFreeUntilMillis - nowEpochMillis) / 1000L).toInt().coerceAtLeast(0)
    }

    LaunchedEffect(tierHasAnyAdsAllowed) {
        if (!tierHasAnyAdsAllowed) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(1000L)
            sessionElapsedSeconds += 1
            nowEpochMillis = System.currentTimeMillis()
        }
    }

    // Initialize & preload AdMob ONLY for ad-eligible tiers (Paid Ad-Free / Promo tiers send zero requests)
    LaunchedEffect(
        tierHasAnyAdsAllowed,
        adConfig.adMobTestMode,
        adConfig.fullScreenUnitId,
        adConfig.rewardedUnitId,
        adConfig.appOpenEnabled,
        adConfig.appOpenUnitId,
        adConfig.maxAdContentRating,
        adConfig.childDirectedTreatment,
        adConfig.nonPersonalizedAdsOnly,
        adConfig.testDeviceHashIds,
        tierAllowedAds,
        currentRoute
    ) {
        if (!tierHasAnyAdsAllowed || currentRoute == ROUTE_ADMIN) {
            AdMobRuntimeManager.clearInterstitial()
            AdMobRuntimeManager.clearRewarded()
            AdMobRuntimeManager.clearAppOpen()
            return@LaunchedEffect
        }
        AdMobRuntimeManager.initialize(context)
        AdMobRuntimeManager.applyRequestConfiguration(adConfig)
        if (com.example.model.AdPlacementType.INTERSTITIAL_NOTICE in tierAllowedAds) {
            AdMobRuntimeManager.preloadInterstitial(context, adConfig.effectiveInterstitialUnitId(), adConfig)
        } else {
            AdMobRuntimeManager.clearInterstitial()
        }
        if (com.example.model.AdPlacementType.REWARDED_CARD in tierAllowedAds) {
            AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId(), adConfig)
        } else {
            AdMobRuntimeManager.clearRewarded()
        }
        if (adConfig.appOpenEnabled && effectiveAdTier == SubscriptionPlanTier.FREE) {
            AdMobRuntimeManager.preloadAppOpen(context, adConfig.effectiveAppOpenUnitId(), adConfig)
        } else {
            AdMobRuntimeManager.clearAppOpen()
        }
    }

    LaunchedEffect(isAppOpenReady, adConfig.appOpenEnabled, effectiveAdTier, currentRoute) {
        if (isAppOpenReady &&
            adConfig.appOpenEnabled &&
            effectiveAdTier == SubscriptionPlanTier.FREE &&
            !hasTriedAppOpenThisSession &&
            currentRoute != ROUTE_ADMIN &&
            tierHasAnyAdsAllowed
        ) {
            hasTriedAppOpenThisSession = true
            AdMobRuntimeManager.showAppOpenIfEligible(
                activity = AdMobRuntimeManager.findActivity(context),
                cooldownMinutes = adConfig.appOpenCooldownMinutes
            )
        }
    }

    val adRuntimeDecision = remember(
        adConfig,
        effectiveAdTier,
        sessionElapsedSeconds,
        lastFullScreenClosedAtSec,
        rewardAdFreeRemainingSeconds,
        interstitialsShownThisSession
    ) {
        com.example.model.evaluateAdRuntimeState(
            config = adConfig,
            userTier = effectiveAdTier,
            sessionElapsedSeconds = sessionElapsedSeconds,
            lastFullScreenClosedAtSec = lastFullScreenClosedAtSec,
            rewardAdFreeRemainingSeconds = rewardAdFreeRemainingSeconds,
            interstitialsShownThisSession = interstitialsShownThisSession
        )
    }

    LaunchedEffect(adRuntimeDecision.shouldShowFullScreenBreak, currentRoute) {
        if (adRuntimeDecision.shouldShowFullScreenBreak && currentRoute != ROUTE_ADMIN && currentRoute != ROUTE_PRINT_HUB && !showTimedFullScreenAd) {
            val hostActivity = AdMobRuntimeManager.findActivity(context)
            AdMobRuntimeManager.showInterstitialIfReady(
                activity = hostActivity,
                onDismissed = {
                    lastFullScreenClosedAtSec = sessionElapsedSeconds
                    interstitialsShownThisSession += 1
                    if (com.example.model.AdPlacementType.INTERSTITIAL_NOTICE in tierAllowedAds) {
                        AdMobRuntimeManager.preloadInterstitial(context, adConfig.effectiveInterstitialUnitId(), adConfig)
                    }
                },
                onNotReady = {
                    showTimedFullScreenAd = true
                }
            )
        }
    }

    val showBannerAd = adRuntimeDecision.shouldShowBanner && currentRoute != ROUTE_ADMIN
    val showBannerTop = showBannerAd && adConfig.bannerPositionTop
    val showBannerBottom = showBannerAd && !adConfig.bannerPositionTop
    val activeBannerPlacement = adRuntimeDecision.activePlacementToShow
        ?.takeIf { it != com.example.model.AdPlacementType.INTERSTITIAL_NOTICE }
        ?: com.example.model.AdPlacementType.BANNER
    val effectiveUpiId = globalConfig.merchantUpiId.ifBlank { state.preferences.upiId }
    val resolvedTopEmail = state.userAccount?.email?.ifBlank { accountEmail } ?: accountEmail
    val adminIntegrityReport = remember(context) {
        com.example.security.AdminSecurityLock.verify(context)
    }
    val isAdminVerified = isSignedIn &&
        AdminAccessPolicy.isVerifiedAdmin(resolvedTopEmail, isEmailVerified) &&
        adminIntegrityReport.isTrusted
    var hasConfirmedAccountRole by remember(roleSyncNonce, isSignedIn, accountEmail) {
        mutableStateOf(deviceSessionMgr.hasConfirmedRole(context))
    }
    var showRoleChooserDialog by remember { mutableStateOf(false) }
    val appScope = rememberCoroutineScope()
    var currentDeviceSeats by remember(roleSyncNonce) { androidx.compose.runtime.mutableIntStateOf(deviceSessionMgr.getLocalDeviceSeats(context)) }
    val marketplaceRepo = remember(context) {
        com.example.data.FirestorePrintMarketplaceRepository(context.applicationContext)
    }
    val signedInUidForRole = remember(isSignedIn, state.userAccount?.userId) {
        state.userAccount?.userId?.ifBlank {
            runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }.getOrDefault("")
        } ?: runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty() }.getOrDefault("")
    }
    val myOperatorProfile by remember(marketplaceRepo, signedInUidForRole) {
        marketplaceRepo.observeMyOperatorProfile(signedInUidForRole)
    }.collectAsStateWithLifecycle(initialValue = null)
    val allowCustomerRolePublic = isAdminVerified || rolloutMode.allowCustomerPublic
    val allowOperatorRolePublic = isAdminVerified || rolloutMode.allowPrinterPublic
    val isOperatorRole = allowOperatorRolePublic && (currentAccountRole == com.example.model.UserAccountRole.PRINT_OPERATOR)
    val isRoleProPromoUnlocked = if (isOperatorRole) isOperatorStudioFreeGlobal else isCustomerFreeGlobal
    val effectiveIsProUnlocked = state.preferences.isProUnlocked || isRoleProPromoUnlocked || matrixWatermarkFree
    val effectiveHasBulkCreate = isRoleProPromoUnlocked || matrixBulkCreate
    val effectiveHasUltraHd = isRoleProPromoUnlocked || matrixUltraHd
    val isOperatorStudioUnlocked = isAdminVerified ||
        (isOperatorRole && (isOperatorStudioFreeGlobal || myOperatorProfile?.studioPlanActive == true || matrixPrintStudio))
    val isOperatorLockedOutOfStudio = isOperatorRole && !isOperatorStudioUnlocked
    val isPrintOperatorUnlocked = isAdminVerified || isOperatorStudioUnlocked || matrixPrintStudio
    val operatorEffectiveCommission = myOperatorProfile?.effectiveCommissionPercent(globalConfig.printCommissionPercent())
        ?: globalConfig.printCommissionPercent()
    val aiQuotaConfig = globalConfig.parsedAiQuotaConfig()
    var aiUsageSnapshot by remember { mutableStateOf(com.example.data.AiQuotaTracker.snapshot(context)) }
    val watchRewardedForAiBonus: (onGranted: () -> Unit) -> Unit = { onGranted ->
        val hostActivity = AdMobRuntimeManager.findActivity(context)
        AdMobRuntimeManager.showRewardedIfReady(
            activity = hostActivity,
            onRewardEarned = {
                aiUsageSnapshot = com.example.data.AiQuotaTracker.grantAdRewardBonus(context, aiQuotaConfig.adRewardTextBonus)
                lastFullScreenClosedAtSec = sessionElapsedSeconds
                onGranted()
                viewModel.showMessage("बधाई हो! +${aiQuotaConfig.adRewardTextBonus} फ्री AI डिज़ाइन अनलॉक हो गए ✓")
                AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId(), adConfig)
            },
            onDismissed = {
                AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId(), adConfig)
            },
            onNotReady = {
                AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId(), adConfig)
                viewModel.showMessage("अभी विज्ञापन लोड हो रहा है (नो-फिल/नेटवर्क) — आप ऑफ़लाइन 83+ टेम्पलेट्स बिना रुके इस्तेमाल कर सकते हैं।")
            }
        )
    }
    val deviceDetectedRegion = remember(context, state.selectedLanguage) {
        detectDevicePricingRegion(context, state.selectedLanguage)
    }
    val effectivePricingRegion = globalConfig.resolveEffectivePricingRegion(
        deviceDetected = deviceDetectedRegion,
        adminPreviewOverride = state.selectedPricingRegion,
        isAdminVerified = isAdminVerified
    )
    var hasPlayedLaunchChime by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showLoginCelebrationDialog by remember { mutableStateOf(false) }
    var hasCelebratedThisSession by rememberSaveable(accountEmail) { mutableStateOf(false) }

    LaunchedEffect(isSignedIn, hasConfirmedAccountRole) {
        if (isSignedIn && hasConfirmedAccountRole && !hasCelebratedThisSession) {
            hasCelebratedThisSession = true
            showLoginCelebrationDialog = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setOccasionRemindersEnabled(true)
            OccasionReminderScheduler.schedulePeriodicReminders(context)
            OccasionReminderScheduler.showSampleReminderNow(context, 0)
        } else {
            viewModel.setOccasionRemindersEnabled(false)
            viewModel.showMessage("सूचना अनुमति अस्वीकृत — फोन Settings से Notifications चालू कर सकते हैं।")
        }
    }

    val enableRemindersWithPermission: () -> Unit = {
        if (PlanNotificationHelper.canPostSystemNotifications(context)) {
            viewModel.setOccasionRemindersEnabled(true)
            OccasionReminderScheduler.schedulePeriodicReminders(context)
            OccasionReminderScheduler.showSampleReminderNow(context, 0)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(state.showWelcomeGreeting, state.preferences.welcomeSoundEnabled) {
        if (!hasPlayedLaunchChime && state.preferences.welcomeSoundEnabled && state.showWelcomeGreeting) {
            hasPlayedLaunchChime = true
            kotlinx.coroutines.delay(250L)
            WelcomeChimePlayer.playFestiveWelcomeChime(context)
        }
    }

    LaunchedEffect(state.preferences.occasionRemindersEnabled) {
        if (state.preferences.occasionRemindersEnabled && PlanNotificationHelper.canPostSystemNotifications(context)) {
            OccasionReminderScheduler.schedulePeriodicReminders(context)
        } else if (!state.preferences.occasionRemindersEnabled) {
            OccasionReminderScheduler.cancelReminders(context)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(state.planActivatedNotice) {
        val notice = state.planActivatedNotice
        if (notice != null) {
            PlanNotificationHelper.showPlanActivationNotification(context, notice)
        }
    }

    val destinations = listOf(
        StudioDestination(
            route = ROUTE_TEMPLATES,
            label = strings.navTemplates,
            selectedIcon = Icons.Filled.GridView,
            unselectedIcon = Icons.Outlined.GridView,
            testTag = "nav_templates"
        ),
        StudioDestination(
            route = ROUTE_AI_DESIGNER,
            label = "AI Design",
            selectedIcon = Icons.Filled.AutoAwesome,
            unselectedIcon = Icons.Outlined.AutoAwesome,
            testTag = "nav_ai_designer"
        ),
        StudioDestination(
            route = ROUTE_STUDIO,
            label = strings.navStudio,
            selectedIcon = Icons.Filled.Brush,
            unselectedIcon = Icons.Outlined.Brush,
            testTag = "nav_studio"
        ),
        StudioDestination(
            route = ROUTE_BRAND_KIT,
            label = brandKitNavLabel(state.selectedLanguage),
            selectedIcon = Icons.Filled.Palette,
            unselectedIcon = Icons.Outlined.Palette,
            testTag = "nav_brand_kit"
        ),
        StudioDestination(
            route = ROUTE_INFO,
            label = strings.navInfo,
            selectedIcon = Icons.Filled.Info,
            unselectedIcon = Icons.Outlined.Info,
            testTag = "nav_info"
        )
    )

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    var hasAutoRoutedFreeOperator by rememberSaveable(accountEmail, currentAccountRole.id) {
        mutableStateOf(false)
    }
    LaunchedEffect(hasConfirmedAccountRole, isOperatorLockedOutOfStudio, launchedTemplateId) {
        if (hasConfirmedAccountRole && isOperatorLockedOutOfStudio && !hasAutoRoutedFreeOperator && launchedTemplateId.isNullOrBlank()) {
            hasAutoRoutedFreeOperator = true
            navigateTo(ROUTE_PRINT_HUB)
        }
    }

    LaunchedEffect(launchedTemplateId) {
        val templateId = launchedTemplateId
        if (!templateId.isNullOrBlank()) {
            viewModel.openTemplateById(templateId)
            viewModel.dismissWelcomeGreeting()
            navigateTo(ROUTE_STUDIO)
            onConsumeLaunchedTemplate()
        }
    }

    LaunchedEffect(dodoReturnUri) {
        val uri = dodoReturnUri
        if (uri != null) {
            viewModel.handleDodoReturnUri(uri)
            onConsumeDodoReturnUri()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Text(
                            text = strings.appTitle,
                            fontFamily = state.selectedLanguage.fontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .testTag("topbar_language_button")
                                .clickable { viewModel.setLanguageSheetVisible(true) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = strings.chooseLanguage,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = state.selectedLanguage.nativeName,
                                    fontFamily = state.selectedLanguage.fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.setProUnlockSheetVisible(true) },
                            modifier = Modifier.testTag("topbar_pro_button")
                        ) {
                            Icon(
                                imageVector = if (state.preferences.isProUnlocked) {
                                    Icons.Default.Verified
                                } else {
                                    Icons.Default.LockOpen
                                },
                                contentDescription = strings.unlockPro,
                                tint = if (state.preferences.isProUnlocked) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }

                        val resolvedEmail = state.userAccount?.email?.ifBlank { accountEmail } ?: accountEmail
                        val resolvedName = state.userAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
                        val displayNameShort = (resolvedName.ifBlank { resolvedEmail.substringBefore("@") }).take(10).ifBlank { "User" }

                        if (isSignedIn) {
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color(0xFF16A34A)),
                                modifier = Modifier
                                    .clickable { showAccountDialog = true }
                                    .testTag("topbar_account_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF15803D),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$displayNameShort ✓",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF166534),
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .clickable { onSignInClick() }
                                    .testTag("topbar_guest_login_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "लॉगिन करें",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    Column {
                        // Strict Ad Rule: Banner in Free & Starter only; live AdMob Adaptive Banner with house-ad fallback
                        if (showBannerBottom) {
                            AdMobAdaptiveBannerSlot(
                                adConfig = adConfig,
                                isStarterPlan = isStarterBannerMode,
                                pricingRegion = effectivePricingRegion,
                                activePlacement = activeBannerPlacement,
                                onOpenPro = { viewModel.setProUnlockSheetVisible(true) }
                            )
                        }
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            fontFamily = state.selectedLanguage.fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.width(4.dp))
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        fontFamily = state.selectedLanguage.fontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val showFreeOfferBanner = isRoleProPromoUnlocked
                    if (currentRoute != ROUTE_ADMIN && (showFreeOfferBanner || isMaintenanceMode)) {
                        Surface(
                            color = if (showFreeOfferBanner) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("global_app_mode_banner")
                        ) {
                            Text(
                                text = when {
                                    isPromoFreeAll ->
                                        "🎉 ऑफ़र मोड चालू: Customer और Printer दोनों के लिए Pro, AI और 5× Studio फ्री हैं।"
                                    isOperatorRole && isOperatorStudioFreeGlobal ->
                                        "🎉 प्रिंटर ऑफ़र चालू: Admin ने सभी प्रिंटर्स के लिए 5× Pro Studio फ्री कर दिया है।"
                                    !isOperatorRole && isCustomerFreeGlobal ->
                                        "🎉 ग्राहक ऑफ़र चालू: सभी Customers के लिए Pro, AI और Ad-Free अनलॉक हैं।"
                                    else ->
                                        globalConfig.announcementBannerText.ifBlank {
                                            "रखरखाव सूचना: ऐप में अपडेट प्रक्रिया चल रही है — कृपया थोड़ी देर प्रतीक्षा करें।"
                                        }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (showFreeOfferBanner) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (showBannerTop) {
                        AdMobAdaptiveBannerSlot(
                            adConfig = adConfig,
                            isStarterPlan = isStarterBannerMode,
                            pricingRegion = effectivePricingRegion,
                            activePlacement = activeBannerPlacement,
                            onOpenPro = { viewModel.setProUnlockSheetVisible(true) }
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_TEMPLATES
                        ) {
                            composable(ROUTE_TEMPLATES) {
                                TemplateSelectionScreen(
                                    selectedLanguage = state.selectedLanguage,
                                    selectedGalleryFilter = state.selectedGalleryFilter,
                                    searchQuery = state.searchQuery,
                                    activeTemplateId = state.draft.templateId,
                                    isProUnlocked = effectiveIsProUnlocked,
                                    activeSubscription = activeSub,
                                    isWideScreen = isWideScreen,
                                    brandKit = state.brandKit,
                                    savedDrafts = state.savedDrafts,
                                    selectedShopType = state.selectedShopType,
                                    isSignedIn = isSignedIn,
                                    accountEmail = accountEmail,
                                    accountDisplayName = fallbackDisplayName,
                                    announcementBannerText = if (globalConfig.maintenanceBannerEnabled) {
                                        globalConfig.announcementBannerText
                                    } else {
                                        ""
                                    },
                                    onSignInClick = onSignInClick,
                                    onOpenAccountDialog = { showAccountDialog = true },
                                    onSelectLanguage = viewModel::selectLanguage,
                                    onOpenAllLanguages = { viewModel.setLanguageSheetVisible(true) },
                                    onSelectGalleryFilter = viewModel::selectGalleryFilter,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onResetFilters = viewModel::resetGalleryFilters,
                                    onSelectTemplate = { template ->
                                        viewModel.openTemplateInEditor(template)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onOpenTemplateById = { templateId ->
                                        viewModel.openTemplateById(templateId)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onSelectShopType = { shopType ->
                                        viewModel.selectShopTypeAndOpenSuggestedTemplate(shopType)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onSelectQuickPreset = { preset ->
                                        viewModel.openQuickPresetInEditor(preset)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onOpenBrandKitSheet = { navigateTo(ROUTE_BRAND_KIT) },
                                    onOpenBulkCreate = { viewModel.setBulkCreateVisible(true) },
                                    onOpenWeeklyAutoPack = { viewModel.openWeeklyAutoPack() },
                                    onSelectSavedDraft = { saved ->
                                        viewModel.openSavedDraft(saved)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onDeleteSavedDraft = viewModel::deleteSavedDraft,
                                    onOpenProSheet = { viewModel.setProUnlockSheetVisible(true) },
                                    onOpenDraftInEditor = { draft ->
                                        viewModel.openDraftInEditor(draft)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onShareReferralForPro = { viewModel.shareReferralToFriend(context) },
                                    onTestTwoDayFestivalAlert = {
                                        if (PlanNotificationHelper.canPostSystemNotifications(context)) {
                                            viewModel.testTwoDayFestivalAlert(context)
                                        } else {
                                            enableRemindersWithPermission()
                                        }
                                    },
                                    inlineAdSlot = if (
                                        !isStarterBannerMode &&
                                        currentRoute != ROUTE_ADMIN &&
                                        (adRuntimeDecision.shouldShowRewardedOption || adRuntimeDecision.isRewardPassActive || adRuntimeDecision.shouldShowNativeCard)
                                    ) {
                                        {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (adRuntimeDecision.shouldShowRewardedOption || adRuntimeDecision.isRewardPassActive) {
                                                    RewardedAdFreePassCard(
                                                        rewardMinutes = adConfig.rewardAdFreeMinutes,
                                                        isPassActive = adRuntimeDecision.isRewardPassActive,
                                                        remainingPassSeconds = rewardAdFreeRemainingSeconds,
                                                        isRewardedReady = isRewardedReady,
                                                        pricingRegion = effectivePricingRegion,
                                                        onWatchRewardedAd = {
                                                            val hostActivity = AdMobRuntimeManager.findActivity(context)
                                                            AdMobRuntimeManager.showRewardedIfReady(
                                                                activity = hostActivity,
                                                                onRewardEarned = {
                                                                    val nowMs = System.currentTimeMillis()
                                                                    rewardAdFreeUntilMillis = nowMs + adConfig.rewardAdFreeMinutes * 60_000L
                                                                    nowEpochMillis = nowMs
                                                                    lastFullScreenClosedAtSec = sessionElapsedSeconds
                                                                    viewModel.showMessage(
                                                                        if (effectivePricingRegion == com.example.model.PricingRegion.GLOBAL_USD) {
                                                                            "Unlocked ${adConfig.rewardAdFreeMinutes} min Ad-Free screen!"
                                                                        } else {
                                                                            "${adConfig.rewardAdFreeMinutes} मिनट की Ad-Free स्क्रीन चालू हो गई!"
                                                                        }
                                                                    )
                                                                    AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId())
                                                                },
                                                                onDismissed = {
                                                                    AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId())
                                                                },
                                                                onNotReady = {
                                                                    AdMobRuntimeManager.preloadRewarded(context, adConfig.effectiveRewardedUnitId())
                                                                    viewModel.showMessage(
                                                                        if (effectivePricingRegion == com.example.model.PricingRegion.GLOBAL_USD) {
                                                                            "Bonus video is loading — try again in a few seconds."
                                                                        } else {
                                                                            "बोनस वीडियो लोड हो रहा है — कुछ सेकंड बाद फिर प्रयास करें।"
                                                                        }
                                                                    )
                                                                }
                                                            )
                                                        }
                                                    )
                                                }
                                                if (adRuntimeDecision.shouldShowNativeCard) {
                                                    AdMobNativeAdCard(
                                                        adConfig = adConfig,
                                                        pricingRegion = effectivePricingRegion,
                                                        onOpenPro = { viewModel.setProUnlockSheetVisible(true) }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        null
                                    }
                                )
                            }

                            composable(ROUTE_STUDIO) {
                                if (isOperatorLockedOutOfStudio) {
                                    com.example.ui.components.OperatorStudioPaywallCard(
                                        featureTitle = "प्रो बैनर व प्रिंट स्टूडियो",
                                        commissionPercent = operatorEffectiveCommission,
                                        baseMonthlyInr = globalConfig.operatorBaseMonthlyInr(),
                                        extraPerDeviceInr = globalConfig.operatorExtraDeviceInr(),
                                        operatorDodoProductIds = globalConfig.operatorDodoProductIds(),
                                        currentSeats = myOperatorProfile?.studioPlanSeats ?: currentDeviceSeats,
                                        customerName = state.userAccount?.displayName.orEmpty().ifBlank { fallbackDisplayName },
                                        customerEmail = resolvedTopEmail,
                                        customerUid = signedInUidForRole,
                                        onOpenPrintHubOrders = { navigateTo(ROUTE_PRINT_HUB) },
                                        onShowMessage = viewModel::showMessage
                                    )
                                } else {
                                EditorScreen(
                                    draft = state.draft,
                                    language = state.selectedLanguage,
                                    isProUnlocked = effectiveIsProUnlocked,
                                    hasCustomUltraHdAccess = effectiveHasUltraHd,
                                    brandKit = state.brandKit,
                                    selectedExportFormat = state.selectedExportFormat,
                                    aiTopic = state.aiTopic,
                                    aiTone = state.aiTone,
                                    aiScenario = state.aiScenario,
                                    selectedQuickPresetId = state.selectedQuickPresetId,
                                    generatedBundle = state.generatedBundle,
                                    appliedToPoster = state.appliedToPoster,
                                    aiUiState = state.aiUiState,
                                    showAiSettingsDialog = state.showAiSettingsSheet,
                                    customApiKey = state.preferences.customGeminiApiKey,
                                    preferredModel = state.preferences.preferredGeminiModel,
                                    useFirebaseCloudAi = state.preferences.useFirebaseCloudAi,
                                    aiGeneratorEnabled = globalConfig.aiGeneratorEnabled,
                                    isRemovingBackground = state.isRemovingBackground,
                                    isExporting = state.isExporting,
                                    isExportingVideo = state.isExportingVideo,
                                    onUpdateTitle = viewModel::updateTitle,
                                    onUpdateMessage = viewModel::updateMessage,
                                    onUpdateBadge = viewModel::updateBadge,
                                    onUpdateOfferStamp = viewModel::updateOfferStamp,
                                    onUpdateCtaBanner = viewModel::updateCtaBanner,
                                    onUpdateOwnerName = viewModel::updateOwnerOrShopName,
                                    onUpdatePhone = viewModel::updatePhone,
                                    onUpdateAddress = viewModel::updateAddress,
                                    onUpdateRecipientCustomerName = viewModel::updateRecipientCustomerName,
                                    onUpdatePriceOffer = viewModel::updatePriceOffer,
                                    onUpsertProductItem = viewModel::upsertProductItem,
                                    onAddBlankProductItem = viewModel::addBlankProductItem,
                                    onRemoveProductItem = viewModel::removeProductItem,
                                    onClearProductItems = viewModel::clearProductItems,
                                    onApplyProductRateCardPreset = viewModel::applyProductRateCardPreset,
                                    onOpenCustomVisitingCard = viewModel::applyCustomQrAndOpenVisitingCard,
                                    onMagicResizeAllPlatforms = { viewModel.exportMagicResizeAllPlatforms(context) },
                                    onUpdatePhotoUri = viewModel::updatePhotoUri,
                                    onRemovePhotoBackground = { viewModel.removePhotoBackground(context) },
                                    onRestoreOriginalPhotoBg = viewModel::restoreOriginalPhotoBackground,
                                    onPhotoTransform = viewModel::updatePhotoTransform,
                                    onResetCanvasTransforms = viewModel::resetCanvasTransforms,
                                    onUpdatePhotoCropMode = viewModel::updatePhotoCropMode,
                                    onUpdatePhotoShapeMode = viewModel::updatePhotoShapeMode,
                                    onUpdateQrSticker = viewModel::updateQrSticker,
                                    onQrTransform = viewModel::updateQrTransform,
                                    onUpdateAnimationStyle = viewModel::updateAnimationStyle,
                                    onUpdateParticleDensity = viewModel::updateParticleDensity,
                                    onSelectMusicTrack = viewModel::updateReelMusicTrack,
                                    onPickCustomMusic = viewModel::updateCustomMusicAudio,
                                    onUpdateMusicVolume = viewModel::updateMusicVolume,
                                    onSelectVoiceOverMode = viewModel::updateVoiceOverMode,
                                    onUpdateVoiceOverScript = viewModel::updateVoiceOverScript,
                                    onSaveVoiceOverAudio = viewModel::updateVoiceOverAudio,
                                    onShowMessage = viewModel::showMessage,
                                    onUpdateTheme = viewModel::updateTheme,
                                    onUpdateFontStyle = viewModel::updateFontStyle,
                                    onUpdateTextScale = viewModel::updateTextScale,
                                    onUpdateBackdropStyle = viewModel::updateBackdropStyle,
                                    onUpdateAspectRatio = viewModel::updateAspectRatio,
                                    onUpdateCustomDimensions = viewModel::updateCustomDimensions,
                                    onApplyMoodPreset = viewModel::applyMoodPreset,
                                    onMagicRemix = viewModel::magicRemix,
                                    onToggleApplyBrandKit = viewModel::toggleApplyBrandKit,
                                    onOpenBrandKitSetup = { navigateTo(ROUTE_BRAND_KIT) },
                                    onSelectExportFormat = viewModel::selectExportFormat,
                                    onSaveDraft = viewModel::saveCurrentDraft,
                                    onToggleWatermark = viewModel::toggleWatermark,
                                    onUpdateAiTopic = viewModel::updateAiTopic,
                                    onSelectAiScenario = viewModel::selectAiScenario,
                                    onSelectQuickPreset = viewModel::applyQuickPreset,
                                    onSelectAiTone = viewModel::selectAiTone,
                                    onGenerateAiBundle = { viewModel.generateAiBundle(incrementVariation = false) },
                                    onMoreAiIdeas = { viewModel.generateAiBundle(incrementVariation = true) },
                                    onUseAiBundleOnPoster = viewModel::applyGeneratedBundleToPoster,
                                    onCaptionCopied = { viewModel.showMessage("WhatsApp caption copied!") },
                                    onCopyPosterCaption = { viewModel.copyCurrentCaption(context) },
                                    onOpenAiSettings = { viewModel.setAiSettingsSheetVisible(true) },
                                    onSaveAiSettings = viewModel::saveAiSettings,
                                    onDismissAiSettings = { viewModel.setAiSettingsSheetVisible(false) },
                                    onSaveShopBranding = viewModel::saveCurrentShopBranding,
                                    onDownloadPoster = { format -> viewModel.exportPoster(context, format) },
                                    onShareToTarget = { target -> viewModel.sharePoster(context, target) },
                                    onExportAnimatedReel = { viewModel.exportAnimatedReel(context) },
                                    onShareAnimatedReel = { target -> viewModel.shareAnimatedReel(context, target) },
                                    lastExportVideoOutcome = state.lastExportVideoOutcome,
                                    onExportAnimatedReelWithOptions = { saveToGallery, customSafUri, shareTarget ->
                                        viewModel.exportAnimatedReel(
                                            context = context,
                                            saveToGallery = saveToGallery,
                                            customDestinationUri = customSafUri,
                                            directShareTarget = shareTarget
                                        )
                                    },
                                    onSaveVideoToSaf = { uri -> viewModel.saveLastExportToSaf(context, uri) },
                                    onDismissVideoExportOutcome = viewModel::dismissVideoExportOutcome,
                                    onOpenProUnlock = { viewModel.setProUnlockSheetVisible(true) },
                                    onOpenLanguageSheet = { viewModel.setLanguageSheetVisible(true) },
                                    onConvertTemplateToLanguage = { viewModel.convertActiveTemplateToLanguage() },
                                    onOpenPrintMarketplace = { navigateTo(ROUTE_PRINT_HUB) },
                                    isPrintOperatorUnlocked = isPrintOperatorUnlocked,
                                    isVerifiedAdmin = isAdminVerified,
                                    operatorCommissionPercent = operatorEffectiveCommission,
                                    aiQuotaConfig = aiQuotaConfig,
                                    onWatchRewardedAdForAiBonus = { watchRewardedForAiBonus {} }
                                )
                                }
                            }

                            composable(ROUTE_BRAND_KIT) {
                                BrandKitScreen(
                                    initialProfile = state.brandKit,
                                    isBrandKitAppliedInEditor = state.draft.isBrandKitApplied,
                                    hasMultiBrandAccess = matrixMultiBrand || isRoleProPromoUnlocked,
                                    onOpenProUpgrade = { viewModel.setProUnlockSheetVisible(true) },
                                    savedProfiles = state.savedBrandProfiles,
                                    onSelectSavedProfile = viewModel::switchBrandProfile,
                                    onDeleteSavedProfile = viewModel::deleteSavedBrandProfile,
                                    onSaveBrandKit = { profile ->
                                        viewModel.saveBrandKit(profile, applyNow = false)
                                    },
                                    onSaveAndApplyToEditor = { profile ->
                                        viewModel.saveBrandKit(profile, applyNow = true)
                                        navigateTo(ROUTE_STUDIO)
                                    }
                                )
                            }

                            composable(ROUTE_INFO) {
                                InfoComplianceScreen(
                                    selectedLanguage = state.selectedLanguage,
                                    isProUnlocked = state.preferences.isProUnlocked,
                                    upiId = effectiveUpiId,
                                    activeSubscription = state.preferences.activeSubscription,
                                    selectedBillingCycle = state.selectedBillingCycle,
                                    selectedPricingRegion = if (isAdminVerified) state.selectedPricingRegion else null,
                                    activeComplianceDoc = state.activeComplianceDoc,
                                    welcomeSoundEnabled = state.preferences.welcomeSoundEnabled,
                                    occasionRemindersEnabled = state.preferences.occasionRemindersEnabled,
                                    accountEmail = resolvedTopEmail,
                                    accountDisplayName = state.userAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName,
                                    accountPhoneNumber = state.userAccount?.phoneNumber?.ifBlank { state.preferences.savedPhone } ?: state.preferences.savedPhone,
                                    accountShopName = state.userAccount?.shopName?.ifBlank { state.preferences.savedShopName } ?: state.preferences.savedShopName,
                                    accountAddress = state.userAccount?.address?.ifBlank { state.preferences.savedAddress } ?: state.preferences.savedAddress,
                                    isSignedIn = isSignedIn,
                                    isEmailVerified = isEmailVerified,
                                    isEmailPasswordUser = isEmailPasswordUser,
                                    isAdminVerified = isAdminVerified,
                                    freeTrialEnabled = globalConfig.freeTrialEnabled,
                                    globalMarketMode = globalConfig.resolvedMarketMode(),
                                    pricingOverrides = pricingOverrides,
                                    cloudSyncError = state.cloudSyncError,
                                    onSaveCloudProfile = viewModel::updateCloudAccountProfile,
                                    onSignInClick = onSignInClick,
                                    onSignOut = onSignOut,
                                    onOpenAdminPanel = { navigateTo(ROUTE_ADMIN) },
                                    onSelectBillingCycle = viewModel::selectBillingCycle,
                                    onSelectPricingRegion = viewModel::selectPricingRegion,
                                    onActivatePlanImmediate = { tier, cycle, region ->
                                        viewModel.requestPlanActivation(tier, cycle, region)
                                    },
                                    onDemoSwitchPlan = { tier, cycle ->
                                        viewModel.activateSubscriptionPlan(
                                            tier = tier,
                                            cycle = cycle,
                                            isDemoSwitch = true,
                                            regionOverride = effectivePricingRegion
                                        )
                                    },
                                    onToggleWelcomeSound = { enabled ->
                                        viewModel.setWelcomeSoundEnabled(enabled)
                                        if (enabled) {
                                            WelcomeChimePlayer.playFestiveWelcomeChime(context, forcePlay = true)
                                            if (WelcomeChimePlayer.isMediaVolumeZero(context)) {
                                                viewModel.showMessage("फोन का मीडिया वॉल्यूम 0 है — आवाज़ सुनने के लिए वॉल्यूम बढ़ाएं 🔊")
                                            }
                                        }
                                    },
                                    onReplayWelcomeSound = {
                                        WelcomeChimePlayer.playFestiveWelcomeChime(context, forcePlay = true)
                                        if (WelcomeChimePlayer.isMediaVolumeZero(context)) {
                                            viewModel.showMessage("फोन का मीडिया वॉल्यूम 0 है — आवाज़ सुनने के लिए वॉल्यूम बढ़ाएं 🔊")
                                        }
                                    },
                                    onToggleOccasionReminders = { enabled ->
                                        if (enabled) {
                                            enableRemindersWithPermission()
                                        } else {
                                            viewModel.setOccasionRemindersEnabled(false)
                                            OccasionReminderScheduler.cancelReminders(context)
                                        }
                                    },
                                    onTestOccasionReminder = {
                                        if (PlanNotificationHelper.canPostSystemNotifications(context)) {
                                            OccasionReminderScheduler.showSampleReminderNow(context, 1)
                                            viewModel.showMessage("सैंपल रिमाइंडर सूचना भेजी गई 🔔")
                                        } else {
                                            enableRemindersWithPermission()
                                        }
                                    },
                                    onTestTwoDayFestivalAlert = {
                                        if (PlanNotificationHelper.canPostSystemNotifications(context)) {
                                            viewModel.testTwoDayFestivalAlert(context)
                                        } else {
                                            enableRemindersWithPermission()
                                        }
                                    },
                                    onShareReferralForPro = { viewModel.shareReferralToFriend(context) },
                                    onOpenLanguageSheet = { viewModel.setLanguageSheetVisible(true) },
                                    onOpenBrandKitScreen = { navigateTo(ROUTE_BRAND_KIT) },
                                    onOpenComplianceDoc = viewModel::openComplianceDoc,
                                    onShowMessage = viewModel::showMessage
                                )
                            }

                            composable(ROUTE_ADMIN) {
                                AdminDashboardScreen(
                                    isSignedIn = isSignedIn,
                                    accountEmail = resolvedTopEmail,
                                    isEmailVerified = isEmailVerified,
                                    globalConfig = state.globalAppConfig,
                                    liveAnalytics = state.adminLiveAnalytics,
                                    isSavingConfig = state.isSavingAdminConfig,
                                    activeSubscription = state.preferences.activeSubscription,
                                    previewRegionOverride = state.selectedPricingRegion,
                                    selectedBillingCycle = state.selectedBillingCycle,
                                    onSelectPreviewRegion = viewModel::selectPricingRegion,
                                    onOpenPaywallPreview = { region ->
                                        viewModel.selectPricingRegion(region)
                                        viewModel.setProUnlockSheetVisible(true)
                                    },
                                    onSimulateTier = { tier, cycle, region ->
                                        viewModel.selectPricingRegion(region)
                                        viewModel.activateSubscriptionPlan(
                                            tier = tier,
                                            cycle = cycle,
                                            isDemoSwitch = true,
                                            regionOverride = region
                                        )
                                    },
                                    onRefreshAnalytics = viewModel::refreshAdminAnalytics,
                                    onSaveGlobalConfig = viewModel::saveGlobalAppConfig,
                                    onSignOutForAdminLogin = onSignOut,
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navigateTo(ROUTE_INFO)
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_PRINT_HUB) {
                                com.example.ui.screens.PrintMarketplaceScreen(
                                    isSignedIn = isSignedIn,
                                    currentUserDisplayName = state.userAccount?.displayName.orEmpty().ifBlank { state.brandKit.brandName },
                                    currentUserPhone = state.userAccount?.phoneNumber.orEmpty().ifBlank { state.brandKit.phone },
                                    activeDraft = state.draft,
                                    activePrintSpec = com.example.model.PrintJobSpec(),
                                    commissionPercent = state.globalAppConfig.printCommissionPercent(),
                                    operatorBaseMonthlyInr = state.globalAppConfig.operatorBaseMonthlyInr(),
                                    operatorExtraDeviceInr = state.globalAppConfig.operatorExtraDeviceInr(),
                                    operatorDodoProductIds = state.globalAppConfig.operatorDodoProductIds(),
                                    currentUserEmail = resolvedTopEmail,
                                    currentRole = currentAccountRole,
                                    currentDeviceSeats = currentDeviceSeats,
                                    operatorStudioFreeForAll = isOperatorStudioFreeGlobal,
                                    showOperatorTab = allowOperatorRolePublic,
                                    onRoleAndSeatsSaved = { role, seats ->
                                        currentAccountRole = role
                                        currentDeviceSeats = seats
                                    },
                                    onSignInClick = onSignInClick,
                                    onShowMessage = viewModel::showMessage,
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navigateTo(ROUTE_STUDIO)
                                        }
                                    }
                                )
                            }

                            composable(ROUTE_AI_DESIGNER) {
                                if (isOperatorLockedOutOfStudio) {
                                    com.example.ui.components.OperatorStudioPaywallCard(
                                        featureTitle = "AI डिज़ाइनर व एडवांस टूल्स",
                                        commissionPercent = operatorEffectiveCommission,
                                        baseMonthlyInr = globalConfig.operatorBaseMonthlyInr(),
                                        extraPerDeviceInr = globalConfig.operatorExtraDeviceInr(),
                                        operatorDodoProductIds = globalConfig.operatorDodoProductIds(),
                                        currentSeats = myOperatorProfile?.studioPlanSeats ?: currentDeviceSeats,
                                        customerName = state.userAccount?.displayName.orEmpty().ifBlank { fallbackDisplayName },
                                        customerEmail = resolvedTopEmail,
                                        customerUid = signedInUidForRole,
                                        onOpenPrintHubOrders = { navigateTo(ROUTE_PRINT_HUB) },
                                        onShowMessage = viewModel::showMessage
                                    )
                                } else {
                                val aiDesignerViewModel: AiDesignerViewModel = viewModel(
                                    key = "ai_designer_vm",
                                    factory = viewModelFactory {
                                        initializer {
                                            AiDesignerViewModel(
                                                prefsRepo = StudioPreferencesRepository(context.applicationContext)
                                            )
                                        }
                                    }
                                )
                                val aiDesignerState by aiDesignerViewModel.state.collectAsStateWithLifecycle()
                                val isPaidForAi = matrixAiUnlimited || isRoleProPromoUnlocked || (isOperatorRole && isOperatorStudioUnlocked)

                                AiDesignerScreen(
                                    uiState = aiDesignerState,
                                    selectedLanguage = state.selectedLanguage,
                                    isPaidPlan = isPaidForAi || isAdminVerified,
                                    savedQuotaDate = state.preferences.aiDesignerQuotaDate,
                                    savedQuotaUsed = state.preferences.aiDesignerUsedToday,
                                    quotaConfig = aiQuotaConfig,
                                    usageSnapshot = aiUsageSnapshot,
                                    isRewardedAdReady = isRewardedReady,
                                    onWatchRewardedAdForBonus = {
                                        watchRewardedForAiBonus {
                                            aiDesignerViewModel.clearQuotaExceeded()
                                        }
                                    },
                                    onOpenOfflineTemplates = { navigateTo(ROUTE_TEMPLATES) },
                                    onSelectGroup = aiDesignerViewModel::selectGroup,
                                    onSelectPreset = aiDesignerViewModel::selectPreset,
                                    onWidthChange = aiDesignerViewModel::updateWidthInput,
                                    onHeightChange = aiDesignerViewModel::updateHeightInput,
                                    onSelectUnit = aiDesignerViewModel::selectUnit,
                                    onPromptChange = aiDesignerViewModel::updatePromptInput,
                                    onRefinementChange = aiDesignerViewModel::updateRefinementInput,
                                    onApplyQuickIdea = aiDesignerViewModel::applyQuickPrompt,
                                    onGenerateClick = {
                                        val latestSnap = com.example.data.AiQuotaTracker.snapshot(context)
                                        aiUsageSnapshot = latestSnap
                                        aiDesignerViewModel.generateNewDesign(
                                            targetLanguage = state.selectedLanguage,
                                            brandKit = state.brandKit,
                                            isPaidPlan = isPaidForAi,
                                            savedQuotaDate = state.preferences.aiDesignerQuotaDate,
                                            savedQuotaUsed = state.preferences.aiDesignerUsedToday,
                                            quotaConfig = aiQuotaConfig,
                                            usageSnapshot = latestSnap,
                                            isVerifiedAdmin = isAdminVerified,
                                            onRecordUsage = { paid ->
                                                if (!isAdminVerified) {
                                                    aiUsageSnapshot = com.example.data.AiQuotaTracker.recordTextUsage(context, paid)
                                                }
                                            }
                                        )
                                    },
                                    onRefineClick = {
                                        val latestSnap = com.example.data.AiQuotaTracker.snapshot(context)
                                        aiUsageSnapshot = latestSnap
                                        aiDesignerViewModel.refineCurrentDesign(
                                            targetLanguage = state.selectedLanguage,
                                            brandKit = state.brandKit,
                                            isPaidPlan = isPaidForAi,
                                            savedQuotaDate = state.preferences.aiDesignerQuotaDate,
                                            savedQuotaUsed = state.preferences.aiDesignerUsedToday,
                                            quotaConfig = aiQuotaConfig,
                                            usageSnapshot = latestSnap,
                                            isVerifiedAdmin = isAdminVerified,
                                            onRecordUsage = { paid ->
                                                if (!isAdminVerified) {
                                                    aiUsageSnapshot = com.example.data.AiQuotaTracker.recordTextUsage(context, paid)
                                                }
                                            }
                                        )
                                    },
                                    onOpenInStudio = { generatedDraft ->
                                        viewModel.openDraftInEditor(generatedDraft)
                                        navigateTo(ROUTE_STUDIO)
                                    },
                                    onExportHd = { generatedDraft ->
                                        viewModel.openDraftInEditor(generatedDraft)
                                        viewModel.exportPoster(context, ExportImageFormat.PNG)
                                    },
                                    onOpenUpgradeSheet = { viewModel.setProUnlockSheetVisible(true) },
                                    onShowToast = viewModel::showMessage
                                )
                                }
                            }
                        }
                    }

                    if (isWideScreen && showBannerBottom) {
                        AdMobAdaptiveBannerSlot(
                            adConfig = adConfig,
                            isStarterPlan = isStarterBannerMode,
                            pricingRegion = effectivePricingRegion,
                            activePlacement = activeBannerPlacement,
                            onOpenPro = { viewModel.setProUnlockSheetVisible(true) }
                        )
                    }
                }
            }
        }
    }

    if (showTimedFullScreenAd && currentRoute != ROUTE_ADMIN) {
        com.example.ui.components.TimedFullScreenBreakAdDialog(
            adConfig = adConfig,
            pricingRegion = effectivePricingRegion,
            onOpenPro = { viewModel.setProUnlockSheetVisible(true) },
            onDismiss = {
                showTimedFullScreenAd = false
                lastFullScreenClosedAtSec = sessionElapsedSeconds
                interstitialsShownThisSession += 1
            }
        )
    }

    if (state.showLanguageSheet) {
        LanguageSelectorSheet(
            selectedLanguage = state.selectedLanguage,
            onSelectLanguage = viewModel::selectLanguage,
            onDismiss = { viewModel.setLanguageSheetVisible(false) }
        )
    }

    if (state.showBrandKitSheet) {
        BrandKitSetupSheet(
            initialProfile = state.brandKit,
            onSave = viewModel::saveBrandKit,
            onDismiss = { viewModel.setBrandKitSheetVisible(false) }
        )
    }

    if (state.showBulkCreateDialog) {
        BulkCreateDialog(
            language = state.selectedLanguage,
            brandKit = state.brandKit,
            savedShopName = state.preferences.savedShopName,
            savedPhone = state.preferences.savedPhone,
            savedAddress = state.preferences.savedAddress,
            savedLogoUri = state.preferences.savedLogoUri,
            isProUnlocked = effectiveIsProUnlocked,
            hasBulkCreateAccess = effectiveHasBulkCreate,
            isBulkExporting = state.isBulkExporting,
            initialPresetIds = state.bulkCreatePresetOverride,
            onExportSingle = { bulkDraft, format ->
                viewModel.exportSingleBulkPoster(context, bulkDraft, format)
            },
            onExportAll = { items, format ->
                viewModel.exportAllBulkPosters(context, items, format)
            },
            onShareSingle = { bulkDraft, target ->
                viewModel.shareBulkPoster(context, bulkDraft, target)
            },
            onEditInStudio = { bulkDraft ->
                viewModel.openBulkDraftInStudio(bulkDraft)
                navigateTo(ROUTE_STUDIO)
            },
            onOpenBrandKit = { navigateTo(ROUTE_BRAND_KIT) },
            onOpenProUnlock = { viewModel.setProUnlockSheetVisible(true) },
            onShowMessage = viewModel::showMessage,
            onDismiss = { viewModel.setBulkCreateVisible(false) }
        )
    }

    if (state.showProUnlockSheet) {
        ProUnlockSheet(
            selectedLanguage = state.selectedLanguage,
            isProUnlocked = state.preferences.isProUnlocked,
            upiId = effectiveUpiId,
            activeSubscription = state.preferences.activeSubscription,
            selectedBillingCycle = state.selectedBillingCycle,
            selectedPricingRegion = if (isAdminVerified) state.selectedPricingRegion else null,
            freeTrialEnabled = globalConfig.freeTrialEnabled,
            globalMarketMode = globalConfig.resolvedMarketMode(),
            pricingOverrides = pricingOverrides,
            isAdminVerified = isAdminVerified,
            onSelectBillingCycle = viewModel::selectBillingCycle,
            onSelectPricingRegion = viewModel::selectPricingRegion,
            onActivatePlan = { tier, cycle, region ->
                viewModel.requestPlanActivation(tier, cycle, region)
            },
            onDemoSwitchPlan = { tier, cycle ->
                viewModel.activateSubscriptionPlan(
                    tier = tier,
                    cycle = cycle,
                    isDemoSwitch = true,
                    regionOverride = effectivePricingRegion
                )
            },
            onShowMessage = viewModel::showMessage,
            onDismiss = { viewModel.setProUnlockSheetVisible(false) }
        )
    }

    state.pendingPlanMandate?.let { pending ->
        val customerName = state.userAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
        val regionPaymentId = globalConfig.effectiveCustomerDodoIds(pending.region)
        val fallbackFirebaseUid = runCatching {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
        }.getOrDefault("")
        val customerUid = state.userAccount?.userId?.ifBlank { fallbackFirebaseUid } ?: fallbackFirebaseUid
        PlanUpiPaymentDialog(
            tier = pending.tier,
            cycle = pending.cycle,
            pricingRegion = pending.region,
            pricingOverrides = pricingOverrides,
            configuredPaymentId = regionPaymentId,
            customerName = customerName,
            customerEmail = resolvedTopEmail,
            customerUid = customerUid,
            isAdminVerified = isAdminVerified,
            onPaymentVerified = { tier, cycle ->
                viewModel.dismissPendingPlanMandate()
                viewModel.activateSubscriptionPlan(
                    tier = tier,
                    cycle = cycle,
                    isDemoSwitch = true,
                    regionOverride = pending.region
                )
            },
            onShowMessage = viewModel::showMessage,
            onDismiss = viewModel::dismissPendingPlanMandate
        )
    }

    state.planActivatedNotice?.let { activated ->
        PlanActivatedNoticeDialog(
            activeSubscription = activated,
            pricingRegion = effectivePricingRegion,
            pricingOverrides = pricingOverrides,
            onDismiss = viewModel::dismissPlanActivatedNotice
        )
    }

    val mustPromptRoleSelection = !hasConfirmedAccountRole

    if (state.showWelcomeGreeting && !mustPromptRoleSelection) {
        WelcomeGreetingDialog(
            welcomeSoundEnabled = state.preferences.welcomeSoundEnabled,
            occasionRemindersEnabled = state.preferences.occasionRemindersEnabled,
            onToggleSound = {
                val next = !state.preferences.welcomeSoundEnabled
                viewModel.setWelcomeSoundEnabled(next)
                if (next) {
                    WelcomeChimePlayer.playFestiveWelcomeChime(context, forcePlay = true)
                    if (WelcomeChimePlayer.isMediaVolumeZero(context)) {
                        viewModel.showMessage("फोन का मीडिया वॉल्यूम 0 है — आवाज़ सुनने के लिए वॉल्यूम बढ़ाएं 🔊")
                    }
                }
            },
            onReplaySound = {
                WelcomeChimePlayer.playFestiveWelcomeChime(context, forcePlay = true)
                if (WelcomeChimePlayer.isMediaVolumeZero(context)) {
                    viewModel.showMessage("फोन का मीडिया वॉल्यूम 0 है — आवाज़ सुनने के लिए वॉल्यूम बढ़ाएं 🔊")
                }
            },
            onEnableReminders = {
                enableRemindersWithPermission()
            },
            onSelectQuickOccasion = { templateId ->
                viewModel.openTemplateById(templateId)
                viewModel.dismissWelcomeGreeting()
                navigateTo(ROUTE_STUDIO)
            },
            onDismiss = viewModel::dismissWelcomeGreeting
        )
    }

    if (showLoginCelebrationDialog) {
        val resolvedEmail = state.userAccount?.email?.ifBlank { accountEmail } ?: accountEmail
        val resolvedName = state.userAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
        AlertDialog(
            onDismissRequest = { showLoginCelebrationDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF15803D),
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "🎉 लॉगिन सफल!",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = Color(0xFFECFDF5),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "स्वागत है, ${resolvedName.ifBlank { "स्टूडियो यूज़र" }}!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                            if (resolvedEmail.isNotBlank()) {
                                Text(
                                    text = "Google खाता: $resolvedEmail",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF047857)
                                )
                            }
                        }
                    }
                    Text(
                        text = "आपका खाता सुरक्षित रूप से सर्वर से जुड़ चुका है। अब आपका एक्टिव प्लान, ब्रांड किट और सभी बनाए गए पोस्टर क्लाउड में सुरक्षित और सिंक रहेंगे।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLoginCelebrationDialog = false },
                    modifier = Modifier.testTag("dismiss_login_celebration_button")
                ) {
                    Text("स्टूडियो शुरू करें ✓", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAccountDialog) {
        val resolvedEmail = state.userAccount?.email?.ifBlank { accountEmail } ?: accountEmail
        val resolvedName = state.userAccount?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = {
                Text(
                    text = if (isSignedIn) "क्लाउड अकाउंट सक्रिय ✓" else "अकाउंट लॉगिन",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isSignedIn) {
                        if (resolvedName.isNotBlank()) {
                            Text(
                                text = "नाम: $resolvedName",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Gmail: ${resolvedEmail.ifBlank { "Google Account Connected" }}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            color = if (currentAccountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                                Color(0xFFFEF3C7)
                            } else {
                                Color(0xFF991B1B).copy(alpha = 0.08f)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (currentAccountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                                    Color(0xFFD97706).copy(alpha = 0.6f)
                                } else {
                                    Color(0xFF991B1B).copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "यूज़र टाइप: ${currentAccountRole.shortLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentAccountRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                                        Color(0xFF92400E)
                                    } else {
                                        Color(0xFF991B1B)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        showAccountDialog = false
                                        showRoleChooserDialog = true
                                    },
                                    modifier = Modifier.testTag("account_dialog_change_role_button")
                                ) {
                                    Text("बदलें", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = "आपका डेटा, प्लान और Brand Kit सुरक्षित रूप से क्लाउड से सिंक हैं। दूसरा Gmail अकाउंट चुनने के लिए नीचे साइन आउट करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isAdminVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Button(
                                onClick = {
                                    showAccountDialog = false
                                    navigateTo(ROUTE_ADMIN)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_dialog_admin_panel_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Admin Panel & 12-Lang Analytics", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            text = "अभी आप Guest मोड में हैं। अपना प्लान, Brand Kit और Drafts सुरक्षित रखने के लिए Gmail / Google से लॉगिन करें।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                if (isSignedIn) {
                    OutlinedButton(
                        onClick = {
                            showAccountDialog = false
                            onSignOut()
                        },
                        modifier = Modifier.testTag("account_dialog_sign_out")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("साइन आउट / बदलें")
                    }
                } else {
                    Button(
                        onClick = {
                            showAccountDialog = false
                            onSignInClick()
                        },
                        modifier = Modifier.testTag("account_dialog_sign_in")
                    ) {
                        Text("Google से लॉगिन करें")
                    }
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            showAccountDialog = false
                            navigateTo(ROUTE_INFO)
                        }
                    ) {
                        Text("प्रोफ़ाइल")
                    }
                    TextButton(onClick = { showAccountDialog = false }) {
                        Text("बंद करें")
                    }
                }
            }
        )
    }

    if (mustPromptRoleSelection || showRoleChooserDialog) {
        com.example.ui.components.UserTypeSelectionDialog(
            currentRole = if (hasConfirmedAccountRole) currentAccountRole else null,
            dismissible = !mustPromptRoleSelection,
            showCustomerOption = allowCustomerRolePublic,
            showOperatorOption = allowOperatorRolePublic,
            onSelectRole = { pickedRole ->
                deviceSessionMgr.setLocalRole(context, pickedRole, markConfirmed = true)
                currentAccountRole = pickedRole
                hasConfirmedAccountRole = true
                showRoleChooserDialog = false
                if (isSignedIn) {
                    appScope.launch {
                        runCatching {
                            deviceSessionMgr.registerCurrentDevice(
                                context = context,
                                role = pickedRole,
                                maxAllowedDevices = currentDeviceSeats
                            )
                        }
                    }
                }
                if (pickedRole == com.example.model.UserAccountRole.PRINT_OPERATOR) {
                    viewModel.showMessage("प्रिंट ऑपरेटर / पार्टनर मोड चालू ✓ अपनी शॉप जोड़ने के लिए Print Hub → ऑपरेटर खोलें।")
                } else {
                    viewModel.showMessage("ग्राहक मोड चालू ✓ पोस्टर बनाएँ व नज़दीकी प्रिंटर से ऑर्डर दें।")
                }
            },
            onDismiss = { showRoleChooserDialog = false }
        )
    }
}

private fun brandKitNavLabel(language: StudioLanguage): String = when (language) {
    StudioLanguage.HINDI -> "ब्रांड किट"
    StudioLanguage.MARATHI -> "ब्रँड किट"
    StudioLanguage.BENGALI -> "ব্র্যান্ড কিট"
    StudioLanguage.TAMIL -> "பிராண்ட்"
    StudioLanguage.TELUGU -> "బ్రాండ్ కిట్"
    StudioLanguage.GUJARATI -> "બ્રાન્ડ કિટ"
    StudioLanguage.KANNADA -> "ಬ್ರ್ಯಾಂಡ್"
    StudioLanguage.MALAYALAM -> "ബ്രാൻഡ്"
    StudioLanguage.PUNJABI -> "ਬ੍ਰਾਂਡ ਕਿੱਟ"
    StudioLanguage.ODIA -> "ବ୍ରାଣ୍ଡ୍ କିଟ୍"
    StudioLanguage.ASSAMESE -> "ব্ৰেণ্ড কিট"
    StudioLanguage.ARABIC -> "الهوية"
    StudioLanguage.CHINESE -> "品牌套件"
    StudioLanguage.JAPANESE -> "ブランド"
    StudioLanguage.KOREAN -> "브랜드 키트"
    StudioLanguage.RUSSIAN -> "Бренд-кит"
    StudioLanguage.THAI -> "แบรนด์คิท"
    StudioLanguage.FRENCH -> "Marque"
    StudioLanguage.SPANISH -> "Marca"
    StudioLanguage.PORTUGUESE -> "Marca"
    else -> "Brand Kit"
}
