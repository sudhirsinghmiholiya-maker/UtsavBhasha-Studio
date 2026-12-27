package com.example.model

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

enum class PressSheetSize(
    val id: String,
    val label: String,
    val widthInches: Float,
    val heightInches: Float
) {
    A4_SHEET("a4", "A4 (8.3×11.7\")", 8.27f, 11.69f),
    A3_SHEET("a3", "A3 (11.7×16.5\")", 11.69f, 16.54f),
    SHEET_12X18("12x18", "12×18 in", 12f, 18f),
    SRA3_13X19("13x19", "SRA3 (13×19\")", 13f, 19f),
    SHEET_18X24("18x24", "18×24 in", 18f, 24f)
}

enum class PrintMediaPreset(
    val id: String,
    val labelHindi: String,
    val defaultRateInr: Float,
    val isPerSqFt: Boolean
) {
    STAR_FLEX_280("star_flex", "स्टार फ्लेक्स 280 GSM", 18f, true),
    NORMAL_FLEX_220("normal_flex", "नॉर्मल फ्लेक्स 220 GSM", 11f, true),
    VINYL_STICKER("vinyl", "विनाइल स्टिकर", 32f, true),
    ART_CARD_300("art_card", "300 GSM आर्ट कार्ड", 4.5f, false),
    MATTE_OFFSET("offset", "ऑफ़सेट पम्फलेट/पोस्टर", 3.5f, false),
    ACRYLIC_LED("acrylic", "एक्रेलिक / LED बोर्ड", 190f, true)
}

enum class FinishingOption(
    val id: String,
    val labelHindi: String,
    val extraFlatInr: Int,
    val extraPerPieceInr: Int
) {
    NONE("none", "कोई नहीं (Standard)", 0, 0),
    EYELETS_PASTING("eyelets", "आईलेट + पेस्टिंग", 40, 0),
    MATTE_LAMINATION("matte_lam", "मैट लेमिनेशन", 0, 3),
    GLOSS_LAMINATION("gloss_lam", "ग्लॉस लेमिनेशन", 0, 3),
    UV_SPOT_FOIL("uv_foil", "स्पॉट UV / गोल्ड फ़ॉइल", 150, 4),
    WOOD_FRAME("frame", "वुडन / मेटल फ्रेम", 220, 0)
}

data class PreflightCheckItem(
    val label: String,
    val detail: String,
    val passed: Boolean,
    val isWarning: Boolean = false
)

data class PreflightAuditResult(
    val scorePercent: Int,
    val targetWidthPx: Int,
    val targetHeightPx: Int,
    val areaSqFt: Float,
    val areaSqIn: Float,
    val checks: List<PreflightCheckItem>
)

data class ImpositionPlan(
    val sheet: PressSheetSize,
    val columns: Int,
    val rows: Int,
    val rotated90: Boolean,
    val copiesPerSheet: Int,
    val totalSheetsNeeded: Int,
    val wastePercent: Int,
    val itemWidthInches: Float,
    val itemHeightInches: Float
)

data class QuoteCalculationResult(
    val baseMaterialInr: Int,
    val finishingInr: Int,
    val wastageInr: Int,
    val subtotalInr: Int,
    val gstInr: Int,
    val customerQuoteInr: Int,
    val commissionPercent: Int,
    val platformFeeInr: Int,
    val shopNetInr: Int,
    val perPieceQuoteInr: Float
)

object PrintOperatorProMath {

    fun runPreflightAudit(draft: PosterDraft, printSpec: PrintJobSpec): PreflightAuditResult {
        val wIn = printSpec.widthInches.coerceAtLeast(1f)
        val hIn = printSpec.heightInches.coerceAtLeast(1f)
        val dpi = printSpec.dpiPreset.dpi.coerceIn(72, 600)
        val targetW = (wIn * dpi).roundToInt()
        val targetH = (hIn * dpi).roundToInt()
        val areaSqIn = wIn * hIn
        val areaSqFt = areaSqIn / 144f
        val checks = mutableListOf<PreflightCheckItem>()

        // 1. Resolution / DPI check
        val isLargeFormat = maxOf(wIn, hIn) >= 36f
        val dpiGood = if (isLargeFormat) dpi >= 150 else dpi >= 300
        checks += PreflightCheckItem(
            label = "प्रिंट रिज़ॉल्यूशन ($dpi DPI)",
            detail = if (dpiGood) {
                "आउटपुट: ${targetW}×${targetH} px — प्रेस के लिए बिल्कुल शार्प ✓"
            } else {
                "छोटे कार्ड/पोस्टर के लिए 300+ DPI चुनने की सलाह दी जाती है"
            },
            passed = dpiGood,
            isWarning = !dpiGood
        )

        // 2. Bleed & Crop safety check
        val bleedOk = printSpec.bleedMm >= 3f
        checks += PreflightCheckItem(
            label = "Bleed मार्जिन (${printSpec.bleedMm.roundToInt()} mm)",
            detail = if (bleedOk) "कटिंग में सफ़ेद किनारा नहीं बचेगा ✓" else "कम से कम 3mm–5mm Bleed सेट करें",
            passed = bleedOk,
            isWarning = !bleedOk
        )

        // 3. Crop / Registration marks
        checks += PreflightCheckItem(
            label = "कटिंग / रजिस्ट्रेशन मार्क्स",
            detail = if (printSpec.includeCropMarks) "RIP PDF में क्रॉप मार्क्स और जॉब स्लग शामिल ✓" else "फिनिशिंग के लिए क्रॉप मार्क्स चालू करें",
            passed = printSpec.includeCropMarks,
            isWarning = !printSpec.includeCropMarks
        )

        // 4. Headline & Contact completeness
        val hasTitle = draft.title.isNotBlank()
        val hasContact = draft.phone.isNotBlank() || draft.qrContent.isNotBlank()
        checks += PreflightCheckItem(
            label = "टेक्स्ट व संपर्क जांच",
            detail = when {
                hasTitle && hasContact -> "शीर्षक और फ़ोन/QR दोनों मौजूद हैं ✓"
                hasTitle -> "ग्राहक फ़ोन नंबर या QR कोड जोड़ना बाकी है"
                else -> "डिज़ाइन शीर्षक खाली है"
            },
            passed = hasTitle && hasContact,
            isWarning = hasTitle && !hasContact
        )

        // 5. Large-format ratio check
        val sheetRatio = wIn / hIn
        val draftRatio = draft.resolvedWidthPx().toFloat() / draft.resolvedHeightPx().coerceAtLeast(1).toFloat()
        val ratioDiff = kotlin.math.abs(sheetRatio - draftRatio) / maxOf(sheetRatio, draftRatio)
        val ratioOk = ratioDiff <= 0.25f
        checks += PreflightCheckItem(
            label = "आकार अनुपात (Aspect Match)",
            detail = if (ratioOk) "कैनवास और प्रिंट साइज़ सही अनुपात में हैं ✓" else "क्रॉपिंग से बचने के लिए कैनवास अनुपात मिलाएँ",
            passed = ratioOk,
            isWarning = !ratioOk
        )

        val passedCount = checks.count { it.passed }
        val score = ((passedCount.toFloat() / checks.size.coerceAtLeast(1)) * 100f).roundToInt()

        return PreflightAuditResult(
            scorePercent = score,
            targetWidthPx = targetW,
            targetHeightPx = targetH,
            areaSqFt = areaSqFt,
            areaSqIn = areaSqIn,
            checks = checks
        )
    }

    /**
     * Computes optimal N-Up press sheet imposition comparing normal vs 90-degree rotated layout.
     */
    fun calculateImposition(
        jobWidthInches: Float,
        jobHeightInches: Float,
        sheet: PressSheetSize,
        gapMm: Float,
        bleedMm: Float,
        quantity: Int
    ): ImpositionPlan {
        val marginIn = 0.25f // gripper/trim margin on sheet edges
        val usableW = (sheet.widthInches - marginIn * 2f).coerceAtLeast(1f)
        val usableH = (sheet.heightInches - marginIn * 2f).coerceAtLeast(1f)
        val bleedIn = (bleedMm.coerceIn(0f, 10f) / 25.4f) * 2f
        val gapIn = gapMm.coerceIn(0f, 12f) / 25.4f

        val itemW = (jobWidthInches.coerceAtLeast(0.5f) + bleedIn)
        val itemH = (jobHeightInches.coerceAtLeast(0.5f) + bleedIn)

        val colsNormal = maxOf(0, floor(((usableW + gapIn) / (itemW + gapIn)).toDouble()).toInt())
        val rowsNormal = maxOf(0, floor(((usableH + gapIn) / (itemH + gapIn)).toDouble()).toInt())
        val totalNormal = colsNormal * rowsNormal

        val colsRot = maxOf(0, floor(((usableW + gapIn) / (itemH + gapIn)).toDouble()).toInt())
        val rowsRot = maxOf(0, floor(((usableH + gapIn) / (itemW + gapIn)).toDouble()).toInt())
        val totalRot = colsRot * rowsRot

        val useRot = totalRot > totalNormal
        val bestCols = if (useRot) colsRot else colsNormal
        val bestRows = if (useRot) rowsRot else rowsNormal
        val perSheet = (if (useRot) totalRot else totalNormal).coerceAtLeast(1)
        val finalCols = if (totalNormal == 0 && totalRot == 0) 1 else bestCols.coerceAtLeast(1)
        val finalRows = if (totalNormal == 0 && totalRot == 0) 1 else bestRows.coerceAtLeast(1)
        val safeQty = quantity.coerceIn(1, 50000)
        val sheetsNeeded = ceil(safeQty.toDouble() / perSheet.toDouble()).toInt().coerceAtLeast(1)

        val usedArea = (minOf(itemW * itemH, sheet.widthInches * sheet.heightInches) * perSheet)
        val sheetArea = sheet.widthInches * sheet.heightInches
        val waste = (((sheetArea - usedArea).coerceAtLeast(0f) / sheetArea) * 100f).roundToInt().coerceIn(0, 99)

        return ImpositionPlan(
            sheet = sheet,
            columns = finalCols,
            rows = finalRows,
            rotated90 = useRot,
            copiesPerSheet = perSheet,
            totalSheetsNeeded = sheetsNeeded,
            wastePercent = waste,
            itemWidthInches = if (useRot) jobHeightInches else jobWidthInches,
            itemHeightInches = if (useRot) jobWidthInches else jobHeightInches
        )
    }

    fun calculateQuote(
        media: PrintMediaPreset,
        finishing: FinishingOption,
        areaSqFt: Float,
        quantity: Int,
        customRateInr: Float,
        wastagePercent: Int,
        gstPercent: Int,
        commissionPercent: Int
    ): QuoteCalculationResult {
        val safeQty = quantity.coerceIn(1, 50000)
        val safeRate = customRateInr.coerceAtLeast(0.5f)
        val baseCost = if (media.isPerSqFt) {
            (areaSqFt.coerceAtLeast(0.25f) * safeRate * safeQty).roundToInt()
        } else {
            (safeRate * safeQty).roundToInt()
        }
        val finishingCost = finishing.extraFlatInr + finishing.extraPerPieceInr * safeQty
        val wastageCost = (((baseCost + finishingCost) * wastagePercent.coerceIn(0, 30)) / 100f).roundToInt()
        val subtotal = baseCost + finishingCost + wastageCost
        val gstCost = ((subtotal * gstPercent.coerceIn(0, 28)) / 100f).roundToInt()
        val totalQuote = subtotal + gstCost
        val split = PrintCommissionPolicy.calculateOrderSplit(totalQuote, commissionPercent)
        return QuoteCalculationResult(
            baseMaterialInr = baseCost,
            finishingInr = finishingCost,
            wastageInr = wastageCost,
            subtotalInr = subtotal,
            gstInr = gstCost,
            customerQuoteInr = totalQuote,
            commissionPercent = split.commissionPercent,
            platformFeeInr = split.commissionAmountInr,
            shopNetInr = split.operatorPayoutInr,
            perPieceQuoteInr = totalQuote.toFloat() / safeQty.toFloat()
        )
    }
}
