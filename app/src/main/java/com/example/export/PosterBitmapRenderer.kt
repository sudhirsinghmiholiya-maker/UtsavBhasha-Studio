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
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.PhotoCropMode
import com.example.model.PhotoShapeMode
import com.example.model.PosterBackdropStyle
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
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
    ): Bitmap {
        val width = draft.aspectRatio.widthPx
        val height = draft.aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val theme = PosterThemes.findById(draft.themeId)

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
                    val bannerHeight = height * 0.30f
                    val srcRect = Rect(0, 0, bannerBmp.width, bannerBmp.height)
                    val dstRect = RectF(0f, 0f, width.toFloat(), bannerHeight)
                    val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 155 }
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
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 180
            strokeWidth = 5f
        }
        canvas.drawRoundRect(34f, 34f, width - 34f, height - 34f, 36f, 36f, framePaint)

        val innerFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 85
            strokeWidth = 2f
        }
        canvas.drawRoundRect(48f, 48f, width - 48f, height - 48f, 28f, 28f, innerFramePaint)

        // Load exact bundled Indian script Typeface
        val baseTypeface = loadLanguageTypeface(context, language, draft.fontStyle)
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        var cursorY = if (draft.backdropStyle == PosterBackdropStyle.FESTIVE_BANNER) 92f else 88f

        // 4. Top Badge Pill
        if (draft.badge.isNotBlank()) {
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.footerBg.toArgb()
                textSize = 32f
                typeface = boldTypeface
            }
            val textWidth = badgePaint.measureText(draft.badge)
            val pillW = min(width - 160f, textWidth + 76f)
            val pillH = 62f
            val pillLeft = (width - pillW) / 2f
            val pillRect = RectF(pillLeft, cursorY, pillLeft + pillW, cursorY + pillH)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
            }
            canvas.drawRoundRect(pillRect, 31f, 31f, pillBg)

            val fm = badgePaint.fontMetrics
            val textY = pillRect.centerY() - (fm.ascent + fm.descent) / 2f
            val textX = pillRect.centerX() - min(textWidth, pillW - 40f) / 2f
            canvas.drawText(draft.badge, textX, textY, badgePaint)
            cursorY += pillH + 34f
        }

        // 5. Optional User Photo / Shop Logo
        val userPhoto = draft.photoUri?.let { loadScaledBitmap(context, it, 420) }
        if (userPhoto != null) {
            val photoSize = if (draft.aspectRatio.heightPx > draft.aspectRatio.widthPx) 240f else 210f
            val left = (width - photoSize) / 2f
            val targetRect = RectF(left, cursorY, left + photoSize, cursorY + photoSize)

            // Halo border
            val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }

            val clipPath = Path().apply {
                if (draft.photoShapeMode == PhotoShapeMode.CIRCLE) {
                    addOval(targetRect, Path.Direction.CW)
                } else {
                    addRoundRect(targetRect, 28f, 28f, Path.Direction.CW)
                }
            }

            canvas.save()
            canvas.clipPath(clipPath)
            // Fill light backing if Fit mode has transparent/letterbox edges
            val backingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                alpha = 230
            }
            canvas.drawRect(targetRect, backingPaint)
            drawBitmapWithMode(canvas, userPhoto, targetRect, draft.photoCropMode)
            canvas.restore()

            if (draft.photoShapeMode == PhotoShapeMode.CIRCLE) {
                canvas.drawOval(targetRect, haloPaint)
            } else {
                canvas.drawRoundRect(targetRect, 28f, 28f, haloPaint)
            }
            userPhoto.recycle()
            cursorY += photoSize + 32f
        } else {
            cursorY += 28f
        }

        // Reserve bottom space for shop footer + optional watermark
        val footerHeight = 205f
        val footerBottomMargin = 62f
        val maxContentBottom = height - footerHeight - footerBottomMargin - 24f

        // 6. Main Title
        val titleSize = if (userPhoto == null) 66f else 56f
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor.toArgb()
            textSize = titleSize
            typeface = boldTypeface
            if (!theme.isLightBackground) {
                setShadowLayer(8f, 0f, 3f, 0x55000000)
            }
        }
        val contentWidth = (width - 156)
        val titleLayout = StaticLayout.Builder
            .obtain(draft.title, 0, draft.title.length, titlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.05f)
            .setMaxLines(3)
            .build()

        canvas.save()
        canvas.translate(78f, cursorY)
        titleLayout.draw(canvas)
        canvas.restore()
        cursorY += titleLayout.height + 24f

        // Decorative divider line
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor.toArgb()
            strokeWidth = 3f
            alpha = 180
        }
        canvas.drawLine(width * 0.34f, cursorY, width * 0.66f, cursorY, divPaint)
        cursorY += 26f

        // 7. Subtitle / Message
        val availableMsgHeight = max(120f, maxContentBottom - cursorY)
        val messagePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.bodyColor.toArgb()
            textSize = if (availableMsgHeight > 220f) 38f else 33f
            typeface = baseTypeface
        }
        val msgLayout = StaticLayout.Builder
            .obtain(draft.message, 0, draft.message.length, messagePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f, 1.12f)
            .setMaxLines(5)
            .build()

        canvas.save()
        canvas.translate(78f, cursorY)
        msgLayout.draw(canvas)
        canvas.restore()

        // 8. Shop / Owner Footer Card
        val footerRect = RectF(
            64f,
            height - footerBottomMargin - footerHeight,
            width - 64f,
            height - footerBottomMargin
        )
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.footerBg.toArgb()
            alpha = 238
        }
        canvas.drawRoundRect(footerRect, 26f, 26f, footerPaint)

        val footerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor.toArgb()
            alpha = 150
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(footerRect, 26f, 26f, footerBorder)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.footerTextColor.toArgb()
            textSize = 36f
            typeface = boldTypeface
        }
        val nameLayout = StaticLayout.Builder
            .obtain(draft.ownerOrShopName.ifBlank { "UtsavBhasha Studio" }, 0, draft.ownerOrShopName.ifBlank { "UtsavBhasha Studio" }.length, namePaint, (footerRect.width() - 60f).toInt())
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(1)
            .build()
        canvas.save()
        canvas.translate(footerRect.left + 30f, footerRect.top + 26f)
        nameLayout.draw(canvas)
        canvas.restore()

        val contactLine = listOfNotNull(
            draft.phone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
            draft.addressOrTagline.takeIf { it.isNotBlank() }?.let { "📍 $it" }
        ).joinToString("   •   ")

        if (contactLine.isNotBlank()) {
            val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor.toArgb()
                textSize = 27f
                typeface = baseTypeface
            }
            val contactLayout = StaticLayout.Builder
                .obtain(contactLine, 0, contactLine.length, contactPaint, (footerRect.width() - 60f).toInt())
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(4f, 1.05f)
                .setMaxLines(2)
                .build()
            canvas.save()
            canvas.translate(footerRect.left + 30f, footerRect.top + 88f)
            contactLayout.draw(canvas)
            canvas.restore()
        }

        // 9. Toggleable Watermark
        if (draft.showWatermark) {
            val wmText = language.uiStrings().watermarkText
            val wmPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
            }
            val wmWidth = wmPaint.measureText(wmText) + 34f
            val wmRect = RectF(width - 68f - wmWidth, height - 50f, width - 68f, height - 16f)
            val wmBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAA000000.toInt()
            }
            canvas.drawRoundRect(wmRect, 14f, 14f, wmBg)
            val fm = wmPaint.fontMetrics
            canvas.drawText(
                wmText,
                wmRect.left + 17f,
                wmRect.centerY() - (fm.ascent + fm.descent) / 2f,
                wmPaint
            )
        }

        return bitmap
    }

    private fun drawMandalaDecoration(canvas: Canvas, width: Float, height: Float, accentColor: Int) {
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColor
            alpha = 42
            strokeWidth = 3f
        }
        val cx = width / 2f
        val cy = height * 0.42f
        listOf(180f, 260f, 340f, 430f).forEach { r ->
            canvas.drawCircle(cx, cy, r, ringPaint)
        }
        // Petals around center
        val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accentColor
            alpha = 34
            strokeWidth = 2.5f
        }
        val count = 16
        for (i in 0 until count) {
            val angle = (2.0 * Math.PI * i) / count
            val px = cx + (260f * cos(angle)).toFloat()
            val py = cy + (260f * sin(angle)).toFloat()
            canvas.drawCircle(px, py, 56f, petalPaint)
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

    fun savePngToGallery(context: Context, bitmap: Bitmap, filenamePrefix: String): Result<String> {
        return runCatching {
            val fileName = "${filenamePrefix}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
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
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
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
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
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
                append(aiWhatsappCaption.trim())
                if (draft.phone.isNotBlank() && !aiWhatsappCaption.contains(draft.phone)) {
                    appendLine()
                    append("📞 ${draft.phone}")
                }
            }
        }
        return buildString {
            if (draft.title.isNotBlank()) {
                appendLine("*${draft.title}*")
            }
            if (draft.message.isNotBlank()) {
                appendLine(draft.message)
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

    private fun copyCaptionToClipboard(context: Context, caption: String) {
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
