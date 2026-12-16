package com.example.export

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.example.R
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.ExportImageFormat
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.StudioLanguage
import com.example.model.uiStrings
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object PosterBitmapRenderer {

    fun renderHighResBitmap(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage
    ): Bitmap = renderHighResBitmapForSize(
        context = context,
        draft = draft,
        language = language,
        targetWidth = draft.resolvedWidthPx(),
        targetHeight = draft.resolvedHeightPx()
    )

    fun renderHighResBitmapForSize(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        targetWidth: Int,
        targetHeight: Int
    ): Bitmap {
        val width = targetWidth.coerceAtLeast(320)
        val height = targetHeight.coerceAtLeast(320)
        val minDim = min(width, height).toFloat()
        val scale = (minDim / 1080f).coerceIn(0.55f, 1.5f)
        val isWideBanner = width.toFloat() / height.toFloat() > 1.25f

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val theme = draft.effectiveTheme()

        // 1. Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f,
                width.toFloat(), height.toFloat(),
                theme.gradientStart.toArgb(),
                theme.gradientEnd.toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Backdrop decoration
        when (draft.backdropStyle) {
            PosterBackdropStyle.FESTIVE_BANNER -> {
                val bannerBmp = BitmapFactory.decodeResource(
                    context.resources,
                    R.drawable.img_festive_banner_1795856751934
                )
                if (bannerBmp != null) {
                    val bannerHeight = height * (if (isWideBanner) 0.42f else 0.32f)
                    val srcRect = Rect(0, 0, bannerBmp.width, bannerBmp.height)
                    val dstRect = RectF(0f, 0f, width.toFloat(), bannerHeight)
                    val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 140 }
                    canvas.drawBitmap(bannerBmp, srcRect, dstRect, imgPaint)
                    // Soft fade out to background gradient
                    val fadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, bannerHeight * 0.45f,
                            0f, bannerHeight,
                            0x00000000,
                            theme.gradientStart.toArgb(),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, bannerHeight * 0.45f, width.toFloat(), bannerHeight, fadePaint)
                    bannerBmp.recycle()
                }
            }

            PosterBackdropStyle.MANDALA_FRAME -> {
                drawMandalaDecoration(canvas, width.toFloat(), height.toFloat(), theme.accentColor.toArgb())
            }

            PosterBackdropStyle.MINIMAL_BORDER -> {
                // Handled by crisp inner frame below
            }
        }

        // 3. Outer & inner ornamental frame
        val frameStrokeScale = scale.coerceAtLeast(0.65f)
        val outerInset = 34f * frameStrokeScale
        val innerInset = 48f * frameStrokeScale
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 180
            strokeWidth = 5f * frameStrokeScale
        }
        canvas.drawRoundRect(
            outerInset,
            outerInset,
            width - outerInset,
            height - outerInset,
            36f * frameStrokeScale,
            36f * frameStrokeScale,
            framePaint
        )

        val innerFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 85
            strokeWidth = 2f * frameStrokeScale
        }
        canvas.drawRoundRect(
            innerInset,
            innerInset,
            width - innerInset,
            height - innerInset,
            28f * frameStrokeScale,
            28f * frameStrokeScale,
            innerFramePaint
        )

        // Load exact bundled Indian script Typeface
        val baseTypeface = loadLanguageTypeface(context, language, draft.fontStyle)
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)
        val textScaleMult = draft.textScale.multiplier

        var cursorY = (if (draft.backdropStyle == PosterBackdropStyle.FESTIVE_BANNER) 84f else 80f) * scale
        if (draft.offerStamp.isNotBlank()) {
            drawOfferStampPill(
                canvas = canvas,
                width = width.toFloat(),
                scale = scale,
                stampText = draft.offerStamp,
                typeface = boldTypeface,
                isLightBackground = theme.isLightBackground,
                footerBgArgb = theme.footerBg.toArgb(),
                accentColorArgb = theme.accentColor.toArgb()
            )
            cursorY += 36f * scale
        }

        // 4. Top Badge Pill
        if (draft.badge.isNotBlank()) {
            val accentArgb = theme.accentColor.toArgb()
            val badgeTextColor = if (ColorUtils.calculateLuminance(accentArgb) < 0.45) {
                0xFFFFFFFF.toInt()
            } else {
                theme.footerBg.toArgb()
            }
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = badgeTextColor
                textSize = 31f * scale
                typeface = boldTypeface
            }
            val maxBadgeTextWidth = (width - 140f * scale - 72f * scale).coerceAtLeast(120f)
            val ellipsizedBadge = TextUtils.ellipsize(
                draft.badge,
                badgePaint,
                maxBadgeTextWidth,
                TextUtils.TruncateAt.END
            ).toString()
            val textWidth = badgePaint.measureText(ellipsizedBadge)
            val pillW = min(width - 140f * scale, textWidth + 72f * scale)
            val pillH = 58f * scale
            val pillLeft = (width - pillW) / 2f
            val pillRect = RectF(pillLeft, cursorY, pillLeft + pillW, cursorY + pillH)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
            }
            canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBg)

            val fm = badgePaint.fontMetrics
            val textY = pillRect.centerY() - (fm.ascent + fm.descent) / 2f
            val textX = pillRect.centerX() - textWidth / 2f
            canvas.drawText(ellipsizedBadge, textX, textY, badgePaint)
            cursorY += pillH + (if (isWideBanner) 18f else 30f) * scale
        }

        // 5. Optional User Photo / Shop Logo / Brand Kit Logo Placeholder
        val activeProducts = draft.activeProductItems()
        val hasCatalog = activeProducts.isNotEmpty()
        val activePhotoUri = draft.effectivePhotoUri()
        val hasCutoutBgRemoved = !draft.photoRemovedBgUri.isNullOrBlank()
        val userPhoto = activePhotoUri?.let { loadScaledBitmap(context, it, 480) }
        val hasVisualLogoSlot = userPhoto != null || draft.logoPlaceholderIcon != null
        val isArch = draft.photoShapeMode == PhotoShapeMode.ARCH_TEMPLE
        val isGlow = draft.photoShapeMode == PhotoShapeMode.DIYA_GLOW
        if (userPhoto != null) {
            val basePhoto = when {
                hasCatalog && isWideBanner -> 120f
                hasCatalog -> 148f
                isWideBanner -> 150f
                height > width -> 240f
                else -> 210f
            }
            val photoSize = basePhoto * scale
            val photoHeight = if (isArch) photoSize * 1.14f else photoSize
            val dx = draft.photoOffsetX.coerceIn(-0.42f, 0.42f) * width
            val dy = draft.photoOffsetY.coerceIn(-0.42f, 0.42f) * height
            val zoom = draft.photoZoom.coerceIn(0.55f, 2.25f)
            val zoomedSize = photoSize * zoom
            val zoomedHeight = photoHeight * zoom
            val centerX = (width / 2f + dx).coerceIn(zoomedSize * 0.35f, width - zoomedSize * 0.35f)
            val centerY = (cursorY + photoHeight / 2f + dy).coerceIn(zoomedHeight * 0.35f, height - zoomedHeight * 0.55f)
            val targetRect = RectF(
                centerX - zoomedSize / 2f,
                centerY - zoomedHeight / 2f,
                centerX + zoomedSize / 2f,
                centerY + zoomedHeight / 2f
            )

            // Halo border
            val isGolden = draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                isArch
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    isGlow -> 0xFFFDE047.toInt()
                    isGolden -> 0xFFF59E0B.toInt()
                    else -> theme.accentColor.toArgb()
                }
                style = Paint.Style.STROKE
                strokeWidth = if (isGolden || isGlow) 10f * scale else 6f * scale
            }

            if (isGlow) {
                val auraR = zoomedSize * 0.65f
                val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = android.graphics.RadialGradient(
                        targetRect.centerX(),
                        targetRect.centerY(),
                        auraR,
                        intArrayOf(0x99FDE047.toInt(), 0x44F59E0B, 0x00F59E0B),
                        floatArrayOf(0f, 0.58f, 1f),
                        android.graphics.Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(targetRect.centerX(), targetRect.centerY(), auraR, auraPaint)
            }

            val topRad = zoomedSize * 0.5f
            val botRad = 18f * scale
            val archRadii = floatArrayOf(topRad, topRad, topRad, topRad, botRad, botRad, botRad, botRad)

            if (hasCutoutBgRemoved) {
                if (isArch) {
                    val archPath = Path().apply { addRoundRect(targetRect, archRadii, Path.Direction.CW) }
                    val backing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = theme.footerBg.toArgb()
                        alpha = 95
                    }
                    canvas.drawPath(archPath, backing)
                    canvas.save()
                    canvas.clipPath(archPath)
                    drawBitmapWithMode(canvas, userPhoto, targetRect, PhotoCropMode.FIT_INSIDE)
                    canvas.restore()
                    canvas.drawPath(archPath, haloPaint)
                } else {
                    if (isGolden || isGlow) {
                        val goldBacking = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = 0x33FEF08A.toInt()
                            style = Paint.Style.FILL
                        }
                        canvas.drawOval(targetRect, goldBacking)
                        canvas.drawOval(targetRect, haloPaint)
                    }
                    drawBitmapWithMode(canvas, userPhoto, targetRect, PhotoCropMode.FIT_INSIDE)
                }
                if (draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL) {
                    val crownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 34f * scale
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("👑", targetRect.centerX(), targetRect.top - 6f * scale, crownPaint)
                }
            } else {
                val isCircleOrGolden = draft.photoShapeMode == PhotoShapeMode.CIRCLE ||
                    draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                    draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                    isGlow
                val clipPath = Path().apply {
                    when {
                        isArch -> addRoundRect(targetRect, archRadii, Path.Direction.CW)
                        isCircleOrGolden -> addOval(targetRect, Path.Direction.CW)
                        else -> addRoundRect(targetRect, 28f * scale, 28f * scale, Path.Direction.CW)
                    }
                }

                canvas.save()
                canvas.clipPath(clipPath)
                val backingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFFFFF.toInt()
                    alpha = 230
                }
                canvas.drawRect(targetRect, backingPaint)
                drawBitmapWithMode(canvas, userPhoto, targetRect, draft.photoCropMode)
                canvas.restore()

                when {
                    isArch -> canvas.drawPath(clipPath, haloPaint)
                    isCircleOrGolden -> canvas.drawOval(targetRect, haloPaint)
                    else -> canvas.drawRoundRect(targetRect, 28f * scale, 28f * scale, haloPaint)
                }

                if (draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL) {
                    val crownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        textSize = 34f * scale
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("👑", targetRect.centerX(), targetRect.top - 6f * scale, crownPaint)
                }
            }
            userPhoto.recycle()
            cursorY += photoHeight + (if (isWideBanner || hasCatalog) 12f else 28f) * scale
        } else if (draft.logoPlaceholderIcon != null) {
            val placeholderIcon = draft.logoPlaceholderIcon
            val basePhoto = when {
                hasCatalog && isWideBanner -> 114f
                hasCatalog -> 140f
                isWideBanner -> 144f
                height > width -> 228f
                else -> 196f
            }
            val photoSize = basePhoto * scale
            val photoHeight = if (isArch) photoSize * 1.12f else photoSize
            val left = (width - photoSize) / 2f
            val targetRect = RectF(left, cursorY, left + photoSize, cursorY + photoHeight)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.footerBg.toArgb()
                alpha = 228
            }
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isGlow || isArch) 0xFFF59E0B.toInt() else theme.accentColor.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 6f * scale
            }
            val topRad = photoSize * 0.5f
            val botRad = 18f * scale
            val archRadii = floatArrayOf(topRad, topRad, topRad, topRad, botRad, botRad, botRad, botRad)
            when {
                isArch -> {
                    val archPath = Path().apply { addRoundRect(targetRect, archRadii, Path.Direction.CW) }
                    canvas.drawPath(archPath, bgPaint)
                    canvas.drawPath(archPath, haloPaint)
                }
                draft.photoShapeMode == PhotoShapeMode.CIRCLE ||
                    draft.photoShapeMode == PhotoShapeMode.GOLDEN_ROUND ||
                    draft.photoShapeMode == PhotoShapeMode.GOLDEN_ORNAMENTAL ||
                    isGlow -> {
                    canvas.drawOval(targetRect, bgPaint)
                    canvas.drawOval(targetRect, haloPaint)
                }
                else -> {
                    canvas.drawRoundRect(targetRect, 28f * scale, 28f * scale, bgPaint)
                    canvas.drawRoundRect(targetRect, 28f * scale, 28f * scale, haloPaint)
                }
            }

            val monogram = draft.logoPlaceholderLabel?.takeIf { it.isNotBlank() } ?: "LOGO"
            if (placeholderIcon == BrandLogoPlaceholderIcon.MONOGRAM) {
                val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = theme.accentColor.toArgb()
                    textSize = 54f * scale
                    typeface = boldTypeface
                    textAlign = Paint.Align.CENTER
                }
                val fm = monoPaint.fontMetrics
                canvas.drawText(
                    monogram,
                    targetRect.centerX(),
                    targetRect.centerY() - (fm.ascent + fm.descent) / 2f,
                    monoPaint
                )
            } else {
                val iconPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 60f * scale
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    placeholderIcon.symbol,
                    targetRect.centerX(),
                    targetRect.centerY() + 6f * scale,
                    iconPaint
                )
                val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = theme.footerTextColor.toArgb()
                    textSize = 24f * scale
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    monogram,
                    targetRect.centerX(),
                    targetRect.bottom - 26f * scale,
                    lblPaint
                )
            }
            cursorY += photoHeight + (if (isWideBanner || hasCatalog) 12f else 28f) * scale
        } else {
            cursorY += (if (isWideBanner || hasCatalog) 10f else 26f) * scale
        }

        // Reserve bottom space for CTA ribbon + shop footer + optional watermark
        val footerHeight = (if (isWideBanner) 165f else 200f) * scale
        val footerBottomMargin = 58f * scale
        val ctaExtraReserve = if (draft.ctaBannerText.isNotBlank()) 64f * scale else 0f
        val maxContentBottom = height - footerHeight - footerBottomMargin - ctaExtraReserve - 20f * scale

        // 6. Main Title (with optional personalized customer name ribbon)
        if (draft.recipientCustomerName.isNotBlank()) {
            val recipientText = "✨ प्रिय ${draft.recipientCustomerName} जी ✨"
            val recipientPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                textSize = 34f * scale * textScaleMult
                typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            val textW = recipientPaint.measureText(recipientText)
            val pillRect = RectF(
                (width - textW) / 2f - 24f * scale,
                cursorY,
                (width + textW) / 2f + 24f * scale,
                cursorY + 46f * scale
            )
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                alpha = 50
            }
            val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 2.5f * scale
            }
            canvas.drawRoundRect(pillRect, 23f * scale, 23f * scale, pillBg)
            canvas.drawRoundRect(pillRect, 23f * scale, 23f * scale, pillStroke)
            canvas.drawText(recipientText, width / 2f, cursorY + 34f * scale, recipientPaint)
            cursorY += 56f * scale
        }

        val baseTitleSize = when {
            hasCatalog && isWideBanner -> 40f
            hasCatalog -> 46f
            isWideBanner && hasVisualLogoSlot -> 50f
            isWideBanner -> 58f
            !hasVisualLogoSlot -> 66f
            else -> 56f
        }
        val shadowColor = if (theme.isLightBackground) 0x55FFFFFF else 0x77000000
        val titleSize = baseTitleSize * scale * textScaleMult
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor.toArgb()
            textSize = titleSize
            typeface = boldTypeface
            setShadowLayer(8f * scale, 0f, 3f * scale, shadowColor)
        }
        val contentSideMargin = (78f * scale).toInt()
        val contentWidth = max(200, width - contentSideMargin * 2)
        val titleLayout = StaticLayout.Builder
            .obtain(draft.title, 0, draft.title.length, titlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(5f * scale, 1.05f)
            .setMaxLines(if (hasCatalog || isWideBanner) 2 else 3)
            .build()

        canvas.save()
        canvas.translate(contentSideMargin.toFloat(), cursorY)
        titleLayout.draw(canvas)
        canvas.restore()
        cursorY += titleLayout.height + (if (isWideBanner || hasCatalog) 10f else 22f) * scale

        // Decorative divider line
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor.toArgb()
            strokeWidth = 3f * scale
            alpha = 180
        }
        canvas.drawLine(width * 0.34f, cursorY, width * 0.66f, cursorY, divPaint)
        cursorY += (if (isWideBanner || hasCatalog) 10f else 24f) * scale

        // 7. Subtitle / Message
        val availableMsgHeight = max(90f, maxContentBottom - cursorY)
        val messagePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.bodyColor.toArgb()
            textSize = (when {
                hasCatalog -> 28f
                availableMsgHeight > 220f * scale && !isWideBanner -> 38f
                else -> 33f
            }) * scale * textScaleMult
            typeface = baseTypeface
            setShadowLayer(6f * scale, 0f, 2f * scale, shadowColor)
        }
        val msgLayout = StaticLayout.Builder
            .obtain(draft.message, 0, draft.message.length, messagePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f * scale, 1.08f)
            .setMaxLines(when {
                hasCatalog && (isWideBanner || activeProducts.size > 2) -> 1
                hasCatalog || isWideBanner -> 2
                else -> 5
            })
            .build()

        canvas.save()
        canvas.translate(contentSideMargin.toFloat(), cursorY)
        msgLayout.draw(canvas)
        canvas.restore()
        cursorY += msgLayout.height + (if (hasCatalog) 16f else 12f) * scale

        // 7a. Multi-Product Rate Card Grid OR Single Retail Price Offer Badge
        if (hasCatalog) {
            drawProductRateCardGrid(
                context = context,
                canvas = canvas,
                items = activeProducts,
                startY = cursorY,
                maxBottomY = maxContentBottom,
                width = width.toFloat(),
                scale = scale,
                isWideBanner = isWideBanner,
                boldTypeface = boldTypeface,
                baseTypeface = baseTypeface,
                cardBgArgb = theme.footerBg.toArgb(),
                cardBorderArgb = theme.accentColor.toArgb(),
                textColorArgb = theme.footerTextColor.toArgb()
            )
        } else if (draft.hasPriceOffer()) {
            val priceTagText = draft.formattedPriceTag()
            if (priceTagText.isNotBlank()) {
                val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFEF08A.toInt()
                    textSize = 36f * scale
                    typeface = boldTypeface
                    textAlign = Paint.Align.CENTER
                }
                val badgeW = badgePaint.measureText(priceTagText)
                val badgeRect = RectF(
                    (width - badgeW) / 2f - 28f * scale,
                    cursorY,
                    (width + badgeW) / 2f + 28f * scale,
                    cursorY + 54f * scale
                )
                val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFDC2626.toInt()
                }
                val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFDE047.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * scale
                }
                canvas.drawRoundRect(badgeRect, 14f * scale, 14f * scale, badgeBg)
                canvas.drawRoundRect(badgeRect, 14f * scale, 14f * scale, badgeBorder)
                canvas.drawText(priceTagText, width / 2f, cursorY + 39f * scale, badgePaint)
                cursorY += 66f * scale
            }
        }

        // 7b. Optional CTA Ribbon right above Footer
        val footerTopY = height - footerBottomMargin - footerHeight
        if (draft.ctaBannerText.isNotBlank()) {
            drawCtaBannerPill(
                canvas = canvas,
                width = width.toFloat(),
                scale = scale,
                footerTopY = footerTopY,
                ctaText = draft.ctaBannerText,
                typeface = boldTypeface,
                accentColorArgb = theme.accentColor.toArgb(),
                footerBgArgb = theme.footerBg.toArgb()
            )
        }

        // 8. Shop / Owner Footer Card
        val footerRect = RectF(
            64f * scale,
            footerTopY,
            width - 64f * scale,
            height - footerBottomMargin
        )
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.footerBg.toArgb()
            alpha = 238
        }
        canvas.drawRoundRect(footerRect, 26f * scale, 26f * scale, footerPaint)

        val footerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 150
            strokeWidth = 2.5f * scale
        }
        canvas.drawRoundRect(footerRect, 26f * scale, 26f * scale, footerBorder)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.footerTextColor.toArgb()
            textSize = 36f * scale
            typeface = boldTypeface
        }
        val footerTextWidth = max(120, (footerRect.width() - 60f * scale).toInt())
        val nameText = draft.ownerOrShopName.ifBlank { "UtsavBhasha Studio" }
        val contactLine = listOfNotNull(
            draft.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
            draft.addressOrTagline.takeIf { it.isNotBlank() }?.let { "📍 $it" }
        ).joinToString("   •   ")

        val nameLayout = StaticLayout.Builder
            .obtain(nameText, 0, nameText.length, namePaint, footerTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(1)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        val nameTopY = if (contactLine.isBlank()) {
            footerRect.centerY() - nameLayout.height / 2f
        } else {
            footerRect.top + 22f * scale
        }
        canvas.save()
        canvas.translate(footerRect.left + 30f * scale, nameTopY)
        nameLayout.draw(canvas)
        canvas.restore()

        if (contactLine.isNotBlank()) {
            val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                textSize = 27f * scale
                typeface = baseTypeface
            }
            val contactLayout = StaticLayout.Builder
                .obtain(contactLine, 0, contactLine.length, contactPaint, footerTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(4f * scale, 1.05f)
                .setMaxLines(2)
                .build()
            canvas.save()
            canvas.translate(footerRect.left + 30f * scale, footerRect.top + 78f * scale)
            contactLayout.draw(canvas)
            canvas.restore()
        }

        // 8b. Optional Draggable QR Code Sticker
        if (draft.qrContent.isNotBlank()) {
            val qrBaseSize = 188f * scale * draft.qrScale.coerceIn(0.6f, 1.8f)
            val qrBitmap = QrCodeGenerator.generateQrStickerBitmap(
                content = draft.qrContent,
                label = draft.qrLabel.ifBlank { "Scan Me" },
                accentColorArgb = theme.accentColor.toArgb(),
                sizePx = qrBaseSize.toInt().coerceIn(120, 420)
            )
            if (qrBitmap != null) {
                val drawW = qrBaseSize
                val drawH = qrBaseSize * (qrBitmap.height.toFloat() / qrBitmap.width.toFloat().coerceAtLeast(1f))
                val qCenterX = (width / 2f + draft.qrOffsetX.coerceIn(-0.42f, 0.42f) * width)
                    .coerceIn(outerInset + drawW / 2f, width - outerInset - drawW / 2f)
                val qCenterY = (height / 2f + draft.qrOffsetY.coerceIn(-0.42f, 0.42f) * height)
                    .coerceIn(outerInset + drawH / 2f, height - outerInset - drawH / 2f)
                val qrRect = RectF(
                    qCenterX - drawW / 2f,
                    qCenterY - drawH / 2f,
                    qCenterX + drawW / 2f,
                    qCenterY + drawH / 2f
                )
                canvas.drawBitmap(
                    qrBitmap,
                    Rect(0, 0, qrBitmap.width, qrBitmap.height),
                    qrRect,
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                )
                qrBitmap.recycle()
            }
        }

        // 9. Toggleable Watermark
        if (draft.showWatermark) {
            val wmText = language.uiStrings().watermarkText
            val wmPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 22f * scale
                typeface = Typeface.DEFAULT_BOLD
            }
            val wmWidth = wmPaint.measureText(wmText) + 34f * scale
            val wmRect = RectF(
                width - 68f * scale - wmWidth,
                height - 48f * scale,
                width - 68f * scale,
                height - 14f * scale
            )
            val wmBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAA000000.toInt()
            }
            canvas.drawRoundRect(wmRect, 14f * scale, 14f * scale, wmBg)
            val fm = wmPaint.fontMetrics
            canvas.drawText(
                wmText,
                wmRect.left + 17f * scale,
                wmRect.centerY() - (fm.ascent + fm.descent) / 2f,
                wmPaint
            )
        }

        return bitmap
    }

    private fun drawOfferStampPill(
        canvas: Canvas,
        width: Float,
        scale: Float,
        stampText: String,
        typeface: Typeface,
        isLightBackground: Boolean,
        footerBgArgb: Int,
        accentColorArgb: Int
    ) {
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLightBackground) 0xFFFDE68A.toInt() else accentColorArgb
            textSize = 27f * scale
            this.typeface = typeface
        }
        val maxStampWidth = width * 0.44f
        val ellipsized = TextUtils.ellipsize(
            stampText,
            textPaint,
            maxStampWidth,
            TextUtils.TruncateAt.END
        ).toString()
        val textW = textPaint.measureText(ellipsized)
        val pillH = 52f * scale
        val pillW = textW + 46f * scale
        val right = width - 58f * scale
        val top = 54f * scale
        val rect = RectF(right - pillW, top, right, top + pillH)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLightBackground) footerBgArgb else 0xEB111827.toInt()
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColorArgb
            strokeWidth = 3f * scale
        }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, borderPaint)

        val fm = textPaint.fontMetrics
        canvas.drawText(
            ellipsized,
            rect.centerX() - textW / 2f,
            rect.centerY() - (fm.ascent + fm.descent) / 2f,
            textPaint
        )
    }

    private fun drawCtaBannerPill(
        canvas: Canvas,
        width: Float,
        scale: Float,
        footerTopY: Float,
        ctaText: String,
        typeface: Typeface,
        accentColorArgb: Int,
        footerBgArgb: Int
    ) {
        val textColor = if (ColorUtils.calculateLuminance(accentColorArgb) < 0.45) {
            0xFFFFFFFF.toInt()
        } else {
            footerBgArgb
        }
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 28f * scale
            this.typeface = typeface
        }
        val maxWidth = width - 180f * scale
        val ellipsized = TextUtils.ellipsize(
            ctaText,
            textPaint,
            maxWidth,
            TextUtils.TruncateAt.END
        ).toString()
        val textW = textPaint.measureText(ellipsized)
        val pillW = min(width - 130f * scale, textW + 64f * scale)
        val pillH = 52f * scale
        val left = (width - pillW) / 2f
        val bottom = footerTopY - 14f * scale
        val rect = RectF(left, bottom - pillH, left + pillW, bottom)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorArgb
        }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)
        val fm = textPaint.fontMetrics
        canvas.drawText(
            ellipsized,
            rect.centerX() - textW / 2f,
            rect.centerY() - (fm.ascent + fm.descent) / 2f,
            textPaint
        )
    }

    private fun drawProductRateCardGrid(
        context: Context,
        canvas: Canvas,
        items: List<com.example.model.ProductOfferItem>,
        startY: Float,
        maxBottomY: Float,
        width: Float,
        scale: Float,
        isWideBanner: Boolean,
        boldTypeface: Typeface,
        baseTypeface: Typeface,
        cardBgArgb: Int,
        cardBorderArgb: Int,
        textColorArgb: Int
    ) {
        if (items.isEmpty()) return
        val rows = if (isWideBanner && items.size <= 4) listOf(items) else items.chunked(2)
        val rowCount = rows.size
        val sidePad = 68f * scale
        val gap = 14f * scale
        val availH = (maxBottomY - startY).coerceAtLeast(80f * scale)
        val rowHeight = min(132f * scale, ((availH - gap * (rowCount - 1)) / rowCount).coerceAtLeast(70f * scale))

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBgArgb
            alpha = 228
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = cardBorderArgb
            alpha = 190
            strokeWidth = 2.5f * scale
        }

        rows.forEachIndexed { rIdx, rowItems ->
            val cols = if (isWideBanner) rowItems.size else min(2, rowItems.size.coerceAtLeast(1))
            val totalRowW = width - sidePad * 2f
            val cardW = (totalRowW - gap * (cols - 1)) / cols
            val cardTop = startY + rIdx * (rowHeight + gap)
            val cardBottom = cardTop + rowHeight

            rowItems.forEachIndexed { cIdx, item ->
                val cardLeft = sidePad + cIdx * (cardW + gap)
                val rect = RectF(cardLeft, cardTop, cardLeft + cardW, cardBottom)
                canvas.drawRoundRect(rect, 18f * scale, 18f * scale, cardBgPaint)
                canvas.drawRoundRect(rect, 18f * scale, 18f * scale, cardBorderPaint)

                var textLeft = rect.left + 14f * scale
                val thumbBmp = item.imageUri?.takeIf { it.isNotBlank() }?.let { loadScaledBitmap(context, it, 160) }
                if (thumbBmp != null) {
                    val thumbSize = (rowHeight - 20f * scale).coerceIn(42f * scale, 86f * scale)
                    val thumbRect = RectF(
                        rect.left + 12f * scale,
                        rect.centerY() - thumbSize / 2f,
                        rect.left + 12f * scale + thumbSize,
                        rect.centerY() + thumbSize / 2f
                    )
                    val clip = Path().apply { addRoundRect(thumbRect, 12f * scale, 12f * scale, Path.Direction.CW) }
                    canvas.save()
                    canvas.clipPath(clip)
                    drawBitmapWithMode(canvas, thumbBmp, thumbRect, PhotoCropMode.CENTER_CROP)
                    canvas.restore()
                    thumbBmp.recycle()
                    textLeft = thumbRect.right + 12f * scale
                }

                val textAvailW = (rect.right - 12f * scale - textLeft).coerceAtLeast(60f)
                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textColorArgb
                    textSize = (if (rowHeight < 92f * scale) 24f else 28f) * scale
                    typeface = boldTypeface
                }
                val titleText = TextUtils.ellipsize(
                    item.name.ifBlank { "Offer Item" },
                    titlePaint,
                    textAvailW,
                    TextUtils.TruncateAt.END
                ).toString()
                val titleY = rect.top + rowHeight * 0.42f
                canvas.drawText(titleText, textLeft, titleY, titlePaint)

                var priceX = textLeft
                val priceY = rect.top + rowHeight * 0.78f
                if (item.originalPrice.isNotBlank()) {
                    val strikePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textColorArgb
                        alpha = 165
                        textSize = (if (rowHeight < 92f * scale) 21f else 24f) * scale
                        typeface = baseTypeface
                        flags = flags or Paint.STRIKE_THRU_TEXT_FLAG
                    }
                    canvas.drawText(item.originalPrice, priceX, priceY, strikePaint)
                    priceX += strikePaint.measureText(item.originalPrice) + 10f * scale
                }
                if (item.offerPrice.isNotBlank()) {
                    val offerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0xFFFEF08A.toInt()
                        textSize = (if (rowHeight < 92f * scale) 26f else 31f) * scale
                        typeface = boldTypeface
                    }
                    canvas.drawText(item.offerPrice, priceX, priceY, offerPaint)
                }
            }
        }
    }

    private fun drawMandalaDecoration(canvas: Canvas, width: Float, height: Float, accentColor: Int) {
        val cx = width / 2f
        val cy = height * 0.42f
        val baseR = min(width, height) * 0.17f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColor
            alpha = 42
            strokeWidth = max(2.5f, baseR * 0.015f)
        }
        listOf(1f, 1.45f, 1.9f, 2.38f).forEach { mult ->
            canvas.drawCircle(cx, cy, baseR * mult, ringPaint)
        }
        // Petals around center matching PosterPreviewCanvas proportions
        val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColor
            alpha = 34
            strokeWidth = max(2f, baseR * 0.012f)
        }
        val count = 16
        for (i in 0 until count) {
            val angle = (2.0 * Math.PI * i) / count
            val px = cx + (baseR * 1.45f * cos(angle)).toFloat()
            val py = cy + (baseR * 1.45f * sin(angle)).toFloat()
            canvas.drawCircle(px, py, baseR * 0.32f, petalPaint)
        }
    }

    private fun drawBitmapWithMode(
        canvas: Canvas,
        bitmap: Bitmap,
        target: RectF,
        cropMode: PhotoCropMode
    ) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        val tw = target.width()
        val th = target.height()

        if (cropMode == PhotoCropMode.FIT_INSIDE) {
            val scale = min(tw / bw, th / bh)
            val dw = bw * scale
            val dh = bh * scale
            val left = target.left + (tw - dw) / 2f
            val top = target.top + (th - dh) / 2f
            canvas.drawBitmap(
                bitmap,
                Rect(0, 0, bitmap.width, bitmap.height),
                RectF(left, top, left + dw, top + dh),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
        } else {
            val scale = max(tw / bw, th / bh)
            val sw = tw / scale
            val sh = th / scale
            val srcLeft = ((bw - sw) / 2f).toInt().coerceAtLeast(0)
            val srcTop = ((bh - sh) / 2f).toInt().coerceAtLeast(0)
            val srcRight = (srcLeft + sw).toInt().coerceAtMost(bitmap.width)
            val srcBottom = (srcTop + sh).toInt().coerceAtMost(bitmap.height)
            canvas.drawBitmap(
                bitmap,
                Rect(srcLeft, srcTop, srcRight, srcBottom),
                target,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
        }
    }

    private fun loadLanguageTypeface(
        context: Context,
        language: StudioLanguage,
        fontStyle: PosterFontStyle
    ): Typeface {
        val fontRes = if (language == StudioLanguage.ENGLISH && fontStyle == PosterFontStyle.CLASSIC) {
            R.font.playfair_display
        } else {
            language.fontRes
        }
        return ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT
    }

    private fun loadScaledBitmap(context: Context, uriString: String, maxDim: Int): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDim * 2 || options.outHeight / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun savePngToGallery(context: Context, bitmap: Bitmap, filenamePrefix: String): Result<String> =
        saveImageToGallery(context, bitmap, filenamePrefix, ExportImageFormat.PNG)

    fun saveImageToGallery(
        context: Context,
        bitmap: Bitmap,
        filenamePrefix: String,
        format: ExportImageFormat
    ): Result<String> {
        return runCatching {
            val fileName = "${filenamePrefix}_${System.currentTimeMillis()}.${format.extension}"
            val compressFormat = if (format == ExportImageFormat.JPG) {
                Bitmap.CompressFormat.JPEG
            } else {
                Bitmap.CompressFormat.PNG
            }
            val quality = if (format == ExportImageFormat.JPG) 95 else 100

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/UtsavBhasha Studio"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(compressFormat, quality, out)
                } ?: error("Could not open MediaStore output stream")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Pictures/UtsavBhasha Studio/$fileName"
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "UtsavBhasha Studio"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(compressFormat, quality, out)
                }
                file.absolutePath
            }
        }
    }

    enum class ShareTarget(val displayName: String) {
        SYSTEM_CHOOSER("Share"),
        WHATSAPP("WhatsApp"),
        INSTAGRAM("Instagram")
    }

    data class ShareOutcome(
        val launchedTarget: ShareTarget,
        val statusMessage: String? = null
    )

    fun buildShareCaption(
        draft: PosterDraft,
        aiWhatsappCaption: String? = null
    ): String {
        if (!aiWhatsappCaption.isNullOrBlank()) {
            return buildString {
                if (draft.offerStamp.isNotBlank() && !aiWhatsappCaption.contains(draft.offerStamp)) {
                    appendLine("🏷️ ${draft.offerStamp}")
                }
                append(aiWhatsappCaption.trim())
                if (draft.phone.isNotBlank() && !aiWhatsappCaption.contains(draft.phone)) {
                    appendLine()
                    append("📞 ${draft.phone}")
                }
                if (draft.ctaBannerText.isNotBlank() && !aiWhatsappCaption.contains(draft.ctaBannerText)) {
                    appendLine()
                    append("👉 ${draft.ctaBannerText}")
                }
            }
        }
        return buildString {
            if (draft.offerStamp.isNotBlank()) {
                appendLine("🏷️ *${draft.offerStamp}*")
            }
            if (draft.title.isNotBlank()) {
                appendLine("*${draft.title}*")
            }
            if (draft.message.isNotBlank()) {
                appendLine(draft.message)
            }
            if (draft.ctaBannerText.isNotBlank()) {
                appendLine("👉 *${draft.ctaBannerText}*")
            }
            if (draft.ownerOrShopName.isNotBlank()) {
                appendLine()
                append(draft.ownerOrShopName)
            }
            if (draft.phone.isNotBlank()) {
                append(" | ${draft.phone}")
            }
            if (draft.addressOrTagline.isNotBlank()) {
                appendLine()
                append("📍 ${draft.addressOrTagline}")
            }
        }.trim()
    }

    fun writePosterToShareCache(context: Context, bitmap: Bitmap): Uri {
        val cacheDir = File(context.cacheDir, "shared_posters").apply { mkdirs() }
        pruneOldSharedFiles(cacheDir, keepLatest = 4)
        val outFile = File(cacheDir, "utsav_poster_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    fun sharePoster(
        context: Context,
        bitmap: Bitmap,
        caption: String,
        title: String,
        target: ShareTarget
    ): Result<ShareOutcome> {
        return runCatching {
            val uri = writePosterToShareCache(context, bitmap)
            val safeTitle = title.ifBlank { "UtsavBhasha Studio Poster" }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                putExtra(Intent.EXTRA_SUBJECT, safeTitle)
                clipData = ClipData.newUri(context.contentResolver, safeTitle, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val pm = context.packageManager
            when (target) {
                ShareTarget.WHATSAPP -> {
                    val pkg = resolveFirstAvailablePackage(
                        pm = pm,
                        baseIntent = sendIntent,
                        candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b")
                    )
                    if (pkg != null) {
                        val targeted = Intent(sendIntent).apply {
                            setPackage(pkg)
                            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(targeted)
                        ShareOutcome(ShareTarget.WHATSAPP, null)
                    } else {
                        launchSystemChooser(context, sendIntent, safeTitle)
                        ShareOutcome(
                            launchedTarget = ShareTarget.SYSTEM_CHOOSER,
                            statusMessage = "WhatsApp not installed — opened Share Sheet."
                        )
                    }
                }

                ShareTarget.INSTAGRAM -> {
                    val pkg = resolveFirstAvailablePackage(
                        pm = pm,
                        baseIntent = sendIntent,
                        candidatePackages = listOf("com.instagram.android")
                    )
                    if (pkg != null) {
                        copyCaptionToClipboard(context, caption)
                        val targeted = Intent(sendIntent).apply {
                            setPackage(pkg)
                            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(targeted)
                        ShareOutcome(
                            launchedTarget = ShareTarget.INSTAGRAM,
                            statusMessage = "Opening Instagram (caption copied for easy paste)."
                        )
                    } else {
                        launchSystemChooser(context, sendIntent, safeTitle)
                        ShareOutcome(
                            launchedTarget = ShareTarget.SYSTEM_CHOOSER,
                            statusMessage = "Instagram not installed — opened Share Sheet."
                        )
                    }
                }

                ShareTarget.SYSTEM_CHOOSER -> {
                    launchSystemChooser(context, sendIntent, safeTitle)
                    ShareOutcome(ShareTarget.SYSTEM_CHOOSER, null)
                }
            }
        }
    }

    fun sharePosterToWhatsAppOrChooser(
        context: Context,
        bitmap: Bitmap,
        caption: String
    ): Result<Unit> = sharePoster(
        context = context,
        bitmap = bitmap,
        caption = caption,
        title = "UtsavBhasha Studio Poster",
        target = ShareTarget.WHATSAPP
    ).map { }

    private fun launchSystemChooser(context: Context, sendIntent: Intent, chooserTitle: String) {
        val chooser = Intent.createChooser(sendIntent, "Share Poster").apply {
            putExtra(Intent.EXTRA_TITLE, chooserTitle)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(chooser)
    }

    private fun resolveFirstAvailablePackage(
        pm: PackageManager,
        baseIntent: Intent,
        candidatePackages: List<String>
    ): String? {
        return candidatePackages.firstOrNull { pkg ->
            val probe = Intent(baseIntent).setPackage(pkg)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.resolveActivity(probe, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.resolveActivity(probe, 0)
            }
            resolved != null
        }
    }

    fun copyCaptionToClipboard(context: Context, caption: String) {
        if (caption.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("UtsavBhasha Caption", caption))
    }

    private fun pruneOldSharedFiles(cacheDir: File, keepLatest: Int) {
        val files = cacheDir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        if (files.size > keepLatest) {
            files.drop(keepLatest).forEach { runCatching { it.delete() } }
        }
    }
}
