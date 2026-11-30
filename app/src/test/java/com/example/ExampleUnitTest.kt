package com.example

import com.example.ai.AiSuggestionService
import com.example.data.TemplateCatalog
import com.example.model.PosterAspectRatio
import com.example.model.PosterThemes
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import com.example.model.uiStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `all 12 Indian languages and 17 templates have complete localized copy`() {
        assertEquals(12, StudioLanguage.entries.size)
        assertEquals(StudioLanguage.HINDI, StudioLanguage.fromCode(null))
        assertEquals(17, TemplateCatalog.allTemplates.size)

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
        assertEquals(6, PosterThemes.all.size)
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
