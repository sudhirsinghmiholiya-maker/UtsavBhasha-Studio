package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.export.QrCodeGenerator
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterAnimationStyle
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PosterPreviewCanvas(
    draft: PosterDraft,
    language: StudioLanguage,
    modifier: Modifier = Modifier,
    isCompactThumbnail: Boolean = false,
    interactiveGesturesEnabled: Boolean = false,
    onPhotoTransform: (dxNorm: Float, dyNorm: Float, zoom: Float) -> Unit = { _, _, _ -> },
    onQrTransform: (dxNorm: Float, dyNorm: Float, scale: Float) -> Unit = { _, _, _ -> }
) {
    val theme = draft.effectiveTheme()
    val fontFamily = if (draft.fontStyle == PosterFontStyle.CLASSIC) {
        language.classicFontFamily
    } else {
        language.fontFamily
    }
    val shapeRadius = if (isCompactThumbnail) 16.dp else 20.dp
    val canvasRatio = draft.resolvedRatio().coerceIn(0.45f, 2.2f)

    val animProgress = if (!isCompactThumbnail && draft.animationStyle != PosterAnimationStyle.NONE) {
        val transition = rememberInfiniteTransition(label = "poster_reel_preview")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "reel_progress"
        )
        progress
    } else {
        0f
    }

    val latestDraft by rememberUpdatedState(draft)
    val latestOnPhotoTransform by rememberUpdatedState(onPhotoTransform)
    val latestOnQrTransform by rememberUpdatedState(onQrTransform)

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Surface(
        modifier = modifier
            .widthIn(max = if (canvasRatio > 1.3f) 540.dp else 460.dp)
            .fillMaxWidth()
            .aspectRatio(canvasRatio),
        shape = RoundedCornerShape(shapeRadius),
        shadowElevation = if (isCompactThumbnail) 4.dp else 10.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(theme.gradientStart, theme.gradientEnd)
                        )
                    )
                    .graphicsLayer {
                        if (!isCompactThumbnail && draft.animationStyle == PosterAnimationStyle.ZOOM_GLOW) {
                            val pulse = 1f + 0.038f * (0.5f - 0.5f * cos(animProgress * 2f * PI.toFloat()))
                            scaleX = pulse
                            scaleY = pulse
                        } else if (!isCompactThumbnail && draft.animationStyle == PosterAnimationStyle.SLIDE_REVEAL) {
                            val intro = (animProgress / 0.28f).coerceIn(0f, 1f)
                            val eased = 1f - (1f - intro) * (1f - intro)
                            translationY = (1f - eased) * 18f
                            alpha = 0.72f + 0.28f * eased
                        }
                    }
            ) {
                val density = LocalDensity.current
                val canvasWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
                val canvasHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }

                val isWideBanner = canvasRatio > 1.28f
                val minDim = minOf(maxWidth.value, maxHeight.value)
                val scale = (minDim / 340f).coerceIn(0.42f, 1.35f)

                // Backdrop decoration
                when (draft.backdropStyle) {
                    PosterBackdropStyle.FESTIVE_BANNER -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(if (isWideBanner) 0.42f else 0.32f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_festive_banner_1795856751934),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.55f)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, theme.gradientStart)
                                        )
                                    )
                            )
                        }
                    }

                    PosterBackdropStyle.MANDALA_FRAME -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height * 0.42f
                            val baseR = size.minDimension * 0.17f
                            listOf(1f, 1.45f, 1.9f, 2.38f).forEach { mult ->
                                drawCircle(
                                    color = theme.accentColor.copy(alpha = 0.16f),
                                    radius = baseR * mult,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                            val count = 16
                            for (i in 0 until count) {
                                val angle = (2.0 * Math.PI * i) / count
                                val px = cx + (baseR * 1.45f * cos(angle)).toFloat()
                                val py = cy + (baseR * 1.45f * sin(angle)).toFloat()
                                drawCircle(
                                    color = theme.accentColor.copy(alpha = 0.13f),
                                    radius = baseR * 0.32f,
                                    center = Offset(px, py),
                                    style = Stroke(width = 2f)
                                )
                            }
                        }
                    }

                    PosterBackdropStyle.MINIMAL_BORDER -> Unit
                }

                // Ornamental border canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerInset = 11.dp.toPx() * scale.coerceAtLeast(0.5f)
                    val innerInset = 16.dp.toPx() * scale.coerceAtLeast(0.5f)
                    drawRoundRect(
                        color = theme.accentColor.copy(alpha = 0.72f),
                        topLeft = Offset(outerInset, outerInset),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - outerInset * 2,
                            size.height - outerInset * 2
                        ),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = (2.dp * scale.coerceAtLeast(0.5f)).toPx())
                    )
                    drawRoundRect(
                        color = theme.accentColor.copy(alpha = 0.34f),
                        topLeft = Offset(innerInset, innerInset),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - innerInset * 2,
                            size.height - innerInset * 2
                        ),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        style = Stroke(width = (1.dp * scale.coerceAtLeast(0.5f)).toPx())
                    )
                }

                // Main Poster Content
                val vPad = if (isWideBanner) (14 * scale).dp else (22 * scale).dp
                val hPad = if (isWideBanner) (24 * scale).dp else (22 * scale).dp
                val textMult = draft.textScale.multiplier
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = hPad, vertical = vPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val topOffset = if (draft.offerStamp.isNotBlank()) (20f * scale) else if (isWideBanner) 2f else (4f * scale)
                        Spacer(modifier = Modifier.height(topOffset.dp))

                        if (draft.badge.isNotBlank()) {
                            val badgeTextColor = if (theme.accentColor.luminance() < 0.45f) {
                                Color.White
                            } else {
                                theme.footerBg
                            }
                            Surface(
                                color = theme.accentColor,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = draft.badge,
                                    color = badgeTextColor,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (11.5f * scale).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                        horizontal = (14 * scale).dp,
                                        vertical = (4 * scale).dp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(((if (isWideBanner) 6 else 10) * scale).dp))
                        }

                        val activeProducts = draft.activeProductItems()
                        val hasCatalog = activeProducts.isNotEmpty()
                        val activePhotoUri = draft.effectivePhotoUri()
                        val hasCutoutBgRemoved = !draft.photoRemovedBgUri.isNullOrBlank()
                        val hasVisualLogoSlot = !activePhotoUri.isNullOrBlank() || draft.logoPlaceholderIcon != null
                        if (!activePhotoUri.isNullOrBlank()) {
                            val isArch = draft.photoShapeMode == PhotoShapeMode.ARCH_TEMPLE
                            val isGlow = draft.photoShapeMode == PhotoShapeMode.DIYA_GLOW
                            val isCircleOrGolden = draft.photoShapeMode == PhotoShapeMode.CIRCLE ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                                isGlow
                            val photoShape = when {
                                isArch -> RoundedCornerShape(
                                    topStartPercent = 50,
                                    topEndPercent = 50,
                                    bottomStartPercent = 14,
                                    bottomEndPercent = 14
                                )
                                isCircleOrGolden -> CircleShape
                                else -> RoundedCornerShape((12 * scale).dp)
                            }
                            val isGolden = draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                                isArch
                            val isOrnamental = draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL
                            val goldBrush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFFF59E0B),
                                    Color(0xFFFEF08A),
                                    Color(0xFFD97706),
                                    Color(0xFFFFFBEB),
                                    Color(0xFFF59E0B)
                                )
                            )
                            val basePhoto = when {
                                hasCatalog && isWideBanner -> 40f
                                hasCatalog -> 48f
                                isWideBanner -> 50f
                                draft.resolvedHeightPx() > draft.resolvedWidthPx() -> 78f
                                else -> 68f
                            }
                            val photoSize = basePhoto * scale
                            val photoDragMod = if (interactiveGesturesEnabled) {
                                Modifier.pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val cur = latestDraft
                                        val dx = pan.x / canvasWidthPx
                                        val dy = pan.y / canvasHeightPx
                                        latestOnPhotoTransform(
                                            (cur.photoOffsetX + dx).coerceIn(-0.42f, 0.42f),
                                            (cur.photoOffsetY + dy).coerceIn(-0.42f, 0.42f),
                                            (cur.photoZoom * zoom).coerceIn(0.55f, 2.25f)
                                        )
                                    }
                                }
                            } else {
                                Modifier
                            }

                            Box(
                                modifier = Modifier
                                    .size(
                                        width = photoSize.dp,
                                        height = if (isArch) (photoSize * 1.14f).dp else photoSize.dp
                                    )
                                    .offset {
                                        IntOffset(
                                            x = (draft.photoOffsetX * canvasWidthPx).roundToInt(),
                                            y = (draft.photoOffsetY * canvasHeightPx).roundToInt()
                                        )
                                    }
                                    .graphicsLayer {
                                        val z = draft.photoZoom.coerceIn(0.55f, 2.25f)
                                        scaleX = z
                                        scaleY = z
                                    }
                                    .then(
                                        when {
                                            isGlow -> {
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.radialGradient(
                                                            listOf(
                                                                Color(0xFFFDE047).copy(alpha = 0.55f),
                                                                theme.accentColor.copy(alpha = 0.25f),
                                                                Color.Transparent
                                                            )
                                                        )
                                                    )
                                                    .border((2.8f * scale).dp, Color(0xFFFDE047), CircleShape)
                                            }
                                            isArch && hasCutoutBgRemoved -> {
                                                Modifier
                                                    .clip(photoShape)
                                                    .background(theme.footerBg.copy(alpha = 0.35f))
                                                    .border((3f * scale).dp, goldBrush, photoShape)
                                            }
                                            isGolden && hasCutoutBgRemoved -> {
                                                Modifier
                                                    .clip(photoShape)
                                                    .background(Color(0xFFFEF08A).copy(alpha = 0.22f))
                                                    .border((3.2f * scale).dp, goldBrush, photoShape)
                                            }
                                            isGolden -> {
                                                Modifier
                                                    .clip(photoShape)
                                                    .background(Color.White.copy(alpha = 0.95f))
                                                    .border((3.5f * scale).dp, goldBrush, photoShape)
                                            }
                                            hasCutoutBgRemoved -> {
                                                Modifier
                                            }
                                            else -> {
                                                Modifier
                                                    .clip(photoShape)
                                                    .background(Color.White.copy(alpha = 0.92f))
                                                    .border((2 * scale).dp, theme.accentColor, photoShape)
                                            }
                                        }
                                    )
                                    .then(photoDragMod)
                                    .testTag("poster_photo_slot"),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = activePhotoUri,
                                    contentDescription = "Uploaded photo or shop logo",
                                    contentScale = if (hasCutoutBgRemoved || draft.photoCropMode == PhotoCropMode.FIT_INSIDE) {
                                        ContentScale.Fit
                                    } else {
                                        ContentScale.Crop
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (isOrnamental) {
                                    Text(
                                        text = "👑",
                                        fontSize = (12f * scale).sp,
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .offset(y = (-8 * scale).dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(((if (isWideBanner || hasCatalog) 5 else 10) * scale).dp))
                        } else if (draft.logoPlaceholderIcon != null) {
                            val placeholderIcon = draft.logoPlaceholderIcon
                            val isArch = draft.photoShapeMode == PhotoShapeMode.ARCH_TEMPLE
                            val isGlow = draft.photoShapeMode == PhotoShapeMode.DIYA_GLOW
                            val isCircleOrGolden = draft.photoShapeMode == PhotoShapeMode.CIRCLE ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                                isGlow
                            val photoShape = when {
                                isArch -> RoundedCornerShape(
                                    topStartPercent = 50,
                                    topEndPercent = 50,
                                    bottomStartPercent = 14,
                                    bottomEndPercent = 14
                                )
                                isCircleOrGolden -> CircleShape
                                else -> RoundedCornerShape((12 * scale).dp)
                            }
                            val isGolden = draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                                isArch ||
                                isGlow
                            val basePhoto = when {
                                hasCatalog && isWideBanner -> 38f
                                hasCatalog -> 46f
                                isWideBanner -> 48f
                                draft.resolvedHeightPx() > draft.resolvedWidthPx() -> 74f
                                else -> 64f
                            }
                            val photoSize = basePhoto * scale
                            val monogram = draft.logoPlaceholderLabel?.takeIf { it.isNotBlank() } ?: "LOGO"
                            Box(
                                modifier = Modifier
                                    .size(
                                        width = photoSize.dp,
                                        height = if (isArch) (photoSize * 1.12f).dp else photoSize.dp
                                    )
                                    .clip(photoShape)
                                    .background(theme.footerBg.copy(alpha = 0.88f))
                                    .border(
                                        width = ((if (isGolden) 3f else 2f) * scale).dp,
                                        color = if (isGolden) Color(0xFFF59E0B) else theme.accentColor,
                                        shape = photoShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (placeholderIcon == BrandLogoPlaceholderIcon.MONOGRAM) {
                                    Text(
                                        text = monogram,
                                        color = theme.accentColor,
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (18f * scale).sp,
                                        maxLines = 1
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = placeholderIcon.symbol,
                                            fontSize = (20f * scale).sp
                                        )
                                        Text(
                                            text = monogram,
                                            color = theme.footerTextColor,
                                            fontSize = (8f * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(((if (isWideBanner || hasCatalog) 5 else 10) * scale).dp))
                        } else {
                            Spacer(modifier = Modifier.height(((if (isWideBanner || hasCatalog) 4 else 10) * scale).dp))
                        }

                        if (draft.recipientCustomerName.isNotBlank()) {
                            Surface(
                                color = theme.accentColor.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke((1 * scale).dp, theme.accentColor.copy(alpha = 0.85f)),
                                modifier = Modifier.padding(bottom = (6 * scale).dp)
                            ) {
                                Text(
                                    text = "✨ प्रिय ${draft.recipientCustomerName} जी ✨",
                                    color = theme.accentColor,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (11.5f * scale * textMult).sp,
                                    modifier = Modifier.padding(horizontal = (10 * scale).dp, vertical = (3 * scale).dp)
                                )
                            }
                        }

                        val contrastShadow = Shadow(
                            color = if (theme.isLightBackground) {
                                Color.White.copy(alpha = 0.45f)
                            } else {
                                Color.Black.copy(alpha = 0.55f)
                            },
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f
                        )
                        val baseTitleSp = when {
                            hasCatalog && isWideBanner -> 13f
                            hasCatalog -> 14.5f
                            isWideBanner && hasVisualLogoSlot -> 15.5f
                            isWideBanner -> 18f
                            !hasVisualLogoSlot -> 21f
                            else -> 18f
                        }
                        val titleSizeSp = baseTitleSp * scale * textMult
                        Text(
                            text = draft.title,
                            color = theme.titleColor,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = titleSizeSp.sp,
                            lineHeight = (titleSizeSp * 1.22f).sp,
                            textAlign = TextAlign.Center,
                            style = TextStyle(shadow = contrastShadow),
                            maxLines = when {
                                hasCatalog && isWideBanner -> 1
                                hasCatalog || isWideBanner -> 2
                                else -> 3
                            },
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(((if (isWideBanner || hasCatalog) 3 else 8) * scale).dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.32f)
                                .height((1.5f * scale).dp)
                                .background(theme.accentColor.copy(alpha = 0.7f))
                        )
                        Spacer(modifier = Modifier.height(((if (isWideBanner || hasCatalog) 3 else 8) * scale).dp))

                        val msgFontSp = (when {
                            hasCatalog -> 10f
                            isWideBanner -> 11.5f
                            else -> 12.5f
                        }) * scale * textMult
                        val msgLineHeightSp = (when {
                            hasCatalog -> 13.5f
                            isWideBanner -> 16f
                            else -> 18f
                        }) * scale * textMult
                        Text(
                            text = draft.message,
                            color = theme.bodyColor,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = msgFontSp.sp,
                            lineHeight = msgLineHeightSp.sp,
                            textAlign = TextAlign.Center,
                            style = TextStyle(shadow = contrastShadow),
                            maxLines = when {
                                hasCatalog && (isWideBanner || activeProducts.size > 2) -> 1
                                hasCatalog || isWideBanner -> 2
                                else -> 4
                            },
                            overflow = TextOverflow.Ellipsis
                        )

                        if (hasCatalog) {
                            Spacer(modifier = Modifier.height((5 * scale).dp))
                            val rowPairs = if (isWideBanner && activeProducts.size <= 4) {
                                listOf(activeProducts)
                            } else {
                                activeProducts.chunked(2)
                            }
                            Column(
                                verticalArrangement = Arrangement.spacedBy((4 * scale).dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("poster_product_rate_grid")
                            ) {
                                rowPairs.forEach { rowItems ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy((5 * scale).dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowItems.forEach { item ->
                                            Surface(
                                                color = theme.footerBg.copy(alpha = 0.88f),
                                                shape = RoundedCornerShape((8 * scale).dp),
                                                border = BorderStroke(
                                                    (1 * scale).dp,
                                                    theme.accentColor.copy(alpha = 0.75f)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(
                                                        horizontal = (6 * scale).dp,
                                                        vertical = (4 * scale).dp
                                                    ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy((5 * scale).dp)
                                                ) {
                                                    if (!item.imageUri.isNullOrBlank()) {
                                                        AsyncImage(
                                                            model = item.imageUri,
                                                            contentDescription = item.name,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .size((24 * scale).dp)
                                                                .clip(RoundedCornerShape((5 * scale).dp))
                                                                .background(Color.White)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.name.ifBlank { "Offer Item" },
                                                            color = theme.footerTextColor,
                                                            fontFamily = fontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = (8.8f * scale).sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy((4 * scale).dp)
                                                        ) {
                                                            if (item.originalPrice.isNotBlank()) {
                                                                Text(
                                                                    text = item.originalPrice,
                                                                    color = theme.footerTextColor.copy(alpha = 0.65f),
                                                                    fontSize = (7.8f * scale).sp,
                                                                    textDecoration = TextDecoration.LineThrough,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                            if (item.offerPrice.isNotBlank()) {
                                                                Text(
                                                                    text = item.offerPrice,
                                                                    color = Color(0xFFFEF08A),
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    fontSize = (9.5f * scale).sp,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (!isWideBanner && rowItems.size == 1 && activeProducts.size > 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else if (draft.hasPriceOffer()) {
                            Spacer(modifier = Modifier.height((6 * scale).dp))
                            Surface(
                                color = Color(0xFFDC2626),
                                shape = RoundedCornerShape((8 * scale).dp),
                                border = BorderStroke((1.5f * scale).dp, Color(0xFFFDE047)),
                                modifier = Modifier.padding(vertical = (4 * scale).dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = (10 * scale).dp, vertical = (4 * scale).dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy((6 * scale).dp)
                                ) {
                                    if (draft.originalPriceStrike.isNotBlank()) {
                                        Text(
                                            text = draft.originalPriceStrike,
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontFamily = fontFamily,
                                            fontSize = (12f * scale).sp,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                        Text(
                                            text = "→",
                                            color = Color(0xFFFEF08A),
                                            fontSize = (11f * scale).sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (draft.offerPrice.isNotBlank()) {
                                        Text(
                                            text = draft.offerPrice,
                                            color = Color(0xFFFEF08A),
                                            fontFamily = fontFamily,
                                            fontSize = (14f * scale).sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    if (draft.discountTag.isNotBlank()) {
                                        Surface(
                                            color = Color(0xFFFEF08A),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = draft.discountTag,
                                                color = Color(0xFF991B1B),
                                                fontFamily = fontFamily,
                                                fontSize = (10f * scale).sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom CTA Strip + Footer + Optional Watermark
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (draft.ctaBannerText.isNotBlank()) {
                            val ctaTextColor = if (theme.accentColor.luminance() < 0.45f) {
                                Color.White
                            } else {
                                theme.footerBg
                            }
                            Surface(
                                color = theme.accentColor,
                                shape = RoundedCornerShape(50),
                                shadowElevation = 2.dp,
                                modifier = Modifier.testTag("cta_banner_preview")
                            ) {
                                Text(
                                    text = draft.ctaBannerText,
                                    color = ctaTextColor,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = (10.5f * scale).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                        horizontal = (14 * scale).dp,
                                        vertical = (4 * scale).dp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height((5 * scale).dp))
                        }

                        Surface(
                            color = theme.footerBg.copy(alpha = 0.94f),
                            shape = RoundedCornerShape((10 * scale).dp),
                            border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(
                                    horizontal = (10 * scale).dp,
                                    vertical = (8 * scale).dp
                                )
                            ) {
                                Text(
                                    text = draft.ownerOrShopName.ifBlank { "UtsavBhasha Studio" },
                                    color = theme.footerTextColor,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (13f * scale).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                val contactItems = listOfNotNull(
                                    draft.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                                    draft.addressOrTagline.takeIf { it.isNotBlank() }?.let { "📍 $it" }
                                )
                                if (contactItems.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height((2 * scale).dp))
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = contactItems.joinToString("  •  "),
                                            color = theme.accentColor,
                                            fontFamily = fontFamily,
                                            fontSize = (9.5f * scale).sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        if (draft.showWatermark && !isCompactThumbnail) {
                            Spacer(modifier = Modifier.height((4 * scale).dp))
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = language.uiStrings().watermarkText,
                                    color = Color.White,
                                    fontSize = (8.5f * scale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Draggable QR Code Sticker Overlay
                if (draft.qrContent.isNotBlank()) {
                    val accentArgb = theme.accentColor.toArgb()
                    val qrBitmap: Bitmap? = remember(draft.qrContent, draft.qrLabel, accentArgb) {
                        QrCodeGenerator.generateQrStickerBitmap(
                            content = draft.qrContent,
                            label = draft.qrLabel.ifBlank { "Scan Me" },
                            accentColorArgb = accentArgb,
                            sizePx = 220
                        )
                    }
                    if (qrBitmap != null) {
                        val qrWidthDp = (60f * scale * draft.qrScale.coerceIn(0.6f, 1.8f)).dp
                        val qrAspect = qrBitmap.width.toFloat() / qrBitmap.height.toFloat().coerceAtLeast(1f)
                        val qrHeightDp = qrWidthDp / qrAspect
                        val qrDragMod = if (interactiveGesturesEnabled) {
                            Modifier.pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val cur = latestDraft
                                    val dx = pan.x / canvasWidthPx
                                    val dy = pan.y / canvasHeightPx
                                    latestOnQrTransform(
                                        (cur.qrOffsetX + dx).coerceIn(-0.42f, 0.42f),
                                        (cur.qrOffsetY + dy).coerceIn(-0.42f, 0.42f),
                                        (cur.qrScale * zoom).coerceIn(0.6f, 1.8f)
                                    )
                                }
                            }
                        } else {
                            Modifier
                        }

                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QR Code sticker",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset {
                                    IntOffset(
                                        x = (draft.qrOffsetX.coerceIn(-0.42f, 0.42f) * canvasWidthPx).roundToInt(),
                                        y = (draft.qrOffsetY.coerceIn(-0.42f, 0.42f) * canvasHeightPx).roundToInt()
                                    )
                                }
                                .size(width = qrWidthDp, height = qrHeightDp)
                                .then(qrDragMod)
                                .testTag("qr_sticker_preview")
                        )
                    }
                }

                if (draft.offerStamp.isNotBlank()) {
                    val stampBg = if (theme.isLightBackground) {
                        theme.footerBg
                    } else {
                        Color(0xFF111827).copy(alpha = 0.92f)
                    }
                    val stampTextColor = if (theme.isLightBackground) {
                        Color(0xFFFDE68A)
                    } else {
                        theme.accentColor
                    }
                    Surface(
                        color = stampBg,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, theme.accentColor),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = (14 * scale).dp, end = (16 * scale).dp)
                            .testTag("offer_stamp_preview")
                    ) {
                        Text(
                            text = draft.offerStamp,
                            color = stampTextColor,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (9.5f * scale).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                horizontal = (10 * scale).dp,
                                vertical = (4 * scale).dp
                            )
                        )
                    }
                }

                // Live Reel Particles, Sparkle & Confetti Preview Overlay
                if (!isCompactThumbnail && (
                        draft.animationStyle == PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE ||
                            draft.animationStyle == PosterAnimationStyle.FESTIVE_SPARKLE ||
                            draft.animationStyle == PosterAnimationStyle.SLIDE_REVEAL ||
                            draft.animationStyle == PosterAnimationStyle.CONFETTI_CELEBRATION
                        )
                ) {
                    val densityMult = draft.particleDensity.multiplier
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        when (draft.animationStyle) {
                            PosterAnimationStyle.FESTIVE_PARTICLES_SPARKLE -> {
                                val emberPalette = listOf(
                                    theme.accentColor,
                                    Color(0xFFFDE047),
                                    Color(0xFFFFEDD5),
                                    Color(0xFFFB923C)
                                )
                                val emberCount = (24 * densityMult).roundToInt().coerceIn(14, 42)
                                for (i in 0 until emberCount) {
                                    val xPct = ((i * 59 + 17) % 94 + 3) / 100f
                                    val yPct = (((i * 37 + 13) % 96 + 2) / 100f - animProgress * (0.28f + (i % 4) * 0.07f) + 1f) % 1f
                                    val drift = sin((animProgress * 2f * PI + i * 0.8f).toFloat()) * size.minDimension * 0.025f
                                    val cx = xPct * size.width + drift
                                    val cy = yPct * size.height
                                    val pulse = 0.45f + 0.55f * sin((animProgress * 4f * PI + i).toFloat()).coerceIn(0f, 1f)
                                    val r = size.minDimension * (0.0045f + (i % 3) * 0.002f)
                                    val c = emberPalette[i % emberPalette.size]
                                    drawCircle(
                                        color = c.copy(alpha = 0.24f * pulse),
                                        radius = r * 2.8f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = c.copy(alpha = 0.6f + 0.35f * pulse),
                                        radius = r,
                                        center = Offset(cx, cy)
                                    )
                                }

                                val starCount = (16 * densityMult).roundToInt().coerceIn(8, 26)
                                for (i in 0 until starCount) {
                                    val cx = ((i * 83 + 29) % 90 + 5) / 100f * size.width
                                    val cy = ((i * 47 + 19) % 88 + 6) / 100f * size.height
                                    val phase = (animProgress * 2.5f + i * 0.19f) % 1f
                                    val twinkle = sin(phase * PI).toFloat().coerceIn(0f, 1f)
                                    if (twinkle > 0.15f) {
                                        val r = size.minDimension * (0.010f + 0.014f * twinkle)
                                        val starColor = (if (i % 3 == 0) Color.White else theme.accentColor)
                                            .copy(alpha = 0.35f + 0.65f * twinkle)
                                        val strokeW = (r * 0.16f).coerceAtLeast(1.4f)
                                        drawLine(starColor, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = strokeW)
                                        drawLine(starColor, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = strokeW)
                                        val d = r * 0.58f
                                        drawLine(starColor, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = strokeW)
                                        drawLine(starColor, Offset(cx - d, cy + d), Offset(cx + d, cy - d), strokeWidth = strokeW)
                                        drawCircle(starColor, radius = r * 0.24f, center = Offset(cx, cy))
                                    }
                                }
                            }

                            PosterAnimationStyle.CONFETTI_CELEBRATION -> {
                                val palette = listOf(
                                    theme.accentColor,
                                    Color(0xFFF43F5E),
                                    Color(0xFF38BDF8),
                                    Color(0xFF34D399),
                                    Color(0xFFFACC15)
                                )
                                for (i in 0 until 24) {
                                    val xPct = ((i * 67 + 13) % 96 + 2) / 100f
                                    val yPct = (((i * 53 + 7) / 100f) + animProgress) % 1f
                                    val sway = sin((animProgress * 2f * PI + i).toFloat()) * size.minDimension * 0.025f
                                    drawCircle(
                                        color = palette[i % palette.size].copy(alpha = 0.85f),
                                        radius = size.minDimension * 0.011f,
                                        center = Offset(xPct * size.width + sway, yPct * size.height)
                                    )
                                }
                            }

                            else -> {
                                val count = (16 * densityMult).roundToInt().coerceIn(10, 28)
                                for (i in 0 until count) {
                                    val xPct = ((i * 73 + 19) % 94 + 3) / 100f
                                    val yPct = (((i * 41 + 11) / 100f) - animProgress * 0.2f + 1f) % 1f
                                    val phase = (animProgress * 2f + i * 0.25f) % 1f
                                    val twinkle = sin(phase * PI).toFloat().coerceIn(0f, 1f)
                                    drawCircle(
                                        color = theme.accentColor.copy(alpha = 0.25f + 0.65f * twinkle),
                                        radius = size.minDimension * (0.005f + 0.008f * twinkle),
                                        center = Offset(xPct * size.width, yPct * size.height)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
