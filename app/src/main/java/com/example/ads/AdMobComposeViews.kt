package com.example.ads

import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button as AndroidButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AdControlConfig
import com.example.model.AdPlacementType
import com.example.model.PricingRegion
import com.example.ui.components.StudioBannerAd
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

@Composable
fun AdMobAdaptiveBannerSlot(
    adConfig: AdControlConfig,
    isStarterPlan: Boolean,
    pricingRegion: PricingRegion,
    activePlacement: AdPlacementType,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current
    val bannerUnitId = adConfig.effectiveBannerUnitId()
    val hasCustomOverride = adConfig.customAdHeadline.isNotBlank()

    // Use StudioBannerAd when previewing, when Admin set a custom sponsor creative, or no unit ID is configured
    if (isPreview || hasCustomOverride || bannerUnitId.isNullOrBlank()) {
        StudioBannerAd(
            onOpenPro = onOpenPro,
            isStarterPlan = isStarterPlan,
            pricingRegion = pricingRegion,
            adConfig = adConfig,
            activePlacement = activePlacement,
            modifier = modifier
        )
        return
    }

    var adLoaded by remember(bannerUnitId) { mutableStateOf(false) }
    var adFailed by remember(bannerUnitId) { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_adaptive_banner_slot")
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)

        val adView = remember(bannerUnitId, widthDp) {
            AdMobRuntimeManager.initialize(context)
            AdView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                adUnitId = bannerUnitId
                val size = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
                setAdSize(size)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        adLoaded = true
                        adFailed = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adLoaded = false
                        adFailed = true
                    }
                }
                runCatching {
                    loadAd(AdMobRuntimeManager.buildAdRequest(adConfig))
                }.onFailure {
                    adFailed = true
                }
            }
        }

        DisposableEffect(lifecycleOwner, adView) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> adView.pause()
                    Lifecycle.Event.ON_RESUME -> adView.resume()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                runCatching { adView.destroy() }
            }
        }

        if (adFailed || !adLoaded) {
            if (adConfig.houseAdFallbackEnabled) {
                StudioBannerAd(
                    onOpenPro = onOpenPro,
                    isStarterPlan = isStarterPlan,
                    pricingRegion = pricingRegion,
                    adConfig = adConfig,
                    activePlacement = activePlacement
                )
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    AndroidView(
                        factory = { adView },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AdMobNativeAdCard(
    adConfig: AdControlConfig,
    pricingRegion: PricingRegion,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD
    val nativeUnitId = adConfig.effectiveNativeUnitId()
    val hasCustomCreative = adConfig.customAdHeadline.isNotBlank()

    var loadedNativeAd by remember(nativeUnitId) { mutableStateOf<NativeAd?>(null) }

    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant.toArgb()
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary.toArgb()
    val density = LocalDensity.current

    LaunchedEffect(nativeUnitId, hasCustomCreative, isPreview) {
        if (isPreview || hasCustomCreative || nativeUnitId.isNullOrBlank()) return@LaunchedEffect
        AdMobRuntimeManager.initialize(context)
        runCatching {
            val loader = AdLoader.Builder(context.applicationContext, nativeUnitId)
                .forNativeAd { ad ->
                    loadedNativeAd?.destroy()
                    loadedNativeAd = ad
                }
                .withNativeAdOptions(NativeAdOptions.Builder().build())
                .build()
            loader.loadAd(AdMobRuntimeManager.buildAdRequest(adConfig))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            loadedNativeAd?.destroy()
            loadedNativeAd = null
        }
    }

    val nativeAd = loadedNativeAd
    if (nativeAd != null && !hasCustomCreative) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = modifier
                .fillMaxWidth()
                .testTag("admob_native_ad_card")
        ) {
            AndroidView(
                factory = { ctx ->
                    val padPx = with(density) { 12.dp.roundToPx() }
                    val gapPx = with(density) { 8.dp.roundToPx() }
                    val iconPx = with(density) { 42.dp.roundToPx() }

                    val adView = NativeAdView(ctx).apply {
                        setBackgroundColor(surfaceColor)
                    }
                    val root = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(padPx, padPx, padPx, padPx)
                    }
                    val topRow = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    val iconView = ImageView(ctx).apply {
                        layoutParams = LinearLayout.LayoutParams(iconPx, iconPx).apply {
                            marginEnd = gapPx
                        }
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    val textCol = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    val badgeAndTitle = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    val adBadge = TextView(ctx).apply {
                        text = "Ad"
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(onPrimaryColor)
                        setBackgroundColor(primaryColor)
                        setPadding(gapPx, 2, gapPx, 2)
                    }
                    val headlineView = TextView(ctx).apply {
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                        typeface = Typeface.DEFAULT_BOLD
                        setTextColor(onSurfaceColor)
                        maxLines = 1
                        setPadding(gapPx, 0, 0, 0)
                    }
                    val bodyView = TextView(ctx).apply {
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                        setTextColor(mutedColor)
                        maxLines = 2
                    }
                    val ctaButton = AndroidButton(ctx).apply {
                        isAllCaps = false
                        setBackgroundColor(primaryColor)
                        setTextColor(onPrimaryColor)
                        minHeight = with(density) { 48.dp.roundToPx() }
                    }

                    badgeAndTitle.addView(adBadge)
                    badgeAndTitle.addView(headlineView)
                    textCol.addView(badgeAndTitle)
                    textCol.addView(bodyView)
                    topRow.addView(iconView)
                    topRow.addView(textCol)
                    root.addView(topRow)
                    root.addView(
                        ctaButton,
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = gapPx }
                    )
                    adView.addView(root)
                    adView.iconView = iconView
                    adView.headlineView = headlineView
                    adView.bodyView = bodyView
                    adView.callToActionView = ctaButton
                    adView
                },
                update = { adView ->
                    (adView.headlineView as? TextView)?.text = nativeAd.headline.orEmpty()
                    (adView.bodyView as? TextView)?.text = nativeAd.body.orEmpty()
                    val cta = adView.callToActionView as? AndroidButton
                    if (nativeAd.callToAction.isNullOrBlank()) {
                        cta?.visibility = android.view.View.GONE
                    } else {
                        cta?.visibility = android.view.View.VISIBLE
                        cta?.text = nativeAd.callToAction
                    }
                    val iconImg = adView.iconView as? ImageView
                    val iconDrawable = nativeAd.icon?.drawable
                    if (iconDrawable != null) {
                        iconImg?.visibility = android.view.View.VISIBLE
                        iconImg?.setImageDrawable(iconDrawable)
                    } else {
                        iconImg?.visibility = android.view.View.GONE
                    }
                    adView.setNativeAd(nativeAd)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else if (hasCustomCreative) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = modifier
                .fillMaxWidth()
                .testTag("custom_native_promo_card")
        ) {
            StudioBannerAd(
                onOpenPro = onOpenPro,
                isStarterPlan = false,
                pricingRegion = pricingRegion,
                adConfig = adConfig,
                activePlacement = AdPlacementType.PROMO_STRIP
            )
        }
    } else if (adConfig.houseAdFallbackEnabled) {
        // Subtle compact sponsored upgrade card while waiting for native fill
        Surface(
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
            modifier = modifier
                .fillMaxWidth()
                .testTag("native_ad_fallback_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Ad",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isGlobalUsd) "Sponsored • Upgrade for 100% Ad-Free Studio" else "विज्ञापन • 100% Ad-Free अनुभव पाएँ",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isGlobalUsd) "Starter keeps only a tiny banner • Standard removes all ads" else "Starter में सिर्फ़ Banner • Standard में कोई ऐड नहीं",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = onOpenPro,
                    modifier = Modifier.testTag("native_fallback_plans_button")
                ) {
                    Text(if (isGlobalUsd) "Plans" else "प्लान")
                }
            }
        }
    }
}

@Composable
fun RewardedAdFreePassCard(
    rewardMinutes: Int,
    isPassActive: Boolean,
    remainingPassSeconds: Int,
    isRewardedReady: Boolean,
    pricingRegion: PricingRegion,
    onWatchRewardedAd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGlobalUsd = pricingRegion == PricingRegion.GLOBAL_USD

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isPassActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            1.dp,
            if (isPassActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("rewarded_ad_free_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isPassActive) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPassActive) {
                        if (isGlobalUsd) "Ad-Free Pass Active • ${AdControlConfig.formatDurationCompact(remainingPassSeconds)} left"
                        else "Ad-Free पास चालू • ${AdControlConfig.formatDurationCompact(remainingPassSeconds)} शेष"
                    } else {
                        if (isGlobalUsd) "Want ${rewardMinutes} min Ad-Free?"
                        else "${rewardMinutes} मिनट Ad-Free चाहिए?"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isPassActive) {
                        if (isGlobalUsd) "All banners & break ads paused"
                        else "सभी बैनर और ब्रेक ऐड रुके हुए हैं"
                    } else if (isRewardedReady) {
                        if (isGlobalUsd) "Watch one short ad to unlock"
                        else "एक छोटा वीडियो देखकर तुरंत अनलॉक करें"
                    } else {
                        if (isGlobalUsd) "Loading bonus video..."
                        else "बोनस वीडियो तैयार हो रहा है..."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!isPassActive) {
                TextButton(
                    onClick = onWatchRewardedAd,
                    modifier = Modifier.testTag("rewarded_ad_free_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isGlobalUsd) "Watch" else "देखें",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
