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

enum class PosterBackdropStyle(val id: String, val label: String) {
    MANDALA_FRAME("mandala", "Mandala"),
    FESTIVE_BANNER("banner", "Festive Diya"),
    MINIMAL_BORDER("minimal", "Clean Frame")
}

enum class PhotoCropMode(val id: String, val label: String) {
    CENTER_CROP("crop", "Fill Crop"),
    FIT_INSIDE("fit", "Fit Logo")
}

enum class PhotoShapeMode(val id: String, val label: String) {
    CIRCLE("circle", "Circle"),
    ROUNDED("rounded", "Rounded")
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
        return baseTheme.copy(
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
    val useLogoPlaceholderWhenEmpty: Boolean = true
) {
    val isConfigured: Boolean
        get() = brandName.isNotBlank() ||
            phone.isNotBlank() ||
            addressOrTagline.isNotBlank() ||
            !logoUri.isNullOrBlank() ||
            logoPlaceholderLabel.isNotBlank() ||
            primaryColorArgb != 0xFF8E1C1AL ||
            secondaryColorArgb != 0xFFFBBF24L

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
        copies[language] ?: copies[StudioLanguage.HINDI] ?: copies.values.first()

    fun matchesFilter(filter: GalleryFilterCategory): Boolean = when (filter) {
        GalleryFilterCategory.ALL -> true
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
    val photoCropMode: PhotoCropMode = PhotoCropMode.CENTER_CROP,
    val photoShapeMode: PhotoShapeMode = PhotoShapeMode.CIRCLE,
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
    val logoPlaceholderIcon: BrandLogoPlaceholderIcon? = null
) {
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
        return if (primary != null && secondary != null) {
            PosterThemes.fromBrandColors(base, primary, secondary)
        } else {
            base
        }
    }
}

data class SavedPosterDraft(
    val draftId: String,
    val savedTitle: String,
    val languageCode: String,
    val updatedAtMillis: Long,
    val draft: PosterDraft
)
