package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class TemplateCategory(val id: String) {
    GREETINGS("greetings"),
    FESTIVALS("festivals"),
    BUSINESS("business"),
    INVITATIONS("invitations");

    fun label(strings: UiStrings): String = when (this) {
        GREETINGS -> strings.categoryGreetings
        FESTIVALS -> strings.categoryFestivals
        BUSINESS -> strings.categoryBusiness
        INVITATIONS -> strings.categoryInvitations
    }
}

enum class GalleryFilterCategory(
    val id: String,
    val label: String
) {
    ALL("all", "All"),
    GLOBAL("global", "Global Pack"),
    DAILY_WISHES("daily_wishes", "Daily Wishes"),
    FESTIVALS("festivals", "Festivals"),
    QUOTES("quotes", "Quotes"),
    SOCIAL_POSTS("social_posts", "Social Posts"),
    BANNERS("banners", "Banners"),
    GREETINGS("greetings", "Greetings"),
    BUSINESS("business", "Business"),
    INVITATIONS("invitations", "Invitations")
}

enum class PosterAspectRatio(
    val id: String,
    val label: String,
    val widthPx: Int,
    val heightPx: Int
) {
    SQUARE("square", "1:1 Square", 1080, 1080),
    PORTRAIT("portrait", "4:5 Portrait", 1080, 1350),
    STORY("story", "9:16 Story", 1080, 1920),
    BANNER("banner", "16:9 Banner", 1920, 1080),
    CUSTOM("custom", "Custom", 1200, 1200);

    val ratio: Float get() = widthPx.toFloat() / heightPx.toFloat()
}

enum class ExportImageFormat(
    val id: String,
    val label: String,
    val mimeType: String,
    val extension: String
) {
    PNG("png", "PNG", "image/png", "png"),
    JPG("jpg", "JPG", "image/jpeg", "jpg")
}

enum class PosterFontStyle(val id: String, val label: String) {
    CLASSIC("classic", "Classic Script"),
    MODERN_BOLD("modern_bold", "Modern Bold")
}

enum class PosterTextScale(
    val id: String,
    val label: String,
    val multiplier: Float
) {
    COMPACT("compact", "Compact", 0.88f),
    STANDARD("standard", "Standard", 1.0f),
    LARGE_BOLD("large", "Large Bold", 1.15f)
}

object OfferStampPresets {
    val all = listOf(
        "20% OFF",
        "50% छूट",
        "बंपर सेल 🔥",
        "फ्री डिलीवरी",
        "FLAT ₹100 OFF",
        "नया स्टॉक",
        "Call Now 📞",
        "Limited Time"
    )
}

object CallToActionPresets {
    val all = listOf(
        "WhatsApp पर ऑर्डर करें 📱",
        "फ़्री होम डिलीवरी 🛵",
        "अभी कॉल करें 📞",
        "₹499 से शुरू 🏷️",
        "सीमित समय ऑफ़र ⏳",
        "100% शुद्ध व ताज़ा ✨"
    )
}

enum class ShopBusinessType(
    val id: String,
    val emoji: String,
    val label: String,
    val hindiLabel: String,
    val suggestedTemplateId: String,
    val suggestedOfferStamp: String,
    val suggestedCta: String
) {
    GENERAL("general", "🏪", "General Store", "जनरल / सभी दुकान", "discount_sale", "बंपर सेल 🔥", "अभी कॉल करें 📞"),
    KIRANA("kirana", "🛒", "Kirana & Ration", "किराना व राशन", "kirana_rate_list", "ताज़ा स्टॉक", "फ़्री होम डिलीवरी 🛵"),
    CLOTHING("clothing", "👗", "Garments & Saree", "कपड़ा व साड़ी", "garments_fashion_sale", "20% OFF", "नया कलेक्शन देखें ✨"),
    JEWELLERY("jewellery", "💍", "Jewellers & Gold", "ज्वेलर्स", "jewellery_festive_offer", "मेकिंग पर छूट", "अभी विज़िट करें ✨"),
    SWEETS("sweets", "🍬", "Sweets & Bakery", "मिठाई व बेकरी", "sweets_bakery_fresh", "100% शुद्ध देसी घी", "WhatsApp पर ऑर्डर करें 📱"),
    MOBILE("mobile", "📱", "Mobile & Electronics", "मोबाइल व इलेक्ट्रॉनिक्स", "mobile_electronics_deal", "0% EMI उपलब्ध", "अभी कॉल करें 📞"),
    SALON("salon", "💇", "Salon & Parlour", "सैलून व पार्लर", "salon_parlour_combo", "फ़ैमिली कॉम्बो", "अपॉइंटमेंट बुक करें 📞"),
    COACHING("coaching", "📚", "Coaching & School", "कोचिंग व ट्यूशन", "coaching_admission_open", "नया बैच शुरू", "आज ही रजिस्ट्रेशन करें 📞"),
    MEDICAL("medical", "🩺", "Medical & Clinic", "मेडिकल व क्लिनिक", "medical_clinic_service", "24x7 सहायता", "फ़्री होम डिलीवरी 🛵"),
    RESTAURANT("restaurant", "🍽️", "Restaurant & Cafe", "रेस्टोरेंट व कैफे", "global_restaurant_menu", "Fresh Daily Special", "Order / Reserve Table 📱"),
    REAL_ESTATE("real_estate", "🏡", "Real Estate", "प्रॉपर्टी व रियल एस्टेट", "global_real_estate_listing", "Prime Location", "Book Site Visit Today 📞"),
    FITNESS("fitness", "💪", "Gym & Fitness", "जिम व फिटनेस", "global_gym_fitness_join", "Free Trial Pass", "Join Transformation Today ⚡"),
    ECOMMERCE("ecommerce", "🛍️", "Online Store / Global", "ऑनलाइन स्टोर / ग्लोबल", "global_black_friday_sale", "UP TO 60% OFF", "Scan QR or Shop Now 🛒")
}

enum class PosterBackdropStyle(val id: String, val label: String) {
    MANDALA_FRAME("mandala", "Mandala"),
    FESTIVE_BANNER("banner", "Festive Diya"),
    MINIMAL_BORDER("minimal", "Clean Frame")
}

enum class PhotoCropMode(val id: String, val label: String) {
    CENTER_CROP("crop", "Fill Crop"),
    FIT_INSIDE("fit", "Fit Logo")
}

enum class PhotoShapeMode(
    val id: String,
    val label: String,
    val emoji: String = "⭕"
) {
    CIRCLE("circle", "Round", "⭕"),
    GOLDEN_ROUND("golden_round", "Golden Ring", "🟡"),
    GOLDEN_ORNAMENTAL("golden_ornament", "Royal Frame", "👑"),
    ARCH_TEMPLE("arch_temple", "Festive Arch", "🏛️"),
    DIYA_GLOW("diya_glow", "Soft Glow", "✨"),
    ROUNDED("rounded", "Soft Rounded", "🔲");

    companion object {
        fun fromId(id: String?): PhotoShapeMode =
            entries.firstOrNull { it.id == id } ?: CIRCLE
    }
}

enum class MoodPreset(
    val id: String,
    val label: String,
    val emoji: String,
    val themeId: String,
    val fontStyle: PosterFontStyle,
    val backdropStyle: PosterBackdropStyle,
    val photoShapeMode: PhotoShapeMode
) {
    FESTIVE_GLOW(
        id = "festive_glow",
        label = "Festive Glow",
        emoji = "🪔",
        themeId = "kumkum_gold",
        fontStyle = PosterFontStyle.CLASSIC,
        backdropStyle = PosterBackdropStyle.FESTIVE_BANNER,
        photoShapeMode = PhotoShapeMode.CIRCLE
    ),
    ROYAL_CLASSIC(
        id = "royal_classic",
        label = "Royal Classic",
        emoji = "👑",
        themeId = "ivory_temple",
        fontStyle = PosterFontStyle.CLASSIC,
        backdropStyle = PosterBackdropStyle.MANDALA_FRAME,
        photoShapeMode = PhotoShapeMode.CIRCLE
    ),
    MINIMAL_MODERN(
        id = "minimal_modern",
        label = "Minimal Modern",
        emoji = "✨",
        themeId = "minimal_slate",
        fontStyle = PosterFontStyle.MODERN_BOLD,
        backdropStyle = PosterBackdropStyle.MINIMAL_BORDER,
        photoShapeMode = PhotoShapeMode.ROUNDED
    ),
    BOLD_DESI(
        id = "bold_desi",
        label = "Bold Desi",
        emoji = "🎨",
        themeId = "bold_desi",
        fontStyle = PosterFontStyle.MODERN_BOLD,
        backdropStyle = PosterBackdropStyle.MANDALA_FRAME,
        photoShapeMode = PhotoShapeMode.ROUNDED
    ),
    NEON_POP(
        id = "neon_pop",
        label = "Neon Pop",
        emoji = "⚡",
        themeId = "neon_pop",
        fontStyle = PosterFontStyle.MODERN_BOLD,
        backdropStyle = PosterBackdropStyle.MINIMAL_BORDER,
        photoShapeMode = PhotoShapeMode.ROUNDED
    ),
    ROYAL_EMERALD(
        id = "royal_emerald",
        label = "Emerald Gold",
        emoji = "🌿",
        themeId = "emerald_gold",
        fontStyle = PosterFontStyle.CLASSIC,
        backdropStyle = PosterBackdropStyle.MANDALA_FRAME,
        photoShapeMode = PhotoShapeMode.CIRCLE
    ),
    VELVET_LUXE(
        id = "velvet_luxe",
        label = "Velvet Luxe",
        emoji = "💎",
        themeId = "velvet_crimson",
        fontStyle = PosterFontStyle.CLASSIC,
        backdropStyle = PosterBackdropStyle.MANDALA_FRAME,
        photoShapeMode = PhotoShapeMode.ROUNDED
    )
}

data class PosterTheme(
    val id: String,
    val name: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentColor: Color,
    val titleColor: Color,
    val bodyColor: Color,
    val footerBg: Color,
    val footerTextColor: Color,
    val isLightBackground: Boolean = false
)

object PosterContrastHelper {
    fun contrastRatio(foreground: Color, background: Color): Float {
        val l1 = foreground.luminance()
        val l2 = background.luminance()
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    fun blendColor(a: Color, b: Color): Color = Color(
        red = (a.red + b.red) * 0.5f,
        green = (a.green + b.green) * 0.5f,
        blue = (a.blue + b.blue) * 0.5f,
        alpha = 1f
    )

    fun ensureReadableColor(
        preferred: Color,
        background: Color,
        fallbackLight: Color = Color(0xFFFFFFFF),
        fallbackDark: Color = Color(0xFF1A110F),
        minRatio: Float = 4.2f
    ): Color {
        if (contrastRatio(preferred, background) >= minRatio) return preferred
        val lightRatio = contrastRatio(fallbackLight, background)
        val darkRatio = contrastRatio(fallbackDark, background)
        return if (lightRatio >= darkRatio) fallbackLight else fallbackDark
    }

    fun resolveThemeWithContrast(theme: PosterTheme): PosterTheme {
        val midBg = blendColor(theme.gradientStart, theme.gradientEnd)
        val isLight = midBg.luminance() > 0.52f || theme.isLightBackground
        val safeTitle = ensureReadableColor(
            preferred = theme.titleColor,
            background = midBg,
            fallbackLight = Color(0xFFFFFBEB),
            fallbackDark = Color(0xFF1F1412),
            minRatio = 4.3f
        )
        val safeBody = ensureReadableColor(
            preferred = theme.bodyColor,
            background = midBg,
            fallbackLight = Color(0xFFFDF4E7),
            fallbackDark = Color(0xFF2D1E1A),
            minRatio = 3.8f
        )
        val safeFooterText = ensureReadableColor(
            preferred = theme.footerTextColor,
            background = theme.footerBg,
            fallbackLight = Color.White,
            fallbackDark = Color(0xFF111827),
            minRatio = 4.5f
        )
        return theme.copy(
            titleColor = safeTitle,
            bodyColor = safeBody,
            footerTextColor = safeFooterText,
            isLightBackground = isLight
        )
    }
}

object PosterThemes {
    val all = listOf(
        PosterTheme(
            id = "kumkum_gold",
            name = "Kumkum Gold",
            gradientStart = Color(0xFF6B0F12),
            gradientEnd = Color(0xFFB91C1C),
            accentColor = Color(0xFFFBBF24),
            titleColor = Color(0xFFFFFBEB),
            bodyColor = Color(0xFFFDE68A),
            footerBg = Color(0xFF450A0A),
            footerTextColor = Color(0xFFFFFBEB)
        ),
        PosterTheme(
            id = "marigold_saffron",
            name = "Marigold",
            gradientStart = Color(0xFF9A3412),
            gradientEnd = Color(0xFFEA580C),
            accentColor = Color(0xFFFEF08A),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFFFEDD5),
            footerBg = Color(0xFF7C2D12),
            footerTextColor = Color(0xFFFFFBEB)
        ),
        PosterTheme(
            id = "peacock_teal",
            name = "Peacock",
            gradientStart = Color(0xFF0B3B3E),
            gradientEnd = Color(0xFF0F766E),
            accentColor = Color(0xFFFCD34D),
            titleColor = Color(0xFFF0FDFA),
            bodyColor = Color(0xFFCCFBF1),
            footerBg = Color(0xFF042F2E),
            footerTextColor = Color(0xFFFDE68A)
        ),
        PosterTheme(
            id = "midnight_diya",
            name = "Midnight",
            gradientStart = Color(0xFF1E1B4B),
            gradientEnd = Color(0xFF3730A3),
            accentColor = Color(0xFFF59E0B),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFE0E7FF),
            footerBg = Color(0xFF0F172A),
            footerTextColor = Color(0xFFFDE68A)
        ),
        PosterTheme(
            id = "ivory_temple",
            name = "Ivory Classic",
            gradientStart = Color(0xFFFFF8EC),
            gradientEnd = Color(0xFFFEF3C7),
            accentColor = Color(0xFF991B1B),
            titleColor = Color(0xFF450A0A),
            bodyColor = Color(0xFF78350F),
            footerBg = Color(0xFF7F1D1D),
            footerTextColor = Color(0xFFFFFBEB),
            isLightBackground = true
        ),
        PosterTheme(
            id = "gulal_rose",
            name = "Gulal Rose",
            gradientStart = Color(0xFF701A75),
            gradientEnd = Color(0xFFDB2777),
            accentColor = Color(0xFFFDE047),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFFCE7F3),
            footerBg = Color(0xFF500724),
            footerTextColor = Color(0xFFFFFBEB)
        ),
        PosterTheme(
            id = "minimal_slate",
            name = "Minimal Modern",
            gradientStart = Color(0xFFF8FAFC),
            gradientEnd = Color(0xFFE2E8F0),
            accentColor = Color(0xFF0F766E),
            titleColor = Color(0xFF0F172A),
            bodyColor = Color(0xFF334155),
            footerBg = Color(0xFF0F172A),
            footerTextColor = Color(0xFFF8FAFC),
            isLightBackground = true
        ),
        PosterTheme(
            id = "bold_desi",
            name = "Bold Desi",
            gradientStart = Color(0xFF7C2D12),
            gradientEnd = Color(0xFFBE185D),
            accentColor = Color(0xFFFACC15),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFFEF08A),
            footerBg = Color(0xFF4C0519),
            footerTextColor = Color(0xFFFFFFFF)
        ),
        PosterTheme(
            id = "neon_pop",
            name = "Neon Pop",
            gradientStart = Color(0xFF0F172A),
            gradientEnd = Color(0xFF3B0764),
            accentColor = Color(0xFF22D3EE),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFE0F2FE),
            footerBg = Color(0xFF020617),
            footerTextColor = Color(0xFF67E8F9)
        ),
        PosterTheme(
            id = "emerald_gold",
            name = "Emerald Gold",
            gradientStart = Color(0xFF064E3B),
            gradientEnd = Color(0xFF047857),
            accentColor = Color(0xFFFBBF24),
            titleColor = Color(0xFFECFDF5),
            bodyColor = Color(0xFFD1FAE5),
            footerBg = Color(0xFF022C22),
            footerTextColor = Color(0xFFFDE68A)
        ),
        PosterTheme(
            id = "turquoise_festive",
            name = "Turquoise",
            gradientStart = Color(0xFF164E63),
            gradientEnd = Color(0xFF0E7490),
            accentColor = Color(0xFFFDBA74),
            titleColor = Color(0xFFFFFFFF),
            bodyColor = Color(0xFFCFFAFE),
            footerBg = Color(0xFF083344),
            footerTextColor = Color(0xFFFFEDD5)
        ),
        PosterTheme(
            id = "velvet_crimson",
            name = "Velvet Royal",
            gradientStart = Color(0xFF4C0519),
            gradientEnd = Color(0xFF881337),
            accentColor = Color(0xFFFDE68A),
            titleColor = Color(0xFFFFF1F2),
            bodyColor = Color(0xFFFECDD3),
            footerBg = Color(0xFF2D0410),
            footerTextColor = Color(0xFFFEF3C7)
        )
    )

    fun findById(id: String): PosterTheme = all.firstOrNull { it.id == id } ?: all.first()

    fun fromBrandColors(
        baseTheme: PosterTheme,
        primaryColorArgb: Long,
        secondaryColorArgb: Long
    ): PosterTheme {
        val primary = Color(primaryColorArgb.toInt())
        val secondary = Color(secondaryColorArgb.toInt())
        val isLight = primary.luminance() > 0.55f
        val footerBg = Color(
            red = (primary.red * 0.62f).coerceIn(0f, 1f),
            green = (primary.green * 0.62f).coerceIn(0f, 1f),
            blue = (primary.blue * 0.62f).coerceIn(0f, 1f),
            alpha = 1f
        )
        return PosterContrastHelper.resolveThemeWithContrast(
            baseTheme.copy(
                gradientStart = primary,
                gradientEnd = Color(
                    red = (primary.red * 0.78f + secondary.red * 0.22f).coerceIn(0f, 1f),
                    green = (primary.green * 0.78f + secondary.green * 0.22f).coerceIn(0f, 1f),
                    blue = (primary.blue * 0.78f + secondary.blue * 0.22f).coerceIn(0f, 1f),
                    alpha = 1f
                ),
                accentColor = secondary,
                titleColor = if (isLight) Color(0xFF1F1412) else Color.White,
                bodyColor = if (isLight) Color(0xFF3F2E28) else Color(0xFFFDF4E7),
                footerBg = if (isLight) Color(0xFF1F1412) else footerBg,
                footerTextColor = Color.White,
                isLightBackground = isLight
            )
        )
    }
}

data class BrandColorPalettePreset(
    val id: String,
    val name: String,
    val primaryArgb: Long,
    val secondaryArgb: Long
)

data class BrandSwatchColor(
    val id: String,
    val name: String,
    val argb: Long
)

enum class BrandLogoPlaceholderIcon(
    val id: String,
    val label: String,
    val symbol: String
) {
    MONOGRAM("monogram", "Monogram", "AB"),
    STOREFRONT("store", "Shop", "🏪"),
    DIYA("diya", "Diya", "🪔"),
    SPARKLE("sparkle", "Sparkle", "✨"),
    CROWN("crown", "Royal", "👑"),
    LOTUS("lotus", "Lotus", "🪷")
}

object BrandColorPresets {
    val all = listOf(
        BrandColorPalettePreset("kumkum", "Kumkum & Gold", 0xFF8E1C1AL, 0xFFFBBF24L),
        BrandColorPalettePreset("peacock", "Peacock & Amber", 0xFF0F6B66L, 0xFFFCD34DL),
        BrandColorPalettePreset("saffron", "Marigold & Cream", 0xFFC2410CL, 0xFFFEF08AL),
        BrandColorPalettePreset("royal", "Royal Indigo & Gold", 0xFF312E81L, 0xFFF59E0BL),
        BrandColorPalettePreset("ivory", "Ivory & Maroon", 0xFFFFF8ECL, 0xFF991B1BL),
        BrandColorPalettePreset("neon", "Midnight & Cyan", 0xFF1E1B4BL, 0xFF22D3EEL)
    )

    val primarySwatches = listOf(
        BrandSwatchColor("kumkum", "Kumkum", 0xFF8E1C1AL),
        BrandSwatchColor("saffron", "Saffron", 0xFFC2410CL),
        BrandSwatchColor("peacock", "Peacock", 0xFF0F6B66L),
        BrandSwatchColor("indigo", "Royal", 0xFF312E81L),
        BrandSwatchColor("gulal", "Gulal", 0xFF9D174DL),
        BrandSwatchColor("midnight", "Midnight", 0xFF0F172AL),
        BrandSwatchColor("emerald", "Emerald", 0xFF065F46L),
        BrandSwatchColor("ivory", "Ivory", 0xFFFFF8ECL)
    )

    val secondarySwatches = listOf(
        BrandSwatchColor("gold", "Gold", 0xFFFBBF24L),
        BrandSwatchColor("cream", "Haldi", 0xFFFEF08AL),
        BrandSwatchColor("amber", "Amber", 0xFFF59E0BL),
        BrandSwatchColor("cyan", "Cyan", 0xFF22D3EEL),
        BrandSwatchColor("rose", "Rose", 0xFFF472B6L),
        BrandSwatchColor("mint", "Mint", 0xFF34D399L),
        BrandSwatchColor("maroon", "Maroon", 0xFF991B1BL),
        BrandSwatchColor("white", "Pearl", 0xFFFFFFFFL)
    )

    fun formatHex(argb: Long): String {
        val rgb = (argb and 0x00FFFFFFL).toInt()
        return String.format("#%06X", rgb)
    }

    fun parseHexColorOrNull(input: String): Long? {
        val cleaned = input.trim().removePrefix("#").uppercase()
        if (cleaned.length != 6 && cleaned.length != 8) return null
        val parsed = cleaned.toLongOrNull(16) ?: return null
        return if (cleaned.length == 6) {
            0xFF000000L or parsed
        } else {
            parsed
        }
    }
}

data class BrandKitProfile(
    val brandName: String = "",
    val phone: String = "",
    val addressOrTagline: String = "",
    val logoUri: String? = null,
    val primaryColorArgb: Long = 0xFF8E1C1AL,
    val secondaryColorArgb: Long = 0xFFFBBF24L,
    val preferredFontStyle: PosterFontStyle = PosterFontStyle.CLASSIC,
    val logoPlaceholderLabel: String = "",
    val logoPlaceholderIcon: BrandLogoPlaceholderIcon = BrandLogoPlaceholderIcon.STOREFRONT,
    val useLogoPlaceholderWhenEmpty: Boolean = true,
    val businessType: ShopBusinessType = ShopBusinessType.GENERAL
) {
    val isConfigured: Boolean
        get() = brandName.isNotBlank() ||
            phone.isNotBlank() ||
            addressOrTagline.isNotBlank() ||
            !logoUri.isNullOrBlank() ||
            logoPlaceholderLabel.isNotBlank() ||
            primaryColorArgb != 0xFF8E1C1AL ||
            secondaryColorArgb != 0xFFFBBF24L ||
            businessType != ShopBusinessType.GENERAL

    fun resolvedPlaceholderMonogram(): String {
        if (logoPlaceholderLabel.isNotBlank()) return logoPlaceholderLabel.trim().take(4).uppercase()
        val words = brandName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
            words.size == 1 -> words[0].take(2).uppercase()
            else -> "LOGO"
        }
    }
}

data class LocalizedTemplateCopy(
    val badge: String,
    val title: String,
    val message: String,
    val defaultName: String,
    val defaultPhone: String,
    val defaultAddress: String
)

data class PosterTemplate(
    val id: String,
    val category: TemplateCategory,
    val emoji: String,
    val defaultThemeId: String,
    val defaultBackdrop: PosterBackdropStyle,
    val copies: Map<StudioLanguage, LocalizedTemplateCopy>,
    val galleryTags: Set<GalleryFilterCategory> = emptySet(),
    val searchKeywords: String = "",
    val defaultAspectRatio: PosterAspectRatio = PosterAspectRatio.SQUARE
) {
    fun copyFor(language: StudioLanguage): LocalizedTemplateCopy =
        copies[language] ?: copies[StudioLanguage.ENGLISH] ?: copies[StudioLanguage.HINDI] ?: copies.values.first()

    fun matchesFilter(filter: GalleryFilterCategory): Boolean = when (filter) {
        GalleryFilterCategory.ALL -> true
        GalleryFilterCategory.GLOBAL -> filter in galleryTags || id.startsWith("global_")
        GalleryFilterCategory.GREETINGS -> category == TemplateCategory.GREETINGS || filter in galleryTags
        GalleryFilterCategory.FESTIVALS -> category == TemplateCategory.FESTIVALS || filter in galleryTags
        GalleryFilterCategory.BUSINESS -> category == TemplateCategory.BUSINESS || filter in galleryTags
        GalleryFilterCategory.INVITATIONS -> category == TemplateCategory.INVITATIONS || filter in galleryTags
        GalleryFilterCategory.DAILY_WISHES ->
            filter in galleryTags || id in setOf("good_morning", "good_night", "birthday_wish", "anniversary_wish")
        GalleryFilterCategory.QUOTES ->
            filter in galleryTags || id in setOf("suvichar_motivation", "daily_suvichar_quote")
        GalleryFilterCategory.SOCIAL_POSTS ->
            filter in galleryTags || category == TemplateCategory.FESTIVALS || category == TemplateCategory.BUSINESS
        GalleryFilterCategory.BANNERS ->
            filter in galleryTags || defaultAspectRatio == PosterAspectRatio.BANNER ||
                id in setOf("discount_sale", "new_arrival", "grand_opening", "festival_mega_banner")
    }

    fun matchesQuery(query: String, language: StudioLanguage): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        val copy = copyFor(language)
        val enCopy = copyFor(StudioLanguage.ENGLISH)
        return id.lowercase().contains(q) ||
            searchKeywords.lowercase().contains(q) ||
            copy.badge.lowercase().contains(q) ||
            copy.title.lowercase().contains(q) ||
            copy.message.lowercase().contains(q) ||
            enCopy.badge.lowercase().contains(q) ||
            enCopy.title.lowercase().contains(q) ||
            galleryTags.any { it.label.lowercase().contains(q) }
    }
}

enum class PosterAnimationStyle(
    val id: String,
    val label: String,
    val emoji: String
) {
    NONE("none", "Static", "🖼️"),
    FESTIVE_PARTICLES_SPARKLE("particles_sparkle", "Particles & Sparkles", "🎆"),
    FESTIVE_SPARKLE("sparkle", "Sparkle", "✨"),
    ZOOM_GLOW("zoom", "Zoom Pulse", "🌟"),
    CONFETTI_CELEBRATION("confetti", "Confetti", "🎊"),
    SLIDE_REVEAL("reveal", "Reel Intro", "🎬");

    companion object {
        fun fromId(id: String?): PosterAnimationStyle =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

data class ProductOfferItem(
    val name: String = "",
    val originalPrice: String = "",
    val offerPrice: String = "",
    val imageUri: String? = null
)

data class ProductRateCardPreset(
    val id: String,
    val label: String,
    val offerStamp: String,
    val ctaText: String,
    val items: List<ProductOfferItem>
)

object ProductRateCardPresets {
    val all = listOf(
        ProductRateCardPreset(
            id = "kirana_combo",
            label = "🛒 किराना रेट लिस्ट",
            offerStamp = "ताज़ा स्टॉक 🔥",
            ctaText = "फ़्री होम डिलीवरी 🛵",
            items = listOf(
                ProductOfferItem("बासमती चावल (5kg)", "₹599", "₹449"),
                ProductOfferItem("सरसों तेल (1L)", "₹185", "₹145"),
                ProductOfferItem("शुद्ध देसी घी (1L)", "₹720", "₹599"),
                ProductOfferItem("आटा गोल्ड (10kg)", "₹440", "₹369")
            )
        ),
        ProductRateCardPreset(
            id = "sweets_mithai",
            label = "🍬 मिठाई / बेकरी",
            offerStamp = "100% शुद्ध घी ✨",
            ctaText = "WhatsApp पर ऑर्डर करें 📱",
            items = listOf(
                ProductOfferItem("काजू कतली (1kg)", "₹1100", "₹899"),
                ProductOfferItem("देसी घी मोतीचूर", "₹650", "₹499"),
                ProductOfferItem("गुलाब जामुन पैक", "₹420", "₹349"),
                ProductOfferItem("फ़ेस्टिव गिफ़्ट बॉक्स", "₹999", "₹749")
            )
        ),
        ProductRateCardPreset(
            id = "fashion_wear",
            label = "👗 कपड़ा व साड़ी",
            offerStamp = "महा सेल 40% छूट",
            ctaText = "आज ही शॉप विज़िट करें ✨",
            items = listOf(
                ProductOfferItem("बनारसी सिल्क साड़ी", "₹2999", "₹1799"),
                ProductOfferItem("पार्टी कुर्ती सेट", "₹1499", "₹899"),
                ProductOfferItem("मेन्स कुर्ता पायजामा", "₹1299", "₹799"),
                ProductOfferItem("ब्राइडल लहंगा कलेक्शन", "₹6999", "₹4499")
            )
        ),
        ProductRateCardPreset(
            id = "mobile_electronics",
            label = "📱 मोबाइल डील",
            offerStamp = "0% EMI उपलब्ध",
            ctaText = "अभी कॉल कर बुक करें 📞",
            items = listOf(
                ProductOfferItem("5G स्मार्टफोन डील", "₹18999", "₹14999"),
                ProductOfferItem("स्मार्टवॉच प्रो", "₹3499", "₹1699"),
                ProductOfferItem("ANC ईयरबड्स", "₹2499", "₹1199"),
                ProductOfferItem("फास्ट चार्जर + केबल", "₹999", "₹499")
            )
        )
    )
}

data class PosterDraft(
    val templateId: String,
    val category: TemplateCategory,
    val badge: String,
    val title: String,
    val message: String,
    val ownerOrShopName: String,
    val phone: String,
    val addressOrTagline: String,
    val photoUri: String? = null,
    val photoRemovedBgUri: String? = null,
    val photoOffsetX: Float = 0f,
    val photoOffsetY: Float = 0f,
    val photoZoom: Float = 1f,
    val photoCropMode: PhotoCropMode = PhotoCropMode.CENTER_CROP,
    val photoShapeMode: PhotoShapeMode = PhotoShapeMode.CIRCLE,
    val qrContent: String = "",
    val qrLabel: String = "Scan Me",
    val qrOffsetX: Float = 0.34f,
    val qrOffsetY: Float = -0.32f,
    val qrScale: Float = 1f,
    val animationStyle: PosterAnimationStyle = PosterAnimationStyle.NONE,
    val particleDensity: ParticleDensity = ParticleDensity.FESTIVE,
    val reelMusicTrack: ReelMusicTrack = ReelMusicTrack.NONE,
    val customMusicUri: String? = null,
    val customMusicName: String? = null,
    val voiceOverMode: VoiceOverMode = VoiceOverMode.NONE,
    val voiceOverUri: String? = null,
    val voiceOverName: String? = null,
    val voiceOverScript: String = "",
    val musicVolume: Float = 0.72f,
    val themeId: String = "kumkum_gold",
    val fontStyle: PosterFontStyle = PosterFontStyle.CLASSIC,
    val backdropStyle: PosterBackdropStyle = PosterBackdropStyle.MANDALA_FRAME,
    val aspectRatio: PosterAspectRatio = PosterAspectRatio.SQUARE,
    val showWatermark: Boolean = true,
    val customWidthPx: Int = 1200,
    val customHeightPx: Int = 1200,
    val customPrimaryColorArgb: Long? = null,
    val customSecondaryColorArgb: Long? = null,
    val appliedMoodId: String? = null,
    val isBrandKitApplied: Boolean = false,
    val logoPlaceholderLabel: String? = null,
    val logoPlaceholderIcon: BrandLogoPlaceholderIcon? = null,
    val offerStamp: String = "",
    val textScale: PosterTextScale = PosterTextScale.STANDARD,
    val ctaBannerText: String = "",
    val recipientCustomerName: String = "",
    val originalPriceStrike: String = "",
    val offerPrice: String = "",
    val discountTag: String = "",
    val productItems: List<ProductOfferItem> = emptyList()
) {
    fun activeProductItems(): List<ProductOfferItem> =
        productItems.filter { it.name.isNotBlank() || it.offerPrice.isNotBlank() }.take(4)

    fun hasProductCatalog(): Boolean = activeProductItems().isNotEmpty()

    fun hasPriceOffer(): Boolean =
        offerPrice.isNotBlank() || originalPriceStrike.isNotBlank() || discountTag.isNotBlank()

    fun formattedPriceTag(): String = buildString {
        if (originalPriceStrike.isNotBlank()) {
            append(originalPriceStrike)
            if (offerPrice.isNotBlank()) append(" → ")
        }
        if (offerPrice.isNotBlank()) append(offerPrice)
        if (discountTag.isNotBlank()) {
            if (isNotEmpty()) append(" (")
            append(discountTag)
            if (isNotEmpty() && (originalPriceStrike.isNotBlank() || offerPrice.isNotBlank())) append(")")
        }
    }

    fun effectivePhotoUri(): String? =
        photoRemovedBgUri?.takeIf { it.isNotBlank() } ?: photoUri?.takeIf { it.isNotBlank() }

    fun defaultVoiceOverScript(): String =
        listOf(title.trim(), message.trim(), ownerOrShopName.trim())
            .filter { it.isNotBlank() }
            .joinToString(". ")

    fun clampedWithTransforms(
        photoX: Float = photoOffsetX,
        photoY: Float = photoOffsetY,
        zoom: Float = photoZoom,
        qrX: Float = qrOffsetX,
        qrY: Float = qrOffsetY,
        qrSizeScale: Float = qrScale
    ): PosterDraft = copy(
        photoOffsetX = photoX.coerceIn(-0.42f, 0.42f),
        photoOffsetY = photoY.coerceIn(-0.42f, 0.42f),
        photoZoom = zoom.coerceIn(0.55f, 2.25f),
        qrOffsetX = qrX.coerceIn(-0.42f, 0.42f),
        qrOffsetY = qrY.coerceIn(-0.42f, 0.42f),
        qrScale = qrSizeScale.coerceIn(0.6f, 1.8f)
    )

    fun resolvedWidthPx(): Int =
        if (aspectRatio == PosterAspectRatio.CUSTOM) customWidthPx.coerceIn(512, 2160)
        else aspectRatio.widthPx

    fun resolvedHeightPx(): Int =
        if (aspectRatio == PosterAspectRatio.CUSTOM) customHeightPx.coerceIn(512, 2160)
        else aspectRatio.heightPx

    fun resolvedRatio(): Float = resolvedWidthPx().toFloat() / resolvedHeightPx().toFloat()

    fun resolvedDimensionsLabel(): String = "${resolvedWidthPx()}×${resolvedHeightPx()}"

    fun effectiveTheme(): PosterTheme {
        val base = PosterThemes.findById(themeId)
        val primary = customPrimaryColorArgb
        val secondary = customSecondaryColorArgb
        val resolved = if (primary != null && secondary != null) {
            PosterThemes.fromBrandColors(base, primary, secondary)
        } else {
            PosterContrastHelper.resolveThemeWithContrast(base)
        }
        return resolved
    }
}

data class SavedPosterDraft(
    val draftId: String,
    val savedTitle: String,
    val languageCode: String,
    val updatedAtMillis: Long,
    val draft: PosterDraft
)
