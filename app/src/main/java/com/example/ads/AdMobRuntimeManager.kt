package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.util.Log
import com.example.model.AdControlConfig
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

object AdMobRuntimeManager {
    private const val TAG = "AdMobRuntime"

    private val initStarted = AtomicBoolean(false)
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private val _isAppOpenReady = MutableStateFlow(false)
    val isAppOpenReady: StateFlow<Boolean> = _isAppOpenReady.asStateFlow()

    private val _lastStatusMessage = MutableStateFlow("AdMob ready to initialize")
    val lastStatusMessage: StateFlow<String> = _lastStatusMessage.asStateFlow()

    private var interstitialAd: InterstitialAd? = null
    private var loadedInterstitialUnitId: String? = null
    private var isLoadingInterstitial = false

    private var rewardedAd: RewardedAd? = null
    private var loadedRewardedUnitId: String? = null
    private var isLoadingRewarded = false

    private var appOpenAd: AppOpenAd? = null
    private var loadedAppOpenUnitId: String? = null
    private var isLoadingAppOpen = false
    private var lastAppOpenShownAtMillis: Long = 0L

    fun initialize(context: Context) {
        if (initStarted.getAndSet(true)) return
        val appContext = context.applicationContext
        runCatching {
            MobileAds.initialize(appContext) {
                _isInitialized.value = true
                _lastStatusMessage.value = "AdMob SDK initialized"
            }
        }.onFailure { err ->
            initStarted.set(false)
            _lastStatusMessage.value = "AdMob init skipped: ${err.message ?: "offline"}"
            Log.w(TAG, "MobileAds.initialize failed", err)
        }
    }

    fun applyRequestConfiguration(config: AdControlConfig) {
        runCatching {
            val ratingConst = when (config.maxAdContentRating.uppercase()) {
                "PG" -> RequestConfiguration.MAX_AD_CONTENT_RATING_PG
                "T" -> RequestConfiguration.MAX_AD_CONTENT_RATING_T
                "MA" -> RequestConfiguration.MAX_AD_CONTENT_RATING_MA
                else -> RequestConfiguration.MAX_AD_CONTENT_RATING_G
            }
            val tfcdConst = if (config.childDirectedTreatment) {
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
            } else {
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED
            }
            val builder = RequestConfiguration.Builder()
                .setMaxAdContentRating(ratingConst)
                .setTagForChildDirectedTreatment(tfcdConst)
            val testIds = config.parsedTestDeviceIds()
            if (testIds.isNotEmpty()) {
                builder.setTestDeviceIds(testIds)
            }
            MobileAds.setRequestConfiguration(builder.build())
        }.onFailure { err ->
            Log.w(TAG, "applyRequestConfiguration failed", err)
        }
    }

    fun buildAdRequest(config: AdControlConfig): AdRequest {
        val builder = AdRequest.Builder()
        if (config.nonPersonalizedAdsOnly) {
            val extras = Bundle().apply { putString("npa", "1") }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    fun preloadInterstitial(context: Context, adUnitId: String?, config: AdControlConfig = AdControlConfig.DEFAULT) {
        val unitId = adUnitId?.trim().orEmpty()
        if (unitId.isBlank()) {
            clearInterstitial()
            return
        }
        if (interstitialAd != null && loadedInterstitialUnitId == unitId) return
        if (isLoadingInterstitial && loadedInterstitialUnitId == unitId) return

        initialize(context)
        applyRequestConfiguration(config)
        isLoadingInterstitial = true
        loadedInterstitialUnitId = unitId

        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                unitId,
                buildAdRequest(config),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        _isInterstitialReady.value = true
                        _lastStatusMessage.value = "Interstitial ready"
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                        _isInterstitialReady.value = false
                        _lastStatusMessage.value = "Interstitial no-fill (${error.code})"
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
            _isInterstitialReady.value = false
        }
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        onDismissed: () -> Unit,
        onNotReady: () -> Unit
    ) {
        val ad = interstitialAd
        if (activity == null || activity.isFinishing || ad == null) {
            onNotReady()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _isInterstitialReady.value = false
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                _isInterstitialReady.value = false
                onDismissed()
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure {
            interstitialAd = null
            _isInterstitialReady.value = false
            onNotReady()
        }
    }

    fun clearInterstitial() {
        interstitialAd = null
        loadedInterstitialUnitId = null
        isLoadingInterstitial = false
        _isInterstitialReady.value = false
    }

    fun preloadRewarded(context: Context, adUnitId: String?, config: AdControlConfig = AdControlConfig.DEFAULT) {
        val unitId = adUnitId?.trim().orEmpty()
        if (unitId.isBlank()) {
            clearRewarded()
            return
        }
        if (rewardedAd != null && loadedRewardedUnitId == unitId) return
        if (isLoadingRewarded && loadedRewardedUnitId == unitId) return

        initialize(context)
        applyRequestConfiguration(config)
        isLoadingRewarded = true
        loadedRewardedUnitId = unitId

        runCatching {
            RewardedAd.load(
                context.applicationContext,
                unitId,
                buildAdRequest(config),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                        _isRewardedReady.value = true
                        _lastStatusMessage.value = "Rewarded video ready"
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isLoadingRewarded = false
                        _isRewardedReady.value = false
                        _lastStatusMessage.value = "Rewarded no-fill (${error.code})"
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
            _isRewardedReady.value = false
        }
    }

    fun showRewardedIfReady(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onDismissed: () -> Unit,
        onNotReady: () -> Unit
    ) {
        val ad = rewardedAd
        if (activity == null || activity.isFinishing || ad == null) {
            onNotReady()
            return
        }
        var rewarded = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                if (!rewarded) onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                onNotReady()
            }
        }
        runCatching {
            ad.show(activity) {
                rewarded = true
                onRewardEarned()
            }
        }.onFailure {
            rewardedAd = null
            _isRewardedReady.value = false
            onNotReady()
        }
    }

    fun clearRewarded() {
        rewardedAd = null
        loadedRewardedUnitId = null
        isLoadingRewarded = false
        _isRewardedReady.value = false
    }

    fun preloadAppOpen(context: Context, adUnitId: String?, config: AdControlConfig = AdControlConfig.DEFAULT) {
        val unitId = adUnitId?.trim().orEmpty()
        if (unitId.isBlank() || !config.appOpenEnabled) {
            clearAppOpen()
            return
        }
        if (appOpenAd != null && loadedAppOpenUnitId == unitId) return
        if (isLoadingAppOpen && loadedAppOpenUnitId == unitId) return

        initialize(context)
        applyRequestConfiguration(config)
        isLoadingAppOpen = true
        loadedAppOpenUnitId = unitId

        runCatching {
            AppOpenAd.load(
                context.applicationContext,
                unitId,
                buildAdRequest(config),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                        isLoadingAppOpen = false
                        _isAppOpenReady.value = true
                        _lastStatusMessage.value = "App Open ad ready"
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        appOpenAd = null
                        isLoadingAppOpen = false
                        _isAppOpenReady.value = false
                        _lastStatusMessage.value = "App Open no-fill (${error.code})"
                    }
                }
            )
        }.onFailure {
            isLoadingAppOpen = false
            _isAppOpenReady.value = false
        }
    }

    fun showAppOpenIfEligible(
        activity: Activity?,
        cooldownMinutes: Int,
        onShown: () -> Unit = {}
    ): Boolean {
        val ad = appOpenAd ?: return false
        if (activity == null || activity.isFinishing) return false
        val now = System.currentTimeMillis()
        val cooldownMs = cooldownMinutes.coerceIn(1, 240) * 60_000L
        if (lastAppOpenShownAtMillis > 0L && now - lastAppOpenShownAtMillis < cooldownMs) {
            return false
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                _isAppOpenReady.value = false
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                _isAppOpenReady.value = false
            }
        }
        return runCatching {
            lastAppOpenShownAtMillis = now
            ad.show(activity)
            onShown()
            true
        }.getOrElse {
            appOpenAd = null
            _isAppOpenReady.value = false
            false
        }
    }

    fun clearAppOpen() {
        appOpenAd = null
        loadedAppOpenUnitId = null
        isLoadingAppOpen = false
        _isAppOpenReady.value = false
    }

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
