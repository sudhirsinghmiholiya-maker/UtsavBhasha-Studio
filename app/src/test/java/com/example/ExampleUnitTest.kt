package com.example

import com.example.ai.AiSuggestionService
import com.example.data.TemplateCatalog
import com.example.model.BrandColorPresets
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.ExportImageFormat
import com.example.model.GalleryFilterCategory
import com.example.model.MoodPreset
import com.example.model.PosterAspectRatio
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import com.example.model.uiStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `all 12 Indian languages and 21 templates have complete localized copy`() {
        assertEquals(12, StudioLanguage.entries.size)
        assertEquals(StudioLanguage.HINDI, StudioLanguage.fromCode(null))
        assertEquals(21, TemplateCatalog.allTemplates.size)

        StudioLanguage.entries.forEach { lang ->
            val strings = lang.uiStrings()
            assertTrue("Empty appTitle for ${lang.code}", strings.appTitle.isNotBlank())
            assertTrue("Empty downloadPng for ${lang.code}", strings.downloadPng.isNotBlank())

            TemplateCatalog.allTemplates.forEach { template ->
                val copy = template.copyFor(lang)
                assertTrue("Empty badge for ${template.id}/${lang.code}", copy.badge.isNotBlank())
                assertTrue("Empty title for ${template.id}/${lang.code}", copy.title.isNotBlank())
                assertTrue("Empty message for ${template.id}/${lang.code}", copy.message.isNotBlank())
            }
        }
    }

    @Test
    fun `offline smart suggestions and poster aspect ratios are valid`() {
        val aiService = AiSuggestionService()
        StudioLanguage.entries.forEach { lang ->
            TemplateCategory.entries.forEach { category ->
                val suggestion = aiService.generateOfflineSuggestion("Diwali Sale", lang, category)
                assertTrue(suggestion.title.isNotBlank())
                assertTrue(suggestion.message.isNotBlank())
            }
        }
        assertEquals(1080, PosterAspectRatio.SQUARE.widthPx)
        assertEquals(1080, PosterAspectRatio.SQUARE.heightPx)
        assertEquals(1080, PosterAspectRatio.PORTRAIT.widthPx)
        assertEquals(1350, PosterAspectRatio.PORTRAIT.heightPx)
        assertEquals(1080, PosterAspectRatio.STORY.widthPx)
        assertEquals(1920, PosterAspectRatio.STORY.heightPx)
        assertEquals(1920, PosterAspectRatio.BANNER.widthPx)
        assertEquals(1080, PosterAspectRatio.BANNER.heightPx)
        assertEquals(9, PosterThemes.all.size)
        assertEquals(2, ExportImageFormat.entries.size)
    }

    @Test
    fun `CraftoArt gallery search filter and Template of the Day work accurately`() {
        val daily = TemplateCatalog.searchAndFilter("", GalleryFilterCategory.DAILY_WISHES, StudioLanguage.HINDI)
        assertTrue(daily.isNotEmpty())

        val quotes = TemplateCatalog.searchAndFilter("", GalleryFilterCategory.QUOTES, StudioLanguage.ENGLISH)
        assertTrue(quotes.any { it.id == "suvichar_motivation" || it.id == "daily_suvichar_quote" })

        val stories = TemplateCatalog.searchAndFilter("", GalleryFilterCategory.SOCIAL_POSTS, StudioLanguage.ENGLISH)
        assertTrue(stories.any { it.defaultAspectRatio == PosterAspectRatio.STORY })

        val banners = TemplateCatalog.searchAndFilter("", GalleryFilterCategory.BANNERS, StudioLanguage.ENGLISH)
        assertTrue(banners.any { it.defaultAspectRatio == PosterAspectRatio.BANNER })

        val diwaliMatches = TemplateCatalog.searchAndFilter("Diwali", GalleryFilterCategory.ALL, StudioLanguage.HINDI)
        assertTrue(diwaliMatches.any { it.id == "diwali" })

        // Template of the Day is deterministic per dayOfYear
        val day100a = TemplateCatalog.templateOfTheDay(100)
        val day100b = TemplateCatalog.templateOfTheDay(100)
        val day101 = TemplateCatalog.templateOfTheDay(101)
        assertEquals(day100a.id, day100b.id)
        assertNotEquals(day100a.id, day101.id)
    }

    @Test
    fun `custom dimensions clamp safely and MoodPreset and BrandKit overrides resolve effectiveTheme`() {
        val tinyDraft = PosterDraft(
            templateId = "diwali",
            category = TemplateCategory.FESTIVALS,
            badge = "Test",
            title = "Title",
            message = "Message",
            ownerOrShopName = "Shop",
            phone = "",
            addressOrTagline = "",
            aspectRatio = PosterAspectRatio.CUSTOM,
            customWidthPx = 100,
            customHeightPx = 9999
        )
        assertEquals(512, tinyDraft.resolvedWidthPx())
        assertEquals(2160, tinyDraft.resolvedHeightPx())
        assertEquals("512×2160", tinyDraft.resolvedDimensionsLabel())

        // Brand Kit custom color override changes effectiveTheme gradientStart
        val customPrimary = BrandColorPresets.parseHexColorOrNull("#1E3A8A")!!
        val customSecondary = BrandColorPresets.parseHexColorOrNull("F59E0B")!!
        assertEquals("#1E3A8A", BrandColorPresets.formatHex(customPrimary))
        assertEquals("#F59E0B", BrandColorPresets.formatHex(customSecondary))
        assertEquals(null, BrandColorPresets.parseHexColorOrNull("ZZZZZZ"))

        val kit = BrandKitProfile(
            brandName = "Utsav Sweets",
            phone = "+91 9999900000",
            addressOrTagline = "Jaipur",
            primaryColorArgb = customPrimary,
            secondaryColorArgb = customSecondary,
            preferredFontStyle = PosterFontStyle.MODERN_BOLD,
            logoPlaceholderIcon = BrandLogoPlaceholderIcon.DIYA,
            useLogoPlaceholderWhenEmpty = true
        )
        assertTrue(kit.isConfigured)
        assertEquals("US", kit.resolvedPlaceholderMonogram())
        assertEquals(8, BrandColorPresets.primarySwatches.size)
        assertEquals(8, BrandColorPresets.secondarySwatches.size)
        assertEquals(6, BrandLogoPlaceholderIcon.entries.size)

        val brandedDraft = tinyDraft.copy(
            customPrimaryColorArgb = kit.primaryColorArgb,
            customSecondaryColorArgb = kit.secondaryColorArgb,
            isBrandKitApplied = true,
            logoPlaceholderLabel = kit.resolvedPlaceholderMonogram(),
            logoPlaceholderIcon = kit.logoPlaceholderIcon
        )
        val defaultTheme = PosterThemes.findById(brandedDraft.themeId)
        val brandedTheme = brandedDraft.effectiveTheme()
        assertNotEquals(defaultTheme.gradientStart, brandedTheme.gradientStart)
        assertEquals("US", brandedDraft.logoPlaceholderLabel)
        assertEquals(BrandLogoPlaceholderIcon.DIYA, brandedDraft.logoPlaceholderIcon)

        // All 5 MoodPresets resolve to valid themes
        assertEquals(5, MoodPreset.entries.size)
        MoodPreset.entries.forEach { mood ->
            assertEquals(mood.themeId, PosterThemes.findById(mood.themeId).id)
        }
    }

    @Test
    fun `LanguageManager resolves Noto Sans fonts and mappings for Hindi Marathi Bengali English`() {
        val core = com.example.i18n.LanguageManager.coreLanguages
        assertEquals(
            listOf(StudioLanguage.HINDI, StudioLanguage.MARATHI, StudioLanguage.BENGALI, StudioLanguage.ENGLISH),
            core
        )
        assertEquals("noto_sans_devanagari", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.HINDI))
        assertEquals("noto_sans_devanagari", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.MARATHI))
        assertEquals("noto_sans_bengali", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.BENGALI))
        assertEquals("noto_sans", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.ENGLISH))
        assertEquals(R.font.noto_sans_devanagari, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.HINDI))
        assertEquals(R.font.noto_sans_bengali, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.BENGALI))
        assertEquals(R.font.noto_sans, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.ENGLISH))

        core.forEach { lang ->
            val typography = com.example.i18n.LanguageManager.typographyFor(lang)
            assertEquals(
                com.example.i18n.LanguageManager.fontFamilyFor(lang),
                typography.bodyLarge.fontFamily
            )
            assertEquals(lang.code, com.example.i18n.LanguageManager.localeFor(lang).language)
        }
    }

    @Test
    fun `BuiltInAiEngine generates distinct variations and WhatsApp captions across all 12 languages and 4 tones`() {
        StudioLanguage.entries.forEach { lang ->
            com.example.ai.AiScenario.entries.forEach { scenario ->
                val sampleTopic = scenario.sampleTopic(lang)
                assertTrue("Empty sampleTopic for ${lang.code}/${scenario.id}", sampleTopic.isNotBlank())
            }

            com.example.ai.AiTone.entries.forEach { tone ->
                val v0 = com.example.ai.BuiltInAiEngine.generate(
                    topic = "Diwali 25% Sale",
                    language = lang,
                    tone = tone,
                    category = TemplateCategory.BUSINESS,
                    shopOrOwnerName = "Shree Ganesh Store",
                    variationIndex = 0
                )
                val v1 = com.example.ai.BuiltInAiEngine.generate(
                    topic = "Diwali 25% Sale",
                    language = lang,
                    tone = tone,
                    category = TemplateCategory.BUSINESS,
                    shopOrOwnerName = "Shree Ganesh Store",
                    variationIndex = 1
                )
                val v2 = com.example.ai.BuiltInAiEngine.generate(
                    topic = "Diwali 25% Sale",
                    language = lang,
                    tone = tone,
                    category = TemplateCategory.BUSINESS,
                    shopOrOwnerName = "Shree Ganesh Store",
                    variationIndex = 2
                )
                assertTrue(v0.headline.isNotBlank())
                assertTrue(v0.subline.isNotBlank())
                assertTrue(v0.whatsappCaption.contains("#"))
                assertTrue(v0.whatsappCaption.contains("Shree Ganesh Store"))
                assertTrue(
                    "Expected distinct headlines for ${lang.code}/${tone.id}",
                    v0.headline != v1.headline && v1.headline != v2.headline
                )
                assertTrue(
                    "Expected distinct sublines for ${lang.code}/${tone.id}",
                    v0.subline != v1.subline && v1.subline != v2.subline
                )
            }
        }
    }

    @Test
    fun `PosterBitmapRenderer buildShareCaption handles manual draft and AI WhatsApp captions`() {
        val draft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("diwali"),
            language = StudioLanguage.ENGLISH,
            savedName = "Lakshmi Sweets",
            savedPhone = "+91 9876543210",
            savedAddress = "MG Road, Jaipur",
            savedLogoUri = null,
            isProUnlocked = false
        )

        val manualCaption = com.example.export.PosterBitmapRenderer.buildShareCaption(draft)
        assertTrue(manualCaption.contains(draft.title))
        assertTrue(manualCaption.contains("Lakshmi Sweets"))
        assertTrue(manualCaption.contains("+91 9876543210"))
        assertTrue(manualCaption.contains("MG Road, Jaipur"))

        val aiCaption = com.example.export.PosterBitmapRenderer.buildShareCaption(
            draft = draft,
            aiWhatsappCaption = "🪔 Happy Diwali! #Diwali"
        )
        assertTrue(aiCaption.contains("🪔 Happy Diwali! #Diwali"))
        assertTrue(aiCaption.contains("+91 9876543210"))
        assertEquals(3, com.example.export.PosterBitmapRenderer.ShareTarget.entries.size)
    }
}
