package com.example.data

import com.example.data.translations.TemplateExtraTranslationsRegistry
import com.example.model.GalleryFilterCategory
import com.example.model.PosterDraft
import com.example.model.PosterTemplate
import com.example.model.StudioLanguage
import com.example.model.TemplateCategory
import java.util.Calendar

object TemplateCatalog {
    val allTemplates: List<PosterTemplate> = TemplateExtraTranslationsRegistry.enrich(
        GreetingTemplates.list +
            FestivalTemplates.list +
            BusinessAndInviteTemplates.list +
            Phase1TemplatePack.list +
            Phase2ValueTemplatePack.list +
            AllFestivalsTemplatePack.list +
            CelebrationAndBhaktiPack.list +
            BusinessCategoryTemplatePack.list +
            GlobalTemplatesPack.list
    )

    fun templatesFor(category: TemplateCategory?): List<PosterTemplate> =
        if (category == null) allTemplates else allTemplates.filter { it.category == category }

    fun searchAndFilter(
        query: String,
        filter: GalleryFilterCategory,
        language: StudioLanguage
    ): List<PosterTemplate> = allTemplates.filter { template ->
        template.matchesFilter(filter) && template.matchesQuery(query, language)
    }

    fun templateOfTheDay(
        dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    ): PosterTemplate {
        val index = Math.floorMod(dayOfYear, allTemplates.size)
        return allTemplates[index]
    }

    fun findById(id: String): PosterTemplate =
        allTemplates.firstOrNull { it.id == id } ?: allTemplates.first()

    fun createDraftFromTemplate(
        template: PosterTemplate,
        language: StudioLanguage,
        savedName: String,
        savedPhone: String,
        savedAddress: String,
        savedLogoUri: String?,
        isProUnlocked: Boolean
    ): PosterDraft {
        val copy = template.copyFor(language)
        return PosterDraft(
            templateId = template.id,
            category = template.category,
            badge = copy.badge,
            title = copy.title,
            message = copy.message,
            ownerOrShopName = savedName.ifBlank { copy.defaultName },
            phone = savedPhone.ifBlank { copy.defaultPhone },
            addressOrTagline = savedAddress.ifBlank { copy.defaultAddress },
            photoUri = savedLogoUri,
            themeId = template.defaultThemeId,
            backdropStyle = template.defaultBackdrop,
            aspectRatio = template.defaultAspectRatio,
            showWatermark = !isProUnlocked
        )
    }
}
