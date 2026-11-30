package com.example.model

import androidx.compose.ui.graphics.Color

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

enum class PosterAspectRatio(
    val id: String,
    val label: String,
    val widthPx: Int,
    val heightPx: Int
) {
    SQUARE("square", "1:1 (1080×1080)", 1080, 1080),
    PORTRAIT("portrait", "4:5 (1080×1350)", 1080, 1350);

    val ratio: Float get() = widthPx.toFloat() / heightPx.toFloat()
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
        )
    )

    fun findById(id: String): PosterTheme = all.firstOrNull { it.id == id } ?: all.first()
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
    val copies: Map<StudioLanguage, LocalizedTemplateCopy>
) {
    fun copyFor(language: StudioLanguage): LocalizedTemplateCopy =
        copies[language] ?: copies[StudioLanguage.HINDI] ?: copies.values.first()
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
    val showWatermark: Boolean = true
)
