package com.example.print

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.export.PosterBitmapRenderer
import com.example.export.QrCodeGenerator
import com.example.model.BackSideCardDraft
import com.example.model.LayerKind
import com.example.model.PosterDraft
import com.example.model.PrintJobSpec
import com.example.model.StudioCanvasLayer
import com.example.model.StudioLanguage
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Real Android print-shop engine:
 * 1. Generates press-ready PDF (with optional Bleed, Crop Marks, Registration Marks, Job Slug & Front/Back 2nd page).
 * 2. Sends directly to Wi-Fi, USB, Bluetooth, HP/Canon/Epson/Mopria printers via Android PrintManager.
 * 3. Shares RIP-ready PDF/specs straight to Flex Operators (Maintop / Photoprint / FlexiSIGN on PC via WhatsApp/Drive/Share).
 */
object ProPrintEngine {

    fun renderCompositeBitmap(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        aiBackgroundUri: String?,
        layers: List<StudioCanvasLayer>,
        sideIsBack: Boolean = false,
        backDraft: BackSideCardDraft = BackSideCardDraft()
    ): Bitmap {
        val baseW = draft.resolvedWidthPx().coerceIn(512, 2160)
        val baseH = draft.resolvedHeightPx().coerceIn(512, 2160)

        val bitmap = if (sideIsBack) {
            renderBackSideBitmap(draft, backDraft, baseW, baseH)
        } else {
            PosterBitmapRenderer.renderHighResBitmapForSize(
                context = context,
                draft = draft,
                language = language,
                targetWidth = baseW,
                targetHeight = baseH
            )
        }

        // Compose optional AI generated background or freeform layers on top
        val output = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        if (output != bitmap) bitmap.recycle()
        val canvas = Canvas(output)

        if (!sideIsBack && !aiBackgroundUri.isNullOrBlank()) {
            val bgBmp = decodeUriBitmap(context, aiBackgroundUri, maxOf(baseW, baseH))
            if (bgBmp != null) {
                val blended = Bitmap.createBitmap(baseW, baseH, Bitmap.Config.ARGB_8888)
                val bc = Canvas(blended)
                val srcRect = centerCropRect(bgBmp.width, bgBmp.height, baseW.toFloat() / baseH.toFloat())
                bc.drawBitmap(bgBmp, srcRect, RectF(0f, 0f, baseW.toFloat(), baseH.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
                // Draw subtle dark scrim so Hindi/Indian typography stays super crisp over AI art
                bc.drawColor(0x40000000)
                // Re-overlay base poster artwork with translucent richness
                val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 195 }
                bc.drawBitmap(output, 0f, 0f, overlayPaint)
                canvas.drawBitmap(blended, 0f, 0f, null)
                blended.recycle()
                bgBmp.recycle()
            }
        }

        val activeLayers = layers.filter {
            it.isVisible && (if (sideIsBack) it.side.id == "back" else it.side.id == "front")
        }
        drawLayersOntoCanvas(canvas, activeLayers, baseW.toFloat(), baseH.toFloat())

        return output
    }

    private fun renderBackSideBitmap(
        draft: PosterDraft,
        backDraft: BackSideCardDraft,
        width: Int,
        height: Int
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val theme = draft.effectiveTheme()
        val bgStart = Color.argb(
            255,
            (theme.gradientStart.red * 255).roundToInt(),
            (theme.gradientStart.green * 255).roundToInt(),
            (theme.gradientStart.blue * 255).roundToInt()
        )
        val accent = Color.argb(
            255,
            (theme.accentColor.red * 255).roundToInt(),
            (theme.accentColor.green * 255).roundToInt(),
            (theme.accentColor.blue * 255).roundToInt()
        )
        val textColor = if (theme.isLightBackground) 0xFF1F2937.toInt() else 0xFFFFFFFF.toInt()
        canvas.drawColor(bgStart)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = (minOf(width, height) * 0.012f).coerceAtLeast(4f)
        }
        val pad = minOf(width, height) * 0.05f
        canvas.drawRoundRect(pad, pad, width - pad, height - pad, 28f, 28f, borderPaint)

        val scale = (minOf(width, height) / 1080f).coerceIn(0.6f, 1.4f)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 62f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            backDraft.headline.ifBlank { draft.ownerOrShopName.ifBlank { "धन्यवाद!" } },
            width / 2f,
            height * 0.24f,
            titlePaint
        )

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 38f * scale
        }
        val bodyText = buildString {
            if (backDraft.servicesLine.isNotBlank()) appendLine(backDraft.servicesLine)
            if (backDraft.timingLine.isNotBlank()) appendLine(backDraft.timingLine)
            val phone = backDraft.phone.ifBlank { draft.phone }
            if (phone.isNotBlank()) appendLine("☎ $phone")
            val addr = backDraft.address.ifBlank { draft.addressOrTagline }
            if (addr.isNotBlank()) append(addr)
        }.trim()

        val textWidth = (width * 0.78f).roundToInt().coerceAtLeast(200)
        val layout = StaticLayout.Builder.obtain(bodyText, 0, bodyText.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(8f * scale, 1.15f)
            .build()
        canvas.save()
        canvas.translate((width - textWidth) / 2f, height * 0.34f)
        layout.draw(canvas)
        canvas.restore()

        val qrData = backDraft.qrContent.ifBlank { draft.qrContent }
        if (qrData.isNotBlank()) {
            val qrSize = (minOf(width, height) * 0.24f).roundToInt().coerceIn(120, 360)
            val qrBmp = QrCodeGenerator.generateQrStickerBitmap(
                content = qrData,
                label = "",
                sizePx = qrSize
            )
            if (qrBmp != null) {
                val left = (width - qrSize) / 2f
                val top = height * 0.66f
                val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                canvas.drawRoundRect(left - 12f, top - 12f, left + qrSize + 12f, top + qrSize + 12f, 16f, 16f, boxPaint)
                canvas.drawBitmap(qrBmp, left, top, null)
                qrBmp.recycle()
            }
        }
        return bmp
    }

    private fun drawLayersOntoCanvas(
        canvas: Canvas,
        layers: List<StudioCanvasLayer>,
        width: Float,
        height: Float
    ) {
        val baseSize = (minOf(width, height) * 0.055f).coerceIn(24f, 84f)
        layers.forEach { layer ->
            val cx = width / 2f + layer.offsetX * width
            val cy = height / 2f + layer.offsetY * height
            val alphaInt = (layer.opacity.coerceIn(0.1f, 1f) * 255f).roundToInt()

            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(layer.rotationDeg)
            val safeScale = layer.scale.coerceIn(0.4f, 3.0f)
            canvas.scale(safeScale, safeScale)

            val txtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = layer.textColorArgb.toInt()
                alpha = alphaInt
                textSize = baseSize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                if (layer.hasShadow) {
                    setShadowLayer(6f, 0f, 3f, Color.argb((alphaInt * 0.55f).roundToInt(), 0, 0, 0))
                }
            }
            val textW = txtPaint.measureText(layer.text.ifBlank { " " })
            val padH = baseSize * 0.58f
            val padV = baseSize * 0.34f
            val fm = txtPaint.fontMetrics
            val textH = fm.descent - fm.ascent

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = layer.bgColorArgb.toInt()
                alpha = ((Color.alpha(layer.bgColorArgb.toInt()) / 255f) * alphaInt).roundToInt()
                style = Paint.Style.FILL
                if (layer.hasShadow) {
                    setShadowLayer(10f, 0f, 4f, Color.argb((alphaInt * 0.4f).roundToInt(), 0, 0, 0))
                }
            }
            val strokePaint = if (layer.strokeWidthDp > 0.2f) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = layer.strokeColorArgb.toInt()
                    alpha = alphaInt
                    style = Paint.Style.STROKE
                    strokeWidth = layer.strokeWidthDp * 2.2f
                }
            } else {
                null
            }

            when (layer.kind) {
                LayerKind.BADGE -> {
                    val rx = (textH + padV * 2f) / 2f
                    canvas.drawRoundRect(-textW / 2f - padH, -textH / 2f - padV, textW / 2f + padH, textH / 2f + padV, rx, rx, fillPaint)
                    strokePaint?.let { canvas.drawRoundRect(-textW / 2f - padH, -textH / 2f - padV, textW / 2f + padH, textH / 2f + padV, rx, rx, it) }
                }
                LayerKind.SHAPE -> {
                    canvas.drawRoundRect(-textW / 2f - padH, -textH / 2f - padV, textW / 2f + padH, textH / 2f + padV, 18f, 18f, fillPaint)
                    strokePaint?.let { canvas.drawRoundRect(-textW / 2f - padH, -textH / 2f - padV, textW / 2f + padH, textH / 2f + padV, 18f, 18f, it) }
                }
                LayerKind.RIBBON -> {
                    val halfW = textW / 2f + padH * 1.45f
                    val halfH = textH / 2f + padV * 1.05f
                    val notch = halfH * 0.55f
                    val path = android.graphics.Path().apply {
                        moveTo(-halfW, -halfH)
                        lineTo(halfW, -halfH)
                        lineTo(halfW - notch, 0f)
                        lineTo(halfW, halfH)
                        lineTo(-halfW, halfH)
                        lineTo(-halfW + notch, 0f)
                        close()
                    }
                    canvas.drawPath(path, fillPaint)
                    strokePaint?.let { canvas.drawPath(path, it) }
                }
                LayerKind.CIRCLE_SEAL -> {
                    val r = (maxOf(textW, textH) / 2f + padH * 0.65f).coerceAtLeast(baseSize * 1.25f)
                    canvas.drawCircle(0f, 0f, r, fillPaint)
                    val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = layer.textColorArgb.toInt()
                        alpha = (alphaInt * 0.7f).roundToInt()
                        style = Paint.Style.STROKE
                        strokeWidth = 3f
                    }
                    canvas.drawCircle(0f, 0f, r * 0.86f, innerRing)
                    strokePaint?.let { canvas.drawCircle(0f, 0f, r, it) }
                }
                LayerKind.STARBURST -> {
                    val outerR = (maxOf(textW, textH) / 2f + padH * 0.8f).coerceAtLeast(baseSize * 1.35f)
                    val innerR = outerR * 0.78f
                    val points = 16
                    val path = android.graphics.Path()
                    for (i in 0 until points * 2) {
                        val r = if (i % 2 == 0) outerR else innerR
                        val angle = Math.PI * i / points
                        val px = (kotlin.math.cos(angle) * r).toFloat()
                        val py = (kotlin.math.sin(angle) * r).toFloat()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    canvas.drawPath(path, fillPaint)
                    strokePaint?.let { canvas.drawPath(path, it) }
                }
                LayerKind.DIVIDER -> {
                    val lineHalfW = (width * 0.34f).coerceAtLeast(120f)
                    val barH = (baseSize * 0.14f).coerceAtLeast(5f)
                    canvas.drawRoundRect(-lineHalfW, -barH, lineHalfW, barH, barH, barH, fillPaint)
                }
                LayerKind.TEXT -> Unit
            }

            if (layer.kind != LayerKind.DIVIDER && layer.text.isNotBlank()) {
                val baseline = -(fm.ascent + fm.descent) / 2f
                canvas.drawText(layer.text, 0f, baseline, txtPaint)
            }
            canvas.restore()
        }
    }

    fun exportPrintReadyPdf(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        spec: PrintJobSpec,
        aiBackgroundUri: String? = null,
        layers: List<StudioCanvasLayer> = emptyList(),
        backDraft: BackSideCardDraft = BackSideCardDraft()
    ): File {
        val frontBmp = renderCompositeBitmap(context, draft, language, aiBackgroundUri, layers, sideIsBack = false, backDraft = backDraft)
        val backBmp = if (spec.includeBackSide) {
            renderCompositeBitmap(context, draft, language, aiBackgroundUri, layers, sideIsBack = true, backDraft = backDraft)
        } else {
            null
        }

        val trimW = spec.pdfTrimWidthPoints()
        val trimH = spec.pdfTrimHeightPoints()
        val bleedPt = spec.bleedPoints()
        val markMargin = if (spec.includeCropMarks || spec.includeJobSlug) 28f else 0f
        val slugExtraH = if (spec.includeJobSlug) 18f else 0f

        val pageW = (trimW + bleedPt * 2f + markMargin * 2f).roundToInt().coerceAtLeast(180)
        val pageH = (trimH + bleedPt * 2f + markMargin * 2f + slugExtraH).roundToInt().coerceAtLeast(180)

        val pdf = PdfDocument()
        try {
            appendPressPage(pdf, 1, frontBmp, pageW, pageH, trimW, trimH, bleedPt, markMargin, spec, "FRONT")
            if (backBmp != null) {
                appendPressPage(pdf, 2, backBmp, pageW, pageH, trimW, trimH, bleedPt, markMargin, spec, "BACK")
            }

            val dir = File(context.cacheDir, "shared_posters").apply { mkdirs() }
            val safeName = draft.templateId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
            val file = File(dir, "print_ready_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
            return file
        } finally {
            pdf.close()
            frontBmp.recycle()
            backBmp?.recycle()
        }
    }

    private fun appendPressPage(
        pdf: PdfDocument,
        pageNumber: Int,
        artBitmap: Bitmap,
        pageW: Int,
        pageH: Int,
        trimW: Float,
        trimH: Float,
        bleedPt: Float,
        markMargin: Float,
        spec: PrintJobSpec,
        sideLabel: String
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, pageNumber).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val bleedLeft = markMargin
        val bleedTop = markMargin
        val bleedRight = bleedLeft + trimW + bleedPt * 2f
        val bleedBottom = bleedTop + trimH + bleedPt * 2f
        val trimLeft = bleedLeft + bleedPt
        val trimTop = bleedTop + bleedPt
        val trimRight = trimLeft + trimW
        val trimBottom = trimTop + trimH

        // Stretch artwork slightly into bleed edge to guarantee edge-to-edge printing without white slivers
        val dstBleedRect = RectF(bleedLeft, bleedTop, bleedRight, bleedBottom)
        canvas.drawBitmap(artBitmap, null, dstBleedRect, Paint(Paint.FILTER_BITMAP_FLAG))

        val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }

        if (spec.includeCropMarks) {
            val len = 14f
            val gap = 4f
            // Top-left
            canvas.drawLine(trimLeft - gap - len, trimTop, trimLeft - gap, trimTop, markPaint)
            canvas.drawLine(trimLeft, trimTop - gap - len, trimLeft, trimTop - gap, markPaint)
            // Top-right
            canvas.drawLine(trimRight + gap, trimTop, trimRight + gap + len, trimTop, markPaint)
            canvas.drawLine(trimRight, trimTop - gap - len, trimRight, trimTop - gap, markPaint)
            // Bottom-left
            canvas.drawLine(trimLeft - gap - len, trimBottom, trimLeft - gap, trimBottom, markPaint)
            canvas.drawLine(trimLeft, trimBottom + gap, trimLeft, trimBottom + gap + len, markPaint)
            // Bottom-right
            canvas.drawLine(trimRight + gap, trimBottom, trimRight + gap + len, trimBottom, markPaint)
            canvas.drawLine(trimRight, trimBottom + gap, trimRight, trimBottom + gap + len, markPaint)
        }

        if (spec.includeRegistrationMarks) {
            val cx = (trimLeft + trimRight) / 2f
            val cyTop = (markMargin / 2f).coerceAtLeast(8f)
            drawRegistrationTarget(canvas, cx, cyTop, 4f, markPaint)
            drawRegistrationTarget(canvas, (markMargin / 2f).coerceAtLeast(8f), (trimTop + trimBottom) / 2f, 4f, markPaint)
        }

        if (spec.includeJobSlug) {
            val slugPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF334155.toInt()
                textSize = 7.5f
                typeface = Typeface.MONOSPACE
            }
            val text = "${spec.slugSummary()} | Side: $sideLabel"
            canvas.drawText(text, trimLeft, pageH - 6f, slugPaint)
        }

        pdf.finishPage(page)
    }

    private fun drawRegistrationTarget(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        r: Float,
        paint: Paint
    ) {
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawLine(cx - r * 1.6f, cy, cx + r * 1.6f, cy, paint)
        canvas.drawLine(cx, cy - r * 1.6f, cx, cy + r * 1.6f, paint)
    }

    /**
     * Direct 1-tap print to Wi-Fi, USB, Bluetooth, HP, Canon, Epson, Brother, or Mopria printers.
     */
    fun launchDirectPrintJob(
        context: Context,
        pdfFile: File,
        jobName: String
    ): Result<Unit> = runCatching {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("प्रिंट सेवा इस डिवाइस पर उपलब्ध नहीं है।")

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                if (destination == null) {
                    callback.onWriteFailed("Destination unavailable")
                    return
                }
                runCatching {
                    pdfFile.inputStream().use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure { err ->
                    callback.onWriteFailed(err.localizedMessage ?: "Print write error")
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun shareRipReadyPdf(
        context: Context,
        pdfFile: File,
        spec: PrintJobSpec,
        designTitle: String
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareText = buildString {
            appendLine("प्रिंट-रेडी RIP फ़ाइल (UtsavBhasha Studio)")
            appendLine("डिज़ाइन: ${designTitle.ifBlank { "Poster / Banner" }}")
            appendLine(spec.slugSummary())
            if (spec.includeBackSide) appendLine("पेज: 2 (आगे + पीछे)")
            append("कृपया इसे Maintop / Photoprint / CorelDRAW में खोलकर प्रिंट करें।")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Flex Operator / PC को RIP PDF भेजें")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Generates a press-ready N-Up Gang Sheet PDF tiling multiple copies of the design
     * onto A4 / A3 / 12x18 / SRA3 13x19 / 18x24 sheets with crop marks & job slug.
     */
    fun exportGangSheetPdf(
        context: Context,
        draft: PosterDraft,
        language: StudioLanguage,
        spec: PrintJobSpec,
        imposition: com.example.model.ImpositionPlan,
        gapMm: Float,
        aiBackgroundUri: String?,
        layers: List<StudioCanvasLayer>
    ): File {
        val rawBmp = renderCompositeBitmap(
            context = context,
            draft = draft,
            language = language,
            aiBackgroundUri = aiBackgroundUri,
            layers = layers,
            sideIsBack = false
        )
        val cellBmp = if (imposition.rotated90) {
            val matrix = Matrix().apply { postRotate(90f) }
            val rotated = Bitmap.createBitmap(rawBmp, 0, 0, rawBmp.width, rawBmp.height, matrix, true)
            if (rotated != rawBmp) rawBmp.recycle()
            rotated
        } else {
            rawBmp
        }

        val ptsPerIn = 72f
        val sheetW = (imposition.sheet.widthInches * ptsPerIn).roundToInt()
        val sheetH = (imposition.sheet.heightInches * ptsPerIn).roundToInt()
        val marginPts = 0.25f * ptsPerIn
        val gapPts = (gapMm.coerceIn(0f, 12f) / 25.4f) * ptsPerIn
        val itemW = (imposition.itemWidthInches * ptsPerIn).coerceAtLeast(24f)
        val itemH = (imposition.itemHeightInches * ptsPerIn).coerceAtLeast(24f)

        val totalGridW = imposition.columns * itemW + (imposition.columns - 1).coerceAtLeast(0) * gapPts
        val totalGridH = imposition.rows * itemH + (imposition.rows - 1).coerceAtLeast(0) * gapPts
        val scale = minOf(
            1f,
            ((sheetW - marginPts * 2f) / totalGridW).coerceAtLeast(0.1f),
            ((sheetH - marginPts * 2f - 18f) / totalGridH).coerceAtLeast(0.1f)
        )
        val drawItemW = itemW * scale
        val drawItemH = itemH * scale
        val drawGap = gapPts * scale
        val gridW = imposition.columns * drawItemW + (imposition.columns - 1).coerceAtLeast(0) * drawGap
        val gridH = imposition.rows * drawItemH + (imposition.rows - 1).coerceAtLeast(0) * drawGap
        val startX = (sheetW - gridW) / 2f
        val startY = ((sheetH - 18f) - gridH) / 2f

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(sheetW, sheetH, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val cropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 0.6f
        }
        val filterPaint = Paint(Paint.FILTER_BITMAP_FLAG)

        for (r in 0 until imposition.rows) {
            for (c in 0 until imposition.columns) {
                val left = startX + c * (drawItemW + drawGap)
                val top = startY + r * (drawItemH + drawGap)
                val rect = RectF(left, top, left + drawItemW, top + drawItemH)
                canvas.drawBitmap(cellBmp, null, rect, filterPaint)
                // Corner crop ticks
                val t = 6f
                canvas.drawLine(left - t, top, left - 1.5f, top, cropPaint)
                canvas.drawLine(left, top - t, left, top - 1.5f, cropPaint)
                canvas.drawLine(left + drawItemW + 1.5f, top, left + drawItemW + t, top, cropPaint)
                canvas.drawLine(left + drawItemW, top - t, left + drawItemW, top - 1.5f, cropPaint)
                canvas.drawLine(left - t, top + drawItemH, left - 1.5f, top + drawItemH, cropPaint)
                canvas.drawLine(left, top + drawItemH + 1.5f, left, top + drawItemH + t, cropPaint)
                canvas.drawLine(left + drawItemW + 1.5f, top + drawItemH, left + drawItemW + t, top + drawItemH, cropPaint)
                canvas.drawLine(left + drawItemW, top + drawItemH + 1.5f, left + drawItemW, top + drawItemH + t, cropPaint)
            }
        }

        val slugPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF334155.toInt()
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        val slug = "GANG SHEET ${imposition.sheet.label} • ${imposition.copiesPerSheet}-Up (${imposition.columns}×${imposition.rows}${if (imposition.rotated90) " Rot90" else ""}) • Waste ${imposition.wastePercent}% • ${spec.dpiPreset.label} • ${draft.title.take(28)}"
        canvas.drawText(slug, sheetW / 2f, sheetH - 7f, slugPaint)

        pdf.finishPage(page)
        cellBmp.recycle()

        val outDir = File(context.cacheDir, "print_exports").apply { mkdirs() }
        val safeTitle = draft.title.ifBlank { "utsav_gang" }.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
        val outFile = File(outDir, "${safeTitle}_${imposition.sheet.id}_${imposition.copiesPerSheet}up.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    private fun decodeUriBitmap(context: Context, uriString: String, maxSide: Int): Bitmap? = runCatching {
        val uri = Uri.parse(uriString)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide * 1.5f) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()

    private fun centerCropRect(srcW: Int, srcH: Int, targetRatio: Float): android.graphics.Rect {
        val srcRatio = srcW.toFloat() / srcH.toFloat()
        return if (srcRatio > targetRatio) {
            val cropW = (srcH * targetRatio).roundToInt().coerceAtMost(srcW)
            val left = (srcW - cropW) / 2
            android.graphics.Rect(left, 0, left + cropW, srcH)
        } else {
            val cropH = (srcW / targetRatio).roundToInt().coerceAtMost(srcH)
            val top = (srcH - cropH) / 2
            android.graphics.Rect(0, top, srcW, top + cropH)
        }
    }
}
