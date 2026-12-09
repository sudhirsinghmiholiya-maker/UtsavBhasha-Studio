package com.example.i18n

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.StudioLanguage
import com.example.ui.theme.NotoBengaliFamily
import com.example.ui.theme.NotoDevanagariFamily
import com.example.ui.theme.NotoGujaratiFamily
import com.example.ui.theme.NotoGurmukhiFamily
import com.example.ui.theme.NotoJpFamily
import com.example.ui.theme.NotoKannadaFamily
import com.example.ui.theme.NotoKrFamily
import com.example.ui.theme.NotoMalayalamFamily
import com.example.ui.theme.NotoOriyaFamily
import com.example.ui.theme.NotoSansFamily
import com.example.ui.theme.NotoScFamily
import com.example.ui.theme.NotoTamilFamily
import com.example.ui.theme.NotoTeluguFamily
import com.example.ui.theme.NotoThaiFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.RobotoFamily
import com.example.ui.theme.typographyForFontFamily
import java.util.Locale

data class LanguageResourceMapping(
    val language: StudioLanguage,
    val code: String,
    val nativeLabel: String,
    val scriptName: String,
    val fontKey: String,
    @FontRes val fontResId: Int,
    @StringRes val nameStringResId: Int,
    val fontFamily: FontFamily,
    val displayFontFamily: FontFamily
)

/**
 * Central utility for resolving Android XML resource mappings, Locale configurations,
 * and Noto Sans Compose font families across Hindi, Marathi, Bengali, English,
 * and all supported regional Indian languages.
 */
object LanguageManager {

    val coreLanguages: List<StudioLanguage> = listOf(
        StudioLanguage.HINDI,
        StudioLanguage.MARATHI,
        StudioLanguage.BENGALI,
        StudioLanguage.ENGLISH
    )

    val allLanguages: List<StudioLanguage> = StudioLanguage.entries

    private val resourceMappings: Map<StudioLanguage, LanguageResourceMapping> = mapOf(
        StudioLanguage.HINDI to LanguageResourceMapping(
            language = StudioLanguage.HINDI,
            code = "hi",
            nativeLabel = "हिन्दी",
            scriptName = "Devanagari",
            fontKey = "noto_sans_devanagari",
            fontResId = R.font.noto_sans_devanagari,
            nameStringResId = R.string.lang_name_hi,
            fontFamily = NotoDevanagariFamily,
            displayFontFamily = NotoDevanagariFamily
        ),
        StudioLanguage.MARATHI to LanguageResourceMapping(
            language = StudioLanguage.MARATHI,
            code = "mr",
            nativeLabel = "मराठी",
            scriptName = "Devanagari",
            fontKey = "noto_sans_devanagari",
            fontResId = R.font.noto_sans_devanagari,
            nameStringResId = R.string.lang_name_mr,
            fontFamily = NotoDevanagariFamily,
            displayFontFamily = NotoDevanagariFamily
        ),
        StudioLanguage.BENGALI to LanguageResourceMapping(
            language = StudioLanguage.BENGALI,
            code = "bn",
            nativeLabel = "বাংলা",
            scriptName = "Bengali",
            fontKey = "noto_sans_bengali",
            fontResId = R.font.noto_sans_bengali,
            nameStringResId = R.string.lang_name_bn,
            fontFamily = NotoBengaliFamily,
            displayFontFamily = NotoBengaliFamily
        ),
        StudioLanguage.ENGLISH to LanguageResourceMapping(
            language = StudioLanguage.ENGLISH,
            code = "en",
            nativeLabel = "English",
            scriptName = "Latin",
            fontKey = "noto_sans",
            fontResId = R.font.noto_sans,
            nameStringResId = R.string.lang_name_en,
            fontFamily = NotoSansFamily,
            displayFontFamily = PlayfairDisplayFamily
        )
    )

    fun mappingFor(language: StudioLanguage): LanguageResourceMapping {
        return resourceMappings[language] ?: LanguageResourceMapping(
            language = language,
            code = language.code,
            nativeLabel = language.nativeName,
            scriptName = language.englishName,
            fontKey = fontKeyFor(language),
            fontResId = fontResFor(language),
            nameStringResId = R.string.lang_name_hi,
            fontFamily = fontFamilyFor(language),
            displayFontFamily = language.classicFontFamily
        )
    }

    fun fontFamilyFor(language: StudioLanguage): FontFamily = when (language) {
        StudioLanguage.HINDI, StudioLanguage.MARATHI -> NotoDevanagariFamily
        StudioLanguage.BENGALI, StudioLanguage.ASSAMESE -> NotoBengaliFamily
        StudioLanguage.ENGLISH,
        StudioLanguage.SPANISH,
        StudioLanguage.FRENCH,
        StudioLanguage.PORTUGUESE,
        StudioLanguage.GERMAN,
        StudioLanguage.ITALIAN,
        StudioLanguage.TURKISH,
        StudioLanguage.INDONESIAN,
        StudioLanguage.MALAY -> NotoSansFamily
        StudioLanguage.RUSSIAN,
        StudioLanguage.VIETNAMESE -> RobotoFamily
        StudioLanguage.CHINESE -> NotoScFamily
        StudioLanguage.JAPANESE -> NotoJpFamily
        StudioLanguage.KOREAN -> NotoKrFamily
        StudioLanguage.THAI -> NotoThaiFamily
        StudioLanguage.ARABIC -> com.example.ui.theme.NotoArabicFamily
        StudioLanguage.TAMIL -> NotoTamilFamily
        StudioLanguage.TELUGU -> NotoTeluguFamily
        StudioLanguage.GUJARATI -> NotoGujaratiFamily
        StudioLanguage.KANNADA -> NotoKannadaFamily
        StudioLanguage.MALAYALAM -> NotoMalayalamFamily
        StudioLanguage.PUNJABI -> NotoGurmukhiFamily
        StudioLanguage.ODIA -> NotoOriyaFamily
    }

    @FontRes
    fun fontResFor(language: StudioLanguage): Int = when (language) {
        StudioLanguage.HINDI, StudioLanguage.MARATHI -> R.font.noto_sans_devanagari
        StudioLanguage.BENGALI, StudioLanguage.ASSAMESE -> R.font.noto_sans_bengali
        StudioLanguage.ENGLISH,
        StudioLanguage.SPANISH,
        StudioLanguage.FRENCH,
        StudioLanguage.PORTUGUESE,
        StudioLanguage.GERMAN,
        StudioLanguage.ITALIAN,
        StudioLanguage.TURKISH,
        StudioLanguage.INDONESIAN,
        StudioLanguage.MALAY -> R.font.noto_sans
        StudioLanguage.RUSSIAN,
        StudioLanguage.VIETNAMESE -> R.font.roboto
        StudioLanguage.CHINESE -> R.font.noto_sans_sc
        StudioLanguage.JAPANESE -> R.font.noto_sans_jp
        StudioLanguage.KOREAN -> R.font.noto_sans_kr
        StudioLanguage.THAI -> R.font.noto_sans_thai
        StudioLanguage.ARABIC -> R.font.noto_sans_arabic
        StudioLanguage.TAMIL -> R.font.noto_sans_tamil
        StudioLanguage.TELUGU -> R.font.noto_sans_telugu
        StudioLanguage.GUJARATI -> R.font.noto_sans_gujarati
        StudioLanguage.KANNADA -> R.font.noto_sans_kannada
        StudioLanguage.MALAYALAM -> R.font.noto_sans_malayalam
        StudioLanguage.PUNJABI -> R.font.noto_sans_gurmukhi
        StudioLanguage.ODIA -> R.font.noto_sans_oriya
    }

    fun fontKeyFor(language: StudioLanguage): String = when (language) {
        StudioLanguage.HINDI, StudioLanguage.MARATHI -> "noto_sans_devanagari"
        StudioLanguage.BENGALI, StudioLanguage.ASSAMESE -> "noto_sans_bengali"
        StudioLanguage.ENGLISH,
        StudioLanguage.SPANISH,
        StudioLanguage.FRENCH,
        StudioLanguage.PORTUGUESE,
        StudioLanguage.GERMAN,
        StudioLanguage.ITALIAN,
        StudioLanguage.TURKISH,
        StudioLanguage.INDONESIAN,
        StudioLanguage.MALAY -> "noto_sans"
        StudioLanguage.RUSSIAN,
        StudioLanguage.VIETNAMESE -> "roboto"
        StudioLanguage.CHINESE -> "noto_sans_sc"
        StudioLanguage.JAPANESE -> "noto_sans_jp"
        StudioLanguage.KOREAN -> "noto_sans_kr"
        StudioLanguage.THAI -> "noto_sans_thai"
        StudioLanguage.ARABIC -> "noto_sans_arabic"
        StudioLanguage.TAMIL -> "noto_sans_tamil"
        StudioLanguage.TELUGU -> "noto_sans_telugu"
        StudioLanguage.GUJARATI -> "noto_sans_gujarati"
        StudioLanguage.KANNADA -> "noto_sans_kannada"
        StudioLanguage.MALAYALAM -> "noto_sans_malayalam"
        StudioLanguage.PUNJABI -> "noto_sans_gurmukhi"
        StudioLanguage.ODIA -> "noto_sans_oriya"
    }

    fun typographyFor(language: StudioLanguage): Typography {
        val bodyFamily = fontFamilyFor(language)
        val displayFamily = if (language == StudioLanguage.ENGLISH) {
            NotoSansFamily
        } else {
            bodyFamily
        }
        return typographyForFontFamily(
            bodyFontFamily = bodyFamily,
            displayFontFamily = displayFamily
        )
    }

    fun localeFor(language: StudioLanguage): Locale = Locale.forLanguageTag(language.code)

    fun localizedContext(context: Context, language: StudioLanguage): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocale(localeFor(language))
        return context.createConfigurationContext(config)
    }

    fun getLocalizedString(
        context: Context,
        language: StudioLanguage,
        @StringRes stringResId: Int
    ): String {
        return localizedContext(context, language).getString(stringResId)
    }

    fun loadCoreMappingsFromXml(context: Context): List<LanguageResourceMapping> {
        val res = context.resources
        val codes = res.getStringArray(R.array.core_language_codes)
        val nativeNames = res.getStringArray(R.array.core_language_native_names)
        val scripts = res.getStringArray(R.array.core_language_scripts)
        val fontKeys = res.getStringArray(R.array.core_language_font_keys)

        return codes.indices.map { i ->
            val lang = StudioLanguage.fromCode(codes[i])
            val base = mappingFor(lang)
            base.copy(
                nativeLabel = nativeNames.getOrNull(i) ?: base.nativeLabel,
                scriptName = scripts.getOrNull(i) ?: base.scriptName,
                fontKey = fontKeys.getOrNull(i) ?: base.fontKey
            )
        }
    }

    fun loadTypeface(context: Context, language: StudioLanguage): Typeface {
        return ResourcesCompat.getFont(context, fontResFor(language)) ?: Typeface.DEFAULT
    }
}

val LocalLanguageManager = staticCompositionLocalOf { LanguageManager }
