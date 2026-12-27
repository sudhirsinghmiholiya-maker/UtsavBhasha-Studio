package com.example

import com.example.ai.AiSuggestionService
import com.example.data.TemplateCatalog
import com.example.model.BillingCycle
import com.example.model.BrandColorPresets
import com.example.model.BrandKitProfile
import com.example.model.BrandLogoPlaceholderIcon
import com.example.model.ExportImageFormat
import com.example.model.GalleryFilterCategory
import com.example.model.MoodPreset
import com.example.model.OfferStampPresets
import com.example.model.PosterAspectRatio
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterTextScale
import com.example.model.PosterThemes
import com.example.model.PricingRegion
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.example.model.uiStrings
import com.example.ui.components.buildBulkPosterItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun `all 27 languages and 83 templates have complete localized copy`() {
        assertEquals(27, StudioLanguage.entries.size)
        assertEquals(StudioLanguage.HINDI, StudioLanguage.fromCode(null))
        assertEquals(11, StudioLanguage.indianLanguages.size)
        assertEquals(16, StudioLanguage.internationalLanguages.size)
        assertEquals(StudioLanguage.HINDI, StudioLanguage.indianLanguages.first())
        assertEquals(StudioLanguage.ENGLISH, StudioLanguage.internationalLanguages.first())
        assertTrue(StudioLanguage.indianLanguages.none { it.isInternational })
        assertTrue(StudioLanguage.internationalLanguages.all { it.isInternational })
        assertEquals(83, TemplateCatalog.allTemplates.size)

        StudioLanguage.entries.forEach { lang ->
            val strings = lang.uiStrings()
            assertTrue("Empty appTitle for ${lang.code}", strings.appTitle.isNotBlank())
            assertTrue("Empty downloadPng for ${lang.code}", strings.downloadPng.isNotBlank())

            TemplateCatalog.allTemplates.forEach { template ->
                assertTrue(
                    "Missing explicit native copy entry for ${template.id}/${lang.code}",
                    template.copies.containsKey(lang)
                )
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
        assertEquals(12, PosterThemes.all.size)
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

        // All 7 MoodPresets resolve to valid themes
        assertEquals(7, MoodPreset.entries.size)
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
    fun `BuiltInAiEngine generates distinct variations and WhatsApp captions across all 27 languages and 5 tones`() {
        assertEquals(5, com.example.ai.AiTone.entries.size)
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
    fun `IndianQuickPresets include all 27 festivals plus shop, motivation, and invite presets in 27 languages`() {
        val festivalPresets = com.example.ai.IndianQuickPresets.presetsFor(com.example.ai.AiScenario.FESTIVAL_WISH)
        assertEquals(27, festivalPresets.size)
        val expectedFestivalIds = listOf(
            "makar_sankranti", "republic_day", "basant_panchami", "maha_shivratri", "holi",
            "ugadi_gudi_padwa", "ram_navami", "mahavir_jayanti", "baisakhi", "eid_ul_fitr",
            "buddha_purnima", "rath_yatra", "guru_purnima", "raksha_bandhan", "independence_day",
            "janmashtami", "ganesh_chaturthi", "onam", "navratri", "dussehra",
            "karwa_chauth", "dhanteras", "diwali", "bhai_dooj", "chhath_puja",
            "guru_nanak_jayanti", "christmas"
        )
        assertEquals(expectedFestivalIds, festivalPresets.map { it.id })

        // Verify Magic Remix recipes cycle cleanly across all 12 distinct PosterThemes
        assertEquals(PosterThemes.all.size, com.example.ui.curatedRemixRecipes.size)
        assertEquals(PosterThemes.all.size, com.example.ui.curatedRemixRecipes.map { it.themeId }.toSet().size)
        com.example.ui.curatedRemixRecipes.forEach { recipe ->
            assertEquals(recipe.themeId, PosterThemes.findById(recipe.themeId).id)
        }

        com.example.ai.AiScenario.entries.forEach { scenario ->
            val presets = com.example.ai.IndianQuickPresets.presetsFor(scenario)
            assertTrue("Expected presets for ${scenario.id}", presets.isNotEmpty())
            presets.forEach { preset ->
                assertEquals(preset.themeId, PosterThemes.findById(preset.themeId).id)
                StudioLanguage.entries.forEach { lang ->
                    val copy = preset.copyFor(lang)
                    assertTrue("Blank chipLabel for ${preset.id}/${lang.code}", copy.chipLabel.isNotBlank())
                    assertTrue("Blank badge for ${preset.id}/${lang.code}", copy.badge.isNotBlank())
                    assertTrue("Blank headline for ${preset.id}/${lang.code}", copy.headline.isNotBlank())
                    assertTrue("Blank message for ${preset.id}/${lang.code}", copy.message.isNotBlank())
                    assertTrue("Blank topic for ${preset.id}/${lang.code}", copy.topic.isNotBlank())
                }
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

    @Test
    fun `Phase 2 offer stamps text scales and 6 value templates work properly`() {
        assertTrue(OfferStampPresets.all.size >= 8)
        assertEquals(3, PosterTextScale.entries.size)
        assertEquals(0.88f, PosterTextScale.COMPACT.multiplier, 0.001f)
        assertEquals(1.0f, PosterTextScale.STANDARD.multiplier, 0.001f)
        assertEquals(1.15f, PosterTextScale.LARGE_BOLD.multiplier, 0.001f)

        val expectedNewIds = listOf(
            "flash_sale_offer",
            "digital_visiting_card",
            "shubh_vivah_invite",
            "griha_pravesh_muhurat",
            "staff_hiring_poster",
            "customer_thank_you"
        )
        expectedNewIds.forEach { id ->
            val t = TemplateCatalog.findById(id)
            assertEquals(id, t.id)
        }

        val stampedDraft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("flash_sale_offer"),
            language = StudioLanguage.HINDI,
            savedName = "सुपर मार्ट",
            savedPhone = "+91 9811122233",
            savedAddress = "मेन रोड",
            savedLogoUri = null,
            isProUnlocked = true
        ).copy(offerStamp = "50% छूट", textScale = PosterTextScale.LARGE_BOLD)

        val caption = com.example.export.PosterBitmapRenderer.buildShareCaption(stampedDraft)
        assertTrue(caption.contains("50% छूट"))
        assertTrue(caption.contains("सुपर मार्ट"))
    }

    @Test
    fun `SubscriptionCatalog quotes all 4 paid tiers across 1m 3m 1y and attaches 3-month renewal rules`() {
        val fixedCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 1, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fixedNow = fixedCal.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L

        assertEquals(4, SubscriptionPlanTier.paidTiers.size)

        // 1. 5-Day Ultimate Trial (₹99 today -> renews into 3M Pro Ultimate ₹407)
        val trial = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.TRIAL_297, BillingCycle.ONE_MONTH)
        assertEquals(407, trial.totalPayableInr)
        assertEquals(99, trial.dueTodayInr)
        assertEquals(BillingCycle.THREE_MONTHS, trial.effectiveCycle)
        assertTrue(trial.includedFeatures.first().startsWith("आज 5-Day Trial ₹99"))

        // 2. Starter (₹129/mo, ₹269/3m, ₹899/1y)
        assertEquals(129, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(269, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS).totalPayableInr)
        val starterYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_YEAR)
        assertEquals(899, starterYearly.totalPayableInr)
        assertEquals("₹75/माह", starterYearly.effectiveMonthlyLabel)

        // 3. Standard (₹159/mo, ₹328/3m, ₹1,099/1y)
        assertEquals(159, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(328, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS).totalPayableInr)
        val stdYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR)
        assertEquals(1099, stdYearly.totalPayableInr)
        assertEquals("₹92/माह", stdYearly.effectiveMonthlyLabel)
        assertEquals("₹1,099", SubscriptionCatalog.formatInr(stdYearly.totalPayableInr))

        // 4. Pro Ultimate (₹199/mo, ₹407/3m, ₹1,399/1y)
        assertEquals(199, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(407, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.THREE_MONTHS).totalPayableInr)
        val proYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR)
        assertEquals(1399, proYearly.totalPayableInr)
        assertEquals("₹117/माह", proYearly.effectiveMonthlyLabel)
        assertEquals("₹1,399", SubscriptionCatalog.formatInr(proYearly.totalPayableInr))

        // Duration Switcher labels (+30 / +90 / +365 days)
        assertEquals("1 महीना", BillingCycle.ONE_MONTH.label)
        assertEquals("3 महीने", BillingCycle.THREE_MONTHS.label)
        assertEquals("1 साल", BillingCycle.ONE_YEAR.label)
        assertEquals(30, BillingCycle.ONE_MONTH.days)
        assertEquals(90, BillingCycle.THREE_MONTHS.days)
        assertEquals(365, BillingCycle.ONE_YEAR.days)

        assertEquals(
            fixedNow + 30L * dayMs,
            SubscriptionCatalog.computeAutoPayStartMillis(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH, fixedNow)
        )
        assertEquals(
            fixedNow + 90L * dayMs,
            SubscriptionCatalog.computeAutoPayStartMillis(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS, fixedNow)
        )
        assertEquals(
            fixedNow + 365L * dayMs,
            SubscriptionCatalog.computeAutoPayStartMillis(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR, fixedNow)
        )

        val trialActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.TRIAL_297,
            selectedCycle = BillingCycle.ONE_MONTH,
            nowMillis = fixedNow
        )
        assertTrue(trialActive.autoPayEnabled)
        assertTrue(trialActive.autoVerified)
        assertTrue(trialActive.mandateReference.startsWith("UB-UPI-TRIAL-"))
        assertEquals(com.example.model.MerchantUpiConfig.PAYMENT_PROVIDER, trialActive.mandateProvider)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, trialActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, trialActive.renewalCycle)
        assertEquals(407, trialActive.renewalAmountInr)
        assertTrue(trialActive.isProAccessActive(fixedNow))
        val expectedTrialEnd = fixedNow + 5L * dayMs
        assertEquals(expectedTrialEnd, trialActive.autoPayStartOrNextDateMillis)
        assertEquals(expectedTrialEnd, trialActive.trialEndMillis)
        assertEquals(fixedNow to expectedTrialEnd, SubscriptionCatalog.computeTrialWindow(fixedNow))
        assertTrue(SubscriptionCatalog.formatDate(SubscriptionCatalog.computePostTrialPlanEndMillis(expectedTrialEnd)).contains("2027"))

        val cancelledTrial = SubscriptionCatalog.cancelAutoPayKeepPeriod(trialActive)
        assertFalse(cancelledTrial.autoPayEnabled)
        assertEquals(0L, cancelledTrial.autoPayStartOrNextDateMillis)
        assertEquals(trialActive.currentPeriodEndMillis, cancelledTrial.currentPeriodEndMillis)
        assertEquals(trialActive.mandateReference, cancelledTrial.mandateReference)
        assertTrue(cancelledTrial.isProAccessActive(fixedNow + 2L * dayMs))
        assertFalse(cancelledTrial.isProAccessActive(trialActive.currentPeriodEndMillis + 1000L))

        val starterActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.STARTER,
            selectedCycle = BillingCycle.ONE_MONTH,
            nowMillis = fixedNow
        )
        assertTrue(starterActive.isProAccessActive(fixedNow))
        assertFalse(starterActive.isAdFreeActive(fixedNow))
        assertEquals(SubscriptionPlanTier.STARTER, starterActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, starterActive.renewalCycle)
        assertEquals(269, starterActive.renewalAmountInr)

        val standardActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.STANDARD,
            selectedCycle = BillingCycle.ONE_YEAR,
            nowMillis = fixedNow
        )
        assertTrue(standardActive.isAdFreeActive(fixedNow))
        assertEquals(SubscriptionPlanTier.STANDARD, standardActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, standardActive.renewalCycle)
        assertEquals(328, standardActive.renewalAmountInr)

        val proActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            selectedCycle = BillingCycle.THREE_MONTHS,
            nowMillis = fixedNow
        )
        assertTrue(proActive.isAdFreeActive(fixedNow))
        assertTrue(proActive.autoPayEnabled)
        assertTrue(proActive.autoVerified)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, proActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, proActive.renewalCycle)
        assertEquals(407, proActive.renewalAmountInr)
        assertTrue(SubscriptionCatalog.formatDate(proActive.autoPayStartOrNextDateMillis).contains("2027"))
    }

    @Test
    fun `buildBulkPosterItems generates 3 to 10 localized branded drafts and caps at 10`() {
        val customPrimary = BrandColorPresets.parseHexColorOrNull("#7C3AED")!!
        val customSecondary = BrandColorPresets.parseHexColorOrNull("#F59E0B")!!
        val kit = BrandKitProfile(
            brandName = "Annapurna Sweets",
            phone = "+91 9811122233",
            addressOrTagline = "Station Road, Patna",
            primaryColorArgb = customPrimary,
            secondaryColorArgb = customSecondary,
            preferredFontStyle = PosterFontStyle.MODERN_BOLD,
            logoPlaceholderIcon = BrandLogoPlaceholderIcon.DIYA,
            useLogoPlaceholderWhenEmpty = true
        )

        val requestedIds = listOf(
            "diwali", "holi", "ganesh_chaturthi", "navratri", "makar_sankranti",
            "eid_ul_fitr", "christmas", "chhath_puja", "raksha_bandhan", "janmashtami",
            "dhanteras", "bhai_dooj" // 12 requested -> should cap cleanly at 10
        )

        val items = buildBulkPosterItems(
            presetIds = requestedIds,
            language = StudioLanguage.HINDI,
            brandKit = kit,
            applyBrandKit = true,
            aspectRatio = PosterAspectRatio.SQUARE,
            showWatermark = false,
            savedName = "",
            savedPhone = "",
            savedAddress = "",
            savedLogoUri = null
        )

        assertEquals(10, items.size)
        items.forEach { item ->
            assertEquals("Annapurna Sweets", item.draft.ownerOrShopName)
            assertEquals("+91 9811122233", item.draft.phone)
            assertEquals("Station Road, Patna", item.draft.addressOrTagline)
            assertEquals(customPrimary, item.draft.customPrimaryColorArgb)
            assertEquals(customSecondary, item.draft.customSecondaryColorArgb)
            assertEquals(PosterFontStyle.MODERN_BOLD, item.draft.fontStyle)
            assertTrue(item.draft.isBrandKitApplied)
            assertEquals("AS", item.draft.logoPlaceholderLabel)
            assertEquals(BrandLogoPlaceholderIcon.DIYA, item.draft.logoPlaceholderIcon)
            assertFalse(item.draft.showWatermark)
        }
    }

    @Test
    fun `AutoPaySubscriptionManager defaults to 3-month cycle and silently rolls over expired periods`() {
        val fixedCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 1, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fixedNow = fixedCal.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L

        assertEquals(BillingCycle.THREE_MONTHS, com.example.billing.AutoPaySubscriptionManager.defaultBillingCycle)
        assertEquals(BillingCycle.THREE_MONTHS, BillingCycle.fromId(null))

        // Direct Starter initiates with 3-month default cycle (₹269)
        val directStarter = com.example.billing.AutoPaySubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.STARTER,
            nowMillis = fixedNow
        )
        assertEquals(BillingCycle.THREE_MONTHS, directStarter.billingCycle)
        assertEquals(269, directStarter.renewalAmountInr)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(directStarter))

        // 5-Day Ultimate Trial (₹99) silently rolls into 3-month Pro Ultimate (₹407) once 5 days complete
        val trial = com.example.billing.AutoPaySubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.TRIAL_297,
            nowMillis = fixedNow
        )
        val beforeExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(trial, fixedNow + 2L * dayMs)
        assertFalse(beforeExpiry.didRollover)

        val afterTrialExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(trial, fixedNow + 6L * dayMs)
        assertTrue(afterTrialExpiry.didRollover)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, afterTrialExpiry.state.activeTier)
        assertEquals(BillingCycle.THREE_MONTHS, afterTrialExpiry.state.billingCycle)
        assertEquals(407, afterTrialExpiry.state.renewalAmountInr)
        assertTrue(afterTrialExpiry.state.isAdFreeActive(fixedNow + 6L * dayMs))
        assertTrue(afterTrialExpiry.state.hasBulkCreateAccess(fixedNow + 6L * dayMs))

        // Cancelled mandate never rolls over silently, while resume restores 3M renewal
        val cancelled = com.example.billing.AutoPaySubscriptionManager.cancelRecurringMandate(trial)
        assertEquals(com.example.billing.MandateStatus.CANCELLED, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(cancelled))
        val afterCancelExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(cancelled, fixedNow + 6L * dayMs)
        assertFalse(afterCancelExpiry.didRollover)

        val resumed = com.example.billing.AutoPaySubscriptionManager.resumeRecurringMandate(cancelled, fixedNow + 2L * dayMs)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(resumed))
        assertEquals(407, resumed.renewalAmountInr)
    }

    @Test
    fun `SubscriptionManager resolves 129 159 199 mandate specs and builds persistent mandate records`() {
        val fixedNow = 1_793_527_200_000L

        val starterSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.STARTER)
        assertEquals(129, starterSpec.baseMonthlyRateInr)
        assertEquals(269, starterSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, starterSpec.renewalCycle)

        val standardSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.STANDARD)
        assertEquals(159, standardSpec.baseMonthlyRateInr)
        assertEquals(328, standardSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, standardSpec.renewalCycle)

        val proSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.PRO_BUNDLE)
        assertEquals(199, proSpec.baseMonthlyRateInr)
        assertEquals(407, proSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, proSpec.renewalCycle)

        val trialSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.TRIAL_297)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, trialSpec.renewalTier)
        assertEquals(407, trialSpec.renewalAmountInr)

        val state = com.example.billing.SubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            nowMillis = fixedNow
        )
        val record = com.example.billing.SubscriptionManager.buildMandateRecord(state)
        assertTrue(record != null)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, record!!.activatedTier)
        assertEquals(199, record.baseMonthlyRateInr)
        assertEquals(407, record.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, record.renewalCycle)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, record.status)
    }

    @Test
    fun `MerchantUpiConfig uses Dodo Payments merchant identity and resolves INR and USD quotes accurately`() {
        assertEquals("", com.example.model.MerchantUpiConfig.LOCKED_UPI_ID)
        assertEquals("Sudhir Singh (UtsavBhasha Studio)", com.example.model.MerchantUpiConfig.LOCKED_MERCHANT_NAME)
        assertEquals("Dodo Payments", com.example.model.MerchantUpiConfig.PAYMENT_PROVIDER)

        assertEquals(99, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS))
        assertEquals(129, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH))
        assertEquals(269, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS))
        assertEquals(899, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STARTER, BillingCycle.ONE_YEAR))
        assertEquals(159, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_MONTH))
        assertEquals(328, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS))
        assertEquals(1099, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR))
        assertEquals(407, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.THREE_MONTHS))
        assertEquals(1399, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR))

        assertEquals(299, com.example.model.MerchantUpiConfig.lockedPayableAmountUsdCents(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS))
        assertEquals(399, com.example.model.MerchantUpiConfig.lockedPayableAmountUsdCents(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH))
        assertEquals(5999, com.example.model.MerchantUpiConfig.lockedPayableAmountUsdCents(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR))

        assertEquals(
            com.example.model.UpiPaymentCallbackStatus.SUCCESS,
            com.example.model.MerchantUpiConfig.parseUpiResponseStatus("txnId=123&responseCode=00&Status=SUCCESS&txnRef=UBSTD123")
        )
        assertEquals(
            com.example.model.UpiPaymentCallbackStatus.SUBMITTED,
            com.example.model.MerchantUpiConfig.parseUpiResponseStatus("Status=SUBMITTED&txnRef=UBSTD123")
        )
        assertEquals(
            com.example.model.UpiPaymentCallbackStatus.FAILURE,
            com.example.model.MerchantUpiConfig.parseUpiResponseStatus("txnId=123&responseCode=ZM&Status=FAILURE")
        )
        assertEquals(
            com.example.model.UpiPaymentCallbackStatus.CANCELLED,
            com.example.model.MerchantUpiConfig.parseUpiResponseStatus(null)
        )
    }

    @Test
    fun `CompliancePolicies exposes complete PG disclosures without wrong personal UPI details`() {
        val docs = listOf(
            com.example.model.CompliancePolicies.privacyPolicy(),
            com.example.model.CompliancePolicies.termsOfUse(region = PricingRegion.INDIA_INR),
            com.example.model.CompliancePolicies.refundAndCancellation(),
            com.example.model.CompliancePolicies.digitalDeliveryPolicy(),
            com.example.model.CompliancePolicies.contactAndSupport()
        )
        assertEquals(5, docs.size)
        docs.forEach { doc ->
            assertTrue(doc.title.isNotBlank())
            assertTrue(doc.body.contains("Sudhir Singh (UtsavBhasha Studio)"))
            assertTrue(doc.body.contains("sudhirsinghmiholiya@gmail.com"))
            assertTrue(doc.body.contains("UtsavBhasha Studio"))
            assertFalse(doc.body.contains("Auto-Pay", ignoreCase = true))
            assertFalse(doc.body.contains("PRAVENDRA", ignoreCase = true))
            assertFalse(doc.body.contains("9454174724"))
        }

        val privacy = docs[0].body
        assertTrue(privacy.contains("Dodo Payments"))

        val termsInr = docs[1].body
        listOf("₹99", "₹129", "₹159", "₹199", "₹269", "₹328", "₹407", "₹899", "₹1,099", "₹1,399").forEach { rate ->
            assertTrue("Missing rate $rate in India Terms", termsInr.contains(rate))
        }
        assertFalse("India Terms must not expose USD prices", termsInr.contains("$59.99"))
        assertFalse("India Terms must not expose USD prices", termsInr.contains("$2.99"))

        val refund = docs[2].body
        assertTrue(refund.contains("NON-REFUNDABLE"))
        assertTrue(refund.contains("NO cancel button"))
        assertTrue(refund.contains("Dodo Payments"))

        val delivery = docs[3].body
        assertTrue(delivery.contains("No Physical Shipping"))
    }

    @Test
    fun `expanded 83 templates include engagement, wedding, anniversary, bhakti, all festivals, shop types, calendar and CTA`() {
        val ids = TemplateCatalog.allTemplates.map { it.id }.toSet()
        assertEquals(83, ids.size)

        listOf(
            "engagement_ring_invite",
            "shubh_vivah_invite",
            "wedding_haldi_sangeet",
            "anniversary_party_invite",
            "anniversary_romantic_wish",
            "birthday_party_invite",
            "namkaran_mundan_invite",
            "satyanarayan_katha_invite",
            "mahadev_bhakti_morning",
            "krishna_bhakti_wish",
            "hanuman_mangalwar_wish",
            "ganesh_budhwar_wish",
            "business_suvichar_quote",
            "shradhanjali_tribute",
            "congratulations_success",
            "pongal",
            "lohri",
            "hanuman_jayanti",
            "happy_new_year"
        ).forEach { expectedId ->
            assertTrue("Missing template $expectedId", expectedId in ids)
        }

        com.example.model.ShopBusinessType.entries.forEach { shopType ->
            assertEquals(shopType.suggestedTemplateId, TemplateCatalog.findById(shopType.suggestedTemplateId).id)
            assertTrue(shopType.suggestedOfferStamp.isNotBlank())
            assertTrue(shopType.suggestedCta.isNotBlank())
        }

        assertTrue(com.example.model.CallToActionPresets.all.size >= 6)

        for (month in 0..11) {
            val items = com.example.data.UpcomingFestivalCalendar.occasionsFor(StudioLanguage.HINDI, month)
            assertTrue("Empty occasions for month $month", items.isNotEmpty())
            items.forEach { item ->
                assertEquals(item.templateId, TemplateCatalog.findById(item.templateId).id)
                assertTrue(item.tag.isNotBlank())
            }
        }
        StudioLanguage.entries.forEach { lang ->
            val items = com.example.data.UpcomingFestivalCalendar.occasionsFor(lang, Calendar.APRIL)
            assertTrue("Empty April occasions for ${lang.code}", items.isNotEmpty())
            items.forEach { item ->
                assertTrue("Blank title for ${lang.code}/${item.templateId}", item.title.isNotBlank())
                assertTrue("Blank tag for ${lang.code}/${item.templateId}", item.tag.isNotBlank())
            }
        }

        val ctaDraft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("engagement_ring_invite"),
            language = StudioLanguage.HINDI,
            savedName = "शर्मा परिवार",
            savedPhone = "+91 9876500000",
            savedAddress = "लखनऊ",
            savedLogoUri = null,
            isProUnlocked = true
        ).copy(ctaBannerText = "WhatsApp पर RSVP भेजें 📱")

        val caption = com.example.export.PosterBitmapRenderer.buildShareCaption(ctaDraft)
        assertTrue(caption.contains("WhatsApp पर RSVP भेजें 📱"))
        assertTrue(caption.contains("शर्मा परिवार"))
    }

    @Test
    fun `tier entitlements differentiate Free, Starter, Standard, Pro Ultimate, and Trial cleanly`() {
        val fixedNow = 1_793_527_200_000L

        // Free Mode: engaging daily baseline (1 brand kit, 3 drafts, banner ad + watermark, no bulk/custom)
        val freeState = com.example.model.ActiveSubscriptionState()
        assertFalse(freeState.isProAccessActive(fixedNow))
        assertFalse(freeState.isAdFreeActive(fixedNow))
        assertFalse(freeState.hasMultiBrandSwitcherAccess(fixedNow))
        assertEquals(1, freeState.maxBrandProfilesAllowed(fixedNow))
        assertEquals(3, freeState.maxSavedDraftsAllowed(fixedNow))
        assertFalse(freeState.hasBulkCreateAccess(fixedNow))
        assertFalse(freeState.hasCustomUltraHdAccess(fixedNow))

        // Starter: watermark-free HD, keeps bottom banner ad, 1 brand profile, 10 drafts
        val starterState = SubscriptionCatalog.activateSubscription(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS, fixedNow)
        assertTrue(starterState.isProAccessActive(fixedNow))
        assertFalse(starterState.isAdFreeActive(fixedNow))
        assertFalse(starterState.hasMultiBrandSwitcherAccess(fixedNow))
        assertEquals(1, starterState.maxBrandProfilesAllowed(fixedNow))
        assertEquals(10, starterState.maxSavedDraftsAllowed(fixedNow))
        assertFalse(starterState.hasBulkCreateAccess(fixedNow))
        assertFalse(starterState.hasCustomUltraHdAccess(fixedNow))

        // Standard: 100% Ad-Free + 4-Shop Brand Kit Switcher + Unlimited Drafts
        val standardState = SubscriptionCatalog.activateSubscription(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS, fixedNow)
        assertTrue(standardState.isProAccessActive(fixedNow))
        assertTrue(standardState.isAdFreeActive(fixedNow))
        assertTrue(standardState.hasMultiBrandSwitcherAccess(fixedNow))
        assertEquals(4, standardState.maxBrandProfilesAllowed(fixedNow))
        assertEquals(Int.MAX_VALUE, standardState.maxSavedDraftsAllowed(fixedNow))
        assertFalse(standardState.hasBulkCreateAccess(fixedNow))
        assertFalse(standardState.hasCustomUltraHdAccess(fixedNow))

        // Pro Ultimate & 5-Day Trial: everything + Bulk Create + Custom 2160px HD
        listOf(SubscriptionPlanTier.PRO_BUNDLE, SubscriptionPlanTier.TRIAL_297).forEach { proTier ->
            val state = SubscriptionCatalog.activateSubscription(proTier, BillingCycle.THREE_MONTHS, fixedNow)
            assertTrue(state.isProAccessActive(fixedNow))
            assertTrue(state.isAdFreeActive(fixedNow))
            assertTrue(state.hasMultiBrandSwitcherAccess(fixedNow))
            assertEquals(4, state.maxBrandProfilesAllowed(fixedNow))
            assertEquals(Int.MAX_VALUE, state.maxSavedDraftsAllowed(fixedNow))
            assertTrue(state.hasBulkCreateAccess(fixedNow))
            assertTrue(state.hasCustomUltraHdAccess(fixedNow))
        }
    }

    @Test
    fun `all plans expose transparent status badges and cycle-specific feature lists across 1M 3M 1Y`() {
        val freeQuote = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.FREE, BillingCycle.ONE_MONTH)
        assertEquals(4, freeQuote.includedFeatures.size)
        assertTrue(freeQuote.watermarkStatusLabel.isNotBlank())
        assertTrue(freeQuote.adStatusLabel.contains("बैनर ऐड"))
        assertTrue(freeQuote.keyHighlightLabel.contains("1 प्रोफ़ाइल"))

        listOf(
            SubscriptionPlanTier.STARTER,
            SubscriptionPlanTier.STANDARD,
            SubscriptionPlanTier.PRO_BUNDLE
        ).forEach { tier ->
            val q1m = SubscriptionCatalog.quoteFor(tier, BillingCycle.ONE_MONTH)
            val q3m = SubscriptionCatalog.quoteFor(tier, BillingCycle.THREE_MONTHS)
            val q1y = SubscriptionCatalog.quoteFor(tier, BillingCycle.ONE_YEAR)

            assertEquals(4, q1m.includedFeatures.size)
            assertEquals(4, q3m.includedFeatures.size)
            assertEquals(4, q1y.includedFeatures.size)

            assertTrue(q1m.includedFeatures.first().contains("30 दिन"))
            assertTrue(q3m.includedFeatures.first().contains("90 दिन"))
            assertTrue(q1y.includedFeatures.first().contains("365 दिन"))

            assertNotEquals(q1m.includedFeatures.first(), q3m.includedFeatures.first())
            assertNotEquals(q3m.includedFeatures.first(), q1y.includedFeatures.first())

            listOf(q1m, q3m, q1y).forEach { quote ->
                assertTrue(quote.watermarkStatusLabel.isNotBlank())
                assertTrue(quote.adStatusLabel.isNotBlank())
                assertTrue(quote.keyHighlightLabel.isNotBlank())
                if (tier == SubscriptionPlanTier.STARTER) {
                    assertTrue(quote.adStatusLabel.contains("बैनर ऐड"))
                } else {
                    assertTrue(quote.adStatusLabel.contains("Ad-Free"))
                }
            }
        }
    }

    @Test
    fun `OccasionReminderScheduler rotates curated invitation birthday festival and shop reminders`() {
        val seenIds = mutableSetOf<Int>()
        for (idx in 0..5) {
            val copy = com.example.billing.OccasionReminderScheduler.pickReminderMessage(idx)
            assertTrue(copy.title.isNotBlank())
            assertTrue(copy.body.isNotBlank())
            assertEquals(copy.templateId, TemplateCatalog.findById(copy.templateId).id)
            seenIds.add(copy.id)
        }
        assertEquals(6, seenIds.size)
        assertEquals(
            com.example.billing.OccasionReminderScheduler.pickReminderMessage(0),
            com.example.billing.OccasionReminderScheduler.pickReminderMessage(6)
        )
    }

    @Test
    fun `FirestoreUserSyncRepository safeDocId and cloud document mappings maintain rules parity`() {
        val idPattern = Regex("^[a-zA-Z0-9_-]+$")
        val hindiDocId = com.example.data.FirestoreUserSyncRepository.safeDocId("श्री गणेश स्वीट्स", "shop")
        val spacedDocId = com.example.data.FirestoreUserSyncRepository.safeDocId("Annapurna Sweets & Mart!", "shop")
        val draftDocId = com.example.data.FirestoreUserSyncRepository.safeDocId("draft/123:abc", "draft")
        assertTrue(idPattern.matches(hindiDocId))
        assertTrue(idPattern.matches(spacedDocId))
        assertTrue(idPattern.matches(draftDocId))
        assertTrue(hindiDocId.startsWith("shop_"))
        assertTrue(draftDocId.startsWith("draft_"))

        val userDoc = com.example.data.UserAccountDoc(
            id = "uid_1",
            userId = "uid_1",
            displayName = "Pravendra",
            email = "test@example.com",
            phoneNumber = "+91 9876543210",
            shopName = "Utsav Sweets",
            preferredLanguage = "hi",
            activeTierId = SubscriptionPlanTier.PRO_BUNDLE.id,
            billingCycleId = BillingCycle.THREE_MONTHS.id,
            periodEndMillis = Long.MAX_VALUE / 2,
            renewalTierId = SubscriptionPlanTier.PRO_BUNDLE.id,
            renewalAmountInr = 407L,
            mandateActive = true,
            mandateReference = "UB-UPI-PRO-1"
        )
        val sub = userDoc.toActiveSubscriptionState()
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, sub.activeTier)
        assertEquals(BillingCycle.THREE_MONTHS, sub.billingCycle)
        assertEquals(407, sub.renewalAmountInr)
        assertTrue(sub.autoPayEnabled)

        val brandDoc = com.example.data.CloudBrandProfileDoc(
            id = spacedDocId,
            userId = "uid_1",
            brandName = "Annapurna Sweets",
            phone = "+91 9811122233",
            addressOrTagline = "Patna",
            preferredFontStyleId = PosterFontStyle.MODERN_BOLD.id,
            logoPlaceholderIconId = BrandLogoPlaceholderIcon.DIYA.id,
            usePlaceholderLogo = true
        )
        val brand = brandDoc.toBrandKitProfile()
        assertEquals("Annapurna Sweets", brand.brandName)
        assertEquals(PosterFontStyle.MODERN_BOLD, brand.preferredFontStyle)
        assertEquals(BrandLogoPlaceholderIcon.DIYA, brand.logoPlaceholderIcon)

        val draftDoc = com.example.data.CloudPosterDraftDoc(
            id = "draft_1",
            userId = "uid_1",
            savedTitle = "Diwali Sale",
            templateId = "diwali",
            categoryId = TemplateCategory.FESTIVALS.id,
            languageCode = "hi",
            title = "शुभ दीपावली",
            message = "हार्दिक शुभकामनाएं",
            brandKitApplied = true
        )
        val saved = draftDoc.toSavedPosterDraft()
        assertEquals("draft_1", saved.draftId)
        assertEquals("Diwali Sale", saved.savedTitle)
        assertTrue(saved.draft.isBrandKitApplied)
        assertEquals("शुभ दीपावली", saved.draft.title)
    }

    @Test
    fun `global languages RTL support, 8 global templates, QR URLs, canvas transforms, and video dimensions work properly`() {
        val globalCodes = listOf(
            "en", "es", "ar", "fr", "pt", "id", "de", "it",
            "ru", "tr", "zh", "ja", "ko", "ms", "th", "vi"
        )
        globalCodes.forEach { code ->
            val lang = StudioLanguage.fromCode(code)
            assertEquals(code, lang.code)
            assertTrue(lang.isInternational)
            assertEquals(code == "ar", lang.isRtl)
            val strings = lang.uiStrings()
            assertTrue(strings.tagline.isNotBlank())
            assertTrue(strings.appTitle.isNotBlank())
            assertTrue(strings.customizeAction.isNotBlank())
            assertTrue(strings.shareWhatsapp.isNotBlank())
            assertEquals(code, com.example.i18n.LanguageManager.localeFor(lang).language)
            assertTrue(com.example.i18n.LanguageManager.fontKeyFor(lang).isNotBlank())
            assertTrue(com.example.i18n.LanguageManager.fontResFor(lang) != 0)
        }
        assertEquals("noto_sans_arabic", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.ARABIC))
        assertEquals(R.font.noto_sans_arabic, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.ARABIC))
        assertEquals("noto_sans_jp", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.JAPANESE))
        assertEquals(R.font.noto_sans_jp, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.JAPANESE))
        assertEquals("noto_sans_kr", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.KOREAN))
        assertEquals(R.font.noto_sans_kr, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.KOREAN))
        assertEquals("noto_sans_sc", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.CHINESE))
        assertEquals(R.font.noto_sans_sc, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.CHINESE))
        assertEquals("noto_sans_thai", com.example.i18n.LanguageManager.fontKeyFor(StudioLanguage.THAI))
        assertEquals(R.font.noto_sans_thai, com.example.i18n.LanguageManager.fontResFor(StudioLanguage.THAI))

        val globalTemplates = TemplateCatalog.searchAndFilter("", GalleryFilterCategory.GLOBAL, StudioLanguage.ENGLISH)
        val expectedGlobalIds = listOf(
            "global_black_friday_sale",
            "global_cyber_monday_deal",
            "global_valentines_special",
            "global_restaurant_menu",
            "global_real_estate_listing",
            "global_gym_fitness_join",
            "global_salon_spa_luxury",
            "global_new_year_gala"
        )
        assertEquals(8, globalTemplates.size)
        val foundIds = globalTemplates.map { it.id }.toSet()
        expectedGlobalIds.forEach { id ->
            assertTrue("Missing global template $id", id in foundIds)
            val template = TemplateCatalog.findById(id)
            StudioLanguage.internationalLanguages.forEach { intlLang ->
                assertTrue("Empty title for $id/${intlLang.code}", template.copyFor(intlLang).title.isNotBlank())
            }
        }

        assertEquals("https://wa.me/919876543210", com.example.export.QrCodeGenerator.buildWhatsappQrUrl("+91 98765 43210"))
        assertEquals("https://wa.me/919876543210", com.example.export.QrCodeGenerator.buildWhatsappQrUrl("9876543210"))
        assertEquals("https://wa.me/14155550199", com.example.export.QrCodeGenerator.buildWhatsappQrUrl("+1 415 555 0199"))
        assertEquals("https://wa.me/", com.example.export.QrCodeGenerator.buildWhatsappQrUrl("123"))

        val baseDraft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("global_black_friday_sale"),
            language = StudioLanguage.ENGLISH,
            savedName = "Global Mart",
            savedPhone = "9876543210",
            savedAddress = "NYC",
            savedLogoUri = null,
            isProUnlocked = true
        ).copy(
            photoUri = "content://photo/orig.jpg",
            photoRemovedBgUri = "file:///cache/cutout.png"
        ).clampedWithTransforms(
            photoX = 1.5f,
            photoY = -2.0f,
            zoom = 5.0f,
            qrX = -1.2f,
            qrY = 0.9f,
            qrSizeScale = 3.0f
        )
        assertEquals("file:///cache/cutout.png", baseDraft.effectivePhotoUri())
        assertEquals(0.42f, baseDraft.photoOffsetX, 0.0001f)
        assertEquals(-0.42f, baseDraft.photoOffsetY, 0.0001f)
        assertEquals(2.25f, baseDraft.photoZoom, 0.0001f)
        assertEquals(-0.42f, baseDraft.qrOffsetX, 0.0001f)
        assertEquals(0.42f, baseDraft.qrOffsetY, 0.0001f)
        assertEquals(1.8f, baseDraft.qrScale, 0.0001f)
        assertEquals(
            "content://photo/orig.jpg",
            baseDraft.copy(photoRemovedBgUri = null).effectivePhotoUri()
        )

        assertEquals(
            com.example.model.PosterAnimationStyle.CONFETTI_CELEBRATION,
            com.example.model.PosterAnimationStyle.fromId("confetti")
        )
        assertEquals(
            com.example.model.PosterAnimationStyle.NONE,
            com.example.model.PosterAnimationStyle.fromId("unknown")
        )

        listOf(
            1080 to 1080,
            1080 to 1350,
            1080 to 1920,
            1920 to 1080,
            512 to 2160
        ).forEach { (rawW, rawH) ->
            val (w, h) = com.example.export.PosterVideoExporter.resolveEvenVideoDimensions(rawW, rawH)
            assertTrue("Width $w out of range", w in 512..1280)
            assertTrue("Height $h out of range", h in 512..1280)
            assertEquals("Width $w not multiple of 16", 0, w % 16)
            assertEquals("Height $h not multiple of 16", 0, h % 16)
        }
    }

    @Test
    fun `dual market Global USD pricing is half of 120yr competitors and routes strictly by country`() {
        // India & value-market countries stay on INR regardless of app UI language
        assertEquals(PricingRegion.INDIA_INR, PricingRegion.detectDefault("IN", StudioLanguage.ENGLISH))
        assertEquals(PricingRegion.INDIA_INR, PricingRegion.detectDefault("NP", StudioLanguage.ENGLISH))
        assertEquals(PricingRegion.INDIA_INR, PricingRegion.detectDefault("BD", StudioLanguage.BENGALI))
        assertEquals(PricingRegion.INDIA_INR, PricingRegion.detectDefault("ID", StudioLanguage.INDONESIAN))
        assertEquals(PricingRegion.INDIA_INR, PricingRegion.detectDefault("", StudioLanguage.HINDI))

        // Strong-currency countries strictly route to USD even if user browses in Hindi
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("US", StudioLanguage.ENGLISH))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("US", StudioLanguage.HINDI))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("GB", StudioLanguage.ENGLISH))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("AE", StudioLanguage.ARABIC))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("", StudioLanguage.ENGLISH))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("", StudioLanguage.SPANISH))
        assertEquals(PricingRegion.GLOBAL_USD, PricingRegion.detectDefault("", StudioLanguage.FRENCH))

        // Trial USD ($2.99 today -> $17.99 / 3M Pro Ultimate)
        val usdTrial = SubscriptionCatalog.quoteFor(
            SubscriptionPlanTier.TRIAL_297,
            BillingCycle.ONE_MONTH,
            PricingRegion.GLOBAL_USD
        )
        assertEquals(PricingRegion.GLOBAL_USD, usdTrial.pricingRegion)
        assertEquals(299, usdTrial.dueTodayUsdCents)
        assertEquals(1799, usdTrial.totalPayableUsdCents)
        assertEquals("$2.99 today", usdTrial.displayPrimaryPrice)

        // Starter USD ($3.99 / $8.99 / $24.99)
        assertEquals("$3.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        assertEquals("$8.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        assertEquals("$24.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_YEAR, PricingRegion.GLOBAL_USD).displayPrimaryPrice)

        // Standard USD ($5.99 / $12.99 / $39.99)
        assertEquals("$5.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_MONTH, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        assertEquals("$12.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        assertEquals("$39.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR, PricingRegion.GLOBAL_USD).displayPrimaryPrice)

        // Pro Ultimate USD ($7.99 / $17.99 / $59.99 — 2x cheaper than $120/yr competitors)
        assertEquals("$7.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_MONTH, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        assertEquals("$17.99", SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.THREE_MONTHS, PricingRegion.GLOBAL_USD).displayPrimaryPrice)
        val usdProYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR, PricingRegion.GLOBAL_USD)
        assertEquals("$59.99", usdProYearly.displayPrimaryPrice)
        assertEquals(5999, usdProYearly.totalPayableUsdCents)
        assertEquals("$5.00/mo", usdProYearly.effectiveMonthlyLabel)

        // Strict Single-Market Terms Isolation: Global USD Terms NEVER expose ₹ INR prices
        val usdTermsBody = com.example.model.CompliancePolicies.termsOfUse(region = PricingRegion.GLOBAL_USD).body
        listOf("$2.99", "$3.99", "$8.99", "$24.99", "$5.99", "$12.99", "$39.99", "$7.99", "$17.99", "$59.99").forEach { usdRate ->
            assertTrue("Missing USD rate $usdRate in Global Terms", usdTermsBody.contains(usdRate))
        }
        assertFalse("Global USD Terms must never expose INR symbol", usdTermsBody.contains("₹"))
    }

    @Test
    fun `unpaid or zero-expiry subscription never unlocks Pro and Dodo checkout URL resolves cleanly`() {
        val fixedNow = 1_793_527_200_000L
        assertFalse(
            com.example.model.ActiveSubscriptionState(
                activeTier = SubscriptionPlanTier.PRO_BUNDLE,
                currentPeriodEndMillis = 0L
            ).isProAccessActive(fixedNow)
        )
        assertFalse(
            com.example.model.ActiveSubscriptionState(
                activeTier = SubscriptionPlanTier.FREE,
                currentPeriodEndMillis = fixedNow + 86_400_000L
            ).isProAccessActive(fixedNow)
        )

        assertNull(
            com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
                configuredValue = "",
                tier = SubscriptionPlanTier.STANDARD,
                cycle = BillingCycle.THREE_MONTHS
            )
        )
        assertNull(
            com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
                configuredValue = "Dodo Payments",
                tier = SubscriptionPlanTier.STANDARD,
                cycle = BillingCycle.THREE_MONTHS
            )
        )
        assertNull(
            com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
                configuredValue = "sudhir@upi",
                tier = SubscriptionPlanTier.STANDARD,
                cycle = BillingCycle.THREE_MONTHS
            )
        )

        val singlePdt = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = "pdt_abc123",
            tier = SubscriptionPlanTier.TRIAL_297,
            cycle = BillingCycle.THREE_MONTHS,
            customerName = "Sudhir Singh",
            customerEmail = "test@example.com"
        )
        assertNotNull(singlePdt)
        assertTrue(singlePdt!!.startsWith("https://checkout.dodopayments.com/buy/pdt_abc123?"))
        assertTrue(singlePdt.contains("email=test%40example.com"))
        assertTrue(singlePdt.contains("metadata_plan=trial_297_3m"))

        val mapped = "trial:pdt_t1;starter:pdt_s1;standard:pdt_std1;pro:pdt_pro1"
        val stdUrl = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = mapped,
            tier = SubscriptionPlanTier.STANDARD,
            cycle = BillingCycle.ONE_YEAR
        )
        assertNotNull(stdUrl)
        assertTrue(stdUrl!!.startsWith("https://checkout.dodopayments.com/buy/pdt_std1?"))
        assertTrue(stdUrl.contains("metadata_plan=standard_1y"))

        val directUrl = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = "https://checkout.dodopayments.com/buy/pdc_collection99",
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            cycle = BillingCycle.THREE_MONTHS
        )
        assertNotNull(directUrl)
        assertTrue(directUrl!!.startsWith("https://checkout.dodopayments.com/buy/pdc_collection99?"))
    }

    @Test
    fun `multi-product rate card, designer frames, auto-contrast, weekly pack and UPI QR helpers work cleanly`() {
        // 1. Multi-Product Rate Card Presets & Draft filtering/serialization
        assertEquals(4, com.example.model.ProductRateCardPresets.all.size)
        com.example.model.ProductRateCardPresets.all.forEach { preset ->
            assertTrue("Preset ${preset.id} should have 2..4 items", preset.items.size in 2..4)
            preset.items.forEach { item ->
                assertTrue(item.name.isNotBlank())
                assertTrue(item.offerPrice.isNotBlank())
            }
        }

        val sampleDraft = TemplateCatalog.createDraftFromTemplate(
            template = TemplateCatalog.findById("flash_sale_offer"),
            language = StudioLanguage.HINDI,
            savedName = "Shubham Mart",
            savedPhone = "9876543210",
            savedAddress = "MG Road, Indore",
            savedLogoUri = null,
            isProUnlocked = true
        ).copy(
            productItems = listOf(
                com.example.model.ProductOfferItem("Kaju Katli 1kg", "₹1100", "₹849", null),
                com.example.model.ProductOfferItem(), // blank item should be ignored
                com.example.model.ProductOfferItem("Desi Ghee Laddu", "₹650", "₹499", "content://img/laddu.jpg"),
                com.example.model.ProductOfferItem("Gulab Jamun", "₹420", "₹349", null),
                com.example.model.ProductOfferItem("Dryfruit Box", "₹1499", "₹1099", null),
                com.example.model.ProductOfferItem("Extra 5th item", "₹99", "₹49", null) // capped at 4
            )
        )
        assertTrue(sampleDraft.hasProductCatalog())
        assertEquals(4, sampleDraft.activeProductItems().size)
        assertEquals("Dryfruit Box", sampleDraft.activeProductItems().last().name)
        assertEquals("content://img/laddu.jpg", sampleDraft.activeProductItems()[1].imageUri)

        // 2. Premium Designer Photo Shapes + Curated Remix Recipes
        assertEquals(
            com.example.model.PhotoShapeMode.ARCH_TEMPLE,
            com.example.model.PhotoShapeMode.fromId("arch_temple")
        )
        assertEquals(
            com.example.model.PhotoShapeMode.DIYA_GLOW,
            com.example.model.PhotoShapeMode.fromId("diya_glow")
        )
        assertTrue(
            com.example.ui.curatedRemixRecipes.any { it.photoShapeMode == com.example.model.PhotoShapeMode.ARCH_TEMPLE }
        )
        assertTrue(
            com.example.ui.curatedRemixRecipes.any { it.photoShapeMode == com.example.model.PhotoShapeMode.DIYA_GLOW }
        )

        // 3. Auto-Contrast Text Helper enforces readable contrast on both light and dark custom themes
        val badDarkOnDarkTheme = PosterThemes.all.first().copy(
            gradientStart = androidx.compose.ui.graphics.Color(0xFF140C1C),
            gradientEnd = androidx.compose.ui.graphics.Color(0xFF261233),
            titleColor = androidx.compose.ui.graphics.Color(0xFF1A1025),
            bodyColor = androidx.compose.ui.graphics.Color(0xFF22152E),
            isLightBackground = false
        )
        val fixedDarkTheme = com.example.model.PosterContrastHelper.resolveThemeWithContrast(badDarkOnDarkTheme)
        assertTrue(
            com.example.model.PosterContrastHelper.contrastRatio(
                fixedDarkTheme.titleColor,
                fixedDarkTheme.gradientStart
            ) >= 4.2f
        )

        val badLightOnWhiteTheme = PosterThemes.all.first().copy(
            gradientStart = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
            gradientEnd = androidx.compose.ui.graphics.Color(0xFFFFF8EC),
            titleColor = androidx.compose.ui.graphics.Color(0xFFFFFBEB),
            bodyColor = androidx.compose.ui.graphics.Color(0xFFFDF4E7),
            isLightBackground = true
        )
        val fixedLightTheme = com.example.model.PosterContrastHelper.resolveThemeWithContrast(badLightOnWhiteTheme)
        assertTrue(
            com.example.model.PosterContrastHelper.contrastRatio(
                fixedLightTheme.titleColor,
                fixedLightTheme.gradientStart
            ) >= 4.2f
        )

        // 4. 1-Tap Weekly 5-Poster Auto-Pack yields 5 valid, distinct IndianQuickPresets IDs
        val validPresetIds = com.example.ai.IndianQuickPresets.allPresets.map { it.id }.toSet()
        com.example.model.ShopBusinessType.entries.forEach { biz ->
            for (month in Calendar.JANUARY..Calendar.DECEMBER) {
                val packIds = com.example.data.UpcomingFestivalCalendar.buildWeeklyAutoPackIds(
                    businessType = biz,
                    monthZeroBased = month
                )
                assertEquals("Expected 5 pack items for $biz / month=$month", 5, packIds.size)
                assertEquals("Expected 5 distinct IDs for $biz / month=$month", 5, packIds.distinct().size)
                packIds.forEach { pid ->
                    assertTrue("Weekly pack ID $pid missing in IndianQuickPresets", pid in validPresetIds)
                }
            }
        }

        // 5. UPI Payment QR + Google Maps QR builders
        assertTrue(com.example.export.QrCodeGenerator.isValidUpiId("sharmakiranal@okicici"))
        assertTrue(com.example.export.QrCodeGenerator.isValidUpiId("9876543210@ybl"))
        assertFalse(com.example.export.QrCodeGenerator.isValidUpiId("not_a_upi_id"))
        assertFalse(com.example.export.QrCodeGenerator.isValidUpiId("@okaxis"))

        val upiUrl = com.example.export.QrCodeGenerator.buildUpiPaymentQrUrl(
            upiId = "sharma@okhdfcbank",
            payeeName = "Sharma Sweets",
            amountInr = "499",
            note = "Diwali Box"
        )
        assertTrue(upiUrl.startsWith("upi://pay?pa=sharma@okhdfcbank"))
        assertTrue(upiUrl.contains("pn=Sharma%20Sweets"))
        assertTrue(upiUrl.contains("cu=INR"))
        assertTrue(upiUrl.contains("am=499"))
        assertTrue(upiUrl.contains("tn=Diwali%20Box"))

        val mapsQueryUrl = com.example.export.QrCodeGenerator.buildGoogleMapsQrUrl("Main Market, Jaipur")
        assertTrue(mapsQueryUrl.startsWith("https://maps.google.com/?q="))
        assertTrue(mapsQueryUrl.contains("Jaipur"))
        assertEquals(
            "https://maps.app.goo.gl/xyz123",
            com.example.export.QrCodeGenerator.buildGoogleMapsQrUrl("https://maps.app.goo.gl/xyz123")
        )
    }

    @Test
    fun `admin dual-market pricing overrides, skip toggles, and feature audit match live entitlements`() {
        val base = com.example.model.AdminPricingOverrides.DEFAULT
        assertEquals("", base.encodeCompact())
        assertEquals(base, com.example.model.AdminPricingOverrides.decodeCompact(""))

        val modified = base
            .withTierHidden(SubscriptionPlanTier.STARTER, PricingRegion.GLOBAL_USD, hidden = true)
            .withInrTrialToday(49)
            .withInrPrice(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS, 389)
            .withInrPrice(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR, 999)
            .withUsdTrialTodayCents(199)
            .withUsdCentsPrice(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR, 4999)

        val encoded = modified.encodeCompact()
        val decoded = com.example.model.AdminPricingOverrides.decodeCompact(encoded)
        assertEquals(modified, decoded)

        // Skipped USD Starter does NOT hide INR Starter
        assertFalse(decoded.isTierVisible(SubscriptionPlanTier.STARTER, PricingRegion.GLOBAL_USD, freeTrialEnabled = true))
        assertTrue(decoded.isTierVisible(SubscriptionPlanTier.STARTER, PricingRegion.INDIA_INR, freeTrialEnabled = true))

        // Dynamic INR & USD quote overrides
        val inrTrialQuote = SubscriptionCatalog.quoteFor(
            SubscriptionPlanTier.TRIAL_297,
            BillingCycle.THREE_MONTHS,
            PricingRegion.INDIA_INR,
            decoded
        )
        assertEquals(49, inrTrialQuote.dueTodayInr)
        assertEquals(389, inrTrialQuote.totalPayableInr)
        assertEquals("₹49 आज", inrTrialQuote.displayPrimaryPrice)

        val inrStdYear = SubscriptionCatalog.quoteFor(
            SubscriptionPlanTier.STANDARD,
            BillingCycle.ONE_YEAR,
            PricingRegion.INDIA_INR,
            decoded
        )
        assertEquals(999, inrStdYear.totalPayableInr)
        assertEquals("₹999", inrStdYear.displayPrimaryPrice)

        val usdTrial = SubscriptionCatalog.quoteFor(
            SubscriptionPlanTier.TRIAL_297,
            BillingCycle.THREE_MONTHS,
            PricingRegion.GLOBAL_USD,
            decoded
        )
        assertEquals(199, usdTrial.dueTodayUsdCents)
        assertEquals("$1.99 today", usdTrial.displayPrimaryPrice)

        val usdProYear = SubscriptionCatalog.quoteFor(
            SubscriptionPlanTier.PRO_BUNDLE,
            BillingCycle.ONE_YEAR,
            PricingRegion.GLOBAL_USD,
            decoded
        )
        assertEquals(4999, usdProYear.totalPayableUsdCents)
        assertEquals("$49.99", usdProYear.displayPrimaryPrice)

        // Resetting only USD preserves INR overrides
        val resetUsdOnly = decoded.resetRegion(PricingRegion.GLOBAL_USD)
        assertTrue(resetUsdOnly.isTierVisible(SubscriptionPlanTier.STARTER, PricingRegion.GLOBAL_USD, freeTrialEnabled = true))
        assertEquals(999, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR, PricingRegion.INDIA_INR, resetUsdOnly).totalPayableInr)
        assertEquals(5999, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR, PricingRegion.GLOBAL_USD, resetUsdOnly).totalPayableUsdCents)

        // Feature Audit Checklist matches ActiveSubscriptionState entitlements for every tier
        val freeAudit = SubscriptionCatalog.auditChecklistFor(SubscriptionPlanTier.FREE).associateBy { it.label }
        assertFalse(freeAudit["Watermark-Free HD Export"]!!.isUnlocked)
        assertFalse(freeAudit["100% Ad-Free Studio"]!!.isUnlocked)
        assertFalse(freeAudit["Bulk Create & Weekly 5-Poster Pack"]!!.isUnlocked)

        val starterAudit = SubscriptionCatalog.auditChecklistFor(SubscriptionPlanTier.STARTER).associateBy { it.label }
        assertTrue(starterAudit["Watermark-Free HD Export"]!!.isUnlocked)
        assertFalse(starterAudit["100% Ad-Free Studio"]!!.isUnlocked)
        assertEquals("10 Drafts", starterAudit["Saved Poster Drafts Limit"]!!.detail)

        val standardAudit = SubscriptionCatalog.auditChecklistFor(SubscriptionPlanTier.STANDARD).associateBy { it.label }
        assertTrue(standardAudit["100% Ad-Free Studio"]!!.isUnlocked)
        assertTrue(standardAudit["Multi-Shop Brand Kit Switcher"]!!.isUnlocked)
        assertEquals("Unlimited", standardAudit["Saved Poster Drafts Limit"]!!.detail)
        assertFalse(standardAudit["Bulk Create & Weekly 5-Poster Pack"]!!.isUnlocked)

        val proAudit = SubscriptionCatalog.auditChecklistFor(SubscriptionPlanTier.PRO_BUNDLE).associateBy { it.label }
        assertTrue(proAudit["Bulk Create & Weekly 5-Poster Pack"]!!.isUnlocked)
        assertTrue(proAudit["Custom 2160px Print HD Export"]!!.isUnlocked)

        val trialAudit = SubscriptionCatalog.auditChecklistFor(SubscriptionPlanTier.TRIAL_297).associateBy { it.label }
        assertTrue(trialAudit["Bulk Create & Weekly 5-Poster Pack"]!!.isUnlocked)
        assertTrue(trialAudit["100% Ad-Free Studio"]!!.isUnlocked)
    }

    @Test
    fun `GlobalMarketMode enforces server-controlled region for users while preserving Admin preview`() {
        assertEquals(com.example.model.GlobalMarketMode.AUTO, com.example.model.GlobalMarketMode.fromId("auto"))
        assertEquals(com.example.model.GlobalMarketMode.INR_ONLY, com.example.model.GlobalMarketMode.fromId("INR_ONLY"))
        assertEquals(com.example.model.GlobalMarketMode.USD_ONLY, com.example.model.GlobalMarketMode.fromId("usd_only"))
        assertEquals(com.example.model.GlobalMarketMode.AUTO, com.example.model.GlobalMarketMode.fromId("unknown_mode"))

        val autoConfig = com.example.model.AdminGlobalConfigState(marketMode = "auto")
        assertEquals(
            PricingRegion.INDIA_INR,
            autoConfig.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.INDIA_INR,
                adminPreviewOverride = PricingRegion.GLOBAL_USD,
                isAdminVerified = false
            )
        )
        assertEquals(
            PricingRegion.GLOBAL_USD,
            autoConfig.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.GLOBAL_USD,
                adminPreviewOverride = null,
                isAdminVerified = false
            )
        )

        val inrLocked = com.example.model.AdminGlobalConfigState(marketMode = "inr_only")
        assertEquals(
            PricingRegion.INDIA_INR,
            inrLocked.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.GLOBAL_USD,
                adminPreviewOverride = PricingRegion.GLOBAL_USD,
                isAdminVerified = false
            )
        )
        // Verified Admin can still preview USD locally even when server mode is INR_ONLY
        assertEquals(
            PricingRegion.GLOBAL_USD,
            inrLocked.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.INDIA_INR,
                adminPreviewOverride = PricingRegion.GLOBAL_USD,
                isAdminVerified = true
            )
        )

        val usdLocked = com.example.model.AdminGlobalConfigState(marketMode = "usd_only")
        assertEquals(
            PricingRegion.GLOBAL_USD,
            usdLocked.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.INDIA_INR,
                adminPreviewOverride = null,
                isAdminVerified = false
            )
        )
        assertEquals(
            PricingRegion.INDIA_INR,
            usdLocked.resolveEffectivePricingRegion(
                deviceDetected = PricingRegion.GLOBAL_USD,
                adminPreviewOverride = PricingRegion.INDIA_INR,
                isAdminVerified = true
            )
        )
    }

    @Test
    fun `Dodo checkout attaches Firebase UID metadata and verifyUrl strictly requires safe HTTPS`() {
        val url = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = "trial:pdt_trl_1;starter:pdt_str_2;standard:pdt_std_3;pro:pdt_pro_4",
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            cycle = BillingCycle.ONE_YEAR,
            customerName = "Sudhir",
            customerEmail = "sudhir@example.com",
            customerUid = "uid_abc_123",
            pricingRegion = PricingRegion.GLOBAL_USD
        )!!
        assertTrue(url.startsWith("https://checkout.dodopayments.com/buy/pdt_pro_4"))
        assertTrue(url.contains("metadata_firebase_uid=uid_abc_123"))
        assertTrue(url.contains("metadata_tier=pro_bundle"))
        assertTrue(url.contains("metadata_cycle=1y"))
        assertTrue(url.contains("metadata_region=USD"))

        // Reject insecure http:// target links
        assertEquals(
            null,
            com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
                configuredValue = "http://insecure.example.com/pay",
                tier = SubscriptionPlanTier.STARTER,
                cycle = BillingCycle.ONE_MONTH
            )
        )

        assertTrue(
            com.example.model.MerchantUpiConfig.hasConfiguredTarget(
                "pdt_12345",
                SubscriptionPlanTier.STARTER
            )
        )
        assertFalse(
            com.example.model.MerchantUpiConfig.hasConfiguredTarget(
                "sudhir@upi",
                SubscriptionPlanTier.STARTER
            )
        )

        // verifyUrl extraFlagsJson round-trip and SSRF/HTTP rejection
        val validUrl = "https://asia-south1-utsavbhasha.cloudfunctions.net/verifyDodoPayment"
        val updated = com.example.model.AdminGlobalConfigState()
            .withDodoVerifyEndpointUrl(validUrl)
        assertEquals(validUrl, updated.dodoVerifyEndpointUrl())
        assertEquals("", updated.withDodoVerifyEndpointUrl("").dodoVerifyEndpointUrl())

        assertFalse(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl("http://example.com/verify"))
        assertFalse(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl("https://localhost/verify"))
        assertFalse(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl("https://127.0.0.1/verify"))
        assertFalse(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl("https://169.254.169.254/latest"))
        assertFalse(com.example.model.AdminGlobalConfigState.isValidVerifyEndpointUrl("https://user:pass@example.com/v"))
    }

    @Test
    fun `AdControlConfig persists alongside verifyUrl and enforces per-plan ads and free-screen timers`() {
        val baseAd = com.example.model.AdControlConfig(
            masterAdsEnabled = true,
            activeAdType = com.example.model.AdPlacementType.PROMO_STRIP,
            bannerUnitId = "ca-app-pub-123/456",
            fullScreenUnitId = "ca-app-pub-123/789",
            customAdHeadline = "दीपावली स्पेशल ऑफ़र",
            customAdSubtitle = "सीमित समय के लिए",
            customAdCtaLabel = "देखें",
            customAdTargetUrl = "https://example.com/offer",
            initialFreeScreenSeconds = 45,
            adDisplayDurationSeconds = 20,
            adCooldownFreeScreenSeconds = 120,
            fullScreenCloseDelaySeconds = 4
        )
            .withPlanAdToggled(SubscriptionPlanTier.FREE, com.example.model.AdPlacementType.INTERSTITIAL_NOTICE, true)
            .withPlanAdToggled(SubscriptionPlanTier.STANDARD, com.example.model.AdPlacementType.BANNER, true)

        val verifyUrl = "https://asia-south1-utsavbhasha.cloudfunctions.net/verifyDodoPayment"
        val global = com.example.model.AdminGlobalConfigState()
            .withDodoVerifyEndpointUrl(verifyUrl)
            .withAdControl(baseAd)

        // verifyUrl and adCfg coexist cleanly inside extraFlagsJson without overwriting each other
        assertEquals(verifyUrl, global.dodoVerifyEndpointUrl())
        assertTrue(global.extraFlagsJson.length < 2000)

        val decoded = global.parsedAdControl()
        assertEquals(baseAd.customAdHeadline, decoded.customAdHeadline)
        assertEquals(baseAd.activeAdType, decoded.activeAdType)
        assertEquals(45, decoded.initialFreeScreenSeconds)
        assertEquals(20, decoded.adDisplayDurationSeconds)
        assertEquals(120, decoded.adCooldownFreeScreenSeconds)
        assertEquals(4, decoded.fullScreenCloseDelaySeconds)
        assertTrue(decoded.isAdAllowedForTier(SubscriptionPlanTier.FREE, com.example.model.AdPlacementType.INTERSTITIAL_NOTICE))
        assertTrue(decoded.isAdAllowedForTier(SubscriptionPlanTier.STANDARD, com.example.model.AdPlacementType.BANNER))
        assertFalse(decoded.isAdAllowedForTier(SubscriptionPlanTier.PRO_BUNDLE, com.example.model.AdPlacementType.BANNER))

        // Invalid custom ad URL rejected
        assertFalse(com.example.model.AdControlConfig.isValidHttpsAdUrl("http://insecure.example.com"))
        assertFalse(com.example.model.AdControlConfig.isValidHttpsAdUrl("javascript:alert(1)"))

        // 1. Initial Free Screen grace window hides all ads
        val graceState = com.example.model.evaluateAdRuntimeState(
            config = decoded,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 20
        )
        assertTrue(graceState.isInFreeScreenGrace)
        assertFalse(graceState.shouldShowBanner)
        assertFalse(graceState.shouldShowFullScreenBreak)
        assertEquals(25, graceState.remainingFreeScreenSeconds)

        // 2. After initial free screen ends, Free user sees Promo Strip + Full-Screen Break
        val activeState = com.example.model.evaluateAdRuntimeState(
            config = decoded,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 50,
            lastFullScreenClosedAtSec = null
        )
        assertFalse(activeState.isInFreeScreenGrace)
        assertTrue(activeState.shouldShowBanner)
        assertTrue(activeState.shouldShowFullScreenBreak)
        assertEquals(com.example.model.AdPlacementType.INTERSTITIAL_NOTICE, activeState.activePlacementToShow)

        // 3. During post-ad cooldown, user gets full free window from full-screen breaks
        val cooldownState = com.example.model.evaluateAdRuntimeState(
            config = decoded,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 100,
            lastFullScreenClosedAtSec = 50
        )
        assertFalse(cooldownState.shouldShowFullScreenBreak)
        assertEquals(70, cooldownState.nextAdInSeconds)

        // 4. Pro Ultimate stays 100% Ad-Free
        val proState = com.example.model.evaluateAdRuntimeState(
            config = decoded,
            userTier = SubscriptionPlanTier.PRO_BUNDLE,
            sessionElapsedSeconds = 500
        )
        assertFalse(proState.shouldShowBanner)
        assertFalse(proState.shouldShowFullScreenBreak)
    }

    @Test
    fun `AdMob defaults give Free all 4 formats, Starter banner only, Test-vs-Live IDs, and Rewarded Ad-Free pass`() {
        val defaults = com.example.model.AdControlConfig.DEFAULT
        // Safe Test Mode by default
        assertTrue(defaults.adMobTestMode)
        assertEquals(com.example.model.AdControlConfig.TEST_BANNER_UNIT_ID, defaults.effectiveBannerUnitId())
        assertEquals(com.example.model.AdControlConfig.TEST_INTERSTITIAL_UNIT_ID, defaults.effectiveInterstitialUnitId())
        assertEquals(com.example.model.AdControlConfig.TEST_REWARDED_UNIT_ID, defaults.effectiveRewardedUnitId())
        assertEquals(com.example.model.AdControlConfig.TEST_NATIVE_UNIT_ID, defaults.effectiveNativeUnitId())

        // Plan matrix defaults: Free gets all 4, Starter gets Banner ONLY, Paid plans stay 100% Ad-Free
        val freeAds = defaults.allowedAdsFor(SubscriptionPlanTier.FREE)
        assertEquals(4, freeAds.size)
        assertTrue(com.example.model.AdPlacementType.INTERSTITIAL_NOTICE in freeAds)
        assertTrue(com.example.model.AdPlacementType.REWARDED_CARD in freeAds)
        assertEquals(setOf(com.example.model.AdPlacementType.BANNER), defaults.allowedAdsFor(SubscriptionPlanTier.STARTER))
        assertTrue(defaults.allowedAdsFor(SubscriptionPlanTier.TRIAL_297).isEmpty())
        assertTrue(defaults.allowedAdsFor(SubscriptionPlanTier.STANDARD).isEmpty())
        assertTrue(defaults.allowedAdsFor(SubscriptionPlanTier.PRO_BUNDLE).isEmpty())

        // Starter strictly gets banner only even after cooldown
        val starterState = com.example.model.evaluateAdRuntimeState(
            config = defaults,
            userTier = SubscriptionPlanTier.STARTER,
            sessionElapsedSeconds = 500
        )
        assertTrue(starterState.shouldShowBanner)
        assertFalse(starterState.shouldShowFullScreenBreak)
        assertFalse(starterState.shouldShowRewardedOption)
        assertFalse(starterState.shouldShowNativeCard)

        // Active Rewarded Ad-Free pass pauses all ads for Free user
        val passState = com.example.model.evaluateAdRuntimeState(
            config = defaults,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 500,
            rewardAdFreeRemainingSeconds = 600
        )
        assertTrue(passState.isRewardPassActive)
        assertFalse(passState.shouldShowBanner)
        assertFalse(passState.shouldShowFullScreenBreak)
        assertFalse(passState.shouldShowNativeCard)
        assertFalse(passState.shouldShowRewardedOption)
        assertEquals(600, passState.remainingFreeScreenSeconds)

        // Live Mode serialization & validation alongside verifyUrl
        val liveCfg = com.example.model.AdControlConfig(
            adMobTestMode = false,
            bannerUnitId = "ca-app-pub-1234567890123456/1111111111",
            fullScreenUnitId = "ca-app-pub-1234567890123456/2222222222",
            rewardedUnitId = "ca-app-pub-1234567890123456/3333333333",
            nativeUnitId = "ca-app-pub-1234567890123456/4444444444",
            rewardAdFreeMinutes = 20
        )
        val global = com.example.model.AdminGlobalConfigState()
            .withDodoVerifyEndpointUrl("https://asia-south1-utsavbhasha.cloudfunctions.net/verifyDodoPayment")
            .withAdControl(liveCfg)
        assertTrue(global.extraFlagsJson.length < 2000)

        val decoded = global.parsedAdControl()
        assertFalse(decoded.adMobTestMode)
        assertEquals(20, decoded.rewardAdFreeMinutes)
        assertEquals("ca-app-pub-1234567890123456/1111111111", decoded.effectiveBannerUnitId())
        assertEquals("ca-app-pub-1234567890123456/2222222222", decoded.effectiveInterstitialUnitId())
        assertEquals("ca-app-pub-1234567890123456/3333333333", decoded.effectiveRewardedUnitId())
        assertEquals("ca-app-pub-1234567890123456/4444444444", decoded.effectiveNativeUnitId())

        assertFalse(com.example.model.AdControlConfig.isValidAdMobUnitId("not-an-ad-id"))
        assertTrue(com.example.model.AdControlConfig.isValidAdMobUnitId(""))
    }

    @Test
    fun `AiDesigner custom ft-in-px dimensions, Free 2-per-day quota, and blueprint mapping work safely`() {
        // 1. Flex 10 x 4 ft preserves exact 2.5:1 ratio capped safely at <= 2400px
        val flexDims = com.example.model.CustomPrintDimensions(10f, 4f, com.example.model.DesignSizeUnit.FEET)
        assertTrue(flexDims.isValid())
        assertEquals("2.5:1", flexDims.formattedRatio())
        val (flexW, flexH) = flexDims.toSafeRenderPixels(maxSidePx = 2400)
        assertEquals(2400, flexW)
        assertEquals(960, flexH)
        assertTrue(flexDims.displayBadge().contains("10 × 4 ft"))

        // 2. Visiting card 3.5 x 2 in scales smoothly
        val cardDims = com.example.model.CustomPrintDimensions(3.5f, 2f, com.example.model.DesignSizeUnit.INCHES)
        assertTrue(cardDims.isValid())
        val (cardW, cardH) = cardDims.toSafeRenderPixels(maxSidePx = 2400)
        assertEquals(2400, cardW)
        assertTrue(cardH in 1350..1400)

        // 3. Invalid sizes rejected cleanly
        val invalidZero = com.example.model.CustomPrintDimensions(0f, 4f, com.example.model.DesignSizeUnit.FEET)
        assertFalse(invalidZero.isValid())
        val invalidTinyPx = com.example.model.CustomPrintDimensions(50f, 50f, com.example.model.DesignSizeUnit.PIXELS)
        assertFalse(invalidTinyPx.isValid())

        // 4. Daily quota policy: Free = 2/day, resets on next date; Paid = Unlimited
        assertEquals(2, com.example.model.AiDesignerQuotaPolicy.remainingDesigns(false, "2026-12-20", 0, "2026-12-20"))
        assertEquals(1, com.example.model.AiDesignerQuotaPolicy.remainingDesigns(false, "2026-12-20", 1, "2026-12-20"))
        assertEquals(0, com.example.model.AiDesignerQuotaPolicy.remainingDesigns(false, "2026-12-20", 2, "2026-12-20"))
        assertFalse(com.example.model.AiDesignerQuotaPolicy.canGenerate(false, "2026-12-20", 2, "2026-12-20"))
        // Resets next day
        assertTrue(com.example.model.AiDesignerQuotaPolicy.canGenerate(false, "2026-12-19", 2, "2026-12-20"))
        assertEquals(2, com.example.model.AiDesignerQuotaPolicy.remainingDesigns(false, "2026-12-19", 2, "2026-12-20"))
        // Paid plan always unlimited
        assertTrue(com.example.model.AiDesignerQuotaPolicy.canGenerate(true, "2026-12-20", 99, "2026-12-20"))
        assertEquals(Int.MAX_VALUE, com.example.model.AiDesignerQuotaPolicy.remainingDesigns(true, "2026-12-20", 99, "2026-12-20"))

        // 5. Blueprint -> PosterDraft preserves brand kit, watermark rule, and custom dimensions
        val brandKit = BrandKitProfile(brandName = "शर्मा इलेक्ट्रॉनिक्स", phone = "9876543210", addressOrTagline = "मेन बाज़ार")
        val blueprint = com.example.model.AiDesignBlueprint(
            badge = "बंपर सेल",
            title = "दीपावली महा धमाका",
            message = "सभी टीवी व फ्रिज पर 40% तक की छूट",
            offerStamp = "40% OFF",
            ctaBannerText = "आज ही पधारें!",
            themeId = "bold_desi",
            fontStyle = PosterFontStyle.MODERN_BOLD,
            backdropStyle = com.example.model.PosterBackdropStyle.MINIMAL_BORDER,
            category = TemplateCategory.BUSINESS,
            productItems = listOf(com.example.model.ProductOfferItem("LED TV", "₹25000", "₹14999"))
        )
        val freeDraft = blueprint.toPosterDraft(brandKit, showWatermark = true, dimensionsOverride = flexDims)
        assertEquals(PosterAspectRatio.CUSTOM, freeDraft.aspectRatio)
        assertEquals(2400, freeDraft.customWidthPx)
        assertEquals(960, freeDraft.customHeightPx)
        assertEquals("शर्मा इलेक्ट्रॉनिक्स", freeDraft.ownerOrShopName)
        assertEquals("bold_desi", freeDraft.themeId)
        assertTrue(freeDraft.showWatermark)
        assertEquals(1, freeDraft.productItems.size)
    }

    @Test
    fun globalModeAndFullAdMobAndSecurityLockWorkCorrectly() {
        // 1. GlobalAppOperatingMode + MarketMode + VerifyURL + full AdMob config coexist under 2000 chars
        val fullAdCfg = com.example.model.AdControlConfig(
            masterAdsEnabled = true,
            adMobTestMode = false,
            bannerUnitId = "ca-app-pub-1234567890123456/1111111111",
            fullScreenUnitId = "ca-app-pub-1234567890123456/2222222222",
            rewardedUnitId = "ca-app-pub-1234567890123456/3333333333",
            nativeUnitId = "ca-app-pub-1234567890123456/4444444444",
            appOpenEnabled = true,
            appOpenUnitId = "ca-app-pub-1234567890123456/5555555555",
            appOpenCooldownMinutes = 45,
            bannerPositionTop = true,
            maxInterstitialPerSession = 2,
            maxAdContentRating = "PG",
            childDirectedTreatment = true,
            nonPersonalizedAdsOnly = true,
            testDeviceHashIds = "ABCDEF0123456789, 11223344AABBCCDD",
            houseAdFallbackEnabled = false
        )
        val combinedConfig = com.example.model.AdminGlobalConfigState(
            marketMode = com.example.model.GlobalMarketMode.USD_ONLY.id
        )
            .withDodoVerifyEndpointUrl("https://verify.example.com/dodo")
            .withAppOperatingMode(com.example.model.GlobalAppOperatingMode.PROMO_FREE_ALL)
            .withAdControl(fullAdCfg)

        assertTrue(combinedConfig.extraFlagsJson.length < 2000)
        assertEquals(com.example.model.GlobalMarketMode.USD_ONLY, combinedConfig.resolvedMarketMode())
        assertEquals(com.example.model.GlobalAppOperatingMode.PROMO_FREE_ALL, combinedConfig.resolvedAppOperatingMode())
        assertEquals("https://verify.example.com/dodo", combinedConfig.dodoVerifyEndpointUrl())

        val decodedAd = combinedConfig.parsedAdControl()
        assertTrue(decodedAd.bannerPositionTop)
        assertEquals(2, decodedAd.maxInterstitialPerSession)
        assertTrue(decodedAd.appOpenEnabled)
        assertEquals("ca-app-pub-1234567890123456/5555555555", decodedAd.appOpenUnitId)
        assertEquals(45, decodedAd.appOpenCooldownMinutes)
        assertEquals("PG", decodedAd.maxAdContentRating)
        assertTrue(decodedAd.childDirectedTreatment)
        assertTrue(decodedAd.nonPersonalizedAdsOnly)
        assertEquals(listOf("ABCDEF0123456789", "11223344AABBCCDD"), decodedAd.parsedTestDeviceIds())
        assertFalse(decodedAd.houseAdFallbackEnabled)

        // 2. Interstitial session cap blocks extra full-screen breaks
        val belowCap = com.example.model.evaluateAdRuntimeState(
            config = decodedAd,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 600,
            lastFullScreenClosedAtSec = 100,
            interstitialsShownThisSession = 1
        )
        assertTrue(belowCap.shouldShowFullScreenBreak)

        val atCap = com.example.model.evaluateAdRuntimeState(
            config = decodedAd,
            userTier = SubscriptionPlanTier.FREE,
            sessionElapsedSeconds = 600,
            lastFullScreenClosedAtSec = 100,
            interstitialsShownThisSession = 2
        )
        assertFalse(atCap.shouldShowFullScreenBreak)

        // 3. Anti-tamper AdminSecurityLock checks
        val validPinnedHex = "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99"
        val validRelease = com.example.security.AdminSecurityLock.evaluate(
            actualPackageName = com.example.security.AdminSecurityLock.EXPECTED_PACKAGE_NAME,
            actualCertSha256 = validPinnedHex,
            pinnedCertSha256 = validPinnedHex.replace(":", "").lowercase(),
            isDebugBuild = false,
            isDebuggerConnected = false
        )
        assertTrue(validRelease.isTrusted)
        assertTrue(validRelease.isCertPinned)

        val tamperedPkg = com.example.security.AdminSecurityLock.evaluate(
            actualPackageName = "com.fake.clone.app",
            actualCertSha256 = validPinnedHex,
            pinnedCertSha256 = validPinnedHex,
            isDebugBuild = false,
            isDebuggerConnected = false
        )
        assertFalse(tamperedPkg.isTrusted)
        assertFalse(tamperedPkg.isPackageValid)

        val resignedApk = com.example.security.AdminSecurityLock.evaluate(
            actualPackageName = com.example.security.AdminSecurityLock.EXPECTED_PACKAGE_NAME,
            actualCertSha256 = "11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11:22:33:44:55:66:77:88:99:00:11:22",
            pinnedCertSha256 = validPinnedHex,
            isDebugBuild = false,
            isDebuggerConnected = false
        )
        assertFalse(resignedApk.isTrusted)
        assertFalse(resignedApk.isSignatureValid)

        val debuggerAttached = com.example.security.AdminSecurityLock.evaluate(
            actualPackageName = com.example.security.AdminSecurityLock.EXPECTED_PACKAGE_NAME,
            actualCertSha256 = validPinnedHex,
            pinnedCertSha256 = validPinnedHex,
            isDebugBuild = false,
            isDebuggerConnected = true
        )
        assertFalse(debuggerAttached.isTrusted)
        assertFalse(debuggerAttached.isDebuggerSafe)
    }

    @Test
    fun printStudioAndMarketplaceCommissionMathWorkCorrectly() {
        // 1. Visiting card PDF trim points exact at 72 pt/in
        val cardSpec = com.example.model.PrintJobSpec(
            sizeLabel = com.example.model.PrintSizeStandard.VISITING_CARD.label,
            widthInches = 3.5f,
            heightInches = 2f,
            bleedMm = 3f,
            quantity = 500
        )
        assertEquals(252f, cardSpec.pdfTrimWidthPoints(), 0.5f)
        assertEquals(144f, cardSpec.pdfTrimHeightPoints(), 0.5f)
        assertTrue(cardSpec.bleedPoints() > 8f)
        assertTrue(cardSpec.slugSummary().contains("3.5×2.0 in"))

        // 2. Large Flex Banner 10x4 ft preserves exact 2.5 aspect ratio within safe PDF bounds
        val flexSpec = com.example.model.PrintJobSpec(
            sizeLabel = com.example.model.PrintSizeStandard.FLEX_10X4.label,
            widthInches = 120f,
            heightInches = 48f,
            bleedMm = 5f,
            quantity = 2
        )
        val flexRatio = flexSpec.pdfTrimWidthPoints() / flexSpec.pdfTrimHeightPoints()
        assertEquals(2.5f, flexRatio, 0.02f)
        assertTrue(flexSpec.pdfTrimWidthPoints() <= 1440.5f)
        assertTrue(flexSpec.slugSummary().contains("10.0×4.0 ft"))

        // 3. Default commission is set to 15% (free-to-join operator model) & bounds clamping works
        assertEquals(15, com.example.model.PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT)
        val defaultSplit = com.example.model.PrintCommissionPolicy.calculateOrderSplit(
            grossAmountInr = 1000,
            commissionPercent = com.example.model.PrintCommissionPolicy.DEFAULT_COMMISSION_PERCENT
        )
        assertEquals(150, defaultSplit.commissionAmountInr)
        assertEquals(850, defaultSplit.operatorPayoutInr)

        val split = com.example.model.PrintCommissionPolicy.calculateOrderSplit(grossAmountInr = 2500, commissionPercent = 12)
        assertEquals(2500, split.grossAmountInr)
        assertEquals(12, split.commissionPercent)
        assertEquals(300, split.commissionAmountInr)
        assertEquals(2200, split.operatorPayoutInr)

        val clampedSplit = com.example.model.PrintCommissionPolicy.calculateOrderSplit(grossAmountInr = 1000, commissionPercent = 99)
        assertEquals(com.example.model.PrintCommissionPolicy.MAX_COMMISSION_PERCENT, clampedSplit.commissionPercent)
        assertEquals(350, clampedSplit.commissionAmountInr)
        assertEquals(650, clampedSplit.operatorPayoutInr)

        // 3b. Per-operator custom commission override & payout ledger math
        val stdOp = com.example.model.PrintOperatorProfile(operatorId = "op_std", customCommissionPercent = null)
        val vipOp = com.example.model.PrintOperatorProfile(operatorId = "op_vip", customCommissionPercent = 10)
        assertEquals(15, stdOp.effectiveCommissionPercent(15))
        assertEquals(10, vipOp.effectiveCommissionPercent(15))
        val payoutSummary = com.example.model.PrintCommissionPolicy.summarizePayouts(
            listOf(
                com.example.model.PrintOrderRecord(
                    orderId = "o1",
                    status = com.example.model.PrintOrderStatus.COMPLETED,
                    settlementStatus = com.example.model.PrintSettlementStatus.PENDING,
                    estimatedTotalInr = 1000,
                    commissionPercent = 15,
                    commissionAmountInr = 150,
                    operatorPayoutInr = 850
                ),
                com.example.model.PrintOrderRecord(
                    orderId = "o2",
                    status = com.example.model.PrintOrderStatus.COMPLETED,
                    settlementStatus = com.example.model.PrintSettlementStatus.PAID,
                    estimatedTotalInr = 2000,
                    commissionPercent = 10,
                    commissionAmountInr = 200,
                    operatorPayoutInr = 1800
                ),
                com.example.model.PrintOrderRecord(
                    orderId = "o3",
                    status = com.example.model.PrintOrderStatus.PENDING,
                    estimatedTotalInr = 500,
                    commissionPercent = 15,
                    commissionAmountInr = 75,
                    operatorPayoutInr = 425
                )
            )
        )
        assertEquals(3, payoutSummary.totalOrders)
        assertEquals(2, payoutSummary.completedOrders)
        assertEquals(3000, payoutSummary.grossCompletedInr)
        assertEquals(350, payoutSummary.commissionCompletedInr)
        assertEquals(2650, payoutSummary.netPayoutCompletedInr)
        assertEquals(850, payoutSummary.pendingSettlementInr)
        assertEquals(1800, payoutSummary.paidSettlementInr)

        // 4. Operator Multi-Device Pricing Slab (1=₹100, 2=₹150, 3=₹200, 4=₹250, 5=₹300)
        assertEquals(100, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(1))
        assertEquals(150, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(2))
        assertEquals(200, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(3))
        assertEquals(250, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(4))
        assertEquals(300, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(5))
        assertEquals(300, com.example.model.OperatorPricingPolicy.calculateMonthlyInr(9)) // clamped to max 5 devices

        // 5. Live commission & operator pricing persist cleanly inside global extraFlagsJson
        val cfg = com.example.model.AdminGlobalConfigState()
            .withAppOperatingMode(com.example.model.GlobalAppOperatingMode.NORMAL)
            .withDodoVerifyEndpointUrl("https://verify.example.com/hook")
            .withPrintCommissionPercent(22)
            .withOperatorPricing(baseMonthlyInr = 120, extraPerDeviceInr = 60)
        assertEquals(22, cfg.printCommissionPercent())
        assertEquals(120, cfg.operatorBaseMonthlyInr())
        assertEquals(60, cfg.operatorExtraDeviceInr())
        assertEquals("https://verify.example.com/hook", cfg.dodoVerifyEndpointUrl())
        assertTrue(cfg.extraFlagsJson.length < 2000)
    }

    @Test
    fun `aiQuotaPolicyEnforcesLimitsAdBonusBgLockAndFairUseCaps`() {
        val cfg = com.example.model.AiQuotaControlConfig(
            freeDailyTextLimit = 2,
            adRewardTextBonus = 1,
            freeBgImageLocked = true,
            paidDailyTextCap = 100,
            paidDailyImageCap = 20
        )
        // Compact serialization round-trip inside AdminGlobalConfigState
        val global = com.example.model.AdminGlobalConfigState().withAiQuotaConfig(
            cfg.copy(freeDailyTextLimit = 3, adRewardTextBonus = 2, paidDailyTextCap = 80, paidDailyImageCap = 15)
        )
        val parsed = global.parsedAiQuotaConfig()
        assertEquals(3, parsed.freeDailyTextLimit)
        assertEquals(2, parsed.adRewardTextBonus)
        assertTrue(parsed.freeBgImageLocked)
        assertEquals(80, parsed.paidDailyTextCap)
        assertEquals(15, parsed.paidDailyImageCap)

        // Free user: 2 allowed -> 3rd requires Rewarded Ad -> +1 bonus unlocks 3rd call
        val day = "2026-12-22"
        val snap1 = com.example.model.AiDailyUsageSnapshot(dateKey = day, freeTextUsed = 1)
        assertEquals(
            com.example.model.AiUsageCheckResult.Allowed,
            com.example.model.AiQuotaDecisionEngine.checkTextUsage(false, false, cfg, snap1)
        )
        val snap2 = com.example.model.AiDailyUsageSnapshot(dateKey = day, freeTextUsed = 2)
        val blocked = com.example.model.AiQuotaDecisionEngine.checkTextUsage(false, false, cfg, snap2)
        assertTrue(blocked is com.example.model.AiUsageCheckResult.NeedsRewardedAdOrUpgrade)
        val snapBonus = snap2.copy(freeAdBonusEarned = 1)
        assertEquals(
            com.example.model.AiUsageCheckResult.Allowed,
            com.example.model.AiQuotaDecisionEngine.checkTextUsage(false, false, cfg, snapBonus)
        )

        // Free user: AI BG Image locked
        assertEquals(
            com.example.model.AiUsageCheckResult.BgImageLockedForFree,
            com.example.model.AiQuotaDecisionEngine.checkBgImageUsage(false, false, cfg, snap1)
        )

        // Paid user: Fair-use caps enforced cleanly
        val paidOk = com.example.model.AiDailyUsageSnapshot(dateKey = day, paidTextUsed = 99, paidImageUsed = 19)
        assertEquals(
            com.example.model.AiUsageCheckResult.Allowed,
            com.example.model.AiQuotaDecisionEngine.checkTextUsage(true, false, cfg, paidOk)
        )
        assertEquals(
            com.example.model.AiUsageCheckResult.Allowed,
            com.example.model.AiQuotaDecisionEngine.checkBgImageUsage(true, false, cfg, paidOk)
        )
        val paidCapped = com.example.model.AiDailyUsageSnapshot(dateKey = day, paidTextUsed = 100, paidImageUsed = 20)
        assertTrue(
            com.example.model.AiQuotaDecisionEngine.checkTextUsage(true, false, cfg, paidCapped)
                is com.example.model.AiUsageCheckResult.FairUseCapReached
        )
        assertTrue(
            com.example.model.AiQuotaDecisionEngine.checkBgImageUsage(true, false, cfg, paidCapped)
                is com.example.model.AiUsageCheckResult.FairUseCapReached
        )

        // Verified Admin bypasses caps and locks
        assertEquals(
            com.example.model.AiUsageCheckResult.Allowed,
            com.example.model.AiQuotaDecisionEngine.checkBgImageUsage(false, true, cfg, paidCapped)
        )
    }

    @Test
    fun `All-plan Dodo per-cycle lookup, operator multi-device checkout, and role draft work accurately`() {
        val cfg = com.example.model.AdminGlobalConfigState(
            merchantUpiId = "starter:pdt_str_base;pro:pdt_pro_base"
        )
            .withDodoInrCycleIds("starter_1m:pdt_str_1m;starter_1y:pdt_str_1y;pro_3m:pdt_pro_3m")
            .withDodoUsdCycleIds("pro_1y:pdt_usd_pro_1y")
            .withOperatorDodoProductIds("op1:pdt_op1;op3_3m:pdt_op3_3m;op5:pdt_op5")

        val inrIds = cfg.effectiveCustomerDodoIds(PricingRegion.INDIA_INR)
        // Exact per-cycle ID wins over tier-level fallback
        val str1mUrl = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = inrIds,
            tier = SubscriptionPlanTier.STARTER,
            cycle = BillingCycle.ONE_MONTH,
            customerUid = "u_inr",
            pricingRegion = PricingRegion.INDIA_INR
        )!!
        assertTrue(str1mUrl.startsWith("https://checkout.dodopayments.com/buy/pdt_str_1m"))
        assertTrue(str1mUrl.contains("metadata_role=customer"))
        assertTrue(str1mUrl.contains("metadata_plan=starter_1m"))

        // Falls back cleanly to tier-level ID when cycle-specific ID is absent
        val str3mUrl = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = inrIds,
            tier = SubscriptionPlanTier.STARTER,
            cycle = BillingCycle.THREE_MONTHS,
            customerUid = "u_inr",
            pricingRegion = PricingRegion.INDIA_INR
        )!!
        assertTrue(str3mUrl.startsWith("https://checkout.dodopayments.com/buy/pdt_str_base"))

        // USD exact cycle ID resolves properly
        val usdPro1yUrl = com.example.model.MerchantUpiConfig.resolveDodoCheckoutUrl(
            configuredValue = cfg.effectiveCustomerDodoIds(PricingRegion.GLOBAL_USD),
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            cycle = BillingCycle.ONE_YEAR,
            customerUid = "u_usd",
            pricingRegion = PricingRegion.GLOBAL_USD
        )!!
        assertTrue(usdPro1yUrl.startsWith("https://checkout.dodopayments.com/buy/pdt_usd_pro_1y"))

        // Print Operator multi-device Dodo checkout (exact cycle + seat fallback)
        val op3Url = com.example.model.MerchantUpiConfig.resolveOperatorDodoCheckoutUrl(
            configuredOperatorIds = cfg.operatorDodoProductIds(),
            deviceCount = 3,
            cycleMonths = 3,
            customerUid = "u_op3"
        )!!
        assertTrue(op3Url.startsWith("https://checkout.dodopayments.com/buy/pdt_op3_3m"))
        assertTrue(op3Url.contains("metadata_role=print_operator"))
        assertTrue(op3Url.contains("metadata_device_seats=3"))
        assertTrue(op3Url.contains("metadata_cycle=3m"))
        assertTrue(op3Url.contains("metadata_plan=op_3_3m"))

        val op5Fallback = com.example.model.MerchantUpiConfig.resolveOperatorDodoCheckoutUrl(
            configuredOperatorIds = cfg.operatorDodoProductIds(),
            deviceCount = 5,
            cycleMonths = 12,
            customerUid = "u_op5"
        )!!
        assertTrue(op5Fallback.startsWith("https://checkout.dodopayments.com/buy/pdt_op5"))
        assertTrue(op5Fallback.contains("metadata_device_seats=5"))
        assertTrue(op5Fallback.contains("metadata_cycle=1y"))

        assertTrue(com.example.model.MerchantUpiConfig.hasConfiguredOperatorTarget(cfg.operatorDodoProductIds(), 1, 1))
        assertFalse(com.example.model.MerchantUpiConfig.hasConfiguredOperatorTarget(cfg.operatorDodoProductIds(), 2, 1))

        // RegistrationProfileDraft keeps role selection and triggers hasAnyField() for operators
        val opDraft = com.example.ui.screens.RegistrationProfileDraft(
            accountRole = com.example.model.UserAccountRole.PRINT_OPERATOR,
            city = "Jaipur",
            deviceSeats = 3
        )
        assertTrue(opDraft.hasAnyField())
        assertEquals(com.example.model.UserAccountRole.PRINT_OPERATOR, opDraft.accountRole)
        assertEquals(3, opDraft.deviceSeats)

        val defaultDraft = com.example.ui.screens.RegistrationProfileDraft()
        assertEquals(com.example.model.UserAccountRole.CUSTOMER, defaultDraft.accountRole)
        assertFalse(defaultDraft.hasAnyField())

        // Locked commission math stays accurate for operator order quotes
        val split = com.example.model.PrintCommissionPolicy.calculateOrderSplit(1000, 12)
        assertEquals(120, split.commissionAmountInr)
        assertEquals(880, split.operatorPayoutInr)
    }

    @Test
    fun `PrintLocationMatcher handles global postal codes, GPS tags, fulfillment modes, and proximity ranking`() {
        // 1. Postal/ZIP normalization & compact comparison (India, USA, UK)
        assertEquals("302001", com.example.model.PrintLocationMatcher.normalizePostalCode(" 302001 "))
        assertEquals("75001", com.example.model.PrintLocationMatcher.normalizePostalCode("75001"))
        assertEquals("SW1A 1AA", com.example.model.PrintLocationMatcher.normalizePostalCode("sw1a 1aa!@#"))
        assertEquals("SW1A1AA", com.example.model.PrintLocationMatcher.compactPostal("sw1a-1aa"))
        assertEquals("123456789012", com.example.model.PrintLocationMatcher.normalizePostalCode("1234567890123456"))

        // 2. State + Country round-trip inside existing state field
        val encState = com.example.model.PrintLocationMatcher.encodeStateAndCountry("Rajasthan", "India")
        assertEquals("Rajasthan, India", encState)
        assertEquals("Rajasthan" to "India", com.example.model.PrintLocationMatcher.parseStateAndCountry(encState))
        val ukEnc = com.example.model.PrintLocationMatcher.encodeStateAndCountry("", "UK")
        assertEquals("UK", ukEnc)
        assertEquals("" to "UK", com.example.model.PrintLocationMatcher.parseStateAndCountry(ukEnc))
        assertEquals("Texas" to "USA", com.example.model.PrintLocationMatcher.parseStateAndCountry("Texas, USA"))
        assertEquals("Maharashtra" to "India", com.example.model.PrintLocationMatcher.parseStateAndCountry("Maharashtra"))

        // 3. GPS tag encode/extract/strip strictly within 220-char Firestore limit
        val jaipur = com.example.model.GeoPoint(26.9124, 75.7873)
        val longDetails = "Eco-solvent flex printer ".repeat(15)
        val encodedDetails = com.example.model.PrintLocationMatcher.encodeGeoIntoMachineDetails(longDetails, jaipur)
        assertTrue(encodedDetails.length <= 220)
        val extracted = com.example.model.PrintLocationMatcher.extractGeoTag(encodedDetails)
        assertNotNull(extracted)
        assertEquals(26.9124, extracted!!.lat, 0.001)
        assertEquals(75.7873, extracted.lng, 0.001)
        assertFalse(com.example.model.PrintLocationMatcher.stripGeoTag(encodedDetails).contains("[loc:"))

        // 4. Turnaround fulfillment modes encode/parse/strip
        val tBoth = com.example.model.PrintLocationMatcher.encodeTurnaroundWithModes("24 घंटे", true, true)
        assertEquals(true to true, com.example.model.PrintLocationMatcher.parseFulfillmentModes(tBoth))
        assertEquals("24 घंटे", com.example.model.PrintLocationMatcher.stripTurnaroundModes(tBoth))

        val tPickup = com.example.model.PrintLocationMatcher.encodeTurnaroundWithModes("Same Day", true, false)
        assertEquals(true to false, com.example.model.PrintLocationMatcher.parseFulfillmentModes(tPickup))
        assertEquals("Same Day", com.example.model.PrintLocationMatcher.stripTurnaroundModes(tPickup))

        val tLocal = com.example.model.PrintLocationMatcher.encodeTurnaroundWithModes("12 घंटे", false, true)
        assertEquals(false to true, com.example.model.PrintLocationMatcher.parseFulfillmentModes(tLocal))
        assertEquals("12 घंटे", com.example.model.PrintLocationMatcher.stripTurnaroundModes(tLocal))

        // 5. Haversine distance sanity (Jaipur to Delhi ~ 230–250 km; same spot ~ 0 km)
        val delhi = com.example.model.GeoPoint(28.6139, 77.2090)
        assertEquals(0.0, com.example.model.PrintLocationMatcher.haversineKm(jaipur, jaipur), 0.001)
        val jdKm = com.example.model.PrintLocationMatcher.haversineKm(jaipur, delhi)
        assertTrue("Expected Jaipur-Delhi ~235km, got $jdKm", jdKm in 225.0..260.0)

        // 6. Operator ranking order: exact postal > GPS <=25km > postal prefix > same city > same country > other
        val ops = listOf(
            com.example.model.PrintOperatorProfile(
                operatorId = "op_global",
                businessName = "London Press",
                city = "London",
                state = "UK",
                pincode = "SW1A 1AA",
                completedOrders = 500
            ),
            com.example.model.PrintOperatorProfile(
                operatorId = "op_country",
                businessName = "Mumbai Prints",
                city = "Mumbai",
                state = "Maharashtra, India",
                pincode = "400001",
                completedOrders = 400
            ),
            com.example.model.PrintOperatorProfile(
                operatorId = "op_city",
                businessName = "Jaipur City Press",
                city = "Jaipur",
                state = "Rajasthan, India",
                pincode = "303001",
                completedOrders = 300
            ),
            com.example.model.PrintOperatorProfile(
                operatorId = "op_prefix",
                businessName = "Jaipur Zone Press",
                city = "Sanganer",
                state = "Rajasthan, India",
                pincode = "302029",
                completedOrders = 200
            ),
            com.example.model.PrintOperatorProfile(
                operatorId = "op_gps_near",
                businessName = "Nearby GPS Press",
                city = "Jaipur",
                state = "Rajasthan, India",
                pincode = "304001",
                machineDetails = com.example.model.PrintLocationMatcher.encodeGeoIntoMachineDetails(
                    "HP Latex",
                    com.example.model.GeoPoint(26.9500, 75.8000)
                ),
                completedOrders = 100
            ),
            com.example.model.PrintOperatorProfile(
                operatorId = "op_exact_pin",
                businessName = "Exact Pin Press",
                city = "Jaipur",
                state = "Rajasthan, India",
                pincode = "302001",
                completedOrders = 10
            )
        )

        val ranked = com.example.model.PrintLocationMatcher.matchAndSortOperators(
            operators = ops,
            userCity = "Jaipur",
            userPostalCode = "302001",
            userCountry = "India",
            userGeo = jaipur,
            selectedCategory = null,
            query = ""
        )
        assertEquals(
            listOf("op_exact_pin", "op_gps_near", "op_prefix", "op_city", "op_country", "op_global"),
            ranked.map { it.operator.operatorId }
        )
        assertEquals(0, ranked[0].matchRank)
        assertTrue(ranked[0].badgeHindi.contains("पिनकोड"))
        assertEquals(1, ranked[1].matchRank)
        assertNotNull(ranked[1].distanceKm)
        assertFalse(ranked[1].cleanMachineDetails.contains("[loc:"))

        // 7. Delivery address payload formatting stays within 220-char Firestore rule
        val pickupPayload = com.example.model.PrintLocationMatcher.formatDeliveryAddressPayload(
            mode = com.example.model.MarketplaceFulfillmentMode.SELF_PICKUP,
            rawAddress = "Ignored shop address",
            postalCode = "302001"
        )
        assertEquals("SELF PICKUP • PIN: 302001", pickupPayload)

        val localPayload = com.example.model.PrintLocationMatcher.formatDeliveryAddressPayload(
            mode = com.example.model.MarketplaceFulfillmentMode.LOCAL_DELIVERY,
            rawAddress = "Shop 12, Johari Bazar ".repeat(15),
            postalCode = "sw1a 1aa"
        )
        assertTrue(localPayload.startsWith("LOCAL DELIVERY: "))
        assertTrue(localPayload.length <= 220)
    }

    @Test
    fun `AdminOperatorStudioFreeToggleAndProPrintMathWorkAccurately`() {
        // 1. Admin independent Customer & Printer FREE/PAID controls inside extraFlagsJson
        val baseCfg = com.example.model.AdminGlobalConfigState()
        assertFalse(baseCfg.effectiveCustomerFreeForAll())
        assertFalse(baseCfg.effectiveOperatorFreeForAll())
        assertEquals(com.example.model.AudienceFreeMode.BOTH_PAID, baseCfg.resolvedAudienceFreeMode())

        val customerOnlyCfg = baseCfg
            .withPrintCommissionPercent(18)
            .withAudienceFreeMode(com.example.model.AudienceFreeMode.CUSTOMER_ONLY_FREE)
        assertTrue(customerOnlyCfg.effectiveCustomerFreeForAll())
        assertFalse(customerOnlyCfg.effectiveOperatorFreeForAll())
        assertEquals(com.example.model.AudienceFreeMode.CUSTOMER_ONLY_FREE, customerOnlyCfg.resolvedAudienceFreeMode())
        assertEquals(com.example.model.GlobalAppOperatingMode.NORMAL, customerOnlyCfg.resolvedAppOperatingMode())
        assertEquals(18, customerOnlyCfg.printCommissionPercent())

        val printerOnlyCfg = customerOnlyCfg
            .withAudienceFreeMode(com.example.model.AudienceFreeMode.OPERATOR_ONLY_FREE)
        assertFalse(printerOnlyCfg.effectiveCustomerFreeForAll())
        assertTrue(printerOnlyCfg.effectiveOperatorFreeForAll())
        assertEquals(com.example.model.AudienceFreeMode.OPERATOR_ONLY_FREE, printerOnlyCfg.resolvedAudienceFreeMode())
        assertEquals(com.example.model.GlobalAppOperatingMode.NORMAL, printerOnlyCfg.resolvedAppOperatingMode())
        assertTrue(printerOnlyCfg.extraFlagsJson.contains("\"opFree\":\"1\""))

        val bothFreeCfg = printerOnlyCfg.withCustomerFreeForAll(true)
        assertTrue(bothFreeCfg.effectiveCustomerFreeForAll())
        assertTrue(bothFreeCfg.effectiveOperatorFreeForAll())
        assertEquals(com.example.model.AudienceFreeMode.BOTH_FREE, bothFreeCfg.resolvedAudienceFreeMode())
        assertEquals(com.example.model.GlobalAppOperatingMode.PROMO_FREE_ALL, bothFreeCfg.resolvedAppOperatingMode())

        val paidAgainCfg = bothFreeCfg.withAudienceFreeMode(com.example.model.AudienceFreeMode.BOTH_PAID)
        assertFalse(paidAgainCfg.effectiveCustomerFreeForAll())
        assertFalse(paidAgainCfg.effectiveOperatorFreeForAll())
        assertEquals(com.example.model.AudienceFreeMode.BOTH_PAID, paidAgainCfg.resolvedAudienceFreeMode())
        assertEquals(18, paidAgainCfg.printCommissionPercent())
        assertFalse(paidAgainCfg.extraFlagsJson.contains("opFree"))
        assertFalse(paidAgainCfg.extraFlagsJson.contains("custFree"))

        // Legacy PROMO_FREE_ALL docs resolve as BOTH_FREE; Maintenance preserves independent role toggle
        val legacyPromo = baseCfg.copy(extraFlagsJson = """{"appMode":"free_all"}""")
        assertEquals(com.example.model.AudienceFreeMode.BOTH_FREE, legacyPromo.resolvedAudienceFreeMode())
        val maintPlusPrinterFree = baseCfg
            .withAppOperatingMode(com.example.model.GlobalAppOperatingMode.MAINTENANCE)
            .withAudienceFreeMode(com.example.model.AudienceFreeMode.OPERATOR_ONLY_FREE)
        assertEquals(com.example.model.GlobalAppOperatingMode.MAINTENANCE, maintPlusPrinterFree.resolvedAppOperatingMode())
        assertEquals(com.example.model.AudienceFreeMode.OPERATOR_ONLY_FREE, maintPlusPrinterFree.resolvedAudienceFreeMode())

        // 1b. Live Rollout Audience Mode (Customer Only / Printer Only / Both Live)
        assertEquals(com.example.model.AppRolloutAudienceMode.BOTH_LIVE, baseCfg.resolvedAppRolloutMode())
        val custOnlyLive = baseCfg.withAppRolloutMode(com.example.model.AppRolloutAudienceMode.CUSTOMER_ONLY)
        assertEquals(com.example.model.AppRolloutAudienceMode.CUSTOMER_ONLY, custOnlyLive.resolvedAppRolloutMode())
        assertTrue(custOnlyLive.resolvedAppRolloutMode().allowCustomerPublic)
        assertFalse(custOnlyLive.resolvedAppRolloutMode().allowPrinterPublic)
        val opOnlyLive = custOnlyLive.withAppRolloutMode(com.example.model.AppRolloutAudienceMode.PRINTER_ONLY)
        assertFalse(opOnlyLive.resolvedAppRolloutMode().allowCustomerPublic)
        assertTrue(opOnlyLive.resolvedAppRolloutMode().allowPrinterPublic)
        val backBothLive = opOnlyLive.withAppRolloutMode(com.example.model.AppRolloutAudienceMode.BOTH_LIVE)
        assertFalse(backBothLive.extraFlagsJson.contains("liveM"))

        // 1c. Per-Plan Feature Matrix preserves all existing decided defaults & round-trips compactly
        val defaultMatrix = baseCfg.parsedPlanFeatureMatrix()
        assertTrue(defaultMatrix.isDefault())
        assertEquals("", defaultMatrix.encodeCompact())
        assertEquals(0, defaultMatrix.enabledCount(SubscriptionPlanTier.FREE))
        assertEquals(8, defaultMatrix.enabledCount(SubscriptionPlanTier.TRIAL_297))
        assertEquals(2, defaultMatrix.enabledCount(SubscriptionPlanTier.STARTER))
        assertTrue(defaultMatrix.isFeatureEnabled(SubscriptionPlanTier.STARTER, com.example.model.PlanFeatureFlag.WATERMARK_FREE))
        assertTrue(defaultMatrix.isFeatureEnabled(SubscriptionPlanTier.STARTER, com.example.model.PlanFeatureFlag.AI_UNLIMITED))
        assertFalse(defaultMatrix.isFeatureEnabled(SubscriptionPlanTier.STARTER, com.example.model.PlanFeatureFlag.AD_FREE))
        assertEquals(5, defaultMatrix.enabledCount(SubscriptionPlanTier.STANDARD))
        assertFalse(defaultMatrix.isFeatureEnabled(SubscriptionPlanTier.STANDARD, com.example.model.PlanFeatureFlag.BULK_CREATE))
        assertEquals(8, defaultMatrix.enabledCount(SubscriptionPlanTier.PRO_BUNDLE))

        val customMatrix = defaultMatrix
            .withFeatureEnabled(SubscriptionPlanTier.STARTER, com.example.model.PlanFeatureFlag.BULK_CREATE, true)
            .withFeatureEnabled(SubscriptionPlanTier.FREE, com.example.model.PlanFeatureFlag.AD_FREE, true)
            .withFeatureEnabled(SubscriptionPlanTier.PRO_BUNDLE, com.example.model.PlanFeatureFlag.PRINT_STUDIO, false)
        val cfgWithMatrix = custOnlyLive.withPlanFeatureMatrix(customMatrix)
        assertTrue(cfgWithMatrix.extraFlagsJson.length < 120)
        val decodedMatrix = cfgWithMatrix.parsedPlanFeatureMatrix()
        assertTrue(decodedMatrix.isFeatureEnabled(SubscriptionPlanTier.STARTER, com.example.model.PlanFeatureFlag.BULK_CREATE))
        assertTrue(decodedMatrix.isFeatureEnabled(SubscriptionPlanTier.FREE, com.example.model.PlanFeatureFlag.AD_FREE))
        assertFalse(decodedMatrix.isFeatureEnabled(SubscriptionPlanTier.PRO_BUNDLE, com.example.model.PlanFeatureFlag.PRINT_STUDIO))
        assertEquals(com.example.model.AppRolloutAudienceMode.CUSTOMER_ONLY, cfgWithMatrix.resolvedAppRolloutMode())
        assertFalse(cfgWithMatrix.withPlanFeatureMatrix(com.example.model.PlanFeatureMatrix.DEFAULT).extraFlagsJson.contains("pfm"))

        // 2. Optimal N-Up Imposition (3.5 x 2 in visiting card on 12 x 18 in press sheet)
        val imposition = com.example.model.PrintOperatorProMath.calculateImposition(
            jobWidthInches = 3.5f,
            jobHeightInches = 2f,
            sheet = com.example.model.PressSheetSize.SHEET_12X18,
            gapMm = 2f,
            bleedMm = 2f,
            quantity = 100
        )
        assertTrue(imposition.copiesPerSheet >= 18)
        assertEquals(
            kotlin.math.ceil(100.0 / imposition.copiesPerSheet.toDouble()).toInt(),
            imposition.totalSheetsNeeded
        )
        assertTrue(imposition.wastePercent in 0..99)
        assertEquals(imposition.columns * imposition.rows, imposition.copiesPerSheet)

        // 3. Commercial Quote / GST / Commission calculator (Art Card 300 GSM + Matte Lamination)
        val quote = com.example.model.PrintOperatorProMath.calculateQuote(
            media = com.example.model.PrintMediaPreset.ART_CARD_300,
            finishing = com.example.model.FinishingOption.MATTE_LAMINATION,
            areaSqFt = 0.05f,
            quantity = 100,
            customRateInr = 5f,
            wastagePercent = 10,
            gstPercent = 18,
            commissionPercent = 15
        )
        // base=500, finishing=300, wastage=80 (10% of 800), subtotal=880, gst=158 (18% of 880), total=1038
        assertEquals(500, quote.baseMaterialInr)
        assertEquals(300, quote.finishingInr)
        assertEquals(80, quote.wastageInr)
        assertEquals(880, quote.subtotalInr)
        assertEquals(158, quote.gstInr)
        assertEquals(1038, quote.customerQuoteInr)
        assertEquals(15, quote.commissionPercent)
        assertEquals(155, quote.platformFeeInr)
        assertEquals(883, quote.shopNetInr)
        assertEquals(10.38f, quote.perPieceQuoteInr, 0.01f)

        // 4. Preflight audit checks (passing vs warning)
        val passingDraft = PosterDraft(
            templateId = "t_pass",
            category = TemplateCategory.FESTIVALS,
            badge = "ऑफ़र",
            title = "शुभ दीपावली ऑफ़र",
            message = "सभी उत्पादों पर विशेष छूट",
            ownerOrShopName = "श्री गणेश प्रिंटर्स",
            phone = "9876543210",
            addressOrTagline = "मुख्य बाज़ार, जयपुर",
            aspectRatio = PosterAspectRatio.SQUARE
        )
        val goodSpec = com.example.model.PrintJobSpec(
            widthInches = 12f,
            heightInches = 12f,
            dpiPreset = com.example.model.PrintDpiPreset.PRINT_300,
            bleedMm = 3f,
            includeCropMarks = true
        )
        val passAudit = com.example.model.PrintOperatorProMath.runPreflightAudit(passingDraft, goodSpec)
        assertEquals(100, passAudit.scorePercent)
        assertEquals(5, passAudit.checks.size)
        assertEquals(3600, passAudit.targetWidthPx)
        assertEquals(3600, passAudit.targetHeightPx)
        assertEquals(1f, passAudit.areaSqFt, 0.01f)

        val weakDraft = PosterDraft(
            templateId = "t_weak",
            category = TemplateCategory.FESTIVALS,
            badge = "",
            title = "",
            message = "",
            ownerOrShopName = "",
            phone = "",
            addressOrTagline = "",
            qrContent = "",
            aspectRatio = PosterAspectRatio.SQUARE
        )
        val weakSpec = com.example.model.PrintJobSpec(
            widthInches = 12f,
            heightInches = 24f,
            dpiPreset = com.example.model.PrintDpiPreset.DRAFT_150,
            bleedMm = 0f,
            includeCropMarks = false
        )
        val weakAudit = com.example.model.PrintOperatorProMath.runPreflightAudit(weakDraft, weakSpec)
        assertEquals(0, weakAudit.scorePercent)
        assertTrue(weakAudit.checks.none { it.passed })
    }
}




