package com.example.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Pure offline QR Code sticker generator powered by ZXing Core.
 * Produces crisp high-contrast rounded QR badge bitmaps with optional scan label.
 */
object QrCodeGenerator {

    fun generateQrStickerBitmap(
        content: String,
        label: String = "Scan Me",
        accentColorArgb: Int = 0xFFFBBF24.toInt(),
        badgeBgArgb: Int = 0xFFFFFFFF.toInt(),
        moduleColorArgb: Int = 0xFF111827.toInt(),
        sizePx: Int = 280
    ): Bitmap? {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return null

        return runCatching {
            val cleanSize = sizePx.coerceIn(120, 640)
            val cleanLabel = label.trim().take(18)
            val labelHeight = if (cleanLabel.isNotBlank()) (cleanSize * 0.19f).toInt() else 0
            val qrPad = (cleanSize * 0.08f).toInt()
            val qrSize = (cleanSize - qrPad * 2).coerceAtLeast(80)
            val totalHeight = qrSize + qrPad * 2 + labelHeight

            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 0,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(trimmed, BarcodeFormat.QR_CODE, qrSize, qrSize, hints)

            val bitmap = Bitmap.createBitmap(cleanSize, totalHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val cornerRadius = cleanSize * 0.11f
            val bgRect = RectF(2f, 2f, cleanSize - 2f, totalHeight - 2f)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = badgeBgArgb
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = accentColorArgb
                strokeWidth = (cleanSize * 0.028f).coerceAtLeast(2.5f)
            }
            canvas.drawRoundRect(bgRect, cornerRadius, cornerRadius, bgPaint)
            canvas.drawRoundRect(bgRect, cornerRadius, cornerRadius, borderPaint)

            // Draw crisp QR matrix modules directly using IntArray for speed
            val mw = matrix.width
            val mh = matrix.height
            val pixels = IntArray(mw * mh)
            for (y in 0 until mh) {
                val offset = y * mw
                for (x in 0 until mw) {
                    pixels[offset + x] = if (matrix[x, y]) moduleColorArgb else Color.TRANSPARENT
                }
            }
            val qrBmp = Bitmap.createBitmap(mw, mh, Bitmap.Config.ARGB_8888)
            qrBmp.setPixels(pixels, 0, mw, 0, 0, mw, mh)
            canvas.drawBitmap(qrBmp, qrPad.toFloat(), qrPad.toFloat(), null)
            qrBmp.recycle()

            if (cleanLabel.isNotBlank()) {
                val pillH = labelHeight * 0.78f
                val pillTop = qrPad + qrSize + (labelHeight - pillH) * 0.35f
                val pillRect = RectF(
                    qrPad * 0.75f,
                    pillTop,
                    cleanSize - qrPad * 0.75f,
                    pillTop + pillH
                )
                val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = moduleColorArgb
                }
                canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillPaint)

                val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = pillH * 0.56f
                    typeface = Typeface.DEFAULT_BOLD
                }
                val ellipsized = TextUtils.ellipsize(
                    cleanLabel,
                    textPaint,
                    pillRect.width() - 16f,
                    TextUtils.TruncateAt.END
                ).toString()
                val textW = textPaint.measureText(ellipsized)
                val fm = textPaint.fontMetrics
                canvas.drawText(
                    ellipsized,
                    pillRect.centerX() - textW / 2f,
                    pillRect.centerY() - (fm.ascent + fm.descent) / 2f,
                    textPaint
                )
            }
            bitmap
        }.getOrNull()
    }

    /**
     * Convenience helper building a scannable WhatsApp link if user taps 1-click "WhatsApp QR".
     */
    fun buildWhatsappQrUrl(phoneRaw: String): String {
        val digits = phoneRaw.filter { it.isDigit() }
        return if (digits.length >= 8) {
            val withCountry = if (digits.length == 10) "91$digits" else digits
            "https://wa.me/$withCountry"
        } else {
            "https://wa.me/"
        }
    }

    private val upiIdRegex = Regex("^[a-zA-Z0-9._-]{2,64}@[a-zA-Z0-9]{2,32}$")

    fun isValidUpiId(upiId: String): Boolean = upiIdRegex.matches(upiId.trim())

    fun buildUpiPaymentQrUrl(
        upiId: String,
        payeeName: String,
        amountInr: String = "",
        note: String = ""
    ): String {
        val cleanUpi = upiId.trim()
        if (cleanUpi.isBlank()) return ""
        val cleanName = payeeName.trim().ifBlank { "My Shop" }
        val encodedPn = encodeQuery(cleanName)
        val base = StringBuilder("upi://pay?pa=")
            .append(cleanUpi)
            .append("&pn=")
            .append(encodedPn)
            .append("&cu=INR")
        val cleanAmt = amountInr.trim().filter { it.isDigit() || it == '.' }
        val amtNum = cleanAmt.toDoubleOrNull()
        if (amtNum != null && amtNum > 0.0) {
            base.append("&am=").append(cleanAmt)
        }
        val cleanNote = note.trim()
        if (cleanNote.isNotBlank()) {
            base.append("&tn=").append(encodeQuery(cleanNote))
        }
        return base.toString()
    }

    fun buildGoogleMapsQrUrl(locationQuery: String): String {
        val clean = locationQuery.trim()
        if (clean.isBlank()) return ""
        return if (clean.startsWith("http://") || clean.startsWith("https://")) {
            clean
        } else {
            "https://maps.google.com/?q=${encodeQuery(clean)}"
        }
    }

    private fun encodeQuery(raw: String): String =
        java.net.URLEncoder.encode(raw, "UTF-8").replace("+", "%20")
}
