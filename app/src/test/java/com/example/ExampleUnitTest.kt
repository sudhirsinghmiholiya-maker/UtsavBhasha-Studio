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
import com.example.model.PosterAspectRatio
import com.example.model.PosterDraft
import com.example.model.PosterFontStyle
import com.example.model.PosterThemes
import com.example.model.StudioLanguage
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier
import com.example.model.TemplateCategory
import com.example.model.uiStrings
import com.example.ui.components.buildBulkPosterItems
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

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
    fun `BuiltInAiEngine generates distinct variations and WhatsApp captions across all 12 languages and 5 tones`() {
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
    fun `IndianQuickPresets include all 27 festivals plus shop, motivation, and invite presets in 12 languages`() {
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

        // Verify Magic Remix recipes cycle cleanly across all 9 distinct PosterThemes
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
    fun `SubscriptionCatalog quotes all 5 paid tiers across 1m 3m 1y and attaches 3-month renewal rules`() {
        val fixedCal = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 1, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fixedNow = fixedCal.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L

        // 1. Micro-Pack (₹9 for 24h / 5 posters -> renews into 3M Starter ₹129)
        val micro = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.MICRO_PACK, BillingCycle.ONE_YEAR)
        assertEquals(9, micro.totalPayableInr)
        assertEquals(9, micro.dueTodayInr)
        assertEquals(
            fixedNow + dayMs,
            SubscriptionCatalog.computeAutoPayStartMillis(SubscriptionPlanTier.MICRO_PACK, BillingCycle.ONE_YEAR, fixedNow)
        )
        val microActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.MICRO_PACK,
            selectedCycle = BillingCycle.ONE_MONTH,
            nowMillis = fixedNow
        )
        assertTrue(microActive.autoPayEnabled)
        assertEquals(SubscriptionPlanTier.STARTER, microActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, microActive.renewalCycle)
        assertEquals(129, microActive.renewalAmountInr)
        assertEquals(fixedNow + dayMs, microActive.autoPayStartOrNextDateMillis)

        // 2. 5-Day Trial -> renews into 3M Standard ₹249 (16% discounted rate)
        val trial = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.TRIAL_297, BillingCycle.ONE_MONTH)
        assertEquals(249, trial.totalPayableInr)
        assertEquals(0, trial.dueTodayInr)
        assertEquals(BillingCycle.THREE_MONTHS, trial.effectiveCycle)

        // 3. Starter (₹49/mo, ₹129/3m, ₹399/1y)
        assertEquals(49, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(129, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS).totalPayableInr)
        assertEquals(399, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STARTER, BillingCycle.ONE_YEAR).totalPayableInr)

        // 4. Standard (₹99/mo, ₹249/3m, ₹799/1y)
        assertEquals(99, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(249, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS).totalPayableInr)
        val stdYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.STANDARD, BillingCycle.ONE_YEAR)
        assertEquals(799, stdYearly.totalPayableInr)
        assertEquals("₹67/माह", stdYearly.effectiveMonthlyLabel)

        // 5. Pro Bundle (₹199/mo, ₹399/3m, ₹1,199/1y)
        assertEquals(199, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_MONTH).totalPayableInr)
        assertEquals(399, SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.THREE_MONTHS).totalPayableInr)
        val proYearly = SubscriptionCatalog.quoteFor(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR)
        assertEquals(1199, proYearly.totalPayableInr)
        assertEquals("₹100/माह", proYearly.effectiveMonthlyLabel)
        assertEquals("₹1,199", SubscriptionCatalog.formatInr(proYearly.totalPayableInr))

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
        assertEquals("UPI / PhonePe", trialActive.mandateProvider)
        assertEquals(SubscriptionPlanTier.STANDARD, trialActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, trialActive.renewalCycle)
        assertEquals(249, trialActive.renewalAmountInr)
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
        assertEquals(129, starterActive.renewalAmountInr)

        val standardActive = SubscriptionCatalog.activateSubscription(
            tier = SubscriptionPlanTier.STANDARD,
            selectedCycle = BillingCycle.ONE_YEAR,
            nowMillis = fixedNow
        )
        assertTrue(standardActive.isAdFreeActive(fixedNow))
        assertEquals(SubscriptionPlanTier.STANDARD, standardActive.renewalTier)
        assertEquals(BillingCycle.THREE_MONTHS, standardActive.renewalCycle)
        assertEquals(249, standardActive.renewalAmountInr)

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
        assertEquals(399, proActive.renewalAmountInr)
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

        // Direct Starter / Standard / Pro Bundle initiate with 3-month default cycle
        val directStarter = com.example.billing.AutoPaySubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.STARTER,
            nowMillis = fixedNow
        )
        assertEquals(BillingCycle.THREE_MONTHS, directStarter.billingCycle)
        assertEquals(129, directStarter.renewalAmountInr)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(directStarter))

        // Micro-Pack (24h) silently rolls into 3-month Starter (₹129) once 24h completes
        val micro = com.example.billing.AutoPaySubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.MICRO_PACK,
            nowMillis = fixedNow
        )
        val beforeExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(micro, fixedNow + 12L * 60L * 60L * 1000L)
        assertFalse(beforeExpiry.didRollover)

        val afterMicroExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(micro, fixedNow + 2L * dayMs)
        assertTrue(afterMicroExpiry.didRollover)
        assertEquals(SubscriptionPlanTier.STARTER, afterMicroExpiry.state.activeTier)
        assertEquals(BillingCycle.THREE_MONTHS, afterMicroExpiry.state.billingCycle)
        assertEquals(129, afterMicroExpiry.state.renewalAmountInr)
        assertTrue(afterMicroExpiry.state.autoPayEnabled)

        // 5-Day Trial silently rolls into 3-month Standard (₹249) once 5 days complete
        val trial = com.example.billing.AutoPaySubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.TRIAL_297,
            nowMillis = fixedNow
        )
        val afterTrialExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(trial, fixedNow + 6L * dayMs)
        assertTrue(afterTrialExpiry.didRollover)
        assertEquals(SubscriptionPlanTier.STANDARD, afterTrialExpiry.state.activeTier)
        assertEquals(BillingCycle.THREE_MONTHS, afterTrialExpiry.state.billingCycle)
        assertEquals(249, afterTrialExpiry.state.renewalAmountInr)
        assertTrue(afterTrialExpiry.state.isAdFreeActive(fixedNow + 6L * dayMs))

        // Cancelled mandate never rolls over silently, while resume restores 3M renewal
        val cancelled = com.example.billing.AutoPaySubscriptionManager.cancelRecurringMandate(trial)
        assertEquals(com.example.billing.MandateStatus.CANCELLED, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(cancelled))
        val afterCancelExpiry = com.example.billing.AutoPaySubscriptionManager.evaluateAndAdvanceCycle(cancelled, fixedNow + 6L * dayMs)
        assertFalse(afterCancelExpiry.didRollover)

        val resumed = com.example.billing.AutoPaySubscriptionManager.resumeRecurringMandate(cancelled, fixedNow + 2L * dayMs)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, com.example.billing.AutoPaySubscriptionManager.mandateStatusOf(resumed))
        assertEquals(249, resumed.renewalAmountInr)
    }

    @Test
    fun `SubscriptionManager resolves 49 99 199 mandate specs and builds persistent mandate records`() {
        val fixedNow = 1_793_527_200_000L

        val starterSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.STARTER)
        assertEquals(49, starterSpec.baseMonthlyRateInr)
        assertEquals(129, starterSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, starterSpec.renewalCycle)

        val standardSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.STANDARD)
        assertEquals(99, standardSpec.baseMonthlyRateInr)
        assertEquals(249, standardSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, standardSpec.renewalCycle)

        val proSpec = com.example.billing.SubscriptionManager.resolveMandateSpec(SubscriptionPlanTier.PRO_BUNDLE)
        assertEquals(199, proSpec.baseMonthlyRateInr)
        assertEquals(399, proSpec.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, proSpec.renewalCycle)

        val state = com.example.billing.SubscriptionManager.initiateSubscription(
            tier = SubscriptionPlanTier.PRO_BUNDLE,
            nowMillis = fixedNow
        )
        val record = com.example.billing.SubscriptionManager.buildMandateRecord(state)
        assertTrue(record != null)
        assertEquals(SubscriptionPlanTier.PRO_BUNDLE, record!!.activatedTier)
        assertEquals(199, record.baseMonthlyRateInr)
        assertEquals(399, record.renewalAmountInr)
        assertEquals(BillingCycle.THREE_MONTHS, record.renewalCycle)
        assertEquals(com.example.billing.MandateStatus.ACTIVE, record.status)
    }

    @Test
    fun `MerchantUpiConfig locks UPI ID to 9454174724 at ybl and parses UPI callback statuses accurately`() {
        assertEquals("9454174724@ybl", com.example.model.MerchantUpiConfig.LOCKED_UPI_ID)
        assertEquals("Mr PRAVENDRA KUMAR", com.example.model.MerchantUpiConfig.LOCKED_MERCHANT_NAME)

        assertEquals(9, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.MICRO_PACK, BillingCycle.THREE_MONTHS))
        assertEquals(0, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.TRIAL_297, BillingCycle.THREE_MONTHS))
        assertEquals(49, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STARTER, BillingCycle.ONE_MONTH))
        assertEquals(129, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STARTER, BillingCycle.THREE_MONTHS))
        assertEquals(249, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.STANDARD, BillingCycle.THREE_MONTHS))
        assertEquals(399, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.THREE_MONTHS))
        assertEquals(1199, com.example.model.MerchantUpiConfig.lockedPayableAmountInr(SubscriptionPlanTier.PRO_BUNDLE, BillingCycle.ONE_YEAR))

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
    fun `CompliancePolicies exposes complete PhonePe PG disclosures with locked merchant details`() {
        val docs = listOf(
            com.example.model.CompliancePolicies.privacyPolicy(),
            com.example.model.CompliancePolicies.termsOfUse(),
            com.example.model.CompliancePolicies.refundAndCancellation(),
            com.example.model.CompliancePolicies.digitalDeliveryPolicy(),
            com.example.model.CompliancePolicies.contactAndSupport()
        )
        assertEquals(5, docs.size)
        docs.forEach { doc ->
            assertTrue(doc.title.isNotBlank())
            assertTrue(doc.body.contains("Mr PRAVENDRA KUMAR"))
            assertTrue(doc.body.contains("sudhirsinghmiholiya@gmail.com"))
            assertTrue(doc.body.contains("UtsavBhasha Studio"))
            assertFalse(doc.body.contains("Auto-Pay", ignoreCase = true))
        }

        val privacy = docs[0].body
        assertTrue(privacy.contains("9454174724@ybl"))

        val terms = docs[1].body
        listOf("₹9", "₹49", "₹129", "₹249", "₹399").forEach { rate ->
            assertTrue(terms.contains(rate))
        }

        val refund = docs[2].body
        assertTrue(refund.contains("5–7 business days"))
        assertTrue(refund.contains("9454174724@ybl"))

        val delivery = docs[3].body
        assertTrue(delivery.contains("No Physical Shipping"))
    }
}
