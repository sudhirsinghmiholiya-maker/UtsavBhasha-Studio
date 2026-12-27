package com.example.model

import kotlin.math.roundToInt

enum class UserAccountRole(
    val id: String,
    val labelHindi: String,
    val shortLabel: String,
    val descriptionHindi: String
) {
    CUSTOMER(
        id = "customer",
        labelHindi = "ग्राहक / क्रिएटर (Customer)",
        shortLabel = "Customer",
        descriptionHindi = "पोस्टर, कार्ड, बैनर, रील बनाएँ, शेयर करें और Print Hub से प्रिंट ऑर्डर करें।"
    ),
    PRINT_OPERATOR(
        id = "print_operator",
        labelHindi = "प्रिंट ऑपरेटर / पार्टनर (Service Provider)",
        shortLabel = "Operator",
        descriptionHindi = "ऑर्डर लेना 100% फ्री (15% कमीशन)। स्टूडियो, बैनर एडिटर व RIP PDF के लिए पेड प्लान।"
    );

    companion object {
        fun fromId(id: String?): UserAccountRole =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: CUSTOMER
    }
}

/**
 * Print Operator / Service Provider multi-device pricing engine.
 * Formula mirrors user specification:
 *   1 device  = baseInr (e.g. ₹100)
 *   2 devices = baseInr + extraPerDeviceInr (e.g. ₹150)
 *   3 devices = baseInr + 2 * extraPerDeviceInr (e.g. ₹200)
 *   4 devices = baseInr + 3 * extraPerDeviceInr (e.g. ₹250)
 *   5 devices = baseInr + 4 * extraPerDeviceInr (e.g. ₹300)
 */
object OperatorPricingPolicy {
    const val DEFAULT_BASE_MONTHLY_INR = 100
    const val DEFAULT_EXTRA_DEVICE_INR = 50
    const val MIN_DEVICES = 1
    const val MAX_DEVICES = 5

    fun clampDevices(devices: Int): Int = devices.coerceIn(MIN_DEVICES, MAX_DEVICES)

    fun calculateMonthlyInr(
        deviceCount: Int,
        baseMonthlyInr: Int = DEFAULT_BASE_MONTHLY_INR,
        extraPerDeviceInr: Int = DEFAULT_EXTRA_DEVICE_INR
    ): Int {
        val safeDevices = clampDevices(deviceCount)
        val safeBase = baseMonthlyInr.coerceAtLeast(0)
        val safeExtra = extraPerDeviceInr.coerceAtLeast(0)
        return safeBase + (safeDevices - 1) * safeExtra
    }

    fun calculateCycleInr(
        deviceCount: Int,
        months: Int,
        baseMonthlyInr: Int = DEFAULT_BASE_MONTHLY_INR,
        extraPerDeviceInr: Int = DEFAULT_EXTRA_DEVICE_INR
    ): Int {
        val monthly = calculateMonthlyInr(deviceCount, baseMonthlyInr, extraPerDeviceInr)
        return when (months) {
            3 -> (monthly * 3 * 0.90f).roundToInt()   // 10% quarterly savings
            12 -> (monthly * 12 * 0.80f).roundToInt() // 20% yearly savings
            else -> monthly
        }
    }

    fun deviceTierLabelHindi(deviceCount: Int): String = when (clampDevices(deviceCount)) {
        1 -> "सिंगल लॉगिन (1 डिवाइस)"
        2 -> "डबल लॉगिन (2 डिवाइस)"
        3 -> "ट्रिपल लॉगिन (3 डिवाइस)"
        4 -> "टीम पैक (4 डिवाइस)"
        else -> "फुल शॉप पैक (5 डिवाइस)"
    }
}

data class ActiveDeviceSession(
    val deviceId: String = "",
    val deviceModel: String = "",
    val roleId: String = UserAccountRole.CUSTOMER.id,
    val lastActiveMillis: Long = 0L
)

data class StudioGuideSettings(
    val showGrid: Boolean = false,
    val showCenterGuides: Boolean = true,
    val showBleedSafeZone: Boolean = true,
    val showRulerLabels: Boolean = true,
    val cmykSoftProof: Boolean = false
)

enum class PrintDpiPreset(
    val id: String,
    val label: String,
    val dpi: Int,
    val descriptionHindi: String
) {
    DRAFT_150("draft_150", "150 DPI", 150, "बड़े फ्लेक्स बैनर के लिए हल्का और तेज़"),
    PRINT_300("print_300", "300 DPI", 300, "स्टैंडर्ड ऑफ़सेट, पोस्टर और कार्ड प्रिंट"),
    SHARP_600("sharp_600", "600 DPI", 600, "प्रीमियम विज़िटिंग कार्ड और बारीक टेक्स्ट")
}

enum class PrintSizeStandard(
    val id: String,
    val label: String,
    val widthInches: Float,
    val heightInches: Float,
    val categoryHint: String
) {
    VISITING_CARD("visiting_35x2", "विज़िटिंग कार्ड (3.5×2 in)", 3.5f, 2f, "कार्ड"),
    WEDDING_CARD("wedding_5x7", "शादी / इनविटेशन (5×7 in)", 5f, 7f, "कार्ड"),
    A5_FLYER("a5_flyer", "A5 पम्फलेट (5.8×8.3 in)", 5.83f, 8.27f, "पम्फलेट"),
    A4_POSTER("a4_poster", "A4 पोस्टर / बिल (8.3×11.7 in)", 8.27f, 11.69f, "ऑफ़िस प्रिंटर"),
    A3_POSTER("a3_poster", "A3 मिनी पोस्टर (11.7×16.5 in)", 11.69f, 16.54f, "ऑफ़सेट"),
    POSTER_18X24("poster_18x24", "प्रेस पोस्टर (18×24 in)", 18f, 24f, "प्रेस"),
    FLEX_6X3("flex_6x3", "फ्लेक्स बैनर (6×3 ft)", 72f, 36f, "फ्लेक्स RIP"),
    FLEX_8X4("flex_8x4", "फ्लेक्स बैनर (8×4 ft)", 96f, 48f, "फ्लेक्स RIP"),
    FLEX_10X4("flex_10x4", "फ्लेक्स बैनर (10×4 ft)", 120f, 48f, "फ्लेक्स RIP"),
    STANDEE_3X6("standee_3x6", "स्टैंडी (3×6 ft)", 36f, 72f, "स्टैंडी")
}

data class PrintJobSpec(
    val sizeLabel: String = PrintSizeStandard.A4_POSTER.label,
    val widthInches: Float = PrintSizeStandard.A4_POSTER.widthInches,
    val heightInches: Float = PrintSizeStandard.A4_POSTER.heightInches,
    val bleedMm: Float = 3f,
    val includeCropMarks: Boolean = true,
    val includeRegistrationMarks: Boolean = true,
    val includeJobSlug: Boolean = true,
    val includeBackSide: Boolean = false,
    val dpiPreset: PrintDpiPreset = PrintDpiPreset.PRINT_300,
    val quantity: Int = 100
) {
    fun pdfTrimWidthPoints(): Float {
        val rawPts = (widthInches.coerceAtLeast(1f)) * 72f
        val maxSidePts = 1440f
        val rawH = (heightInches.coerceAtLeast(1f)) * 72f
        val scale = if (maxOf(rawPts, rawH) > maxSidePts) maxSidePts / maxOf(rawPts, rawH) else 1f
        return rawPts * scale
    }

    fun pdfTrimHeightPoints(): Float {
        val rawW = (widthInches.coerceAtLeast(1f)) * 72f
        val rawPts = (heightInches.coerceAtLeast(1f)) * 72f
        val maxSidePts = 1440f
        val scale = if (maxOf(rawW, rawPts) > maxSidePts) maxSidePts / maxOf(rawW, rawPts) else 1f
        return rawPts * scale
    }

    fun bleedPoints(): Float = (bleedMm.coerceIn(0f, 12f) / 25.4f) * 72f

    fun physicalDimensionsText(): String {
        return if (widthInches >= 24f || heightInches >= 24f) {
            val wFt = (widthInches / 12f * 10f).roundToInt() / 10f
            val hFt = (heightInches / 12f * 10f).roundToInt() / 10f
            "${wFt}×${hFt} ft"
        } else {
            val wIn = (widthInches * 10f).roundToInt() / 10f
            val hIn = (heightInches * 10f).roundToInt() / 10f
            "${wIn}×${hIn} in"
        }
    }

    fun slugSummary(): String {
        return "UtsavBhasha RIP | ${physicalDimensionsText()} | ${dpiPreset.label} | Bleed: ${bleedMm.roundToInt()}mm | Qty: $quantity"
    }
}

enum class LayerKind(val id: String, val label: String) {
    TEXT("text", "टेक्स्ट"),
    BADGE("badge", "बैज"),
    SHAPE("shape", "बॉक्स"),
    RIBBON("ribbon", "रिबन बैनर"),
    CIRCLE_SEAL("circle_seal", "गोल सील"),
    STARBURST("starburst", "ऑफ़र स्टार"),
    DIVIDER("divider", "बॉर्डर लाइन")
}

enum class CardSide(val id: String, val label: String) {
    FRONT("front", "आगे (Front)"),
    BACK("back", "पीछे (Back)")
}

data class StudioCanvasLayer(
    val id: String,
    val kind: LayerKind,
    val text: String,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val strokeWidthDp: Float = 0f,
    val strokeColorArgb: Long = 0xFFFFFFFFL,
    val hasShadow: Boolean = true,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val bgColorArgb: Long = 0xCC991B1BL,
    val isLocked: Boolean = false,
    val isVisible: Boolean = true,
    val side: CardSide = CardSide.FRONT
)

data class BackSideCardDraft(
    val enabled: Boolean = false,
    val headline: String = "धन्यवाद • फिर से पधारें!",
    val servicesLine: String = "हमारे यहाँ थोक व फुटकर सभी सामान उचित दाम पर मिलता है।",
    val phone: String = "",
    val address: String = "",
    val timingLine: String = "समय: सुबह 10 से रात 9 बजे तक",
    val qrContent: String = ""
)

enum class PrintPartnerCategory(
    val id: String,
    val labelHindi: String,
    val shortLabel: String
) {
    FLEX_BANNER("flex_banner", "फ्लेक्स बैनर और होर्डिंग", "Flex"),
    OFFSET_PRESS("offset_press", "ऑफ़सेट / प्रिंटिंग प्रेस", "Press"),
    VISITING_WEDDING("cards", "विज़िटिंग और शादी कार्ड", "Cards"),
    PRINTER_3D("printer_3d", "3D प्रिंटर / साइनएज / गिफ़्ट", "3D Print"),
    STICKER_LABEL("stickers", "स्टिकर और प्रोडक्ट लेबल", "Stickers"),
    T_SHIRT_MUG("merch", "टी-शर्ट, मग व कस्टम गिफ़्ट", "Merch"),
    SIGNAGE_LED("led_board", "LED बोर्ड / एक्रेलिक नेमप्लेट", "LED");

    companion object {
        fun fromId(id: String?): PrintPartnerCategory =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: FLEX_BANNER
    }
}

enum class PrintOperatorStatus(val id: String, val labelHindi: String) {
    PENDING("pending", "स्वीकृति बाकी"),
    APPROVED("approved", "वेरीफाइड ✓"),
    SUSPENDED("suspended", "सस्पेंड");

    companion object {
        fun fromId(id: String?): PrintOperatorStatus =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: PENDING
    }
}

enum class PrintOrderStatus(val id: String, val labelHindi: String) {
    PENDING("pending", "नया ऑर्डर"),
    QUOTED("quoted", "कीमत तय"),
    ACCEPTED("accepted", "स्वीकार हुआ"),
    PRINTING("printing", "प्रिंटिंग जारी"),
    READY("ready", "तैयार है"),
    COMPLETED("completed", "डिलीवर / पूर्ण"),
    CANCELLED("cancelled", "रद्द");

    companion object {
        fun fromId(id: String?): PrintOrderStatus =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: PENDING
    }
}

enum class PrintSettlementStatus(val id: String, val labelHindi: String) {
    PENDING("pending", "पेआउट बाकी"),
    PAID("paid", "भुगतान पूर्ण ✓");

    companion object {
        fun fromId(id: String?): PrintSettlementStatus =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: PENDING
    }
}

data class PrintOperatorProfile(
    val operatorId: String = "",
    val ownerUid: String = "",
    val businessName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val serviceIds: List<String> = listOf(PrintPartnerCategory.FLEX_BANNER.id),
    val startingRateText: String = "₹12/sq.ft से शुरू",
    val turnaroundText: String = "24 घंटे में तैयार",
    val machineDetails: String = "",
    val status: PrintOperatorStatus = PrintOperatorStatus.PENDING,
    val completedOrders: Int = 0,
    val ratingTenths: Int = 50,
    val customCommissionPercent: Int? = null,
    val studioPlanActive: Boolean = false,
    val studioPlanSeats: Int = 1,
    val updatedAtMillis: Long = 0L
) {
    fun serviceCategories(): List<PrintPartnerCategory> =
        serviceIds.map { PrintPartnerCategory.fromId(it) }.distinct()

    fun formattedRating(): String {
        val safe = ratingTenths.coerceIn(10, 50)
        return "${safe / 10}.${safe % 10}"
    }

    fun effectiveCommissionPercent(globalDefaultPercent: Int): Int {
        val custom = customCommissionPercent
        return if (custom != null && custom >= PrintCommissionPolicy.MIN_COMMISSION_PERCENT) {
            PrintCommissionPolicy.clampPercent(custom)
        } else {
            PrintCommissionPolicy.clampPercent(globalDefaultPercent)
        }
    }
}

data class PrintOrderRecord(
    val orderId: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerCity: String = "",
    val deliveryAddress: String = "",
    val operatorUid: String = "",
    val operatorName: String = "",
    val serviceCategoryId: String = PrintPartnerCategory.FLEX_BANNER.id,
    val designTitle: String = "",
    val sizeSpec: String = "",
    val quantity: Int = 1,
    val estimatedTotalInr: Int = 0,
    val commissionPercent: Int = PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT,
    val commissionAmountInr: Int = 0,
    val operatorPayoutInr: Int = 0,
    val notes: String = "",
    val status: PrintOrderStatus = PrintOrderStatus.PENDING,
    val settlementStatus: PrintSettlementStatus = PrintSettlementStatus.PENDING,
    val settledAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    fun category(): PrintPartnerCategory = PrintPartnerCategory.fromId(serviceCategoryId)
}

data class OrderPriceSplit(
    val grossAmountInr: Int,
    val commissionPercent: Int,
    val commissionAmountInr: Int,
    val operatorPayoutInr: Int
)

data class OperatorPayoutSummary(
    val totalOrders: Int = 0,
    val completedOrders: Int = 0,
    val grossCompletedInr: Int = 0,
    val commissionCompletedInr: Int = 0,
    val netPayoutCompletedInr: Int = 0,
    val pendingSettlementInr: Int = 0,
    val paidSettlementInr: Int = 0
)

object PrintCommissionPolicy {
    // Free-to-join operator model with 15% default commission (Admin can adjust 0%..35% globally or per operator)
    const val DEFAULT_COMMISSION_PERCENT = 15
    const val MIN_COMMISSION_PERCENT = 0
    const val MAX_COMMISSION_PERCENT = 35

    fun clampPercent(percent: Int): Int =
        percent.coerceIn(MIN_COMMISSION_PERCENT, MAX_COMMISSION_PERCENT)

    fun calculateOrderSplit(grossAmountInr: Int, commissionPercent: Int): OrderPriceSplit {
        val safeGross = grossAmountInr.coerceAtLeast(0)
        val safePct = clampPercent(commissionPercent)
        val commission = ((safeGross.toLong() * safePct.toLong()) / 100L).toInt()
        val payout = (safeGross - commission).coerceAtLeast(0)
        return OrderPriceSplit(
            grossAmountInr = safeGross,
            commissionPercent = safePct,
            commissionAmountInr = commission,
            operatorPayoutInr = payout
        )
    }

    fun summarizePayouts(orders: List<PrintOrderRecord>): OperatorPayoutSummary {
        var completedCount = 0
        var grossCompleted = 0
        var commissionCompleted = 0
        var netCompleted = 0
        var pendingSettlement = 0
        var paidSettlement = 0
        orders.forEach { order ->
            if (order.status == PrintOrderStatus.COMPLETED) {
                completedCount += 1
                grossCompleted += order.estimatedTotalInr
                commissionCompleted += order.commissionAmountInr
                netCompleted += order.operatorPayoutInr
                if (order.settlementStatus == PrintSettlementStatus.PAID) {
                    paidSettlement += order.operatorPayoutInr
                } else {
                    pendingSettlement += order.operatorPayoutInr
                }
            }
        }
        return OperatorPayoutSummary(
            totalOrders = orders.size,
            completedOrders = completedCount,
            grossCompletedInr = grossCompleted,
            commissionCompletedInr = commissionCompleted,
            netPayoutCompletedInr = netCompleted,
            pendingSettlementInr = pendingSettlement,
            paidSettlementInr = paidSettlement
        )
    }

    fun estimateJobInr(category: PrintPartnerCategory, quantity: Int, widthInches: Float, heightInches: Float): Int {
        val safeQty = quantity.coerceIn(1, 10000)
        val sqFt = ((widthInches * heightInches) / 144f).coerceAtLeast(0.5f)
        return when (category) {
            PrintPartnerCategory.FLEX_BANNER -> (sqFt * 14f * safeQty).roundToInt().coerceAtLeast(150)
            PrintPartnerCategory.OFFSET_PRESS -> (safeQty * 4).coerceAtLeast(350)
            PrintPartnerCategory.VISITING_WEDDING -> (safeQty * 3).coerceAtLeast(250)
            PrintPartnerCategory.PRINTER_3D -> (safeQty * 199).coerceAtLeast(199)
            PrintPartnerCategory.STICKER_LABEL -> (safeQty * 2).coerceAtLeast(180)
            PrintPartnerCategory.T_SHIRT_MUG -> (safeQty * 249).coerceAtLeast(249)
            PrintPartnerCategory.SIGNAGE_LED -> (sqFt * 180f * safeQty).roundToInt().coerceAtLeast(1200)
        }
    }
}
