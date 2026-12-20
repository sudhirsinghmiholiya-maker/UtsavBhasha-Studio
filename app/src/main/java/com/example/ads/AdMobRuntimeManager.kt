package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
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

    private val _lastStatusMessage = MutableStateFlow("AdMob ready to initialize")
    val lastStatusMessage: StateFlow<String> = _lastStatusMessage.asStateFlow()

    private var interstitialAd: InterstitialAd? = null
    private var loadedInterstitialUnitId: String? = null
    private var isLoadingInterstitial = false

    private var rewardedAd: RewardedAd? = null
    private var loadedRewardedUnitId: String? = null
    private var isLoadingRewarded = false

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

    fun preloadInterstitial(context: Context, adUnitId: String?) {
        val unitId = adUnitId?.trim().orEmpty()
        if (unitId.isBlank()) {
            clearInterstitial()
            return
        }
        if (interstitialAd != null && loadedInterstitialUnitId == unitId) return
        if (isLoadingInterstitial && loadedInterstitialUnitId == unitId) return

        initialize(context)
        isLoadingInterstitial = true
        loadedInterstitialUnitId = unitId

        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                unitId,
                AdRequest.Builder().build(),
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

    fun preloadRewarded(context: Context, adUnitId: String?) {
        val unitId = adUnitId?.trim().orEmpty()
        if (unitId.isBlank()) {
            clearRewarded()
            return
        }
        if (rewardedAd != null && loadedRewardedUnitId == unitId) return
        if (isLoadingRewarded && loadedRewardedUnitId == unitId) return

        initialize(context)
        isLoadingRewarded = true
        loadedRewardedUnitId = unitId

        runCatching {
            RewardedAd.load(
                context.applicationContext,
                unitId,
                AdRequest.Builder().build(),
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

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}
